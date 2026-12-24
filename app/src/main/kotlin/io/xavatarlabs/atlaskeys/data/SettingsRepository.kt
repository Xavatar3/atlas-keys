package io.xavatarlabs.atlaskeys.data

// Android
import android.content.Context 


// Androidx
import androidx.datastore.preferences.preferencesDataStore 
import androidx.datastore.preferences.core.edit 
import androidx.datastore.preferences.core.emptyPreferences 
import androidx.datastore.preferences.core.intPreferencesKey 
import androidx.datastore.preferences.core.stringPreferencesKey 
import androidx.datastore.preferences.core.booleanPreferencesKey 

// Kotlinx
import kotlinx.coroutines.flow.map 
import kotlinx.coroutines.flow.Flow 
import kotlinx.coroutines.flow.catch 

// Java
import java.io.IOException 


private val Context.settingsDataStore by preferencesDataStore("settings")

private object Keys {
    val HEIGHT    = intPreferencesKey("height")
    val THEME     = stringPreferencesKey("theme")
    val SOUND     = booleanPreferencesKey("sound")
    val VIBRATION = booleanPreferencesKey("vibration")
    val ONBOARDED = booleanPreferencesKey("onboarded")
}

data class KeyboardSettings(
    val height: Int = 100,
    val theme: String = "ATLAS",
    val sound: Boolean = false,
    val vibration: Boolean = false,
    val onboarded: Boolean = false,
)

class SettingsRepository(context: Context) {
    private val dataStore = context.applicationContext.settingsDataStore
    
    val settings: Flow<KeyboardSettings> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            KeyboardSettings(
                sound     = preferences[Keys.SOUND] ?: false,
                theme     = preferences[Keys.THEME] ?: "ATLAS",
                height    = preferences[Keys.HEIGHT] ?: 100,
                vibration = preferences[Keys.VIBRATION] ?: false,
                onboarded = preferences[Keys.ONBOARDED] ?: false
            )
        }
    
    suspend fun setTheme(theme: String) {
        dataStore.edit { preferences ->
            preferences[Keys.THEME] = theme
        }
    }
    
    suspend fun setVibration(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[Keys.VIBRATION] = enabled
        }
    }
    
    suspend fun setSound(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[Keys.SOUND] = enabled
        }
    }
    
    suspend fun setHeight(height: Int) {
        dataStore.edit { preferences ->
            preferences[Keys.HEIGHT] = height
        }
    }
}
