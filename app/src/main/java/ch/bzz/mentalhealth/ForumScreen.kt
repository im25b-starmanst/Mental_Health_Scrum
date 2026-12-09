package ch.bzz.mentalhealth

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Anonymes Forum. In dieser Version liegen die Beiträge nur auf diesem Gerät. */
@Composable
fun ForumScreen(state: AppState) {
    var category by remember { mutableStateOf("Alle") }
    var writing by remember { mutableStateOf(false) }
    val shown = state.posts.filter { category == "Alle" || it.category == category }

    Box(Modifier.fillMaxSize()) {
        ScreenColumn {
            ScreenTitle("Forum")
            MutedText("Alles anonym. Bitte keine Namen, Schulen oder Kontaktdaten.")
            Text("In dieser Version sind Beiträge nur auf diesem Gerät sichtbar.", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            ChipRows(listOf("Alle") + forumCategories, { it == category }) { category = it }
            if (shown.isEmpty()) CardBox { Text("Noch keine Beiträge hier. Schreib den ersten, ganz anonym.") }
            shown.forEach { post -> PostCard(post, post.id in state.liked) { state.likePost(post.id) } }
            Spacer(Modifier.height(70.dp))   // Platz, damit der Knopf nichts verdeckt
        }
        ExtendedFloatingActionButton(
            onClick = { writing = true },
            modifier = Modifier.align(Alignment.BottomEnd).padding(18.dp),
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        ) { Text("+ Beitrag", fontWeight = FontWeight.Bold) }
    }

    if (writing) {
        NewPostDialog(onDismiss = { writing = false }) { cat, text ->
            state.addPost(cat, text)
            writing = false
        }
    }
}

@Composable
private fun PostCard(post: ForumPost, liked: Boolean, onLike: () -> Unit) {
    CardBox {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Avatar(post.author, 34.dp)
            Column {
                Text(post.author, fontWeight = FontWeight.Bold)
                Text("${timeAgo(post.time)} in ${post.category}", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(post.text)
        Spacer(Modifier.height(8.dp))
        TopicChip("♥ Fühl ich ${post.likes}", liked, onLike)
    }
}

/** Fenster zum Schreiben. Bei Krisen-Wörtern erscheint zuerst ein Hinweis mit Notfallnummern. */
@Composable
private fun NewPostDialog(onDismiss: () -> Unit, onPost: (String, String) -> Unit) {
    var category by remember { mutableStateOf(forumCategories.first()) }
    var text by remember { mutableStateOf("") }
    var warned by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Anonym schreiben") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ChipRows(forumCategories, { it == category }) { category = it }
                OutlinedTextField(
                    value = text, onValueChange = { text = it }, minLines = 4,
                    placeholder = { Text("Was beschäftigt dich? Keine Namen, keine Schule, keine Kontaktdaten.") }
                )
                if (warned) {
                    Text(
                        "Das klingt nach sehr viel. Bitte sprich mit jemandem, der dir zuhören kann: 147 (Pro Juventute), 143 (Die Dargebotene Hand), 144 bei akuter Gefahr.",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val clean = text.trim()
                if (clean.length >= 3) {
                    if (isCrisis(clean) && !warned) warned = true else onPost(category, clean)
                }
            }) { Text(if (warned) "Trotzdem posten" else "Anonym posten") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Abbrechen") } }
    )
}
