package io.xavatarlabs.atlaskeys.settings

import android.content.Context
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import androidx.datastore.preferences.core.edit
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import io.xavatarlabs.atlaskeys.app.theme.Theme


private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "CONFIG")

class Config(private val context: Context) {
    private companion object {
        val THEME = stringPreferencesKey("theme")
        val ONBOARDED = booleanPreferencesKey("onboarded")
    }

    val onboarded: Flow<Boolean> = context.dataStore.data.map { config -> config[ONBOARDED] ?: false }

    val theme: Flow<Theme> = context.dataStore.data.map { config ->
        config[THEME]
            ?.let { name -> Theme.entries.find { it.name == name } }
            ?: Theme.ATLAS
    }

    suspend fun setTheme(theme: Theme) {
        context.dataStore.edit { config ->
            config[THEME] = theme.name
        }
    }

    suspend fun completeOnboarding() {
        context.dataStore.edit { config ->
            config[ONBOARDED] = true
        }
    }
}
