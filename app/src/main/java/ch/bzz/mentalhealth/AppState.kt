package ch.bzz.mentalhealth

import androidx.compose.runtime.*

enum class Screen { Auth, Privacy, Home, Checkup, Analysing, Result, Forum, Profile }

/**
 * Der Zustand der ganzen App: wer angemeldet ist, welcher Screen offen ist, Verlauf und Forum.
 * Ändert sich ein Wert hier, zeichnet Compose die betroffenen Screens automatisch neu.
 */
class AppState(private val storage: AppStorage) {
    var user by mutableStateOf(storage.currentUser?.takeIf { storage.accountExists(it) })
        private set
    var screen by mutableStateOf(if (user != null) Screen.Home else Screen.Auth)
    var privacyBack by mutableStateOf(Screen.Auth)   // wohin "Zurück" im Datenschutz führt
    var history by mutableStateOf(user?.let { storage.loadHistory(it) } ?: emptyList())
        private set
    var current by mutableStateOf<CheckupResult?>(null)   // das Ergebnis, das gerade angezeigt wird
    var posts by mutableStateOf(storage.loadPosts())
        private set
    var liked by mutableStateOf(storage.likedPosts())
        private set

    fun newAlias() = newAlias(storage.accountNames())

    // ----- Konto -----
    /** Gibt eine Fehlermeldung zurück, oder null wenn alles geklappt hat. */
    fun register(name: String, password: String, repeat: String, isBzz: Boolean, privacyOk: Boolean): String? {
        if (!isBzz) return "Die App ist nur für Lernende des BZZ."
        if (!privacyOk) return "Bitte bestätige die Datenschutzerklärung."
        if (password.length < 8) return "Das Passwort braucht mindestens 8 Zeichen."
        if (password != repeat) return "Die beiden Passwörter sind nicht gleich."
        if (storage.accountExists(name)) return "Dieser Name ist vergeben. Würfle einen neuen."
        storage.register(name, password)
        enter(name)
        return null
    }

    fun login(name: String, password: String): String? {
        val clean = name.trim()
        if (!storage.checkLogin(clean, password)) return "Name oder Passwort stimmt nicht."
        enter(clean)
        return null
    }

    private fun enter(name: String) {
        storage.currentUser = name
        user = name
        history = storage.loadHistory(name)
        screen = Screen.Home
    }

    fun logout() {
        storage.currentUser = null
        user = null
        history = emptyList()
        screen = Screen.Auth
    }

    fun deleteAccount() {
        user?.let { storage.deleteAccount(it) }
        logout()
    }

    // ----- Checkup -----
    fun finishCheckup(answers: List<Int>, chosenTopics: List<String>, freeText: String) {
        val result = analyse(answers, chosenTopics, freeText)
        current = result
        history = history + result
        user?.let { storage.saveHistory(it, history) }
        screen = Screen.Analysing
    }

    fun toggleMeasure(index: Int) {
        val result = current ?: return
        val measures = result.measures.mapIndexed { i, m -> if (i == index) m.copy(done = !m.done) else m }
        val updated = result.copy(measures = measures)
        current = updated
        history = history.map { if (it.time == result.time) updated else it }
        user?.let { storage.saveHistory(it, history) }
    }

    // ----- Forum -----
    fun addPost(category: String, text: String) {
        val now = System.currentTimeMillis()
        posts = listOf(ForumPost(now, user ?: "anonym", category, text, now, 0)) + posts
        storage.savePosts(posts)
    }

    fun likePost(id: Long) {
        if (id in liked) return
        posts = posts.map { if (it.id == id) it.copy(likes = it.likes + 1) else it }
        liked = liked + id
        storage.savePosts(posts)
        storage.saveLiked(liked)
    }
}
