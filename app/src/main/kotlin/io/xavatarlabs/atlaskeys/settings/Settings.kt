package io.xavatarlabs.atlaskeys

// Android
import android.os.Bundle 
import android.content.SharedPreferences 

// Activity
import androidx.activity.ComponentActivity 
import androidx.activity.compose.setContent 

// Jetpack Compose
import androidx.compose.ui.unit.sp 
import androidx.compose.ui.unit.dp 
import androidx.compose.ui.Modifier 
import androidx.compose.ui.Alignment 
import androidx.compose.ui.graphics.Color 
import androidx.compose.runtime.setValue 
import androidx.compose.runtime.getValue 
import androidx.compose.runtime.Composable 
import androidx.compose.runtime.mutableStateOf 
import androidx.compose.material3.Text 
import androidx.compose.foundation.background 
import androidx.compose.foundation.background 
import androidx.compose.foundation.layout.Box 
import androidx.compose.foundation.layout.padding 
import androidx.compose.foundation.layout.fillMaxSize 

// Atlaskeys
import io.xavatarlabs.atlaskeys.app.theme.Theme 
import io.xavatarlabs.atlaskeys.app.theme.AppTheme 


class Settings : ComponentActivity() {
    override fun onCreate(savedInstance: Bundle?) {
        super.onCreate(savedInstance)
    // TODO:
    // Replace placeholder activity with settings module.
    // Settings should manage:
    // - themes
    // - languages
    // - layouts
    // - preferences
		/* Placeholder Settings(No UI yet) */
        setContent {
            AppTheme(theme = Theme.ATLAS) {   // or read from prefs
                SettingsPlaceholder()
            }
        }
    }
}

@Composable
private fun SettingsPlaceholder() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.DarkGray),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "AtlasKeys Settings ⚙️\n(Placeholder)",
            fontSize = 20.sp,
            color = Color.White,
            modifier = Modifier.padding(32.dp),
        )
    }
}



class Settingst(private val prefs: SharedPreferences) {

    // --- theme ---
    private var _theme by mutableStateOf(
        prefs.getString(KEY_THEME, null)
            ?.let { name -> Theme.entries.find { it.name == name } }
            ?: Theme.ATLAS
    )

    var theme: Theme
        get() = _theme
        set(value) {
            _theme = value
            prefs.edit().putString(KEY_THEME, value.name).apply()
        }

    // --- onboarding ---
    var onboardingDone by mutableStateOf(prefs.getBoolean(KEY_ONBOARDING, false))
        private set

    fun completeOnboarding() {
        onboardingDone = true
        prefs.edit().putBoolean(KEY_ONBOARDING, true).apply()
    }

    // --- add more settings here, one var + one setter each ---
    // var fontSize by mutableStateOf(...)
    // var hapticsEnabled by mutableStateOf(...)
    // var keyboardLayout by mutableStateOf(...)
    // ...

    private companion object {
        const val KEY_THEME = "theme"
        const val KEY_ONBOARDING = "onboarding_done"
    }
}
