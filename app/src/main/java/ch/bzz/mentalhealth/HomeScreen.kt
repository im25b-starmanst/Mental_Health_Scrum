package ch.bzz.mentalhealth

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

/** Startseite: Begrüssung, grosse Kugel zum Starten, Verlauf und letztes Ergebnis. */
@Composable
fun HomeScreen(state: AppState) {
    var showHelp by remember { mutableStateOf(false) }
    val user = state.user ?: return
    val last = state.history.lastOrNull()

    ScreenColumn {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column {
                MutedText("Schön, dass du da bist,")
                ScreenTitle(user)
            }
            Avatar(user, 46.dp)
        }

        Box(Modifier.fillMaxWidth().padding(vertical = 14.dp), contentAlignment = Alignment.Center) {
            BreathingOrb(176.dp, "Checkup\nstarten") { state.screen = Screen.Checkup }
        }
        MutedText("Dauert etwa zwei Minuten.", Modifier.fillMaxWidth(), TextAlign.Center)

        CardBox {
            Text("Dein Verlauf", fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(10.dp))
            if (state.history.size < 2) {
                MutedText("Nach deinem zweiten Checkup siehst du hier deinen Verlauf.")
            } else {
                // Ein Balken pro Checkup (die letzten 7), je höher, desto besser
                Row(Modifier.fillMaxWidth().height(70.dp), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.Bottom) {
                    state.history.takeLast(7).forEach { result ->
                        Box(
                            Modifier.weight(1f).fillMaxHeight((result.score / 100f).coerceAtLeast(0.06f))
                                .clip(RoundedCornerShape(6.dp)).background(MaterialTheme.colorScheme.primary)
                        )
                    }
                }
            }
        }

        if (last != null) {
            CardBox {
                Row(
                    Modifier.fillMaxWidth().clickable { state.current = last; state.screen = Screen.Result },
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Letztes Ergebnis")
                    Text(last.title, fontWeight = FontWeight.Bold)
                }
            }
        }
        CardBox {
            Row(Modifier.fillMaxWidth().clickable { showHelp = true }, horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Hilfe und Notfallnummern")
                Text("›", fontWeight = FontWeight.Bold)
            }
        }
    }
    if (showHelp) HelpDialog { showHelp = false }
}
