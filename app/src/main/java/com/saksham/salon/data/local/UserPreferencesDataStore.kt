package com.saksham.salon.data.local

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

data class GuestPreferences(
    val savedName: String = "",
    val savedEmail: String = "",
    val savedPhone: String = "",
    val notificationsEnabled: Boolean = true,
    val lastHealthCheckMillis: Long = 0L
)

@Singleton
class UserPreferencesDataStore @Inject constructor(
    private val dataStore: DataStore<Preferences>
) {
    private object Keys {
        val SAVED_NAME = stringPreferencesKey("saved_name")
        val SAVED_EMAIL = stringPreferencesKey("saved_email")
        val SAVED_PHONE = stringPreferencesKey("saved_phone")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val LAST_HEALTH_CHECK = longPreferencesKey("last_health_check")
    }

    val preferences: Flow<GuestPreferences> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(androidx.datastore.preferences.core.emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs ->
            GuestPreferences(
                savedName = prefs[Keys.SAVED_NAME].orEmpty(),
                savedEmail = prefs[Keys.SAVED_EMAIL].orEmpty(),
                savedPhone = prefs[Keys.SAVED_PHONE].orEmpty(),
                notificationsEnabled = prefs[Keys.NOTIFICATIONS_ENABLED] ?: true,
                lastHealthCheckMillis = prefs[Keys.LAST_HEALTH_CHECK] ?: 0L
            )
        }

    suspend fun saveGuestProfile(name: String, email: String, phone: String? = null) {
        dataStore.edit { prefs ->
            prefs[Keys.SAVED_NAME] = name.trim()
            prefs[Keys.SAVED_EMAIL] = email.trim()
            if (!phone.isNullOrBlank()) {
                prefs[Keys.SAVED_PHONE] = phone.trim()
            }
        }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        dataStore.edit { prefs ->
            prefs[Keys.NOTIFICATIONS_ENABLED] = enabled
        }
    }

    suspend fun recordHealthCheck(timestampMillis: Long) {
        dataStore.edit { prefs ->
            prefs[Keys.LAST_HEALTH_CHECK] = timestampMillis
        }
    }
}
