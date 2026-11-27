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
import androidx.compose.material.icons.filled.Upload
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
import androidx.compose.ui.unit.dp
import com.example.data.local.PayrollRecordEntity
import com.example.data.local.PersonnelEntity
import com.example.data.local.TaskEntity
import com.example.ui.components.AgrivaCard
import com.example.ui.components.AgrivaInputField
import com.example.ui.components.AgrivaMobileHeader
import com.example.ui.components.KpiCard
import com.example.ui.components.MonoCodeText
import com.example.ui.components.PillFilterChip
import com.example.ui.components.StatusPill
import com.example.ui.components.UnderlineTabRow
import com.example.ui.state.AgrivaUiState
import com.example.ui.state.TeamTab
import com.example.ui.state.formatCompactCurrency
import com.example.ui.state.formatFullCurrency
import com.example.ui.theme.AgrivaTheme

@Composable
fun TeamScreen(
    uiState: AgrivaUiState,
    activeTab: TeamTab,
    isExpanded: Boolean,
    onSelectTab: (TeamTab) -> Unit,
    onAddPersonnel: (name: String, department: String, email: String) -> Unit,
    onUpdatePersonnel: (PersonnelEntity, String, Int) -> Unit,
    onAddTask: (title: String, assignee: String, department: String, deadline: String, targetHours: Int) -> Unit,
    onUpdateTask: (TaskEntity, String, Float, Boolean) -> Unit,
    onBulkUploadTasks: () -> Unit,
    onAddPayroll: (employeeName: String, amount: Long) -> Unit,
    onRetryPayroll: (PayrollRecordEntity) -> Unit
) {
    val colors = AgrivaTheme.colors
    val currency = uiState.session.currency
    var showCreateSheet by remember { mutableStateOf(false) }
    var showSearch by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var payrollFilter by remember { mutableStateOf("All") }
    var selectedMember by remember { mutableStateOf<PersonnelEntity?>(null) }
    var selectedTask by remember { mutableStateOf<TaskEntity?>(null) }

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
                    if (activeTab == TeamTab.TASKS) {
                        Surface(
                            shape = CircleShape,
                            color = colors.cardBg,
                            border = BorderStroke(1.dp, colors.hairlineBorder),
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .clickable { showSearch = !showSearch }
                                .testTag("team_search_toggle")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Filled.Search, contentDescription = "Search tasks", modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                    Button(
                        onClick = { showCreateSheet = true },
                        shape = CircleShape,
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = colors.brandGreen, contentColor = Color.White),
                        modifier = Modifier
                            .defaultMinSize(minWidth = 48.dp, minHeight = 44.dp)
                            .testTag("team_add_button")
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = activeTab.ctaLabel, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (activeTab == TeamTab.TASKS) "New" else "Add", style = MaterialTheme.typography.labelLarge)
                    }
                }
            )
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(activeTab.title, style = MaterialTheme.typography.headlineLarge, color = colors.primaryText)
                    Text(activeTab.subtitle, style = MaterialTheme.typography.bodySmall, color = colors.mutedText)
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (activeTab == TeamTab.TASKS) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("Search...", style = MaterialTheme.typography.bodyMedium, color = colors.mutedText) },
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
                                .width(200.dp)
                                .testTag("tasks_desktop_search")
                        )
                        OutlinedButton(
                            onClick = onBulkUploadTasks,
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                            border = BorderStroke(1.dp, colors.hairlineBorder),
                            colors = ButtonDefaults.outlinedButtonColors(containerColor = colors.cardBg, contentColor = colors.primaryText),
                            modifier = Modifier
                                .defaultMinSize(minHeight = 44.dp)
                                .testTag("tasks_bulk_upload_button")
                        ) {
                            Icon(Icons.Filled.Upload, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Bulk upload", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                    Button(
                        onClick = { showCreateSheet = true },
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = colors.brandGreen, contentColor = Color.White),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 44.dp)
                            .testTag("team_add_button")
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(activeTab.ctaLabel, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        if (!isExpanded && showSearch && activeTab == TeamTab.TASKS) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search tasks, assignee or department...", style = MaterialTheme.typography.bodyMedium, color = colors.mutedText) },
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
                    .testTag("tasks_mobile_search_input")
            )
        }

        UnderlineTabRow(
            items = TeamTab.entries,
            selected = activeTab,
            labelProvider = { it.title },
            tagPrefix = "team_tab",
            onSelect = onSelectTab
        )

        when (activeTab) {
            TeamTab.PERSONNEL -> PersonnelPanel(
                uiState = uiState,
                isExpanded = isExpanded,
                onSelectMember = { selectedMember = it }
            )
            TeamTab.TASKS -> TasksPanel(
                uiState = uiState,
                isExpanded = isExpanded,
                searchQuery = searchQuery,
                onSelectTask = { selectedTask = it }
            )
            TeamTab.PAYROLL -> PayrollPanel(
                uiState = uiState,
                currency = currency,
                isExpanded = isExpanded,
                statusFilter = payrollFilter,
                onStatusFilterChange = { payrollFilter = it },
                onRetryPayroll = onRetryPayroll
            )
        }

        Spacer(modifier = Modifier.height(12.dp))
    }

    if (showCreateSheet) {
        if (activeTab == TeamTab.TASKS) {
            NewTaskBottomSheet(
                onDismiss = { showCreateSheet = false },
                onSave = { title, assignee, dept, deadline, hours ->
                    onAddTask(title, assignee, dept, deadline, hours)
                    showCreateSheet = false
                }
            )
        } else {
            TeamCreateBottomSheet(
                activeTab = activeTab,
                currency = currency,
                onDismiss = { showCreateSheet = false },
                onAddPersonnel = { name, dept, email ->
                    onAddPersonnel(name, dept, email)
                    showCreateSheet = false
                },
                onAddPayroll = { emp, amt ->
                    onAddPayroll(emp, amt)
                    showCreateSheet = false
                }
            )
        }
    }

    selectedMember?.let { member ->
        PersonnelDetailDrawer(
            member = member,
            onUpdate = { nextStatus, addHours ->
                onUpdatePersonnel(member, nextStatus, addHours)
                selectedMember = null
            },
            onDismiss = { selectedMember = null }
        )
    }

    selectedTask?.let { task ->
        TaskDetailDrawer(
            task = task,
            onUpdate = { nextStatus, addHours, validated ->
                onUpdateTask(task, nextStatus, addHours, validated)
                selectedTask = null
            },
            onDismiss = { selectedTask = null }
        )
    }
}

