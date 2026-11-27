package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.filled.Blender
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Egg
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Water
import androidx.compose.material.icons.filled.Work
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.state.AppSection
import com.example.ui.state.FarmTab
import com.example.ui.state.FinanceTab
import com.example.ui.state.TeamTab
import com.example.ui.theme.AgrivaTheme
import com.example.ui.theme.MonoSmallStyle

@Composable
fun AgrivaEmblemBadge(
    size: Dp = 36.dp,
    cornerRadius: Dp = 10.dp,
    showBorder: Boolean = true,
    padding: Dp = 2.dp,
    modifier: Modifier = Modifier
) {
    val colors = AgrivaTheme.colors
    Surface(
        modifier = modifier.size(size),
        shape = RoundedCornerShape(cornerRadius),
        color = Color.White,
        border = if (showBorder) BorderStroke(1.dp, colors.hairlineBorder) else null
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_agriva_emblem),
            contentDescription = "Agriva emblem",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        )
    }
}

@Composable
fun AgrivaCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 12.dp,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = AgrivaTheme.colors
    val shape = RoundedCornerShape(cornerRadius)
    Surface(
        modifier = modifier
            .clip(shape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = shape,
        color = colors.cardBg,
        border = BorderStroke(1.dp, colors.hairlineBorder)
    ) {
        Column(
            modifier = Modifier.padding(contentPadding),
            content = content
        )
    }
}

@Composable
fun StatusPill(
    text: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(999.dp))
            .background(containerColor)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun KpiCard(
    label: String,
    value: String,
    badgeText: String? = null,
    badgeContainer: Color = AgrivaTheme.colors.canvasBg,
    badgeContent: Color = AgrivaTheme.colors.mutedText,
    modifier: Modifier = Modifier
) {
    val colors = AgrivaTheme.colors
    AgrivaCard(
        modifier = modifier,
        cornerRadius = 12.dp,
        contentPadding = PaddingValues(14.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = colors.mutedText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.headlineMedium,
            color = colors.primaryText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (badgeText != null) {
            Spacer(modifier = Modifier.height(6.dp))
            StatusPill(
                text = badgeText,
                containerColor = badgeContainer,
                contentColor = badgeContent
            )
        }
    }
}

@Composable
fun AgrivaProgressBar(
    percent: Int,
    barColor: Color,
    modifier: Modifier = Modifier,
    height: Dp = 6.dp
) {
    val colors = AgrivaTheme.colors
    val clamped = percent.coerceIn(0, 100) / 100f
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(999.dp))
            .background(colors.canvasBg)
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(clamped)
                .clip(RoundedCornerShape(999.dp))
                .background(barColor)
        )
    }
}

@Composable
fun <T> UnderlineTabRow(
    items: List<T>,
    selected: T,
    labelProvider: (T) -> String,
    tagPrefix: String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = AgrivaTheme.colors
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            items.forEach { item ->
                val isSelected = item == selected
                val label = labelProvider(item)
                Column(
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .clickable { onSelect(item) }
                        .padding(horizontal = 2.dp)
                        .testTag("${tagPrefix}_${label.lowercase().replace(" ", "_")}"),
                    verticalArrangement = Arrangement.Bottom
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (isSelected) colors.brandGreen else colors.mutedText,
                        modifier = Modifier.padding(vertical = 12.dp)
                    )
                    Box(
                        modifier = Modifier
                            .height(2.dp)
                            .width(44.dp)
                            .background(if (isSelected) colors.brandGreen else Color.Transparent)
                    )
                }
            }
        }
        HorizontalDivider(color = colors.hairlineBorder, thickness = 1.dp)
    }
}

@Composable
fun PillFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val colors = AgrivaTheme.colors
    Surface(
        modifier = modifier
            .defaultMinSize(minHeight = 36.dp)
            .clip(RoundedCornerShape(999.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(999.dp),
        color = if (selected) colors.brandGreen else colors.cardBg,
        border = if (selected) null else BorderStroke(1.dp, colors.hairlineBorder)
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                color = if (selected) Color.White else colors.mutedText,
                maxLines = 1
            )
        }
    }
}

