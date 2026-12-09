package ch.bzz.mentalhealth

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

/** Profil: letzte Checkups, Datenschutz, Hilfe, Abmelden und Konto löschen. */
@Composable
fun ProfileScreen(state: AppState) {
    val user = state.user ?: return
    var showHelp by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }
    val colors = MaterialTheme.colorScheme

    ScreenColumn {
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { Avatar(user, 84.dp) }
        ScreenTitle(user, Modifier.fillMaxWidth())
        MutedText("Anonymes Konto, ${state.history.size} Checkups", Modifier.fillMaxWidth(), TextAlign.Center)

        CardBox {
            Text("Letzte Checkups", fontWeight = FontWeight.Bold)
            if (state.history.isEmpty()) MutedText("Noch keine Checkups. Starte deinen ersten auf der Startseite.")
            state.history.takeLast(5).reversed().forEach { result ->
                Row(
                    Modifier.fillMaxWidth().clickable { state.current = result; state.screen = Screen.Result }.padding(vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(formatDate(result.time))
                    Text("${result.title} (${result.score})", fontWeight = FontWeight.Bold)
                }
            }
        }
        CardBox {
            Text("Datenschutz", fontWeight = FontWeight.Bold)
            MutedText("Kein Name, keine E-Mail. Konto und Verlauf liegen nur auf diesem Gerät.")
            TextButton(onClick = { state.privacyBack = Screen.Profile; state.screen = Screen.Privacy }) {
                Text("Ganze Datenschutzerklärung lesen")
            }
        }
        BzzButton("Hilfe und Notfallnummern", onClick = { showHelp = true }, color = colors.surfaceVariant, textColor = colors.onSurface)
        BzzButton("Abmelden", onClick = { state.logout() }, color = colors.surfaceVariant, textColor = colors.onSurface)
        BzzButton("Konto und Daten löschen", onClick = { confirmDelete = true }, color = Coral, textColor = DarkText)
    }

    if (showHelp) HelpDialog { showHelp = false }
    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("Konto wirklich löschen?") },
            text = { Text("Dein Konto und alle Checkups auf diesem Gerät werden endgültig gelöscht.") },
            confirmButton = { TextButton(onClick = { confirmDelete = false; state.deleteAccount() }) { Text("Endgültig löschen") } },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("Abbrechen") } }
        )
    }
}