@Composable
private fun PersonnelPanel(
    uiState: AgrivaUiState,
    isExpanded: Boolean,
    onSelectMember: (PersonnelEntity) -> Unit
) {
    val colors = AgrivaTheme.colors
    val onLeaveCount = uiState.personnel.count { it.status == "On leave" }
    val avgProd = uiState.personnel.mapNotNull { it.productivityPercent }.let { list ->
        if (list.isEmpty()) 81 else list.sum() / list.size
    }

    TeamFourKpiGrid(
        isExpanded = isExpanded,
        cards = listOf(
            { mod -> KpiCard("Team members", uiState.teamMembersCount.toString(), "${uiState.activeTeamCount} active", colors.canvasBg, colors.mutedText, mod) },
            { mod -> KpiCard("On leave", onLeaveCount.toString(), "back 28 Nov", colors.canvasBg, colors.mutedText, mod) },
            { mod -> KpiCard("Avg productivity", "$avgProd%", "↑ 4%", colors.successContainer, colors.success, mod) },
            { mod -> KpiCard("Hours (30 d)", "1,624 h", "↑ 6%", colors.successContainer, colors.success, mod) }
        )
    )

    AgrivaCard(cornerRadius = 16.dp, contentPadding = PaddingValues(0.dp), modifier = Modifier.fillMaxWidth()) {
        uiState.personnel.forEachIndexed { idx, member ->
            val (pillBg, pillFg) = when (member.status) {
                "Active" -> colors.successContainer to colors.success
                "On leave" -> colors.warningContainer to colors.warning
                else -> colors.errorContainer to colors.error
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelectMember(member) }
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .testTag("personnel_row_${member.id}"),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(member.name, style = MaterialTheme.typography.labelLarge, color = colors.primaryText)
                    Text("${member.department} · ${member.email}", style = MaterialTheme.typography.bodySmall, color = colors.mutedText)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = member.productivityPercent?.let { "$it%" } ?: "—",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.primaryText
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    StatusPill(member.status, pillBg, pillFg)
                }
            }
            if (idx < uiState.personnel.lastIndex) HorizontalDivider(color = colors.hairlineBorder)
        }
    }
}

