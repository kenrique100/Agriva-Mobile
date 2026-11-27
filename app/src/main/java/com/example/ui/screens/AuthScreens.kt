package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Blender
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.unit.dp
import com.example.auth.GoogleSignInButton
import com.example.ui.components.AgrivaCard
import com.example.ui.components.AgrivaEmblemBadge
import com.example.ui.components.AgrivaInputField
import com.example.ui.theme.AgrivaTheme

enum class AuthMode {
    SIGN_IN,
    SIGN_UP
}

@Composable
fun AuthScreen(
    initialMode: AuthMode,
    defaultFarmName: String,
    defaultCurrency: String,
    onPrepareFarmSetup: (farmName: String, currency: String, overrideSettings: Boolean) -> Unit,
    onSignedIn: () -> Unit = {},
    onBackToSplash: () -> Unit
) {
    val colors = AgrivaTheme.colors
    var mode by remember(initialMode) { mutableStateOf(initialMode) }

    BackHandler {
        if (mode != initialMode) {
            mode = initialMode
        } else {
            onBackToSplash()
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.canvasBg)
    ) {
        val isExpanded = maxWidth >= 840.dp

        if (isExpanded) {
            Row(modifier = Modifier.fillMaxSize()) {
                AuthBrandPanel(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .statusBarsPadding()
                        .navigationBarsPadding()
                        .imePadding()
                        .verticalScroll(rememberScrollState())
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    AuthFormContainer(
                        mode = mode,
                        showMobileLogo = false,
                        defaultFarmName = defaultFarmName,
                        defaultCurrency = defaultCurrency,
                        onModeChange = { mode = it },
                        onPrepareFarmSetup = onPrepareFarmSetup,
                        onSignedIn = onSignedIn
                    )
                }
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 24.dp),
                contentAlignment = Alignment.Center
            ) {
                AuthFormContainer(
                    mode = mode,
                    showMobileLogo = true,
                    defaultFarmName = defaultFarmName,
                    defaultCurrency = defaultCurrency,
                    onModeChange = { mode = it },
                    onPrepareFarmSetup = onPrepareFarmSetup,
                    onSignedIn = onSignedIn
                )
            }
        }
    }
}

@Composable
private fun AuthBrandPanel(modifier: Modifier = Modifier) {
    val colors = AgrivaTheme.colors
    Column(
        modifier = modifier
            .background(colors.brandForest)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(40.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AgrivaEmblemBadge(size = 40.dp, cornerRadius = 10.dp, showBorder = false)
            Text(
                text = "Agriva",
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White
            )
        }

        Column(
            modifier = Modifier.widthIn(max = 440.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Run your whole farm from one place.",
                style = MaterialTheme.typography.displayLarge,
                color = Color.White
            )
            Text(
                text = "Money, crops, fish, poultry, feed and your team — synced privately in your cloud workspace.",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.82f)
            )
            Spacer(modifier = Modifier.height(8.dp))
            BrandFeatureRow(Icons.Filled.AccountBalanceWallet, "Income, expenses and investments")
            BrandFeatureRow(Icons.Filled.Eco, "Crops, fishery and poultry")
            BrandFeatureRow(Icons.Filled.Blender, "Feed formulation and production")
            BrandFeatureRow(Icons.Filled.Groups, "Personnel, tasks and payroll")
        }

        Text(
            text = "Agriva Farm Workspace · Cloud Sync",
            style = MaterialTheme.typography.bodySmall,
            color = colors.brandForestMuted
        )
    }
}

@Composable
private fun BrandFeatureRow(icon: ImageVector, label: String) {
    val colors = AgrivaTheme.colors
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(colors.brandForestActive),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(18.dp)
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White
        )
    }
}

@Composable
private fun AuthFormContainer(
    mode: AuthMode,
    showMobileLogo: Boolean,
    defaultFarmName: String,
    defaultCurrency: String,
    onModeChange: (AuthMode) -> Unit,
    onPrepareFarmSetup: (farmName: String, currency: String, overrideSettings: Boolean) -> Unit,
    onSignedIn: () -> Unit
) {
    val colors = AgrivaTheme.colors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 400.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (showMobileLogo) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.padding(bottom = 24.dp)
            ) {
                AgrivaEmblemBadge(size = 40.dp, cornerRadius = 10.dp)
                Text(
                    text = "Agriva",
                    style = MaterialTheme.typography.headlineMedium,
                    color = colors.primaryText
                )
            }
        }

        when (mode) {
            AuthMode.SIGN_IN -> SignInCard(
                onPrepareSignIn = { onPrepareFarmSetup(defaultFarmName, defaultCurrency, false) },
                onSignedIn = onSignedIn,
                onGoToSignUp = { onModeChange(AuthMode.SIGN_UP) }
            )
            AuthMode.SIGN_UP -> CreateAccountCard(
                defaultFarmName = defaultFarmName,
                defaultCurrency = defaultCurrency,
                onPrepareFarmSetup = { name, curr -> onPrepareFarmSetup(name, curr, true) },
                onSignedIn = onSignedIn,
                onGoToSignIn = { onModeChange(AuthMode.SIGN_IN) }
            )
        }
    }
}

