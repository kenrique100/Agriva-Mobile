package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.CropCycleEntity
import com.example.data.local.FeedIngredientEntity
import com.example.data.local.FeedStoreItemEntity
import com.example.data.local.FishPondEntity
import com.example.data.local.PoultryBatchEntity
import com.example.data.local.PoultryHouseEntity
import com.example.ui.components.AgrivaCard
import com.example.ui.components.AgrivaMobileHeader
import com.example.ui.components.AgrivaProgressBar
import com.example.ui.components.KpiCard
import com.example.ui.components.MonoCodeText
import com.example.ui.components.PillFilterChip
import com.example.ui.components.StatusPill
import com.example.ui.components.UnderlineTabRow
import com.example.ui.state.AgrivaUiState
import com.example.ui.state.FarmTab
import com.example.ui.state.FeedingSubTab
import com.example.ui.state.formatFullCurrency
import com.example.ui.state.formatIntComma
import com.example.ui.theme.AgrivaTheme

@Composable
fun FarmScreen(
    uiState: AgrivaUiState,
    activeTab: FarmTab,
    feedingSubTab: FeedingSubTab,
    isExpanded: Boolean,
    onSelectTab: (FarmTab) -> Unit,
    onSelectFeedingSubTab: (FeedingSubTab) -> Unit,
    onAddBatch: (String, String, Int) -> Unit,
    onAddHouse: (String, String, String, Int) -> Unit,
    onLogBatchMortality: (PoultryBatchEntity, Int) -> Unit,
    onAddCrop: (String, String) -> Unit,
    onAdvanceCrop: (CropCycleEntity) -> Unit,
    onAddPond: (String, String) -> Unit,
    onLogPondSample: (FishPondEntity) -> Unit,
    onAddIngredient: (String, String, Long, Int) -> Unit,
    onRestockIngredient: (FeedIngredientEntity) -> Unit,
    onAddFormulation: (String, String, Long) -> Unit,
    onAddProduction: (String, Int, Long) -> Unit,
    onAddForecast: (String, String) -> Unit,
    onAddStoreItem: (String, String) -> Unit,
    onToggleStoreStatus: (FeedStoreItemEntity) -> Unit
) {
    val colors = AgrivaTheme.colors
    val currency = uiState.session.currency
    var showSearch by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var showCreateSheet by remember { mutableStateOf(false) }
    var selectedHouse by remember { mutableStateOf<PoultryHouseEntity?>(null) }
    var selectedBatch by remember { mutableStateOf<PoultryBatchEntity?>(null) }
    var selectedCrop by remember { mutableStateOf<CropCycleEntity?>(null) }
    var selectedPond by remember { mutableStateOf<FishPondEntity?>(null) }

    val dynamicCtaLabel = when {
        activeTab != FarmTab.FEEDING -> activeTab.ctaLabel
        feedingSubTab == FeedingSubTab.INGREDIENTS -> "Add ingredient"
        feedingSubTab == FeedingSubTab.PRODUCTION -> "Log production"
        feedingSubTab == FeedingSubTab.FORECASTS -> "New forecast"
        feedingSubTab == FeedingSubTab.STORE -> "Update stock"
        else -> "New formulation"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = if (isExpanded) 24.dp else 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (!isExpanded) {
            AgrivaMobileHeader(
                title = activeTab.title,
                subtitle = activeTab.subtitle,
                actions = {
                    Surface(
                        shape = CircleShape,
                        color = colors.cardBg,
                        border = BorderStroke(1.dp, colors.hairlineBorder),
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .clickable { showSearch = !showSearch }
                            .testTag("farm_search_toggle")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Filled.Search, contentDescription = "Search farm records", modifier = Modifier.size(20.dp))
                        }
                    }
                    Button(
                        onClick = { showCreateSheet = true },
                        shape = CircleShape,
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = colors.brandGreen, contentColor = Color.White),
                        modifier = Modifier
                            .defaultMinSize(minWidth = 48.dp, minHeight = 44.dp)
                            .testTag("farm_add_button")
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = dynamicCtaLabel, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Add", style = MaterialTheme.typography.labelLarge)
                    }
                }
            )
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(activeTab.title, style = MaterialTheme.typography.headlineLarge, color = colors.primaryText)
                    Text(activeTab.subtitle, style = MaterialTheme.typography.bodySmall, color = colors.mutedText)
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search farm...", style = MaterialTheme.typography.bodyMedium, color = colors.mutedText) },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = colors.cardBg,
                            unfocusedContainerColor = colors.cardBg,
                            focusedBorderColor = colors.brandGreen,
                            unfocusedBorderColor = colors.hairlineBorder
                        ),
                        modifier = Modifier
                            .width(220.dp)
                            .testTag("farm_desktop_search")
                    )
                    Button(
                        onClick = { showCreateSheet = true },
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = colors.brandGreen, contentColor = Color.White),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 44.dp)
                            .testTag("farm_add_button")
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(dynamicCtaLabel, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        if (!isExpanded && showSearch) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search batches, houses, ponds or ingredients...", style = MaterialTheme.typography.bodyMedium, color = colors.mutedText) },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
                singleLine = true,
                shape = RoundedCornerShape(10.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = colors.cardBg,
                    unfocusedContainerColor = colors.cardBg,
                    focusedBorderColor = colors.brandGreen,
                    unfocusedBorderColor = colors.hairlineBorder
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("farm_mobile_search_input")
            )
        }

        UnderlineTabRow(
            items = FarmTab.entries,
            selected = activeTab,
            labelProvider = { it.title },
            tagPrefix = "farm_tab",
            onSelect = onSelectTab
        )

        when (activeTab) {
            FarmTab.POULTRY -> PoultryPanel(
                uiState = uiState,
                isExpanded = isExpanded,
                searchQuery = searchQuery,
                onSelectHouse = { selectedHouse = it },
                onSelectBatch = { selectedBatch = it }
            )
            FarmTab.CROPS -> CropsPanel(
                uiState = uiState,
                isExpanded = isExpanded,
                searchQuery = searchQuery,
                onSelectCrop = { selectedCrop = it }
            )
            FarmTab.FISHERY -> FisheryPanel(
                uiState = uiState,
                isExpanded = isExpanded,
                searchQuery = searchQuery,
                onSelectPond = { selectedPond = it }
            )
            FarmTab.FEEDING -> FeedingPanel(
                uiState = uiState,
                currency = currency,
                isExpanded = isExpanded,
                searchQuery = searchQuery,
                subTab = feedingSubTab,
                onSelectSubTab = onSelectFeedingSubTab,
                onRestockIngredient = onRestockIngredient,
                onToggleStoreStatus = onToggleStoreStatus
            )
        }

        Spacer(modifier = Modifier.height(12.dp))
    }

    if (showCreateSheet) {
        FarmCreateBottomSheet(
            farmTab = activeTab,
            feedingSubTab = feedingSubTab,
            currency = currency,
            onDismiss = { showCreateSheet = false },
            onAddBatch = { code, speciesAndHouse, count ->
                onAddBatch(code, speciesAndHouse, count)
                showCreateSheet = false
            },
            onAddHouse = { name, blockMeta, species, capacity ->
                onAddHouse(name, blockMeta, species, capacity)
                showCreateSheet = false
            },
            onAddCrop = { title, meta ->
                onAddCrop(title, meta)
                showCreateSheet = false
            },
            onAddPond = { name, siteMeta ->
                onAddPond(name, siteMeta)
                showCreateSheet = false
            },
            onAddIngredient = { name, supplier, price, stockKg ->
                onAddIngredient(name, supplier, price, stockKg)
                showCreateSheet = false
            },
            onAddFormulation = { name, meta, cost ->
                onAddFormulation(name, meta, cost)
                showCreateSheet = false
            },
            onAddProduction = { name, quantityKg, cost ->
                onAddProduction(name, quantityKg, cost)
                showCreateSheet = false
            },
            onAddForecast = { unit, demand ->
                onAddForecast(unit, demand)
                showCreateSheet = false
            },
            onAddStoreItem = { product, stock ->
                onAddStoreItem(product, stock)
                showCreateSheet = false
            }
        )
    }

    selectedHouse?.let { house ->
        HouseDetailDrawer(house = house, onDismiss = { selectedHouse = null })
    }
    selectedBatch?.let { batch ->
        BatchDetailDrawer(
            batch = batch,
            onLogMortality = { count ->
                onLogBatchMortality(batch, count)
                selectedBatch = null
            },
            onDismiss = { selectedBatch = null }
        )
    }
    selectedCrop?.let { crop ->
        CropDetailDrawer(
            crop = crop,
            onAdvanceProgress = {
                onAdvanceCrop(crop)
                selectedCrop = null
            },
            onDismiss = { selectedCrop = null }
        )
    }
    selectedPond?.let { pond ->
        PondDetailDrawer(
            pond = pond,
            onLogGrowthSample = {
                onLogPondSample(pond)
                selectedPond = null
            },
            onDismiss = { selectedPond = null }
        )
    }
}