@Composable
fun AgrivaInputField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    leadingIcon: ImageVector? = null,
    isPassword: Boolean = false,
    keyboardType: KeyboardType = KeyboardType.Text,
    testTag: String,
    trailingHeaderContent: (@Composable () -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val colors = AgrivaTheme.colors
    var passwordVisible by remember { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = colors.primaryText
            )
            trailingHeaderContent?.invoke()
        }
        Spacer(modifier = Modifier.height(6.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = {
                Text(
                    text = placeholder,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.mutedText
                )
            },
            leadingIcon = leadingIcon?.let { icon ->
                {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = colors.mutedText,
                        modifier = Modifier.size(18.dp)
                    )
                }
            },
            trailingIcon = if (isPassword) {
                {
                    IconButton(
                        onClick = { passwordVisible = !passwordVisible },
                        modifier = Modifier.testTag("${testTag}_toggle_visibility")
                    ) {
                        Icon(
                            imageVector = if (passwordVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                            contentDescription = if (passwordVisible) "Hide password" else "Show password",
                            tint = colors.mutedText,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            } else null,
            visualTransformation = if (isPassword && !passwordVisible) {
                PasswordVisualTransformation()
            } else {
                VisualTransformation.None
            },
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyMedium.copy(color = colors.primaryText),
            shape = RoundedCornerShape(8.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = colors.cardBg,
                unfocusedContainerColor = colors.cardBg,
                focusedBorderColor = colors.brandGreen,
                unfocusedBorderColor = colors.hairlineBorder
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag(testTag)
        )
    }
}

@Composable
fun AgrivaMobileHeader(
    title: String,
    subtitle: String? = null,
    eyebrow: String? = null,
    actions: @Composable () -> Unit = {}
) {
    val colors = AgrivaTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            AgrivaEmblemBadge(size = 38.dp, cornerRadius = 10.dp)
            Column(modifier = Modifier.weight(1f)) {
                if (eyebrow != null) {
                    Text(
                        text = eyebrow,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.mutedText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = colors.primaryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.mutedText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
        Spacer(modifier = Modifier.width(8.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            actions()
        }
    }
}

@Composable
fun AgrivaBottomNavBar(
    currentSection: AppSection,
    onSelectSection: (AppSection) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = AgrivaTheme.colors
    val items = listOf(
        Triple(AppSection.DASHBOARD, "Home", Icons.Filled.Home to Icons.Outlined.Home),
        Triple(
            AppSection.FINANCE,
            "Finance",
            Icons.AutoMirrored.Filled.ReceiptLong to Icons.AutoMirrored.Outlined.ReceiptLong
        ),
        Triple(AppSection.FARM, "Farm", Icons.Filled.Eco to Icons.Outlined.Eco),
        Triple(AppSection.TEAM, "Team", Icons.Filled.Groups to Icons.Outlined.Groups),
        Triple(AppSection.MORE, "More", Icons.Filled.Menu to Icons.Outlined.Menu)
    )

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = colors.cardBg,
        border = BorderStroke(1.dp, colors.hairlineBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            items.forEach { (section, label, icons) ->
                val selected = section == currentSection
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 52.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onSelectSection(section) }
                        .padding(vertical = 6.dp)
                        .testTag("bottom_nav_${label.lowercase()}"),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = if (selected) icons.first else icons.second,
                        contentDescription = label,
                        tint = if (selected) colors.brandGreen else colors.mutedText,
                        modifier = Modifier.size(21.dp)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (selected) colors.brandGreen else colors.mutedText,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
fun AgrivaSidebar(
    currentSection: AppSection,
    financeTab: FinanceTab,
    farmTab: FarmTab,
    teamTab: TeamTab,
    onSelectDashboard: () -> Unit,
    onSelectFinance: (FinanceTab) -> Unit,
    onSelectFarm: (FarmTab) -> Unit,
    onSelectTeam: (TeamTab) -> Unit,
    onSelectMore: () -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = AgrivaTheme.colors
    Column(
        modifier = modifier
            .width(224.dp)
            .fillMaxHeight()
            .background(colors.brandForest)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(16.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onSelectDashboard)
                    .padding(horizontal = 6.dp, vertical = 4.dp)
                    .testTag("sidebar_brand_home"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AgrivaEmblemBadge(size = 36.dp, cornerRadius = 10.dp, showBorder = false)
                Text(
                    text = "Agriva",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White
                )
            }

            SidebarGroup(title = "OVERVIEW") {
                SidebarNavItem(
                    label = "Dashboard",
                    icon = Icons.Filled.Home,
                    selected = currentSection == AppSection.DASHBOARD,
                    onClick = onSelectDashboard,
                    testTag = "sidebar_dashboard"
                )
            }

            SidebarGroup(title = "FINANCE") {
                SidebarNavItem(
                    label = "Transactions",
                    icon = Icons.AutoMirrored.Filled.ReceiptLong,
                    selected = currentSection == AppSection.FINANCE && financeTab == FinanceTab.TRANSACTIONS,
                    onClick = { onSelectFinance(FinanceTab.TRANSACTIONS) },
                    testTag = "sidebar_finance_transactions"
                )
                SidebarNavItem(
                    label = "Income",
                    icon = Icons.AutoMirrored.Filled.TrendingUp,
                    selected = currentSection == AppSection.FINANCE && financeTab == FinanceTab.INCOME,
                    onClick = { onSelectFinance(FinanceTab.INCOME) },
                    testTag = "sidebar_finance_income"
                )
                SidebarNavItem(
                    label = "Expenses",
                    icon = Icons.AutoMirrored.Filled.TrendingDown,
                    selected = currentSection == AppSection.FINANCE && financeTab == FinanceTab.EXPENSES,
                    onClick = { onSelectFinance(FinanceTab.EXPENSES) },
                    testTag = "sidebar_finance_expenses"
                )
                SidebarNavItem(
                    label = "Investments",
                    icon = Icons.Filled.Work,
                    selected = currentSection == AppSection.FINANCE && financeTab == FinanceTab.INVESTMENTS,
                    onClick = { onSelectFinance(FinanceTab.INVESTMENTS) },
                    testTag = "sidebar_finance_investments"
                )
            }

            SidebarGroup(title = "FARM") {
                SidebarNavItem(
                    label = "Crops",
                    icon = Icons.Filled.Spa,
                    selected = currentSection == AppSection.FARM && farmTab == FarmTab.CROPS,
                    onClick = { onSelectFarm(FarmTab.CROPS) },
                    testTag = "sidebar_farm_crops"
                )
                SidebarNavItem(
                    label = "Fishery",
                    icon = Icons.Filled.Water,
                    selected = currentSection == AppSection.FARM && farmTab == FarmTab.FISHERY,
                    onClick = { onSelectFarm(FarmTab.FISHERY) },
                    testTag = "sidebar_farm_fishery"
                )
                SidebarNavItem(
                    label = "Poultry",
                    icon = Icons.Filled.Egg,
                    selected = currentSection == AppSection.FARM && farmTab == FarmTab.POULTRY,
                    onClick = { onSelectFarm(FarmTab.POULTRY) },
                    testTag = "sidebar_farm_poultry"
                )
                SidebarNavItem(
                    label = "Feeding",
                    icon = Icons.Filled.Blender,
                    selected = currentSection == AppSection.FARM && farmTab == FarmTab.FEEDING,
                    onClick = { onSelectFarm(FarmTab.FEEDING) },
                    testTag = "sidebar_farm_feeding"
                )
            }

            SidebarGroup(title = "TEAM") {
                SidebarNavItem(
                    label = "Personnel",
                    icon = Icons.Filled.Groups,
                    selected = currentSection == AppSection.TEAM && teamTab == TeamTab.PERSONNEL,
                    onClick = { onSelectTeam(TeamTab.PERSONNEL) },
                    testTag = "sidebar_team_personnel"
                )
                SidebarNavItem(
                    label = "Tasks",
                    icon = Icons.Filled.TaskAlt,
                    selected = currentSection == AppSection.TEAM && teamTab == TeamTab.TASKS,
                    onClick = { onSelectTeam(TeamTab.TASKS) },
                    testTag = "sidebar_team_tasks"
                )
                SidebarNavItem(
                    label = "Payroll",
                    icon = Icons.Filled.Payments,
                    selected = currentSection == AppSection.TEAM && teamTab == TeamTab.PAYROLL,
                    onClick = { onSelectTeam(TeamTab.PAYROLL) },
                    testTag = "sidebar_team_payroll"
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            HorizontalDivider(color = colors.brandForestActive, thickness = 1.dp)
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 44.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (currentSection == AppSection.MORE) colors.brandForestActive else Color.Transparent)
                    .clickable(onClick = onSelectMore)
                    .padding(horizontal = 10.dp, vertical = 8.dp)
                    .testTag("sidebar_more"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.HelpOutline,
                        contentDescription = null,
                        tint = if (currentSection == AppSection.MORE) Color.White else Color.White.copy(alpha = 0.8f),
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Help & Support",
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (currentSection == AppSection.MORE) Color.White else Color.White.copy(alpha = 0.85f)
                    )
                }
                StatusPill(
                    text = "Soon",
                    containerColor = colors.brandAmber,
                    contentColor = colors.brandForest
                )
            }
            SidebarNavItem(
                label = "Log out",
                icon = Icons.AutoMirrored.Filled.Logout,
                selected = false,
                onClick = onSignOut,
                testTag = "sidebar_logout"
            )
        }
    }
}

@Composable
private fun SidebarGroup(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = AgrivaTheme.colors
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall,
            color = colors.brandForestMuted,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp)
        )
        content()
    }
}

@Composable
private fun SidebarNavItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    val colors = AgrivaTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 42.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(if (selected) colors.brandForestActive else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 8.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (selected) Color.White else Color.White.copy(alpha = 0.8f),
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = label,
            style = if (selected) MaterialTheme.typography.labelLarge else MaterialTheme.typography.bodyMedium,
            color = if (selected) Color.White else Color.White.copy(alpha = 0.85f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun IncomeExpensesLineChart(
    isQuarterly: Boolean = false,
    modifier: Modifier = Modifier
) {
    val colors = AgrivaTheme.colors
    val labels = if (isQuarterly) {
        listOf("Q1", "Q2", "Q3", "Q4")
    } else {
        listOf("Jan", "Mar", "May", "Jul", "Sep", "Nov")
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(144.dp)
        ) {
            val w = size.width
            val h = size.height
            val dashEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)

            // Horizontal gridlines matching Stitch SVG (y=30/170, 80/170, 130/170)
            drawLine(
                color = colors.hairlineBorder,
                start = Offset(0f, h * 0.18f),
                end = Offset(w, h * 0.18f),
                strokeWidth = 1.dp.toPx(),
                pathEffect = dashEffect
            )
            drawLine(
                color = colors.hairlineBorder,
                start = Offset(0f, h * 0.48f),
                end = Offset(w, h * 0.48f),
                strokeWidth = 1.dp.toPx(),
                pathEffect = dashEffect
            )
            drawLine(
                color = colors.hairlineBorder,
                start = Offset(0f, h * 0.78f),
                end = Offset(w, h * 0.78f),
                strokeWidth = 1.dp.toPx()
            )

            val incomePts = if (isQuarterly) {
                listOf(
                    Offset(w * 0.04f, h * 0.62f),
                    Offset(w * 0.35f, h * 0.44f),
                    Offset(w * 0.67f, h * 0.30f),
                    Offset(w * 0.96f, h * 0.22f)
                )
            } else {
                listOf(
                    Offset(w * 0.02f, h * 0.68f),
                    Offset(w * 0.18f, h * 0.56f),
                    Offset(w * 0.35f, h * 0.50f),
                    Offset(w * 0.52f, h * 0.38f),
                    Offset(w * 0.68f, h * 0.32f),
                    Offset(w * 0.84f, h * 0.24f),
                    Offset(w * 0.98f, h * 0.28f)
                )
            }
            val incomePath = Path().apply {
                moveTo(incomePts.first().x, incomePts.first().y)
                for (i in 0 until incomePts.lastIndex) {
                    val p0 = incomePts[i]
                    val p1 = incomePts[i + 1]
                    val cx = (p0.x + p1.x) / 2f
                    cubicTo(cx, p0.y, cx, p1.y, p1.x, p1.y)
                }
            }
            drawPath(
                path = incomePath,
                color = colors.brandGreen,
                style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round)
            )

            val expPts = if (isQuarterly) {
                listOf(
                    Offset(w * 0.04f, h * 0.72f),
                    Offset(w * 0.35f, h * 0.66f),
                    Offset(w * 0.67f, h * 0.69f),
                    Offset(w * 0.96f, h * 0.63f)
                )
            } else {
                listOf(
                    Offset(w * 0.02f, h * 0.70f),
                    Offset(w * 0.18f, h * 0.72f),
                    Offset(w * 0.35f, h * 0.66f),
                    Offset(w * 0.52f, h * 0.70f),
                    Offset(w * 0.68f, h * 0.64f),
                    Offset(w * 0.84f, h * 0.68f),
                    Offset(w * 0.98f, h * 0.66f)
                )
            }
            val expPath = Path().apply {
                moveTo(expPts.first().x, expPts.first().y)
                for (i in 0 until expPts.lastIndex) {
                    val p0 = expPts[i]
                    val p1 = expPts[i + 1]
                    val cx = (p0.x + p1.x) / 2f
                    cubicTo(cx, p0.y, cx, p1.y, p1.x, p1.y)
                }
            }
            drawPath(
                path = expPath,
                color = colors.error,
                style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
            )

            // Highlighted peak indicator circle
            val highlight = if (isQuarterly) Offset(w * 0.96f, h * 0.22f) else Offset(w * 0.78f, h * 0.25f)
            drawCircle(color = Color.White, radius = 5.dp.toPx(), center = highlight)
            drawCircle(
                color = colors.brandGreen,
                radius = 5.dp.toPx(),
                center = highlight,
                style = Stroke(width = 2.5.dp.toPx())
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            labels.forEach { label ->
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.mutedText
                )
            }
        }
    }
}

@Composable
fun TransactionCompositionDonut(
    totalRecords: Int,
    incomePct: Int = 48,
    expensePct: Int = 14,
    investmentPct: Int = 38,
    modifier: Modifier = Modifier
) {
    val colors = AgrivaTheme.colors
    Row(
        modifier = modifier.fillMaxWidth(),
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

                drawArc(
                    color = colors.hairlineBorder,
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth)
                )

                val incomeSweep = 360f * (incomePct / 100f)
                val invSweep = 360f * (investmentPct / 100f)
                val expSweep = 360f * (expensePct / 100f)

                drawArc(
                    color = colors.brandGreen,
                    startAngle = -90f,
                    sweepAngle = incomeSweep,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth)
                )
                drawArc(
                    color = colors.infoBright,
                    startAngle = -90f + incomeSweep,
                    sweepAngle = invSweep,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth)
                )
                drawArc(
                    color = colors.error,
                    startAngle = -90f + incomeSweep + invSweep,
                    sweepAngle = expSweep,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth)
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = totalRecords.toString(),
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.primaryText
                )
                Text(
                    text = "records",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.mutedText
                )
            }
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CompositionLegendRow("Income", "$incomePct%", colors.brandGreen)
            CompositionLegendRow("Expenses", "$expensePct%", colors.error)
            CompositionLegendRow("Investments", "$investmentPct%", colors.infoBright)
        }
    }
}

@Composable
private fun CompositionLegendRow(label: String, pct: String, dotColor: Color) {
    val colors = AgrivaTheme.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = colors.mutedText
            )
        }
        Text(
            text = pct,
            style = MaterialTheme.typography.labelSmall,
            color = colors.primaryText
        )
    }
}

@Composable
fun MonoCodeText(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MonoSmallStyle,
        color = AgrivaTheme.colors.primaryText,
        modifier = modifier
    )
}
