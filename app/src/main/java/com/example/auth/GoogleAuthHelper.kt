package com.example.auth

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.example.R
import com.example.ui.theme.AgrivaTheme
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

fun FirebaseAuth.authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
    val listener = FirebaseAuth.AuthStateListener { auth ->
        trySend(auth.currentUser)
    }
    addAuthStateListener(listener)
    awaitClose { removeAuthStateListener(listener) }
}

suspend fun attemptAutoSignIn(
    context: Context,
    onError: (String) -> Unit = {}
) {
    if (Firebase.auth.currentUser != null) return
    val activityContext = context.findActivity() ?: context
    val credentialManager = CredentialManager.create(activityContext)
    val googleIdOption = GetGoogleIdOption.Builder()
        .setFilterByAuthorizedAccounts(true)
        .setServerClientId(context.getString(R.string.default_web_client_id))
        .setAutoSelectEnabled(true)
        .build()

    val request = GetCredentialRequest.Builder()
        .addCredentialOption(googleIdOption)
        .build()

    try {
        val result = credentialManager.getCredential(activityContext, request)
        val credential = result.credential
        if (credential is CustomCredential &&
            credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
        ) {
            val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
            val firebaseCredential = GoogleAuthProvider.getCredential(googleIdTokenCredential.idToken, null)
            Firebase.auth.signInWithCredential(firebaseCredential).await()
        }
    } catch (_: NoCredentialException) {
        // First-time user; wait for explicit Sign-In button click
    } catch (e: GetCredentialCancellationException) {
        Log.w("Auth", "Auto sign-in cancelled by user", e)
    } catch (e: GoogleIdTokenParsingException) {
        Log.e("Auth", "Invalid Google ID token during auto sign-in", e)
        onError("Could not validate Google credentials. Please sign in manually.")
    } catch (e: GetCredentialException) {
        Log.w("Auth", "Auto sign-in skipped: ${e.type}", e)
    } catch (e: Exception) {
        Log.e("Auth", "Unexpected error during auto sign-in", e)
    }
}

suspend fun launchGoogleSignIn(
    context: Context,
    onSuccess: () -> Unit,
    onError: (String) -> Unit
) {
    val activityContext = context.findActivity() ?: context
    val credentialManager = CredentialManager.create(activityContext)
    val signInWithGoogleOption = GetSignInWithGoogleOption.Builder(
        serverClientId = context.getString(R.string.default_web_client_id)
    ).build()

    val request = GetCredentialRequest.Builder()
        .addCredentialOption(signInWithGoogleOption)
        .build()

    try {
        val result = credentialManager.getCredential(activityContext, request)
        val credential = result.credential
        if (credential is CustomCredential &&
            credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
        ) {
            val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
            val firebaseCredential = GoogleAuthProvider.getCredential(googleIdTokenCredential.idToken, null)
            Firebase.auth.signInWithCredential(firebaseCredential).await()
            onSuccess()
        } else {
            onError("Unexpected credential type received. Please try again.")
        }
    } catch (e: GetCredentialCancellationException) {
        Log.w("Auth", "Sign-in cancelled by user", e)
    } catch (e: NoCredentialException) {
        Log.w("Auth", "No Google account available on device", e)
        onError("No Google account found on this device. Add a Google account in device settings and retry.")
    } catch (e: GoogleIdTokenParsingException) {
        Log.e("Auth", "Invalid Google ID token", e)
        onError("Invalid Google ID token returned. Please try again.")
    } catch (e: GetCredentialException) {
        Log.e("Auth", "Credential Manager failed: ${e.type}", e)
        onError(e.errorMessage?.toString() ?: "Google Sign-In could not be completed.")
    } catch (e: Exception) {
        Log.e("Auth", "Firebase sign-in failed", e)
        onError(e.localizedMessage ?: "Sign-in failed. Please check your connection and retry.")
    }
}

fun signOut(
    context: Context,
    scope: CoroutineScope,
    onComplete: () -> Unit
) {
    scope.launch {
        try {
            withContext(NonCancellable) {
                CredentialManager.create(context).clearCredentialState(ClearCredentialStateRequest())
            }
        } catch (e: Exception) {
            Log.w("Auth", "Failed to clear credential state cleanly", e)
        } finally {
            Firebase.auth.signOut()
            onComplete()
        }
    }
}

@Composable
fun GoogleSignInButton(
    label: String = "Continue with Google",
    onBeforeLaunch: () -> Unit = {},
    onSuccess: () -> Unit,
    onError: (String) -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = "google_signin_button"
) {
    val colors = AgrivaTheme.colors
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isLoading by remember { mutableStateOf(false) }

    OutlinedButton(
        onClick = {
            if (!isLoading) {
                onBeforeLaunch()
                isLoading = true
                scope.launch {
                    try {
                        launchGoogleSignIn(
                            context = context,
                            onSuccess = onSuccess,
                            onError = onError
                        )
                    } finally {
                        isLoading = false
                    }
                }
            }
        },
        enabled = !isLoading,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, colors.hairlineBorder),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = colors.cardBg,
            contentColor = colors.primaryText
        ),
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .testTag(testTag)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp,
                    color = colors.brandGreen
                )
            } else {
                Icon(
                    imageVector = Icons.Filled.AccountCircle,
                    contentDescription = null,
                    tint = colors.brandGreen,
                    modifier = Modifier.size(20.dp)
                )
            }
            Text(
                text = if (isLoading) "Signing in..." else label,
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}
