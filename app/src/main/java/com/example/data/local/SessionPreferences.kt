package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.agrivaDataStore by preferencesDataStore(name = "agriva_session")

data class UserSession(
    val isSignedIn: Boolean = false,
    val fullName: String = "Kenrique Anyere",
    val username: String = "kenrique",
    val email: String = "kenrique@agriva.farm",
    val farmName: String = "Mfou Integrated Farm",
    val currency: String = "XAF",
    val notifyHelpReady: Boolean = false
) {
    val firstName: String
        get() = fullName.trim().substringBefore(" ").ifBlank { "Kenrique" }

    val shortSignature: String
        get() {
            val parts = fullName.trim().split(" ").filter { it.isNotBlank() }
            return when {
                parts.size >= 2 -> "${parts[0]} ${parts[1].first()}."
                parts.size == 1 -> parts[0]
                else -> "Kenrique A."
            }
        }

    val initials: String
        get() {
            val parts = fullName.trim().split(" ").filter { it.isNotBlank() }
            return when {
                parts.size >= 2 -> "${parts[0].first().uppercaseChar()}${parts[1].first().uppercaseChar()}"
                parts.size == 1 -> parts[0].take(2).uppercase()
                else -> "KA"
            }
        }
}

class SessionPreferences(private val context: Context) {
    private object Keys {
        val IS_SIGNED_IN = booleanPreferencesKey("is_signed_in")
        val FULL_NAME = stringPreferencesKey("full_name")
        val USERNAME = stringPreferencesKey("username")
        val EMAIL = stringPreferencesKey("email")
        val FARM_NAME = stringPreferencesKey("farm_name")
        val CURRENCY = stringPreferencesKey("currency")
        val NOTIFY_HELP = booleanPreferencesKey("notify_help_ready")
    }

    val sessionFlow: Flow<UserSession> = context.agrivaDataStore.data.map { prefs ->
        UserSession(
            isSignedIn = prefs[Keys.IS_SIGNED_IN] ?: false,
            fullName = prefs[Keys.FULL_NAME] ?: "Kenrique Anyere",
            username = prefs[Keys.USERNAME] ?: "kenrique",
            email = prefs[Keys.EMAIL] ?: "kenrique@agriva.farm",
            farmName = prefs[Keys.FARM_NAME] ?: "Mfou Integrated Farm",
            currency = prefs[Keys.CURRENCY] ?: "XAF",
            notifyHelpReady = prefs[Keys.NOTIFY_HELP] ?: false
        )
    }

    suspend fun signIn(identifier: String) {
        context.agrivaDataStore.edit { prefs ->
            prefs[Keys.IS_SIGNED_IN] = true
            if (identifier.contains("@")) {
                prefs[Keys.EMAIL] = identifier.trim()
            } else if (identifier.isNotBlank()) {
                prefs[Keys.USERNAME] = identifier.trim()
            }
        }
    }

    suspend fun createAccount(
        fullName: String,
        username: String,
        email: String,
        farmName: String,
        currency: String
    ) {
        context.agrivaDataStore.edit { prefs ->
            prefs[Keys.IS_SIGNED_IN] = true
            prefs[Keys.FULL_NAME] = fullName.trim().ifBlank { "Kenrique Anyere" }
            prefs[Keys.USERNAME] = username.trim().ifBlank { "kenrique" }
            prefs[Keys.EMAIL] = email.trim().ifBlank { "kenrique@agriva.farm" }
            prefs[Keys.FARM_NAME] = farmName.trim().ifBlank { "Mfou Integrated Farm" }
            prefs[Keys.CURRENCY] = currency.trim().ifBlank { "XAF" }
        }
    }

    suspend fun signOut() {
        context.agrivaDataStore.edit { prefs ->
            prefs[Keys.IS_SIGNED_IN] = false
        }
    }

    suspend fun markHelpNotifyRequested() {
        context.agrivaDataStore.edit { prefs ->
            prefs[Keys.NOTIFY_HELP] = true
        }
    }
}
