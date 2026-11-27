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
import androidx.compose.material.icons.filled.AlternateEmail
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Blender
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mail
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.ui.components.AgrivaCard
import com.example.ui.components.AgrivaEmblemBadge
import com.example.ui.components.AgrivaInputField
import com.example.ui.theme.AgrivaTheme

enum class AuthMode {
    SIGN_IN,
    SIGN_UP,
    FORGOT_PASSWORD,
    RESET_PASSWORD
}

@Composable
fun AuthScreen(
    initialMode: AuthMode,
    defaultEmail: String,
    defaultFarmName: String,
    onSignInSubmit: (identifier: String) -> Unit,
    onCreateAccountSubmit: (
        fullName: String,
        username: String,
        email: String,
        farmName: String,
        currency: String
    ) -> Unit,
    onBackToSplash: () -> Unit
) {
    val colors = AgrivaTheme.colors
    var mode by remember(initialMode) { mutableStateOf(initialMode) }

    BackHandler(enabled = mode != initialMode) {
        mode = AuthMode.SIGN_IN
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
                        defaultEmail = defaultEmail,
                        defaultFarmName = defaultFarmName,
                        onModeChange = { mode = it },
                        onSignInSubmit = onSignInSubmit,
                        onCreateAccountSubmit = onCreateAccountSubmit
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
                    defaultEmail = defaultEmail,
                    defaultFarmName = defaultFarmName,
                    onModeChange = { mode = it },
                    onSignInSubmit = onSignInSubmit,
                    onCreateAccountSubmit = onCreateAccountSubmit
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
                text = "Money, crops, fish, poultry, feed and your team — together in one workspace.",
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
            text = "Agriva Farm Workspace · XAF",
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
    defaultEmail: String,
    defaultFarmName: String,
    onModeChange: (AuthMode) -> Unit,
    onSignInSubmit: (String) -> Unit,
    onCreateAccountSubmit: (String, String, String, String, String) -> Unit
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
                defaultIdentifier = defaultEmail,
                onSignIn = onSignInSubmit,
                onForgot = { onModeChange(AuthMode.FORGOT_PASSWORD) },
                onGoToSignUp = { onModeChange(AuthMode.SIGN_UP) }
            )
            AuthMode.SIGN_UP -> CreateAccountCard(
                defaultFarmName = defaultFarmName,
                onCreateAccount = onCreateAccountSubmit,
                onGoToSignIn = { onModeChange(AuthMode.SIGN_IN) }
            )
            AuthMode.FORGOT_PASSWORD -> ForgotPasswordCard(
                defaultEmail = defaultEmail,
                onSendReset = { onModeChange(AuthMode.RESET_PASSWORD) },
                onBackToSignIn = { onModeChange(AuthMode.SIGN_IN) }
            )
            AuthMode.RESET_PASSWORD -> ResetPasswordCard(
                onResetDone = { onModeChange(AuthMode.SIGN_IN) },
                onRequestAgain = { onModeChange(AuthMode.FORGOT_PASSWORD) }
            )
        }
    }
}

