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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.InvestmentEntity
import com.example.data.local.LedgerTransactionEntity
import com.example.ui.components.AgrivaCard
import com.example.ui.components.AgrivaInputField
import com.example.ui.components.AgrivaMobileHeader
import com.example.ui.components.AgrivaProgressBar
import com.example.ui.components.KpiCard
import com.example.ui.components.MonoCodeText
import com.example.ui.components.PillFilterChip
import com.example.ui.components.StatusPill
import com.example.ui.components.TransactionCompositionDonut
import com.example.ui.components.UnderlineTabRow
import com.example.ui.state.AgrivaUiState
import com.example.ui.state.FinanceTab
import com.example.ui.state.formatCompactCurrency
import com.example.ui.state.formatFullCurrency
import com.example.ui.theme.AgrivaTheme

@Composable
fun FinanceScreen(
    uiState: AgrivaUiState,
    activeTab: FinanceTab,
    isExpanded: Boolean,
    onSelectTab: (FinanceTab) -> Unit,
    onAddTransaction: (kind: String, description: String, amount: Long, categoryTag: String?, categoryGroup: String?) -> Unit,
    onToggleTransactionStatus: (LedgerTransactionEntity) -> Unit,
    onAddInvestment: (title: String, investor: String, capital: Long) -> Unit,
    onLogInvestmentSpend: (InvestmentEntity) -> Unit
) {
    val colors = AgrivaTheme.colors
    val currency = uiState.session.currency
    var showSearch by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var ledgerStatusFilter by remember { mutableStateOf("All") }
    var incomeCatFilter by remember { mutableStateOf("all") }
    var expenseCatFilter by remember { mutableStateOf("all") }
    var showCreateSheet by remember { mutableStateOf(false) }
    var selectedInvestment by remember { mutableStateOf<InvestmentEntity?>(null) }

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
                            .testTag("finance_search_toggle")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Filled.Search, contentDescription = "Search finance records", modifier = Modifier.size(20.dp))
                        }
                    }
                    Button(
                        onClick = { showCreateSheet = true },
                        shape = CircleShape,
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = colors.brandGreen, contentColor = Color.White),
                        modifier = Modifier
                            .defaultMinSize(minWidth = 48.dp, minHeight = 44.dp)
                            .testTag("finance_new_record_button")
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = "New record", modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("New", style = MaterialTheme.typography.labelLarge)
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
                        placeholder = { Text("Filter records...", style = MaterialTheme.typography.bodyMedium, color = colors.mutedText) },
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
                            .width(230.dp)
                            .testTag("finance_desktop_search")
                    )
                    Button(
                        onClick = { showCreateSheet = true },
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = colors.brandGreen, contentColor = Color.White),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 44.dp)
                            .testTag("finance_new_record_button")
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        val label = when (activeTab) {
                            FinanceTab.INCOME -> "Record income"
                            FinanceTab.EXPENSES -> "Record expense"
                            FinanceTab.INVESTMENTS -> "New investment"
                            FinanceTab.TRANSACTIONS -> "New record"
                        }
                        Text(label, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        if (!isExpanded && showSearch) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Filter by reference or description...", style = MaterialTheme.typography.bodyMedium, color = colors.mutedText) },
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
                    .testTag("finance_mobile_search_input")
            )
        }

        UnderlineTabRow(
            items = FinanceTab.entries,
            selected = activeTab,
            labelProvider = { it.title },
            tagPrefix = "finance_tab",
            onSelect = onSelectTab
        )

        when (activeTab) {
            FinanceTab.TRANSACTIONS -> TransactionsPanel(
                uiState = uiState,
                currency = currency,
                isExpanded = isExpanded,
                searchQuery = searchQuery,
                statusFilter = ledgerStatusFilter,
                onStatusFilterChange = { ledgerStatusFilter = it },
                onToggleStatus = onToggleTransactionStatus
            )
            FinanceTab.INCOME -> IncomePanel(
                uiState = uiState,
                currency = currency,
                isExpanded = isExpanded,
                searchQuery = searchQuery,
                catFilter = incomeCatFilter,
                onCatFilterChange = { incomeCatFilter = it }
            )
            FinanceTab.EXPENSES -> ExpensesPanel(
                uiState = uiState,
                currency = currency,
                isExpanded = isExpanded,
                searchQuery = searchQuery,
                catFilter = expenseCatFilter,
                onCatFilterChange = { expenseCatFilter = it }
            )
            FinanceTab.INVESTMENTS -> InvestmentsPanel(
                uiState = uiState,
                currency = currency,
                isExpanded = isExpanded,
                searchQuery = searchQuery,
                onSelectInvestment = { selectedInvestment = it }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))
    }

    if (showCreateSheet) {
        when (activeTab) {
            FinanceTab.INVESTMENTS -> NewInvestmentBottomSheet(
                currency = currency,
                onDismiss = { showCreateSheet = false },
                onSave = { title, investor, capital ->
                    onAddInvestment(title, investor, capital)
                    showCreateSheet = false
                }
            )
            FinanceTab.INCOME -> NewTransactionBottomSheet(
                currency = currency,
                defaultKind = "income",
                title = "Record income",
                allowKindSwitch = false,
                onDismiss = { showCreateSheet = false },
                onSave = { kind, desc, amt, catTag, catGroup ->
                    onAddTransaction(kind, desc, amt, catTag, catGroup)
                    showCreateSheet = false
                }
            )
            FinanceTab.EXPENSES -> NewTransactionBottomSheet(
                currency = currency,
                defaultKind = "expense",
                title = "Record expense",
                allowKindSwitch = false,
                onDismiss = { showCreateSheet = false },
                onSave = { kind, desc, amt, catTag, catGroup ->
                    onAddTransaction(kind, desc, amt, catTag, catGroup)
                    showCreateSheet = false
                }
            )
            FinanceTab.TRANSACTIONS -> NewTransactionBottomSheet(
                currency = currency,
                defaultKind = "income",
                title = "New finance record",
                allowKindSwitch = true,
                onDismiss = { showCreateSheet = false },
                onSave = { kind, desc, amt, catTag, catGroup ->
                    onAddTransaction(kind, desc, amt, catTag, catGroup)
                    showCreateSheet = false
                }
            )
        }
    }

    selectedInvestment?.let { inv ->
        InvestmentDetailDrawer(
            investment = inv,
            currency = currency,
            onLogSpend = {
                onLogInvestmentSpend(inv)
                selectedInvestment = null
            },
            onDismiss = { selectedInvestment = null }
        )
    }
}

