package io.xavatarlabs.atlaskeys

// Android
import android.os.Bundle 
import android.content.Intent 

// Androidx
import androidx.activity.ComponentActivity 
import androidx.activity.compose.setContent 
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen 

// Navigation
import androidx.navigation.compose.NavHost 
import androidx.navigation.compose.composable 
import androidx.navigation.compose.rememberNavController 

// Compose
import androidx.compose.runtime.* 
import androidx.compose.ui.platform.LocalContext 
import androidx.lifecycle.compose.collectAsStateWithLifecycle 

// Kotlinx
import kotlinx.coroutines.launch 
import kotlinx.serialization.Serializable 

// AtlasKeys
import io.xavatarlabs.atlaskeys.app.HomeScreen 
import io.xavatarlabs.atlaskeys.app.SplashScreen 
import io.xavatarlabs.atlaskeys.app.OnboardingFlow 
import io.xavatarlabs.atlaskeys.app.theme.AppTheme 
import io.xavatarlabs.atlaskeys.app.theme.Theme 
import io.xavatarlabs.atlaskeys.app.rememberStatus 
import io.xavatarlabs.atlaskeys.data.KeyboardSettings 
import io.xavatarlabs.atlaskeys.data.SettingsRepository 

sealed interface Routes {
    @Serializable data object Home : Routes
    @Serializable data object Splash : Routes
    @Serializable data object Onboarding : Routes
}

class App : ComponentActivity() {
    companion object {
        const val DESTINATION = "destination"
        const val SETTINGS = "settings"
    }

    override fun onCreate(savedInstance: Bundle?) {
        val destination = intent?.getStringExtra(DESTINATION)
        installSplashScreen()
        super.onCreate(savedInstance)
        setContent { Main(destination) }
    }
}

@Composable
fun Main(dest: String?) {
    val status = rememberStatus()
    val context = LocalContext.current
    val navigator = rememberNavController()

    val repository = remember { SettingsRepository(context) }
    val settings by repository.settings.collectAsStateWithLifecycle(
        initialValue = KeyboardSettings()
    )
    val theme = runCatching { Theme.valueOf(settings.theme) }
        .getOrDefault(Theme.ATLAS)

    val startDestination: Routes = if (dest == App.SETTINGS) {
        Routes.Home
    } else if (settings.onboarded) {
        Routes.Home
    } else {
        Routes.Splash
    }

    AppTheme(theme) {
        NavHost(navController = navigator, startDestination = startDestination) {
            composable<Routes.Home> {
                val scope = rememberCoroutineScope()
                HomeScreen(
                    theme = theme,
                    onThemeChange = { newTheme ->
                        scope.launch { repository.setTheme(newTheme.name) }
                    },
                    onReplayIntro = {
                        navigator.navigate(Routes.Onboarding) {
                            popUpTo<Routes.Home> { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                )
            }

            composable<Routes.Splash> {
                SplashScreen(
                    onFinished = {
                        val next = Routes.Home
                        navigator.navigate(next) {
                            popUpTo<Routes.Splash> { inclusive = true }
                        }
                    }
                )
            }

            composable<Routes.Onboarding> {
                val scope = rememberCoroutineScope()
                OnboardingFlow(
                    onFinished = {
                        scope.launch {
                            navigator.navigate(Routes.Home) {
                                popUpTo(0) { inclusive = true }
                                launchSingleTop = true
                            }
                        }
                    }
                )
            }
        }
    }
}