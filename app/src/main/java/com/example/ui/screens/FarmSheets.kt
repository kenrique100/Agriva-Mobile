package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.CropCycleEntity
import com.example.data.local.CropCycleScheduleEntity
import com.example.data.local.CropCycleWithDetails
import com.example.data.local.CropDateUtils
import com.example.data.local.CropVarietyEntity
import com.example.data.local.FeedIngredientEntity
import com.example.data.local.FishPondEntity
import com.example.data.local.PoultryBatchEntity
import com.example.data.local.PoultryHouseEntity
import com.example.data.remote.GrowthAiState
import com.example.ui.components.AgrivaInputField
import com.example.ui.components.PillFilterChip
import com.example.ui.components.StatusPill
import com.example.ui.state.FarmTab
import com.example.ui.state.FeedingSubTab
import com.example.ui.state.formatIntComma
import com.example.ui.theme.AgrivaTheme
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FarmCreateBottomSheet(
    farmTab: FarmTab,
    feedingSubTab: FeedingSubTab,
    currency: String,
    onDismiss: () -> Unit,
    onAddBatch: (code: String, speciesAndHouse: String, birdCount: Int) -> Unit,
    onAddHouse: (name: String, blockMeta: String, species: String, capacity: Int) -> Unit,
    onAddCrop: (title: String, datesMeta: String) -> Unit,
    onAddPond: (name: String, siteMeta: String) -> Unit,
    onAddIngredient: (name: String, supplier: String, price: Long, stockKg: Int) -> Unit,
    onAddFormulation: (name: String, meta: String, cost: Long) -> Unit,
    onAddProduction: (name: String, quantityKg: Int, cost: Long) -> Unit,
    onAddForecast: (unitName: String, demandMeta: String) -> Unit,
    onAddStoreItem: (productName: String, stockMeta: String) -> Unit
) {
    val colors = AgrivaTheme.colors
    var poultryCreateHouse by remember { mutableStateOf(false) }
    var field1 by remember { mutableStateOf("") }
    var field2 by remember { mutableStateOf("") }
    var field3 by remember { mutableStateOf("") }
    var field4 by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val sheetTitle = when {
        farmTab == FarmTab.POULTRY && poultryCreateHouse -> "Add poultry house"
        farmTab == FarmTab.POULTRY -> "Add batch"
        farmTab == FarmTab.CROPS -> "New crop cycle"
        farmTab == FarmTab.FISHERY -> "Add pond"
        feedingSubTab == FeedingSubTab.INGREDIENTS -> "Add ingredient"
        feedingSubTab == FeedingSubTab.PRODUCTION -> "Log feed production"
        feedingSubTab == FeedingSubTab.FORECASTS -> "New forecast"
        feedingSubTab == FeedingSubTab.STORE -> "Update feed store"
        else -> "New formulation"
    }

    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = colors.cardBg) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(sheetTitle, style = MaterialTheme.typography.titleMedium, color = colors.primaryText)
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Filled.Close, contentDescription = "Close", tint = colors.mutedText)
                }
            }

            if (farmTab == FarmTab.POULTRY) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PillFilterChip(
                        label = "Batch",
                        selected = !poultryCreateHouse,
                        onClick = {
                            poultryCreateHouse = false
                            errorMsg = null
                        },
                        testTag = "poultry_sheet_mode_batch"
                    )
                    PillFilterChip(
                        label = "House",
                        selected = poultryCreateHouse,
                        onClick = {
                            poultryCreateHouse = true
                            errorMsg = null
                        },
                        testTag = "poultry_sheet_mode_house"
                    )
                }
            }

            when {
                farmTab == FarmTab.POULTRY && poultryCreateHouse -> {
                    AgrivaInputField("House name", field1, { field1 = it; errorMsg = null }, "e.g. House D", testTag = "farm_sheet_field1")
                    AgrivaInputField("Block / zone", field2, { field2 = it; errorMsg = null }, "e.g. North block", testTag = "farm_sheet_field2")
                    AgrivaInputField("Species", field3, { field3 = it; errorMsg = null }, "e.g. Layer", testTag = "farm_sheet_field3")
                    AgrivaInputField("Capacity (birds)", field4, { field4 = it.filter(Char::isDigit); errorMsg = null }, "2500", keyboardType = KeyboardType.Number, testTag = "farm_sheet_field4")
                }
                farmTab == FarmTab.POULTRY -> {
                    AgrivaInputField("Batch code", field1, { field1 = it; errorMsg = null }, "e.g. B-2026-09", testTag = "farm_sheet_field1")
                    AgrivaInputField("Species & house", field2, { field2 = it; errorMsg = null }, "e.g. Broiler · House B", testTag = "farm_sheet_field2")
                    AgrivaInputField("Initial birds", field3, { field3 = it.filter(Char::isDigit); errorMsg = null }, "1500", keyboardType = KeyboardType.Number, testTag = "farm_sheet_field3")
                }
                farmTab == FarmTab.CROPS -> {
                    AgrivaInputField("Crop & field", field1, { field1 = it; errorMsg = null }, "e.g. Soybeans – Field C", testTag = "farm_sheet_field1")
                    AgrivaInputField("Dates & area", field2, { field2 = it; errorMsg = null }, "e.g. Planted 26 Nov · 6.5 ha", testTag = "farm_sheet_field2")
                }
                farmTab == FarmTab.FISHERY -> {
                    AgrivaInputField("Pond & species", field1, { field1 = it; errorMsg = null }, "e.g. Pond 3 – Tilapia", testTag = "farm_sheet_field1")
                    AgrivaInputField("Site & stock count", field2, { field2 = it; errorMsg = null }, "e.g. Mfou site · 500 m² · 4,000 fish", testTag = "farm_sheet_field2")
                }
                feedingSubTab == FeedingSubTab.INGREDIENTS -> {
                    AgrivaInputField("Ingredient name", field1, { field1 = it; errorMsg = null }, "e.g. Yellow Maize", testTag = "farm_sheet_field1")
                    AgrivaInputField("Supplier", field2, { field2 = it; errorMsg = null }, "e.g. Bafoussam Coop", testTag = "farm_sheet_field2")
                    AgrivaInputField("Unit price ($currency/kg)", field3, { field3 = it.filter(Char::isDigit); errorMsg = null }, "350", keyboardType = KeyboardType.Number, testTag = "farm_sheet_field3")
                    AgrivaInputField("Stock (kg)", field4, { field4 = it.filter(Char::isDigit); errorMsg = null }, "400", keyboardType = KeyboardType.Number, testTag = "farm_sheet_field4")
                }
                feedingSubTab == FeedingSubTab.PRODUCTION -> {
                    AgrivaInputField("Feed produced", field1, { field1 = it; errorMsg = null }, "e.g. Broiler Finisher 19% CP", testTag = "farm_sheet_field1")
                    AgrivaInputField("Quantity (kg)", field2, { field2 = it.filter(Char::isDigit); errorMsg = null }, "500", keyboardType = KeyboardType.Number, testTag = "farm_sheet_field2")
                    AgrivaInputField("Batch cost ($currency)", field3, { field3 = it.filter(Char::isDigit); errorMsg = null }, "285000", keyboardType = KeyboardType.Number, testTag = "farm_sheet_field3")
                }
                feedingSubTab == FeedingSubTab.FORECASTS -> {
                    AgrivaInputField("House / Pond", field1, { field1 = it; errorMsg = null }, "e.g. Layers – House A", testTag = "farm_sheet_field1")
                    AgrivaInputField("Demand estimate", field2, { field2 = it; errorMsg = null }, "e.g. 1,840 birds · Total feed 6.2 t · 60 d", testTag = "farm_sheet_field2")
                }
                feedingSubTab == FeedingSubTab.STORE -> {
                    AgrivaInputField("Feed product", field1, { field1 = it; errorMsg = null }, "e.g. Catfish 32% CP (20 × 25 kg)", testTag = "farm_sheet_field1")
                    AgrivaInputField("Quantity & status", field2, { field2 = it; errorMsg = null }, "e.g. 500 kg in store · 80% target", testTag = "farm_sheet_field2")
                }
                else -> {
                    AgrivaInputField("Formulation name", field1, { field1 = it; errorMsg = null }, "e.g. Layer mash 17% CP", testTag = "farm_sheet_field1")
                    AgrivaInputField("Species & date", field2, { field2 = it; errorMsg = null }, "e.g. Layer · 20 Nov 2026", testTag = "farm_sheet_field2")
                    AgrivaInputField("Batch cost ($currency)", field3, { field3 = it.filter(Char::isDigit); errorMsg = null }, "320000", keyboardType = KeyboardType.Number, testTag = "farm_sheet_field3")
                }
            }

            if (errorMsg != null) {
                Text(errorMsg!!, style = MaterialTheme.typography.bodySmall, color = colors.error)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, colors.hairlineBorder),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
                    modifier = Modifier.defaultMinSize(minHeight = 44.dp)
                ) {
                    Text("Cancel", color = colors.mutedText)
                }
                Spacer(modifier = Modifier.width(10.dp))
                Button(
                    onClick = {
                        if (field1.isBlank() || field2.isBlank()) {
                            errorMsg = "Please complete all required fields."
                            return@Button
                        }
                        when {
                            farmTab == FarmTab.POULTRY && poultryCreateHouse -> {
                                onAddHouse(
                                    field1,
                                    field2,
                                    field3.ifBlank { "Layer" },
                                    field4.toIntOrNull() ?: 2000
                                )
                            }
                            farmTab == FarmTab.POULTRY -> {
                                val count = field3.toIntOrNull() ?: 1200
                                onAddBatch(field1, field2, count.coerceAtLeast(1))
                            }
                            farmTab == FarmTab.CROPS -> onAddCrop(field1, field2)
                            farmTab == FarmTab.FISHERY -> onAddPond(field1, field2)
                            feedingSubTab == FeedingSubTab.INGREDIENTS -> {
                                onAddIngredient(field1, field2, field3.toLongOrNull() ?: 400L, field4.toIntOrNull() ?: 100)
                            }
                            feedingSubTab == FeedingSubTab.PRODUCTION -> {
                                onAddProduction(
                                    field1,
                                    field2.toIntOrNull() ?: 500,
                                    field3.toLongOrNull() ?: 250_000L
                                )
                            }
                            feedingSubTab == FeedingSubTab.FORECASTS -> onAddForecast(field1, field2)
                            feedingSubTab == FeedingSubTab.STORE -> onAddStoreItem(field1, field2)
                            else -> onAddFormulation(field1, field2, field3.toLongOrNull() ?: 250_000L)
                        }
                    },
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = colors.brandGreen, contentColor = Color.White),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 44.dp)
                        .testTag("farm_sheet_save_button")
                ) {
                    Text("Save", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CropDetailDrawer(
    crop: CropCycleEntity,
    onAdvanceProgress: () -> Unit,
    onDismiss: () -> Unit
) {
    val colors = AgrivaTheme.colors
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = colors.cardBg) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(crop.title, style = MaterialTheme.typography.titleMedium, color = colors.primaryText)
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Filled.Close, contentDescription = "Close", tint = colors.mutedText)
                }
            }
            Text(crop.detailMeta, style = MaterialTheme.typography.bodySmall, color = colors.mutedText)
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = colors.canvasBg,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Cycle progress", style = MaterialTheme.typography.bodySmall, color = colors.mutedText)
                    Text("${crop.progressPercent}%", style = MaterialTheme.typography.labelLarge, color = colors.brandGreen)
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                OutlinedButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, colors.hairlineBorder),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
                    modifier = Modifier.defaultMinSize(minHeight = 44.dp)
                ) {
                    Text("Close", color = colors.mutedText)
                }
                Spacer(modifier = Modifier.width(10.dp))
                val isHarvested = crop.status == "Harvested"
                Button(
                    onClick = onAdvanceProgress,
                    enabled = !isHarvested,
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = colors.brandGreen, contentColor = Color.White),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 44.dp)
                        .testTag("crop_detail_advance_button")
                ) {
                    Text(if (isHarvested) "Harvested" else "Log growth (+10%)", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PondDetailDrawer(
    pond: FishPondEntity,
    onLogGrowthSample: () -> Unit,
    onEstimateAiGrowth: () -> Unit,
    onDismiss: () -> Unit
) {
    val colors = AgrivaTheme.colors
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = colors.cardBg) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(pond.name, style = MaterialTheme.typography.titleMedium, color = colors.primaryText)
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Filled.Close, contentDescription = "Close", tint = colors.mutedText)
                }
            }
            Text(
                text = "${pond.siteMeta} · Avg weight 312 g · Mortality 2.4%",
                style = MaterialTheme.typography.bodySmall,
                color = colors.mutedText
            )
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = colors.canvasBg,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(pond.targetLabel, style = MaterialTheme.typography.bodySmall, color = colors.mutedText)
                    Text("${pond.progressPercent}%", style = MaterialTheme.typography.labelLarge, color = colors.info)
                }
            }
            OutlinedButton(
                onClick = onEstimateAiGrowth,
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, colors.brandGreen),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 44.dp)
                    .testTag("pond_detail_ai_growth_button")
            ) {
                Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = colors.brandGreen, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("AI fish growth estimate", style = MaterialTheme.typography.labelLarge, color = colors.brandGreen)
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                OutlinedButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, colors.hairlineBorder),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
                    modifier = Modifier.defaultMinSize(minHeight = 44.dp)
                ) {
                    Text("Close", color = colors.mutedText)
                }
                Spacer(modifier = Modifier.width(10.dp))
                Button(
                    onClick = onLogGrowthSample,
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = colors.brandGreen, contentColor = Color.White),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 44.dp)
                        .testTag("pond_detail_log_sample_button")
                ) {
                    Text("Log growth sample", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HouseDetailDrawer(
    house: PoultryHouseEntity,
    onDismiss: () -> Unit
) {
    val colors = AgrivaTheme.colors
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = colors.cardBg) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("${house.name} · ${house.species}", style = MaterialTheme.typography.titleMedium, color = colors.primaryText)
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Filled.Close, contentDescription = "Close", tint = colors.mutedText)
                }
            }
            Text(house.blockMeta, style = MaterialTheme.typography.bodySmall, color = colors.mutedText)
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = colors.canvasBg,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Birds: ${house.birdsCount} · Batches: ${house.batchesCount}", style = MaterialTheme.typography.bodySmall, color = colors.primaryText)
                    Text("${house.occupancyPercent}% occupied", style = MaterialTheme.typography.labelLarge, color = colors.brandGreen)
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                Button(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = colors.brandGreen, contentColor = Color.White),
                    modifier = Modifier.defaultMinSize(minHeight = 44.dp)
                ) {
                    Text("Done", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BatchDetailDrawer(
    batch: PoultryBatchEntity,
    onLogMortality: (Int) -> Unit,
    onEstimateAiGrowth: () -> Unit,
    onDismiss: () -> Unit
) {
    val colors = AgrivaTheme.colors
    var mortalityText by remember { mutableStateOf("5") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = colors.cardBg) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(batch.code, style = MaterialTheme.typography.titleMedium, color = colors.primaryText)
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Filled.Close, contentDescription = "Close", tint = colors.mutedText)
                }
            }
            Text(batch.speciesAndHouse, style = MaterialTheme.typography.bodySmall, color = colors.mutedText)
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = colors.canvasBg,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Live: ${batch.liveBirds} / ${batch.initialBirds}",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.primaryText
                    )
                    Text(
                        batch.status,
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.brandGreen
                    )
                }
            }
            OutlinedButton(
                onClick = onEstimateAiGrowth,
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, colors.brandGreen),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 44.dp)
                    .testTag("batch_detail_ai_growth_button")
            ) {
                Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = colors.brandGreen, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("AI batch growth estimate", style = MaterialTheme.typography.labelLarge, color = colors.brandGreen)
            }
            AgrivaInputField(
                label = "Log mortality count",
                value = mortalityText,
                onValueChange = { mortalityText = it.filter(Char::isDigit); errorMsg = null },
                placeholder = "5",
                keyboardType = KeyboardType.Number,
                testTag = "batch_mortality_input"
            )
            if (errorMsg != null) {
                Text(errorMsg!!, style = MaterialTheme.typography.bodySmall, color = colors.error)
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                OutlinedButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, colors.hairlineBorder),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
                    modifier = Modifier.defaultMinSize(minHeight = 44.dp)
                ) {
                    Text("Close", color = colors.mutedText)
                }
                Spacer(modifier = Modifier.width(10.dp))
                val isCompleted = batch.status == "Completed"
                Button(
                    onClick = {
                        val count = mortalityText.toIntOrNull() ?: 0
                        if (count <= 0) {
                            errorMsg = "Enter a count above 0."
                        } else {
                            onLogMortality(count)
                        }
                    },
                    enabled = !isCompleted,
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = colors.brandGreen, contentColor = Color.White),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 44.dp)
                        .testTag("batch_log_mortality_button")
                ) {
                    Text(if (isCompleted) "Completed" else "Log mortality", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GrowthAiResultBottomSheet(
    state: GrowthAiState,
    onRetry: (() -> Unit)?,
    onDismiss: () -> Unit
) {
    val colors = AgrivaTheme.colors
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = colors.cardBg) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        tint = colors.brandGreen,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = when (state) {
                            is GrowthAiState.Loading -> "AI ${state.speciesCategory} Growth"
                            is GrowthAiState.Success -> "${state.speciesCategory} Growth Forecast"
                            is GrowthAiState.Error -> "AI Growth Forecast"
                            GrowthAiState.Idle -> "AI Growth Forecast"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.primaryText
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Filled.Close, contentDescription = "Close", tint = colors.mutedText)
                }
            }

            when (state) {
                is GrowthAiState.Loading -> {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = colors.canvasBg,
                        border = BorderStroke(1.dp, colors.hairlineBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("growth_ai_loading_card")
                    ) {
                        Row(
                            modifier = Modifier.padding(18.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            CircularProgressIndicator(
                                color = colors.brandGreen,
                                modifier = Modifier.size(28.dp),
                                strokeWidth = 3.dp
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "Analyzing ${state.subjectLabel}...",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = colors.primaryText
                                )
                                Text(
                                    text = "Computing growth curve, FCR projection & daily ration guidance.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.mutedText
                                )
                            }
                        }
                    }
                }

                is GrowthAiState.Error -> {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = colors.errorContainer,
                        border = BorderStroke(1.dp, colors.error.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("growth_ai_error_card")
                    ) {
                        Text(
                            text = state.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.error,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        OutlinedButton(
                            onClick = onDismiss,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, colors.hairlineBorder),
                            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
                            modifier = Modifier.defaultMinSize(minHeight = 44.dp)
                        ) {
                            Text("Close", color = colors.mutedText)
                        }
                        if (onRetry != null) {
                            Spacer(modifier = Modifier.width(10.dp))
                            Button(
                                onClick = onRetry,
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = colors.brandGreen,
                                    contentColor = Color.White
                                ),
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 44.dp)
                                    .testTag("growth_ai_retry_button")
                            ) {
                                Text("Retry", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }

                is GrowthAiState.Success -> {
                    val est = state.estimate
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = state.subjectLabel,
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.primaryText
                        )
                        StatusPill(
                            text = "+${est.expectedGrowthPercentNext14Days}% / 14d",
                            containerColor = colors.successContainer,
                            contentColor = colors.success
                        )
                    }

                    Text(
                        text = est.summary,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.primaryText
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AiMetricTile(
                            label = "Current avg",
                            value = "${formatIntComma(est.estimatedCurrentAvgWeightGrams)} g",
                            modifier = Modifier.weight(1f)
                        )
                        AiMetricTile(
                            label = "Target harvest",
                            value = "${formatIntComma(est.projectedHarvestWeightGrams)} g",
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AiMetricTile(
                            label = "Days to target",
                            value = "${est.estimatedDaysToTarget} days",
                            modifier = Modifier.weight(1f)
                        )
                        AiMetricTile(
                            label = "Projected FCR",
                            value = String.format(Locale.US, "%.2f", est.projectedFeedConversionRatio),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    if (est.recommendedDailyRationNote.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = colors.infoContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "Daily ration guidance",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = colors.info
                                )
                                Text(
                                    text = est.recommendedDailyRationNote,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.primaryText
                                )
                            }
                        }
                    }

                    if (est.keyActions.isNotEmpty()) {
                        HorizontalDivider(color = colors.hairlineBorder)
                        Text(
                            text = "Recommended farm actions",
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.primaryText
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            est.keyActions.forEachIndexed { index, action ->
                                Text(
                                    text = "${index + 1}. $action",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.mutedText
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Button(
                            onClick = onDismiss,
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.brandGreen,
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .defaultMinSize(minHeight = 44.dp)
                                .testTag("growth_ai_done_button")
                        ) {
                            Text("Done", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }

                GrowthAiState.Idle -> Unit
            }
        }
    }
}

@Composable
private fun AiMetricTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    val colors = AgrivaTheme.colors
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = colors.canvasBg,
        border = BorderStroke(1.dp, colors.hairlineBorder),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(label, style = MaterialTheme.typography.bodySmall, color = colors.mutedText)
            Text(value, style = MaterialTheme.typography.titleMedium, color = colors.primaryText)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateCropScheduleBottomSheet(
    varieties: List<CropVarietyEntity>,
    onCreate: (
        varietyId: Long,
        fieldName: String,
        areaHectares: Double,
        plantingDateIso: String,
        expectedHarvestDateIso: String,
        expectedYieldKg: Double,
        notes: String
    ) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = AgrivaTheme.colors
    var selectedVariety by remember(varieties) { mutableStateOf(varieties.firstOrNull()) }
    var fieldName by remember { mutableStateOf("Field C – South Loam") }
    var areaText by remember { mutableStateOf("5.0") }
    val initialPlanting = remember { CropDateUtils.todayIso() }
    var plantingDate by remember { mutableStateOf(initialPlanting) }
    var harvestDate by remember {
        mutableStateOf(
            CropDateUtils.addDaysIso(
                initialPlanting,
                varieties.firstOrNull()?.defaultMaturityDays ?: 120
            )
        )
    }
    var expectedYieldText by remember {
        val defaultYield = (varieties.firstOrNull()?.baselineYieldKgPerHa ?: 4000.0) * 5.0
        mutableStateOf(defaultYield.toInt().toString())
    }
    var notes by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = colors.cardBg) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Schedule crop cycle", style = MaterialTheme.typography.titleMedium, color = colors.primaryText)
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Filled.Close, contentDescription = "Close", tint = colors.mutedText)
                }
            }

            if (varieties.isNotEmpty()) {
                Text("Crop & variety", style = MaterialTheme.typography.labelLarge, color = colors.primaryText)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    varieties.forEach { variety ->
                        PillFilterChip(
                            label = "${variety.cropName} (${variety.varietyCode})",
                            selected = selectedVariety?.varietyId == variety.varietyId,
                            onClick = {
                                selectedVariety = variety
                                if (CropDateUtils.isValidIsoDate(plantingDate)) {
                                    harvestDate = CropDateUtils.addDaysIso(plantingDate, variety.defaultMaturityDays)
                                }
                                val ha = areaText.toDoubleOrNull() ?: 5.0
                                expectedYieldText = (ha * variety.baselineYieldKgPerHa).toInt().toString()
                                errorMsg = null
                            },
                            testTag = "crop_schedule_variety_${variety.varietyId}"
                        )
                    }
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AgrivaInputField(
                    label = "Field / plot",
                    value = fieldName,
                    onValueChange = { fieldName = it; errorMsg = null },
                    placeholder = "Field C",
                    testTag = "crop_schedule_field_input",
                    modifier = Modifier.weight(1f)
                )
                AgrivaInputField(
                    label = "Area (ha)",
                    value = areaText,
                    onValueChange = { raw ->
                        val cleaned = raw.filter { it.isDigit() || it == '.' }
                        areaText = cleaned
                        val ha = cleaned.toDoubleOrNull()
                        val v = selectedVariety
                        if (ha != null && v != null) {
                            expectedYieldText = (ha * v.baselineYieldKgPerHa).toInt().toString()
                        }
                        errorMsg = null
                    },
                    placeholder = "5.0",
                    keyboardType = KeyboardType.Decimal,
                    testTag = "crop_schedule_area_input",
                    modifier = Modifier.width(108.dp)
                )
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AgrivaInputField(
                    label = "Planting date",
                    value = plantingDate,
                    onValueChange = {
                        plantingDate = it
                        val v = selectedVariety
                        if (v != null && CropDateUtils.isValidIsoDate(it)) {
                            harvestDate = CropDateUtils.addDaysIso(it, v.defaultMaturityDays)
                        }
                        errorMsg = null
                    },
                    placeholder = "YYYY-MM-DD",
                    testTag = "crop_schedule_planting_input",
                    modifier = Modifier.weight(1f)
                )
                AgrivaInputField(
                    label = "Expected harvest",
                    value = harvestDate,
                    onValueChange = { harvestDate = it; errorMsg = null },
                    placeholder = "YYYY-MM-DD",
                    testTag = "crop_schedule_harvest_input",
                    modifier = Modifier.weight(1f)
                )
            }

            AgrivaInputField(
                label = "Expected yield (kg)",
                value = expectedYieldText,
                onValueChange = { expectedYieldText = it.filter { ch -> ch.isDigit() || ch == '.' }; errorMsg = null },
                placeholder = "21000",
                keyboardType = KeyboardType.Decimal,
                testTag = "crop_schedule_yield_input"
            )

            AgrivaInputField(
                label = "Agronomic notes (optional)",
                value = notes,
                onValueChange = { notes = it },
                placeholder = "Basal fertilizer or spacing notes",
                testTag = "crop_schedule_notes_input"
            )

            if (errorMsg != null) {
                Text(errorMsg!!, style = MaterialTheme.typography.bodySmall, color = colors.error)
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                OutlinedButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, colors.hairlineBorder),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
                    modifier = Modifier.defaultMinSize(minHeight = 44.dp)
                ) {
                    Text("Cancel", color = colors.mutedText)
                }
                Spacer(modifier = Modifier.width(10.dp))
                Button(
                    onClick = {
                        val variety = selectedVariety
                        val area = areaText.toDoubleOrNull() ?: 0.0
                        val expectedKg = expectedYieldText.toDoubleOrNull() ?: 0.0
                        when {
                            variety == null -> errorMsg = "Select a crop variety."
                            fieldName.isBlank() -> errorMsg = "Enter a field name."
                            area <= 0.0 -> errorMsg = "Enter area above 0 ha."
                            !CropDateUtils.isValidIsoDate(plantingDate) -> errorMsg = "Use YYYY-MM-DD for planting date."
                            !CropDateUtils.isValidIsoDate(harvestDate) -> errorMsg = "Use YYYY-MM-DD for harvest date."
                            expectedKg <= 0.0 -> errorMsg = "Enter expected yield above 0 kg."
                            else -> onCreate(
                                variety.varietyId,
                                fieldName,
                                area,
                                plantingDate,
                                harvestDate,
                                expectedKg,
                                notes
                            )
                        }
                    },
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = colors.brandGreen, contentColor = Color.White),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 44.dp)
                        .testTag("crop_schedule_save_button")
                ) {
                    Text("Save schedule", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CropScheduleDetailDrawer(
    detail: CropCycleWithDetails,
    onLogProjection: (projectedYieldKg: Double, progressPercent: Int, note: String) -> Unit,
    onRecordHarvest: (actualHarvestDateIso: String, actualYieldKg: Double) -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit
) {
    val colors = AgrivaTheme.colors
    val sched = detail.schedule
    val varietyLabel = detail.variety?.let { "${it.cropName} (${it.varietyCode})" } ?: sched.cycleCode
    val isHarvested = sched.cycleStatus == "Harvested"

    var projectedYieldInput by remember(sched.cycleId) { mutableStateOf(sched.expectedYieldKg.toInt().toString()) }
    var progressInput by remember(sched.cycleId) {
        mutableStateOf((detail.observations.lastOrNull()?.growthProgressPercent ?: 40).toString())
    }
    var observationNote by remember { mutableStateOf("") }
    var harvestDateInput by remember(sched.cycleId) {
        mutableStateOf(sched.actualHarvestDateIso ?: CropDateUtils.todayIso())
    }
    var actualYieldInput by remember(sched.cycleId) {
        mutableStateOf((sched.actualYieldKg ?: sched.expectedYieldKg).toInt().toString())
    }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = colors.cardBg) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(varietyLabel, style = MaterialTheme.typography.titleMedium, color = colors.primaryText)
                    Text("${sched.fieldName} · ${sched.areaHectares} ha", style = MaterialTheme.typography.bodySmall, color = colors.mutedText)
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Filled.Close, contentDescription = "Close", tint = colors.mutedText)
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AiMetricTile("Planted", sched.plantingDateIso, Modifier.weight(1f))
                AiMetricTile(
                    label = if (isHarvested) "Harvested" else "Expected harvest",
                    value = sched.actualHarvestDateIso ?: sched.expectedHarvestDateIso,
                    modifier = Modifier.weight(1f)
                )
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AiMetricTile(
                    label = "Expected yield",
                    value = "${formatIntComma(sched.expectedYieldKg.toInt())} kg",
                    modifier = Modifier.weight(1f)
                )
                AiMetricTile(
                    label = "Actual yield",
                    value = sched.actualYieldKg?.let { "${formatIntComma(it.toInt())} kg" } ?: "Pending",
                    modifier = Modifier.weight(1f)
                )
            }

            if (detail.observations.isNotEmpty()) {
                Text("Yield observations (${detail.observations.size})", style = MaterialTheme.typography.labelLarge, color = colors.primaryText)
                detail.observations.takeLast(3).forEach { obs ->
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = colors.canvasBg,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                "${obs.recordedDateIso} · ${formatIntComma(obs.projectedYieldKg.toInt())} kg (${obs.growthProgressPercent}%)",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.primaryText
                            )
                            Text(obs.observationNote, style = MaterialTheme.typography.bodySmall, color = colors.mutedText)
                        }
                    }
                }
            }

            if (!isHarvested) {
                HorizontalDivider(color = colors.hairlineBorder)
                Text("Update expected yield / log check", style = MaterialTheme.typography.labelLarge, color = colors.primaryText)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    AgrivaInputField(
                        label = "Projected kg",
                        value = projectedYieldInput,
                        onValueChange = { projectedYieldInput = it.filter(Char::isDigit); errorMsg = null },
                        placeholder = "52500",
                        keyboardType = KeyboardType.Number,
                        testTag = "crop_detail_projected_yield_input",
                        modifier = Modifier.weight(1f)
                    )
                    AgrivaInputField(
                        label = "Progress %",
                        value = progressInput,
                        onValueChange = { progressInput = it.filter(Char::isDigit).take(3); errorMsg = null },
                        placeholder = "75",
                        keyboardType = KeyboardType.Number,
                        testTag = "crop_detail_progress_input",
                        modifier = Modifier.width(104.dp)
                    )
                }
                AgrivaInputField(
                    label = "Field note",
                    value = observationNote,
                    onValueChange = { observationNote = it },
                    placeholder = "Ear filling / moisture check",
                    testTag = "crop_detail_note_input"
                )
                OutlinedButton(
                    onClick = {
                        val kg = projectedYieldInput.toDoubleOrNull() ?: 0.0
                        val pct = progressInput.toIntOrNull() ?: 0
                        if (kg <= 0.0) {
                            errorMsg = "Enter a projected yield above 0 kg."
                        } else {
                            onLogProjection(kg, pct, observationNote)
                        }
                    },
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, colors.brandGreen),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 44.dp)
                        .testTag("crop_detail_save_projection_button")
                ) {
                    Text("Save yield projection", style = MaterialTheme.typography.labelLarge, color = colors.brandGreen)
                }

                HorizontalDivider(color = colors.hairlineBorder)
                Text("Record actual harvest", style = MaterialTheme.typography.labelLarge, color = colors.primaryText)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    AgrivaInputField(
                        label = "Harvest date",
                        value = harvestDateInput,
                        onValueChange = { harvestDateInput = it; errorMsg = null },
                        placeholder = "YYYY-MM-DD",
                        testTag = "crop_detail_actual_date_input",
                        modifier = Modifier.weight(1f)
                    )
                    AgrivaInputField(
                        label = "Actual yield (kg)",
                        value = actualYieldInput,
                        onValueChange = { actualYieldInput = it.filter(Char::isDigit); errorMsg = null },
                        placeholder = "52500",
                        keyboardType = KeyboardType.Number,
                        testTag = "crop_detail_actual_yield_input",
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            if (errorMsg != null) {
                Text(errorMsg!!, style = MaterialTheme.typography.bodySmall, color = colors.error)
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                OutlinedButton(
                    onClick = onDelete,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, colors.error.copy(alpha = 0.4f)),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 44.dp)
                        .testTag("crop_schedule_delete_button")
                ) {
                    Text("Delete", color = colors.error)
                }
                if (!isHarvested) {
                    Button(
                        onClick = {
                            val kg = actualYieldInput.toDoubleOrNull() ?: 0.0
                            if (!CropDateUtils.isValidIsoDate(harvestDateInput)) {
                                errorMsg = "Use YYYY-MM-DD for actual harvest date."
                            } else if (kg <= 0.0) {
                                errorMsg = "Enter actual yield above 0 kg."
                            } else {
                                onRecordHarvest(harvestDateInput, kg)
                            }
                        },
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = colors.brandGreen, contentColor = Color.White),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 44.dp)
                            .testTag("crop_schedule_mark_harvested_button")
                    ) {
                        Text("Record harvest", style = MaterialTheme.typography.labelLarge)
                    }
                } else {
                    Button(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = colors.brandGreen, contentColor = Color.White),
                        modifier = Modifier.defaultMinSize(minHeight = 44.dp)
                    ) {
                        Text("Done", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}
