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
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Blender
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Egg
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Water
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.components.AgrivaCard
import com.example.ui.components.AgrivaInputField
import com.example.ui.components.AgrivaMobileHeader
import com.example.ui.components.AgrivaProgressBar
import com.example.ui.components.IncomeExpensesLineChart
import com.example.ui.components.KpiCard
import com.example.ui.components.MonoCodeText
import com.example.ui.components.PillFilterChip
import com.example.ui.components.StatusPill
import com.example.ui.state.AgrivaUiState
import com.example.ui.state.FarmTab
import com.example.ui.state.FinanceTab
import com.example.ui.state.formatCompactCurrency
import com.example.ui.state.formatFullCurrency
import com.example.ui.theme.AgrivaTheme
import com.example.ui.theme.MonoSmallStyle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    uiState: AgrivaUiState,
    isExpanded: Boolean,
    onSetScope: (String) -> Unit,
    onAddTransaction: (kind: String, description: String, amount: Long, categoryTag: String?, categoryGroup: String?) -> Unit,
    onNavigateFinance: (FinanceTab) -> Unit,
    onNavigateFarm: (FarmTab) -> Unit,
    onNavigateTeam: () -> Unit,
    onNavigateMore: () -> Unit
) {
    val colors = AgrivaTheme.colors
    val currency = uiState.session.currency
    var showTxSheet by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }

    val filteredTransactions = remember(uiState.transactions, searchQuery) {
        if (searchQuery.isBlank()) {
            uiState.transactions.take(4)
        } else {
            val q = searchQuery.trim()
            uiState.transactions.filter {
                it.title.contains(q, ignoreCase = true) ||
                    it.refCode.contains(q, ignoreCase = true) ||
                    it.categoryTag.contains(q, ignoreCase = true)
            }.take(4)
        }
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
                eyebrow = "Good morning,",
                title = uiState.session.firstName,
                actions = {
                    Surface(
                        shape = CircleShape,
                        color = colors.cardBg,
                        border = BorderStroke(1.dp, colors.hairlineBorder),
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onNavigateMore)
                            .testTag("dashboard_notifications_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.Notifications,
                                contentDescription = "Notifications",
                                tint = colors.primaryText,
                                modifier = Modifier.size(20.dp)
                            )
                        }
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
                    Text(
                        text = "Dashboard",
                        style = MaterialTheme.typography.headlineLarge,
                        color = colors.primaryText
                    )
                    Text(
                        text = "Monitor your farm's finances, operations and team.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.mutedText
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = {
                            Text("Search...", style = MaterialTheme.typography.bodyMedium, color = colors.mutedText)
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Filled.Search,
                                contentDescription = null,
                                tint = colors.mutedText,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = colors.cardBg,
                            unfocusedContainerColor = colors.cardBg,
                            focusedBorderColor = colors.brandGreen,
                            unfocusedBorderColor = colors.hairlineBorder
                        ),
                        modifier = Modifier
                            .width(210.dp)
                            .testTag("dashboard_desktop_search")
                    )
                    OutlinedButton(
                        onClick = { onNavigateFinance(FinanceTab.INCOME) },
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, colors.hairlineBorder),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 44.dp)
                            .testTag("dashboard_header_new_income")
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("New income", style = MaterialTheme.typography.labelLarge)
                    }
                    Button(
                        onClick = { onNavigateFinance(FinanceTab.EXPENSES) },
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = colors.brandGreen, contentColor = Color.White),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 44.dp)
                            .testTag("dashboard_header_new_expense")
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("New expense", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        // Workspace Mode Switcher
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (isExpanded) {
                Text(
                    text = "Welcome back, ${uiState.session.firstName}!",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.primaryText
                )
            }
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = colors.cardBg,
                border = BorderStroke(1.dp, colors.hairlineBorder)
            ) {
                Row(modifier = Modifier.padding(4.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    ScopeChip(
                        label = "Personal",
                        selected = uiState.workspaceScope == "personal",
                        onClick = { onSetScope("personal") },
                        testTag = "scope_personal"
                    )
                    ScopeChip(
                        label = "Farm",
                        selected = uiState.workspaceScope == "farm",
                        onClick = { onSetScope("farm") },
                        testTag = "scope_farm"
                    )
                }
            }
        }

        if (isExpanded) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    modifier = Modifier.weight(2f),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    DashboardKpiRow(uiState, currency, isExpanded = true)
                    IncomeVsExpensesCard()
                }
                Box(modifier = Modifier.weight(1f)) {
                    FarmBalanceHeroCard(uiState, currency, onAddTransaction = { showTxSheet = true })
                }
            }
        } else {
            FarmBalanceHeroCard(uiState, currency, onAddTransaction = { showTxSheet = true })
            MobileQuickActionsRow(
                onNewIncome = { onNavigateFinance(FinanceTab.INCOME) },
                onNewExpense = { onNavigateFinance(FinanceTab.EXPENSES) },
                onPoultry = { onNavigateFarm(FarmTab.POULTRY) },
                onFeeding = { onNavigateFarm(FarmTab.FEEDING) }
            )
            DashboardKpiRow(uiState, currency, isExpanded = false)
            IncomeVsExpensesCard()
        }

        // Bottom Grid: Team Productivity, Farm Operations, Recent Transactions
        if (isExpanded) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.Top
            ) {
                TeamProductivityCard(
                    uiState = uiState,
                    onViewPersonnel = onNavigateTeam,
                    modifier = Modifier.weight(1f)
                )
                FarmOperationsCard(
                    uiState = uiState,
                    onNavigateFarm = onNavigateFarm,
                    modifier = Modifier.weight(1f)
                )
                RecentTransactionsCard(
                    transactions = filteredTransactions,
                    currency = currency,
                    onViewAll = { onNavigateFinance(FinanceTab.TRANSACTIONS) },
                    modifier = Modifier.weight(1f)
                )
            }
        } else {
            TeamProductivityCard(uiState = uiState, onViewPersonnel = onNavigateTeam)
            FarmOperationsCard(uiState = uiState, onNavigateFarm = onNavigateFarm)
            RecentTransactionsCard(
                transactions = filteredTransactions,
                currency = currency,
                onViewAll = { onNavigateFinance(FinanceTab.TRANSACTIONS) }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))
    }

    if (showTxSheet) {
        NewTransactionBottomSheet(
            currency = currency,
            defaultKind = "income",
            title = "New transaction",
            onDismiss = { showTxSheet = false },
            onSave = { kind, desc, amt, catTag, catGroup ->
                onAddTransaction(kind, desc, amt, catTag, catGroup)
                showTxSheet = false
            }
        )
    }
}

