package io.xavatarlabs.atlaskeys.app

import android.os.Bundle 
import androidx.activity.enableEdgeToEdge 
import androidx.activity.ComponentActivity 
import androidx.activity.compose.setContent 
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen 
import io.xavatarlabs.atlaskeys.app.ui.Main 


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstance: Bundle?) {
        val splash = installSplashScreen()
        var loaded = false
        enableEdgeToEdge()
        super.onCreate(savedInstance)
        splash.setKeepOnScreenCondition { !loaded }
        setContent { Main({ loaded = true }) }
    }
}
