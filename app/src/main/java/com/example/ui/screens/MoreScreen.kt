package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.config.AppSecrets
import com.example.ui.components.AgrivaCard
import com.example.ui.components.AgrivaMobileHeader
import com.example.ui.components.MonoCodeText
import com.example.ui.components.StatusPill
import com.example.ui.state.AgrivaUiState
import com.example.ui.theme.AgrivaTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MoreScreen(
    uiState: AgrivaUiState,
    isExpanded: Boolean,
    onNotifyMe: () -> Unit,
    onSignOut: () -> Unit
) {
    val colors = AgrivaTheme.colors
    val session = uiState.session
    var selectedModule by remember { mutableStateOf<Triple<ImageVector, String, String>?>(null) }

    val modules = listOf(
        Triple(Icons.AutoMirrored.Filled.MenuBook, "Knowledge base", "Step-by-step guides for every module."),
        Triple(Icons.Filled.ConfirmationNumber, "Support tickets", "Report an issue and track the reply."),
        Triple(Icons.Filled.ChatBubbleOutline, "Live chat", "Talk to the Agriva team in the app."),
        Triple(Icons.Filled.Videocam, "Video tutorials", "Short videos for farm and finance tasks.")
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = if (isExpanded) 24.dp else 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (!isExpanded) {
            AgrivaMobileHeader(
                title = "Help & Support",
                subtitle = "Guides, tickets and live chat are on the way.",
                actions = {
                    OutlinedButton(
                        onClick = onSignOut,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, colors.hairlineBorder),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 44.dp)
                            .testTag("more_mobile_logout_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Logout,
                            contentDescription = "Log out",
                            tint = colors.primaryText,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Log out", style = MaterialTheme.typography.bodySmall, color = colors.primaryText)
                    }
                }
            )
        } else {
            Column {
                Text("Help & Support", style = MaterialTheme.typography.headlineLarge, color = colors.primaryText)
                Text("Guides, tickets and live chat are on the way.", style = MaterialTheme.typography.bodySmall, color = colors.mutedText)
            }
        }

        // Account Profile Card
        AgrivaCard(cornerRadius = 12.dp, modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(colors.brandAmber),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = session.initials,
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.brandForest
                        )
                    }
                    Column {
                        Text(
                            text = session.fullName,
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.primaryText
                        )
                        Text(
                            text = if (session.email.isNotBlank()) {
                                "${session.farmName} · ${session.email}"
                            } else {
                                "Master user · ${session.farmName}"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.mutedText
                        )
                    }
                }
                StatusPill(
                    text = "Synced",
                    containerColor = colors.successContainer,
                    contentColor = colors.success
                )
            }
        }

        // Connected Services & Secrets Status Card
        val secretStatuses = remember { AppSecrets.integrationStatuses() }
        AgrivaCard(
            cornerRadius = 12.dp,
            contentPadding = PaddingValues(0.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("more_secrets_status_card")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Key,
                        contentDescription = null,
                        tint = colors.brandGreen,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Integrations & Secrets",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.primaryText
                    )
                }
                Text(
                    text = "BuildConfig · Secrets Panel",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.mutedText
                )
            }
            HorizontalDivider(color = colors.hairlineBorder)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Payments & Salary Ledger",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.primaryText
                    )
                    MonoCodeText("INTERNAL_LEDGER")
                    Text(
                        text = "All income, expenses, investments and salary receipts run internally in Agriva",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.mutedText
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                StatusPill(
                    text = "Internal",
                    containerColor = colors.successContainer,
                    contentColor = colors.success
                )
            }
            secretStatuses.forEach { item ->
                HorizontalDivider(color = colors.hairlineBorder)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(item.title, style = MaterialTheme.typography.labelLarge, color = colors.primaryText)
                        MonoCodeText(item.envKey)
                        Text(item.purpose, style = MaterialTheme.typography.bodySmall, color = colors.mutedText)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    StatusPill(
                        text = if (item.isConfigured) "Configured" else "Needs secret",
                        containerColor = if (item.isConfigured) colors.successContainer else colors.warningContainer,
                        contentColor = if (item.isConfigured) colors.success else colors.warning
                    )
                }
            }
        }

        // Coming Soon Hero Card
        AgrivaCard(
            cornerRadius = 16.dp,
            contentPadding = PaddingValues(24.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(colors.warningContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.HelpOutline,
                        contentDescription = null,
                        tint = colors.warning,
                        modifier = Modifier.size(26.dp)
                    )
                }

                StatusPill(
                    text = "Coming soon",
                    containerColor = colors.warningContainer,
                    contentColor = colors.warning
                )

                Text(
                    text = "Help & Support is on the way",
                    style = MaterialTheme.typography.headlineMedium,
                    color = colors.primaryText,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = "We are building a help centre with guides, support tickets and live chat. It is not available yet — we will let you know as soon as it launches.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.mutedText,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.widthIn(max = 460.dp)
                )

                OutlinedButton(
                    onClick = onNotifyMe,
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                    border = BorderStroke(
                        1.dp,
                        if (session.notifyHelpReady) colors.success else colors.hairlineBorder
                    ),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (session.notifyHelpReady) colors.successContainer else colors.cardBg
                    ),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 46.dp)
                        .testTag("more_notify_me_button")
                ) {
                    Icon(
                        imageVector = if (session.notifyHelpReady) Icons.Filled.CheckCircle else Icons.Filled.Notifications,
                        contentDescription = null,
                        tint = if (session.notifyHelpReady) colors.success else colors.primaryText,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (session.notifyHelpReady) "We will notify you" else "Notify me when it's ready",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (session.notifyHelpReady) colors.success else colors.primaryText
                    )
                }
            }
        }

        // Upcoming Support Modules Grid
        if (isExpanded) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                modules.forEach { module ->
                    val (icon, title, desc) = module
                    UpcomingModuleCard(
                        icon = icon,
                        title = title,
                        description = desc,
                        onClick = { selectedModule = module },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                modules.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        pair.forEach { module ->
                            val (icon, title, desc) = module
                            UpcomingModuleCard(
                                icon = icon,
                                title = title,
                                description = desc,
                                onClick = { selectedModule = module },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
    }

    selectedModule?.let { (icon, title, desc) ->
        ModalBottomSheet(
            onDismissRequest = { selectedModule = null },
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
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(icon, contentDescription = null, tint = colors.brandGreen, modifier = Modifier.size(22.dp))
                        Text(title, style = MaterialTheme.typography.titleMedium, color = colors.primaryText)
                    }
                    IconButton(onClick = { selectedModule = null }) {
                        Icon(Icons.Filled.Close, contentDescription = "Close", tint = colors.mutedText)
                    }
                }
                Text(desc, style = MaterialTheme.typography.bodyMedium, color = colors.mutedText)
                Text(
                    text = "This module is scheduled for an upcoming Agriva release. Enable launch notifications to get notified as soon as it goes live.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.mutedText
                )
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    OutlinedButton(
                        onClick = { selectedModule = null },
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
                            onNotifyMe()
                            selectedModule = null
                        },
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = colors.brandGreen, contentColor = Color.White),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 44.dp)
                            .testTag("more_module_notify_button")
                    ) {
                        Text(
                            if (session.notifyHelpReady) "Notified" else "Notify me",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun UpcomingModuleCard(
    icon: ImageVector,
    title: String,
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = AgrivaTheme.colors
    AgrivaCard(
        cornerRadius = 12.dp,
        onClick = onClick,
        modifier = modifier.testTag("more_module_${title.lowercase().replace(" ", "_")}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(colors.canvasBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = colors.mutedText, modifier = Modifier.size(18.dp))
            }
            StatusPill(text = "Soon", containerColor = colors.warningContainer, contentColor = colors.warning)
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(title, style = MaterialTheme.typography.titleMedium, color = colors.primaryText)
        Spacer(modifier = Modifier.height(4.dp))
        Text(description, style = MaterialTheme.typography.bodySmall, color = colors.mutedText)
    }
}
