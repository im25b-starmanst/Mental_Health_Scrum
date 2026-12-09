package ch.bzz.mentalhealth

import kotlin.math.roundToInt
import kotlin.random.Random

// ===== Datenklassen =====

/** Eine Frage des Checkups. highIsBad = true heisst: ein hoher Wert ist schlecht (z. B. Stress). */
data class Question(
    val title: String,
    val answers: List<String>,
    val emojis: List<String>? = null,
    val highIsBad: Boolean = false
)

data class Measure(val title: String, val minutes: Int, val text: String, val done: Boolean = false)

data class CheckupResult(
    val time: Long,
    val score: Int,          // 0 bis 100
    val level: String,       // "gut", "mittel" oder "hoch"
    val title: String,
    val text: String,
    val topics: List<String>,
    val measures: List<Measure>,
    val needsHelp: Boolean
)

data class ForumPost(
    val id: Long,
    val author: String,
    val category: String,
    val text: String,
    val time: Long,
    val likes: Int
)

// ===== Inhalte (hier kannst du Texte, Fragen und Massnahmen anpassen) =====

val questions = listOf(
    Question("Wie ist deine Stimmung heute?", listOf("Sehr schlecht", "Schlecht", "Okay", "Gut", "Super"),
        listOf("😞", "🙁", "😐", "🙂", "😄")),
    Question("Wie viel Energie hast du heute?", listOf("Leer", "Müde", "Okay", "Fit", "Voller Energie"),
        listOf("😴", "🥱", "😐", "🙂", "⚡")),
    Question("Wie hast du in den letzten Nächten geschlafen?", listOf("Sehr schlecht", "Schlecht", "Geht so", "Gut", "Sehr gut")),
    Question("Wie sehr stressen dich Schule und Lehrbetrieb?", listOf("Gar nicht", "Wenig", "Mittel", "Stark", "Extrem"), highIsBad = true),
    Question("Wie sehr belasten dich Konflikte oder Menschen um dich herum?", listOf("Gar nicht", "Wenig", "Mittel", "Stark", "Extrem"), highIsBad = true),
    Question("Hattest du Zeit zum Abschalten?", listOf("Nie", "Selten", "Manchmal", "Oft", "Täglich"))
)

val topics = listOf("Schule", "Lehrbetrieb", "Freunde", "Familie", "Beziehung", "Schlafmangel", "Social Media", "Zukunft", "Geld")
val forumCategories = listOf("Schule & Lehre", "Stress", "Schlaf", "Menschen", "Tipps")

/** Zu jeder Frage (gleiche Reihenfolge wie oben) gibt es eine passende Massnahme. */
private val measureForQuestion = listOf(
    Measure("Kurz an die frische Luft", 10, "Ein Spaziergang um den Block reicht, um den Kopf zu lüften."),
    Measure("Wasser und Bewegung", 5, "Trink ein Glas Wasser und dehne dich oder nimm die Treppe."),
    Measure("Handy früher weglegen", 30, "Leg das Handy 30 Minuten vor dem Schlafen weg und stell einen normalen Wecker."),
    Measure("4-6-Atmung in der Pause", 3, "4 Sekunden einatmen, 6 Sekunden ausatmen, drei Minuten lang."),
    Measure("Eine Person anschreiben", 5, "Schreib jemandem, bei dem du dich wohlfühlst: „Wie geht’s dir?“"),
    Measure("Zehn Minuten nur für dich", 10, "Musik, Gamen oder Spazieren, ohne schlechtes Gewissen.")
)

// ===== Auswertung =====

/** Wie gut ist dieser Bereich? 1 = schlecht, 5 = gut (bei highIsBad wird der Wert umgedreht). */
private fun goodness(answers: List<Int>, i: Int) = if (questions[i].highIsBad) 6 - answers[i] else answers[i]

/** Wohlbefinden von 0 bis 100. */
fun calculateScore(answers: List<Int>): Int {
    val sum = questions.indices.sumOf { goodness(answers, it) }
    return ((sum - 6) / 24f * 100).roundToInt()
}

private val crisisWords = Regex("suizid|umbringen|nicht mehr leben|leben beenden|ritzen|selbstverletz|sterben will|tot sein", RegexOption.IGNORE_CASE)
fun isCrisis(text: String) = crisisWords.containsMatchIn(text)

/** Auswertung direkt auf dem Handy: Score, Stufe, Text und die drei schwächsten Bereiche als Massnahmen. */
fun analyse(answers: List<Int>, chosenTopics: List<String>, freeText: String): CheckupResult {
    val score = calculateScore(answers)
    val level = when {
        score >= 70 -> "gut"
        score >= 45 -> "mittel"
        else -> "hoch"
    }
    val (title, text) = when (level) {
        "gut" -> "Du bist ziemlich stabil" to "Dein Checkup sieht gut aus. Halte fest, was dir guttut, und achte auf kleine Warnzeichen, bevor sie grösser werden."
        "mittel" -> "Du bist angespannt" to "Einiges drückt gerade auf deine Stimmung. Mit kleinen Pausen verhinderst du, dass es mehr wird."
        else -> "Gerade ist es sehr viel" to "Dein Checkup zeigt eine starke Belastung. Das ist kein Versagen, sondern ein Signal. Such dir bitte heute noch Unterstützung."
    }
    val weakest = questions.indices.sortedBy { goodness(answers, it) }.take(3)
    return CheckupResult(
        time = System.currentTimeMillis(), score = score, level = level, title = title, text = text,
        topics = chosenTopics.take(3), measures = weakest.map { measureForQuestion[it] },
        needsHelp = level == "hoch" || isCrisis(freeText)
    )
}

// ===== Kleine Helfer =====

/** Würfelt einen anonymen Namen wie anonym_5312, der noch nicht vergeben ist. */
fun newAlias(taken: Set<String>): String {
    var name: String
    do { name = "anonym_" + Random.nextInt(100, 10000) } while (name in taken)
    return name
}

fun timeAgo(time: Long): String {
    val minutes = (System.currentTimeMillis() - time) / 60000
    return when {
        minutes < 1 -> "gerade eben"
        minutes < 60 -> "vor $minutes Min."
        minutes < 1440 -> "vor ${minutes / 60} Std."
        else -> "vor ${minutes / 1440} Tg."
    }
}

fun formatDate(time: Long): String =
    java.text.SimpleDateFormat("d. MMM", java.util.Locale("de", "CH")).format(java.util.Date(time))
