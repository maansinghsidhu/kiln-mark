package com.northfield.kilnmark.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

private val Context.kilnMarkDataStore: DataStore<Preferences> by preferencesDataStore(name = "kilnmark_prefs")

data class UserPreferencesState(
    val useDynamicColor: Boolean = false,
    val debugProPreview: Boolean = false,
    val selectedOfficeId: String = "london",
    val selectedYear: Int = 1887,
    val selectedMode: String = "SILVER_ASSAY",
    val cloudSyncEnabled: Boolean = false,
    val lastSyncMillis: Long = 0L,
    val defaultPlatformName: String = "EBAY",
)

class KilnMarkPreferences(private val context: Context) {
    private object Keys {
        val useDynamicColor = booleanPreferencesKey("use_dynamic_color")
        val debugProPreview = booleanPreferencesKey("debug_pro_preview")
        val selectedOfficeId = stringPreferencesKey("selected_office_id")
        val selectedYear = intPreferencesKey("selected_year")
        val selectedMode = stringPreferencesKey("selected_mode")
        val cloudSyncEnabled = booleanPreferencesKey("cloud_sync_enabled")
        val lastSyncMillis = longPreferencesKey("last_sync_millis")
        val defaultPlatformName = stringPreferencesKey("default_platform_name")
    }

    val preferencesFlow: Flow<UserPreferencesState> = context.kilnMarkDataStore.data
        .map { prefs ->
            UserPreferencesState(
                useDynamicColor = prefs[Keys.useDynamicColor] ?: false,
                debugProPreview = prefs[Keys.debugProPreview] ?: false,
                selectedOfficeId = prefs[Keys.selectedOfficeId] ?: "london",
                selectedYear = prefs[Keys.selectedYear] ?: 1887,
                selectedMode = prefs[Keys.selectedMode] ?: "SILVER_ASSAY",
                cloudSyncEnabled = prefs[Keys.cloudSyncEnabled] ?: false,
                lastSyncMillis = prefs[Keys.lastSyncMillis] ?: 0L,
                defaultPlatformName = prefs[Keys.defaultPlatformName] ?: "EBAY",
            )
        }
        .flowOn(Dispatchers.IO)

    suspend fun snapshot(): UserPreferencesState = withContext(Dispatchers.IO) {
        preferencesFlow.first()
    }

    suspend fun setUseDynamicColor(enabled: Boolean) {
        withContext(Dispatchers.IO) {
            context.kilnMarkDataStore.edit { it[Keys.useDynamicColor] = enabled }
        }
    }

    suspend fun setDebugProPreview(enabled: Boolean) {
        withContext(Dispatchers.IO) {
            context.kilnMarkDataStore.edit { it[Keys.debugProPreview] = enabled }
        }
    }

    suspend fun saveAtlasCursor(officeId: String, year: Int, mode: String) {
        withContext(Dispatchers.IO) {
            context.kilnMarkDataStore.edit {
                it[Keys.selectedOfficeId] = officeId
                it[Keys.selectedYear] = year
                it[Keys.selectedMode] = mode
            }
        }
    }

    suspend fun setCloudSyncEnabled(enabled: Boolean) {
        withContext(Dispatchers.IO) {
            context.kilnMarkDataStore.edit { it[Keys.cloudSyncEnabled] = enabled }
        }
    }

    suspend fun updateLastSync(millis: Long) {
        withContext(Dispatchers.IO) {
            context.kilnMarkDataStore.edit { it[Keys.lastSyncMillis] = millis }
        }
    }

    suspend fun setDefaultPlatform(name: String) {
        withContext(Dispatchers.IO) {
            context.kilnMarkDataStore.edit { it[Keys.defaultPlatformName] = name }
        }
    }
}
