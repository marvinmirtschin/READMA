package com.example.manga.feature.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

// DataStore extension
private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

/**
 * Settings keys for the app preferences.
 */
object SettingsKeys {
    val SMART_DOWNLOAD_ENABLED = booleanPreferencesKey("smart_download_enabled")
    val SMART_DOWNLOAD_COUNT = intPreferencesKey("smart_download_count")
    val SMART_CLEAN_ENABLED = booleanPreferencesKey("smart_clean_enabled")
    val SMART_CLEAN_THRESHOLD = intPreferencesKey("smart_clean_threshold")
    val DOWNLOADS_WIFI_ONLY = booleanPreferencesKey("downloads_wifi_only")
    val COMPRESSION_ENABLED = booleanPreferencesKey("compression_enabled")
    val READING_MODE = stringPreferencesKey("reading_mode")
    val THEME_MODE = stringPreferencesKey("theme_mode")
}

/**
 * Data class representing app settings.
 */
data class AppSettings(
    val smartDownloadEnabled: Boolean = false,
    val smartDownloadCount: Int = 3,
    val smartCleanEnabled: Boolean = false,
    val smartCleanThreshold: Int = 5,
    val downloadsWifiOnly: Boolean = true,
    val compressionEnabled: Boolean = true,
    val readingMode: String = "vertical",
    val themeMode: String = "system"
)

/**
 * DataStore wrapper for managing app settings.
 */
@Singleton
class SettingsStore @Inject constructor(
    @ApplicationContext private val context: Context
) {
    
    private val dataStore = context.settingsDataStore
    
    /**
     * Flow of current app settings.
     */
    val settingsFlow: Flow<AppSettings> = dataStore.data.map { preferences ->
        AppSettings(
            smartDownloadEnabled = preferences[SettingsKeys.SMART_DOWNLOAD_ENABLED] ?: false,
            smartDownloadCount = preferences[SettingsKeys.SMART_DOWNLOAD_COUNT] ?: 3,
            smartCleanEnabled = preferences[SettingsKeys.SMART_CLEAN_ENABLED] ?: false,
            smartCleanThreshold = preferences[SettingsKeys.SMART_CLEAN_THRESHOLD] ?: 5,
            downloadsWifiOnly = preferences[SettingsKeys.DOWNLOADS_WIFI_ONLY] ?: true,
            compressionEnabled = preferences[SettingsKeys.COMPRESSION_ENABLED] ?: true,
            readingMode = preferences[SettingsKeys.READING_MODE] ?: "vertical",
            themeMode = preferences[SettingsKeys.THEME_MODE] ?: "system"
        )
    }
    
    /**
     * Updates smart download settings.
     */
    suspend fun updateSmartDownload(enabled: Boolean, count: Int) {
        dataStore.edit { preferences ->
            preferences[SettingsKeys.SMART_DOWNLOAD_ENABLED] = enabled
            preferences[SettingsKeys.SMART_DOWNLOAD_COUNT] = count
        }
    }
    
    /**
     * Updates smart cleaning settings.
     */
    suspend fun updateSmartClean(enabled: Boolean, threshold: Int) {
        dataStore.edit { preferences ->
            preferences[SettingsKeys.SMART_CLEAN_ENABLED] = enabled
            preferences[SettingsKeys.SMART_CLEAN_THRESHOLD] = threshold
        }
    }
    
    /**
     * Updates download settings.
     */
    suspend fun updateDownloadSettings(wifiOnly: Boolean, compressionEnabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[SettingsKeys.DOWNLOADS_WIFI_ONLY] = wifiOnly
            preferences[SettingsKeys.COMPRESSION_ENABLED] = compressionEnabled
        }
    }
    
    /**
     * Updates reading mode.
     */
    suspend fun updateReadingMode(mode: String) {
        dataStore.edit { preferences ->
            preferences[SettingsKeys.READING_MODE] = mode
        }
    }
    
    /**
     * Updates theme mode.
     */
    suspend fun updateThemeMode(mode: String) {
        dataStore.edit { preferences ->
            preferences[SettingsKeys.THEME_MODE] = mode
        }
    }
    
    /**
     * Resets all settings to defaults.
     */
    suspend fun resetSettings() {
        dataStore.edit { preferences ->
            preferences.clear()
        }
    }
}