@Composable
private fun FourCardKpiGrid(
    isExpanded: Boolean,
    cards: List<@Composable (Modifier) -> Unit>
) {
    if (isExpanded) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            cards.forEach { it(Modifier.weight(1f)) }
        }
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                cards[0](Modifier.weight(1f))
                cards[1](Modifier.weight(1f))
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                cards[2](Modifier.weight(1f))
                cards[3](Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun PoultryPanel(
    uiState: AgrivaUiState,
    isExpanded: Boolean,
    searchQuery: String,
    onSelectHouse: (PoultryHouseEntity) -> Unit,
    onSelectBatch: (PoultryBatchEntity) -> Unit
) {
    val colors = AgrivaTheme.colors
    val houses = remember(uiState.poultryHouses, searchQuery) {
        uiState.poultryHouses.filter {
            searchQuery.isBlank() || it.name.contains(searchQuery, ignoreCase = true) || it.species.contains(searchQuery, ignoreCase = true)
        }
    }
    val batches = remember(uiState.poultryBatches, searchQuery) {
        uiState.poultryBatches.filter {
            searchQuery.isBlank() || it.code.contains(searchQuery, ignoreCase = true) || it.speciesAndHouse.contains(searchQuery, ignoreCase = true)
        }
    }

    FourCardKpiGrid(
        isExpanded = isExpanded,
        cards = listOf(
            { mod -> KpiCard("Live birds", formatIntComma(uiState.liveBirdsCount), "${houses.size} houses", colors.canvasBg, colors.mutedText, mod) },
            { mod -> KpiCard("Egg rate", "86%", "↑ 3.1%", colors.successContainer, colors.success, mod) },
            { mod -> KpiCard("Mortality (7 d)", "0.6%", "on target", colors.successContainer, colors.success, mod) },
            { mod -> KpiCard("Average FCR", "1.72", "↓ 0.04", colors.successContainer, colors.success, mod) }
        )
    )

    val houseCards: @Composable (PoultryHouseEntity, Modifier) -> Unit = { house, mod ->
        val barColor = when (house.accentTone) {
            "amber" -> colors.brandAmber
            "blue" -> colors.info
            else -> colors.brandGreen
        }
        AgrivaCard(
            cornerRadius = 12.dp,
            modifier = mod.testTag("poultry_house_${house.name.lowercase().replace(" ", "_")}"),
            onClick = { onSelectHouse(house) }
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(house.name, style = MaterialTheme.typography.titleMedium, color = colors.primaryText)
                    Text(house.blockMeta, style = MaterialTheme.typography.bodySmall, color = colors.mutedText)
                }
                StatusPill(house.status, colors.successContainer, colors.success)
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text("Birds", style = MaterialTheme.typography.bodySmall, color = colors.mutedText)
                    Text(formatIntComma(house.birdsCount), style = MaterialTheme.typography.labelLarge, color = colors.primaryText)
                }
                Column {
                    Text("Batches", style = MaterialTheme.typography.bodySmall, color = colors.mutedText)
                    Text(house.batchesCount.toString(), style = MaterialTheme.typography.labelLarge, color = colors.primaryText)
                }
                Column {
                    Text("Species", style = MaterialTheme.typography.bodySmall, color = colors.mutedText)
                    Text(house.species, style = MaterialTheme.typography.labelLarge, color = colors.primaryText)
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Occupancy", style = MaterialTheme.typography.bodySmall, color = colors.mutedText)
                Text("${house.occupancyPercent}%", style = MaterialTheme.typography.labelSmall, color = colors.primaryText)
            }
            Spacer(modifier = Modifier.height(4.dp))
            AgrivaProgressBar(percent = house.occupancyPercent, barColor = barColor)
        }
    }

    if (isExpanded) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            houses.chunked(3).forEach { row ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    row.forEach { h -> houseCards(h, Modifier.weight(1f)) }
                    repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            houses.forEach { h -> houseCards(h, Modifier.fillMaxWidth()) }
        }
    }

    AgrivaCard(cornerRadius = 16.dp, contentPadding = PaddingValues(0.dp), modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Batches", style = MaterialTheme.typography.titleMedium, color = colors.primaryText)
            Text("${batches.size + 10} total", style = MaterialTheme.typography.bodySmall, color = colors.mutedText)
        }
        HorizontalDivider(color = colors.hairlineBorder)
        batches.forEachIndexed { idx, batch ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelectBatch(batch) }
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .testTag("poultry_batch_${batch.code}"),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    MonoCodeText(batch.code)
                    Text(batch.speciesAndHouse, style = MaterialTheme.typography.bodySmall, color = colors.mutedText)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        "${formatIntComma(batch.liveBirds)} / ${formatIntComma(batch.initialBirds)}",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.primaryText
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    StatusPill(batch.status, colors.successContainer, colors.success)
                }
            }
            if (idx < batches.lastIndex) HorizontalDivider(color = colors.hairlineBorder)
        }
    }
}

