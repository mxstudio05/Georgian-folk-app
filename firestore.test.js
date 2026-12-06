const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ADMIN_UID = "super_admin_001";
const ADMIN_EMAIL = "hdmaxo05@gmail.com";
const ALICE_UID = "alice_user_123";
const BOB_UID = "bob_user_456";
const EDITOR_UID = "editor_user_789";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function pastDate(msAgo = 2000) {
  return new Date(Date.now() - msAgo);
}

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

test("Unauthenticated users cannot read or write any collection", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection("ensembles").where("publicationStatus", "==", "published").get());
  await assertFails(unauth.collection("regions").where("active", "==", true).get());
  await assertFails(unauth.collection("users").doc(ALICE_UID).get());
  await assertFails(unauth.collection("submissions").get());
  await assertFails(
    unauth.collection("submissions").doc("sub_unauth").set({
      submitterId: ALICE_UID,
      submitterName: "Ghost",
      submissionType: "new_ensemble",
      status: "pending",
      ensembleName: "Fake",
      description: "Unauthorized write",
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );
});

test("Email spoofing attack: unverified admin email is strictly rejected", async () => {
  const spoofAdmin = testEnv.authenticatedContext("spoof_uid", {
    email: ADMIN_EMAIL,
    email_verified: false,
  }).firestore();
  await assertFails(
    spoofAdmin.collection("regions").doc("tbilisi").set({
      name: "თბილისი",
      shortDescription: "Spoof attempt",
      active: true,
      sortOrder: 1,
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );
});

test("User profiles: PII isolation, self-role escalation blocked, shadow field rejected", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true }).firestore();
  const ts = pastDate(5000);

  // Regular user cannot self-assign admin role
  await assertFails(
    alice.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      email: "alice@example.com",
      accountType: "user",
      assignedRole: "admin",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Shadow update with ghost field rejected
  await assertFails(
    alice.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      email: "alice@example.com",
      accountType: "ensemble_rep",
      assignedRole: "user",
      isVerified: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Valid create succeeds (choosing accountType ensemble_rep does not grant privileges)
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "ალისა",
      email: "alice@example.com",
      accountType: "ensemble_rep",
      assignedRole: "user",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Partial profile update succeeds
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).update({
      displayName: "ალისა გიორგაძე",
      city: "თბილისი",
      updatedAt: pastDate(1000),
    })
  );

  // Cannot escalate assignedRole on update
  await assertFails(
    alice.collection("users").doc(ALICE_UID).update({
      assignedRole: "super_admin",
      updatedAt: pastDate(500),
    })
  );

  // Future timestamp rejected
  await assertFails(
    alice.collection("users").doc(ALICE_UID).update({
      city: "ბათუმი",
      updatedAt: new Date(Date.now() + 120000),
    })
  );

  // PII isolation: Bob cannot read or list Alice's profile
  await assertFails(bob.collection("users").doc(ALICE_UID).get());
  await assertFails(bob.collection("users").get());
});

