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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.Ensemble
import com.example.data.EnsembleCategory
import com.example.data.EnsembleSortOption
import com.example.data.Region
import com.example.ui.components.DemoBadge
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.FolkloreImage
import com.example.ui.components.VerifiedBadge
import com.example.ui.theme.GeorgianGold
import com.example.ui.theme.GraphiteAbyss
import com.example.ui.theme.SaperaviWine
import com.example.ui.theme.WarmIvory
import com.example.viewmodel.CatalogFilterState

@Composable
fun EnsemblesCatalogScreen(
    ensembles: List<Ensemble>,
    regions: List<Region>,
    categories: List<EnsembleCategory>,
    filterState: CatalogFilterState,
    favoriteIds: Set<String>,
    onUpdateFilter: ((CatalogFilterState) -> CatalogFilterState) -> Unit,
    onLoadMore: () -> Unit,
    onOpenEnsemble: (String) -> Unit,
    onToggleFavorite: (Ensemble) -> Unit,
    onOpenAddEnsemble: () -> Unit,
    contentPadding: PaddingValues = PaddingValues()
) {
    var showSortMenu by remember { mutableStateOf(false) }
    var showFiltersExpanded by remember { mutableStateOf(false) }

    val selectedRegion = remember(regions, filterState.selectedRegionId) {
        regions.firstOrNull { it.id == filterState.selectedRegionId }
    }
    val visibleEnsembles = remember(ensembles, filterState.pageSize) {
        ensembles.take(filterState.pageSize)
    }
    val hasActiveFilters = filterState.query.isNotBlank() ||
        filterState.selectedRegionId != null ||
        filterState.selectedCity != null ||
        filterState.selectedCategoryId != null ||
        filterState.verifiedOnly ||
        filterState.hideDemo

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .testTag("ensembles_catalog_list"),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 12.dp,
            bottom = contentPadding.calculateBottomPadding() + 28.dp
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(key = "header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "ანსამბლების კატალოგი",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "ნაპოვნია ${ensembles.size} გამოქვეყნებული ანსამბლი",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Button(
                    onClick = onOpenAddEnsemble,
                    modifier = Modifier.testTag("catalog_add_ensemble_button"),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("დამატება", style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        item(key = "search_controls") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = filterState.query,
                    onValueChange = { q -> onUpdateFilter { it.copy(query = q) } },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("catalog_search_input"),
                    placeholder = { Text("ძიება სახელით, რეგიონით, ქალაქით, ქორეოგრაფით...") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
                    trailingIcon = {
                        if (filterState.query.isNotEmpty()) {
                            IconButton(onClick = { onUpdateFilter { it.copy(query = "") } }) {
                                Icon(Icons.Filled.Clear, contentDescription = "გასუფთავება")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer
                    )
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilterChip(
                        selected = showFiltersExpanded || hasActiveFilters,
                        onClick = { showFiltersExpanded = !showFiltersExpanded },
                        label = { Text("ფილტრები") },
                        leadingIcon = { Icon(Icons.Filled.FilterList, null, modifier = Modifier.size(16.dp)) },
                        modifier = Modifier.testTag("catalog_toggle_filters")
                    )

                    Box {
                        FilterChip(
                            selected = filterState.sortOption != EnsembleSortOption.POPULAR,
                            onClick = { showSortMenu = true },
                            label = { Text(filterState.sortOption.labelKa, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            leadingIcon = { Icon(Icons.AutoMirrored.Filled.Sort, null, modifier = Modifier.size(16.dp)) }
                        )
                        DropdownMenu(expanded = showSortMenu, onDismissRequest = { showSortMenu = false }) {
                            EnsembleSortOption.entries.forEach { option ->
                                DropdownMenuItem(
                                    text = { Text(option.labelKa) },
                                    onClick = {
                                        onUpdateFilter { it.copy(sortOption = option) }
                                        showSortMenu = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(Modifier.weight(1f))

                    if (hasActiveFilters) {
                        TextButton(onClick = { onUpdateFilter { CatalogFilterState() } }) {
                            Text("გასუფთავება", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }

                // Region chips always easy to scroll
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = filterState.selectedRegionId == null,
                            onClick = { onUpdateFilter { it.copy(selectedRegionId = null, selectedCity = null) } },
                            label = { Text("ყველა რეგიონი") }
                        )
                    }
                    items(regions, key = { it.id }) { region ->
                        FilterChip(
                            selected = filterState.selectedRegionId == region.id,
                            onClick = {
                                onUpdateFilter {
                                    val next = if (it.selectedRegionId == region.id) null else region.id
                                    it.copy(selectedRegionId = next, selectedCity = null)
                                }
                            },
                            label = { Text(region.name) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        )
                    }
                }

                if (selectedRegion != null && selectedRegion.cities.isNotEmpty()) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        item {
                            FilterChip(
                                selected = filterState.selectedCity == null,
                                onClick = { onUpdateFilter { it.copy(selectedCity = null) } },
                                label = { Text("ყველა ქალაქი") }
                            )
                        }
                        items(selectedRegion.cities) { city ->
                            FilterChip(
                                selected = filterState.selectedCity == city,
                                onClick = {
                                    onUpdateFilter {
                                        it.copy(selectedCity = if (it.selectedCity == city) null else city)
                                    }
                                },
                                label = { Text(city) }
                            )
                        }
                    }
                }

                if (showFiltersExpanded || filterState.selectedCategoryId != null) {
                    Text(
                        "მიმართულებები",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            FilterChip(
                                selected = filterState.selectedCategoryId == null,
                                onClick = { onUpdateFilter { it.copy(selectedCategoryId = null) } },
                                label = { Text("ყველა კატეგორია") }
                            )
                        }
                        items(categories, key = { it.id }) { cat ->
                            FilterChip(
                                selected = filterState.selectedCategoryId == cat.id,
                                onClick = {
                                    onUpdateFilter {
                                        it.copy(selectedCategoryId = if (it.selectedCategoryId == cat.id) null else cat.id)
                                    }
                                },
                                label = { Text(cat.name) }
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = filterState.verifiedOnly,
                            onClick = { onUpdateFilter { it.copy(verifiedOnly = !it.verifiedOnly) } },
                            label = { Text("მხოლოდ დადასტურებული") },
                            leadingIcon = { Icon(Icons.Filled.Verified, null, modifier = Modifier.size(15.dp)) }
                        )
                        FilterChip(
                            selected = filterState.hideDemo,
                            onClick = { onUpdateFilter { it.copy(hideDemo = !it.hideDemo) } },
                            label = { Text("დემოების დამალვა") }
                        )
                    }
                }
            }
        }

        if (visibleEnsembles.isEmpty()) {
            item(key = "empty") {
                EmptyStateCard(
                    icon = Icons.Filled.Groups,
                    title = "ანსამბლი ვერ მოიძებნა",
                    subtitle = if (hasActiveFilters) {
                        "შეცვალეთ ძიების პარამეტრები ან გაასუფთავეთ ფილტრები."
                    } else {
                        "კატალოგში გამოქვეყნებული ანსამბლები ჯერ არ არის. გამოაგზავნეთ პირველი განაცხადი!"
                    },
                    actionLabel = if (hasActiveFilters) "ფილტრების გასუფთავება" else "დაამატე ანსამბლი",
                    onAction = {
                        if (hasActiveFilters) onUpdateFilter { CatalogFilterState() }
                        else onOpenAddEnsemble()
                    }
                )
            }
        } else {
            items(visibleEnsembles, key = { it.id }) { ensemble ->
                CatalogEnsembleCard(
                    ensemble = ensemble,
                    isFavorite = ensemble.id in favoriteIds,
                    onClick = { onOpenEnsemble(ensemble.id) },
                    onToggleFavorite = { onToggleFavorite(ensemble) }
                )
            }
            if (visibleEnsembles.size < ensembles.size) {
                item(key = "load_more") {
                    OutlinedButton(
                        onClick = onLoadMore,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("catalog_load_more_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("მეტის ჩვენება (${visibleEnsembles.size} / ${ensembles.size})")
                    }
                }
            }
        }
    }
}

@Composable
private fun CatalogEnsembleCard(
    ensemble: Ensemble,
    isFavorite: Boolean,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("catalog_item_${ensemble.id}"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(176.dp)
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
                        Brush.verticalGradient(
                            listOf(GraphiteAbyss.copy(alpha = 0.25f), Color.Transparent, GraphiteAbyss.copy(alpha = 0.85f))
                        )
                    )
            )
            Row(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (ensemble.verified) VerifiedBadge()
                if (ensemble.demoRecord) DemoBadge(fullLabel = true)
            }
            IconButton(
                onClick = onToggleFavorite,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(6.dp)
                    .size(48.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(GraphiteAbyss.copy(alpha = 0.65f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                        contentDescription = stringResource(R.string.cd_favorite_toggle),
                        tint = if (isFavorite) SaperaviWine else WarmIvory,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
            Row(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = GraphiteAbyss.copy(alpha = 0.78f),
                    border = BorderStroke(0.75.dp, GeorgianGold.copy(alpha = 0.55f))
                ) {
                    Text(
                        text = ensemble.categoryName,
                        style = MaterialTheme.typography.labelSmall,
                        color = GeorgianGold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }
                if (ensemble.foundedYear > 0) {
                    Text(
                        text = "დაარს. ${ensemble.foundedYear}",
                        style = MaterialTheme.typography.labelSmall,
                        color = WarmIvory
                    )
                }
            }
        }

        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = ensemble.name,
                style = MaterialTheme.typography.titleLarge,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(Icons.Filled.LocationOn, null, tint = GeorgianGold, modifier = Modifier.size(15.dp))
                    Text(
                        "${ensemble.regionName}, ${ensemble.city}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (ensemble.memberCount > 0) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Filled.Groups, null, tint = GeorgianGold, modifier = Modifier.size(15.dp))
                        Text(
                            "${ensemble.memberCount} წევრი",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            if (ensemble.shortDescription.isNotBlank()) {
                Text(
                    text = ensemble.shortDescription,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
