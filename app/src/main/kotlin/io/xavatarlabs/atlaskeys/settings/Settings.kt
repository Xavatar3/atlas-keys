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
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.material3.Text 
import androidx.compose.foundation.background 
import androidx.compose.foundation.background 
import androidx.compose.foundation.layout.Box 
import androidx.compose.foundation.layout.padding 
import androidx.compose.foundation.layout.fillMaxSize 

// Atlaskeys
import io.xavatarlabs.atlaskeys.app.theme.Theme 
import io.xavatarlabs.atlaskeys.app.theme.AppTheme 


val LocalSettings = staticCompositionLocalOf<Settings> {
    error("Settings not provided — wrap in CompositionLocalProvider(LocalSettings provides ...)")
}

class Settings : ComponentActivity() {
    override fun onCreate(savedInstance: Bundle?) {
        super.onCreate(savedInstance)
        startActivity(Intent(this, App::class.java).putExtra("destination", "settings"))
        finish()
    }
}


@Composable
private fun SettingsScreen() {
    val settings = LocalSettings.current
    val scope = rememberCoroutineScope()
    val theme by settings.theme.collectAsState(initial = Theme.ATLAS)
    
    ThemePicker(
        current = theme,
        onSelect = { selected ->
            scope.launch { settings.setTheme(selected) }   // suspend call
        }
    )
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