test("Bootstrapped Super Admin: full catalog writes, role assignment, and immutable audit logs", async () => {
  const superAdmin = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  const alice = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const ts = pastDate(4000);

  // Seed region
  await assertSucceeds(
    superAdmin.collection("regions").doc("tbilisi").set({
      name: "თბილისი",
      shortDescription: "დედაქალაქი",
      cities: ["თბილისი", "ვაკე"],
      sortOrder: 1,
      active: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Publish ensemble (no @DocumentId `id` field in payload!)
  await assertSucceeds(
    superAdmin.collection("ensembles").doc("ens_1").set({
      name: "საცდელი ანსამბლი (დემო)",
      regionId: "tbilisi",
      regionName: "თბილისი",
      city: "თბილისი",
      categoryId: "folk_dance",
      categoryName: "ქართული ხალხური ცეკვის ანსამბლი",
      publicationStatus: "published",
      verified: false,
      featured: true,
      demoRecord: true,
      ownerId: ADMIN_UID,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Reject payload with extra `id` field
  await assertFails(
    superAdmin.collection("ensembles").doc("ens_2").set({
      id: "ens_2",
      name: "Invalid",
      regionId: "tbilisi",
      regionName: "თბილისი",
      city: "თბილისი",
      categoryId: "folk_dance",
      categoryName: "ცეკვა",
      publicationStatus: "published",
      verified: false,
      featured: false,
      demoRecord: true,
      ownerId: ADMIN_UID,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Draft ensemble hidden from regular user
  await assertSucceeds(
    superAdmin.collection("ensembles").doc("ens_draft").set({
      name: "დრაფტი",
      regionId: "tbilisi",
      regionName: "თბილისი",
      city: "თბილისი",
      categoryId: "folk_dance",
      categoryName: "ცეკვა",
      publicationStatus: "draft",
      verified: false,
      featured: false,
      demoRecord: false,
      ownerId: ADMIN_UID,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Alice filtered query matches published only -> succeeds; unfiltered -> fails!
  await assertSucceeds(alice.collection("ensembles").where("publicationStatus", "==", "published").get());
  await assertFails(alice.collection("ensembles").get());
  await assertFails(alice.collection("ensembles").doc("ens_draft").get());
  await assertFails(alice.collection("ensembles").doc("ens_1").delete());

  // Audit log: append-only (cannot update or delete even as super admin)
  await assertSucceeds(
    superAdmin.collection("audit_logs").doc("log_1").set({
      actorId: ADMIN_UID,
      actorName: "Super Admin",
      action: "ანსამბლის დამატება",
      targetType: "ensemble",
      targetTitle: "საცდელი",
      createdAt: ts,
    })
  );
  await assertFails(superAdmin.collection("audit_logs").doc("log_1").update({ action: "Tampered" }));
  await assertFails(superAdmin.collection("audit_logs").doc("log_1").delete());
  await assertFails(alice.collection("audit_logs").get());

  // Promote editor via role_assignments
  await assertFails(
    alice.collection("role_assignments").doc(ALICE_UID).set({
      userId: ALICE_UID,
      role: "admin",
      assignedBy: ALICE_UID,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    superAdmin.collection("role_assignments").doc(EDITOR_UID).set({
      userId: EDITOR_UID,
      email: "editor@example.com",
      role: "editor",
      assignedBy: ADMIN_UID,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Editor can create event, cannot delete event or moderate users
  const editor = testEnv.authenticatedContext(EDITOR_UID, { email: "editor@example.com", email_verified: true }).firestore();
  await assertSucceeds(
    editor.collection("events").doc("evt_1").set({
      title: "ფესტივალი",
      eventType: "ფესტივალი",
      eventDate: "2026-12-20",
      regionName: "თბილისი",
      city: "თბილისი",
      venue: "სცენა",
      publicationStatus: "published",
      demoRecord: false,
      ownerId: EDITOR_UID,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertFails(editor.collection("events").doc("evt_1").delete());
});

test("Favorites subcollection: strict owner isolation & ensemble existence check", async () => {
  const ts = pastDate(3000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("ensembles").doc("ens_pub").set({
      name: "ანსამბლი",
      regionId: "tbilisi",
      regionName: "თბილისი",
      city: "თბილისი",
      categoryId: "folklore",
      categoryName: "ფოლკლორი",
      publicationStatus: "published",
      verified: false,
      featured: false,
      demoRecord: true,
      ownerId: ADMIN_UID,
      createdAt: ts,
      updatedAt: ts,
    });
  });

  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();

  // Unfiltered list on own subcollection succeeds even when empty
  await assertSucceeds(alice.collection("users").doc(ALICE_UID).collection("favorites").get());
  // Cross-user list denied
  await assertFails(bob.collection("users").doc(ALICE_UID).collection("favorites").get());

  // Orphan favorite to nonexistent ensemble denied
  await assertFails(
    alice.collection("users").doc(ALICE_UID).collection("favorites").doc("missing_ens").set({
      ensembleId: "missing_ens",
      ensembleName: "Missing",
      createdAt: ts,
    })
  );

  // Valid favorite succeeds
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).collection("favorites").doc("ens_pub").set({
      ensembleId: "ens_pub",
      ensembleName: "ანსამბლი",
      regionName: "თბილისი",
      createdAt: ts,
    })
  );
  await assertFails(bob.collection("users").doc(ALICE_UID).collection("favorites").doc("ens_pub").delete());
});

test("Submissions: user creates pending only, filtered list query, terminal state lock", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const superAdmin = testEnv.authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true }).firestore();
  const ts = pastDate(5000);

  // Cannot submit directly as approved
  await assertFails(
    alice.collection("submissions").doc("sub_cheat").set({
      submitterId: ALICE_UID,
      submitterName: "ალისა",
      submissionType: "new_ensemble",
      status: "approved",
      ensembleName: "ჩემი ანსამბლი",
      description: "აღწერა",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Valid pending submission succeeds
  await assertSucceeds(
    alice.collection("submissions").doc("sub_1").set({
      submitterId: ALICE_UID,
      submitterName: "ალისა",
      submissionType: "new_ensemble",
      status: "pending",
      ensembleName: "ახალი ანსამბლი",
      regionId: "tbilisi",
      regionName: "თბილისი",
      city: "თბილისი",
      description: "ანსამბლის სრული ისტორია და აღწერა",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Query alignment
  await assertSucceeds(alice.collection("submissions").where("submitterId", "==", ALICE_UID).get());
  await assertFails(alice.collection("submissions").get());
  await assertFails(bob.collection("submissions").doc("sub_1").get());

  // Admin approves submission
  await assertSucceeds(
    superAdmin.collection("submissions").doc("sub_1").update({
      status: "approved",
      reviewNote: "დადასტურებულია",
      reviewedBy: ADMIN_UID,
      updatedAt: pastDate(1000),
    })
  );

  // Terminal state lock: Alice cannot edit after approval
  await assertFails(
    alice.collection("submissions").doc("sub_1").update({
      ensembleName: "შეცვლილი",
      status: "pending",
      updatedAt: pastDate(500),
    })
  );
});
