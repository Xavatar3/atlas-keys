package io.xavatarlabs.atlaskeys

// Android
import android.os.Bundle 
import android.content.Context 
import android.graphics.drawable.ColorDrawable 

// Androidx
import androidx.activity.ComponentActivity 
import androidx.compose.ui.graphics.toArgb  
import androidx.activity.compose.setContent 
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen 

// Navigation
import androidx.navigation.compose.NavHost 
import androidx.navigation.compose.composable 
import androidx.navigation.compose.rememberNavController 

// Compose
import androidx.compose.runtime.* 
import androidx.compose.ui.platform.LocalContext 

// Other
import kotlinx.serialization.Serializable 

// AtlasKeys
import io.xavatarlabs.atlaskeys.app.HomeScreen 
import io.xavatarlabs.atlaskeys.app.theme.Theme 
import io.xavatarlabs.atlaskeys.app.SplashScreen 
import io.xavatarlabs.atlaskeys.app.theme.AppTheme 
import io.xavatarlabs.atlaskeys.app.rememberStatus 
import io.xavatarlabs.atlaskeys.app.OnboardingFlow 
import io.xavatarlabs.atlaskeys.settings.Config
import io.xavatarlabs.atlaskeys.app.settings.LocalSettings
import io.xavatarlabs.atlaskeys.app.settings.settingsDataStore
import io.xavatarlabs.atlaskeys.app.theme.backgroundColorInt


object Routes {
    @Serializable object Home
    @Serializable object Splash
    @Serializable object Onboarding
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
fun Main(dest: Routes) {
    val status = rememberStatus() 
    val context = LocalContext.current
    val navigator = rememberNavController()
    val config = remember { Config(context.dataStore) }
    val theme by settings.theme.collectAsState(initial = Theme.ATLAS)
    val onboarded by settings.onboardingDone.collectAsState(initial = false)
    val destination: Any = when (dest) {
        App.SETTINGS -> Routes.Home
        else -> if (onboardingDone) Routes.Home else Routes.Splash
    }

    CompositionLocalProvider(LocalSettings provides settings) {
        AppTheme(theme) {
            NavHost(navController = navigator, startDestination = destination) {
                composable<Routes.Home> {
                    HomeScreen(
                        theme = theme,
                        onThemeChange = { scope.launch { settings.setTheme(it) } },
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
                            val next = if (onboardingDone) Routes.Home else Routes.Onboarding
                            navigator.navigate(next) {
                                popUpTo(Splash) { inclusive = true }
                            }
                        }
                    )
                }
                composable<Routes.Onboarding> {
                    val scope = rememberCoroutineScope()
                    OnboardingFlow(
                        onFinished = {
                            scope.launch {
                                settings.completeOnboarding()
                                navigator.navigate(Home) {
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
}
