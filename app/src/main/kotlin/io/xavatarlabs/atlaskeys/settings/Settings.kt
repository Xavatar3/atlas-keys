package io.xavatarlabs.atlaskeys

// Android
import android.os.Bundle 

// Activity
import androidx.activity.ComponentActivity 
import androidx.activity.compose.setContent 

// Jetpack Compose
import androidx.compose.ui.unit.sp 
import androidx.compose.ui.unit.dp 
import androidx.compose.ui.Modifier 
import androidx.compose.ui.Alignment 
import androidx.compose.ui.graphics.Color 
import androidx.compose.runtime.getValue 
import androidx.compose.runtime.Composable 
import androidx.compose.material3.Text 
import androidx.compose.foundation.background 
import androidx.compose.foundation.layout.Box 
import androidx.compose.foundation.layout.padding 
import androidx.compose.foundation.layout.fillMaxSize 
import androidx.lifecycle.compose.collectAsStateWithLifecycle 

// Atlaskeys
import io.xavatarlabs.atlaskeys.app.theme.Theme 
import io.xavatarlabs.atlaskeys.app.theme.AppTheme 
import io.xavatarlabs.atlaskeys.data.KeyboardSettings 
import io.xavatarlabs.atlaskeys.data.SettingsRepository 


class Settings : ComponentActivity() {
    private lateinit var settingsRepository: SettingsRepository
    
    override fun onCreate(savedInstance: Bundle?) {
        super.onCreate(savedInstance)
        settingsRepository = SettingsRepository(applicationContext)
        setContent {
            val settings by settingsRepository.settings.collectAsStateWithLifecycle(initialValue = KeyboardSettings())
            val selectedTheme = runCatching { Theme.valueOf(settings.theme) }.getOrDefault(Theme.ATLAS)
            AppTheme(theme = selectedTheme) { SettingsScreen(settings) }
        }
    }
}

// TODO:
// Replace placeholder activity with settings module.
// Settings should manage:
// - themes
// - languages
// - layouts
// - preferences
@Composable
private fun SettingsScreen(settings: KeyboardSettings) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.DarkGray),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = """
                AtlasKeys Settings ⚙️
                Theme: ${settings.theme}
                Vibration: ${settings.vibration}
                Sound: ${settings.sound}
                Height: ${settings.height}
            """.trimIndent(),
            fontSize = 20.sp,
            color = Color.White,
            modifier = Modifier.padding(32.dp)
        )
    }
}
