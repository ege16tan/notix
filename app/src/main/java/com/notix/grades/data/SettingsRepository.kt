package com.notix.grades.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.notixSettings by preferencesDataStore(name = "notix_settings")

class SettingsRepository(private val context: Context) {
    private val showPointsKey = booleanPreferencesKey("show_points")

    val showPoints: Flow<Boolean> = context.notixSettings.data.map { preferences ->
        preferences[showPointsKey] ?: true
    }

    suspend fun setShowPoints(value: Boolean) {
        context.notixSettings.edit { preferences -> preferences[showPointsKey] = value }
    }
}
