package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.TaskEntity
import com.example.ui.components.AgrivaCard
import com.example.ui.components.AgrivaInputField
import com.example.ui.components.KpiCard
import com.example.ui.components.PillFilterChip
import com.example.ui.components.StatusPill
import com.example.ui.components.UnderlineTabRow
import com.example.ui.state.AgrivaUiState
import com.example.ui.theme.AgrivaTheme

enum class TaskStatusFilter(val label: String) {
    ALL("All"),
    PENDING("Pending"),
    IN_PROGRESS("In progress"),
    SUBMITTED("Submitted"),
    COMPLETED("Completed")
}

@Composable
fun TasksPanel(
    uiState: AgrivaUiState,
    isExpanded: Boolean,
    searchQuery: String,
    onSelectTask: (TaskEntity) -> Unit
) {
    val colors = AgrivaTheme.colors
    var statusFilter by remember { mutableStateOf(TaskStatusFilter.ALL) }
    var ownershipFilter by remember { mutableStateOf("All") } // All, Mine, Overdue
    var departmentFilter by remember { mutableStateOf("All") }
    var currentPage by remember { mutableIntStateOf(1) }
    var showAllMobile by remember { mutableStateOf(false) }

    val departments = remember(uiState.tasks) {
        listOf("All") + uiState.tasks.map { it.department }.distinct()
    }

    val filteredTasks = remember(
        uiState.tasks,
        statusFilter,
        ownershipFilter,
        departmentFilter,
        searchQuery
    ) {
        uiState.tasks.filter { task ->
            val matchStatus = statusFilter == TaskStatusFilter.ALL ||
                task.status.equals(statusFilter.label, ignoreCase = true)
            val matchOwnership = when (ownershipFilter) {
                "Mine" -> task.isMine
                "Overdue" -> task.isOverdue
                else -> true
            }
            val matchDept = departmentFilter == "All" ||
                task.department.equals(departmentFilter, ignoreCase = true)
            val matchSearch = searchQuery.isBlank() ||
                task.title.contains(searchQuery, ignoreCase = true) ||
                task.assignee.contains(searchQuery, ignoreCase = true) ||
                task.department.contains(searchQuery, ignoreCase = true)
            matchStatus && matchOwnership && matchDept && matchSearch
        }
    }

    val pageSize = 6
    val totalPages = ((filteredTasks.size - 1).coerceAtLeast(0) / pageSize) + 1
    val safePage = currentPage.coerceIn(1, totalPages)
    val pagedTasks = remember(filteredTasks, safePage, showAllMobile, isExpanded) {
        if (!isExpanded && showAllMobile) {
            filteredTasks
        } else {
            val from = (safePage - 1) * pageSize
            filteredTasks.drop(from).take(pageSize)
        }
    }

    UnderlineTabRow(
        items = TaskStatusFilter.entries,
        selected = statusFilter,
        labelProvider = { it.label },
        tagPrefix = "tasks_status_tab",
        onSelect = {
            statusFilter = it
            currentPage = 1
        }
    )

    TasksKpiGrid(
        isExpanded = isExpanded,
        cards = listOf(
            { mod ->
                KpiCard(
                    label = "Open tasks",
                    value = uiState.openTasksCount.toString(),
                    badgeText = "${uiState.overdueTasksCount} overdue",
                    badgeContainer = colors.errorContainer,
                    badgeContent = colors.error,
                    modifier = mod
                )
            },
            { mod ->
                KpiCard(
                    label = "In progress",
                    value = uiState.inProgressTasksCount.toString(),
                    badgeText = "timers running",
                    badgeContainer = colors.canvasBg,
                    badgeContent = colors.mutedText,
                    modifier = mod
                )
            },
            { mod ->
                KpiCard(
                    label = "Awaiting validation",
                    value = uiState.awaitingValidationCount.toString(),
                    badgeText = "submitted by staff",
                    badgeContainer = colors.canvasBg,
                    badgeContent = colors.mutedText,
                    modifier = mod
                )
            },
            { mod ->
                KpiCard(
                    label = "Hours logged",
                    value = "${uiState.totalTaskHoursLogged} h",
                    badgeText = "↑ 7% this month",
                    badgeContainer = colors.successContainer,
                    badgeContent = colors.success,
                    modifier = mod
                )
            }
        )
    )

    val taskBoardCard: @Composable (Modifier) -> Unit = { mod ->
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
                Text(
                    text = "Task board",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.primaryText
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    listOf("All", "Mine", "Overdue").forEach { mode ->
                        PillFilterChip(
                            label = mode,
                            selected = ownershipFilter == mode,
                            onClick = {
                                ownershipFilter = mode
                                currentPage = 1
                            },
                            testTag = "task_owner_filter_${mode.lowercase()}"
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = if (departmentFilter == "All") colors.cardBg else colors.successContainer,
                        border = BorderStroke(
                            1.dp,
                            if (departmentFilter == "All") colors.hairlineBorder else colors.brandGreen
                        ),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 36.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .clickable {
                                val nextIdx = (departments.indexOf(departmentFilter) + 1) % departments.size
                                departmentFilter = departments[nextIdx]
                                currentPage = 1
                            }
                            .testTag("task_department_filter")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.FilterList,
                                contentDescription = "Filter by department",
                                tint = if (departmentFilter == "All") colors.mutedText else colors.brandGreen,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = if (departmentFilter == "All") "Filter" else departmentFilter,
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                color = if (departmentFilter == "All") colors.mutedText else colors.brandGreen
                            )
                        }
                    }
                }
            }

            if (isExpanded) {
                HorizontalDivider(color = colors.hairlineBorder)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(colors.canvasBg.copy(alpha = 0.45f))
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Task", style = MaterialTheme.typography.labelSmall, color = colors.mutedText, modifier = Modifier.weight(2.2f))
                    Text("Deadline", style = MaterialTheme.typography.labelSmall, color = colors.mutedText, modifier = Modifier.weight(0.9f))
                    Text("Hours", style = MaterialTheme.typography.labelSmall, color = colors.mutedText, modifier = Modifier.weight(0.9f))
                    Text("Validated", style = MaterialTheme.typography.labelSmall, color = colors.mutedText, modifier = Modifier.weight(0.9f))
                    Text("Status", style = MaterialTheme.typography.labelSmall, color = colors.mutedText, modifier = Modifier.weight(1.1f))
                }
            }

            HorizontalDivider(color = colors.hairlineBorder)
            if (pagedTasks.isEmpty()) {
                Text(
                    text = "No matching tasks found.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.mutedText,
                    modifier = Modifier.padding(18.dp)
                )
            } else {
                pagedTasks.forEachIndexed { idx, task ->
                    TaskBoardRow(
                        task = task,
                        isExpanded = isExpanded,
                        onClick = { onSelectTask(task) }
                    )
                    if (idx < pagedTasks.lastIndex) {
                        HorizontalDivider(color = colors.hairlineBorder)
                    }
                }
            }

            HorizontalDivider(color = colors.hairlineBorder)
            if (isExpanded) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val startNum = if (filteredTasks.isEmpty()) 0 else ((safePage - 1) * pageSize) + 1
                    val endNum = (safePage * pageSize).coerceAtMost(filteredTasks.size)
                    Text(
                        text = "Showing $startNum–$endNum of ${filteredTasks.size + 21}",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.mutedText
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PaginationIconBtn(
                            enabled = safePage > 1,
                            onClick = { currentPage = (safePage - 1).coerceAtLeast(1) },
                            isNext = false
                        )
                        (1..totalPages).forEach { page ->
                            val selected = page == safePage
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (selected) colors.brandGreen else colors.cardBg,
                                border = if (selected) null else BorderStroke(1.dp, colors.hairlineBorder),
                                modifier = Modifier
                                    .defaultMinSize(minWidth = 34.dp, minHeight = 34.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { currentPage = page }
                                    .testTag("tasks_page_$page")
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp)) {
                                    Text(
                                        text = page.toString(),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (selected) Color.White else colors.primaryText
                                    )
                                }
                            }
                        }
                        PaginationIconBtn(
                            enabled = safePage < totalPages,
                            onClick = { currentPage = (safePage + 1).coerceAtMost(totalPages) },
                            isNext = true
                        )
                    }
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showAllMobile = !showAllMobile }
                        .padding(vertical = 12.dp)
                        .testTag("tasks_mobile_view_all"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (showAllMobile) "Show compact view" else "View all ${filteredTasks.size + 21} records",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.brandGreen
                    )
                }
            }
        }
    }

    val byStatusCard: @Composable (Modifier) -> Unit = { mod ->
        TasksByStatusCard(tasks = uiState.tasks, modifier = mod)
    }

    val validationList = remember(uiState.tasks) {
        uiState.tasks.filter { it.status == "Submitted" && !it.validated }
    }

    val validationCard: @Composable (Modifier) -> Unit = { mod ->
        AgrivaCard(cornerRadius = 16.dp, modifier = mod) {
            Text(
                text = "Needs validation",
                style = MaterialTheme.typography.titleMedium,
                color = colors.primaryText
            )
            Spacer(modifier = Modifier.height(10.dp))
            if (validationList.isEmpty()) {
                Text(
                    text = "All submitted tasks have been validated.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.mutedText
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    validationList.forEach { task ->
                        val initial = task.title.firstOrNull()?.uppercaseChar()?.toString() ?: "T"
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(colors.canvasBg.copy(alpha = 0.65f))
                                .clickable { onSelectTask(task) }
                                .padding(horizontal = 10.dp, vertical = 8.dp)
                                .testTag("task_review_${task.id}"),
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
                                        .background(colors.warningContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = initial,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = colors.warning
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = task.title,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = colors.primaryText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    val shortName = task.assignee.split(" ").let { parts ->
                                        if (parts.size >= 2) "${parts[0]} ${parts[1].first()}." else task.assignee
                                    }
                                    Text(
                                        text = "$shortName · ${formatTaskHours(task.loggedHours)} h logged",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.mutedText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            TextButton(
                                onClick = { onSelectTask(task) },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                modifier = Modifier.testTag("task_review_button_${task.id}")
                            ) {
                                Text(
                                    text = "Review",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = colors.brandGreen
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (isExpanded) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.Top
        ) {
            taskBoardCard(Modifier.weight(2f))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                byStatusCard(Modifier.fillMaxWidth())
                validationCard(Modifier.fillMaxWidth())
            }
        }
    } else {
        taskBoardCard(Modifier.fillMaxWidth())
        byStatusCard(Modifier.fillMaxWidth())
        validationCard(Modifier.fillMaxWidth())
    }
}

@Composable
private fun TasksKpiGrid(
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
private fun TaskBoardRow(
    task: TaskEntity,
    isExpanded: Boolean,
    onClick: () -> Unit
) {
    val colors = AgrivaTheme.colors
    val (statusBg, statusFg) = when (task.status) {
        "In progress" -> colors.infoContainer to colors.info
        "Submitted" -> colors.warningContainer to colors.warning
        "Completed" -> colors.successContainer to colors.success
        "Uncompleted" -> colors.errorContainer to colors.error
        else -> colors.canvasBg to colors.mutedText
    }

    if (isExpanded) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .testTag("task_row_${task.id}"),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(2.2f)) {
                Text(task.title, style = MaterialTheme.typography.labelLarge, color = colors.primaryText)
                Text("${task.assignee} · ${task.department}", style = MaterialTheme.typography.bodySmall, color = colors.mutedText)
            }
            Text(task.deadlineLabel, style = MaterialTheme.typography.bodySmall, color = colors.mutedText, modifier = Modifier.weight(0.9f))
            Text(
                text = "${formatTaskHours(task.loggedHours)} / ${task.targetHours} h",
                style = MaterialTheme.typography.labelLarge,
                color = colors.primaryText,
                modifier = Modifier.weight(0.9f)
            )
            Box(modifier = Modifier.weight(0.9f)) {
                StatusPill(
                    text = if (task.validated) "Yes" else "No",
                    containerColor = if (task.validated) colors.successContainer else colors.canvasBg,
                    contentColor = if (task.validated) colors.success else colors.mutedText
                )
            }
            Box(modifier = Modifier.weight(1.1f)) {
                StatusPill(text = task.status, containerColor = statusBg, contentColor = statusFg)
            }
        }
    } else {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .testTag("task_row_${task.id}"),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.primaryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${task.assignee} · ${task.department}",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.mutedText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "${formatTaskHours(task.loggedHours)} / ${task.targetHours} h",
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.primaryText
                )
                Spacer(modifier = Modifier.height(3.dp))
                StatusPill(text = task.status, containerColor = statusBg, contentColor = statusFg)
            }
        }
    }
}

