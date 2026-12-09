package ch.bzz.mentalhealth

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

/**
 * Der Checkup: eine Frage nach der anderen.
 * Schritt 0 bis 5 = Skalenfragen, danach "Was beschäftigt dich?" und ein optionaler Freitext.
 */
@Composable
fun CheckupScreen(state: AppState) {
    var step by remember { mutableStateOf(0) }
    val answers = remember { mutableStateListOf<Int>().apply { repeat(questions.size) { add(0) } } }
    val chosenTopics = remember { mutableStateListOf<String>() }
    var freeText by remember { mutableStateOf("") }
    val topicStep = questions.size
    val textStep = questions.size + 1
    val colors = MaterialTheme.colorScheme

    ScreenColumn {
        // Fortschrittsbalken
        Box(Modifier.fillMaxWidth().height(6.dp).clip(CircleShape).background(colors.surfaceVariant)) {
            Box(Modifier.fillMaxWidth((step + 1f) / (textStep + 1)).fillMaxHeight().background(colors.primary))
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = { if (step > 0) step-- else state.screen = Screen.Home }) { Text("‹ Zurück") }
            MutedText("${step + 1} von ${textStep + 1}")
        }

        Crossfade(targetState = step) { s ->
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                when {
                    s < topicStep -> {
                        val question = questions[s]
                        Text(question.title, fontSize = 23.sp, fontWeight = FontWeight.ExtraBold)
                        question.answers.forEachIndexed { i, label ->
                            OptionButton(question.emojis?.get(i) ?: "${i + 1}", label, answers[s] == i + 1) {
                                answers[s] = i + 1
                                step++   // nach der Antwort geht es automatisch weiter
                            }
                        }
                    }
                    s == topicStep -> {
                        Text("Was beschäftigt dich gerade?", fontSize = 23.sp, fontWeight = FontWeight.ExtraBold)
                        ChipRows(topics, { it in chosenTopics }) { topic ->
                            if (topic in chosenTopics) chosenTopics.remove(topic) else chosenTopics.add(topic)
                        }
                        BzzButton("Weiter", onClick = { step++ })
                    }
                    else -> {
                        Text("Möchtest du noch etwas loswerden?", fontSize = 23.sp, fontWeight = FontWeight.ExtraBold)
                        OutlinedTextField(
                            value = freeText, onValueChange = { freeText = it }, minLines = 4,
                            placeholder = { Text("Optional, nur wenn du magst") }, modifier = Modifier.fillMaxWidth()
                        )
                        MutedText("Die Auswertung läuft auf deinem Gerät und stellt keine Diagnose.")
                        BzzButton("Auswerten lassen", onClick = { state.finishCheckup(answers.toList(), chosenTopics.toList(), freeText) })
                    }
                }
            }
        }
    }
}

/** Kurzer Ladescreen mit der atmenden Kugel, dann geht es zum Ergebnis. */
@Composable
fun AnalysingScreen(state: AppState) {
    val messages = listOf("Antworten werden gelesen …", "Muster werden erkannt …", "Massnahmen werden zusammengestellt …")
    var index by remember { mutableStateOf(0) }
    LaunchedEffect(Unit) {
        repeat(messages.size - 1) { delay(900); index++ }
        delay(900)
        state.screen = Screen.Result
    }
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        BreathingOrb(176.dp)
        Spacer(Modifier.height(24.dp))
        Text("Dein Checkup wird ausgewertet", fontSize = 23.sp, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center)
        MutedText(messages[index])
    }
}

/** Ergebnis: Ring mit Score, Text, Themen und abhakbare Massnahmen. */
@Composable
fun ResultScreen(state: AppState) {
    val result = state.current ?: return
    var showHelp by remember { mutableStateOf(false) }
    val colors = MaterialTheme.colorScheme
    val levelColor = when (result.level) { "gut" -> Teal; "mittel" -> Amber; else -> Coral }
    val levelLabel = when (result.level) { "gut" -> "Stabil"; "mittel" -> "Angespannt"; else -> "Stark belastet" }

    // Der Ring füllt sich beim Öffnen langsam bis zum Score
    var target by remember { mutableStateOf(0f) }
    LaunchedEffect(Unit) { target = result.score / 100f }
    val progress by animateFloatAsState(target, tween(1300))

    ScreenColumn {
        MutedText(formatDate(result.time), Modifier.fillMaxWidth(), TextAlign.Center)
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Box(contentAlignment = Alignment.Center) {
                Canvas(Modifier.size(150.dp)) {
                    val inset = 14f
                    val arcSize = Size(size.width - 2 * inset, size.height - 2 * inset)
                    val stroke = Stroke(width = 28f, cap = StrokeCap.Round)
                    drawArc(colors.outline, -90f, 360f, false, Offset(inset, inset), arcSize, style = stroke)
                    drawArc(levelColor, -90f, 360f * progress, false, Offset(inset, inset), arcSize, style = stroke)
                }
                Text("${result.score}", fontSize = 38.sp, fontWeight = FontWeight.ExtraBold)
            }
        }
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                levelLabel, color = DarkText, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.clip(CircleShape).background(levelColor).padding(horizontal = 12.dp, vertical = 4.dp)
            )
            Spacer(Modifier.height(8.dp))
            Text(result.title, fontSize = 23.sp, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center)
        }
        Text(result.text)
        if (result.topics.isNotEmpty()) ChipRows(result.topics, { true }, null)
        MutedText("Automatisch ausgewertet, keine Diagnose.")

        if (result.needsHelp) {
            CardBox {
                Text("Hol dir heute noch Unterstützung", fontWeight = FontWeight.Bold)
                Text("Dein Checkup zeigt, dass es dir gerade nicht gut geht. Sprich mit jemandem, dem du vertraust.")
                Spacer(Modifier.height(10.dp))
                BzzButton("Hilfe und Notfallnummern", onClick = { showHelp = true })
            }
        }

        val done = result.measures.count { it.done }
        Text("Deine Massnahmen ($done von ${result.measures.size} erledigt)", fontWeight = FontWeight.Bold)
        result.measures.forEachIndexed { i, measure ->
            CardBox {
                Row(Modifier.fillMaxWidth().clickable { state.toggleMeasure(i) }, verticalAlignment = Alignment.Top) {
                    Checkbox(checked = measure.done, onCheckedChange = { state.toggleMeasure(i) })
                    Column {
                        Text("${measure.title} (${measure.minutes} Min.)", fontWeight = FontWeight.Bold)
                        MutedText(measure.text)
                    }
                }
            }
        }
        BzzButton("Im Forum austauschen", onClick = { state.screen = Screen.Forum })
        BzzButton("Zur Startseite", onClick = { state.screen = Screen.Home }, color = colors.surfaceVariant, textColor = colors.onSurface)
    }
    if (showHelp) HelpDialog { showHelp = false }
}
