package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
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
import com.example.data.local.FishPondEntity
import com.example.data.local.PoultryBatchEntity
import com.example.data.local.PoultryHouseEntity
import com.example.ui.components.AgrivaInputField
import com.example.ui.components.PillFilterChip
import com.example.ui.state.FarmTab
import com.example.ui.state.FeedingSubTab
import com.example.ui.theme.AgrivaTheme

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
                Button(
                    onClick = onAdvanceProgress,
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = colors.brandGreen, contentColor = Color.White),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 44.dp)
                        .testTag("crop_detail_advance_button")
                ) {
                    Text("Log growth (+10%)", style = MaterialTheme.typography.labelLarge)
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
                Button(
                    onClick = {
                        val count = mortalityText.toIntOrNull() ?: 0
                        if (count <= 0) {
                            errorMsg = "Enter a count above 0."
                        } else {
                            onLogMortality(count)
                        }
                    },
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = colors.brandGreen, contentColor = Color.White),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 44.dp)
                        .testTag("batch_log_mortality_button")
                ) {
                    Text("Log mortality", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}
