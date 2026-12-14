package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "xeno_modzz_prefs")

data class PersistedSession(
    val licenseKey: String = "",
    val isActivated: Boolean = false,
    val isAdmin: Boolean = false,
    val userId: String = "CARLOS-MODZ-ZX6L-7D4E",
    val expiryDate: String = "14 Dec 2026 • 09:15 PM",
    val remainingTime: String = "23h 45m left",
    val selectedMode: String = "BR",
    val selectedServer: String = "IND",
    val selectedRounds: String = "Unlimited",
    val miniOverlayEnabled: Boolean = false,
    val tamperWarnings: Int = 0,
    val isPermanentlyBlocked: Boolean = false
)

class AppPreferences(private val context: Context) {

    private object Keys {
        val LICENSE_KEY = stringPreferencesKey("license_key")
        val IS_ACTIVATED = booleanPreferencesKey("is_activated")
        val IS_ADMIN = booleanPreferencesKey("is_admin")
        val USER_ID = stringPreferencesKey("user_id")
        val EXPIRY_DATE = stringPreferencesKey("expiry_date")
        val REMAINING_TIME = stringPreferencesKey("remaining_time")
        val SELECTED_MODE = stringPreferencesKey("selected_mode")
        val SELECTED_SERVER = stringPreferencesKey("selected_server")
        val SELECTED_ROUNDS = stringPreferencesKey("selected_rounds")
        val MINI_OVERLAY_ENABLED = booleanPreferencesKey("mini_overlay_enabled")
        val TAMPER_WARNINGS = intPreferencesKey("tamper_warnings")
        val IS_PERMANENTLY_BLOCKED = booleanPreferencesKey("is_permanently_blocked")
    }

    val sessionFlow: Flow<PersistedSession> = context.dataStore.data.map { prefs ->
        val rawMode = prefs[Keys.SELECTED_MODE] ?: "BR"
        val normalizedMode = if (rawMode.equals("CS", ignoreCase = true) || rawMode.contains("Clash", ignoreCase = true)) {
            "CS"
        } else {
            "BR"
        }
        PersistedSession(
            licenseKey = prefs[Keys.LICENSE_KEY] ?: "",
            isActivated = prefs[Keys.IS_ACTIVATED] ?: false,
            isAdmin = prefs[Keys.IS_ADMIN] ?: false,
            userId = prefs[Keys.USER_ID] ?: "CARLOS-MODZ-ZX6L-7D4E",
            expiryDate = prefs[Keys.EXPIRY_DATE] ?: "14 Dec 2026 • 09:15 PM",
            remainingTime = prefs[Keys.REMAINING_TIME] ?: "23h 45m left",
            selectedMode = normalizedMode,
            selectedServer = prefs[Keys.SELECTED_SERVER] ?: "IND",
            selectedRounds = prefs[Keys.SELECTED_ROUNDS] ?: "Unlimited",
            miniOverlayEnabled = prefs[Keys.MINI_OVERLAY_ENABLED] ?: false,
            tamperWarnings = prefs[Keys.TAMPER_WARNINGS] ?: 0,
            isPermanentlyBlocked = prefs[Keys.IS_PERMANENTLY_BLOCKED] ?: false
        )
    }

    suspend fun saveActivation(
        licenseKey: String,
        isAdmin: Boolean,
        userId: String,
        expiryDate: String,
        remainingTime: String,
        warnings: Int,
        blocked: Boolean
    ) {
        context.dataStore.edit { prefs ->
            prefs[Keys.LICENSE_KEY] = licenseKey
            prefs[Keys.IS_ACTIVATED] = !blocked
            prefs[Keys.IS_ADMIN] = isAdmin
            prefs[Keys.USER_ID] = userId
            prefs[Keys.EXPIRY_DATE] = expiryDate
            prefs[Keys.REMAINING_TIME] = remainingTime
            prefs[Keys.TAMPER_WARNINGS] = warnings
            prefs[Keys.IS_PERMANENTLY_BLOCKED] = blocked
        }
    }

    suspend fun recordTamperStrike(warnings: Int, blocked: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.TAMPER_WARNINGS] = warnings
            prefs[Keys.IS_PERMANENTLY_BLOCKED] = blocked
            if (blocked) {
                prefs[Keys.IS_ACTIVATED] = false
            }
        }
    }

    suspend fun clearActivation() {
        context.dataStore.edit { prefs ->
            prefs[Keys.IS_ACTIVATED] = false
            prefs[Keys.IS_ADMIN] = false
        }
    }

    suspend fun saveBotConfig(mode: String, server: String, rounds: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.SELECTED_MODE] = mode
            prefs[Keys.SELECTED_SERVER] = server
            prefs[Keys.SELECTED_ROUNDS] = rounds
        }
    }

    suspend fun setMiniOverlayEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.MINI_OVERLAY_ENABLED] = enabled
        }
    }
}
