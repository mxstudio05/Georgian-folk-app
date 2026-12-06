package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.Choreographer
import com.example.data.Ensemble
import com.example.data.MediaAssetKeys
import com.example.data.NewsArticle
import com.example.data.Organization
import com.example.data.Region
import com.example.ui.components.DemoBadge
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.FolkloreImage
import com.example.ui.components.VerifiedBadge
import com.example.ui.components.openExternalUrl
import com.example.ui.theme.GeorgianGold
import com.example.ui.theme.GraphiteAbyss
import com.example.ui.theme.WarmIvory

/**
 * Unified Explore hub containing the 3 secondary catalogs:
 * 0 = რეგიონები (12 regions), 1 = ქორეოგრაფები, 2 = ორგანიზაციები.
 */
@Composable
fun ExploreCatalogsScreen(
    initialTab: Int = 0,
    regions: List<Region>,
    ensembles: List<Ensemble>,
    choreographers: List<Choreographer>,
    organizations: List<Organization>,
    onOpenRegion: (String) -> Unit,
    onOpenChoreographer: (String) -> Unit,
    onOpenOrganization: (String) -> Unit,
    contentPadding: PaddingValues = PaddingValues()
) {
    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab.coerceIn(0, 2)) }
    var search by remember { mutableStateOf("") }
    val q = search.trim().lowercase()

    val tabs = listOf("რეგიონები", "ქორეოგრაფები", "ორგანიზაციები")

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .testTag("explore_catalogs_screen"),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 12.dp,
            bottom = contentPadding.calculateBottomPadding() + 28.dp
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "header") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("კატალოგები", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    tabs.forEachIndexed { idx, label ->
                        SegmentedButton(
                            selected = selectedTab == idx,
                            onClick = { selectedTab = idx; search = "" },
                            shape = SegmentedButtonDefaults.itemShape(index = idx, count = tabs.size),
                            label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.labelMedium) },
                            modifier = Modifier.testTag("explore_tab_$idx")
                        )
                    }
                }
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    leadingIcon = { Icon(Icons.Filled.Search, null, tint = MaterialTheme.colorScheme.primary) },
                    placeholder = {
                        Text(
                            when (selectedTab) {
                                0 -> "მოძებნე რეგიონი ან ქალაქი..."
                                1 -> "მოძებნე ქორეოგრაფი, ლოტბარი, ფოლკლორისტი..."
                                else -> "მოძებნე კულტურის ცენტრი, სკოლა, ფონდი..."
                            }
                        )
                    }
                )
            }
        }

        when (selectedTab) {
            // 12 Georgian Regions
            0 -> {
                val filtered = regions.filter {
                    q.isEmpty() || it.name.lowercase().contains(q) || it.cities.any { c -> c.lowercase().contains(q) }
                }
                if (filtered.isEmpty()) {
                    item {
                        EmptyStateCard(Icons.Filled.Map, "რეგიონები ვერ მოიძებნა", "სცადეთ სხვა საძიებო სიტყვა.")
                    }
                } else {
                    items(filtered, key = { it.id }) { region ->
                        val count = ensembles.count { it.regionId == region.id }
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(132.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .clickable { onOpenRegion(region.id) }
                                .testTag("region_card_${region.id}"),
                            shape = RoundedCornerShape(18.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Box(Modifier.fillMaxSize()) {
                                FolkloreImage(
                                    source = region.coverImage,
                                    contentDescription = region.name,
                                    fallbackKey = MediaAssetKeys.REGION_MOUNTAINS,
                                    modifier = Modifier.fillMaxSize()
                                )
                                Box(
                                    Modifier.fillMaxSize().background(
                                        Brush.horizontalGradient(
                                            listOf(GraphiteAbyss.copy(alpha = 0.9f), GraphiteAbyss.copy(alpha = 0.45f))
                                        )
                                    )
                                )
                                Column(
                                    modifier = Modifier
                                        .align(Alignment.CenterStart)
                                        .padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(region.name, style = MaterialTheme.typography.titleLarge, color = WarmIvory, fontWeight = FontWeight.Bold)
                                    Text(
                                        region.shortDescription,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = WarmIvory.copy(alpha = 0.82f),
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        "$count ანსამბლი · ${region.cities.size} ქალაქი/მუნიციპალიტეტი",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = GeorgianGold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Choreographers, Musical Directors, Lotbars, Folklorists
            1 -> {
                val filtered = choreographers.filter {
                    q.isEmpty() ||
                        it.fullName.lowercase().contains(q) ||
                        it.specialty.lowercase().contains(q) ||
                        it.regionName.lowercase().contains(q) ||
                        it.workplace.lowercase().contains(q)
                }
                if (filtered.isEmpty()) {
                    item {
                        EmptyStateCard(Icons.Filled.Person, "პროფილები ვერ მოიძებნა", "სცადეთ სხვა საძიებო სიტყვა.")
                    }
                } else {
                    items(filtered, key = { it.id }) { person ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .clickable { onOpenChoreographer(person.id) },
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                FolkloreImage(
                                    source = person.photoUrl,
                                    contentDescription = person.fullName,
                                    modifier = Modifier.size(68.dp).clip(CircleShape)
                                )
                                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                        if (person.verified) VerifiedBadge(compact = true)
                                        if (person.demoRecord) DemoBadge()
                                    }
                                    Text(person.fullName, style = MaterialTheme.typography.titleMedium)
                                    Text(person.specialty, style = MaterialTheme.typography.labelMedium, color = GeorgianGold)
                                    Text(
                                        "${person.regionName}${if (person.experienceYears > 0) " · ${person.experienceYears} წ. გამოცდილება" else ""}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Organizations & Cultural Centers
            else -> {
                val filtered = organizations.filter {
                    q.isEmpty() ||
                        it.name.lowercase().contains(q) ||
                        it.organizationType.lowercase().contains(q) ||
                        it.regionName.lowercase().contains(q) ||
                        it.city.lowercase().contains(q)
                }
                if (filtered.isEmpty()) {
                    item {
                        EmptyStateCard(Icons.Filled.AccountBalance, "ორგანიზაციები ვერ მოიძებნა", "სცადეთ სხვა საძიებო სიტყვა.")
                    }
                } else {
                    items(filtered, key = { it.id }) { org ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .clickable { onOpenOrganization(org.id) },
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                FolkloreImage(
                                    source = org.coverImage,
                                    contentDescription = org.name,
                                    fallbackKey = MediaAssetKeys.FESTIVAL_STAGE,
                                    modifier = Modifier.size(68.dp).clip(RoundedCornerShape(14.dp))
                                )
                                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Text(org.organizationType, style = MaterialTheme.typography.labelSmall, color = GeorgianGold)
                                        if (org.demoRecord) DemoBadge()
                                    }
                                    Text(org.name, style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                    Text("${org.regionName}, ${org.city}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RegionDetailScreen(
    region: Region?,
    ensembles: List<Ensemble>,
    favoriteIds: Set<String>,
    onBack: () -> Unit,
    onOpenEnsemble: (String) -> Unit,
    onToggleFavorite: (Ensemble) -> Unit
) {
    if (region == null) {
        Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
            EmptyStateCard(Icons.Filled.Map, "რეგიონი ვერ მოიძებნა", "", "უკან", onBack)
        }
        return
    }
    var selectedCity by remember { mutableStateOf<String?>(null) }
    val regionEnsembles = remember(ensembles, region.id, selectedCity) {
        ensembles.filter { e ->
            e.regionId == region.id && (selectedCity == null || e.city.equals(selectedCity, ignoreCase = true))
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding(),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Box(Modifier.fillMaxWidth().height(230.dp)) {
                FolkloreImage(region.coverImage, region.name, Modifier.fillMaxSize(), fallbackKey = MediaAssetKeys.REGION_MOUNTAINS)
                Box(
                    Modifier.fillMaxSize().background(
                        Brush.verticalGradient(listOf(GraphiteAbyss.copy(alpha = 0.55f), Color.Transparent, MaterialTheme.colorScheme.background))
                    )
                )
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.statusBarsPadding().padding(10.dp).size(48.dp).clip(CircleShape).background(GraphiteAbyss.copy(alpha = 0.55f))
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.action_back), tint = WarmIvory)
                }
                Column(Modifier.align(Alignment.BottomStart).padding(16.dp)) {
                    Text(region.name, style = MaterialTheme.typography.headlineLarge, color = WarmIvory, fontWeight = FontWeight.Bold)
                    Text("${regionEnsembles.size} ანსამბლი", style = MaterialTheme.typography.labelLarge, color = GeorgianGold)
                }
            }
        }
        item {
            Text(
                region.shortDescription,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
        if (region.cities.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        "ქალაქები და მუნიციპალიტეტები",
                        style = MaterialTheme.typography.labelLarge,
                        color = GeorgianGold,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item {
                            FilterChip(
                                selected = selectedCity == null,
                                onClick = { selectedCity = null },
                                label = { Text("ყველა") }
                            )
                        }
                        items(region.cities) { city ->
                            FilterChip(
                                selected = selectedCity == city,
                                onClick = { selectedCity = if (selectedCity == city) null else city },
                                label = { Text(city) }
                            )
                        }
                    }
                }
            }
        }
        if (regionEnsembles.isEmpty()) {
            item {
                Box(Modifier.padding(horizontal = 16.dp)) {
                    EmptyStateCard(
                        icon = Icons.Filled.Groups,
                        title = "ანსამბლები ჯერ არ არის",
                        subtitle = if (selectedCity != null) "$selectedCity — ჩანაწერი ჯერ არ დამატებულა." else "ამ რეგიონში ჩანაწერი ჯერ არ დამატებულა."
                    )
                }
            }
        } else {
            items(regionEnsembles, key = { it.id }) { ensemble ->
                Box(Modifier.padding(horizontal = 16.dp)) {
                    CompactEnsembleRowCard(
                        ensemble = ensemble,
                        isFavorite = ensemble.id in favoriteIds,
                        onClick = { onOpenEnsemble(ensemble.id) },
                        onToggleFavorite = { onToggleFavorite(ensemble) }
                    )
                }
            }
        }
    }
}

@Composable
fun ChoreographerDetailScreen(
    person: Choreographer?,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    if (person == null) {
        Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
            EmptyStateCard(Icons.Filled.Person, "პროფილი ვერ მოიძებნა", "", "უკან", onBack)
        }
        return
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.action_back))
        }
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            FolkloreImage(person.photoUrl, person.fullName, Modifier.size(118.dp).clip(CircleShape))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (person.verified) VerifiedBadge()
                if (person.demoRecord) DemoBadge(fullLabel = true)
            }
            Text(person.fullName, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text(person.specialty, style = MaterialTheme.typography.titleSmall, color = GeorgianGold)
        }
        if (person.biography.isNotBlank()) {
            DetailCard("ბიოგრაფია") {
                Text(person.biography, style = MaterialTheme.typography.bodyLarge)
            }
        }
        DetailCard("პროფესიული ინფორმაცია") {
            InfoRow(Icons.Filled.LocationOn, "რეგიონი / ქალაქი", "${person.regionName}${if (person.city.isNotBlank()) ", ${person.city}" else ""}")
            if (person.workplace.isNotBlank()) InfoRow(Icons.Filled.Work, "სამუშაო ადგილი", person.workplace)
            if (person.experienceYears > 0) InfoRow(Icons.Filled.Person, "გამოცდილება", "${person.experienceYears} წელი")
        }
        if (person.linkedEnsembles.isNotEmpty()) {
            DetailCard("დაკავშირებული ანსამბლები") {
                person.linkedEnsembles.forEach { Text("◆ $it", style = MaterialTheme.typography.bodyMedium) }
            }
        }
        if (person.awards.isNotEmpty()) {
            DetailCard("ჯილდოები") {
                person.awards.forEach { Text("◆ $it", style = MaterialTheme.typography.bodyMedium) }
            }
        }
        if (person.contactPublic && (person.contactPhone.isNotBlank() || person.contactEmail.isNotBlank())) {
            DetailCard("საჯარო კონტაქტი") {
                if (person.contactPhone.isNotBlank()) {
                    Box(Modifier.clickable { openExternalUrl(context, "tel:${person.contactPhone}") }) {
                        InfoRow(Icons.Filled.Phone, "ტელეფონი", person.contactPhone)
                    }
                }
                if (person.contactEmail.isNotBlank()) {
                    Box(Modifier.clickable { openExternalUrl(context, "mailto:${person.contactEmail}") }) {
                        InfoRow(Icons.Filled.Email, "ელფოსტა", person.contactEmail)
                    }
                }
            }
        }
    }
}

@Composable
fun OrganizationDetailScreen(
    org: Organization?,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    if (org == null) {
        Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
            EmptyStateCard(Icons.Filled.AccountBalance, "ორგანიზაცია ვერ მოიძებნა", "", "უკან", onBack)
        }
        return
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(Modifier.fillMaxWidth().height(210.dp)) {
            FolkloreImage(org.coverImage, org.name, Modifier.fillMaxSize(), fallbackKey = MediaAssetKeys.FESTIVAL_STAGE)
            Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(GraphiteAbyss.copy(alpha = 0.5f), MaterialTheme.colorScheme.background))))
            IconButton(
                onClick = onBack,
                modifier = Modifier.statusBarsPadding().padding(10.dp).size(48.dp).clip(CircleShape).background(GraphiteAbyss.copy(alpha = 0.55f))
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.action_back), tint = WarmIvory)
            }
            Column(Modifier.align(Alignment.BottomStart).padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (org.verified) VerifiedBadge()
                    if (org.demoRecord) DemoBadge(fullLabel = true)
                }
                Text(org.organizationType, style = MaterialTheme.typography.labelMedium, color = GeorgianGold)
                Text(org.name, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            }
        }
        Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (org.description.isNotBlank()) {
                DetailCard("ორგანიზაციის შესახებ") {
                    Text(org.description, style = MaterialTheme.typography.bodyLarge)
                }
            }
            DetailCard("მისამართი და კონტაქტი") {
                InfoRow(Icons.Filled.LocationOn, "ლოკაცია", "${org.regionName}, ${org.city}")
                if (org.address.isNotBlank()) InfoRow(Icons.Filled.LocationOn, "მისამართი", org.address)
                if (org.contactPhone.isNotBlank()) InfoRow(Icons.Filled.Phone, "ტელეფონი", org.contactPhone)
                if (org.contactEmail.isNotBlank()) InfoRow(Icons.Filled.Email, "ელფოსტა", org.contactEmail)
                if (org.website.isNotBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Button(onClick = { openExternalUrl(context, org.website) }) {
                        Icon(Icons.Filled.Language, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("ვებგვერდის გახსნა")
                    }
                }
            }
            if (org.linkedEnsembles.isNotEmpty()) {
                DetailCard("დაკავშირებული ანსამბლები") {
                    org.linkedEnsembles.forEach { Text("◆ $it", style = MaterialTheme.typography.bodyMedium) }
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
fun NewsArticleDialog(article: NewsArticle, onDismiss: () -> Unit) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
            border = BorderStroke(1.dp, GeorgianGold.copy(alpha = 0.45f))
        ) {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                Box(Modifier.fillMaxWidth().height(180.dp)) {
                    FolkloreImage(article.coverImage, article.title, Modifier.fillMaxSize(), fallbackKey = MediaAssetKeys.FESTIVAL_STAGE)
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.align(Alignment.TopEnd).padding(8.dp).clip(CircleShape).background(GraphiteAbyss.copy(alpha = 0.65f))
                    ) {
                        Icon(Icons.Filled.Close, stringResource(R.string.action_close), tint = WarmIvory)
                    }
                }
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("${article.tag} · ${article.publishedDate}", style = MaterialTheme.typography.labelMedium, color = GeorgianGold)
                        if (article.demoRecord) DemoBadge(fullLabel = true)
                    }
                    Text(article.title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Text(article.body, style = MaterialTheme.typography.bodyLarge)
                    Spacer(Modifier.height(6.dp))
                    Button(onClick = onDismiss, modifier = Modifier.align(Alignment.End)) {
                        Text(stringResource(R.string.action_close))
                    }
                }
            }
        }
    }
}