@Composable
private fun SignInCard(
    defaultIdentifier: String,
    onSignIn: (String) -> Unit,
    onForgot: () -> Unit,
    onGoToSignUp: () -> Unit
) {
    val colors = AgrivaTheme.colors
    var identifier by remember { mutableStateOf(defaultIdentifier) }
    var password by remember { mutableStateOf("agriva-farm-pass") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AgrivaCard(
        cornerRadius = 16.dp,
        contentPadding = androidx.compose.foundation.layout.PaddingValues(24.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = "Welcome back",
            style = MaterialTheme.typography.headlineMedium,
            color = colors.primaryText
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Sign in to manage your farm.",
            style = MaterialTheme.typography.bodySmall,
            color = colors.mutedText
        )
        Spacer(modifier = Modifier.height(20.dp))

        AgrivaInputField(
            label = "Email or username",
            value = identifier,
            onValueChange = { identifier = it; errorMsg = null },
            placeholder = "you@farm.com or username",
            leadingIcon = Icons.Filled.Mail,
            keyboardType = KeyboardType.Email,
            testTag = "signin_identifier_input"
        )
        Spacer(modifier = Modifier.height(16.dp))

        AgrivaInputField(
            label = "Password",
            value = password,
            onValueChange = { password = it; errorMsg = null },
            placeholder = "Enter your password",
            leadingIcon = Icons.Filled.Lock,
            isPassword = true,
            testTag = "signin_password_input",
            trailingHeaderContent = {
                TextButton(
                    onClick = onForgot,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                    modifier = Modifier.testTag("forgot_password_button")
                ) {
                    Text(
                        text = "Forgot password?",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                        color = colors.brandGreen
                    )
                }
            }
        )

        if (errorMsg != null) {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = errorMsg!!,
                style = MaterialTheme.typography.bodySmall,
                color = colors.error
            )
        }

        Spacer(modifier = Modifier.height(20.dp))
        Button(
            onClick = {
                if (identifier.isBlank() || password.isBlank()) {
                    errorMsg = "Enter your email/username and password."
                } else {
                    onSignIn(identifier.trim())
                }
            },
            shape = RoundedCornerShape(10.dp),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = colors.brandGreen,
                contentColor = Color.White
            ),
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 48.dp)
                .testTag("signin_submit_button")
        ) {
            Text(text = "Sign in", style = MaterialTheme.typography.labelLarge)
        }

        Spacer(modifier = Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "New to Agriva?",
                style = MaterialTheme.typography.bodySmall,
                color = colors.mutedText
            )
            TextButton(
                onClick = onGoToSignUp,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                modifier = Modifier.testTag("go_to_signup_button")
            ) {
                Text(
                    text = "Create a farm account",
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
    onCreateAccount: (String, String, String, String, String) -> Unit,
    onGoToSignIn: () -> Unit
) {
    val colors = AgrivaTheme.colors
    var fullName by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var farmName by remember { mutableStateOf(defaultFarmName) }
    var password by remember { mutableStateOf("") }
    var currency by remember { mutableStateOf("XAF") }
    var currencyExpanded by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val currencies = listOf("XAF" to "XAF (FCFA)", "USD" to "USD ($)", "EUR" to "EUR (€)")

    AgrivaCard(
        cornerRadius = 16.dp,
        contentPadding = androidx.compose.foundation.layout.PaddingValues(24.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = "Create your farm account",
            style = MaterialTheme.typography.headlineMedium,
            color = colors.primaryText
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "You will be the master user and can invite your team later.",
            style = MaterialTheme.typography.bodySmall,
            color = colors.mutedText
        )
        Spacer(modifier = Modifier.height(16.dp))

        AgrivaInputField(
            label = "Full name",
            value = fullName,
            onValueChange = { fullName = it; errorMsg = null },
            placeholder = "Your name",
            leadingIcon = Icons.Filled.Person,
            testTag = "signup_fullname_input"
        )
        Spacer(modifier = Modifier.height(12.dp))

        AgrivaInputField(
            label = "Username",
            value = username,
            onValueChange = { username = it; errorMsg = null },
            placeholder = "Letters, numbers, . _ -",
            leadingIcon = Icons.Filled.AlternateEmail,
            testTag = "signup_username_input"
        )
        Spacer(modifier = Modifier.height(12.dp))

        AgrivaInputField(
            label = "Email",
            value = email,
            onValueChange = { email = it; errorMsg = null },
            placeholder = "you@farm.com",
            leadingIcon = Icons.Filled.Mail,
            keyboardType = KeyboardType.Email,
            testTag = "signup_email_input"
        )
        Spacer(modifier = Modifier.height(12.dp))

        AgrivaInputField(
            label = "Farm name",
            value = farmName,
            onValueChange = { farmName = it; errorMsg = null },
            placeholder = "e.g. Mfou Integrated Farm",
            leadingIcon = Icons.Filled.Eco,
            testTag = "signup_farmname_input"
        )
        Spacer(modifier = Modifier.height(12.dp))

        AgrivaInputField(
            label = "Password",
            value = password,
            onValueChange = { password = it; errorMsg = null },
            placeholder = "At least 12 characters",
            leadingIcon = Icons.Filled.Lock,
            isPassword = true,
            testTag = "signup_password_input"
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
        Button(
            onClick = {
                if (fullName.isBlank() || email.isBlank() || farmName.isBlank()) {
                    errorMsg = "Please complete your name, email and farm name."
                } else {
                    val derivedUser = username.ifBlank { fullName.lowercase().replace(" ", ".") }
                    onCreateAccount(fullName, derivedUser, email, farmName, currency)
                }
            },
            shape = RoundedCornerShape(10.dp),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = colors.brandGreen,
                contentColor = Color.White
            ),
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 48.dp)
                .testTag("signup_submit_button")
        ) {
            Text(text = "Create Farm Account", style = MaterialTheme.typography.labelLarge)
        }

        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Already have an account?",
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

@Composable
private fun ForgotPasswordCard(
    defaultEmail: String,
    onSendReset: () -> Unit,
    onBackToSignIn: () -> Unit
) {
    val colors = AgrivaTheme.colors
    var email by remember { mutableStateOf(defaultEmail) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AgrivaCard(
        cornerRadius = 16.dp,
        contentPadding = androidx.compose.foundation.layout.PaddingValues(24.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = "Forgot your password?",
            style = MaterialTheme.typography.headlineMedium,
            color = colors.primaryText
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Enter your email and we will send you a reset link.",
            style = MaterialTheme.typography.bodySmall,
            color = colors.mutedText
        )
        Spacer(modifier = Modifier.height(18.dp))

        AgrivaInputField(
            label = "Email",
            value = email,
            onValueChange = { email = it; errorMsg = null },
            placeholder = "you@farm.com",
            leadingIcon = Icons.Filled.Mail,
            keyboardType = KeyboardType.Email,
            testTag = "forgot_email_input"
        )
        if (errorMsg != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = errorMsg!!, style = MaterialTheme.typography.bodySmall, color = colors.error)
        }
        Spacer(modifier = Modifier.height(18.dp))

        Button(
            onClick = {
                if (email.isBlank()) {
                    errorMsg = "Enter your account email."
                } else {
                    onSendReset()
                }
            },
            shape = RoundedCornerShape(10.dp),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = colors.brandGreen, contentColor = Color.White),
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 48.dp)
                .testTag("forgot_submit_button")
        ) {
            Text(text = "Send reset link", style = MaterialTheme.typography.labelLarge)
        }

        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = "Remembered it?", style = MaterialTheme.typography.bodySmall, color = colors.mutedText)
            TextButton(
                onClick = onBackToSignIn,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                modifier = Modifier.testTag("forgot_back_signin")
            ) {
                Text(
                    text = "Back to sign in",
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.brandGreen
                )
            }
        }
    }
}