@Composable
private fun PayrollPanel(
    uiState: AgrivaUiState,
    currency: String,
    isExpanded: Boolean,
    statusFilter: String,
    onStatusFilterChange: (String) -> Unit,
    onRetryPayroll: (PayrollRecordEntity) -> Unit
) {
    val colors = AgrivaTheme.colors
    val filtered = remember(uiState.payrollRecords, statusFilter) {
        uiState.payrollRecords.filter {
            statusFilter == "All" || it.status.equals(statusFilter, ignoreCase = true)
        }
    }

    TeamFourKpiGrid(
        isExpanded = isExpanded,
        cards = listOf(
            { mod -> KpiCard("Paid this month", formatCompactCurrency(uiState.paidPayrollXaf, currency), "↑ 3.0%", colors.successContainer, colors.success, mod) },
            { mod -> KpiCard("Pending", formatCompactCurrency(uiState.pendingPayrollXaf, currency), "${uiState.payrollRecords.count { it.status == "Pending" } + 1} payments", colors.canvasBg, colors.mutedText, mod) },
            { mod -> KpiCard("Failed", uiState.failedPayrollCount.toString(), if (uiState.failedPayrollCount > 0) "retry needed" else "all clear", if (uiState.failedPayrollCount > 0) colors.errorContainer else colors.successContainer, if (uiState.failedPayrollCount > 0) colors.error else colors.success, mod) },
            { mod -> KpiCard("Employees paid", uiState.employeesPaidCount.toString(), "of ${uiState.teamMembersCount}", colors.canvasBg, colors.mutedText, mod) }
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
            Text("Salary payments", style = MaterialTheme.typography.titleMedium, color = colors.primaryText)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf("All", "Processed", "Pending", "Failed").forEach { status ->
                    PillFilterChip(
                        label = status,
                        selected = statusFilter == status,
                        onClick = { onStatusFilterChange(status) },
                        testTag = "payroll_filter_${status.lowercase()}"
                    )
                }
            }
        }
        HorizontalDivider(color = colors.hairlineBorder)
        filtered.forEachIndexed { idx, record ->
            val (pillBg, pillFg) = when (record.status) {
                "Processed" -> colors.successContainer to colors.success
                "Pending" -> colors.warningContainer to colors.warning
                else -> colors.errorContainer to colors.error
            }
            val canRetry = record.status == "Failed" || record.status == "Pending"
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(if (canRetry) Modifier.clickable { onRetryPayroll(record) } else Modifier)
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .testTag("payroll_row_${record.refCode}"),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(record.employeeName, style = MaterialTheme.typography.labelLarge, color = colors.primaryText)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MonoCodeText(record.refCode)
                        if (canRetry) {
                            Text(
                                text = "· Tap to process",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.brandGreen
                            )
                        }
                    }
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(formatFullCurrency(record.amountXaf, currency), style = MaterialTheme.typography.labelLarge, color = colors.primaryText)
                    Spacer(modifier = Modifier.height(3.dp))
                    StatusPill(record.status, pillBg, pillFg)
                }
            }
            if (idx < filtered.lastIndex) HorizontalDivider(color = colors.hairlineBorder)
        }
    }
}

