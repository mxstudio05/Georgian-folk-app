package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.HistoryEdu
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.Ensemble
import com.example.data.FolkloreEvent
import com.example.data.MediaAssetKeys
import com.example.ui.components.DemoBadge
import com.example.ui.components.DemoTransparencyNotice
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.FolkloreImage
import com.example.ui.components.FullScreenImageDialog
import com.example.ui.components.PlayOverlayIcon
import com.example.ui.components.VerifiedBadge
import com.example.ui.components.YouTubePlayerDialog
import com.example.ui.components.openExternalUrl
import com.example.ui.components.shareEnsembleText
import com.example.ui.theme.GeorgianGold
import com.example.ui.theme.GraphiteAbyss
import com.example.ui.theme.SaperaviWine
import com.example.ui.theme.WarmIvory

private val ensembleTabs = listOf(
    "ინფორმაცია",
    "ისტორია",
    "ფოტოები",
    "ვიდეოები",
    "ხელმძღვანელობა",
    "მიღწევები",
    "ღონისძიებები",
    "კონტაქტი"
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EnsembleDetailScreen(
    ensemble: Ensemble?,
    relatedEvents: List<FolkloreEvent>,
    isFavorite: Boolean,
    onBack: () -> Unit,
    onToggleFavorite: (Ensemble) -> Unit,
    onRequestCorrection: (Ensemble) -> Unit,
    onOpenEvent: (String) -> Unit
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) }
    var lightboxImage by remember { mutableStateOf<String?>(null) }
    var activeVideoUrl by remember { mutableStateOf<String?>(null) }

    if (ensemble == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .statusBarsPadding()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            EmptyStateCard(
                icon = Icons.Filled.Groups,
                title = "ანსამბლი ვერ მოიძებნა",
                subtitle = "შესაძლოა პროფილი წაიშალა ან ჯერ არ არის გამოქვეყნებული.",
                actionLabel = "უკან დაბრუნება",
                onAction = onBack
            )
        }
        return
    }

    val photos = remember(ensemble) {
        buildList {
            if (ensemble.coverImage.isNotBlank()) add(ensemble.coverImage)
            addAll(ensemble.galleryImages)
        }.distinct()
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
            .testTag("ensemble_detail_screen"),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        item(key = "hero") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(290.dp)
            ) {
                FolkloreImage(
                    source = ensemble.coverImage,
                    contentDescription = ensemble.name,
                    modifier = Modifier
                        .fillMaxSize()
                        .clickable { lightboxImage = ensemble.coverImage }
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    GraphiteAbyss.copy(alpha = 0.6f),
                                    Color.Transparent,
                                    MaterialTheme.colorScheme.background.copy(alpha = 0.96f),
                                    MaterialTheme.colorScheme.background
                                )
                            )
                        )
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(GraphiteAbyss.copy(alpha = 0.55f))
                            .testTag("detail_back_button")
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.action_back),
                            tint = WarmIvory
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        IconButton(
                            onClick = { shareEnsembleText(context, ensemble) },
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(GraphiteAbyss.copy(alpha = 0.55f))
                                .testTag("detail_share_button")
                        ) {
                            Icon(Icons.Filled.Share, contentDescription = stringResource(R.string.action_share), tint = WarmIvory)
                        }
                        IconButton(
                            onClick = { onToggleFavorite(ensemble) },
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(GraphiteAbyss.copy(alpha = 0.55f))
                                .testTag("detail_fav_button")
                        ) {
                            Icon(
                                imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                contentDescription = stringResource(R.string.cd_favorite_toggle),
                                tint = if (isFavorite) SaperaviWine else WarmIvory
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        modifier = Modifier.size(60.dp),
                        shape = RoundedCornerShape(15.dp),
                        color = Color(0xFF151517),
                        border = BorderStroke(1.2.dp, GeorgianGold)
                    ) {
                        FolkloreImage(
                            source = ensemble.logoKey.ifBlank { MediaAssetKeys.EMBLEM },
                            contentDescription = "${ensemble.name} ლოგო",
                            fallbackKey = MediaAssetKeys.EMBLEM,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            if (ensemble.verified) VerifiedBadge()
                            if (ensemble.demoRecord) DemoBadge(fullLabel = true)
                        }
                        Text(
                            text = ensemble.name,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${ensemble.categoryName} · ${ensemble.regionName}, ${ensemble.city}",
                            style = MaterialTheme.typography.bodySmall,
                            color = GeorgianGold
                        )
                    }
                }
            }
        }

        if (ensemble.demoRecord) {
            item(key = "demo_banner") {
                DemoTransparencyNotice(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                    text = "ეს არის საცდელი (დემო) პროფილი. თუ წარმოადგენთ რეალურ ანსამბლს, გამოიყენეთ „შესწორების მოთხოვნა“ ან „დაამატე ანსამბლი“."
                )
            }
        }

        // 8 MANDATORY PROFILE TABS (Section 4)
        item(key = "tabs") {
            ScrollableTabRow(
                selectedTabIndex = selectedTab,
                containerColor = MaterialTheme.colorScheme.background,
                contentColor = MaterialTheme.colorScheme.primary,
                edgePadding = 12.dp
            ) {
                ensembleTabs.forEachIndexed { idx, label ->
                    Tab(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        text = {
                            Text(
                                label,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (selectedTab == idx) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        modifier = Modifier.testTag("ensemble_tab_$idx")
                    )
                }
            }
        }

        item(key = "tab_content") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                when (selectedTab) {
                    // 0. ინფორმაცია
                    0 -> {
                        if (ensemble.shortDescription.isNotBlank()) {
                            DetailCard("მოკლე აღწერა") {
                                Text(ensemble.shortDescription, style = MaterialTheme.typography.bodyLarge)
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            StatTile("დაარსების წელი", if (ensemble.foundedYear > 0) ensemble.foundedYear.toString() else "—", Modifier.weight(1f))
                            StatTile("მონაწილეები", if (ensemble.memberCount > 0) "${ensemble.memberCount}" else "—", Modifier.weight(1f))
                        }
                        DetailCard("ძირითადი მონაცემები") {
                            InfoRow(Icons.Filled.LocationOn, "რეგიონი", ensemble.regionName)
                            InfoRow(Icons.Filled.LocationOn, "ქალაქი / მუნიციპალიტეტი", ensemble.city)
                            if (ensemble.address.isNotBlank()) InfoRow(Icons.Filled.LocationOn, "მისამართი", ensemble.address)
                            InfoRow(Icons.Filled.Groups, "მიმართულება", ensemble.categoryName)
                            if (ensemble.ageGroups.isNotEmpty()) {
                                Spacer(Modifier.height(6.dp))
                                Text("ასაკობრივი ჯგუფები", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    ensemble.ageGroups.forEach { group ->
                                        AssistChip(onClick = {}, label = { Text(group, style = MaterialTheme.typography.labelSmall) })
                                    }
                                }
                            }
                        }
                        OutlinedButton(
                            onClick = { onRequestCorrection(ensemble) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("request_correction_button"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Filled.Flag, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("მონაცემების შესწორების მოთხოვნა")
                        }
                    }

                    // 1. ისტორია
                    1 -> {
                        if (ensemble.history.isBlank()) {
                            EmptyStateCard(Icons.Filled.HistoryEdu, "ისტორია არ არის შევსებული", "ანსამბლის წარმომადგენელს შეუძლია გამოაგზავნოს განახლება.")
                        } else {
                            DetailCard("ანსამბლის ისტორია") {
                                Text(ensemble.history, style = MaterialTheme.typography.bodyLarge)
                            }
                        }
                    }

                    // 2. ფოტოები
                    2 -> {
                        if (photos.isEmpty()) {
                            EmptyStateCard(Icons.Filled.PhotoLibrary, "ფოტოები არ არის", "ფოტოალბომი მალე დაემატება.")
                        } else {
                            photos.chunked(2).forEach { row ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    row.forEach { img ->
                                        FolkloreImage(
                                            source = img,
                                            contentDescription = ensemble.name,
                                            modifier = Modifier
                                                .weight(1f)
                                                .aspectRatio(4f / 3f)
                                                .clip(RoundedCornerShape(14.dp))
                                                .clickable { lightboxImage = img }
                                        )
                                    }
                                    if (row.size == 1) Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                    }

                    // 3. ვიდეოები
                    3 -> {
                        if (ensemble.videoLinks.isEmpty()) {
                            EmptyStateCard(Icons.Filled.VideoLibrary, "ვიდეოები არ არის", "YouTube ჩანაწერები ჯერ არ დამატებულა.")
                        } else {
                            ensemble.videoLinks.forEachIndexed { idx, url ->
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable { activeVideoUrl = url },
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainer,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                ) {
                                    Box(Modifier.height(170.dp).fillMaxWidth()) {
                                        FolkloreImage(
                                            source = ensemble.coverImage,
                                            contentDescription = "ვიდეო ${idx + 1}",
                                            modifier = Modifier.fillMaxSize()
                                        )
                                        PlayOverlayIcon(Modifier.align(Alignment.Center))
                                        Text(
                                            text = "ვიდეო #${idx + 1} · YouTube",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = WarmIvory,
                                            modifier = Modifier
                                                .align(Alignment.BottomStart)
                                                .background(GraphiteAbyss.copy(alpha = 0.7f))
                                                .fillMaxWidth()
                                                .padding(10.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 4. ხელმძღვანელობა
                    4 -> {
                        DetailCard("შემოქმედებითი ხელმძღვანელობა") {
                            InfoRow(Icons.Filled.Person, "ხელმძღვანელი", ensemble.leaderName.ifBlank { "მითითებული არ არის" })
                            InfoRow(Icons.Filled.Person, "მთავარი ქორეოგრაფი", ensemble.chiefChoreographer.ifBlank { "მითითებული არ არის" })
                            InfoRow(Icons.Filled.Person, "მუსიკალური ხელმძღვანელი", ensemble.musicalDirector.ifBlank { "მითითებული არ არის" })
                            if (ensemble.choreographers.isNotEmpty()) {
                                Spacer(Modifier.height(6.dp))
                                Text("ქორეოგრაფები:", style = MaterialTheme.typography.labelMedium, color = GeorgianGold)
                                ensemble.choreographers.forEach { name ->
                                    Text("• $name", style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }
                    }

                    // 5. მიღწევები
                    5 -> {
                        if (ensemble.achievements.isEmpty() && ensemble.awards.isEmpty() && ensemble.festivals.isEmpty()) {
                            EmptyStateCard(Icons.Filled.EmojiEvents, "მიღწევები არ არის დამატებული", "ჯილდოები და ფესტივალები ჯერ არ მითითებულა.")
                        } else {
                            if (ensemble.awards.isNotEmpty()) {
                                DetailCard("ჯილდოები") {
                                    ensemble.awards.forEach { BulletLine(it) }
                                }
                            }
                            if (ensemble.achievements.isNotEmpty()) {
                                DetailCard("მიღწევები") {
                                    ensemble.achievements.forEach { BulletLine(it) }
                                }
                            }
                            if (ensemble.festivals.isNotEmpty()) {
                                DetailCard("ფესტივალებში მონაწილეობა") {
                                    ensemble.festivals.forEach { BulletLine(it) }
                                }
                            }
                        }
                    }

                    // 6. ღონისძიებები
                    6 -> {
                        if (relatedEvents.isEmpty()) {
                            EmptyStateCard(Icons.Filled.CalendarMonth, "დაგეგმილი ღონისძიებები არ არის", "ამ ანსამბლთან დაკავშირებული აქტიური ღონისძიება ვერ მოიძებნა.")
                        } else {
                            relatedEvents.forEach { evt ->
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable { onOpenEvent(evt.id) },
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainer,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                ) {
                                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text("${evt.eventDate} · ${evt.eventType}", style = MaterialTheme.typography.labelMedium, color = GeorgianGold)
                                        Text(evt.title, style = MaterialTheme.typography.titleMedium)
                                        Text("${evt.city}, ${evt.venue}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    }

                    // 7. კონტაქტი
                    7 -> {
                        DetailCard("საკონტაქტო ინფორმაცია") {
                            if (ensemble.contactPerson.isNotBlank()) InfoRow(Icons.Filled.Person, "საკონტაქტო პირი", ensemble.contactPerson)
                            if (ensemble.contactPhone.isNotBlank()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { openExternalUrl(context, "tel:${ensemble.contactPhone}") }
                                        .padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    InfoRow(Icons.Filled.Phone, "ტელეფონი", ensemble.contactPhone)
                                }
                            }
                            if (ensemble.contactEmail.isNotBlank()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { openExternalUrl(context, "mailto:${ensemble.contactEmail}") }
                                        .padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    InfoRow(Icons.Filled.Email, "ელფოსტა", ensemble.contactEmail)
                                }
                            }
                            if (ensemble.address.isNotBlank()) InfoRow(Icons.Filled.LocationOn, "მისამართი", ensemble.address)
                        }

                        val socials = listOf(
                            "ვებგვერდი" to ensemble.website,
                            "Facebook" to ensemble.facebookUrl,
                            "Instagram" to ensemble.instagramUrl,
                            "TikTok" to ensemble.tiktokUrl,
                            "YouTube" to ensemble.youtubeUrl
                        ).filter { it.second.isNotBlank() }

                        if (socials.isNotEmpty()) {
                            DetailCard("სოციალური ქსელები და ბმულები") {
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    socials.forEach { (label, url) ->
                                        Button(
                                            onClick = { openExternalUrl(context, url) },
                                            shape = RoundedCornerShape(10.dp),
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                                        ) {
                                            Icon(Icons.Filled.Language, null, modifier = Modifier.size(15.dp))
                                            Spacer(Modifier.width(5.dp))
                                            Text(label)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    lightboxImage?.let { img ->
        FullScreenImageDialog(imageSource = img, caption = ensemble.name, onDismiss = { lightboxImage = null })
    }
    activeVideoUrl?.let { url ->
        YouTubePlayerDialog(title = ensemble.name, youtubeUrl = url, onDismiss = { activeVideoUrl = null })
    }
}

@Composable
internal fun DetailCard(title: String, content: @Composable () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = GeorgianGold,
                fontWeight = FontWeight.SemiBold
            )
            content()
        }
    }
}

@Composable
private fun StatTile(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, style = MaterialTheme.typography.headlineSmall, color = GeorgianGold, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
internal fun InfoRow(icon: ImageVector, label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(icon, contentDescription = null, tint = GeorgianGold, modifier = Modifier.padding(top = 2.dp).size(17.dp))
        Column {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun BulletLine(text: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Top) {
        Text("◆", color = GeorgianGold, style = MaterialTheme.typography.bodySmall)
        Text(text, style = MaterialTheme.typography.bodyMedium)
    }
}
