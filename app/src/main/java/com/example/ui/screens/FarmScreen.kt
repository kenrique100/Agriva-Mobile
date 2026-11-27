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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.CropCycleEntity
import com.example.data.local.CropCycleScheduleEntity
import com.example.data.local.CropCycleWithDetails
import com.example.data.local.FeedIngredientEntity
import com.example.data.local.FeedStoreItemEntity
import com.example.data.local.FishPondEntity
import com.example.data.local.PoultryBatchEntity
import com.example.data.local.PoultryHouseEntity
import com.example.data.remote.GrowthAiState
import com.example.ui.components.AgrivaCard
import com.example.ui.components.AgrivaInputField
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
import com.example.ui.state.PoultryGrowthStage
import com.example.ui.state.formatFullCurrency
import com.example.ui.state.formatIntComma
import com.example.ui.theme.AgrivaTheme
import java.util.Locale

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
    onToggleStoreStatus: (FeedStoreItemEntity) -> Unit,
    onUpdateFeedCalculator: (Int, PoultryGrowthStage, Int) -> Unit,
    onSaveFeedEstimateToForecast: (String) -> Unit,
    onEstimatePoultryGrowthAi: (label: String, birdCount: Int, stage: PoultryGrowthStage, ageDays: Int, observedAvgWeightGrams: Int?) -> Unit,
    onEstimateFishGrowthAi: (pondName: String, species: String, fishCount: Int, currentProgressPercent: Int, currentAvgWeightGrams: Int, targetWeightGrams: Int) -> Unit,
    onClearGrowthAi: () -> Unit,
    onAddCropSchedule: (varietyId: Long, fieldName: String, areaHectares: Double, plantingDateIso: String, expectedHarvestDateIso: String, expectedYieldKg: Double, notes: String) -> Unit,
    onLogCropYieldProjection: (schedule: CropCycleScheduleEntity, projectedYieldKg: Double, progressPercent: Int, note: String) -> Unit,
    onRecordCropActualHarvest: (cycleId: Long, actualHarvestDateIso: String, actualYieldKg: Double) -> Unit,
    onDeleteCropSchedule: (cycleId: Long) -> Unit
) {
    val colors = AgrivaTheme.colors
    val currency = uiState.session.currency
    var showSearch by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var showCreateSheet by remember { mutableStateOf(false) }
    var showCreateCropScheduleSheet by remember { mutableStateOf(false) }
    var selectedHouse by remember { mutableStateOf<PoultryHouseEntity?>(null) }
    var selectedBatch by remember { mutableStateOf<PoultryBatchEntity?>(null) }
    var selectedCrop by remember { mutableStateOf<CropCycleEntity?>(null) }
    var selectedCropSchedule by remember { mutableStateOf<CropCycleWithDetails?>(null) }
    var selectedPond by remember { mutableStateOf<FishPondEntity?>(null) }
    var lastAiRetryAction by remember { mutableStateOf<(() -> Unit)?>(null) }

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
                onSelectBatch = { selectedBatch = it },
                onUpdateFeedCalculator = onUpdateFeedCalculator,
                onSaveFeedEstimateToForecast = onSaveFeedEstimateToForecast,
                onEstimatePoultryGrowthAi = { label, count, stage, ageDays, observedWeight ->
                    lastAiRetryAction = {
                        onEstimatePoultryGrowthAi(label, count, stage, ageDays, observedWeight)
                    }
                    onEstimatePoultryGrowthAi(label, count, stage, ageDays, observedWeight)
                }
            )
            FarmTab.CROPS -> CropsPanel(
                uiState = uiState,
                isExpanded = isExpanded,
                searchQuery = searchQuery,
                onSelectCrop = { selectedCrop = it },
                onAddScheduleClick = { showCreateCropScheduleSheet = true },
                onSelectCropSchedule = { selectedCropSchedule = it }
            )
            FarmTab.FISHERY -> FisheryPanel(
                uiState = uiState,
                isExpanded = isExpanded,
                searchQuery = searchQuery,
                onSelectPond = { selectedPond = it },
                onEstimateFishGrowthAi = { pondName, species, fishCount, progressPct, currentGrams, targetGrams ->
                    lastAiRetryAction = {
                        onEstimateFishGrowthAi(pondName, species, fishCount, progressPct, currentGrams, targetGrams)
                    }
                    onEstimateFishGrowthAi(pondName, species, fishCount, progressPct, currentGrams, targetGrams)
                }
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
            onEstimateAiGrowth = {
                val inferredStage = when {
                    batch.speciesAndHouse.contains("Layer", ignoreCase = true) -> PoultryGrowthStage.LAYER_PEAK
                    batch.speciesAndHouse.contains("Pullet", ignoreCase = true) -> PoultryGrowthStage.LAYER_PULLET
                    else -> PoultryGrowthStage.GROWER
                }
                val ageDays = when (inferredStage) {
                    PoultryGrowthStage.LAYER_PEAK -> 150
                    PoultryGrowthStage.LAYER_PULLET -> 85
                    else -> 28
                }
                val label = "${batch.code} (${batch.speciesAndHouse})"
                lastAiRetryAction = {
                    onEstimatePoultryGrowthAi(label, batch.liveBirds, inferredStage, ageDays, null)
                }
                onEstimatePoultryGrowthAi(label, batch.liveBirds, inferredStage, ageDays, null)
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
            onEstimateAiGrowth = {
                val species = if (pond.name.contains("Catfish", ignoreCase = true)) "Catfish" else "Tilapia"
                val stockCount = if (species == "Catfish") 3800 else 5200
                val currentGrams = (pond.progressPercent * 4.5).toInt().coerceIn(85, 650)
                val targetGrams = if (species == "Catfish") 850 else 450
                lastAiRetryAction = {
                    onEstimateFishGrowthAi(pond.name, species, stockCount, pond.progressPercent, currentGrams, targetGrams)
                }
                onEstimateFishGrowthAi(pond.name, species, stockCount, pond.progressPercent, currentGrams, targetGrams)
                selectedPond = null
            },
            onDismiss = { selectedPond = null }
        )
    }

    if (uiState.growthAiState !is GrowthAiState.Idle) {
        GrowthAiResultBottomSheet(
            state = uiState.growthAiState,
            onRetry = lastAiRetryAction,
            onDismiss = onClearGrowthAi
        )
    }

    if (showCreateCropScheduleSheet) {
        CreateCropScheduleBottomSheet(
            varieties = uiState.cropVarieties,
            onCreate = { varietyId, fieldName, areaHa, plantIso, harvestIso, expectedKg, notes ->
                onAddCropSchedule(varietyId, fieldName, areaHa, plantIso, harvestIso, expectedKg, notes)
                showCreateCropScheduleSheet = false
            },
            onDismiss = { showCreateCropScheduleSheet = false }
        )
    }

    selectedCropSchedule?.let { detail ->
        val freshDetail = uiState.cropSchedules.find { it.schedule.cycleId == detail.schedule.cycleId } ?: detail
        CropScheduleDetailDrawer(
            detail = freshDetail,
            onLogProjection = { projectedKg, progressPct, note ->
                onLogCropYieldProjection(freshDetail.schedule, projectedKg, progressPct, note)
                selectedCropSchedule = null
            },
            onRecordHarvest = { actualDateIso, actualKg ->
                onRecordCropActualHarvest(freshDetail.schedule.cycleId, actualDateIso, actualKg)
                selectedCropSchedule = null
            },
            onDelete = {
                onDeleteCropSchedule(freshDetail.schedule.cycleId)
                selectedCropSchedule = null
            },
            onDismiss = { selectedCropSchedule = null }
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
    onSelectBatch: (PoultryBatchEntity) -> Unit,
    onUpdateFeedCalculator: (Int, PoultryGrowthStage, Int) -> Unit,
    onSaveFeedEstimateToForecast: (String) -> Unit,
    onEstimatePoultryGrowthAi: (label: String, birdCount: Int, stage: PoultryGrowthStage, ageDays: Int, observedAvgWeightGrams: Int?) -> Unit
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

    PoultryFeedCalculatorCard(
        uiState = uiState,
        onUpdateFeedCalculator = onUpdateFeedCalculator,
        onSaveFeedEstimateToForecast = onSaveFeedEstimateToForecast,
        onEstimatePoultryGrowthAi = onEstimatePoultryGrowthAi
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
    onSelectCrop: (CropCycleEntity) -> Unit,
    onAddScheduleClick: () -> Unit,
    onSelectCropSchedule: (CropCycleWithDetails) -> Unit
) {
    val colors = AgrivaTheme.colors
    val crops = remember(uiState.cropCycles, searchQuery) {
        uiState.cropCycles.filter {
            searchQuery.isBlank() || it.title.contains(searchQuery, ignoreCase = true) || it.datesMeta.contains(searchQuery, ignoreCase = true)
        }
    }
    val schedules = remember(uiState.cropSchedules, searchQuery) {
        uiState.cropSchedules.filter { detail ->
            searchQuery.isBlank() ||
                detail.schedule.fieldName.contains(searchQuery, ignoreCase = true) ||
                (detail.variety?.cropName?.contains(searchQuery, ignoreCase = true) == true) ||
                detail.schedule.cycleCode.contains(searchQuery, ignoreCase = true)
        }
    }
    val expectedTonnes = String.format(Locale.US, "%.1f t", uiState.totalExpectedCropYieldKg / 1000.0)

    FourCardKpiGrid(
        isExpanded = isExpanded,
        cards = listOf(
            { mod -> KpiCard("Active cycles", uiState.activeCropCyclesCount.toString(), "${schedules.size} scheduled", colors.canvasBg, colors.mutedText, mod) },
            { mod -> KpiCard("Expected yield", expectedTonnes, "active schedules", colors.successContainer, colors.success, mod) },
            { mod -> KpiCard("Harvested YTD", "18.4 t", "↑ 9.6%", colors.successContainer, colors.success, mod) },
            { mod -> KpiCard("Varieties", "${uiState.cropVarieties.size}", "Room SQLite", colors.infoContainer, colors.info, mod) }
        )
    )

    AgrivaCard(
        cornerRadius = 16.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("crop_room_schedule_card")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    Icons.Filled.CalendarMonth,
                    contentDescription = null,
                    tint = colors.brandGreen,
                    modifier = Modifier.size(20.dp)
                )
                Column {
                    Text("Planting, harvest & yield tracker", style = MaterialTheme.typography.titleMedium, color = colors.primaryText)
                    Text("Room SQLite · ${schedules.size} crop cycles tracked", style = MaterialTheme.typography.bodySmall, color = colors.mutedText)
                }
            }
            OutlinedButton(
                onClick = onAddScheduleClick,
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, colors.brandGreen),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                modifier = Modifier
                    .defaultMinSize(minHeight = 40.dp)
                    .testTag("crop_add_schedule_button")
            ) {
                Icon(Icons.Filled.Add, contentDescription = null, tint = colors.brandGreen, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Schedule", style = MaterialTheme.typography.labelLarge, color = colors.brandGreen)
            }
        }

        if (schedules.isNotEmpty()) {
            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = colors.hairlineBorder)
            schedules.forEachIndexed { idx, detail ->
                val sched = detail.schedule
                val isHarvested = sched.cycleStatus == "Harvested"
                val title = detail.variety?.let { "${it.cropName} (${it.varietyCode})" } ?: sched.cycleCode
                val yieldText = if (isHarvested && sched.actualYieldKg != null) {
                    "Actual: ${formatIntComma(sched.actualYieldKg.toInt())} kg"
                } else {
                    "Est: ${formatIntComma(sched.expectedYieldKg.toInt())} kg"
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectCropSchedule(detail) }
                        .padding(vertical = 12.dp)
                        .testTag("crop_schedule_row_${sched.cycleId}"),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(title, style = MaterialTheme.typography.labelLarge, color = colors.primaryText)
                        Text(
                            "${sched.fieldName} · ${sched.areaHectares} ha",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.mutedText
                        )
                        Text(
                            "Planted ${sched.plantingDateIso} -> Harvest ${sched.actualHarvestDateIso ?: sched.expectedHarvestDateIso}",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.mutedText
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(yieldText, style = MaterialTheme.typography.labelLarge, color = colors.primaryText)
                        StatusPill(
                            text = sched.cycleStatus,
                            containerColor = when (sched.cycleStatus) {
                                "Harvested" -> colors.successContainer
                                "Growing" -> colors.infoContainer
                                else -> colors.warningContainer
                            },
                            contentColor = when (sched.cycleStatus) {
                                "Harvested" -> colors.success
                                "Growing" -> colors.info
                                else -> colors.warning
                            }
                        )
                    }
                }
                if (idx < schedules.lastIndex) HorizontalDivider(color = colors.hairlineBorder)
            }
        }
    }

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
    onSelectPond: (FishPondEntity) -> Unit,
    onEstimateFishGrowthAi: (pondName: String, species: String, fishCount: Int, currentProgressPercent: Int, currentAvgWeightGrams: Int, targetWeightGrams: Int) -> Unit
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

    FishGrowthAiCard(
        ponds = uiState.fishPonds,
        onEstimateFishGrowthAi = onEstimateFishGrowthAi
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
private fun PoultryFeedCalculatorCard(
    uiState: AgrivaUiState,
    onUpdateFeedCalculator: (Int, PoultryGrowthStage, Int) -> Unit,
    onSaveFeedEstimateToForecast: (String) -> Unit,
    onEstimatePoultryGrowthAi: (label: String, birdCount: Int, stage: PoultryGrowthStage, ageDays: Int, observedAvgWeightGrams: Int?) -> Unit
) {
    val colors = AgrivaTheme.colors
    val est = uiState.feedEstimate
    var birdsInput by remember { mutableStateOf(est.birdCount.toString()) }
    var ageDaysInput by remember { mutableStateOf("28") }
    var savedBanner by remember { mutableStateOf(false) }

    AgrivaCard(
        cornerRadius = 16.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("poultry_feed_calculator_card")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    Icons.Filled.Calculate,
                    contentDescription = null,
                    tint = colors.brandGreen,
                    modifier = Modifier.size(20.dp)
                )
                Column {
                    Text("Poultry feed calculator", style = MaterialTheme.typography.titleMedium, color = colors.primaryText)
                    Text(est.recommendedFeedSpec, style = MaterialTheme.typography.bodySmall, color = colors.mutedText)
                }
            }
            StatusPill("${est.gramsPerBirdPerDay} g/bird", colors.successContainer, colors.success)
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            AgrivaInputField(
                label = "Bird count",
                value = birdsInput,
                onValueChange = { raw ->
                    val filtered = raw.filter(Char::isDigit).take(6)
                    birdsInput = filtered
                    savedBanner = false
                    onUpdateFeedCalculator(filtered.toIntOrNull() ?: 0, est.growthStage, est.daysHorizon)
                },
                placeholder = "1840",
                keyboardType = KeyboardType.Number,
                testTag = "feed_calc_birds_input",
                modifier = Modifier.weight(1f)
            )
            AgrivaInputField(
                label = "Age (days)",
                value = ageDaysInput,
                onValueChange = { ageDaysInput = it.filter(Char::isDigit).take(3) },
                placeholder = "28",
                keyboardType = KeyboardType.Number,
                testTag = "feed_calc_age_input",
                modifier = Modifier.width(104.dp)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PillFilterChip(
                label = "Use live flock (${formatIntComma(uiState.liveBirdsCount)})",
                selected = est.birdCount == uiState.liveBirdsCount,
                onClick = {
                    val live = uiState.liveBirdsCount
                    birdsInput = live.toString()
                    savedBanner = false
                    onUpdateFeedCalculator(live, est.growthStage, est.daysHorizon)
                },
                testTag = "feed_calc_use_live_flock"
            )
            listOf(1, 7, 14, 30).forEach { days ->
                PillFilterChip(
                    label = "${days}d",
                    selected = est.daysHorizon == days,
                    onClick = {
                        savedBanner = false
                        onUpdateFeedCalculator(est.birdCount, est.growthStage, days)
                    },
                    testTag = "feed_calc_days_$days"
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text("Growth stage", style = MaterialTheme.typography.labelLarge, color = colors.primaryText)
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PoultryGrowthStage.entries.forEach { stage ->
                PillFilterChip(
                    label = stage.label,
                    selected = est.growthStage == stage,
                    onClick = {
                        savedBanner = false
                        val defaultAge = when (stage) {
                            PoultryGrowthStage.STARTER -> 10
                            PoultryGrowthStage.GROWER -> 28
                            PoultryGrowthStage.FINISHER -> 45
                            PoultryGrowthStage.LAYER_PULLET -> 90
                            PoultryGrowthStage.LAYER_PEAK -> 150
                        }
                        ageDaysInput = defaultAge.toString()
                        onUpdateFeedCalculator(est.birdCount, stage, est.daysHorizon)
                    },
                    testTag = "feed_calc_stage_${stage.name.lowercase()}"
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Surface(
            shape = RoundedCornerShape(12.dp),
            color = colors.canvasBg,
            border = BorderStroke(1.dp, colors.hairlineBorder),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("feed_calc_summary_box")
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Daily feed", style = MaterialTheme.typography.bodySmall, color = colors.mutedText)
                        Text(
                            text = "${String.format(Locale.US, "%.1f", est.dailyFeedKg)} kg/day",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.primaryText
                        )
                    }
                    Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                        Text("${est.daysHorizon}-day total", style = MaterialTheme.typography.bodySmall, color = colors.mutedText)
                        Text(
                            text = "${String.format(Locale.US, "%.1f", est.horizonFeedKg)} kg",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.brandGreen
                        )
                    }
                }
                HorizontalDivider(color = colors.hairlineBorder)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Bags needed", style = MaterialTheme.typography.bodySmall, color = colors.mutedText)
                        Text(
                            text = "${est.bags50Kg} × 50 kg (${est.bags25Kg} × 25 kg)",
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.primaryText
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Daily water", style = MaterialTheme.typography.bodySmall, color = colors.mutedText)
                        Text(
                            text = "${String.format(Locale.US, "%.0f", est.dailyWaterLiters)} L/day",
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.info
                        )
                    }
                }
            }
        }

        if (savedBanner) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Saved estimate to Feeding -> Forecasts.",
                style = MaterialTheme.typography.bodySmall,
                color = colors.brandGreen
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = {
                    onSaveFeedEstimateToForecast("Poultry · ${est.growthStage.shortLabel} Plan")
                    savedBanner = true
                },
                enabled = est.birdCount > 0,
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, colors.hairlineBorder),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 44.dp)
                    .testTag("feed_calc_save_forecast")
            ) {
                Text("Save forecast", style = MaterialTheme.typography.labelLarge, color = colors.primaryText)
            }
            Button(
                onClick = {
                    val count = est.birdCount.coerceAtLeast(1)
                    val age = ageDaysInput.toIntOrNull()?.coerceAtLeast(1) ?: 28
                    onEstimatePoultryGrowthAi(
                        "${est.growthStage.shortLabel} Flock (${formatIntComma(count)} birds)",
                        count,
                        est.growthStage,
                        age,
                        null
                    )
                },
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = colors.brandGreen, contentColor = Color.White),
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 44.dp)
                    .testTag("feed_calc_ai_growth_button")
            ) {
                Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("AI growth", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun FishGrowthAiCard(
    ponds: List<FishPondEntity>,
    onEstimateFishGrowthAi: (pondName: String, species: String, fishCount: Int, currentProgressPercent: Int, currentAvgWeightGrams: Int, targetWeightGrams: Int) -> Unit
) {
    val colors = AgrivaTheme.colors
    var selectedPond by remember(ponds) { mutableStateOf(ponds.firstOrNull()) }
    var species by remember { mutableStateOf("Tilapia") }
    var fishCountInput by remember { mutableStateOf("5200") }
    var avgWeightInput by remember { mutableStateOf("312") }
    var targetWeightInput by remember { mutableStateOf("450") }

    AgrivaCard(
        cornerRadius = 16.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("fish_ai_estimator_card")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    Icons.Filled.AutoAwesome,
                    contentDescription = null,
                    tint = colors.info,
                    modifier = Modifier.size(20.dp)
                )
                Column {
                    Text("AI fish growth estimator", style = MaterialTheme.typography.titleMedium, color = colors.primaryText)
                    Text("Predict harvest timeline, FCR & ration by pond", style = MaterialTheme.typography.bodySmall, color = colors.mutedText)
                }
            }
            StatusPill("Gemini AI", colors.infoContainer, colors.info)
        }

        if (ponds.isNotEmpty()) {
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ponds.forEach { pond ->
                    PillFilterChip(
                        label = pond.name,
                        selected = selectedPond?.id == pond.id,
                        onClick = {
                            selectedPond = pond
                            species = if (pond.name.contains("Catfish", ignoreCase = true)) "Catfish" else "Tilapia"
                            targetWeightInput = if (species == "Catfish") "850" else "450"
                        },
                        testTag = "fish_ai_pond_${pond.id}"
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("Tilapia", "Catfish").forEach { sp ->
                PillFilterChip(
                    label = sp,
                    selected = species == sp,
                    onClick = {
                        species = sp
                        targetWeightInput = if (sp == "Catfish") "850" else "450"
                    },
                    testTag = "fish_ai_species_${sp.lowercase()}"
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AgrivaInputField(
                label = "Fish stock",
                value = fishCountInput,
                onValueChange = { fishCountInput = it.filter(Char::isDigit).take(6) },
                placeholder = "5200",
                keyboardType = KeyboardType.Number,
                testTag = "fish_ai_count_input",
                modifier = Modifier.weight(1f)
            )
            AgrivaInputField(
                label = "Avg wt (g)",
                value = avgWeightInput,
                onValueChange = { avgWeightInput = it.filter(Char::isDigit).take(4) },
                placeholder = "312",
                keyboardType = KeyboardType.Number,
                testTag = "fish_ai_weight_input",
                modifier = Modifier.weight(1f)
            )
            AgrivaInputField(
                label = "Target (g)",
                value = targetWeightInput,
                onValueChange = { targetWeightInput = it.filter(Char::isDigit).take(4) },
                placeholder = "450",
                keyboardType = KeyboardType.Number,
                testTag = "fish_ai_target_input",
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))
        Button(
            onClick = {
                val pondName = selectedPond?.name ?: "$species Production Pond"
                val progress = selectedPond?.progressPercent ?: 65
                val fishCount = fishCountInput.toIntOrNull()?.coerceAtLeast(1) ?: 5200
                val currentG = avgWeightInput.toIntOrNull()?.coerceAtLeast(1) ?: 312
                val targetG = targetWeightInput.toIntOrNull()?.coerceAtLeast(currentG) ?: 450
                onEstimateFishGrowthAi(pondName, species, fishCount, progress, currentG, targetG)
            },
            shape = RoundedCornerShape(8.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            colors = ButtonDefaults.buttonColors(containerColor = colors.brandGreen, contentColor = Color.White),
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 44.dp)
                .testTag("fish_ai_estimate_button")
        ) {
            Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Estimate fish growth (AI)", style = MaterialTheme.typography.labelLarge)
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