@Composable
private fun ScopeChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    val colors = AgrivaTheme.colors
    Box(
        modifier = Modifier
            .defaultMinSize(minHeight = 36.dp)
            .clip(RoundedCornerShape(7.dp))
            .background(if (selected) colors.brandGreen else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 7.dp)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
            color = if (selected) Color.White else colors.mutedText
        )
    }
}

@Composable
private fun FarmBalanceHeroCard(
    uiState: AgrivaUiState,
    currency: String,
    onAddTransaction: () -> Unit
) {
    val colors = AgrivaTheme.colors
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = colors.brandForest,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (uiState.workspaceScope == "personal") "Personal balance" else "Farm balance",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.8f)
                )
                StatusPill(
                    text = currency,
                    containerColor = colors.brandForestActive,
                    contentColor = Color.White
                )
            }

            Column {
                Text(
                    text = "Net position",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.72f)
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = formatFullCurrency(uiState.netPositionXaf, currency),
                    style = MaterialTheme.typography.displayMedium,
                    color = Color.White,
                    modifier = Modifier.testTag("hero_balance_value")
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                    Column {
                        Text(
                            text = "Net gain",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.72f)
                        )
                        Text(
                            text = formatCompactCurrency(uiState.farmNetGainXaf, currency),
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White
                        )
                    }
                    Column {
                        Text(
                            text = "Investments",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.72f)
                        )
                        Text(
                            text = formatCompactCurrency(uiState.totalInvestmentsXaf, currency),
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White
                        )
                    }
                }
            }

            Button(
                onClick = onAddTransaction,
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.brandAmber,
                    contentColor = colors.brandForest
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("dashboard_add_transaction_button")
            ) {
                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Add transaction", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun MobileQuickActionsRow(
    onNewIncome: () -> Unit,
    onNewExpense: () -> Unit,
    onPoultry: () -> Unit,
    onFeeding: () -> Unit
) {
    val colors = AgrivaTheme.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        QuickActionTile(
            label = "New income",
            icon = Icons.AutoMirrored.Filled.TrendingUp,
            tint = colors.brandGreen,
            onClick = onNewIncome,
            testTag = "quick_action_income",
            modifier = Modifier.weight(1f)
        )
        QuickActionTile(
            label = "New expense",
            icon = Icons.AutoMirrored.Filled.TrendingDown,
            tint = colors.error,
            onClick = onNewExpense,
            testTag = "quick_action_expense",
            modifier = Modifier.weight(1f)
        )
        QuickActionTile(
            label = "Poultry",
            icon = Icons.Filled.Egg,
            tint = colors.info,
            onClick = onPoultry,
            testTag = "quick_action_poultry",
            modifier = Modifier.weight(1f)
        )
        QuickActionTile(
            label = "Feeding",
            icon = Icons.Filled.Blender,
            tint = colors.warning,
            onClick = onFeeding,
            testTag = "quick_action_feeding",
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun QuickActionTile(
    label: String,
    icon: ImageVector,
    tint: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val colors = AgrivaTheme.colors
    AgrivaCard(
        modifier = modifier.testTag(testTag),
        cornerRadius = 12.dp,
        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 10.dp),
        onClick = onClick
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = colors.primaryText,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun DashboardKpiRow(
    uiState: AgrivaUiState,
    currency: String,
    isExpanded: Boolean
) {
    val colors = AgrivaTheme.colors
    if (isExpanded) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            KpiCard(
                label = "Total income",
                value = formatCompactCurrency(uiState.totalIncomeXaf, currency),
                badgeText = "↑ 11.9%",
                badgeContainer = colors.successContainer,
                badgeContent = colors.success,
                modifier = Modifier.weight(1f)
            )
            KpiCard(
                label = "Total expenses",
                value = formatCompactCurrency(uiState.totalExpensesXaf, currency),
                badgeText = "↑ 4.2%",
                badgeContainer = colors.errorContainer,
                badgeContent = colors.error,
                modifier = Modifier.weight(1f)
            )
            KpiCard(
                label = "Investments",
                value = formatCompactCurrency(uiState.totalInvestmentsXaf, currency),
                badgeText = "${uiState.activeInvestmentsCount} active · ${uiState.totalInvestmentsCount} total",
                badgeContainer = colors.canvasBg,
                badgeContent = colors.mutedText,
                modifier = Modifier.weight(1f)
            )
        }
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                KpiCard(
                    label = "Total income",
                    value = formatCompactCurrency(uiState.totalIncomeXaf, currency),
                    badgeText = "↑ 11.9%",
                    badgeContainer = colors.successContainer,
                    badgeContent = colors.success,
                    modifier = Modifier.weight(1f)
                )
                KpiCard(
                    label = "Total expenses",
                    value = formatCompactCurrency(uiState.totalExpensesXaf, currency),
                    badgeText = "↑ 4.2%",
                    badgeContainer = colors.errorContainer,
                    badgeContent = colors.error,
                    modifier = Modifier.weight(1f)
                )
            }
            KpiCard(
                label = "Investments",
                value = formatCompactCurrency(uiState.totalInvestmentsXaf, currency),
                badgeText = "${uiState.activeInvestmentsCount} active of ${uiState.totalInvestmentsCount} total",
                badgeContainer = colors.canvasBg,
                badgeContent = colors.mutedText,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun IncomeVsExpensesCard() {
    val colors = AgrivaTheme.colors
    var isQuarterly by remember { mutableStateOf(false) }

    AgrivaCard(cornerRadius = 16.dp) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Income vs expenses",
                style = MaterialTheme.typography.titleMedium,
                color = colors.primaryText
            )
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = colors.cardBg,
                border = BorderStroke(1.dp, colors.hairlineBorder),
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .clickable { isQuarterly = !isQuarterly }
                    .testTag("dashboard_chart_period_toggle")
            ) {
                Text(
                    text = if (isQuarterly) "Quarterly view" else "Monthly view",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.brandGreen,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            LegendDot("Income", colors.brandGreen)
            LegendDot("Expenses", colors.error)
        }
        Spacer(modifier = Modifier.height(10.dp))
        IncomeExpensesLineChart(isQuarterly = isQuarterly)
    }
}

@Composable
private fun LegendDot(label: String, dotColor: Color) {
    val colors = AgrivaTheme.colors
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(dotColor)
        )
        Text(text = label, style = MaterialTheme.typography.bodySmall, color = colors.mutedText)
    }
}

