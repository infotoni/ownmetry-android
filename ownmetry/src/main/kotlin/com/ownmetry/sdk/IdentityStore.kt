package com.ownmetry.sdk

import android.content.Context
import java.security.SecureRandom

/**
 * Identidad de primera parte (visitor_id y session_id) persistida en la app.
 * No hay cookies en movil: se guarda en SharedPreferences.
 */
internal class IdentityStore(context: Context) {
    private val prefs = context.getSharedPreferences("ownmetry", Context.MODE_PRIVATE)
    private val random = SecureRandom()

    /** Identificador aleatorio por instalacion (se genera una vez). */
    fun visitorId(): String {
        prefs.getString(KEY_VISITOR, null)?.let { return it }
        val id = randomId(24)
        prefs.edit().putString(KEY_VISITOR, id).apply()
        return id
    }

    /** Sesion renovada tras [idleMillis] de inactividad. */
    fun sessionId(idleMillis: Long): String {
        val now = System.currentTimeMillis()
        val last = prefs.getLong(KEY_LAST_SEEN, 0L)
        val existing = prefs.getString(KEY_SESSION, null)
        if (existing != null && (last == 0L || now - last <= idleMillis)) {
            return existing
        }
        val id = "s" + randomId(16)
        prefs.edit().putString(KEY_SESSION, id).apply()
        return id
    }

    fun touch() {
        prefs.edit().putLong(KEY_LAST_SEEN, System.currentTimeMillis()).apply()
    }

    private fun randomId(length: Int): String {
        val alphabet = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789_-"
        val sb = StringBuilder(length)
        repeat(length) { sb.append(alphabet[random.nextInt(alphabet.length)]) }
        return sb.toString()
    }

    private companion object {
        const val KEY_VISITOR = "visitor_id"
        const val KEY_SESSION = "session_id"
        const val KEY_LAST_SEEN = "last_seen_at"
    }
}
