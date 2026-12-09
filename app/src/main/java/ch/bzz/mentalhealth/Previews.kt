package ch.bzz.mentalhealth

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

// Diese Datei ist nur für die Vorschau in Android Studio. Auf dem Handy wird sie nicht gebraucht.
// So siehst du sie: Datei öffnen, oben rechts im Editor auf "Split" klicken, dann auf "Build & Refresh".
// Mit dem Play-Symbol über einer Vorschau kannst du darin klicken (nur innerhalb eines Screens).

/** Füllt den Vorschau-Zustand mit einem Konto, zwei Checkups und einem Forum-Beitrag (nur Beispieldaten). */
private fun fillWithExamples(state: AppState) {
    state.register("anonym_53", "passwort123", "passwort123", true, true)
    state.finishCheckup(listOf(4, 3, 4, 2, 2, 4), listOf("Schule"), "")
    state.finishCheckup(listOf(2, 2, 2, 4, 4, 2), listOf("Schule", "Schlafmangel", "Lehrbetrieb"), "")
    state.addPost("Stress", "Prüfungsphase ist hart. Wie geht ihr damit um?")
}

/** Rahmen für jede Vorschau: Theme, Hintergrund und ein AppState mit Beispieldaten. */
@Composable
private fun PreviewFrame(loggedIn: Boolean = true, content: @Composable (AppState) -> Unit) {
    val context = LocalContext.current
    val state = remember { AppState(AppStorage(context)).also { if (loggedIn) fillWithExamples(it) } }
    MentalHealthTheme {
        Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) { content(state) }
    }
}

@Preview(showSystemUi = true) @Composable fun AuthPreview() = PreviewFrame(loggedIn = false) { AuthScreen(it) }
@Preview(showSystemUi = true) @Composable fun PrivacyPreview() = PreviewFrame(loggedIn = false) { PrivacyScreen(it) }
@Preview(showSystemUi = true) @Composable fun HomePreview() = PreviewFrame { HomeScreen(it) }
@Preview(showSystemUi = true) @Composable fun CheckupPreview() = PreviewFrame { CheckupScreen(it) }
@Preview(showSystemUi = true) @Composable fun AnalysingPreview() = PreviewFrame { AnalysingScreen(it) }
@Preview(showSystemUi = true) @Composable fun ResultPreview() = PreviewFrame { ResultScreen(it) }
@Preview(showSystemUi = true) @Composable fun ForumPreview() = PreviewFrame { ForumScreen(it) }
@Preview(showSystemUi = true) @Composable fun ProfilePreview() = PreviewFrame { ProfileScreen(it) }

// Dunkelmodus
@Preview(showSystemUi = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable fun HomeDarkPreview() = PreviewFrame { HomeScreen(it) }

// Nur die Kugel
@Preview(showBackground = true, widthDp = 300, heightDp = 300)
@Composable
fun OrbPreview() = PreviewFrame(loggedIn = false) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { BreathingOrb(176.dp, "Checkup\nstarten") }
}