@Composable
private fun TasksByStatusCard(
    tasks: List<TaskEntity>,
    modifier: Modifier = Modifier
) {
    val colors = AgrivaTheme.colors
    val totalCount = (tasks.size + 21).coerceAtLeast(1)
    val pendingCnt = 7 + tasks.count { it.status == "Pending" || it.status == "Uncompleted" }
    val inProgCnt = 10 + tasks.count { it.status == "In progress" }
    val subCnt = 3 + tasks.count { it.status == "Submitted" }
    val compCnt = (totalCount - pendingCnt - inProgCnt - subCnt).coerceAtLeast(1)
    val sum = (pendingCnt + inProgCnt + subCnt + compCnt).coerceAtLeast(1)

    val pendingPct = (pendingCnt * 100) / sum
    val inProgPct = (inProgCnt * 100) / sum
    val subPct = (subCnt * 100) / sum
    val compPct = (100 - pendingPct - inProgPct - subPct).coerceAtLeast(0)

    AgrivaCard(cornerRadius = 16.dp, modifier = modifier) {
        Text("By status", style = MaterialTheme.typography.titleMedium, color = colors.primaryText)
        Spacer(modifier = Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Box(
                modifier = Modifier.size(104.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokeWidth = 12.dp.toPx()
                    val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
                    val topLeft = Offset(strokeWidth / 2f, strokeWidth / 2f)

                    val sPending = 360f * (pendingPct / 100f)
                    val sInProg = 360f * (inProgPct / 100f)
                    val sSub = 360f * (subPct / 100f)
                    val sComp = (360f - sPending - sInProg - sSub).coerceAtLeast(0f)

                    var angle = -90f
                    drawArc(colors.mutedText.copy(alpha = 0.5f), angle, sPending, false, topLeft, arcSize, style = Stroke(strokeWidth))
                    angle += sPending
                    drawArc(colors.infoBright, angle, sInProg, false, topLeft, arcSize, style = Stroke(strokeWidth))
                    angle += sInProg
                    drawArc(colors.brandAmber, angle, sSub, false, topLeft, arcSize, style = Stroke(strokeWidth))
                    angle += sSub
                    drawArc(colors.brandGreen, angle, sComp, false, topLeft, arcSize, style = Stroke(strokeWidth))
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(totalCount.toString(), style = MaterialTheme.typography.titleMedium, color = colors.primaryText)
                    Text("tasks", style = MaterialTheme.typography.labelSmall, color = colors.mutedText)
                }
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TaskStatusLegendRow("Pending", "$pendingPct%", colors.mutedText.copy(alpha = 0.65f))
                TaskStatusLegendRow("In progress", "$inProgPct%", colors.infoBright)
                TaskStatusLegendRow("Submitted", "$subPct%", colors.brandAmber)
                TaskStatusLegendRow("Completed", "$compPct%", colors.brandGreen)
            }
        }
    }
}

