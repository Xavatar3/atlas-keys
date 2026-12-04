package io.xavatarlabs.atlaskeys.app

// Android
import android.os.Bundle 
import android.content.Context 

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

// AtlasKeys
import io.xavatarlabs.atlaskeys.app.theme.Theme 
import io.xavatarlabs.atlaskeys.app.theme.AppTheme 

// Other
import kotlinx.serialization.Serializable 

class App : ComponentActivity() {
    override fun onCreate(savedInstance: Bundle?) {
        /*
        val prefs = getSharedPreferences("PREFERENCES", MODE_PRIVATE)
        val themeName = prefs.getString("theme", null)
        val theme = Theme.entries.find { it.name == themeName } ?: Theme.ATLAS

        // Set the window background to the chosen theme's background BEFORE splash draws
        window.setBackgroundDrawable(ColorDrawable(theme.background.toArgb()))
        
        fun Theme.backgroundColorInt(): Int = when (this) {
            Theme.ONYX    -> Palette.OnyxBackground.toArgb()
            Theme.GREY    -> Palette.GreyBackground.toArgb()
            Theme.DARK    -> Palette.DarkBackground.toArgb()
            Theme.LIGHT   -> Palette.LightBackground.toArgb()
            Theme.ATLAS   -> Palette.AtlasBackground.toArgb()
            Theme.AMOLED  -> Palette.AmoledBackground.toArgb()
        }
        */
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstance)
        splashScreen.setKeepOnScreenCondition { false }
        setContent { Main() }
    }
}

@Serializable object Home
@Serializable object Splash
@Serializable object Onboarding

@Composable
fun Main() {
    val status = rememberStatus()
    val context = LocalContext.current
    val navController = rememberNavController()
    var showOnboarding by remember { mutableStateOf(!status.isDefault) }
    val preferences = remember { context.getSharedPreferences("PREFERENCES", Context.MODE_PRIVATE) }  
    var theme by remember {
        mutableStateOf(
            preferences.getString("theme", null)
                ?.let{ name -> Theme.entries.find { it.name == name } }
                ?: Theme.ATLAS
        )
    }

    AppTheme(theme) {
        /*
            NavHost(
            navController = rememberNavController(),
            startDestination = if (onboardingDone) Routes.Home else Routes.Onboarding
        ) {
            composable<Routes.Onboarding> { OnboardingFlow(onFinished = { finishOnboarding() }) }
            composable<Routes.Home> { HomeScreen(...) }
        }
        */
        NavHost(navController = navController, startDestination = Splash) {
            composable<Home> {
                HomeScreen(
                    theme = theme,
                    onThemeChange = {
                        theme = it
                        preferences.edit().putString("theme", it.name).apply()
                    },
                    onReplayIntro = {
                        navController.navigate(Onboarding) {
                            launchSingleTop = true
                        }
                    }
                )
            }
            composable<Splash> {
                SplashScreen(
                    onFinished = {
                        navController.navigate(if(showOnboarding) Onboarding else Home) {
                            popUpTo(Splash) { inclusive = true }
                        }
                    }
                )
            }
            composable<Onboarding> {
                OnboardingFlow(
                    onFinished = {
                        showOnboarding = false
                        navController.navigate(Home) {
                            popUpTo(0) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                )
            }
        }
    }
}
