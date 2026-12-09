package ch.bzz.mentalhealth

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext

/** Einstiegspunkt der App: startet nur die Compose-Oberfläche. */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { MentalHealthApp() }
    }
}

/** Auf diesen Screens ist die untere Navigationsleiste sichtbar. */
private val screensWithNavigation = listOf(Screen.Home, Screen.Checkup, Screen.Result, Screen.Forum, Screen.Profile)

@Composable
fun MentalHealthApp() {
    val context = LocalContext.current
    val state = remember { AppState(AppStorage(context)) }

    MentalHealthTheme {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = { if (state.screen in screensWithNavigation) BottomBar(state) }
        ) { padding ->
            Box(Modifier.padding(padding).fillMaxSize()) {
                // Crossfade blendet beim Screenwechsel sanft über
                Crossfade(targetState = state.screen) { screen ->
                    when (screen) {
                        Screen.Auth -> AuthScreen(state)
                        Screen.Privacy -> PrivacyScreen(state)
                        Screen.Home -> HomeScreen(state)
                        Screen.Checkup -> CheckupScreen(state)
                        Screen.Analysing -> AnalysingScreen(state)
                        Screen.Result -> ResultScreen(state)
                        Screen.Forum -> ForumScreen(state)
                        Screen.Profile -> ProfileScreen(state)
                    }
                }
            }
        }
    }
}

@Composable
fun BottomBar(state: AppState) {
    // Screen, Emoji, Beschriftung
    val items = listOf(
        Triple(Screen.Home, "🏠", "Start"),
        Triple(Screen.Checkup, "✅", "Checkup"),
        Triple(Screen.Forum, "💬", "Forum"),
        Triple(Screen.Profile, "👤", "Profil")
    )
    NavigationBar {
        items.forEach { (screen, emoji, label) ->
            val selected = state.screen == screen || (screen == Screen.Checkup && state.screen == Screen.Result)
            NavigationBarItem(
                selected = selected,
                onClick = { state.screen = screen },
                icon = { Text(emoji) },
                label = { Text(label) }
            )
        }
    }
}
