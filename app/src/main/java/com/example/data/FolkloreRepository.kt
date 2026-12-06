package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

/**
 * Firestore data layer bound strictly to the named database ID from firebase_applet_config.xml.
 * Every query filter mirrors firestore.rules 1:1. All mutations return Result<T> and strip nulls.
 */
class FolkloreRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String =
        auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("მომხმარებელი არ არის ავტორიზებული.")

    private fun currentActorName(): String =
        auth.currentUser?.displayName?.takeIf { it.isNotBlank() }
            ?: auth.currentUser?.email
            ?: "ადმინისტრატორი"

    private fun isBootstrappedAdmin(): Boolean {
        val u = auth.currentUser ?: return false
        return u.isEmailVerified && u.email.equals(BOOTSTRAPPED_SUPER_ADMIN_EMAIL, ignoreCase = true)
    }

    private fun cleanMap(raw: Map<String, Any?>): Map<String, Any> {
        val result = LinkedHashMap<String, Any>(raw.size)
        for ((k, v) in raw) {
            if (v != null) result[k] = v
        }
        return result
    }

    private fun <T> Flow<T>.logAndRethrow(uid: String, op: OperationType, path: String): Flow<T> =
        catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            if (auth.currentUser?.uid == uid) {
                handleFirestoreError(firestoreError ?: error, op, path)
            }
            throw error
        }

    // --- USER PROFILE & RBAC ---

    suspend fun ensureUserProfile(): Result<UserProfile> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("არ არის ავტორიზებული"))
        val path = "users/$uid"
        return try {
            val user = auth.currentUser!!
            val ref = db.collection("users").document(uid)
            val snap = ref.get().await()
            if (snap.exists()) {
                val existing = snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                if (existing != null) return Result.success(existing)
            }
            val initialRole = if (isBootstrappedAdmin()) UserRole.SUPER_ADMIN.key else UserRole.USER.key
            val payload = cleanMap(
                mapOf(
                    "userId" to uid,
                    "displayName" to (user.displayName?.takeIf { it.isNotBlank() } ?: "მომხმარებელი").take(120),
                    "email" to (user.email?.takeIf { it.length >= 3 } ?: "$uid@user.local").take(200),
                    "photoUrl" to user.photoUrl?.toString()?.take(1000),
                    "accountType" to AccountType.USER.key,
                    "assignedRole" to initialRole,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            ref.set(payload).await()
            val fresh = ref.get().await().toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                ?: UserProfile(userId = uid, displayName = user.displayName ?: "", email = user.email ?: "", assignedRole = initialRole)
            Result.success(fresh)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    fun observeOwnProfile(): Flow<UserProfile?> = flow {
        val uid = requireUserId()
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { it.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logAndRethrow(uid, OperationType.GET, path)
        )
    }

    fun observeOwnRoleAssignment(): Flow<RoleAssignment?> = flow {
        val uid = requireUserId()
        val path = "role_assignments/$uid"
        emitAll(
            db.collection("role_assignments").document(uid)
                .snapshots()
                .map { it.toObject(RoleAssignment::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logAndRethrow(uid, OperationType.GET, path)
        )
    }

    suspend fun updateOwnProfile(
        displayName: String,
        phone: String,
        city: String,
        bio: String,
        photoUrl: String,
        accountType: AccountType
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("არ არის ავტორიზებული"))
        val path = "users/$uid"
        return try {
            val trimmedName = displayName.trim()
            require(trimmedName.length in 1..120) { "სახელი უნდა შეიცავდეს 1–120 სიმბოლოს." }
            val updateMap = mapOf(
                "displayName" to trimmedName,
                "phone" to phone.trim().take(40),
                "city" to city.trim().take(100),
                "bio" to bio.trim().take(600),
                "photoUrl" to photoUrl.trim().take(1000),
                "accountType" to accountType.key,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("users").document(uid).update(updateMap).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    fun observeAllUsersForAdmin(): Flow<List<UserProfile>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("users")
                .snapshots()
                .map { snap ->
                    snap.toObjects(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.displayName }
                }
                .logAndRethrow(uid, OperationType.LIST, "users")
        )
    }

    fun observeRoleAssignmentsForAdmin(): Flow<List<RoleAssignment>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("role_assignments")
                .snapshots()
                .map { snap ->
                    snap.toObjects(RoleAssignment::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .logAndRethrow(uid, OperationType.LIST, "role_assignments")
        )
    }

    suspend fun assignUserRole(targetUid: String, targetEmail: String, newRole: UserRole): Result<Unit> {
        val path = "role_assignments/$targetUid"
        return try {
            val actorUid = requireUserId()
            require(targetUid.matches(Regex("^[a-zA-Z0-9_\\-]{1,128}$"))) { "არასწორი მომხმარებლის ID." }
            val roleRef = db.collection("role_assignments").document(targetUid)
            val snap = roleRef.get().await()
            if (snap.exists()) {
                roleRef.update(
                    mapOf(
                        "role" to newRole.key,
                        "email" to targetEmail.take(200),
                        "assignedBy" to actorUid,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                roleRef.set(
                    cleanMap(
                        mapOf(
                            "userId" to targetUid,
                            "email" to targetEmail.take(200).ifBlank { null },
                            "role" to newRole.key,
                            "assignedBy" to actorUid,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                ).await()
            }
            // Mirror assignedRole on user profile doc if it exists
            val userRef = db.collection("users").document(targetUid)
            if (userRef.get().await().exists()) {
                userRef.update(
                    mapOf(
                        "assignedRole" to newRole.key,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            logAudit("როლის შეცვლა: ${newRole.labelKa}", "user", targetEmail.ifBlank { targetUid })
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- FAVORITES (user-scoped subcollection) ---

    fun observeFavorites(): Flow<List<FavoriteEnsemble>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/favorites"
        emitAll(
            db.collection("users").document(uid).collection("favorites")
                .snapshots()
                .map { snap ->
                    snap.toObjects(FavoriteEnsemble::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .logAndRethrow(uid, OperationType.LIST, path)
        )
    }

    suspend fun toggleFavorite(ensemble: Ensemble, currentlyFavorite: Boolean): Result<Boolean> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("არ არის ავტორიზებული"))
        val path = "users/$uid/favorites/${ensemble.id}"
        return try {
            require(ensemble.id.isNotBlank()) { "ანსამბლის ID ცარიელია." }
            val ref = db.collection("users").document(uid).collection("favorites").document(ensemble.id)
            if (currentlyFavorite) {
                ref.delete().await()
                Result.success(false)
            } else {
                val payload = cleanMap(
                    mapOf(
                        "ensembleId" to ensemble.id,
                        "ensembleName" to ensemble.name.take(160),
                        "regionName" to ensemble.regionName.take(120).ifBlank { null },
                        "categoryName" to ensemble.categoryName.take(120).ifBlank { null },
                        "coverImage" to ensemble.coverImage.take(1000).ifBlank { null },
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
                ref.set(payload).await()
                Result.success(true)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- PLATFORM SETTINGS ---

    fun observeHomeSettings(): Flow<PlatformSetting> = flow {
        val uid = requireUserId()
        val path = "platform_settings/home_config"
        emitAll(
            db.collection("platform_settings").document("home_config")
                .snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(PlatformSetting::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                            ?: PlatformSetting()
                    } else {
                        PlatformSetting()
                    }
                }
                .logAndRethrow(uid, OperationType.GET, path)
        )
    }

    suspend fun saveHomeSettings(
        heroTitle: String,
        heroSlogan: String,
        announcement: String,
        demoNoticeVisible: Boolean,
        submissionsOpen: Boolean
    ): Result<Unit> {
        val path = "platform_settings/home_config"
        return try {
            val uid = requireUserId()
            val t = heroTitle.trim()
            val s = heroSlogan.trim()
            require(t.length in 2..140) { "სათაური უნდა შეიცავდეს 2–140 სიმბოლოს." }
            require(s.length in 2..240) { "სლოგანი უნდა შეიცავდეს 2–240 სიმბოლოს." }
            val ref = db.collection("platform_settings").document("home_config")
            val payload = cleanMap(
                mapOf(
                    "heroTitle" to t,
                    "heroSlogan" to s,
                    "announcement" to announcement.trim().take(400),
                    "demoNoticeVisible" to demoNoticeVisible,
                    "submissionsOpen" to submissionsOpen,
                    "publicReadable" to true,
                    "updatedBy" to uid,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            if (ref.get().await().exists()) {
                ref.update(payload).await()
            } else {
                ref.set(payload).await()
            }
            logAudit("მთავარი გვერდის და პარამეტრების განახლება", "settings", t)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- REGIONS ---

    fun observeRegions(includeInactive: Boolean): Flow<List<Region>> = flow {
        val uid = requireUserId()
        val query = if (includeInactive) {
            db.collection("regions")
        } else {
            db.collection("regions").whereEqualTo("active", true)
        }
        emitAll(
            query.snapshots()
                .map { snap ->
                    snap.toObjects(Region::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.sortOrder }
                }
                .logAndRethrow(uid, OperationType.LIST, "regions")
        )
    }

    suspend fun saveRegion(existingId: String?, region: Region): Result<Unit> {
        val isCreate = existingId.isNullOrBlank()
        val ref = if (isCreate) db.collection("regions").document() else db.collection("regions").document(existingId!!)
        return try {
            requireUserId()
            val name = region.name.trim()
            val desc = region.shortDescription.trim()
            require(name.length in 2..120) { "რეგიონის სახელი უნდა შეიცავდეს 2–120 სიმბოლოს." }
            require(desc.length in 1..800) { "აღწერა სავალდებულოა (მაქს. 800 სიმბოლო)." }
            val base = cleanMap(
                mapOf(
                    "name" to name,
                    "shortDescription" to desc,
                    "coverImage" to region.coverImage.trim().take(1000).ifBlank { MediaAssetKeys.REGION_MOUNTAINS },
                    "cities" to region.cities.take(60),
                    "sortOrder" to region.sortOrder.coerceIn(0L, 1000L),
                    "active" to region.active,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            if (isCreate) {
                ref.set(base + ("createdAt" to FieldValue.serverTimestamp())).await()
                logAudit("რეგიონის დამატება", "region", name)
            } else {
                ref.update(base).await()
                logAudit("რეგიონის რედაქტირება", "region", name)
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isCreate) OperationType.CREATE else OperationType.UPDATE, ref.path)
            Result.failure(e)
        }
    }

    suspend fun deleteRegion(regionId: String, regionName: String): Result<Unit> =
        deleteDoc("regions", regionId, "region", regionName)

    // --- CATEGORIES ---

    fun observeCategories(includeInactive: Boolean): Flow<List<EnsembleCategory>> = flow {
        val uid = requireUserId()
        val query = if (includeInactive) {
            db.collection("ensemble_categories")
        } else {
            db.collection("ensemble_categories").whereEqualTo("active", true)
        }
        emitAll(
            query.snapshots()
                .map { snap ->
                    snap.toObjects(EnsembleCategory::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.sortOrder }
                }
                .logAndRethrow(uid, OperationType.LIST, "ensemble_categories")
        )
    }

    suspend fun saveCategory(existingId: String?, category: EnsembleCategory): Result<Unit> {
        val isCreate = existingId.isNullOrBlank()
        val ref = if (isCreate) db.collection("ensemble_categories").document()
        else db.collection("ensemble_categories").document(existingId!!)
        return try {
            requireUserId()
            val name = category.name.trim()
            require(name.length in 2..140) { "კატეგორიის სახელი უნდა შეიცავდეს 2–140 სიმბოლოს." }
            val base = cleanMap(
                mapOf(
                    "name" to name,
                    "description" to category.description.trim().take(500),
                    "iconKey" to category.iconKey.trim().take(60).ifBlank { "dance" },
                    "sortOrder" to category.sortOrder.coerceIn(0L, 1000L),
                    "active" to category.active,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            if (isCreate) {
                ref.set(base + ("createdAt" to FieldValue.serverTimestamp())).await()
                logAudit("კატეგორიის დამატება", "category", name)
            } else {
                ref.update(base).await()
                logAudit("კატეგორიის რედაქტირება", "category", name)
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isCreate) OperationType.CREATE else OperationType.UPDATE, ref.path)
            Result.failure(e)
        }
    }

    suspend fun deleteCategory(categoryId: String, name: String): Result<Unit> =
        deleteDoc("ensemble_categories", categoryId, "category", name)

    // --- ENSEMBLES ---

    fun observeEnsembles(includeAllStatuses: Boolean): Flow<List<Ensemble>> = flow {
        val uid = requireUserId()
        val query = if (includeAllStatuses) {
            db.collection("ensembles")
        } else {
            db.collection("ensembles").whereEqualTo("publicationStatus", "published")
        }
        emitAll(
            query.snapshots()
                .map { snap ->
                    snap.toObjects(Ensemble::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.popularityScore }
                }
                .logAndRethrow(uid, OperationType.LIST, "ensembles")
        )
    }

    suspend fun saveEnsemble(existingId: String?, ensemble: Ensemble): Result<String> {
        val isCreate = existingId.isNullOrBlank()
        val ref = if (isCreate) db.collection("ensembles").document()
        else db.collection("ensembles").document(existingId!!)
        return try {
            val uid = requireUserId()
            val name = ensemble.name.trim()
            require(name.length in 2..180) { "ანსამბლის სახელი უნდა შეიცავდეს 2–180 სიმბოლოს." }
            require(ensemble.regionId.matches(Regex("^[a-zA-Z0-9_\\-]{1,128}$"))) { "აირჩიეთ რეგიონი." }
            require(ensemble.categoryId.matches(Regex("^[a-zA-Z0-9_\\-]{1,128}$"))) { "აირჩიეთ მიმართულება." }
            val city = ensemble.city.trim().ifBlank { ensemble.regionName.trim() }
            val status = if (ensemble.publicationStatus in listOf("published", "draft", "archived")) {
                ensemble.publicationStatus
            } else "published"

            val mutableFields = cleanMap(
                mapOf(
                    "name" to name,
                    "logoKey" to ensemble.logoKey.trim().take(500).ifBlank { MediaAssetKeys.EMBLEM },
                    "coverImage" to ensemble.coverImage.trim().take(1000).ifBlank { MediaAssetKeys.HERO_FOLKLORE },
                    "galleryImages" to ensemble.galleryImages.take(25),
                    "shortDescription" to ensemble.shortDescription.trim().take(600),
                    "history" to ensemble.history.trim().take(6000),
                    "foundedYear" to ensemble.foundedYear.coerceIn(1800L, 2030L),
                    "regionId" to ensemble.regionId,
                    "regionName" to ensemble.regionName.trim().take(120),
                    "city" to city.take(120),
                    "address" to ensemble.address.trim().take(240),
                    "categoryId" to ensemble.categoryId,
                    "categoryName" to ensemble.categoryName.trim().take(140),
                    "leaderName" to ensemble.leaderName.trim().take(140),
                    "chiefChoreographer" to ensemble.chiefChoreographer.trim().take(140),
                    "choreographers" to ensemble.choreographers.take(25),
                    "musicalDirector" to ensemble.musicalDirector.trim().take(140),
                    "memberCount" to ensemble.memberCount.coerceIn(0L, 5000L),
                    "ageGroups" to ensemble.ageGroups.take(12),
                    "contactPerson" to ensemble.contactPerson.trim().take(140),
                    "contactPhone" to ensemble.contactPhone.trim().take(60),
                    "contactEmail" to ensemble.contactEmail.trim().take(200),
                    "website" to ensemble.website.trim().take(500),
                    "facebookUrl" to ensemble.facebookUrl.trim().take(500),
                    "instagramUrl" to ensemble.instagramUrl.trim().take(500),
                    "tiktokUrl" to ensemble.tiktokUrl.trim().take(500),
                    "youtubeUrl" to ensemble.youtubeUrl.trim().take(500),
                    "videoLinks" to ensemble.videoLinks.take(20),
                    "achievements" to ensemble.achievements.take(40),
                    "awards" to ensemble.awards.take(40),
                    "festivals" to ensemble.festivals.take(40),
                    "organizationId" to ensemble.organizationId.trim().take(128).ifBlank { null },
                    "popularityScore" to ensemble.popularityScore.coerceIn(0L, 1_000_000L),
                    "publicationStatus" to status,
                    "verified" to ensemble.verified,
                    "featured" to ensemble.featured,
                    "demoRecord" to ensemble.demoRecord,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            if (isCreate) {
                ref.set(
                    mutableFields + mapOf(
                        "ownerId" to uid,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
                logAudit("ანსამბლის დამატება", "ensemble", name)
            } else {
                ref.update(mutableFields).await()
                logAudit("ანსამბლის რედაქტირება", "ensemble", name)
            }
            Result.success(ref.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isCreate) OperationType.CREATE else OperationType.UPDATE, ref.path)
            Result.failure(e)
        }
    }

    suspend fun deleteEnsemble(ensembleId: String, name: String): Result<Unit> =
        deleteDoc("ensembles", ensembleId, "ensemble", name)

    // --- CHOREOGRAPHERS ---

    fun observeChoreographers(includeAllStatuses: Boolean): Flow<List<Choreographer>> = flow {
        val uid = requireUserId()
        val query = if (includeAllStatuses) {
            db.collection("choreographers")
        } else {
            db.collection("choreographers").whereEqualTo("publicationStatus", "published")
        }
        emitAll(
            query.snapshots()
                .map { snap ->
                    snap.toObjects(Choreographer::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.fullName }
                }
                .logAndRethrow(uid, OperationType.LIST, "choreographers")
        )
    }

    suspend fun saveChoreographer(existingId: String?, item: Choreographer): Result<Unit> {
        val isCreate = existingId.isNullOrBlank()
        val ref = if (isCreate) db.collection("choreographers").document()
        else db.collection("choreographers").document(existingId!!)
        return try {
            val uid = requireUserId()
            val fullName = item.fullName.trim()
            require(fullName.length in 2..140) { "სახელი და გვარი სავალდებულოა (2–140 სიმბოლო)." }
            val fields = cleanMap(
                mapOf(
                    "fullName" to fullName,
                    "photoUrl" to item.photoUrl.trim().take(1000).ifBlank { MediaAssetKeys.HERO_FOLKLORE },
                    "specialty" to item.specialty.trim().ifBlank { "ქორეოგრაფი" }.take(120),
                    "biography" to item.biography.trim().take(4000),
                    "workplace" to item.workplace.trim().take(200),
                    "regionName" to item.regionName.trim().ifBlank { "თბილისი" }.take(120),
                    "city" to item.city.trim().take(120),
                    "experienceYears" to item.experienceYears.coerceIn(0L, 90L),
                    "linkedEnsembles" to item.linkedEnsembles.take(20),
                    "awards" to item.awards.take(30),
                    "galleryImages" to item.galleryImages.take(20),
                    "videoLinks" to item.videoLinks.take(15),
                    "contactPublic" to item.contactPublic,
                    "contactPhone" to if (item.contactPublic) item.contactPhone.trim().take(60) else "",
                    "contactEmail" to if (item.contactPublic) item.contactEmail.trim().take(200) else "",
                    "publicationStatus" to if (item.publicationStatus == "draft") "draft" else "published",
                    "verified" to item.verified,
                    "featured" to item.featured,
                    "demoRecord" to item.demoRecord,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            if (isCreate) {
                ref.set(fields + mapOf("ownerId" to uid, "createdAt" to FieldValue.serverTimestamp())).await()
                logAudit("ქორეოგრაფის დამატება", "choreographer", fullName)
            } else {
                ref.update(fields).await()
                logAudit("ქორეოგრაფის რედაქტირება", "choreographer", fullName)
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isCreate) OperationType.CREATE else OperationType.UPDATE, ref.path)
            Result.failure(e)
        }
    }

    suspend fun deleteChoreographer(id: String, name: String): Result<Unit> =
        deleteDoc("choreographers", id, "choreographer", name)

    // --- ORGANIZATIONS ---

    fun observeOrganizations(includeAllStatuses: Boolean): Flow<List<Organization>> = flow {
        val uid = requireUserId()
        val query = if (includeAllStatuses) {
            db.collection("organizations")
        } else {
            db.collection("organizations").whereEqualTo("publicationStatus", "published")
        }
        emitAll(
            query.snapshots()
                .map { snap ->
                    snap.toObjects(Organization::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.name }
                }
                .logAndRethrow(uid, OperationType.LIST, "organizations")
        )
    }

    suspend fun saveOrganization(existingId: String?, item: Organization): Result<Unit> {
        val isCreate = existingId.isNullOrBlank()
        val ref = if (isCreate) db.collection("organizations").document()
        else db.collection("organizations").document(existingId!!)
        return try {
            val uid = requireUserId()
            val name = item.name.trim()
            require(name.length in 2..180) { "ორგანიზაციის დასახელება სავალდებულოა." }
            val fields = cleanMap(
                mapOf(
                    "name" to name,
                    "organizationType" to item.organizationType.trim().ifBlank { "კულტურის ცენტრი" }.take(120),
                    "description" to item.description.trim().take(3000),
                    "regionName" to item.regionName.trim().ifBlank { "თბილისი" }.take(120),
                    "city" to item.city.trim().ifBlank { "თბილისი" }.take(120),
                    "address" to item.address.trim().take(240),
                    "contactPhone" to item.contactPhone.trim().take(60),
                    "contactEmail" to item.contactEmail.trim().take(200),
                    "website" to item.website.trim().take(500),
                    "coverImage" to item.coverImage.trim().take(1000).ifBlank { MediaAssetKeys.FESTIVAL_STAGE },
                    "galleryImages" to item.galleryImages.take(20),
                    "linkedEnsembles" to item.linkedEnsembles.take(30),
                    "publicationStatus" to if (item.publicationStatus == "draft") "draft" else "published",
                    "verified" to item.verified,
                    "demoRecord" to item.demoRecord,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            if (isCreate) {
                ref.set(fields + mapOf("ownerId" to uid, "createdAt" to FieldValue.serverTimestamp())).await()
                logAudit("ორგანიზაციის დამატება", "organization", name)
            } else {
                ref.update(fields).await()
                logAudit("ორგანიზაციის რედაქტირება", "organization", name)
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isCreate) OperationType.CREATE else OperationType.UPDATE, ref.path)
            Result.failure(e)
        }
    }

    suspend fun deleteOrganization(id: String, name: String): Result<Unit> =
        deleteDoc("organizations", id, "organization", name)

    // --- EVENTS & FESTIVALS ---

    fun observeEvents(includeAllStatuses: Boolean): Flow<List<FolkloreEvent>> = flow {
        val uid = requireUserId()
        val query = if (includeAllStatuses) {
            db.collection("events")
        } else {
            db.collection("events").whereEqualTo("publicationStatus", "published")
        }
        emitAll(
            query.snapshots()
                .map { snap ->
                    snap.toObjects(FolkloreEvent::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.eventDate }
                }
                .logAndRethrow(uid, OperationType.LIST, "events")
        )
    }

    suspend fun saveEvent(existingId: String?, item: FolkloreEvent): Result<Unit> {
        val isCreate = existingId.isNullOrBlank()
        val ref = if (isCreate) db.collection("events").document()
        else db.collection("events").document(existingId!!)
        return try {
            val uid = requireUserId()
            val title = item.title.trim()
            require(title.length in 2..200) { "ღონისძიების დასახელება სავალდებულოა." }
            val date = item.eventDate.trim().ifBlank { "2026-12-20" }
            require(date.length in 8..20) { "მიუთითეთ თარიღი (YYYY-MM-DD)." }
            val fields = cleanMap(
                mapOf(
                    "title" to title,
                    "eventType" to item.eventType.trim().ifBlank { "ფესტივალი" }.take(100),
                    "posterImage" to item.posterImage.trim().take(1000).ifBlank { MediaAssetKeys.FESTIVAL_STAGE },
                    "description" to item.description.trim().take(4000),
                    "eventDate" to date.take(20),
                    "startTime" to item.startTime.trim().take(16),
                    "endTime" to item.endTime.trim().take(16),
                    "venue" to item.venue.trim().ifBlank { "მთავარი სცენა" }.take(200),
                    "regionName" to item.regionName.trim().ifBlank { "თბილისი" }.take(120),
                    "city" to item.city.trim().ifBlank { "თბილისი" }.take(120),
                    "organizer" to item.organizer.trim().take(200),
                    "participatingEnsembles" to item.participatingEnsembles.take(40),
                    "contactInfo" to item.contactInfo.trim().take(200),
                    "registrationUrl" to item.registrationUrl.trim().take(500),
                    "galleryImages" to item.galleryImages.take(25),
                    "videoLinks" to item.videoLinks.take(15),
                    "publicationStatus" to if (item.publicationStatus == "draft") "draft" else "published",
                    "demoRecord" to item.demoRecord,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            if (isCreate) {
                ref.set(fields + mapOf("ownerId" to uid, "createdAt" to FieldValue.serverTimestamp())).await()
                logAudit("ღონისძიების დამატება", "event", title)
            } else {
                ref.update(fields).await()
                logAudit("ღონისძიების რედაქტირება", "event", title)
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isCreate) OperationType.CREATE else OperationType.UPDATE, ref.path)
            Result.failure(e)
        }
    }

    suspend fun deleteEvent(id: String, title: String): Result<Unit> =
        deleteDoc("events", id, "event", title)

    // --- MEDIA GALLERY (PHOTO ALBUMS & VIDEOS) ---

    fun observeMediaItems(includeAllStatuses: Boolean): Flow<List<MediaItem>> = flow {
        val uid = requireUserId()
        val query = if (includeAllStatuses) {
            db.collection("media_items")
        } else {
            db.collection("media_items").whereEqualTo("publicationStatus", "published")
        }
        emitAll(
            query.snapshots()
                .map { snap ->
                    snap.toObjects(MediaItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .logAndRethrow(uid, OperationType.LIST, "media_items")
        )
    }

    suspend fun saveMediaItem(existingId: String?, item: MediaItem): Result<Unit> {
        val isCreate = existingId.isNullOrBlank()
        val ref = if (isCreate) db.collection("media_items").document()
        else db.collection("media_items").document(existingId!!)
        return try {
            val uid = requireUserId()
            val title = item.title.trim()
            require(title.length in 2..200) { "სათაური სავალდებულოა." }
            val mType = if (item.mediaType == "video") "video" else "photo_album"
            val fields = cleanMap(
                mapOf(
                    "title" to title,
                    "mediaType" to mType,
                    "category" to item.category.trim().ifBlank { "ზოგადი" }.take(100),
                    "description" to item.description.trim().take(2000),
                    "coverImage" to item.coverImage.trim().take(1000).ifBlank { MediaAssetKeys.FESTIVAL_STAGE },
                    "imageUrls" to item.imageUrls.take(30),
                    "youtubeUrl" to item.youtubeUrl.trim().take(500),
                    "linkedEnsembleName" to item.linkedEnsembleName.trim().take(180),
                    "linkedEventTitle" to item.linkedEventTitle.trim().take(200),
                    "publicationStatus" to if (item.publicationStatus == "draft") "draft" else "published",
                    "demoRecord" to item.demoRecord,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            if (isCreate) {
                ref.set(fields + mapOf("ownerId" to uid, "createdAt" to FieldValue.serverTimestamp())).await()
                logAudit("მედიის დამატება", "media", title)
            } else {
                ref.update(fields).await()
                logAudit("მედიის რედაქტირება", "media", title)
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isCreate) OperationType.CREATE else OperationType.UPDATE, ref.path)
            Result.failure(e)
        }
    }

    suspend fun deleteMediaItem(id: String, title: String): Result<Unit> =
        deleteDoc("media_items", id, "media", title)

    // --- NEWS ARTICLES ---

    fun observeNewsArticles(includeAllStatuses: Boolean): Flow<List<NewsArticle>> = flow {
        val uid = requireUserId()
        val query = if (includeAllStatuses) {
            db.collection("news_articles")
        } else {
            db.collection("news_articles").whereEqualTo("publicationStatus", "published")
        }
        emitAll(
            query.snapshots()
                .map { snap ->
                    snap.toObjects(NewsArticle::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.publishedDate }
                }
                .logAndRethrow(uid, OperationType.LIST, "news_articles")
        )
    }

    suspend fun saveNewsArticle(existingId: String?, item: NewsArticle): Result<Unit> {
        val isCreate = existingId.isNullOrBlank()
        val ref = if (isCreate) db.collection("news_articles").document()
        else db.collection("news_articles").document(existingId!!)
        return try {
            val uid = requireUserId()
            val title = item.title.trim()
            val summary = item.summary.trim()
            val body = item.body.trim()
            require(title.length in 2..200) { "სათაური სავალდებულოა." }
            require(summary.length in 2..500) { "მოკლე აღწერა სავალდებულოა." }
            require(body.length in 5..8000) { "სტატიის ტექსტი მინიმუმ 5 სიმბოლო უნდა იყოს." }
            val fields = cleanMap(
                mapOf(
                    "title" to title,
                    "summary" to summary,
                    "body" to body,
                    "tag" to item.tag.trim().ifBlank { "სიახლე" }.take(80),
                    "coverImage" to item.coverImage.trim().take(1000).ifBlank { MediaAssetKeys.FESTIVAL_STAGE },
                    "publishedDate" to item.publishedDate.trim().ifBlank { "2026-12-06" }.take(20),
                    "publicationStatus" to if (item.publicationStatus == "draft") "draft" else "published",
                    "demoRecord" to item.demoRecord,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            if (isCreate) {
                ref.set(fields + mapOf("ownerId" to uid, "createdAt" to FieldValue.serverTimestamp())).await()
                logAudit("სტატიის გამოქვეყნება", "news", title)
            } else {
                ref.update(fields).await()
                logAudit("სტატიის რედაქტირება", "news", title)
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isCreate) OperationType.CREATE else OperationType.UPDATE, ref.path)
            Result.failure(e)
        }
    }

    suspend fun deleteNewsArticle(id: String, title: String): Result<Unit> =
        deleteDoc("news_articles", id, "news", title)

    // --- SUBMISSIONS (ENSEMBLE ONBOARDING, CORRECTIONS, ADMIN MESSAGES) ---

    fun observeOwnSubmissions(): Flow<List<Submission>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("submissions")
                .whereEqualTo("submitterId", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(Submission::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .logAndRethrow(uid, OperationType.LIST, "submissions")
        )
    }

    fun observeAllSubmissionsForAdmin(): Flow<List<Submission>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("submissions")
                .snapshots()
                .map { snap ->
                    snap.toObjects(Submission::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .logAndRethrow(uid, OperationType.LIST, "submissions")
        )
    }

    suspend fun createSubmission(submission: Submission): Result<Unit> {
        val ref = db.collection("submissions").document()
        return try {
            val uid = requireUserId()
            val user = auth.currentUser!!
            val title = submission.ensembleName.trim()
            val desc = submission.description.trim()
            require(title.length in 2..180) { "დასახელება/თემა უნდა შეიცავდეს 2–180 სიმბოლოს." }
            require(desc.length in 3..5000) { "აღწერა უნდა შეიცავდეს მინიმუმ 3 სიმბოლოს." }
            val sType = SubmissionType.fromKey(submission.submissionType).key

            val payload = cleanMap(
                mapOf(
                    "submitterId" to uid,
                    "submitterName" to (user.displayName?.takeIf { it.isNotBlank() } ?: "მომხმარებელი").take(140),
                    "submitterEmail" to user.email?.take(200),
                    "submissionType" to sType,
                    "status" to SubmissionStatus.PENDING.key,
                    "ensembleName" to title,
                    "regionId" to submission.regionId.trim().take(128).ifBlank { null },
                    "regionName" to submission.regionName.trim().take(120).ifBlank { null },
                    "city" to submission.city.trim().take(120).ifBlank { null },
                    "address" to submission.address.trim().take(240).ifBlank { null },
                    "categoryId" to submission.categoryId.trim().take(128).ifBlank { null },
                    "categoryName" to submission.categoryName.trim().take(140).ifBlank { null },
                    "foundedYear" to submission.foundedYear.coerceIn(1800L, 2030L),
                    "memberCount" to submission.memberCount.coerceIn(0L, 5000L),
                    "leaderName" to submission.leaderName.trim().take(140).ifBlank { null },
                    "chiefChoreographer" to submission.chiefChoreographer.trim().take(140).ifBlank { null },
                    "musicalDirector" to submission.musicalDirector.trim().take(140).ifBlank { null },
                    "contactPerson" to submission.contactPerson.trim().take(140).ifBlank { null },
                    "contactPhone" to submission.contactPhone.trim().take(60).ifBlank { null },
                    "contactEmail" to submission.contactEmail.trim().take(200).ifBlank { null },
                    "description" to desc,
                    "socialLink" to submission.socialLink.trim().take(500).ifBlank { null },
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            ref.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, ref.path)
            Result.failure(e)
        }
    }

    suspend fun moderateSubmission(
        submission: Submission,
        newStatus: SubmissionStatus,
        reviewNote: String,
        publishToCatalog: Boolean
    ): Result<Unit> {
        val path = "submissions/${submission.id}"
        return try {
            val adminUid = requireUserId()
            require(submission.id.isNotBlank()) { "განაცხადის ID ცარიელია." }
            db.collection("submissions").document(submission.id).update(
                mapOf(
                    "status" to newStatus.key,
                    "reviewNote" to reviewNote.trim().take(1000),
                    "reviewedBy" to adminUid,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            if (publishToCatalog &&
                newStatus == SubmissionStatus.APPROVED &&
                submission.submissionType == SubmissionType.NEW_ENSEMBLE.key
            ) {
                val safeRegionId = submission.regionId.ifBlank { "tbilisi" }
                val safeCategoryId = submission.categoryId.ifBlank { "folklore" }
                val ensemble = Ensemble(
                    name = submission.ensembleName,
                    coverImage = MediaAssetKeys.HERO_FOLKLORE,
                    logoKey = MediaAssetKeys.EMBLEM,
                    shortDescription = submission.description.take(280),
                    history = submission.description,
                    foundedYear = submission.foundedYear.coerceIn(1800L, 2030L),
                    regionId = safeRegionId,
                    regionName = submission.regionName.ifBlank { "თბილისი" },
                    city = submission.city.ifBlank { submission.regionName.ifBlank { "თბილისი" } },
                    address = submission.address,
                    categoryId = safeCategoryId,
                    categoryName = submission.categoryName.ifBlank { "ფოლკლორული ანსამბლი" },
                    leaderName = submission.leaderName,
                    chiefChoreographer = submission.chiefChoreographer,
                    choreographers = if (submission.chiefChoreographer.isNotBlank()) listOf(submission.chiefChoreographer) else emptyList(),
                    musicalDirector = submission.musicalDirector,
                    memberCount = submission.memberCount,
                    contactPerson = submission.contactPerson.ifBlank { submission.submitterName },
                    contactPhone = submission.contactPhone,
                    contactEmail = submission.contactEmail.ifBlank { submission.submitterEmail },
                    website = submission.socialLink,
                    publicationStatus = "published",
                    verified = true,
                    featured = false,
                    demoRecord = false
                )
                saveEnsemble(null, ensemble).getOrThrow()
            }

            logAudit(
                "განაცხადის სტატუსი: ${newStatus.labelKa}",
                "submission",
                submission.ensembleName
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteSubmission(id: String, title: String): Result<Unit> =
        deleteDoc("submissions", id, "submission", title)

    // --- AUDIT LOGS ---

    fun observeAuditLogsForAdmin(): Flow<List<AuditLog>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("audit_logs")
                .snapshots()
                .map { snap ->
                    snap.toObjects(AuditLog::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                        .take(100)
                }
                .logAndRethrow(uid, OperationType.LIST, "audit_logs")
        )
    }

    private suspend fun logAudit(action: String, targetType: String, targetTitle: String) {
        val uid = auth.currentUser?.uid ?: return
        val ref = db.collection("audit_logs").document()
        try {
            ref.set(
                mapOf(
                    "actorId" to uid,
                    "actorName" to currentActorName().take(140),
                    "action" to action.take(240),
                    "targetType" to targetType.take(80),
                    "targetTitle" to targetTitle.take(200).ifBlank { "—" },
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, ref.path)
        }
    }

    private suspend fun deleteDoc(collection: String, id: String, targetType: String, label: String): Result<Unit> {
        val path = "$collection/$id"
        return try {
            requireUserId()
            require(id.isNotBlank()) { "ID ცარიელია." }
            db.collection(collection).document(id).delete().await()
            logAudit("წაშლა", targetType, label)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- IDEMPOTENT INITIAL SEEDING (Admin-only deterministic doc IDs) ---

    suspend fun seedInitialDataIfNeeded(forceDemoSeed: Boolean = false): Result<Int> {
        return try {
            val uid = requireUserId()
            val regionsCheck = db.collection("regions").whereEqualTo("active", true).limit(1).get().await()
            val ensemblesCheck = db.collection("ensembles").whereEqualTo("publicationStatus", "published").limit(1).get().await()
            if (!forceDemoSeed && !regionsCheck.isEmpty && !ensemblesCheck.isEmpty) {
                return Result.success(0)
            }

            val batch = db.batch()
            var count = 0

            // Home platform settings
            val settingsRef = db.collection("platform_settings").document("home_config")
            batch.set(
                settingsRef,
                mapOf(
                    "heroTitle" to "FOLKLORE GEORGIA",
                    "heroSlogan" to "ქართული ფოლკლორი ერთ სივრცეში",
                    "announcement" to "გამოაგზავნეთ თქვენი ანსამბლის პროფილი დადასტურებისა და კატალოგში გამოქვეყნებისთვის.",
                    "demoNoticeVisible" to true,
                    "submissionsOpen" to true,
                    "publicReadable" to true,
                    "updatedBy" to uid,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            count++

            for ((id, r) in SeedData.regions()) {
                batch.set(
                    db.collection("regions").document(id),
                    mapOf(
                        "name" to r.name,
                        "shortDescription" to r.shortDescription,
                        "coverImage" to r.coverImage,
                        "cities" to r.cities,
                        "sortOrder" to r.sortOrder,
                        "active" to r.active,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                count++
            }

            for ((id, c) in SeedData.categories()) {
                batch.set(
                    db.collection("ensemble_categories").document(id),
                    mapOf(
                        "name" to c.name,
                        "description" to c.description,
                        "iconKey" to c.iconKey,
                        "sortOrder" to c.sortOrder,
                        "active" to c.active,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                count++
            }

            for ((id, e) in SeedData.demoEnsembles(uid)) {
                batch.set(
                    db.collection("ensembles").document(id),
                    cleanMap(
                        mapOf(
                            "name" to e.name,
                            "logoKey" to e.logoKey,
                            "coverImage" to e.coverImage,
                            "galleryImages" to e.galleryImages,
                            "shortDescription" to e.shortDescription,
                            "history" to e.history,
                            "foundedYear" to e.foundedYear,
                            "regionId" to e.regionId,
                            "regionName" to e.regionName,
                            "city" to e.city,
                            "address" to e.address,
                            "categoryId" to e.categoryId,
                            "categoryName" to e.categoryName,
                            "leaderName" to e.leaderName,
                            "chiefChoreographer" to e.chiefChoreographer,
                            "choreographers" to e.choreographers,
                            "musicalDirector" to e.musicalDirector,
                            "memberCount" to e.memberCount,
                            "ageGroups" to e.ageGroups,
                            "contactPerson" to e.contactPerson,
                            "contactPhone" to e.contactPhone,
                            "contactEmail" to e.contactEmail,
                            "website" to e.website.ifBlank { null },
                            "facebookUrl" to e.facebookUrl.ifBlank { null },
                            "instagramUrl" to e.instagramUrl.ifBlank { null },
                            "youtubeUrl" to e.youtubeUrl.ifBlank { null },
                            "videoLinks" to e.videoLinks,
                            "achievements" to e.achievements,
                            "awards" to e.awards,
                            "festivals" to e.festivals,
                            "organizationId" to e.organizationId.ifBlank { null },
                            "popularityScore" to e.popularityScore,
                            "publicationStatus" to e.publicationStatus,
                            "verified" to e.verified,
                            "featured" to e.featured,
                            "demoRecord" to true,
                            "ownerId" to uid,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                )
                count++
            }

            for ((id, ch) in SeedData.demoChoreographers(uid)) {
                batch.set(
                    db.collection("choreographers").document(id),
                    mapOf(
                        "fullName" to ch.fullName,
                        "photoUrl" to ch.photoUrl,
                        "specialty" to ch.specialty,
                        "biography" to ch.biography,
                        "workplace" to ch.workplace,
                        "regionName" to ch.regionName,
                        "city" to ch.city,
                        "experienceYears" to ch.experienceYears,
                        "linkedEnsembles" to ch.linkedEnsembles,
                        "awards" to ch.awards,
                        "galleryImages" to ch.galleryImages,
                        "videoLinks" to ch.videoLinks,
                        "contactPublic" to ch.contactPublic,
                        "contactPhone" to ch.contactPhone,
                        "contactEmail" to ch.contactEmail,
                        "publicationStatus" to ch.publicationStatus,
                        "verified" to ch.verified,
                        "featured" to ch.featured,
                        "demoRecord" to true,
                        "ownerId" to uid,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                count++
            }

            for ((id, org) in SeedData.demoOrganizations(uid)) {
                batch.set(
                    db.collection("organizations").document(id),
                    mapOf(
                        "name" to org.name,
                        "organizationType" to org.organizationType,
                        "description" to org.description,
                        "regionName" to org.regionName,
                        "city" to org.city,
                        "address" to org.address,
                        "contactPhone" to org.contactPhone,
                        "contactEmail" to org.contactEmail,
                        "website" to org.website,
                        "coverImage" to org.coverImage,
                        "galleryImages" to org.galleryImages,
                        "linkedEnsembles" to org.linkedEnsembles,
                        "publicationStatus" to org.publicationStatus,
                        "verified" to org.verified,
                        "demoRecord" to true,
                        "ownerId" to uid,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                count++
            }

            for ((id, evt) in SeedData.demoEvents(uid)) {
                batch.set(
                    db.collection("events").document(id),
                    mapOf(
                        "title" to evt.title,
                        "eventType" to evt.eventType,
                        "posterImage" to evt.posterImage,
                        "description" to evt.description,
                        "eventDate" to evt.eventDate,
                        "startTime" to evt.startTime,
                        "endTime" to evt.endTime,
                        "venue" to evt.venue,
                        "regionName" to evt.regionName,
                        "city" to evt.city,
                        "organizer" to evt.organizer,
                        "participatingEnsembles" to evt.participatingEnsembles,
                        "contactInfo" to evt.contactInfo,
                        "registrationUrl" to evt.registrationUrl,
                        "galleryImages" to evt.galleryImages,
                        "videoLinks" to evt.videoLinks,
                        "publicationStatus" to evt.publicationStatus,
                        "demoRecord" to true,
                        "ownerId" to uid,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                count++
            }

            for ((id, m) in SeedData.demoMediaItems(uid)) {
                batch.set(
                    db.collection("media_items").document(id),
                    mapOf(
                        "title" to m.title,
                        "mediaType" to m.mediaType,
                        "category" to m.category,
                        "description" to m.description,
                        "coverImage" to m.coverImage,
                        "imageUrls" to m.imageUrls,
                        "youtubeUrl" to m.youtubeUrl,
                        "linkedEnsembleName" to m.linkedEnsembleName,
                        "linkedEventTitle" to m.linkedEventTitle,
                        "publicationStatus" to m.publicationStatus,
                        "demoRecord" to true,
                        "ownerId" to uid,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                count++
            }

            for ((id, n) in SeedData.demoNews(uid)) {
                batch.set(
                    db.collection("news_articles").document(id),
                    mapOf(
                        "title" to n.title,
                        "summary" to n.summary,
                        "body" to n.body,
                        "tag" to n.tag,
                        "coverImage" to n.coverImage,
                        "publishedDate" to n.publishedDate,
                        "publicationStatus" to n.publicationStatus,
                        "demoRecord" to true,
                        "ownerId" to uid,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                count++
            }

            batch.commit().await()
            logAudit("საწყისი რეგიონების, კატეგორიებისა და დემო მონაცემების ჩატვირთვა", "system", "$count ჩანაწერი")
            Result.success(count)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "seed_batch")
            Result.failure(e)
        }
    }
}
