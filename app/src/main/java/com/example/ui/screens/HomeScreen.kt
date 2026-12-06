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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Article
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.Choreographer
import com.example.data.Ensemble
import com.example.data.EnsembleCategory
import com.example.data.FolkloreEvent
import com.example.data.MediaAssetKeys
import com.example.data.MediaItem
import com.example.data.NewsArticle
import com.example.data.Organization
import com.example.data.PlatformSetting
import com.example.data.Region
import com.example.data.UserRole
import com.example.ui.components.DemoBadge
import com.example.ui.components.DemoTransparencyNotice
import com.example.ui.components.FolkloreImage
import com.example.ui.components.FullScreenImageDialog
import com.example.ui.components.GoldHairlineDivider
import com.example.ui.components.PlayOverlayIcon
import com.example.ui.components.SectionHeader
import com.example.ui.components.VerifiedBadge
import com.example.ui.components.YouTubePlayerDialog
import com.example.ui.theme.GeorgianGold
import com.example.ui.theme.GraphiteAbyss
import com.example.ui.theme.SaperaviWine
import com.example.ui.theme.SaperaviWineDeep
import com.example.ui.theme.WarmIvory

@Composable
fun HomeScreen(
    settings: PlatformSetting,
    activeRole: UserRole,
    ensembles: List<Ensemble>,
    regions: List<Region>,
    categories: List<EnsembleCategory>,
    choreographers: List<Choreographer>,
    organizations: List<Organization>,
    events: List<FolkloreEvent>,
    mediaItems: List<MediaItem>,
    newsArticles: List<NewsArticle>,
    favoriteIds: Set<String>,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onSubmitSearch: (String) -> Unit,
    onOpenCatalog: () -> Unit,
    onOpenEnsemble: (String) -> Unit,
    onToggleFavorite: (Ensemble) -> Unit,
    onOpenRegions: () -> Unit,
    onOpenRegion: (String) -> Unit,
    onSelectCategory: (String) -> Unit,
    onOpenEvents: () -> Unit,
    onOpenEvent: (String) -> Unit,
    onOpenChoreographers: () -> Unit,
    onOpenChoreographer: (String) -> Unit,
    onOpenOrganizations: () -> Unit,
    onOpenOrganization: (String) -> Unit,
    onOpenMedia: () -> Unit,
    onOpenAddEnsemble: () -> Unit,
    onOpenAdmin: () -> Unit,
    onSeedDemoCatalog: () -> Unit,
    contentPadding: PaddingValues = PaddingValues()
) {
    var activeVideo by remember { mutableStateOf<MediaItem?>(null) }
    var activeLightbox by remember { mutableStateOf<Pair<String, String>?>(null) }
    var activeNews by remember { mutableStateOf<NewsArticle?>(null) }

    val popularEnsembles = remember(ensembles) {
        ensembles.sortedWith(
            compareByDescending<Ensemble> { it.featured }.thenByDescending { it.popularityScore }
        ).take(8)
    }
    val newestEnsembles = remember(ensembles) {
        ensembles.sortedByDescending { it.createdAt?.seconds ?: it.foundedYear }.take(6)
    }
    val videos = remember(mediaItems) { mediaItems.filter { it.mediaType == "video" }.take(6) }
    val photoStories = remember(mediaItems) { mediaItems.filter { it.mediaType == "photo_album" }.take(6) }
    val featuredChoreographers = remember(choreographers) {
        choreographers.sortedByDescending { it.featured }.take(6)
    }
    val q = searchQuery.trim().lowercase()
    val quickMatches = remember(q, ensembles, choreographers, regions) {
        if (q.length < 2) emptyList<Triple<String, String, () -> Unit>>()
        else buildList {
            ensembles.filter {
                it.name.lowercase().contains(q) || it.city.lowercase().contains(q) || it.regionName.lowercase().contains(q)
            }.take(4).forEach { e -> add(Triple(e.name, "ანსამბლი · ${e.regionName}, ${e.city}") { onOpenEnsemble(e.id) }) }
            regions.filter { it.name.lowercase().contains(q) || it.cities.any { c -> c.lowercase().contains(q) } }
                .take(2).forEach { r -> add(Triple(r.name, "რეგიონი") { onOpenRegion(r.id) }) }
            choreographers.filter { it.fullName.lowercase().contains(q) }
                .take(2).forEach { c -> add(Triple(c.fullName, c.specialty) { onOpenChoreographer(c.id) }) }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("home_screen_list"),
        contentPadding = PaddingValues(bottom = contentPadding.calculateBottomPadding() + 28.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        // 1. HERO BANNER
        item(key = "hero") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(355.dp)
            ) {
                FolkloreImage(
                    source = MediaAssetKeys.HERO_FOLKLORE,
                    contentDescription = stringResource(R.string.cd_hero_image),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colorStops = arrayOf(
                                    0.0f to GraphiteAbyss.copy(alpha = 0.55f),
                                    0.45f to GraphiteAbyss.copy(alpha = 0.35f),
                                    0.85f to MaterialTheme.colorScheme.background.copy(alpha = 0.94f),
                                    1.0f to MaterialTheme.colorScheme.background
                                )
                            )
                        )
                )

                // Top Brand Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            modifier = Modifier.size(38.dp),
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFF151517),
                            border = BorderStroke(1.dp, GeorgianGold.copy(alpha = 0.7f))
                        ) {
                            FolkloreImage(
                                source = MediaAssetKeys.EMBLEM,
                                contentDescription = stringResource(R.string.cd_brand_logo),
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "FOLKLORE GEORGIA",
                                style = MaterialTheme.typography.titleSmall,
                                color = WarmIvory,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "კულტურული ეკოსისტემა",
                                style = MaterialTheme.typography.labelSmall,
                                color = GeorgianGold
                            )
                        }
                    }

                    if (activeRole.canEditCatalog()) {
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onOpenAdmin() }
                                .testTag("home_admin_shortcut"),
                            shape = RoundedCornerShape(12.dp),
                            color = SaperaviWineDeep.copy(alpha = 0.9f),
                            border = BorderStroke(1.dp, GeorgianGold.copy(alpha = 0.7f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Shield,
                                    contentDescription = "ადმინ პანელი",
                                    tint = GeorgianGold,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = "ადმინი",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = WarmIvory
                                )
                            }
                        }
                    }
                }

                // Bottom Hero Copy
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Text(
                        text = settings.heroTitle.ifBlank { "FOLKLORE GEORGIA" },
                        style = MaterialTheme.typography.displaySmall,
                        color = WarmIvory,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = settings.heroSlogan.ifBlank { stringResource(R.string.app_slogan) },
                        style = MaterialTheme.typography.titleMedium,
                        color = GeorgianGold
                    )
                    Spacer(Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = onOpenCatalog,
                            modifier = Modifier.testTag("hero_explore_button"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = GeorgianGold,
                                contentColor = GraphiteAbyss
                            )
                        ) {
                            Text("კატალოგი", fontWeight = FontWeight.Bold)
                        }
                        if (settings.submissionsOpen) {
                            OutlinedButton(
                                onClick = onOpenAddEnsemble,
                                modifier = Modifier.testTag("hero_add_ensemble_button"),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, WarmIvory.copy(alpha = 0.7f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = WarmIvory)
                            ) {
                                Icon(Icons.Filled.AddCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(stringResource(R.string.action_add_ensemble))
                            }
                        }
                    }
                }
            }
        }

        // 2. SEARCH BAR + ANNOUNCEMENT + DEMO NOTICE
        item(key = "search_and_notices") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_search_input"),
                    placeholder = {
                        Text(
                            "მოძებნე ანსამბლი, ქალაქი, რეგიონი ან ქორეოგრაფი...",
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    leadingIcon = {
                        Icon(Icons.Filled.Search, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchQueryChange("") }) {
                                Icon(Icons.Filled.Clear, contentDescription = "გასუფთავება")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                        focusedBorderColor = GeorgianGold,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                    ),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { onSubmitSearch(searchQuery) })
                )

                if (quickMatches.isNotEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            quickMatches.forEachIndexed { idx, (title, subtitle, onClick) ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onClick() }
                                        .padding(horizontal = 14.dp, vertical = 11.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        Icons.Filled.Search,
                                        contentDescription = null,
                                        tint = GeorgianGold,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                                if (idx < quickMatches.lastIndex) GoldHairlineDivider()
                            }
                        }
                    }
                }

                if (settings.announcement.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
                        border = BorderStroke(1.dp, SaperaviWine.copy(alpha = 0.5f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Filled.Campaign, contentDescription = null, tint = GeorgianGold, modifier = Modifier.size(18.dp))
                            Text(
                                text = settings.announcement,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                }

                if (settings.demoNoticeVisible && ensembles.any { it.demoRecord }) {
                    DemoTransparencyNotice()
                }

                // Live DB empty CTA for Admin
                if (ensembles.isEmpty() && regions.isEmpty() && activeRole.canModerate()) {
                    Button(
                        onClick = onSeedDemoCatalog,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_seed_button")
                    ) {
                        Icon(Icons.Filled.CloudDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("12 რეგიონის, 14 კატეგორიისა და დემო ჩანაწერების ჩატვირთვა")
                    }
                }
            }
        }

        // 3. POPULAR ENSEMBLES
        if (popularEnsembles.isNotEmpty()) {
            item(key = "popular_ensembles") {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionHeader(
                        title = "პოპულარული ანსამბლები",
                        subtitle = "გამორჩეული პროფილები კატალოგიდან",
                        actionLabel = "ყველა",
                        onActionClick = onOpenCatalog
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        items(popularEnsembles, key = { it.id }) { ensemble ->
                            FeaturedEnsembleCard(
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

        // 4. NEWLY ADDED ENSEMBLES
        if (newestEnsembles.isNotEmpty()) {
            item(key = "newest_ensembles") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(
                        title = "ახლად დამატებული ანსამბლები",
                        actionLabel = "კატალოგი",
                        onActionClick = onOpenCatalog
                    )
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        newestEnsembles.take(3).forEach { ensemble ->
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

        // 5. REGIONS OF GEORGIA (12 REGIONS)
        if (regions.isNotEmpty()) {
            item(key = "regions") {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionHeader(
                        title = "საქართველოს რეგიონები",
                        subtitle = "${regions.size} კუთხე და მუნიციპალიტეტები",
                        actionLabel = "ყველა",
                        onActionClick = onOpenRegions
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(regions, key = { it.id }) { region ->
                            val count = ensembles.count { it.regionId == region.id }
                            Surface(
                                modifier = Modifier
                                    .width(172.dp)
                                    .height(116.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { onOpenRegion(region.id) }
                                    .testTag("home_region_${region.id}"),
                                shape = RoundedCornerShape(16.dp),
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
                                        Modifier
                                            .fillMaxSize()
                                            .background(
                                                Brush.verticalGradient(
                                                    listOf(Color.Transparent, GraphiteAbyss.copy(alpha = 0.88f))
                                                )
                                            )
                                    )
                                    Column(
                                        modifier = Modifier
                                            .align(Alignment.BottomStart)
                                            .padding(12.dp)
                                    ) {
                                        Text(
                                            text = region.name,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = WarmIvory,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "$count ანსამბლი · ${region.cities.size} ქალაქი",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = GeorgianGold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 6. FOLKLORE DIRECTIONS (14 CATEGORIES)
        if (categories.isNotEmpty()) {
            item(key = "categories") {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionHeader(
                        title = "ფოლკლორის მიმართულებები",
                        subtitle = "${categories.size} კატეგორია"
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(categories, key = { it.id }) { cat ->
                            Surface(
                                modifier = Modifier
                                    .width(195.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { onSelectCategory(cat.id) }
                                    .testTag("home_category_${cat.id}"),
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceContainer,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Column(
                                    modifier = Modifier.padding(13.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(RoundedCornerShape(9.dp))
                                            .background(MaterialTheme.colorScheme.secondaryContainer),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.MusicNote,
                                            contentDescription = null,
                                            tint = GeorgianGold,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    Text(
                                        text = cat.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (cat.description.isNotBlank()) {
                                        Text(
                                            text = cat.description,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 7. UPCOMING EVENTS & FESTIVALS
        if (events.isNotEmpty()) {
            item(key = "events") {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionHeader(
                        title = "მოახლოებული ღონისძიებები",
                        subtitle = "ფესტივალები, კონცერტები და მასტერკლასები",
                        actionLabel = "კალენდარი",
                        onActionClick = onOpenEvents
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        items(events.take(5), key = { it.id }) { event ->
                            Card(
                                modifier = Modifier
                                    .width(268.dp)
                                    .clickable { onOpenEvent(event.id) },
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Box(Modifier.height(128.dp).fillMaxWidth()) {
                                    FolkloreImage(
                                        source = event.posterImage,
                                        contentDescription = event.title,
                                        fallbackKey = MediaAssetKeys.FESTIVAL_STAGE,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = SaperaviWineDeep.copy(alpha = 0.92f)
                                        ) {
                                            Text(
                                                event.eventType,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = WarmIvory,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }
                                        if (event.demoRecord) DemoBadge()
                                    }
                                }
                                Column(Modifier.padding(13.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                        Icon(Icons.Filled.CalendarMonth, null, tint = GeorgianGold, modifier = Modifier.size(14.dp))
                                        Text(
                                            "${event.eventDate}${if (event.startTime.isNotBlank()) " · ${event.startTime}" else ""}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = GeorgianGold
                                        )
                                    }
                                    Text(
                                        event.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        "${event.city} · ${event.venue}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 8. FEATURED CHOREOGRAPHERS
        if (featuredChoreographers.isNotEmpty()) {
            item(key = "choreographers") {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionHeader(
                        title = "გამორჩეული ქორეოგრაფები",
                        subtitle = "ქორეოგრაფები, ლოტბარები და ფოლკლორისტები",
                        actionLabel = "ყველა",
                        onActionClick = onOpenChoreographers
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(featuredChoreographers, key = { it.id }) { person ->
                            Surface(
                                modifier = Modifier
                                    .width(176.dp)
                                    .clip(RoundedCornerShape(18.dp))
                                    .clickable { onOpenChoreographer(person.id) },
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.surfaceContainer,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box {
                                        FolkloreImage(
                                            source = person.photoUrl,
                                            contentDescription = person.fullName,
                                            modifier = Modifier
                                                .size(74.dp)
                                                .clip(CircleShape)
                                        )
                                        if (person.demoRecord) {
                                            DemoBadge(modifier = Modifier.align(Alignment.BottomCenter))
                                        }
                                    }
                                    Text(
                                        person.fullName,
                                        style = MaterialTheme.typography.titleSmall,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        person.specialty,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = GeorgianGold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        person.regionName,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 9. VIDEO GALLERY
        if (videos.isNotEmpty()) {
            item(key = "videos") {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionHeader(
                        title = "ვიდეოგალერეა",
                        subtitle = "ჩაშენებული YouTube ჩანაწერები",
                        actionLabel = "მედია",
                        onActionClick = onOpenMedia
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(videos, key = { it.id }) { video ->
                            Card(
                                modifier = Modifier
                                    .width(248.dp)
                                    .clickable { activeVideo = video },
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
                            ) {
                                Box(Modifier.height(132.dp).fillMaxWidth()) {
                                    FolkloreImage(
                                        source = video.coverImage,
                                        contentDescription = video.title,
                                        fallbackKey = MediaAssetKeys.POLYPHONIC_CHOIR,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    PlayOverlayIcon(modifier = Modifier.align(Alignment.Center))
                                    if (video.demoRecord) DemoBadge(Modifier.padding(8.dp))
                                }
                                Column(Modifier.padding(11.dp)) {
                                    Text(video.title, style = MaterialTheme.typography.titleSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                    Text(video.category, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
        }

        // 10. PHOTO STORIES & NEWS
        if (photoStories.isNotEmpty()) {
            item(key = "photo_stories") {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionHeader(
                        title = "ფოტოისტორიები",
                        actionLabel = "ალბომები",
                        onActionClick = onOpenMedia
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(photoStories, key = { it.id }) { album ->
                            Surface(
                                modifier = Modifier
                                    .width(220.dp)
                                    .height(152.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { activeLightbox = album.coverImage to album.title },
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Box(Modifier.fillMaxSize()) {
                                    FolkloreImage(
                                        source = album.coverImage,
                                        contentDescription = album.title,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    Box(
                                        Modifier.fillMaxSize().background(
                                            Brush.verticalGradient(listOf(Color.Transparent, GraphiteAbyss.copy(alpha = 0.88f)))
                                        )
                                    )
                                    Row(
                                        modifier = Modifier.align(Alignment.TopStart).padding(8.dp),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Surface(shape = RoundedCornerShape(6.dp), color = GraphiteAbyss.copy(alpha = 0.72f)) {
                                            Row(Modifier.padding(horizontal = 6.dp, vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
                                                Icon(Icons.Filled.PhotoLibrary, null, tint = GeorgianGold, modifier = Modifier.size(12.dp))
                                                Spacer(Modifier.width(3.dp))
                                                Text("${album.imageUrls.size.coerceAtLeast(1)}", style = MaterialTheme.typography.labelSmall, color = WarmIvory)
                                            }
                                        }
                                        if (album.demoRecord) DemoBadge()
                                    }
                                    Text(
                                        album.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = WarmIvory,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.align(Alignment.BottomStart).padding(11.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (newsArticles.isNotEmpty()) {
            item(key = "news_articles") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(
                        title = "ახალი ამბები და სტატიები",
                        subtitle = "კულტურული ქრონიკა და განცხადებები"
                    )
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        newsArticles.take(3).forEach { article ->
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { activeNews = article },
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surfaceContainer,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    FolkloreImage(
                                        source = article.coverImage,
                                        contentDescription = article.title,
                                        modifier = Modifier
                                            .size(68.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                    )
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.AutoMirrored.Filled.Article, null, tint = GeorgianGold, modifier = Modifier.size(13.dp))
                                            Text("${article.tag} · ${article.publishedDate}", style = MaterialTheme.typography.labelSmall, color = GeorgianGold)
                                            if (article.demoRecord) DemoBadge()
                                        }
                                        Text(article.title, style = MaterialTheme.typography.titleSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                        Text(article.summary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 11. ORGANIZATIONS & CULTURAL CENTERS
        if (organizations.isNotEmpty()) {
            item(key = "organizations") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(
                        title = "ორგანიზაციები და ცენტრები",
                        actionLabel = "ყველა",
                        onActionClick = onOpenOrganizations
                    )
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        organizations.take(3).forEach { org ->
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { onOpenOrganization(org.id) },
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surfaceContainer,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(46.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(MaterialTheme.colorScheme.secondaryContainer),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Filled.AccountBalance, null, tint = GeorgianGold)
                                    }
                                    Column(Modifier.weight(1f)) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                            Text(org.organizationType, style = MaterialTheme.typography.labelSmall, color = GeorgianGold)
                                            if (org.demoRecord) DemoBadge()
                                        }
                                        Text(org.name, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text("${org.regionName}, ${org.city}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 12. ADD ENSEMBLE CALL TO ACTION
        item(key = "cta_add_ensemble") {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.dp, GeorgianGold.copy(alpha = 0.55f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(SaperaviWineDeep, Color(0xFF21161A), Color(0xFF1A1712))
                            )
                        )
                        .padding(22.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "წარმოადგენ ანსამბლს?",
                            style = MaterialTheme.typography.headlineSmall,
                            color = WarmIvory,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "შეავსე ოფიციალური პროფილის ფორმა და გაუგზავნე ადმინისტრაციას. გადამოწმებისა და დამტკიცების შემდეგ თქვენი ანსამბლი გამოჩნდება საქართველოს ერთიან ფოლკლორულ კატალოგში.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = WarmIvory.copy(alpha = 0.85f)
                        )
                        Spacer(Modifier.height(2.dp))
                        Button(
                            onClick = onOpenAddEnsemble,
                            enabled = settings.submissionsOpen,
                            modifier = Modifier.testTag("cta_add_ensemble_button"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = GeorgianGold,
                                contentColor = GraphiteAbyss
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Filled.AddCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                if (settings.submissionsOpen) "დაამატე ანსამბლი" else "განაცხადები დროებით დახურულია",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }

    activeVideo?.let { video ->
        YouTubePlayerDialog(
            title = video.title,
            youtubeUrl = video.youtubeUrl,
            onDismiss = { activeVideo = null }
        )
    }
    activeLightbox?.let { (src, caption) ->
        FullScreenImageDialog(imageSource = src, caption = caption, onDismiss = { activeLightbox = null })
    }
    activeNews?.let { article ->
        NewsArticleDialog(article = article, onDismiss = { activeNews = null })
    }
}

@Composable
fun FeaturedEnsembleCard(
    ensemble: Ensemble,
    isFavorite: Boolean,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .width(262.dp)
            .clickable { onClick() }
            .testTag("ensemble_card_${ensemble.id}"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(152.dp)
        ) {
            FolkloreImage(
                source = ensemble.coverImage,
                contentDescription = ensemble.name,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(listOf(GraphiteAbyss.copy(alpha = 0.25f), Color.Transparent, GraphiteAbyss.copy(alpha = 0.72f)))
                    )
            )
            Row(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(10.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (ensemble.verified) VerifiedBadge(compact = true)
                if (ensemble.demoRecord) DemoBadge()
            }
            IconButton(
                onClick = onToggleFavorite,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(4.dp)
                    .size(48.dp)
                    .testTag("fav_button_${ensemble.id}")
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(GraphiteAbyss.copy(alpha = 0.6f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                        contentDescription = stringResource(R.string.cd_favorite_toggle),
                        tint = if (isFavorite) SaperaviWine else WarmIvory,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Text(
                text = ensemble.categoryName,
                style = MaterialTheme.typography.labelSmall,
                color = GeorgianGold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            )
        }
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = ensemble.name,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Icon(Icons.Filled.LocationOn, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(14.dp))
                Text(
                    text = "${ensemble.regionName}, ${ensemble.city}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun CompactEnsembleRowCard(
    ensemble: Ensemble,
    isFavorite: Boolean,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            FolkloreImage(
                source = ensemble.coverImage,
                contentDescription = ensemble.name,
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(12.dp))
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (ensemble.verified) VerifiedBadge(compact = true)
                    if (ensemble.demoRecord) DemoBadge()
                    if (ensemble.foundedYear > 0) {
                        Text("დაარს. ${ensemble.foundedYear}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Text(ensemble.name, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(ensemble.categoryName, style = MaterialTheme.typography.labelSmall, color = GeorgianGold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("${ensemble.regionName}, ${ensemble.city}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            IconButton(onClick = onToggleFavorite) {
                Icon(
                    imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                    contentDescription = stringResource(R.string.cd_favorite_toggle),
                    tint = if (isFavorite) SaperaviWine else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
