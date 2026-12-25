package io.xavatarlabs.atlaskeys.data

// Android
import android.util.Log 
import android.content.Context 

// Androidx
import androidx.datastore.preferences.core.edit 
import androidx.datastore.preferences.core.emptyPreferences 
import androidx.datastore.preferences.core.intPreferencesKey 
import androidx.datastore.preferences.core.stringPreferencesKey 
import androidx.datastore.preferences.core.booleanPreferencesKey 
import androidx.datastore.preferences.preferencesDataStore 

// Kotlinx
import kotlinx.coroutines.flow.map 
import kotlinx.coroutines.flow.catch 
import kotlinx.coroutines.flow.stateIn 
import kotlinx.coroutines.flow.StateFlow 
import kotlinx.coroutines.flow.SharingStarted 
import kotlinx.coroutines.launch 
import kotlinx.coroutines.Dispatchers 
import kotlinx.coroutines.SupervisorJob 
import kotlinx.coroutines.CoroutineScope 
import kotlinx.coroutines.CoroutineExceptionHandler 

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

object SettingsRepository {
    private lateinit var context: Context
    private val exceptionHandler = CoroutineExceptionHandler { _, e -> Log.e("SettingsRepository", "Write failed", e) }
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO + exceptionHandler)
    private val DS get() = if (::context.isInitialized) context.settingsDataStore
    else error("SettingsRepository.init(context) must be called in Application.onCreate()")
    val settings: StateFlow<KeyboardSettings?> by lazy {
        DS.data.catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }
            .map { preferences ->
                KeyboardSettings(
                    sound     = preferences[Keys.SOUND] ?: false,
                    theme     = preferences[Keys.THEME] ?: "ATLAS",
                    height    = preferences[Keys.HEIGHT] ?: 100,
                    vibration = preferences[Keys.VIBRATION] ?: false,
                    onboarded = preferences[Keys.ONBOARDED] ?: false
                )
            }
            .stateIn(scope, SharingStarted.WhileSubscribed(5_000), initialValue = null)
    }
    
    fun init(ctx: Context) { context = ctx.applicationContext }
    fun setTheme(theme: String) = scope.launch { DS.edit { it[Keys.THEME] = theme } }
    fun setHeight(height: Int) = scope.launch { DS.edit { it[Keys.HEIGHT] = height } }
    fun setSound(enabled: Boolean) = scope.launch { DS.edit { it[Keys.SOUND] = enabled } }
    fun setVibration(enabled: Boolean) = scope.launch { DS.edit { it[Keys.VIBRATION] = enabled } }
    fun setOnboarded(onboarded: Boolean) = scope.launch { DS.edit { it[Keys.ONBOARDED] = onboarded } }
}
