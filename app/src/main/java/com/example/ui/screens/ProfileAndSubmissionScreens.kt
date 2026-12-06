package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Inbox
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.MailOutline
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AccountType
import com.example.data.EnsembleCategory
import com.example.data.FavoriteEnsemble
import com.example.data.MediaAssetKeys
import com.example.data.Region
import com.example.data.Submission
import com.example.data.SubmissionStatus
import com.example.data.SubmissionType
import com.example.data.UserProfile
import com.example.data.UserRole
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.FolkloreImage
import com.example.ui.components.RoleBadge
import com.example.ui.components.StatusChip
import com.example.ui.components.copyPickedPhotoToAppStorage
import com.example.ui.theme.GeorgianGold
import com.example.ui.theme.SaperaviWineDeep
import com.example.ui.theme.WarmIvory

@Composable
fun ProfileScreen(
    profile: UserProfile?,
    activeRole: UserRole,
    darkTheme: Boolean,
    favorites: List<FavoriteEnsemble>,
    ownSubmissions: List<Submission>,
    onToggleTheme: () -> Unit,
    onUpdateProfile: (String, String, String, String, String, AccountType, () -> Unit) -> Unit,
    onOpenEnsemble: (String) -> Unit,
    onOpenAddEnsemble: () -> Unit,
    onOpenContactAdmin: () -> Unit,
    onDeletePendingSubmission: (String, String) -> Unit,
    onOpenAdminPanel: () -> Unit,
    onSignOut: () -> Unit,
    contentPadding: PaddingValues = PaddingValues()
) {
    val context = LocalContext.current
    var showEditDialog by remember { mutableStateOf(false) }
    var subTab by remember { mutableIntStateOf(0) } // 0 = საყვარელები, 1 = განაცხადები

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null && profile != null) {
            val savedPath = copyPickedPhotoToAppStorage(context, uri, maxDim = 512)
            if (savedPath != null) {
                onUpdateProfile(
                    profile.displayName.ifBlank { "მომხმარებელი" },
                    profile.phone,
                    profile.city,
                    profile.bio,
                    savedPath,
                    AccountType.fromKey(profile.accountType)
                ) {}
            }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .testTag("profile_screen"),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 12.dp,
            bottom = contentPadding.calculateBottomPadding() + 28.dp
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("პროფილი", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                TextButton(
                    onClick = onSignOut,
                    modifier = Modifier.testTag("sign_out_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Logout, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(5.dp))
                    Text(stringResource(R.string.auth_sign_out))
                }
            }
        }

        // User Profile Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(76.dp)
                                .clickable {
                                    photoPicker.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                }
                                .testTag("pick_avatar_button")
                        ) {
                            FolkloreImage(
                                source = profile?.photoUrl,
                                contentDescription = "პროფილის ფოტო",
                                fallbackKey = MediaAssetKeys.EMBLEM,
                                modifier = Modifier.fillMaxSize().clip(CircleShape)
                            )
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .size(26.dp)
                                    .clip(CircleShape)
                                    .background(GeorgianGold),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.CameraAlt, "ფოტოს შეცვლა", tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(14.dp))
                            }
                        }
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                profile?.displayName?.ifBlank { "მომხმარებელი" } ?: "იტვირთება...",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                profile?.email.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            RoleBadge(role = activeRole)
                        }
                    }

                    val accType = AccountType.fromKey(profile?.accountType)
                    Text(
                        "ანგარიშის ტიპი: ${accType.labelKa}",
                        style = MaterialTheme.typography.labelMedium,
                        color = GeorgianGold
                    )
                    if (!profile?.bio.isNullOrBlank()) {
                        Text(profile!!.bio, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text(
                        "შენიშვნა: ანგარიშის ტიპის არჩევა ავტომატურად არ ანიჭებს ადმინისტრაციულ უფლებებს. როლები მოწმდება სერვერის მხარეს.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { showEditDialog = true },
                            modifier = Modifier.weight(1f).testTag("edit_profile_button"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Filled.Edit, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(5.dp))
                            Text("რედაქტირება")
                        }
                        Button(
                            onClick = onOpenAddEnsemble,
                            modifier = Modifier.weight(1f).testTag("profile_add_ensemble_button"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Filled.AddCircle, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(5.dp))
                            Text("ანსამბლი+")
                        }
                    }
                }
            }
        }

        // Admin Panel Entry (visible ONLY to Editor / Admin / Super Admin; also strictly enforced in Firestore Rules)
        if (activeRole.canEditCatalog()) {
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .clickable { onOpenAdminPanel() }
                        .testTag("open_admin_panel_button"),
                    shape = RoundedCornerShape(18.dp),
                    color = SaperaviWineDeep,
                    border = BorderStroke(1.2.dp, GeorgianGold.copy(alpha = 0.7f))
                ) {
                    Row(
                        Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(Icons.Filled.Shield, null, tint = GeorgianGold, modifier = Modifier.size(28.dp))
                        Column(Modifier.weight(1f)) {
                            Text("ადმინისტრაციული პანელი", style = MaterialTheme.typography.titleMedium, color = WarmIvory, fontWeight = FontWeight.Bold)
                            Text(activeRole.descriptionKa, style = MaterialTheme.typography.bodySmall, color = WarmIvory.copy(alpha = 0.85f))
                        }
                    }
                }
            }
        }

        // Quick Actions: Contact Admin + Theme Toggle
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                    Row(
                        Modifier.fillMaxWidth().padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(if (darkTheme) Icons.Filled.DarkMode else Icons.Filled.LightMode, null, tint = GeorgianGold)
                            Text("მუქი გრაფიტის თემა", style = MaterialTheme.typography.bodyMedium)
                        }
                        Switch(checked = darkTheme, onCheckedChange = { onToggleTheme() })
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenContactAdmin() }
                            .padding(vertical = 12.dp)
                            .testTag("contact_admin_button"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Filled.MailOutline, null, tint = GeorgianGold)
                        Text("შეტყობინება / შემოთავაზება ადმინისტრაციას", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }

        // Favorites & My Submissions Tabs
        item {
            SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                listOf("საყვარელები (${favorites.size})", "ჩემი განაცხადები (${ownSubmissions.size})").forEachIndexed { idx, label ->
                    SegmentedButton(
                        selected = subTab == idx,
                        onClick = { subTab = idx },
                        shape = SegmentedButtonDefaults.itemShape(idx, 2),
                        label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.labelMedium) }
                    )
                }
            }
        }

        if (subTab == 0) {
            if (favorites.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Filled.Favorite,
                        title = "საყვარელი ანსამბლები არ არის",
                        subtitle = "დააჭირეთ გულის აიქონს კატალოგში სასურველი ანსამბლების შესანახად."
                    )
                }
            } else {
                items(favorites, key = { it.ensembleId }) { fav ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onOpenEnsemble(fav.ensembleId) },
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            FolkloreImage(fav.coverImage, fav.ensembleName, Modifier.size(56.dp).clip(RoundedCornerShape(10.dp)))
                            Column(Modifier.weight(1f)) {
                                Text(fav.ensembleName, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text("${fav.regionName} · ${fav.categoryName}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            Icon(Icons.Filled.Favorite, null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        } else {
            if (ownSubmissions.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Filled.Inbox,
                        title = "განაცხადები არ გაგზავნილა",
                        subtitle = "გამოაგზავნეთ ანსამბლის დამატების ან შესწორების მოთხოვნა.",
                        actionLabel = "დაამატე ანსამბლი",
                        onAction = onOpenAddEnsemble
                    )
                }
            } else {
                items(ownSubmissions, key = { it.id }) { sub ->
                    val status = SubmissionStatus.fromKey(sub.status)
                    val sType = SubmissionType.fromKey(sub.submissionType)
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(sType.labelKa, style = MaterialTheme.typography.labelSmall, color = GeorgianGold)
                                StatusChip(status)
                            }
                            Text(sub.ensembleName, style = MaterialTheme.typography.titleMedium)
                            if (sub.regionName.isNotBlank()) {
                                Text("${sub.regionName}${if (sub.city.isNotBlank()) ", ${sub.city}" else ""}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text(sub.description, style = MaterialTheme.typography.bodySmall, maxLines = 3, overflow = TextOverflow.Ellipsis)
                            if (sub.reviewNote.isNotBlank()) {
                                Surface(shape = RoundedCornerShape(10.dp), color = MaterialTheme.colorScheme.surfaceContainerHigh) {
                                    Text(
                                        "ადმინისტრაციის კომენტარი: ${sub.reviewNote}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = GeorgianGold,
                                        modifier = Modifier.padding(8.dp)
                                    )
                                }
                            }
                            if (status == SubmissionStatus.PENDING) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                    TextButton(onClick = { onDeletePendingSubmission(sub.id, sub.ensembleName) }) {
                                        Icon(Icons.Filled.Delete, null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("გაუქმება")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showEditDialog && profile != null) {
        EditProfileDialog(
            profile = profile,
            onDismiss = { showEditDialog = false },
            onSave = { name, phone, city, bio, accType ->
                onUpdateProfile(name, phone, city, bio, profile.photoUrl, accType) {
                    showEditDialog = false
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EditProfileDialog(
    profile: UserProfile,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, AccountType) -> Unit
) {
    var name by remember { mutableStateOf(profile.displayName) }
    var phone by remember { mutableStateOf(profile.phone) }
    var city by remember { mutableStateOf(profile.city) }
    var bio by remember { mutableStateOf(profile.bio) }
    var accountType by remember { mutableStateOf(AccountType.fromKey(profile.accountType)) }
    var typeExpanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("პროფილის რედაქტირება") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("სახელი და გვარი *") }, singleLine = true)
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("ტელეფონი (პირადი)") }, singleLine = true)
                OutlinedTextField(value = city, onValueChange = { city = it }, label = { Text("ქალაქი") }, singleLine = true)
                ExposedDropdownMenuBox(expanded = typeExpanded, onExpandedChange = { typeExpanded = it }) {
                    OutlinedTextField(
                        value = accountType.labelKa,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("ანგარიშის ტიპი") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(typeExpanded) },
                        modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = typeExpanded, onDismissRequest = { typeExpanded = false }) {
                        AccountType.entries.forEach { t ->
                            DropdownMenuItem(
                                text = { Text(t.labelKa) },
                                onClick = { accountType = t; typeExpanded = false }
                            )
                        }
                    }
                }
                OutlinedTextField(value = bio, onValueChange = { bio = it }, label = { Text("მოკლე ბიოგრაფია") }, minLines = 2, maxLines = 4)
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(name, phone, city, bio, accountType) },
                enabled = name.trim().isNotEmpty()
            ) {
                Text(stringResource(R.string.action_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
        }
    )
}

/**
 * Full form for:
 * - NEW_ENSEMBLE ("დაამატე ანსამბლი" - Section 12)
 * - CORRECTION ("მონაცემების შესწორება" - Section 19)
 * - MESSAGE ("შეტყობინება ადმინისტრაციას" - Section 18)
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubmissionFormScreen(
    initialType: SubmissionType,
    prefillEnsembleName: String = "",
    regions: List<Region>,
    categories: List<EnsembleCategory>,
    isBusy: Boolean,
    onBack: () -> Unit,
    onSubmit: (Submission, () -> Unit) -> Unit
) {
    var submissionType by remember { mutableStateOf(initialType) }
    var ensembleName by remember { mutableStateOf(prefillEnsembleName) }
    var selectedRegion by remember(regions) { mutableStateOf(regions.firstOrNull()) }
    var regionExpanded by remember { mutableStateOf(false) }
    var city by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var selectedCategory by remember(categories) { mutableStateOf(categories.firstOrNull()) }
    var catExpanded by remember { mutableStateOf(false) }
    var foundedYear by remember { mutableStateOf("2010") }
    var memberCount by remember { mutableStateOf("") }
    var leaderName by remember { mutableStateOf("") }
    var chiefChoreographer by remember { mutableStateOf("") }
    var musicalDirector by remember { mutableStateOf("") }
    var contactPerson by remember { mutableStateOf("") }
    var contactPhone by remember { mutableStateOf("") }
    var contactEmail by remember { mutableStateOf("") }
    var socialLink by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
            .testTag("submission_form_screen"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.action_back))
            }
            Text(
                when (submissionType) {
                    SubmissionType.NEW_ENSEMBLE -> "დაამატე ანსამბლი"
                    SubmissionType.CORRECTION -> "შესწორების მოთხოვნა"
                    SubmissionType.MESSAGE -> "შეტყობინება ადმინისტრაციას"
                },
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
        }

        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
            SubmissionType.entries.forEachIndexed { idx, t ->
                SegmentedButton(
                    selected = submissionType == t,
                    onClick = { submissionType = t },
                    shape = SegmentedButtonDefaults.itemShape(idx, SubmissionType.entries.size),
                    label = {
                        Text(
                            when (t) {
                                SubmissionType.NEW_ENSEMBLE -> "ანსამბლი"
                                SubmissionType.CORRECTION -> "შესწორება"
                                SubmissionType.MESSAGE -> "წერილი"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1
                        )
                    }
                )
            }
        }

        OutlinedTextField(
            value = ensembleName,
            onValueChange = { ensembleName = it },
            label = {
                Text(
                    when (submissionType) {
                        SubmissionType.NEW_ENSEMBLE -> "ანსამბლის დასახელება *"
                        SubmissionType.CORRECTION -> "რომელი ჩანაწერის შესწორება გსურთ? *"
                        SubmissionType.MESSAGE -> "თემა *"
                    }
                )
            },
            modifier = Modifier.fillMaxWidth().testTag("submission_title_input"),
            singleLine = true
        )

        if (submissionType == SubmissionType.NEW_ENSEMBLE) {
            if (regions.isNotEmpty()) {
                ExposedDropdownMenuBox(expanded = regionExpanded, onExpandedChange = { regionExpanded = it }) {
                    OutlinedTextField(
                        value = selectedRegion?.name ?: "აირჩიეთ რეგიონი",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("რეგიონი *") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(regionExpanded) },
                        modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = regionExpanded, onDismissRequest = { regionExpanded = false }) {
                        regions.forEach { r ->
                            DropdownMenuItem(text = { Text(r.name) }, onClick = { selectedRegion = r; regionExpanded = false })
                        }
                    }
                }
            }
            OutlinedTextField(value = city, onValueChange = { city = it }, label = { Text("ქალაქი / მუნიციპალიტეტი *") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("მისამართი") }, modifier = Modifier.fillMaxWidth(), singleLine = true)

            if (categories.isNotEmpty()) {
                ExposedDropdownMenuBox(expanded = catExpanded, onExpandedChange = { catExpanded = it }) {
                    OutlinedTextField(
                        value = selectedCategory?.name ?: "აირჩიეთ მიმართულება",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("საქმიანობის მიმართულება *") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(catExpanded) },
                        modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = catExpanded, onDismissRequest = { catExpanded = false }) {
                        categories.forEach { c ->
                            DropdownMenuItem(text = { Text(c.name) }, onClick = { selectedCategory = c; catExpanded = false })
                        }
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = foundedYear,
                    onValueChange = { foundedYear = it.filter(Char::isDigit).take(4) },
                    label = { Text("დაარს. წელი") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                OutlinedTextField(
                    value = memberCount,
                    onValueChange = { memberCount = it.filter(Char::isDigit).take(4) },
                    label = { Text("წევრების რაოდ.") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
            }
            OutlinedTextField(value = leaderName, onValueChange = { leaderName = it }, label = { Text("ხელმძღვანელი") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            OutlinedTextField(value = chiefChoreographer, onValueChange = { chiefChoreographer = it }, label = { Text("მთავარი ქორეოგრაფი") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            OutlinedTextField(value = musicalDirector, onValueChange = { musicalDirector = it }, label = { Text("მუსიკალური ხელმძღვანელი / ლოტბარი") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            OutlinedTextField(value = contactPerson, onValueChange = { contactPerson = it }, label = { Text("საკონტაქტო პირი") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            OutlinedTextField(value = contactPhone, onValueChange = { contactPhone = it }, label = { Text("ტელეფონი") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            OutlinedTextField(value = contactEmail, onValueChange = { contactEmail = it }, label = { Text("ელფოსტა") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            OutlinedTextField(value = socialLink, onValueChange = { socialLink = it }, label = { Text("ვებგვერდი ან სოციალური ბმული") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        }

        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = {
                Text(
                    when (submissionType) {
                        SubmissionType.NEW_ENSEMBLE -> "ანსამბლის ისტორია და აღწერა *"
                        SubmissionType.CORRECTION -> "მიუთითეთ ზუსტი შესწორება და წყარო *"
                        SubmissionType.MESSAGE -> "შეტყობინების ტექსტი *"
                    }
                )
            },
            modifier = Modifier.fillMaxWidth().testTag("submission_desc_input"),
            minLines = 4,
            maxLines = 8
        )

        Text(
            "განაცხადი გაიგზავნება სტატუსით „მოლოდინში“. საჯარო კატალოგში გამოჩნდება მხოლოდ ადმინისტრაციის მიერ გადამოწმებისა და დამტკიცების შემდეგ.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Button(
            onClick = {
                val sub = Submission(
                    submissionType = submissionType.key,
                    ensembleName = ensembleName.trim(),
                    regionId = selectedRegion?.id.orEmpty(),
                    regionName = selectedRegion?.name.orEmpty(),
                    city = city.trim(),
                    address = address.trim(),
                    categoryId = selectedCategory?.id.orEmpty(),
                    categoryName = selectedCategory?.name.orEmpty(),
                    foundedYear = foundedYear.toLongOrNull()?.coerceIn(1800L, 2030L) ?: 2010L,
                    memberCount = memberCount.toLongOrNull()?.coerceIn(0L, 5000L) ?: 0L,
                    leaderName = leaderName.trim(),
                    chiefChoreographer = chiefChoreographer.trim(),
                    musicalDirector = musicalDirector.trim(),
                    contactPerson = contactPerson.trim(),
                    contactPhone = contactPhone.trim(),
                    contactEmail = contactEmail.trim(),
                    socialLink = socialLink.trim(),
                    description = description.trim()
                )
                onSubmit(sub, onBack)
            },
            enabled = !isBusy && ensembleName.trim().length >= 2 && description.trim().length >= 3,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("submit_request_button"),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = GeorgianGold, contentColor = MaterialTheme.colorScheme.onPrimary)
        ) {
            Icon(Icons.AutoMirrored.Filled.Send, null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(if (isBusy) "იგზავნება..." else "განაცხადის გაგზავნა", fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(16.dp))
    }
}
