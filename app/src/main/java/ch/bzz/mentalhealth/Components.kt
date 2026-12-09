package ch.bzz.mentalhealth

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Wiederverwendbare Bausteine, die alle Screens nutzen.

/** Grundgerüst jedes Screens: scrollbare Spalte mit Abstand. */
@Composable
fun ScreenColumn(content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 22.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        content = content
    )
}

@Composable
fun ScreenTitle(text: String, modifier: Modifier = Modifier) =
    Text(text, modifier = modifier, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)

@Composable
fun MutedText(text: String, modifier: Modifier = Modifier, textAlign: TextAlign? = null) =
    Text(text, modifier = modifier, textAlign = textAlign, color = MaterialTheme.colorScheme.onSurfaceVariant)

/** Grosser, abgerundeter Knopf. */
@Composable
fun BzzButton(
    text: String,
    onClick: () -> Unit,
    color: Color = MaterialTheme.colorScheme.primary,
    textColor: Color = MaterialTheme.colorScheme.onPrimary
) {
    Button(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().height(54.dp),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(containerColor = color, contentColor = textColor)
    ) { Text(text, fontWeight = FontWeight.Bold, fontSize = 16.sp) }
}

/** Weisse Karte mit Schatten. */
@Composable
fun CardBox(content: @Composable ColumnScope.() -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 4.dp
    ) { Column(Modifier.padding(18.dp), content = content) }
}

/** Die "atmende" Kugel: das Markenzeichen der App. Mit onClick wird sie zum Knopf. */
@Composable
fun BreathingOrb(size: Dp, text: String = "", onClick: (() -> Unit)? = null) {
    // t pendelt zwischen 0 (eingeatmet) und 1 (ausgeatmet), wie die CSS-Animation im Web-Prototyp
    val pulse = rememberInfiniteTransition()
    val t by pulse.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2750, easing = EaseInOut), RepeatMode.Reverse)
    )
    Box(
        Modifier.size(size).scale(0.95f + 0.1f * t)
            .drawBehind {
                val r = this.size.minDimension / 2
                val glowCenter = Offset(center.x, center.y + r * 0.15f)
                // Weiches Leuchten unter der Kugel
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Violet.copy(alpha = 0.30f + 0.10f * t), Color.Transparent),
                        center = glowCenter, radius = r * 1.5f
                    ),
                    radius = r * 1.5f, center = glowCenter
                )
                // Ring, der sich ausdehnt und dabei verblasst
                drawCircle(color = Violet.copy(alpha = 0.35f * (1f - t)), radius = r * (1f + 0.15f * t))
            }
            .clip(CircleShape)
            .background(Brush.radialGradient(listOf(Color(0xFFA69DFF), Violet, Color(0xFF3A2FB0))))
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        contentAlignment = Alignment.Center
    ) {
        Text(text, color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 19.sp, textAlign = TextAlign.Center)
    }
}

/** Eine Antwortmöglichkeit im Checkup. */
@Composable
fun OptionButton(emoji: String, label: String, selected: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(16.dp)
    Row(
        Modifier.fillMaxWidth().clip(shape)
            .background(if (selected) colors.surfaceVariant else colors.surface)
            .border(1.5.dp, if (selected) colors.primary else colors.outline, shape)
            .clickable(onClick = onClick).padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(emoji, fontSize = 26.sp, modifier = Modifier.width(44.dp))
        Text(label, fontWeight = FontWeight.SemiBold)
    }
}

/** Kleine runde Auswahl-Etikette (Themen, Forum-Kategorien). Ohne onClick nur zur Anzeige. */
@Composable
fun TopicChip(text: String, selected: Boolean, onClick: (() -> Unit)? = null) {
    val colors = MaterialTheme.colorScheme
    Text(
        text, fontSize = 14.sp, fontWeight = FontWeight.SemiBold,
        color = if (selected) colors.onPrimary else colors.onSurface,
        modifier = Modifier.clip(CircleShape)
            .background(if (selected) colors.primary else colors.surface)
            .border(1.5.dp, if (selected) colors.primary else colors.outline, CircleShape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 14.dp, vertical = 8.dp)
    )
}

/** Mehrere Etiketten, je zwei pro Zeile. */
@Composable
fun ChipRows(items: List<String>, isSelected: (String) -> Boolean, onClick: ((String) -> Unit)?) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items.chunked(2).forEach { rowItems ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                rowItems.forEach { item ->
                    TopicChip(item, isSelected(item), if (onClick != null) { { onClick(item) } } else null)
                }
            }
        }
    }
}

@Composable
fun CheckRow(text: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Checkbox(checked, onChange)
        Text(text, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/** Runder Avatar mit dem ersten Buchstaben. Die Farbe ergibt sich aus dem Namen. */
@Composable
fun Avatar(name: String, size: Dp) {
    val hue = name.fold(7) { acc, c -> (acc * 31 + c.code) % 360 }.toFloat()
    Box(
        Modifier.size(size).clip(CircleShape).background(Color.hsv(hue, 0.55f, 0.75f)),
        contentAlignment = Alignment.Center
    ) {
        Text(name.take(1).uppercase(), color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = (size.value / 2.4f).sp)
    }
}

/** Notfallnummern. Ein Tipp öffnet die Telefon-App (wählt aber nicht selbst). */
@Composable
fun HelpDialog(onDismiss: () -> Unit) {
    val context = LocalContext.current
    fun call(number: String) = context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$number")))
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Du musst das nicht allein tragen") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Mit jemandem zu reden hilft. Diese Stellen sind für dich da:")
                TextButton(onClick = { call("147") }) { Text("147 Pro Juventute (für Jugendliche)") }
                TextButton(onClick = { call("143") }) { Text("143 Die Dargebotene Hand") }
                TextButton(onClick = { call("144") }) { Text("144 Notfall bei akuter Gefahr") }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Schliessen") } }
    )
}