@Composable
private fun FinanceKpiGrid(
    cards: List<@Composable (Modifier) -> Unit>,
    isExpanded: Boolean
) {
    if (isExpanded) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            cards.forEach { card -> card(Modifier.weight(1f)) }
        }
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                cards[0](Modifier.weight(1f))
                cards[1](Modifier.weight(1f))
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                cards[2](Modifier.weight(1f))
                cards[3](Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun TransactionsPanel(
    uiState: AgrivaUiState,
    currency: String,
    isExpanded: Boolean,
    searchQuery: String,
    statusFilter: String,
    onStatusFilterChange: (String) -> Unit,
    onToggleStatus: (LedgerTransactionEntity) -> Unit
) {
    val colors = AgrivaTheme.colors
    val filtered = remember(uiState.transactions, searchQuery, statusFilter) {
        uiState.transactions.filter { tx ->
            val matchesStatus = statusFilter == "All" || tx.status.equals(statusFilter, ignoreCase = true)
            val matchesSearch = searchQuery.isBlank() ||
                tx.title.contains(searchQuery, ignoreCase = true) ||
                tx.refCode.contains(searchQuery, ignoreCase = true)
            matchesStatus && matchesSearch
        }
    }

    FinanceKpiGrid(
        isExpanded = isExpanded,
        cards = listOf(
            { mod ->
                KpiCard(
                    label = "Total transactions",
                    value = uiState.totalTransactionsCount.toString(),
                    badgeText = "↑ 18 this month",
                    badgeContainer = colors.successContainer,
                    badgeContent = colors.success,
                    modifier = mod
                )
            },
            { mod ->
                KpiCard(
                    label = "Total income",
                    value = formatCompactCurrency(uiState.totalIncomeXaf, currency),
                    badgeText = "↑ 11.9%",
                    badgeContainer = colors.successContainer,
                    badgeContent = colors.success,
                    modifier = mod
                )
            },
            { mod ->
                KpiCard(
                    label = "Total expenses",
                    value = formatCompactCurrency(uiState.totalExpensesXaf, currency),
                    badgeText = "↑ 4.2%",
                    badgeContainer = colors.errorContainer,
                    badgeContent = colors.error,
                    modifier = mod
                )
            },
            { mod ->
                KpiCard(
                    label = "Net position",
                    value = formatCompactCurrency(uiState.farmNetGainXaf, currency),
                    badgeText = "Net gain",
                    badgeContainer = colors.successContainer,
                    badgeContent = colors.success,
                    modifier = mod
                )
            }
        )
    )

    val ledgerCard: @Composable (Modifier) -> Unit = { mod ->
        AgrivaCard(
            cornerRadius = 16.dp,
            contentPadding = PaddingValues(0.dp),
            modifier = mod
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Ledger", style = MaterialTheme.typography.titleMedium, color = colors.primaryText)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("All", "Posted", "Draft").forEach { status ->
                        PillFilterChip(
                            label = status,
                            selected = statusFilter == status,
                            onClick = { onStatusFilterChange(status) },
                            testTag = "ledger_filter_${status.lowercase()}"
                        )
                    }
                }
            }
            HorizontalDivider(color = colors.hairlineBorder)
            if (filtered.isEmpty()) {
                Text(
                    text = "No matching records found.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.mutedText,
                    modifier = Modifier.padding(18.dp)
                )
            } else {
                filtered.forEachIndexed { idx, tx ->
                    val isIncome = tx.kind == "income"
                    val isPosted = tx.status == "Posted"
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onToggleStatus(tx) }
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                            .testTag("ledger_row_${tx.refCode}"),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            MonoCodeText(tx.refCode)
                            Text(
                                text = tx.title,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.mutedText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "${if (isIncome) "+" else "-"}${formatFullCurrency(tx.amountXaf, currency)}",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (isIncome) colors.success else colors.error
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            StatusPill(
                                text = tx.status,
                                containerColor = if (isPosted) colors.successContainer else colors.canvasBg,
                                contentColor = if (isPosted) colors.success else colors.mutedText
                            )
                        }
                    }
                    if (idx < filtered.lastIndex) {
                        HorizontalDivider(color = colors.hairlineBorder)
                    }
                }
            }
            HorizontalDivider(color = colors.hairlineBorder)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "View all ${uiState.totalTransactionsCount} records · Tap a row to toggle Posted/Draft",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.brandGreen
                )
            }
        }
    }

    val compositionCard: @Composable (Modifier) -> Unit = { mod ->
        AgrivaCard(cornerRadius = 16.dp, modifier = mod) {
            Text("Composition", style = MaterialTheme.typography.titleMedium, color = colors.primaryText)
            Spacer(modifier = Modifier.height(14.dp))
            TransactionCompositionDonut(totalRecords = uiState.totalTransactionsCount)
        }
    }

    if (isExpanded) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.Top
        ) {
            ledgerCard(Modifier.weight(2f))
            compositionCard(Modifier.weight(1f))
        }
    } else {
        ledgerCard(Modifier.fillMaxWidth())
        compositionCard(Modifier.fillMaxWidth())
    }
}