@Composable
private fun TeamProductivityCard(
    uiState: AgrivaUiState,
    onViewPersonnel: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = AgrivaTheme.colors
    val members = uiState.personnel.filter { it.productivityPercent != null }.take(4)

    AgrivaCard(cornerRadius = 16.dp, modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Team productivity",
                style = MaterialTheme.typography.titleMedium,
                color = colors.primaryText
            )
            TextButton(
                onClick = onViewPersonnel,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                modifier = Modifier
                    .defaultMinSize(minHeight = 40.dp)
                    .testTag("dashboard_personnel_link")
            ) {
                Text(
                    text = "Personnel >",
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.brandGreen
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            members.forEach { member ->
                val barColor = when (member.accentTone) {
                    "amber" -> colors.brandAmber
                    "blue" -> colors.info
                    "red" -> colors.error
                    else -> colors.brandGreen
                }
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${member.name} · ${member.department}",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.primaryText
                        )
                        Text(
                            text = "${member.hoursWorked} / ${member.targetHours} h",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.mutedText
                        )
                    }
                    AgrivaProgressBar(
                        percent = member.productivityPercent ?: 0,
                        barColor = barColor
                    )
                }
            }
        }
    }
}

@Composable
private fun FarmOperationsCard(
    uiState: AgrivaUiState,
    onNavigateFarm: (FarmTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = AgrivaTheme.colors
    AgrivaCard(cornerRadius = 16.dp, modifier = modifier) {
        Text(
            text = "Farm operations",
            style = MaterialTheme.typography.titleMedium,
            color = colors.primaryText
        )
        Spacer(modifier = Modifier.height(12.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            FarmOpQuickRow(
                label = "Crop cycles",
                badge = "${uiState.activeCropCyclesCount} growing",
                icon = Icons.Filled.Spa,
                iconBg = colors.successContainer,
                iconTint = colors.success,
                onClick = { onNavigateFarm(FarmTab.CROPS) },
                testTag = "dashboard_op_crops"
            )
            FarmOpQuickRow(
                label = "Fish ponds",
                badge = "${uiState.activePondsCount} stocked",
                icon = Icons.Filled.Water,
                iconBg = colors.infoContainer,
                iconTint = colors.info,
                onClick = { onNavigateFarm(FarmTab.FISHERY) },
                testTag = "dashboard_op_fishery"
            )
            FarmOpQuickRow(
                label = "Poultry batches",
                badge = "${uiState.poultryBatches.size + 1} active",
                icon = Icons.Filled.Egg,
                iconBg = colors.warningContainer,
                iconTint = colors.warning,
                onClick = { onNavigateFarm(FarmTab.POULTRY) },
                testTag = "dashboard_op_poultry"
            )
            FarmOpQuickRow(
                label = "Feed formulations",
                badge = "${uiState.feedFormulations.size + 6} recipes",
                icon = Icons.Filled.Blender,
                iconBg = colors.cardBg,
                iconTint = colors.mutedText,
                onClick = { onNavigateFarm(FarmTab.FEEDING) },
                testTag = "dashboard_op_feeding"
            )
        }
    }
}

@Composable
private fun FarmOpQuickRow(
    label: String,
    badge: String,
    icon: ImageVector,
    iconBg: Color,
    iconTint: Color,
    onClick: () -> Unit,
    testTag: String
) {
    val colors = AgrivaTheme.colors
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = colors.canvasBg.copy(alpha = 0.7f),
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(RoundedCornerShape(7.dp))
                        .background(iconBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(17.dp))
                }
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.primaryText
                )
            }
            StatusPill(
                text = badge,
                containerColor = iconBg,
                contentColor = iconTint
            )
        }
    }
}

