package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Inbox
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AuditLog
import com.example.data.Choreographer
import com.example.data.Ensemble
import com.example.data.EnsembleCategory
import com.example.data.FolkloreEvent
import com.example.data.MediaItem
import com.example.data.NewsArticle
import com.example.data.Organization
import com.example.data.PlatformSetting
import com.example.data.Region
import com.example.data.RoleAssignment
import com.example.data.Submission
import com.example.data.SubmissionStatus
import com.example.data.SubmissionType
import com.example.data.UserProfile
import com.example.data.UserRole
import com.example.ui.components.DemoBadge
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.RoleBadge
import com.example.ui.components.StatusChip
import com.example.ui.components.VerifiedBadge
import com.example.ui.theme.GeorgianGold
import com.example.ui.theme.StatusApproved
import com.example.ui.theme.StatusPending
import com.example.ui.theme.StatusRejected
import java.text.SimpleDateFormat
import java.util.Locale

private val adminTabs = listOf(
    "Dashboard",
    "ანსამბლები",
    "განაცხადები",
    "მომხმარებლები",
    "ქორეოგრაფები",
    "ორგანიზაციები",
    "ღონისძიებები",
    "მედია",
    "რეგიონები",
    "კატეგორიები",
    "სტატიები",
    "პარამეტრები",
    "ისტორია"
)

