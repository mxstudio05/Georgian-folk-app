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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.FolkloreEvent
import com.example.data.MediaAssetKeys
import com.example.data.MediaItem
import com.example.data.Region
import com.example.ui.components.DemoBadge
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.FolkloreImage
import com.example.ui.components.FullScreenImageDialog
import com.example.ui.components.PlayOverlayIcon
import com.example.ui.components.YouTubePlayerDialog
import com.example.ui.components.openExternalUrl
import com.example.ui.theme.GeorgianGold
import com.example.ui.theme.GraphiteAbyss
import com.example.ui.theme.SaperaviWine
import com.example.ui.theme.SaperaviWineDeep
import com.example.ui.theme.WarmIvory
import java.util.Calendar

private val georgianMonths = listOf(
    "იანვარი", "თებერვალი", "მარტი", "აპრილი", "მაისი", "ივნისი",
    "ივლისი", "აგვისტო", "სექტემბერი", "ოქტომბერი", "ნოემბერი", "დეკემბერი"
)
private val georgianWeekdays = listOf("ორშ", "სამ", "ოთხ", "ხუთ", "პარ", "შაბ", "კვი")

@Composable
fun EventsScreen(
    events: List<FolkloreEvent>,
    regions: List<Region>,
    onOpenEvent: (String) -> Unit,
    contentPadding: PaddingValues = PaddingValues()
) {
    var viewMode by remember { mutableIntStateOf(0) } // 0 = სია, 1 = კალენდარი
    var selectedType by remember { mutableStateOf<String?>(null) }
    var selectedRegion by remember { mutableStateOf<String?>(null) }
    var selectedDate by remember { mutableStateOf<String?>(null) }

    var calYear by remember { mutableIntStateOf(2026) }
    var calMonth by remember { mutableIntStateOf(12) } // 1..12

    val eventTypes = remember(events) {
        (listOf("ფესტივალი", "კონცერტი", "კონკურსი", "მასტერკლასი") + events.map { it.eventType }).distinct().filter { it.isNotBlank() }
    }

    val filtered = remember(events, selectedType, selectedRegion, selectedDate, viewMode, calYear, calMonth) {
        events.filter { e ->
            val matchType = selectedType == null || e.eventType == selectedType
            val matchRegion = selectedRegion == null || e.regionName == selectedRegion
            val matchDate = if (viewMode == 1 && selectedDate != null) {
                e.eventDate == selectedDate
            } else if (viewMode == 1) {
                e.eventDate.startsWith(String.format("%04d-%02d", calYear, calMonth))
            } else true
            matchType && matchRegion && matchDate
        }
    }

    val datesWithEvents = remember(events) { events.map { it.eventDate }.toSet() }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .testTag("events_screen_list"),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 12.dp,
            bottom = contentPadding.calculateBottomPadding() + 28.dp
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("ფესტივალები და ღონისძიებები", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                    listOf("სიის ხედი", "კალენდარი").forEachIndexed { idx, label ->
                        SegmentedButton(
                            selected = viewMode == idx,
                            onClick = { viewMode = idx; selectedDate = null },
                            shape = SegmentedButtonDefaults.itemShape(idx, 2),
                            label = { Text(label) },
                            modifier = Modifier.testTag("events_mode_$idx")
                        )
                    }
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = selectedType == null,
                            onClick = { selectedType = null },
                            label = { Text("ყველა ტიპი") }
                        )
                    }
                    items(eventTypes) { type ->
                        FilterChip(
                            selected = selectedType == type,
                            onClick = { selectedType = if (selectedType == type) null else type },
                            label = { Text(type) }
                        )
                    }
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = selectedRegion == null,
                            onClick = { selectedRegion = null },
                            label = { Text("ყველა რეგიონი") }
                        )
                    }
                    items(regions, key = { it.id }) { region ->
                        FilterChip(
                            selected = selectedRegion == region.name,
                            onClick = { selectedRegion = if (selectedRegion == region.name) null else region.name },
                            label = { Text(region.name) }
                        )
                    }
                }
            }
        }

        if (viewMode == 1) {
            item(key = "calendar") {
                MonthCalendarCard(
                    year = calYear,
                    month = calMonth,
                    selectedDate = selectedDate,
                    eventDates = datesWithEvents,
                    onPrevMonth = {
                        selectedDate = null
                        if (calMonth == 1) { calMonth = 12; calYear-- } else calMonth--
                    },
                    onNextMonth = {
                        selectedDate = null
                        if (calMonth == 12) { calMonth = 1; calYear++ } else calMonth++
                    },
                    onSelectDate = { d -> selectedDate = if (selectedDate == d) null else d }
                )
            }
        }

        if (filtered.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Filled.CalendarMonth,
                    title = "ღონისძიებები ვერ მოიძებნა",
                    subtitle = if (viewMode == 1) "ამ თვეში ან არჩეულ თარიღზე ღონისძიება არ არის." else "სცადეთ ფილტრების შეცვლა."
                )
            }
        } else {
            items(filtered, key = { it.id }) { evt ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenEvent(evt.id) }
                        .testTag("event_card_${evt.id}"),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Box(Modifier.fillMaxWidth().height(150.dp)) {
                        FolkloreImage(evt.posterImage, evt.title, Modifier.fillMaxSize(), fallbackKey = MediaAssetKeys.FESTIVAL_STAGE)
                        Row(Modifier.padding(10.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Surface(shape = RoundedCornerShape(7.dp), color = SaperaviWineDeep.copy(alpha = 0.92f)) {
                                Text(evt.eventType, style = MaterialTheme.typography.labelSmall, color = WarmIvory, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                            }
                            if (evt.demoRecord) DemoBadge(fullLabel = true)
                        }
                    }
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text(
                            "${evt.eventDate}${if (evt.startTime.isNotBlank()) " · ${evt.startTime}" else ""}${if (evt.endTime.isNotBlank()) "–${evt.endTime}" else ""}",
                            style = MaterialTheme.typography.labelMedium,
                            color = GeorgianGold
                        )
                        Text(evt.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("${evt.regionName}, ${evt.city} · ${evt.venue}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        if (evt.organizer.isNotBlank()) {
                            Text("ორგანიზატორი: ${evt.organizer}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MonthCalendarCard(
    year: Int,
    month: Int,
    selectedDate: String?,
    eventDates: Set<String>,
    onPrevMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onSelectDate: (String) -> Unit
) {
    val calendar = remember(year, month) {
        Calendar.getInstance().apply {
            clear()
            set(year, month - 1, 1)
        }
    }
    val daysInMonth = calendar.getActualMaximum(Calendar.DAY_OF_MONTH)
    // Shift Sunday(1)->6, Monday(2)->0 ... Saturday(7)->5
    val firstDayOffset = (calendar.get(Calendar.DAY_OF_WEEK) + 5) % 7
    val cells = remember(daysInMonth, firstDayOffset) {
        List(firstDayOffset) { null } + (1..daysInMonth).toList()
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onPrevMonth) {
                    Icon(Icons.Filled.ChevronLeft, "წინა თვე")
                }
                Text(
                    "${georgianMonths[(month - 1).coerceIn(0, 11)]} $year",
                    style = MaterialTheme.typography.titleMedium,
                    color = GeorgianGold,
                    fontWeight = FontWeight.Bold
                )
                IconButton(onClick = onNextMonth) {
                    Icon(Icons.Filled.ChevronRight, "შემდეგი თვე")
                }
            }

            Row(Modifier.fillMaxWidth()) {
                georgianWeekdays.forEach { d ->
                    Text(
                        d,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            cells.chunked(7).forEach { week ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    for (i in 0 until 7) {
                        val day = week.getOrNull(i)
                        if (day == null) {
                            Spacer(Modifier.weight(1f).height(40.dp))
                        } else {
                            val iso = String.format("%04d-%02d-%02d", year, month, day)
                            val hasEvt = iso in eventDates
                            val isSelected = selectedDate == iso
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(40.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        when {
                                            isSelected -> GeorgianGold
                                            hasEvt -> SaperaviWine.copy(alpha = 0.35f)
                                            else -> Color.Transparent
                                        }
                                    )
                                    .clickable { onSelectDate(iso) },
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        "$day",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (isSelected) GraphiteAbyss else MaterialTheme.colorScheme.onSurface,
                                        fontWeight = if (hasEvt || isSelected) FontWeight.Bold else FontWeight.Normal
                                    )
                                    if (hasEvt) {
                                        Box(
                                            Modifier
                                                .size(5.dp)
                                                .clip(CircleShape)
                                                .background(if (isSelected) GraphiteAbyss else GeorgianGold)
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
}

@Composable
fun EventDetailScreen(
    event: FolkloreEvent?,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var activeVideo by remember { mutableStateOf<String?>(null) }
    var lightbox by remember { mutableStateOf<String?>(null) }

    if (event == null) {
        Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
            EmptyStateCard(Icons.Filled.CalendarMonth, "ღონისძიება ვერ მოიძებნა", "", "უკან", onBack)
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
        Box(Modifier.fillMaxWidth().height(250.dp)) {
            FolkloreImage(
                event.posterImage,
                event.title,
                Modifier.fillMaxSize().clickable { lightbox = event.posterImage },
                fallbackKey = MediaAssetKeys.FESTIVAL_STAGE
            )
            Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(GraphiteAbyss.copy(alpha = 0.5f), MaterialTheme.colorScheme.background))))
            IconButton(
                onClick = onBack,
                modifier = Modifier.statusBarsPadding().padding(10.dp).size(48.dp).clip(CircleShape).background(GraphiteAbyss.copy(alpha = 0.6f))
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.action_back), tint = WarmIvory)
            }
            Column(Modifier.align(Alignment.BottomStart).padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(shape = RoundedCornerShape(6.dp), color = SaperaviWineDeep) {
                        Text(event.eventType, style = MaterialTheme.typography.labelSmall, color = WarmIvory, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                    }
                    if (event.demoRecord) DemoBadge(fullLabel = true)
                }
                Text(event.title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            }
        }
        Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            DetailCard("თარიღი და ადგილი") {
                InfoRow(Icons.Filled.CalendarMonth, "თარიღი", event.eventDate)
                if (event.startTime.isNotBlank()) {
                    InfoRow(Icons.Filled.Schedule, "დრო", "${event.startTime}${if (event.endTime.isNotBlank()) " – ${event.endTime}" else ""}")
                }
                InfoRow(Icons.Filled.LocationOn, "ადგილი", "${event.venue}, ${event.city} (${event.regionName})")
                if (event.organizer.isNotBlank()) InfoRow(Icons.Filled.Person, "ორგანიზატორი", event.organizer)
                if (event.contactInfo.isNotBlank()) InfoRow(Icons.Filled.Phone, "კონტაქტი", event.contactInfo)
            }
            if (event.description.isNotBlank()) {
                DetailCard("აღწერა") {
                    Text(event.description, style = MaterialTheme.typography.bodyLarge)
                }
            }
            if (event.participatingEnsembles.isNotEmpty()) {
                DetailCard("მონაწილე ანსამბლები") {
                    event.participatingEnsembles.forEach { Text("◆ $it", style = MaterialTheme.typography.bodyMedium) }
                }
            }
            if (event.registrationUrl.isNotBlank()) {
                Button(
                    onClick = { openExternalUrl(context, event.registrationUrl) },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.AutoMirrored.Filled.OpenInNew, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("ბილეთები / რეგისტრაცია")
                }
            }
            if (event.videoLinks.isNotEmpty()) {
                DetailCard("ვიდეოები") {
                    event.videoLinks.forEachIndexed { idx, url ->
                        Button(onClick = { activeVideo = url }, modifier = Modifier.fillMaxWidth()) {
                            Text("ვიდეოს ყურება #${idx + 1} (YouTube)")
                        }
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
    lightbox?.let { FullScreenImageDialog(it, event.title) { lightbox = null } }
    activeVideo?.let { YouTubePlayerDialog(event.title, it) { activeVideo = null } }
}

@Composable
fun MediaGalleryScreen(
    mediaItems: List<MediaItem>,
    contentPadding: PaddingValues = PaddingValues()
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = ფოტოალბომები, 1 = ვიდეოები
    var selectedCategory by remember { mutableStateOf<String?>(null) }
    var activeAlbum by remember { mutableStateOf<MediaItem?>(null) }
    var activeLightbox by remember { mutableStateOf<Pair<String, String>?>(null) }
    var activeVideo by remember { mutableStateOf<MediaItem?>(null) }

    val baseItems = remember(mediaItems, selectedTab) {
        val targetType = if (selectedTab == 0) "photo_album" else "video"
        mediaItems.filter { it.mediaType == targetType }
    }
    val categories = remember(baseItems) { baseItems.map { it.category }.distinct().filter { it.isNotBlank() } }
    val filtered = remember(baseItems, selectedCategory) {
        if (selectedCategory == null) baseItems else baseItems.filter { it.category == selectedCategory }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .testTag("media_gallery_screen"),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 12.dp,
            bottom = contentPadding.calculateBottomPadding() + 28.dp
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("ფოტო და ვიდეოგალერეა", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                    listOf("ფოტოალბომები", "ვიდეოები").forEachIndexed { idx, label ->
                        SegmentedButton(
                            selected = selectedTab == idx,
                            onClick = { selectedTab = idx; selectedCategory = null; activeAlbum = null },
                            shape = SegmentedButtonDefaults.itemShape(idx, 2),
                            label = { Text(label) }
                        )
                    }
                }
                if (categories.isNotEmpty()) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            FilterChip(selected = selectedCategory == null, onClick = { selectedCategory = null }, label = { Text("ყველა") })
                        }
                        items(categories) { cat ->
                            FilterChip(selected = selectedCategory == cat, onClick = { selectedCategory = if (selectedCategory == cat) null else cat }, label = { Text(cat) })
                        }
                    }
                }
            }
        }

        if (activeAlbum != null && selectedTab == 0) {
            val album = activeAlbum!!
            val imgs = (listOf(album.coverImage) + album.imageUrls).filter { it.isNotBlank() }.distinct()
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { activeAlbum = null }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, "ალბომებზე დაბრუნება")
                        }
                        Column(Modifier.weight(1f)) {
                            Text(album.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            if (album.linkedEnsembleName.isNotBlank()) {
                                Text(album.linkedEnsembleName, style = MaterialTheme.typography.labelSmall, color = GeorgianGold)
                            }
                        }
                    }
                    if (album.description.isNotBlank()) {
                        Text(album.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    imgs.chunked(2).forEach { row ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            row.forEach { src ->
                                FolkloreImage(
                                    source = src,
                                    contentDescription = album.title,
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(4f / 3f)
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable { activeLightbox = src to album.title }
                                )
                            }
                            if (row.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        } else if (filtered.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = if (selectedTab == 0) Icons.Filled.PhotoLibrary else Icons.Filled.VideoLibrary,
                    title = if (selectedTab == 0) "ფოტოალბომები არ არის" else "ვიდეოები არ არის",
                    subtitle = "ადმინისტრატორს ან რედაქტორს შეუძლია მედიის დამატება ადმინ პანელიდან."
                )
            }
        } else {
            items(filtered, key = { it.id }) { item ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            if (item.mediaType == "video") activeVideo = item else activeAlbum = item
                        },
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Box(Modifier.fillMaxWidth().height(175.dp)) {
                        FolkloreImage(
                            source = item.coverImage,
                            contentDescription = item.title,
                            fallbackKey = if (item.mediaType == "video") MediaAssetKeys.POLYPHONIC_CHOIR else MediaAssetKeys.HERO_FOLKLORE,
                            modifier = Modifier.fillMaxSize()
                        )
                        if (item.mediaType == "video") {
                            PlayOverlayIcon(Modifier.align(Alignment.Center))
                        }
                        Row(Modifier.padding(10.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Surface(shape = RoundedCornerShape(7.dp), color = GraphiteAbyss.copy(alpha = 0.78f)) {
                                Text(
                                    if (item.mediaType == "video") "YouTube" else "${item.imageUrls.size.coerceAtLeast(1)} ფოტო",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = GeorgianGold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                            if (item.demoRecord) DemoBadge()
                        }
                    }
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(item.category, style = MaterialTheme.typography.labelSmall, color = GeorgianGold)
                        Text(item.title, style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        if (item.linkedEnsembleName.isNotBlank()) {
                            Text("ანსამბლი: ${item.linkedEnsembleName}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        if (item.linkedEventTitle.isNotBlank()) {
                            Text("ღონისძიება: ${item.linkedEventTitle}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }

    activeLightbox?.let { (src, cap) -> FullScreenImageDialog(src, cap) { activeLightbox = null } }
    activeVideo?.let { v -> YouTubePlayerDialog(v.title, v.youtubeUrl) { activeVideo = null } }
}