@Composable
private fun IncomePanel(
    uiState: AgrivaUiState,
    currency: String,
    isExpanded: Boolean,
    searchQuery: String,
    catFilter: String,
    onCatFilterChange: (String) -> Unit
) {
    val colors = AgrivaTheme.colors
    val incomeList = remember(uiState.transactions, searchQuery, catFilter) {
        uiState.transactions.filter { tx ->
            tx.kind == "income" &&
                (catFilter == "all" || tx.categoryGroup == catFilter) &&
                (searchQuery.isBlank() || tx.title.contains(searchQuery, ignoreCase = true))
        }
    }

    FinanceKpiGrid(
        isExpanded = isExpanded,
        cards = listOf(
            { mod ->
                KpiCard("Total received", formatCompactCurrency(uiState.totalIncomeXaf, currency), "↑ 11.9%", colors.successContainer, colors.success, mod)
            },
            { mod ->
                KpiCard("Expected", formatCompactCurrency(uiState.totalIncomeXaf + 360_000L, currency), "this month", colors.canvasBg, colors.mutedText, mod)
            },
            { mod ->
                KpiCard("Due balance", formatCompactCurrency(360_000L, currency), "owed to you", colors.errorContainer, colors.error, mod)
            },
            { mod ->
                KpiCard("Records", uiState.incomeRecordsCount.toString(), "+9 new", colors.canvasBg, colors.mutedText, mod)
            }
        )
    )

    AgrivaCard(cornerRadius = 16.dp, contentPadding = PaddingValues(0.dp), modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Income records", style = MaterialTheme.typography.titleMedium, color = colors.primaryText)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf("all" to "All", "crop" to "Crops", "bird" to "Poultry", "fish" to "Fishery").forEach { (key, label) ->
                    PillFilterChip(
                        label = label,
                        selected = catFilter == key,
                        onClick = { onCatFilterChange(key) },
                        testTag = "income_cat_$key"
                    )
                }
            }
        }
        HorizontalDivider(color = colors.hairlineBorder)
        incomeList.forEachIndexed { idx, tx ->
            val (pillBg, pillFg) = when (tx.categoryGroup) {
                "bird" -> colors.warningContainer to colors.warning
                "fish" -> colors.infoContainer to colors.info
                else -> colors.successContainer to colors.success
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(tx.title, style = MaterialTheme.typography.labelLarge, color = colors.primaryText)
                    Text(tx.subtitle, style = MaterialTheme.typography.bodySmall, color = colors.mutedText)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "+${formatFullCurrency(tx.amountXaf, currency)}",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.success
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    StatusPill(text = tx.categoryTag, containerColor = pillBg, contentColor = pillFg)
                }
            }
            if (idx < incomeList.lastIndex) HorizontalDivider(color = colors.hairlineBorder)
        }
    }
}