@Composable
private fun SignInCard(
    onPrepareSignIn: () -> Unit,
    onSignedIn: () -> Unit,
    onGoToSignUp: () -> Unit
) {
    val colors = AgrivaTheme.colors
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AgrivaCard(
        cornerRadius = 16.dp,
        contentPadding = PaddingValues(24.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = "Welcome back",
            style = MaterialTheme.typography.headlineMedium,
            color = colors.primaryText
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Sign in with your Google account to sync your farm workspace.",
            style = MaterialTheme.typography.bodySmall,
            color = colors.mutedText
        )
        Spacer(modifier = Modifier.height(20.dp))

        Surface(
            shape = RoundedCornerShape(10.dp),
            color = colors.canvasBg,
            border = BorderStroke(1.dp, colors.hairlineBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.VerifiedUser,
                    contentDescription = null,
                    tint = colors.brandGreen,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "Protected by Firebase Authentication & per-user Firestore access rules.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.mutedText
                )
            }
        }

        if (errorMsg != null) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = errorMsg!!,
                style = MaterialTheme.typography.bodySmall,
                color = colors.error
            )
        }

        Spacer(modifier = Modifier.height(20.dp))
        GoogleSignInButton(
            label = "Continue with Google",
            onBeforeLaunch = {
                errorMsg = null
                onPrepareSignIn()
            },
            onSuccess = onSignedIn,
            onError = { errorMsg = it },
            testTag = "signin_google_button"
        )

        Spacer(modifier = Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Setting up a new farm?",
                style = MaterialTheme.typography.bodySmall,
                color = colors.mutedText
            )
            TextButton(
                onClick = onGoToSignUp,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                modifier = Modifier.testTag("go_to_signup_button")
            ) {
                Text(
                    text = "Configure farm workspace",
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.brandGreen
                )
            }
        }
    }
}

@Composable
private fun CreateAccountCard(
    defaultFarmName: String,
    defaultCurrency: String,
    onPrepareFarmSetup: (farmName: String, currency: String) -> Unit,
    onSignedIn: () -> Unit,
    onGoToSignIn: () -> Unit
) {
    val colors = AgrivaTheme.colors
    var farmName by remember { mutableStateOf(defaultFarmName) }
    var currency by remember { mutableStateOf(defaultCurrency) }
    var currencyExpanded by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val currencies = listOf("XAF" to "XAF (FCFA)", "USD" to "USD ($)", "EUR" to "EUR (€)")

    AgrivaCard(
        cornerRadius = 16.dp,
        contentPadding = PaddingValues(24.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = "Create your farm account",
            style = MaterialTheme.typography.headlineMedium,
            color = colors.primaryText
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Set your farm name and currency, then continue with Google.",
            style = MaterialTheme.typography.bodySmall,
            color = colors.mutedText
        )
        Spacer(modifier = Modifier.height(16.dp))

        AgrivaInputField(
            label = "Farm name",
            value = farmName,
            onValueChange = { farmName = it; errorMsg = null },
            placeholder = "e.g. Mfou Integrated Farm",
            leadingIcon = Icons.Filled.Eco,
            testTag = "signup_farmname_input"
        )
        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Currency",
            style = MaterialTheme.typography.labelLarge,
            color = colors.primaryText
        )
        Spacer(modifier = Modifier.height(6.dp))
        Box {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { currencyExpanded = true }
                    .testTag("signup_currency_selector"),
                shape = RoundedCornerShape(8.dp),
                color = colors.cardBg,
                border = BorderStroke(1.dp, colors.hairlineBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = currencies.firstOrNull { it.first == currency }?.second ?: currency,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.primaryText
                    )
                    Icon(
                        imageVector = Icons.Filled.ArrowDropDown,
                        contentDescription = "Select currency",
                        tint = colors.mutedText
                    )
                }
            }
            DropdownMenu(
                expanded = currencyExpanded,
                onDismissRequest = { currencyExpanded = false }
            ) {
                currencies.forEach { (code, label) ->
                    DropdownMenuItem(
                        text = { Text(label, style = MaterialTheme.typography.bodyMedium) },
                        onClick = {
                            currency = code
                            currencyExpanded = false
                        }
                    )
                }
            }
        }

        if (errorMsg != null) {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = errorMsg!!,
                style = MaterialTheme.typography.bodySmall,
                color = colors.error
            )
        }

        Spacer(modifier = Modifier.height(18.dp))
        GoogleSignInButton(
            label = "Create Workspace with Google",
            onBeforeLaunch = {
                errorMsg = null
                onPrepareFarmSetup(
                    farmName.trim().ifBlank { "Mfou Integrated Farm" },
                    currency
                )
            },
            onSuccess = onSignedIn,
            onError = { errorMsg = it },
            testTag = "signup_google_button"
        )

        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Already have a workspace?",
                style = MaterialTheme.typography.bodySmall,
                color = colors.mutedText
            )
            TextButton(
                onClick = onGoToSignIn,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                modifier = Modifier.testTag("go_to_signin_button")
            ) {
                Text(
                    text = "Sign in",
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.brandGreen
                )
            }
        }
    }
}
