package ch.bzz.mentalhealth

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp

/** Login und anonyme Registrierung in einem Screen. */
@Composable
fun AuthScreen(state: AppState) {
    var registering by remember { mutableStateOf(false) }
    var alias by remember { mutableStateOf(state.newAlias()) }   // gewürfelter Name für die Registrierung
    var name by remember { mutableStateOf("") }                  // eingetippter Name beim Login
    var password by remember { mutableStateOf("") }
    var repeat by remember { mutableStateOf("") }
    var isBzz by remember { mutableStateOf(false) }
    var privacyOk by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }

    ScreenColumn {
        BreathingOrb(80.dp)
        ScreenTitle("Mental Health BZZ")
        Text("Hilfe in der Hosentasche", fontWeight = FontWeight.Bold)
        MutedText("Nur für Lernende des Bildungszentrums Zürichsee.")

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TopicChip("Anmelden", !registering) { registering = false; error = "" }
            TopicChip("Anonym registrieren", registering) { registering = true; error = "" }
        }

        if (registering) {
            MutedText("Dein anonymer Name")
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(value = alias, onValueChange = {}, readOnly = true, singleLine = true, modifier = Modifier.weight(1f))
                TextButton(onClick = { alias = state.newAlias() }) { Text("🎲") }
            }
        } else {
            OutlinedTextField(
                value = name, onValueChange = { name = it }, singleLine = true,
                label = { Text("Anonymer Name (z. B. anonym_53)") }, modifier = Modifier.fillMaxWidth()
            )
        }

        PasswordField("Passwort", password) { password = it }
        if (registering) {
            PasswordField("Passwort wiederholen", repeat) { repeat = it }
            CheckRow("Ich bin Lernende oder Lernender am BZZ.", isBzz) { isBzz = it }
            CheckRow("Ich habe die Datenschutzerklärung gelesen.", privacyOk) { privacyOk = it }
            MutedText("Merk dir das Passwort. Ohne E-Mail können wir es nicht zurücksetzen.")
        }

        if (error.isNotEmpty()) Text(error, color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.SemiBold)

        BzzButton(if (registering) "Anonymes Konto erstellen" else "Anmelden", onClick = {
            val problem = if (registering) state.register(alias, password, repeat, isBzz, privacyOk) else state.login(name, password)
            error = problem ?: ""
        })
        TextButton(onClick = { state.privacyBack = Screen.Auth; state.screen = Screen.Privacy }) { Text("Datenschutz lesen") }
    }
}

@Composable
private fun PasswordField(label: String, value: String, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = value, onValueChange = onChange, singleLine = true, label = { Text(label) },
        visualTransformation = PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        modifier = Modifier.fillMaxWidth()
    )
}

// Texte der Datenschutzerklärung (Entwurf): hier direkt anpassen.
private val privacySections = listOf(
    "Was wir nicht wollen" to "Keinen Namen, keine E-Mail, keine Klasse. Dein Konto hat nur einen anonymen Namen wie anonym_53 und ein Passwort.",
    "Wo deine Daten liegen" to "Konto und Checkup-Verlauf bleiben auf deinem Gerät. Wenn du dein Konto löschst, sind sie weg.",
    "Die Auswertung" to "Der Checkup wird auf deinem Gerät ausgewertet. Die Auswertung stellt keine Diagnose und ersetzt keine Beratung.",
    "Das Forum" to "In dieser Version bleiben Beiträge auf deinem Gerät. Später sind sie für alle Lernenden sichtbar. Schreib bitte keine Namen, Klassen oder Kontaktdaten.",
    "Dein Recht" to "Du kannst dein Konto jederzeit unter Profil löschen."
)

@Composable
fun PrivacyScreen(state: AppState) {
    ScreenColumn {
        TextButton(onClick = { state.screen = state.privacyBack }) { Text("‹ Zurück") }
        ScreenTitle("Datenschutz")
        MutedText("Mental Health BZZ ist nur für Lernende des BZZ gedacht. Kurz und ohne Juristendeutsch. Das ist ein Prototyp, diese Erklärung ist ein Entwurf.")
        privacySections.forEach { (title, text) ->
            CardBox {
                Text(title, fontWeight = FontWeight.Bold)
                Text(text)
            }
        }
        BzzButton("Verstanden", onClick = { state.screen = state.privacyBack })
    }
}
