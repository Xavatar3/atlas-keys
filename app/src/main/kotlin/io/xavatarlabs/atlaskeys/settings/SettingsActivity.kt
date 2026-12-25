package io.xavatarlabs.atlaskeys.settings

// Android
import android.os.Bundle 
import androidx.compose.runtime.getValue 
import androidx.activity.ComponentActivity 
import androidx.activity.compose.setContent 
import androidx.lifecycle.compose.collectAsStateWithLifecycle 

// Atlaskeys
import io.xavatarlabs.atlaskeys.app.theme.Theme 
import io.xavatarlabs.atlaskeys.app.theme.AppTheme 
import io.xavatarlabs.atlaskeys.data.SettingsRepository 
import io.xavatarlabs.atlaskeys.settings.ui.SettingsScreen 


class SettingsActivity : ComponentActivity() {
    override fun onCreate(savedInstance: Bundle?) {
        super.onCreate(savedInstance)
        setContent {
            val repository = SettingsRepository
            val loaded by SettingsRepository.settings.collectAsStateWithLifecycle()
            val settings = loaded ?: return@setContent
            val theme = runCatching { Theme.valueOf(settings.theme) }
                .getOrDefault(Theme.ATLAS)
            
            AppTheme(theme = theme) {
                SettingsScreen(
                    settings = settings,
                    onSoundChange = { repository.setSound(it) },
                    onHeightChange = { repository.setHeight(it) },
                    onThemeChange = { repository.setTheme(it) },
                    onVibrationChange = { repository.setVibration(it) },
                    onBack = { finish() },
                )
            }
        }
    }
}