@Composable
private fun CropsPanel(
    uiState: AgrivaUiState,
    isExpanded: Boolean,
    searchQuery: String,
    onSelectCrop: (CropCycleEntity) -> Unit
) {
    val colors = AgrivaTheme.colors
    val crops = remember(uiState.cropCycles, searchQuery) {
        uiState.cropCycles.filter {
            searchQuery.isBlank() || it.title.contains(searchQuery, ignoreCase = true) || it.datesMeta.contains(searchQuery, ignoreCase = true)
        }
    }

    FourCardKpiGrid(
        isExpanded = isExpanded,
        cards = listOf(
            { mod -> KpiCard("Active cycles", uiState.activeCropCyclesCount.toString(), "2 planted", colors.canvasBg, colors.mutedText, mod) },
            { mod -> KpiCard("Fields", "9", "48.5 ha", colors.canvasBg, colors.mutedText, mod) },
            { mod -> KpiCard("Harvested YTD", "18.4 t", "↑ 9.6%", colors.successContainer, colors.success, mod) },
            { mod -> KpiCard("Pending uploads", "3", "in staging", colors.canvasBg, colors.mutedText, mod) }
        )
    )

    val cropCard: @Composable (CropCycleEntity, Modifier) -> Unit = { crop, mod ->
        val isGrowing = crop.status == "Growing"
        val barColor = if (crop.accentTone == "blue") colors.info else colors.brandGreen
        AgrivaCard(
            cornerRadius = 12.dp,
            modifier = mod.testTag("crop_card_${crop.id}"),
            onClick = { onSelectCrop(crop) }
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(crop.title, style = MaterialTheme.typography.titleMedium, color = colors.primaryText)
                    Text(crop.datesMeta, style = MaterialTheme.typography.bodySmall, color = colors.mutedText)
                }
                StatusPill(
                    text = crop.status,
                    containerColor = if (isGrowing) colors.successContainer else colors.infoContainer,
                    contentColor = if (isGrowing) colors.success else colors.info
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Growth progress", style = MaterialTheme.typography.bodySmall, color = colors.mutedText)
                Text("${crop.progressPercent}%", style = MaterialTheme.typography.labelSmall, color = colors.primaryText)
            }
            Spacer(modifier = Modifier.height(5.dp))
            AgrivaProgressBar(percent = crop.progressPercent, barColor = barColor)
        }
    }

    if (isExpanded) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            crops.chunked(2).forEach { pair ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    pair.forEach { cropCard(it, Modifier.weight(1f)) }
                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            crops.forEach { cropCard(it, Modifier.fillMaxWidth()) }
        }
    }
}