@Composable
private fun ExpensesPanel(
    uiState: AgrivaUiState,
    currency: String,
    isExpanded: Boolean,
    searchQuery: String,
    catFilter: String,
    onCatFilterChange: (String) -> Unit
) {
    val colors = AgrivaTheme.colors
    val expenseList = remember(uiState.transactions, searchQuery, catFilter) {
        uiState.transactions.filter { tx ->
            tx.kind == "expense" &&
                (catFilter == "all" || tx.categoryGroup == catFilter) &&
                (searchQuery.isBlank() || tx.title.contains(searchQuery, ignoreCase = true))
        }
    }

    FinanceKpiGrid(
        isExpanded = isExpanded,
        cards = listOf(
            { mod ->
                KpiCard("Total paid", formatCompactCurrency(uiState.totalExpensesXaf, currency), "↑ 4.2%", colors.errorContainer, colors.error, mod)
            },
            { mod ->
                KpiCard("Expected", formatCompactCurrency(uiState.totalExpensesXaf + 75_000L, currency), "this month", colors.canvasBg, colors.mutedText, mod)
            },
            { mod ->
                KpiCard("Due balance", formatCompactCurrency(75_000L, currency), "to suppliers", colors.warningContainer, colors.warning, mod)
            },
            { mod ->
                KpiCard("Records", uiState.expenseRecordsCount.toString(), "+6 new", colors.canvasBg, colors.mutedText, mod)
            }
        )
    )

    AgrivaCard(cornerRadius = 16.dp, contentPadding = PaddingValues(0.dp), modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Expense records", style = MaterialTheme.typography.titleMedium, color = colors.primaryText)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf("all" to "All", "feed" to "Feed", "wages" to "Wages", "inputs" to "Inputs").forEach { (key, label) ->
                    PillFilterChip(
                        label = label,
                        selected = catFilter == key,
                        onClick = { onCatFilterChange(key) },
                        testTag = "expense_cat_$key"
                    )
                }
            }
        }
        HorizontalDivider(color = colors.hairlineBorder)
        expenseList.forEachIndexed { idx, tx ->
            val (pillBg, pillFg) = when (tx.categoryGroup) {
                "feed" -> colors.warningContainer to colors.warning
                "wages" -> colors.successContainer to colors.success
                else -> colors.infoContainer to colors.info
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(tx.title, style = MaterialTheme.typography.labelLarge, color = colors.primaryText)
                    Text(tx.subtitle, style = MaterialTheme.typography.bodySmall, color = colors.mutedText)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "-${formatFullCurrency(tx.amountXaf, currency)}",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.error
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    StatusPill(text = tx.categoryTag, containerColor = pillBg, contentColor = pillFg)
                }
            }
            if (idx < expenseList.lastIndex) HorizontalDivider(color = colors.hairlineBorder)
        }
    }
}