@Composable
private fun RecentTransactionsCard(
    transactions: List<com.example.data.local.LedgerTransactionEntity>,
    currency: String,
    onViewAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = AgrivaTheme.colors
    AgrivaCard(cornerRadius = 16.dp, modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Recent transactions",
                style = MaterialTheme.typography.titleMedium,
                color = colors.primaryText
            )
            TextButton(
                onClick = onViewAll,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                modifier = Modifier
                    .defaultMinSize(minHeight = 40.dp)
                    .testTag("dashboard_view_all_transactions")
            ) {
                Text(
                    text = "View all >",
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.brandGreen
                )
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Column {
            transactions.forEachIndexed { idx, tx ->
                val isIncome = tx.kind == "income"
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onViewAll)
                        .padding(vertical = 10.dp)
                        .testTag("dashboard_recent_tx_${tx.refCode}"),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isIncome) colors.successContainer else colors.errorContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "TX",
                                style = MonoSmallStyle,
                                color = if (isIncome) colors.success else colors.error
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            MonoCodeText(text = tx.refCode)
                            Text(
                                text = "${tx.title} · ${tx.subtitle.substringAfter("· ").trim()}",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.mutedText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "${if (isIncome) "+" else "-"}${formatFullCurrency(tx.amountXaf, currency)}",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isIncome) colors.success else colors.error
                        )
                        Text(
                            text = tx.status,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.mutedText
                        )
                    }
                }
                if (idx < transactions.lastIndex) {
                    HorizontalDivider(color = colors.hairlineBorder)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewTransactionBottomSheet(
    currency: String,
    defaultKind: String,
    title: String,
    allowKindSwitch: Boolean = true,
    onDismiss: () -> Unit,
    onSave: (kind: String, description: String, amount: Long, categoryTag: String, categoryGroup: String) -> Unit
) {
    val colors = AgrivaTheme.colors
    var kind by remember(defaultKind) { mutableStateOf(defaultKind) }
    val categoryOptions = if (kind == "income") {
        listOf("bird" to "Table birds", "crop" to "Crop sales", "fish" to "Fish sales")
    } else {
        listOf("feed" to "Animal feed", "wages" to "Wages", "inputs" to "Farm inputs")
    }
    var selectedCategory by remember(kind) { mutableStateOf(categoryOptions.first()) }
    var description by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = colors.cardBg
    ) {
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
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.primaryText
                )
                IconButton(onClick = onDismiss, modifier = Modifier.testTag("tx_sheet_close")) {
                    Icon(Icons.Filled.Close, contentDescription = "Close", tint = colors.mutedText)
                }
            }

            if (allowKindSwitch) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Type",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.mutedText
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PillFilterChip(
                            label = "Income",
                            selected = kind == "income",
                            onClick = { kind = "income" },
                            testTag = "tx_sheet_type_income"
                        )
                        PillFilterChip(
                            label = "Expense",
                            selected = kind == "expense",
                            onClick = { kind = "expense" },
                            testTag = "tx_sheet_type_expense"
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Category",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.mutedText
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    categoryOptions.forEach { option ->
                        PillFilterChip(
                            label = option.second,
                            selected = selectedCategory.first == option.first,
                            onClick = { selectedCategory = option },
                            testTag = "tx_sheet_cat_${option.first}"
                        )
                    }
                }
            }

            AgrivaInputField(
                label = "Description",
                value = description,
                onValueChange = { description = it; errorMsg = null },
                placeholder = if (kind == "income") "e.g. Egg crate sale" else "e.g. Broiler finisher feed",
                testTag = "tx_sheet_description_input"
            )

            AgrivaInputField(
                label = "Amount ($currency)",
                value = amountText,
                onValueChange = { amountText = it.filter { ch -> ch.isDigit() }; errorMsg = null },
                placeholder = "125000",
                keyboardType = KeyboardType.Number,
                testTag = "tx_sheet_amount_input"
            )

            if (errorMsg != null) {
                Text(text = errorMsg!!, style = MaterialTheme.typography.bodySmall, color = colors.error)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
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
                        val amt = amountText.toLongOrNull() ?: 0L
                        if (description.isBlank() || amt <= 0L) {
                            errorMsg = "Enter a description and amount above 0."
                        } else {
                            onSave(kind, description.trim(), amt, selectedCategory.second, selectedCategory.first)
                        }
                    },
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = colors.brandGreen, contentColor = Color.White),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 44.dp)
                        .testTag("tx_sheet_save_button")
                ) {
                    Text("Save record", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}