@Composable
private fun FisheryPanel(
    uiState: AgrivaUiState,
    isExpanded: Boolean,
    searchQuery: String,
    onSelectPond: (FishPondEntity) -> Unit
) {
    val colors = AgrivaTheme.colors
    val ponds = remember(uiState.fishPonds, searchQuery) {
        uiState.fishPonds.filter {
            searchQuery.isBlank() || it.name.contains(searchQuery, ignoreCase = true) || it.siteMeta.contains(searchQuery, ignoreCase = true)
        }
    }

    FourCardKpiGrid(
        isExpanded = isExpanded,
        cards = listOf(
            { mod -> KpiCard("Active ponds", uiState.activePondsCount.toString(), "1 inactive", colors.canvasBg, colors.mutedText, mod) },
            { mod -> KpiCard("Fish in stock", "18,400", "↑ 2,000", colors.successContainer, colors.success, mod) },
            { mod -> KpiCard("Mortality (30 d)", "2.4%", "↑ 0.6%", colors.errorContainer, colors.error, mod) },
            { mod -> KpiCard("Avg weight", "312 g", "↑ 8%", colors.successContainer, colors.success, mod) }
        )
    )

    val pondCard: @Composable (FishPondEntity, Modifier) -> Unit = { pond, mod ->
        AgrivaCard(
            cornerRadius = 12.dp,
            modifier = mod.testTag("pond_card_${pond.id}"),
            onClick = { onSelectPond(pond) }
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(pond.name, style = MaterialTheme.typography.titleMedium, color = colors.primaryText)
                    Text(pond.siteMeta, style = MaterialTheme.typography.bodySmall, color = colors.mutedText)
                }
                StatusPill(pond.status, colors.successContainer, colors.success)
            }
            Spacer(modifier = Modifier.height(14.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(pond.targetLabel, style = MaterialTheme.typography.bodySmall, color = colors.mutedText)
                Text("${pond.progressPercent}%", style = MaterialTheme.typography.labelSmall, color = colors.primaryText)
            }
            Spacer(modifier = Modifier.height(5.dp))
            AgrivaProgressBar(percent = pond.progressPercent, barColor = colors.info)
        }
    }

    if (isExpanded) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            ponds.chunked(2).forEach { pair ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    pair.forEach { pondCard(it, Modifier.weight(1f)) }
                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            ponds.forEach { pondCard(it, Modifier.fillMaxWidth()) }
        }
    }
}