@Composable
private fun ResetPasswordCard(
    onResetDone: () -> Unit,
    onRequestAgain: () -> Unit
) {
    val colors = AgrivaTheme.colors
    var pwd1 by remember { mutableStateOf("") }
    var pwd2 by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AgrivaCard(
        cornerRadius = 16.dp,
        contentPadding = androidx.compose.foundation.layout.PaddingValues(24.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = "Set a new password",
            style = MaterialTheme.typography.headlineMedium,
            color = colors.primaryText
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Choose a new password for your account.",
            style = MaterialTheme.typography.bodySmall,
            color = colors.mutedText
        )
        Spacer(modifier = Modifier.height(16.dp))

        AgrivaInputField(
            label = "New password",
            value = pwd1,
            onValueChange = { pwd1 = it; errorMsg = null },
            placeholder = "At least 12 characters",
            leadingIcon = Icons.Filled.Lock,
            isPassword = true,
            testTag = "reset_pwd1_input"
        )
        Spacer(modifier = Modifier.height(12.dp))
        AgrivaInputField(
            label = "Confirm password",
            value = pwd2,
            onValueChange = { pwd2 = it; errorMsg = null },
            placeholder = "Repeat the new password",
            leadingIcon = Icons.Filled.Lock,
            isPassword = true,
            testTag = "reset_pwd2_input"
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = "Use at least 12 characters. The reset link expires after a short time.",
            style = MaterialTheme.typography.bodySmall,
            color = colors.mutedText
        )
        if (errorMsg != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = errorMsg!!, style = MaterialTheme.typography.bodySmall, color = colors.error)
        }
        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                when {
                    pwd1.length < 6 -> errorMsg = "Password is too short."
                    pwd1 != pwd2 -> errorMsg = "Passwords do not match."
                    else -> onResetDone()
                }
            },
            shape = RoundedCornerShape(10.dp),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = colors.brandGreen, contentColor = Color.White),
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 48.dp)
                .testTag("reset_submit_button")
        ) {
            Text(text = "Reset password", style = MaterialTheme.typography.labelLarge)
        }

        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = "Need a new link?", style = MaterialTheme.typography.bodySmall, color = colors.mutedText)
            TextButton(
                onClick = onRequestAgain,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                modifier = Modifier.testTag("reset_request_again")
            ) {
                Text(
                    text = "Request again",
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.brandGreen
                )
            }
        }
    }
}