@Composable
private fun InvestmentsPanel(
    uiState: AgrivaUiState,
    currency: String,
    isExpanded: Boolean,
    searchQuery: String,
    onSelectInvestment: (InvestmentEntity) -> Unit
) {
    val colors = AgrivaTheme.colors
    val list = remember(uiState.investments, searchQuery) {
        uiState.investments.filter {
            searchQuery.isBlank() ||
                it.title.contains(searchQuery, ignoreCase = true) ||
                it.investor.contains(searchQuery, ignoreCase = true)
        }
    }
    val activeCapital = uiState.investments.filter { it.status == "Active" }.sumOf { it.capitalXaf }
    val spentXaf = uiState.investments.sumOf { (it.capitalXaf * it.spentPercent) / 100L }
    val remainingXaf = (activeCapital - spentXaf).coerceAtLeast(0L)

    FinanceKpiGrid(
        isExpanded = isExpanded,
        cards = listOf(
            { mod ->
                KpiCard("Total invested", formatCompactCurrency(uiState.totalInvestmentsXaf, currency), "${uiState.totalInvestmentsCount} investments", colors.canvasBg, colors.mutedText, mod)
            },
            { mod ->
                KpiCard("Active capital", formatCompactCurrency(activeCapital, currency), "${uiState.activeInvestmentsCount} active", colors.successContainer, colors.success, mod)
            },
            { mod ->
                KpiCard("Spent", formatCompactCurrency(spentXaf, currency), "${if (activeCapital > 0) (spentXaf * 100 / activeCapital) else 0}% used", colors.canvasBg, colors.mutedText, mod)
            },
            { mod ->
                KpiCard("Remaining", formatCompactCurrency(remainingXaf, currency), "available", colors.successContainer, colors.success, mod)
            }
        )
    )

    if (isExpanded) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            list.chunked(3).forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    rowItems.forEach { inv ->
                        InvestmentCard(
                            inv = inv,
                            currency = currency,
                            onClick = { onSelectInvestment(inv) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    repeat(3 - rowItems.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            list.forEach { inv ->
                InvestmentCard(
                    inv = inv,
                    currency = currency,
                    onClick = { onSelectInvestment(inv) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun InvestmentCard(
    inv: InvestmentEntity,
    currency: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = AgrivaTheme.colors
    val barColor = when (inv.accentTone) {
        "blue" -> colors.info
        "amber" -> colors.brandAmber
        else -> colors.brandGreen
    }
    AgrivaCard(
        cornerRadius = 12.dp,
        modifier = modifier.testTag("investment_card_${inv.id}"),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(inv.title, style = MaterialTheme.typography.titleMedium, color = colors.primaryText)
                Text(
                    "Investor: ${inv.investor} · ${formatCompactCurrency(inv.capitalXaf, currency)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.mutedText
                )
            }
            StatusPill(inv.status, colors.successContainer, colors.success)
        }
        Spacer(modifier = Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Spent", style = MaterialTheme.typography.bodySmall, color = colors.mutedText)
            Text("${inv.spentPercent}%", style = MaterialTheme.typography.labelSmall, color = colors.primaryText)
        }
        Spacer(modifier = Modifier.height(6.dp))
        AgrivaProgressBar(percent = inv.spentPercent, barColor = barColor)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun InvestmentDetailDrawer(
    investment: InvestmentEntity,
    currency: String,
    onLogSpend: () -> Unit,
    onDismiss: () -> Unit
) {
    val colors = AgrivaTheme.colors
    val spentAmt = (investment.capitalXaf * investment.spentPercent) / 100L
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
                Text(investment.title, style = MaterialTheme.typography.titleMedium, color = colors.primaryText)
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Filled.Close, contentDescription = "Close", tint = colors.mutedText)
                }
            }
            Text(
                "Investor: ${investment.investor} · Total capital ${formatFullCurrency(investment.capitalXaf, currency)}",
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
                    Text(
                        "Spent: ${formatFullCurrency(spentAmt, currency)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.primaryText
                    )
                    Text(
                        "${investment.spentPercent}%",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.brandGreen
                    )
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
                    onClick = onLogSpend,
                    enabled = investment.spentPercent < 100,
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = colors.brandGreen, contentColor = Color.White),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 44.dp)
                        .testTag("investment_log_spend_button")
                ) {
                    Text(
                        if (investment.spentPercent < 100) "Log spend (+10%)" else "Fully allocated",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NewInvestmentBottomSheet(
    currency: String,
    onDismiss: () -> Unit,
    onSave: (title: String, investor: String, capital: Long) -> Unit
) {
    val colors = AgrivaTheme.colors
    var title by remember { mutableStateOf("") }
    var investor by remember { mutableStateOf("") }
    var capitalText by remember { mutableStateOf("") }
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
                Text("New investment", style = MaterialTheme.typography.titleMedium, color = colors.primaryText)
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Filled.Close, contentDescription = "Close", tint = colors.mutedText)
                }
            }
            AgrivaInputField(
                label = "Project title",
                value = title,
                onValueChange = { title = it; errorMsg = null },
                placeholder = "e.g. Solar borehole",
                testTag = "inv_sheet_title_input"
            )
            AgrivaInputField(
                label = "Investor",
                value = investor,
                onValueChange = { investor = it; errorMsg = null },
                placeholder = "e.g. Ndi Holdings",
                testTag = "inv_sheet_investor_input"
            )
            AgrivaInputField(
                label = "Capital ($currency)",
                value = capitalText,
                onValueChange = { capitalText = it.filter { ch -> ch.isDigit() }; errorMsg = null },
                placeholder = "1200000",
                keyboardType = KeyboardType.Number,
                testTag = "inv_sheet_capital_input"
            )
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
                        val cap = capitalText.toLongOrNull() ?: 0L
                        if (title.isBlank() || investor.isBlank() || cap <= 0L) {
                            errorMsg = "Enter title, investor and capital amount."
                        } else {
                            onSave(title, investor, cap)
                        }
                    },
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = colors.brandGreen, contentColor = Color.White),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 44.dp)
                        .testTag("inv_sheet_save_button")
                ) {
                    Text("Save investment", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}
