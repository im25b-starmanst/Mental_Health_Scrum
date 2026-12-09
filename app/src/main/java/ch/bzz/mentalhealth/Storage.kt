package ch.bzz.mentalhealth

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest

/**
 * Speichert alles lokal auf dem Handy (SharedPreferences), als JSON-Text.
 * Prototyp: Für eine echte App gehören Konten und Forum auf einen Server.
 */
class AppStorage(context: Context) {
    private val prefs = context.getSharedPreferences("mental_health_bzz", Context.MODE_PRIVATE)

    // ----- Konten (Name -> Passwort-Hash) -----
    private fun accounts() = JSONObject(prefs.getString("accounts", "{}") ?: "{}")

    private fun hash(name: String, password: String): String =
        MessageDigest.getInstance("SHA-256")
            .digest("bzz1:$name$password".toByteArray())
            .joinToString("") { "%02x".format(it) }

    fun accountExists(name: String) = accounts().has(name)
    fun accountNames(): Set<String> = accounts().keys().asSequence().toSet()
    fun checkLogin(name: String, password: String) = accounts().optString(name) == hash(name, password)

    fun register(name: String, password: String) {
        prefs.edit().putString("accounts", accounts().put(name, hash(name, password)).toString()).apply()
    }

    fun deleteAccount(name: String) {
        val rest = accounts().apply { remove(name) }
        prefs.edit().putString("accounts", rest.toString()).remove("history_$name").apply()
    }

    /** Wer gerade angemeldet ist (null = niemand). */
    var currentUser: String?
        get() = prefs.getString("current_user", null)
        set(value) { prefs.edit().putString("current_user", value).apply() }

    // ----- Checkup-Verlauf pro Konto -----
    fun loadHistory(user: String): List<CheckupResult> {
        val array = JSONArray(prefs.getString("history_$user", "[]") ?: "[]")
        return (0 until array.length()).map { resultFromJson(array.getJSONObject(it)) }
    }

    fun saveHistory(user: String, history: List<CheckupResult>) {
        val array = JSONArray()
        history.forEach { array.put(resultToJson(it)) }
        prefs.edit().putString("history_$user", array.toString()).apply()
    }

    // ----- Forum (in dieser Version nur auf diesem Gerät) -----
    fun loadPosts(): List<ForumPost> {
        val array = JSONArray(prefs.getString("forum_posts", "[]") ?: "[]")
        return (0 until array.length()).map {
            val o = array.getJSONObject(it)
            ForumPost(o.getLong("id"), o.getString("author"), o.getString("category"),
                o.getString("text"), o.getLong("time"), o.getInt("likes"))
        }
    }

    fun savePosts(posts: List<ForumPost>) {
        val array = JSONArray()
        posts.forEach {
            array.put(JSONObject().put("id", it.id).put("author", it.author).put("category", it.category)
                .put("text", it.text).put("time", it.time).put("likes", it.likes))
        }
        prefs.edit().putString("forum_posts", array.toString()).apply()
    }

    fun likedPosts(): Set<Long> = (prefs.getStringSet("liked_posts", emptySet()) ?: emptySet()).map { it.toLong() }.toSet()

    fun saveLiked(ids: Set<Long>) {
        prefs.edit().putStringSet("liked_posts", ids.map { it.toString() }.toSet()).apply()
    }
}

// ----- Umwandlung zwischen Objekt und JSON -----
private fun resultToJson(r: CheckupResult) = JSONObject().apply {
    put("time", r.time); put("score", r.score); put("level", r.level)
    put("title", r.title); put("text", r.text); put("needsHelp", r.needsHelp)
    put("topics", JSONArray().apply { r.topics.forEach { put(it) } })
    put("measures", JSONArray().apply {
        r.measures.forEach { m ->
            put(JSONObject().put("title", m.title).put("minutes", m.minutes).put("text", m.text).put("done", m.done))
        }
    })
}

private fun resultFromJson(o: JSONObject): CheckupResult {
    val topicArray = o.getJSONArray("topics")
    val measureArray = o.getJSONArray("measures")
    return CheckupResult(
        time = o.getLong("time"), score = o.getInt("score"), level = o.getString("level"),
        title = o.getString("title"), text = o.getString("text"),
        topics = (0 until topicArray.length()).map { topicArray.getString(it) },
        measures = (0 until measureArray.length()).map {
            val m = measureArray.getJSONObject(it)
            Measure(m.getString("title"), m.getInt("minutes"), m.getString("text"), m.getBoolean("done"))
        },
        needsHelp = o.getBoolean("needsHelp")
    )
}