@Composable
fun AdminPanelScreen(
    activeRole: UserRole,
    settings: PlatformSetting,
    ensembles: List<Ensemble>,
    submissions: List<Submission>,
    users: List<UserProfile>,
    roleAssignments: List<RoleAssignment>,
    choreographers: List<Choreographer>,
    organizations: List<Organization>,
    events: List<FolkloreEvent>,
    mediaItems: List<MediaItem>,
    regions: List<Region>,
    categories: List<EnsembleCategory>,
    newsArticles: List<NewsArticle>,
    auditLogs: List<AuditLog>,
    onBack: () -> Unit,
    onSeedDemo: () -> Unit,
    onSaveEnsemble: (String?, Ensemble, () -> Unit) -> Unit,
    onDeleteEnsemble: (String, String) -> Unit,
    onModerateSubmission: (Submission, SubmissionStatus, String, Boolean, () -> Unit) -> Unit,
    onDeleteSubmission: (String, String) -> Unit,
    onAssignRole: (String, String, UserRole) -> Unit,
    onSaveChoreographer: (String?, Choreographer, () -> Unit) -> Unit,
    onDeleteChoreographer: (String, String) -> Unit,
    onSaveOrganization: (String?, Organization, () -> Unit) -> Unit,
    onDeleteOrganization: (String, String) -> Unit,
    onSaveEvent: (String?, FolkloreEvent, () -> Unit) -> Unit,
    onDeleteEvent: (String, String) -> Unit,
    onSaveMedia: (String?, MediaItem, () -> Unit) -> Unit,
    onDeleteMedia: (String, String) -> Unit,
    onSaveRegion: (String?, Region, () -> Unit) -> Unit,
    onDeleteRegion: (String, String) -> Unit,
    onSaveCategory: (String?, EnsembleCategory, () -> Unit) -> Unit,
    onDeleteCategory: (String, String) -> Unit,
    onSaveNews: (String?, NewsArticle, () -> Unit) -> Unit,
    onDeleteNews: (String, String) -> Unit,
    onSaveSettings: (String, String, String, Boolean, Boolean, () -> Unit) -> Unit
) {
    if (!activeRole.canEditCatalog()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .statusBarsPadding()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            EmptyStateCard(
                icon = Icons.Filled.Lock,
                title = "წვდომა აკრძალულია",
                subtitle = "ადმინისტრაციული პანელი ხელმისაწვდომია მხოლოდ რედაქტორის, ადმინისტრატორისა და სუპერ ადმინისტრატორისთვის. უფლებები მოწმდება სერვერის მხარეს.",
                actionLabel = "უკან დაბრუნება",
                onAction = onBack
            )
        }
        return
    }

    var selectedTab by remember { mutableIntStateOf(0) }
    var editingEnsemble by remember { mutableStateOf<Pair<String?, Ensemble>?>(null) }
    var editingChoreographer by remember { mutableStateOf<Pair<String?, Choreographer>?>(null) }
    var editingOrg by remember { mutableStateOf<Pair<String?, Organization>?>(null) }
    var editingEvent by remember { mutableStateOf<Pair<String?, FolkloreEvent>?>(null) }
    var editingMedia by remember { mutableStateOf<Pair<String?, MediaItem>?>(null) }
    var editingRegion by remember { mutableStateOf<Pair<String?, Region>?>(null) }
    var editingCategory by remember { mutableStateOf<Pair<String?, EnsembleCategory>?>(null) }
    var editingNews by remember { mutableStateOf<Pair<String?, NewsArticle>?>(null) }
    var reviewingSubmission by remember { mutableStateOf<Submission?>(null) }
    var pendingDelete by remember { mutableStateOf<Pair<String, () -> Unit>?>(null) }

    val publishedCount = remember(ensembles) { ensembles.count { it.publicationStatus == "published" } }
    val pendingSubCount = remember(submissions) { submissions.count { it.status == SubmissionStatus.PENDING.key || it.status == SubmissionStatus.IN_REVIEW.key } }
    val roleMap = remember(roleAssignments) { roleAssignments.associateBy { it.userId } }
    val dateFmt = remember { SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("admin_panel_screen")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.action_back))
                }
                Column {
                    Text("ADMIN PANEL", style = MaterialTheme.typography.titleMedium, color = GeorgianGold, fontWeight = FontWeight.Bold)
                    Text("მართვის ცენტრი", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            RoleBadge(activeRole, modifier = Modifier.padding(end = 8.dp))
        }

        ScrollableTabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            contentColor = MaterialTheme.colorScheme.primary,
            edgePadding = 12.dp
        ) {
            adminTabs.forEachIndexed { idx, label ->
                val badge = if (idx == 2 && pendingSubCount > 0) " ($pendingSubCount)" else ""
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    text = { Text("$label$badge", style = MaterialTheme.typography.labelLarge) },
                    modifier = Modifier.testTag("admin_tab_$idx")
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (selectedTab) {
                // 0. DASHBOARD
                0 -> {
                    item {
                        Text("რეალური სტატისტიკა (Firestore)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(4.dp))
                        val demoCount = ensembles.count { it.demoRecord }
                        if (demoCount > 0) {
                            Text(
                                "შენიშვნა: $demoCount ანსამბლი მონიშნულია როგორც საცდელი (დემო) ჩანაწერი.",
                                style = MaterialTheme.typography.labelSmall,
                                color = GeorgianGold
                            )
                        }
                    }
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                AdminKpiCard("სულ ანსამბლები", "${ensembles.size}", Modifier.weight(1f))
                                AdminKpiCard("გამოქვეყნებული", "$publishedCount", Modifier.weight(1f), StatusApproved)
                            }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                AdminKpiCard("მოლოდინში განაცხ.", "$pendingSubCount", Modifier.weight(1f), StatusPending)
                                AdminKpiCard("მომხმარებლები", "${users.size}", Modifier.weight(1f))
                            }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                AdminKpiCard("ქორეოგრაფები", "${choreographers.size}", Modifier.weight(1f))
                                AdminKpiCard("ორგანიზაციები", "${organizations.size}", Modifier.weight(1f))
                            }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                AdminKpiCard("ღონისძიებები", "${events.size}", Modifier.weight(1f))
                                AdminKpiCard("მედია ჩანაწერები", "${mediaItems.size}", Modifier.weight(1f))
                            }
                        }
                    }
                    if (activeRole.canModerate()) {
                        item {
                            OutlinedButton(
                                onClick = onSeedDemo,
                                modifier = Modifier.fillMaxWidth().testTag("admin_seed_demo_button"),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Filled.CloudDownload, null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("საწყისი 12 რეგიონის, 14 კატეგორიისა და დემო ბაზის შევსება")
                            }
                        }
                    }
                    if (auditLogs.isNotEmpty()) {
                        item {
                            Text("ბოლო აქტივობები", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                        items(auditLogs.take(5), key = { it.id }) { log ->
                            AuditLogRow(log, dateFmt)
                        }
                    }
                }

                // 1. ENSEMBLES CRUD
                1 -> {
                    item {
                        AdminSectionBar("ანსამბლების მართვა (${ensembles.size})", "ახალი ანსამბლი") {
                            editingEnsemble = null to Ensemble(
                                regionId = regions.firstOrNull()?.id ?: "tbilisi",
                                regionName = regions.firstOrNull()?.name ?: "თბილისი",
                                categoryId = categories.firstOrNull()?.id ?: "folklore",
                                categoryName = categories.firstOrNull()?.name ?: "ფოლკლორული ანსამბლი",
                                demoRecord = false
                            )
                        }
                    }
                    items(ensembles, key = { it.id }) { ens ->
                        AdminItemCard(
                            title = ens.name,
                            subtitle = "${ens.regionName}, ${ens.city} · ${ens.categoryName} · [${ens.publicationStatus}]",
                            badges = {
                                if (ens.verified) VerifiedBadge(compact = true)
                                if (ens.demoRecord) DemoBadge()
                            },
                            onEdit = { editingEnsemble = ens.id to ens },
                            onDelete = if (activeRole.canModerate()) {
                                { pendingDelete = ens.name to { onDeleteEnsemble(ens.id, ens.name) } }
                            } else null
                        )
                    }
                }

                // 2. SUBMISSIONS REVIEW
                2 -> {
                    if (!activeRole.canModerate()) {
                        item { EmptyStateCard(Icons.Filled.Lock, "მხოლოდ ადმინისტრატორისთვის", "განაცხადების დამტკიცება შეუძლია Admin / Super Admin როლს.") }
                    } else if (submissions.isEmpty()) {
                        item { EmptyStateCard(Icons.Filled.Inbox, "განაცხადები არ არის", "ახალი მოთხოვნები აქ გამოჩნდება.") }
                    } else {
                        items(submissions, key = { it.id }) { sub ->
                            val status = SubmissionStatus.fromKey(sub.status)
                            val sType = SubmissionType.fromKey(sub.submissionType)
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surfaceContainer,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Text("${sType.labelKa} · ${sub.submitterName}", style = MaterialTheme.typography.labelSmall, color = GeorgianGold)
                                        StatusChip(status)
                                    }
                                    Text(sub.ensembleName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    if (sub.regionName.isNotBlank()) {
                                        Text("${sub.regionName}, ${sub.city} · ${sub.categoryName}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Text(sub.description, style = MaterialTheme.typography.bodySmall, maxLines = 4, overflow = TextOverflow.Ellipsis)
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                        TextButton(onClick = { pendingDelete = sub.ensembleName to { onDeleteSubmission(sub.id, sub.ensembleName) } }) {
                                            Text("წაშლა", color = StatusRejected)
                                        }
                                        Spacer(Modifier.width(6.dp))
                                        Button(onClick = { reviewingSubmission = sub }) {
                                            Text("განხილვა")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // 3. USERS & ROLES (Super Admin manages roles)
                3 -> {
                    if (!activeRole.canModerate()) {
                        item { EmptyStateCard(Icons.Filled.Lock, "მხოლოდ ადმინისტრატორისთვის", "მომხმარებლების სია დაცულია.") }
                    } else {
                        item {
                            Text(
                                if (activeRole.canManageRoles()) "მომხმარებლები და როლების მინიჭება (${users.size})"
                                else "მომხმარებლების სია (${users.size}) — როლების შეცვლა მხოლოდ Super Admin-ს შეუძლია",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        items(users, key = { it.userId }) { u ->
                            val currentRole = roleMap[u.userId]?.let { UserRole.fromKey(it.role) } ?: UserRole.fromKey(u.assignedRole)
                            var menuOpen by remember { mutableStateOf(false) }
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceContainer,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Row(
                                    Modifier.padding(12.dp).fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(u.displayName, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(u.email, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Spacer(Modifier.height(2.dp))
                                        RoleBadge(currentRole)
                                    }
                                    if (activeRole.canManageRoles()) {
                                        Box {
                                            OutlinedButton(onClick = { menuOpen = true }, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)) {
                                                Text("როლი", style = MaterialTheme.typography.labelMedium)
                                            }
                                            DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                                                UserRole.entries.forEach { r ->
                                                    DropdownMenuItem(
                                                        text = { Text(r.labelKa) },
                                                        onClick = {
                                                            menuOpen = false
                                                            onAssignRole(u.userId, u.email, r)
                                                        }
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // 4. CHOREOGRAPHERS CRUD
                4 -> {
                    item {
                        AdminSectionBar("ქორეოგრაფები და ხელმძღვ. (${choreographers.size})", "დამატება") {
                            editingChoreographer = null to Choreographer(demoRecord = false)
                        }
                    }
                    items(choreographers, key = { it.id }) { p ->
                        AdminItemCard(
                            title = p.fullName,
                            subtitle = "${p.specialty} · ${p.regionName}",
                            badges = { if (p.demoRecord) DemoBadge() },
                            onEdit = { editingChoreographer = p.id to p },
                            onDelete = if (activeRole.canModerate()) { { pendingDelete = p.fullName to { onDeleteChoreographer(p.id, p.fullName) } } } else null
                        )
                    }
                }

                // 5. ORGANIZATIONS CRUD
                5 -> {
                    item {
                        AdminSectionBar("ორგანიზაციები (${organizations.size})", "დამატება") {
                            editingOrg = null to Organization(demoRecord = false)
                        }
                    }
                    items(organizations, key = { it.id }) { o ->
                        AdminItemCard(
                            title = o.name,
                            subtitle = "${o.organizationType} · ${o.regionName}, ${o.city}",
                            badges = { if (o.demoRecord) DemoBadge() },
                            onEdit = { editingOrg = o.id to o },
                            onDelete = if (activeRole.canModerate()) { { pendingDelete = o.name to { onDeleteOrganization(o.id, o.name) } } } else null
                        )
                    }
                }

                // 6. EVENTS CRUD
                6 -> {
                    item {
                        AdminSectionBar("ღონისძიებები (${events.size})", "დამატება") {
                            editingEvent = null to FolkloreEvent(eventDate = "2026-12-28", demoRecord = false)
                        }
                    }
                    items(events, key = { it.id }) { e ->
                        AdminItemCard(
                            title = e.title,
                            subtitle = "${e.eventDate} · ${e.eventType} · ${e.city}",
                            badges = { if (e.demoRecord) DemoBadge() },
                            onEdit = { editingEvent = e.id to e },
                            onDelete = if (activeRole.canModerate()) { { pendingDelete = e.title to { onDeleteEvent(e.id, e.title) } } } else null
                        )
                    }
                }

                // 7. MEDIA CRUD
                7 -> {
                    item {
                        AdminSectionBar("მედია და ალბომები (${mediaItems.size})", "დამატება") {
                            editingMedia = null to MediaItem(demoRecord = false)
                        }
                    }
                    items(mediaItems, key = { it.id }) { m ->
                        AdminItemCard(
                            title = m.title,
                            subtitle = "${if (m.mediaType == "video") "ვიდეო" else "ალბომი"} · ${m.category}",
                            badges = { if (m.demoRecord) DemoBadge() },
                            onEdit = { editingMedia = m.id to m },
                            onDelete = if (activeRole.canModerate()) { { pendingDelete = m.title to { onDeleteMedia(m.id, m.title) } } } else null
                        )
                    }
                }

                // 8. REGIONS CRUD
                8 -> {
                    item {
                        AdminSectionBar("რეგიონები და ქალაქები (${regions.size})", if (activeRole.canModerate()) "დამატება" else null) {
                            editingRegion = null to Region(sortOrder = (regions.size + 1).toLong())
                        }
                    }
                    items(regions, key = { it.id }) { r ->
                        AdminItemCard(
                            title = r.name,
                            subtitle = "${r.cities.size} ქალაქი/მუნიციპალიტეტი · ${if (r.active) "აქტიური" else "დამალული"}",
                            onEdit = if (activeRole.canModerate()) { { editingRegion = r.id to r } } else null,
                            onDelete = if (activeRole.canModerate()) { { pendingDelete = r.name to { onDeleteRegion(r.id, r.name) } } } else null
                        )
                    }
                }

                // 9. CATEGORIES CRUD
                9 -> {
                    item {
                        AdminSectionBar("კატეგორიები (${categories.size})", if (activeRole.canModerate()) "დამატება" else null) {
                            editingCategory = null to EnsembleCategory(sortOrder = (categories.size + 1).toLong())
                        }
                    }
                    items(categories, key = { it.id }) { c ->
                        AdminItemCard(
                            title = c.name,
                            subtitle = "${c.description.ifBlank { "—" }} · ${if (c.active) "აქტიური" else "დამალული"}",
                            onEdit = if (activeRole.canModerate()) { { editingCategory = c.id to c } } else null,
                            onDelete = if (activeRole.canModerate()) { { pendingDelete = c.name to { onDeleteCategory(c.id, c.name) } } } else null
                        )
                    }
                }

                // 10. NEWS ARTICLES CRUD
                10 -> {
                    item {
                        AdminSectionBar("სტატიები და სიახლეები (${newsArticles.size})", "დამატება") {
                            editingNews = null to NewsArticle(publishedDate = "2026-12-06", demoRecord = false)
                        }
                    }
                    items(newsArticles, key = { it.id }) { n ->
                        AdminItemCard(
                            title = n.title,
                            subtitle = "${n.tag} · ${n.publishedDate}",
                            badges = { if (n.demoRecord) DemoBadge() },
                            onEdit = { editingNews = n.id to n },
                            onDelete = if (activeRole.canModerate()) { { pendingDelete = n.title to { onDeleteNews(n.id, n.title) } } } else null
                        )
                    }
                }

                // 11. HOME CONTENT & SYSTEM SETTINGS
                11 -> {
                    if (!activeRole.canModerate()) {
                        item { EmptyStateCard(Icons.Filled.Lock, "მხოლოდ ადმინისტრატორისთვის", "სისტემური პარამეტრების შეცვლა შეუძლია Admin / Super Admin როლს.") }
                    } else {
                        item {
                            HomeSettingsEditorCard(settings = settings, onSave = onSaveSettings)
                        }
                    }
                }

                // 12. AUDIT LOG HISTORY
                else -> {
                    if (!activeRole.canModerate()) {
                        item { EmptyStateCard(Icons.Filled.Lock, "მხოლოდ ადმინისტრატორისთვის", "აქტივობის ისტორია დაცულია.") }
                    } else if (auditLogs.isEmpty()) {
                        item { EmptyStateCard(Icons.Filled.History, "ისტორია ცარიელია", "ადმინისტრაციული მოქმედებები ავტომატურად ჩაიწერება აქ.") }
                    } else {
                        items(auditLogs, key = { it.id }) { log ->
                            AuditLogRow(log, dateFmt)
                        }
                    }
                }
            }
        }
    }

    // Active Editor Dialogs
    editingEnsemble?.let { (id, ens) ->
        EnsembleEditorDialog(
            initial = ens,
            regions = regions,
            categories = categories,
            onDismiss = { editingEnsemble = null },
            onSave = { updated -> onSaveEnsemble(id, updated) { editingEnsemble = null } }
        )
    }
    editingChoreographer?.let { (id, p) ->
        ChoreographerEditorDialog(
            initial = p,
            onDismiss = { editingChoreographer = null },
            onSave = { updated -> onSaveChoreographer(id, updated) { editingChoreographer = null } }
        )
    }
    editingOrg?.let { (id, o) ->
        OrganizationEditorDialog(
            initial = o,
            onDismiss = { editingOrg = null },
            onSave = { updated -> onSaveOrganization(id, updated) { editingOrg = null } }
        )
    }
    editingEvent?.let { (id, e) ->
        EventEditorDialog(
            initial = e,
            onDismiss = { editingEvent = null },
            onSave = { updated -> onSaveEvent(id, updated) { editingEvent = null } }
        )
    }
    editingMedia?.let { (id, m) ->
        MediaEditorDialog(
            initial = m,
            onDismiss = { editingMedia = null },
            onSave = { updated -> onSaveMedia(id, updated) { editingMedia = null } }
        )
    }
    editingRegion?.let { (id, r) ->
        RegionEditorDialog(
            initial = r,
            onDismiss = { editingRegion = null },
            onSave = { updated -> onSaveRegion(id, updated) { editingRegion = null } }
        )
    }
    editingCategory?.let { (id, c) ->
        CategoryEditorDialog(
            initial = c,
            onDismiss = { editingCategory = null },
            onSave = { updated -> onSaveCategory(id, updated) { editingCategory = null } }
        )
    }
    editingNews?.let { (id, n) ->
        NewsEditorDialog(
            initial = n,
            onDismiss = { editingNews = null },
            onSave = { updated -> onSaveNews(id, updated) { editingNews = null } }
        )
    }
    reviewingSubmission?.let { sub ->
        SubmissionReviewDialog(
            submission = sub,
            onDismiss = { reviewingSubmission = null },
            onApply = { status, note, publish ->
                onModerateSubmission(sub, status, note, publish) { reviewingSubmission = null }
            }
        )
    }
    pendingDelete?.let { (label, action) ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("წაშლის დადასტურება") },
            text = { Text("ნამდვილად გსურთ წაშალოთ „$label“? მოქმედება შეუქცევადია.") },
            confirmButton = {
                Button(onClick = { action(); pendingDelete = null }) { Text("წაშლა") }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) { Text("გაუქმება") }
            }
        )
    }
}

@Composable
private fun AdminKpiCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    accent: androidx.compose.ui.graphics.Color = GeorgianGold
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(Modifier.padding(14.dp)) {
            Text(value, style = MaterialTheme.typography.headlineMedium, color = accent, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun AdminSectionBar(title: String, addLabel: String?, onAdd: () -> Unit) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
        if (addLabel != null) {
            Button(onClick = onAdd, contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp), shape = RoundedCornerShape(10.dp)) {
                Icon(Icons.Filled.Add, null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(addLabel, style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

@Composable
private fun AdminItemCard(
    title: String,
    subtitle: String,
    badges: @Composable (() -> Unit)? = null,
    onEdit: (() -> Unit)? = null,
    onDelete: (() -> Unit)? = null
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            Modifier.padding(12.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                if (badges != null) {
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) { badges() }
                }
                Text(title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
            if (onEdit != null) {
                IconButton(onClick = onEdit) {
                    Icon(Icons.Filled.Edit, "რედაქტირება", tint = GeorgianGold, modifier = Modifier.size(19.dp))
                }
            }
            if (onDelete != null) {
                IconButton(onClick = onDelete) {
                    Icon(Icons.Filled.Delete, "წაშლა", tint = StatusRejected, modifier = Modifier.size(19.dp))
                }
            }
        }
    }
}

@Composable
private fun AuditLogRow(log: AuditLog, fmt: SimpleDateFormat) {
    val timeText = log.createdAt?.toDate()?.let { fmt.format(it) } ?: "ახლახან"
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(Modifier.padding(11.dp).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(log.action, style = MaterialTheme.typography.labelMedium, color = GeorgianGold)
                Text(timeText, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text(log.targetTitle, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text("ავტორი: ${log.actorName} (${log.targetType})", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun HomeSettingsEditorCard(
    settings: PlatformSetting,
    onSave: (String, String, String, Boolean, Boolean, () -> Unit) -> Unit
) {
    var title by remember(settings) { mutableStateOf(settings.heroTitle) }
    var slogan by remember(settings) { mutableStateOf(settings.heroSlogan) }
    var announcement by remember(settings) { mutableStateOf(settings.announcement) }
    var demoNotice by remember(settings) { mutableStateOf(settings.demoNoticeVisible) }
    var submissionsOpen by remember(settings) { mutableStateOf(settings.submissionsOpen) }

    DetailCard("მთავარი გვერდის კონტენტი და სისტემური პარამეტრები") {
        OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Hero სათაური") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        OutlinedTextField(value = slogan, onValueChange = { slogan = it }, label = { Text("მთავარი სლოგანი") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        OutlinedTextField(value = announcement, onValueChange = { announcement = it }, label = { Text("ზედა განცხადების ტექსტი") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("დემო მონაცემების შეტყობინება", style = MaterialTheme.typography.bodySmall)
            Switch(checked = demoNotice, onCheckedChange = { demoNotice = it })
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("ანსამბლის განაცხადების მიღება", style = MaterialTheme.typography.bodySmall)
            Switch(checked = submissionsOpen, onCheckedChange = { submissionsOpen = it })
        }
        Button(
            onClick = { onSave(title, slogan, announcement, demoNotice, submissionsOpen) {} },
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Filled.Save, null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text("პარამეტრების შენახვა")
        }
    }
}

@Composable
private fun SubmissionReviewDialog(
    submission: Submission,
    onDismiss: () -> Unit,
    onApply: (SubmissionStatus, String, Boolean) -> Unit
) {
    var status by remember { mutableStateOf(SubmissionStatus.fromKey(submission.status)) }
    var note by remember { mutableStateOf(submission.reviewNote) }
    var publishToCatalog by remember {
        mutableStateOf(submission.submissionType == SubmissionType.NEW_ENSEMBLE.key)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("განაცხადის განხილვა") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(submission.ensembleName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text("გამომგზავნი: ${submission.submitterName} (${submission.submitterEmail})", style = MaterialTheme.typography.labelSmall)
                if (submission.contactPhone.isNotBlank()) Text("ტელ: ${submission.contactPhone}", style = MaterialTheme.typography.labelSmall)
                Text(submission.description, style = MaterialTheme.typography.bodySmall)
                Text("აირჩიეთ სტატუსი:", style = MaterialTheme.typography.labelMedium, color = GeorgianGold)
                SubmissionStatus.entries.forEach { st ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = status == st, onCheckedChange = { status = st })
                        Text(st.labelKa, style = MaterialTheme.typography.bodySmall)
                    }
                }
                if (status == SubmissionStatus.APPROVED && submission.submissionType == SubmissionType.NEW_ENSEMBLE.key) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = publishToCatalog, onCheckedChange = { publishToCatalog = it })
                        Text("ავტომატურად გამოქვეყნდეს საჯარო კატალოგში", style = MaterialTheme.typography.labelSmall, color = StatusApproved)
                    }
                }
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("კომენტარი მომხმარებლისთვის") },
                    minLines = 2
                )
            }
        },
        confirmButton = {
            Button(onClick = { onApply(status, note, publishToCatalog) }) { Text("შენახვა") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("გაუქმება") }
        }
    )
}
