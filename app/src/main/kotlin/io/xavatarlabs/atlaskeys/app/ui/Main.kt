package io.xavatarlabs.atlaskeys.app.ui

// Navigation
import androidx.navigation.compose.NavHost 
import androidx.navigation.compose.composable 
import androidx.navigation.compose.rememberNavController 

// Compose
import androidx.compose.runtime.* 
import androidx.lifecycle.compose.collectAsStateWithLifecycle 

// Kotlinx
import kotlinx.serialization.Serializable 

// AtlasKeys
import io.xavatarlabs.atlaskeys.app.HomeScreen 
import io.xavatarlabs.atlaskeys.app.SplashScreen 
import io.xavatarlabs.atlaskeys.app.OnboardingFlow 
import io.xavatarlabs.atlaskeys.app.theme.AppTheme 
import io.xavatarlabs.atlaskeys.app.theme.Theme 
import io.xavatarlabs.atlaskeys.data.SettingsRepository 
import io.xavatarlabs.atlaskeys.settings.ui.SettingsScreen 


sealed interface Routes {
    @Serializable data object Home : Routes
    @Serializable data object Splash : Routes
    @Serializable data object Settings : Routes
    @Serializable data object Onboarding : Routes
}

@Composable
fun Main(onLoaded: () -> Unit = {}) {
    val navigator = rememberNavController()
    val repo = SettingsRepository
    val loaded by repo.settings.collectAsStateWithLifecycle()
    LaunchedEffect(loaded) { if (loaded != null) onLoaded() }
    val settings = loaded ?: return
    val theme = remember(settings.theme) { runCatching { Theme.valueOf(settings.theme) }.getOrDefault(Theme.ATLAS) }
    val startDestination = if (settings.onboarded) Routes.Home else Routes.Splash
    
    AppTheme(theme) {
        NavHost(navController = navigator, startDestination = startDestination) {
            composable<Routes.Home> {
                HomeScreen(
                    theme = theme,
                    onThemeChange = { repo.setTheme(it.name) },
                    onReplayIntro = { navigator.navigate(Routes.Onboarding) { launchSingleTop = true } },
                    onOpenSettings = { navigator.navigate(Routes.Settings) { launchSingleTop = true } }
                )
            }
            composable<Routes.Splash> {
                SplashScreen(
                    onFinished = {
                        navigator.navigate(Routes.Home) {
                            popUpTo<Routes.Splash> { inclusive = true }
                        }
                    }
                )
            }
            composable<Routes.Settings> {
                SettingsScreen(
                    settings = settings,
                    onSoundChange = { repo.setSound(it) },
                    onHeightChange = { repo.setHeight(it) },
                    onThemeChange = { repo.setTheme(it) },
                    onVibrationChange = { repo.setVibration(it) },
                    onBack = { navigator.popBackStack() },
                )
            }
            composable<Routes.Onboarding> {
                OnboardingFlow(
                    onFinished = {
                        repo.setOnboarded(true)
                        navigator.navigate(Routes.Home) {
                            popUpTo<Routes.Onboarding> { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                )
            }
        }
    }
}
