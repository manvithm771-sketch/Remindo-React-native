package com.pixel.callreminderprototype.data.local.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.pixel.callreminderprototype.domain.model.InstallIdentityInfo
import com.pixel.callreminderprototype.domain.model.WeatherSettings
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

private val Context.remindoPreferencesDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "remindo_preferences"
)

@Singleton
class RemindoPreferencesDataStore @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private object Keys {
        val WEATHER_CITY = stringPreferencesKey("weather_city")
        val WEATHER_LANGUAGE = stringPreferencesKey("weather_language")
        val WEATHER_ENABLED = booleanPreferencesKey("weather_enabled")
        val PROFILE_IMAGE_PATH = stringPreferencesKey("profile_image_path")
        val INSTALL_ID = stringPreferencesKey("install_id")
        val FIRST_INSTALLED_AT = longPreferencesKey("first_installed_at")
        val LEGACY_MIGRATED = booleanPreferencesKey("legacy_data_migrated_v1")
    }

    val weatherSettingsFlow: Flow<WeatherSettings> = context.remindoPreferencesDataStore.data.map { prefs ->
        WeatherSettings(
            city = prefs[Keys.WEATHER_CITY] ?: "",
            language = prefs[Keys.WEATHER_LANGUAGE] ?: "en",
            enabled = prefs[Keys.WEATHER_ENABLED] ?: false
        )
    }

    val profileImagePathFlow: Flow<String?> = context.remindoPreferencesDataStore.data.map { prefs ->
        prefs[Keys.PROFILE_IMAGE_PATH]?.takeIf { it.isNotBlank() }
    }

    suspend fun getWeatherSettings(): WeatherSettings = weatherSettingsFlow.first()

    suspend fun saveWeatherSettings(settings: WeatherSettings) {
        context.remindoPreferencesDataStore.edit { prefs ->
            prefs[Keys.WEATHER_CITY] = settings.city
            prefs[Keys.WEATHER_LANGUAGE] = settings.language
            prefs[Keys.WEATHER_ENABLED] = settings.enabled
        }
    }

    suspend fun saveProfileImagePath(path: String?) {
        context.remindoPreferencesDataStore.edit { prefs ->
            if (path.isNullOrBlank()) {
                prefs.remove(Keys.PROFILE_IMAGE_PATH)
            } else {
                prefs[Keys.PROFILE_IMAGE_PATH] = path
            }
        }
    }

    suspend fun getOrCreateInstallIdentity(appVersion: String): InstallIdentityInfo {
        val prefs = context.remindoPreferencesDataStore.data.first()
        val existingId = prefs[Keys.INSTALL_ID]
        val existingTime = prefs[Keys.FIRST_INSTALLED_AT]
        if (!existingId.isNullOrBlank() && existingTime != null && existingTime > 0L) {
            return InstallIdentityInfo(
                installationId = existingId,
                firstInstalledAt = existingTime,
                appVersion = appVersion
            )
        }
        val newId = UUID.randomUUID().toString()
        val now = System.currentTimeMillis()
        context.remindoPreferencesDataStore.edit { mutable ->
            mutable[Keys.INSTALL_ID] = newId
            mutable[Keys.FIRST_INSTALLED_AT] = now
        }
        return InstallIdentityInfo(
            installationId = newId,
            firstInstalledAt = now,
            appVersion = appVersion
        )
    }

    suspend fun isLegacyMigrated(): Boolean {
        return context.remindoPreferencesDataStore.data.first()[Keys.LEGACY_MIGRATED] == true
    }

    suspend fun markLegacyMigrated() {
        context.remindoPreferencesDataStore.edit { prefs ->
            prefs[Keys.LEGACY_MIGRATED] = true
        }
    }
}