@Composable
private fun FeedingPanel(
    uiState: AgrivaUiState,
    currency: String,
    isExpanded: Boolean,
    searchQuery: String,
    subTab: FeedingSubTab,
    onSelectSubTab: (FeedingSubTab) -> Unit,
    onRestockIngredient: (FeedIngredientEntity) -> Unit,
    onToggleStoreStatus: (FeedStoreItemEntity) -> Unit
) {
    val colors = AgrivaTheme.colors

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        FeedingSubTab.entries.forEach { tab ->
            PillFilterChip(
                label = tab.label,
                selected = subTab == tab,
                onClick = { onSelectSubTab(tab) },
                testTag = "feeding_sub_${tab.name.lowercase()}"
            )
        }
    }

    when (subTab) {
        FeedingSubTab.INGREDIENTS -> {
            val list = uiState.feedIngredients.filter {
                searchQuery.isBlank() || it.name.contains(searchQuery, ignoreCase = true) || it.supplier.contains(searchQuery, ignoreCase = true)
            }
            FourCardKpiGrid(
                isExpanded = isExpanded,
                cards = listOf(
                    { mod -> KpiCard("Ingredients", "${uiState.feedIngredients.size + 12}", modifier = mod) },
                    { mod -> KpiCard("Formulations", "${uiState.feedFormulations.size + 6}", modifier = mod) },
                    { mod -> KpiCard("Feed produced", "4,200 kg", modifier = mod) },
                    { mod -> KpiCard("Feed store", "1,850 kg", modifier = mod) }
                )
            )
            AgrivaCard(cornerRadius = 16.dp, contentPadding = PaddingValues(0.dp), modifier = Modifier.fillMaxWidth()) {
                list.forEachIndexed { idx, ing ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onRestockIngredient(ing) }
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                            .testTag("feed_ingredient_row_${ing.id}"),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(ing.name, style = MaterialTheme.typography.labelLarge, color = colors.primaryText)
                            Text("${ing.supplier} · Tap to +50 kg", style = MaterialTheme.typography.bodySmall, color = colors.mutedText)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(formatFullCurrency(ing.priceXaf, currency), style = MaterialTheme.typography.labelLarge, color = colors.primaryText)
                            Text(
                                "${ing.stockKg} kg",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (ing.isLowStock) colors.error else colors.mutedText
                            )
                        }
                    }
                    if (idx < list.lastIndex) HorizontalDivider(color = colors.hairlineBorder)
                }
            }
        }
        FeedingSubTab.FORMULATIONS -> {
            val list = uiState.feedFormulations.filter {
                searchQuery.isBlank() || it.name.contains(searchQuery, ignoreCase = true)
            }
            AgrivaCard(cornerRadius = 16.dp, contentPadding = PaddingValues(0.dp), modifier = Modifier.fillMaxWidth()) {
                list.forEachIndexed { idx, form ->
                    val isAuto = form.modeTag == "Auto"
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(form.name, style = MaterialTheme.typography.labelLarge, color = colors.primaryText)
                            Text(form.meta, style = MaterialTheme.typography.bodySmall, color = colors.mutedText)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(formatFullCurrency(form.costXaf, currency), style = MaterialTheme.typography.labelLarge, color = colors.primaryText)
                            Spacer(modifier = Modifier.height(3.dp))
                            StatusPill(
                                form.modeTag,
                                if (isAuto) colors.infoContainer else colors.warningContainer,
                                if (isAuto) colors.info else colors.warning
                            )
                        }
                    }
                    if (idx < list.lastIndex) HorizontalDivider(color = colors.hairlineBorder)
                }
            }
        }
        FeedingSubTab.PRODUCTION -> {
            AgrivaCard(cornerRadius = 16.dp, contentPadding = PaddingValues(0.dp), modifier = Modifier.fillMaxWidth()) {
                uiState.feedProductions.forEachIndexed { idx, prod ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(prod.name, style = MaterialTheme.typography.labelLarge, color = colors.primaryText)
                            Text(prod.dateAndUser, style = MaterialTheme.typography.bodySmall, color = colors.mutedText)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("${prod.quantityKg} kg", style = MaterialTheme.typography.labelLarge, color = colors.primaryText)
                            Text(formatFullCurrency(prod.costXaf, currency), style = MaterialTheme.typography.bodySmall, color = colors.mutedText)
                        }
                    }
                    if (idx < uiState.feedProductions.lastIndex) HorizontalDivider(color = colors.hairlineBorder)
                }
            }
        }
        FeedingSubTab.FORECASTS -> {
            val list = uiState.feedForecasts.filter {
                searchQuery.isBlank() || it.unitName.contains(searchQuery, ignoreCase = true)
            }
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                list.forEach { fc ->
                    val isBlue = fc.accentTone == "blue"
                    val isAmber = fc.accentTone == "amber"
                    AgrivaCard(cornerRadius = 12.dp, modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(fc.unitName, style = MaterialTheme.typography.titleMedium, color = colors.primaryText)
                            StatusPill(
                                fc.speciesTag,
                                when {
                                    isBlue -> colors.infoContainer
                                    isAmber -> colors.warningContainer
                                    else -> colors.successContainer
                                },
                                when {
                                    isBlue -> colors.info
                                    isAmber -> colors.warning
                                    else -> colors.success
                                }
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(fc.demandMeta, style = MaterialTheme.typography.bodySmall, color = colors.mutedText)
                        Spacer(modifier = Modifier.height(10.dp))
                        AgrivaProgressBar(
                            percent = fc.progressPercent,
                            barColor = when {
                                isBlue -> colors.info
                                isAmber -> colors.brandAmber
                                else -> colors.brandGreen
                            }
                        )
                    }
                }
            }
        }
        FeedingSubTab.STORE -> {
            val list = uiState.feedStoreItems.filter {
                searchQuery.isBlank() || it.productName.contains(searchQuery, ignoreCase = true)
            }
            AgrivaCard(cornerRadius = 16.dp, contentPadding = PaddingValues(0.dp), modifier = Modifier.fillMaxWidth()) {
                list.forEachIndexed { idx, item ->
                    val isLow = item.status == "Low"
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onToggleStoreStatus(item) }
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                            .testTag("feed_store_row_${item.id}"),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.productName, style = MaterialTheme.typography.labelLarge, color = colors.primaryText)
                            Text("${item.stockMeta} · Tap to toggle status", style = MaterialTheme.typography.bodySmall, color = colors.mutedText)
                        }
                        StatusPill(
                            item.status,
                            if (isLow) colors.warningContainer else colors.successContainer,
                            if (isLow) colors.warning else colors.success
                        )
                    }
                    if (idx < list.lastIndex) HorizontalDivider(color = colors.hairlineBorder)
                }
            }
        }
    }
}