@Composable
private fun TeamFourKpiGrid(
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TeamCreateBottomSheet(
    activeTab: TeamTab,
    currency: String,
    onDismiss: () -> Unit,
    onAddPersonnel: (name: String, department: String, email: String) -> Unit,
    onAddPayroll: (employeeName: String, amount: Long) -> Unit
) {
    val colors = AgrivaTheme.colors
    var name by remember { mutableStateOf("") }
    var second by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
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
                Text(activeTab.ctaLabel, style = MaterialTheme.typography.titleMedium, color = colors.primaryText)
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Filled.Close, contentDescription = "Close", tint = colors.mutedText)
                }
            }

            if (activeTab == TeamTab.PERSONNEL) {
                AgrivaInputField("Full name", name, { name = it; errorMsg = null }, "e.g. Nadine Tchoupo", testTag = "team_sheet_name")
                AgrivaInputField("Department", second, { second = it; errorMsg = null }, "e.g. Fishery", testTag = "team_sheet_dept")
                AgrivaInputField("Email", email, { email = it; errorMsg = null }, "e.g. nadine@agriva.farm", keyboardType = KeyboardType.Email, testTag = "team_sheet_email")
            } else {
                AgrivaInputField("Employee", name, { name = it; errorMsg = null }, "e.g. Paul Tabi", testTag = "team_sheet_name")
                AgrivaInputField("Amount ($currency)", second, { second = it.filter(Char::isDigit); errorMsg = null }, "110000", keyboardType = KeyboardType.Number, testTag = "team_sheet_amount")
            }

            if (errorMsg != null) {
                Text(errorMsg!!, style = MaterialTheme.typography.bodySmall, color = colors.error)
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                OutlinedButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
                    border = BorderStroke(1.dp, colors.hairlineBorder),
                    modifier = Modifier.defaultMinSize(minHeight = 44.dp)
                ) {
                    Text("Cancel", color = colors.mutedText)
                }
                Spacer(modifier = Modifier.width(10.dp))
                Button(
                    onClick = {
                        if (activeTab == TeamTab.PERSONNEL) {
                            if (name.isBlank() || second.isBlank()) {
                                errorMsg = "Enter member name and department."
                            } else {
                                onAddPersonnel(name, second, email.ifBlank { "${name.lowercase().replace(" ", ".")}@agriva.farm" })
                            }
                        } else {
                            val amt = second.toLongOrNull() ?: 0L
                            if (name.isBlank() || amt <= 0L) {
                                errorMsg = "Enter employee name and valid salary amount."
                            } else {
                                onAddPayroll(name, amt)
                            }
                        }
                    },
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = colors.brandGreen, contentColor = Color.White),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 44.dp)
                        .testTag("team_sheet_save_button")
                ) {
                    Text("Save", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PersonnelDetailDrawer(
    member: PersonnelEntity,
    onUpdate: (status: String, addHours: Int) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = AgrivaTheme.colors
    var selectedStatus by remember(member.id) { mutableStateOf(member.status) }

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
                Text(member.name, style = MaterialTheme.typography.titleMedium, color = colors.primaryText)
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Filled.Close, contentDescription = "Close", tint = colors.mutedText)
                }
            }
            Text(
                "${member.department} · ${member.email}",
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
                    Text("Hours logged", style = MaterialTheme.typography.bodySmall, color = colors.mutedText)
                    Text(
                        "${member.hoursWorked} / ${member.targetHours} h",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.primaryText
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Active", "On leave", "Suspended").forEach { st ->
                    PillFilterChip(
                        label = st,
                        selected = selectedStatus == st,
                        onClick = { selectedStatus = st },
                        testTag = "personnel_status_${st.lowercase().replace(" ", "_")}"
                    )
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                OutlinedButton(
                    onClick = { onUpdate("Active", 8) },
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    border = BorderStroke(1.dp, colors.hairlineBorder),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 44.dp)
                        .testTag("personnel_add_hours_button")
                ) {
                    Text("+8 h worked", color = colors.brandGreen)
                }
                Spacer(modifier = Modifier.width(10.dp))
                Button(
                    onClick = { onUpdate(selectedStatus, 0) },
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = colors.brandGreen, contentColor = Color.White),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 44.dp)
                        .testTag("personnel_save_status_button")
                ) {
                    Text("Save status", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

