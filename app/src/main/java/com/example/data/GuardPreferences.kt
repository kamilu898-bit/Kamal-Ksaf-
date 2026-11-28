package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AppLanguage
import com.example.model.LocalLocationSnapshot
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.guardDataStore: DataStore<Preferences> by preferencesDataStore(name = "ksaf_guard_prefs")

data class CachedGuardPrefs(
    val language: AppLanguage = AppLanguage.EN,
    val lastLocation: LocalLocationSnapshot? = null,
    val ownerEmail: String = "",
    val consentEnabled: Boolean = false,
    val lostModeActive: Boolean = false
)

class GuardPreferences(private val context: Context) {

    private object Keys {
        val LANGUAGE = stringPreferencesKey("app_language")
        val LAST_LAT = doublePreferencesKey("last_lat")
        val LAST_LNG = doublePreferencesKey("last_lng")
        val LAST_ACC = doublePreferencesKey("last_acc")
        val LAST_TIME = longPreferencesKey("last_time")
        val OWNER_EMAIL = stringPreferencesKey("owner_email")
        val CONSENT_ENABLED = booleanPreferencesKey("consent_enabled")
        val LOST_MODE_ACTIVE = booleanPreferencesKey("lost_mode_active")
    }

    val prefsFlow: Flow<CachedGuardPrefs> = context.guardDataStore.data.map { prefs ->
        val lang = when (prefs[Keys.LANGUAGE]) {
            AppLanguage.HA.code -> AppLanguage.HA
            else -> AppLanguage.EN
        }
        val lat = prefs[Keys.LAST_LAT]
        val lng = prefs[Keys.LAST_LNG]
        val acc = prefs[Keys.LAST_ACC]
        val time = prefs[Keys.LAST_TIME]
        val snapshot = if (lat != null && lng != null && acc != null && time != null) {
            LocalLocationSnapshot(lat, lng, acc, time)
        } else null

        CachedGuardPrefs(
            language = lang,
            lastLocation = snapshot,
            ownerEmail = prefs[Keys.OWNER_EMAIL] ?: "",
            consentEnabled = prefs[Keys.CONSENT_ENABLED] ?: false,
            lostModeActive = prefs[Keys.LOST_MODE_ACTIVE] ?: false
        )
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.guardDataStore.edit { it[Keys.LANGUAGE] = language.code }
    }

    suspend fun saveLastKnownLocation(snapshot: LocalLocationSnapshot) {
        context.guardDataStore.edit { prefs ->
            prefs[Keys.LAST_LAT] = snapshot.latitude
            prefs[Keys.LAST_LNG] = snapshot.longitude
            prefs[Keys.LAST_ACC] = snapshot.accuracyMeters
            prefs[Keys.LAST_TIME] = snapshot.updatedAtMillis
        }
    }

    suspend fun saveOwnerSettings(ownerEmail: String, consentEnabled: Boolean) {
        context.guardDataStore.edit { prefs ->
            prefs[Keys.OWNER_EMAIL] = ownerEmail
            prefs[Keys.CONSENT_ENABLED] = consentEnabled
        }
    }

    suspend fun saveLostMode(active: Boolean) {
        context.guardDataStore.edit { it[Keys.LOST_MODE_ACTIVE] = active }
    }
}