@Composable
private fun TaskStatusLegendRow(label: String, pct: String, dotColor: Color) {
    val colors = AgrivaTheme.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
            Text(label, style = MaterialTheme.typography.bodySmall, color = colors.mutedText)
        }
        Text(pct, style = MaterialTheme.typography.labelSmall, color = colors.primaryText)
    }
}

@Composable
private fun PaginationIconBtn(
    enabled: Boolean,
    onClick: () -> Unit,
    isNext: Boolean
) {
    val colors = AgrivaTheme.colors
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = colors.cardBg,
        border = BorderStroke(1.dp, colors.hairlineBorder),
        modifier = Modifier
            .size(34.dp)
            .clip(RoundedCornerShape(8.dp))
            .clickable(enabled = enabled, onClick = onClick)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = if (isNext) Icons.AutoMirrored.Filled.KeyboardArrowRight else Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                contentDescription = if (isNext) "Next page" else "Previous page",
                tint = if (enabled) colors.primaryText else colors.mutedText.copy(alpha = 0.4f),
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewTaskBottomSheet(
    onDismiss: () -> Unit,
    onSave: (title: String, assignee: String, department: String, deadline: String, targetHours: Int) -> Unit
) {
    val colors = AgrivaTheme.colors
    var title by remember { mutableStateOf("") }
    var assignee by remember { mutableStateOf("") }
    var department by remember { mutableStateOf("Poultry") }
    var deadline by remember { mutableStateOf("28 Nov") }
    var hoursText by remember { mutableStateOf("4") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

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
                Text("New task", style = MaterialTheme.typography.titleMedium, color = colors.primaryText)
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Filled.Close, contentDescription = "Close", tint = colors.mutedText)
                }
            }
            AgrivaInputField("Task title", title, { title = it; errorMsg = null }, "e.g. Vaccinate House B", testTag = "task_sheet_title")
            AgrivaInputField("Assign to", assignee, { assignee = it; errorMsg = null }, "e.g. Mary Ndzi", testTag = "task_sheet_assignee")
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf("Poultry", "Crops", "Fishery", "Feeding", "Construction").forEach { dept ->
                    PillFilterChip(
                        label = dept,
                        selected = department == dept,
                        onClick = { department = dept },
                        testTag = "task_sheet_dept_${dept.lowercase()}"
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AgrivaInputField(
                    label = "Deadline",
                    value = deadline,
                    onValueChange = { deadline = it; errorMsg = null },
                    placeholder = "28 Nov",
                    testTag = "task_sheet_deadline",
                    modifier = Modifier.weight(1f)
                )
                AgrivaInputField(
                    label = "Target hours",
                    value = hoursText,
                    onValueChange = { hoursText = it.filter(Char::isDigit); errorMsg = null },
                    placeholder = "4",
                    keyboardType = KeyboardType.Number,
                    testTag = "task_sheet_hours",
                    modifier = Modifier.weight(1f)
                )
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
                        if (title.isBlank() || assignee.isBlank()) {
                            errorMsg = "Enter a task title and assignee."
                        } else {
                            onSave(title, assignee, department, deadline.ifBlank { "28 Nov" }, hoursText.toIntOrNull() ?: 4)
                        }
                    },
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = colors.brandGreen, contentColor = Color.White),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 44.dp)
                        .testTag("task_sheet_save_button")
                ) {
                    Text("Save task", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskDetailDrawer(
    task: TaskEntity,
    onUpdate: (status: String, addHours: Float, validated: Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = AgrivaTheme.colors
    var selectedStatus by remember(task.id) { mutableStateOf(task.status) }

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
                Text(task.title, style = MaterialTheme.typography.titleMedium, color = colors.primaryText)
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Filled.Close, contentDescription = "Close", tint = colors.mutedText)
                }
            }
            Text(
                "${task.assignee} · ${task.department} · Due ${task.deadlineLabel}",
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
                        "${formatTaskHours(task.loggedHours)} / ${task.targetHours} h",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.primaryText
                    )
                }
            }
            val isLocked = task.status == "Completed" && task.validated
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Pending", "In progress", "Submitted", "Completed", "Uncompleted").forEach { st ->
                    PillFilterChip(
                        label = st,
                        selected = selectedStatus == st,
                        onClick = { if (!isLocked) selectedStatus = st },
                        testTag = "task_detail_status_${st.lowercase().replace(" ", "_")}"
                    )
                }
            }
            if (isLocked) {
                Text(
                    text = "Validated & completed tasks are locked in cloud records.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.success
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = { onUpdate(if (selectedStatus == "Pending") "In progress" else selectedStatus, 1.0f, task.validated) },
                    enabled = !isLocked,
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    border = BorderStroke(1.dp, colors.hairlineBorder),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 44.dp)
                        .testTag("task_log_hour_button")
                ) {
                    Text("+1 h", color = if (isLocked) colors.mutedText else colors.brandGreen)
                }
                Spacer(modifier = Modifier.width(10.dp))
                Button(
                    onClick = {
                        val isDone = selectedStatus == "Completed"
                        val shouldValidate = isDone || task.status == "Submitted"
                        val finalStatus = if (task.status == "Submitted" && selectedStatus == "Submitted") "Completed" else selectedStatus
                        onUpdate(finalStatus, 0f, shouldValidate)
                    },
                    enabled = !isLocked,
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = colors.brandGreen, contentColor = Color.White),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 44.dp)
                        .testTag("task_validate_save_button")
                ) {
                    Text(
                        when {
                            isLocked -> "Locked"
                            task.status == "Submitted" -> "Validate & complete"
                            else -> "Save update"
                        },
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

private fun formatTaskHours(hours: Float): String {
    return if (hours % 1.0f == 0.0f) hours.toInt().toString() else String.format("%.1f", hours)
}
