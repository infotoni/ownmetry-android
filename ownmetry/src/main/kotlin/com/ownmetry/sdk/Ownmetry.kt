package com.ownmetry.sdk

import android.content.Context
import android.util.DisplayMetrics
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.UUID

/**
 * Punto de entrada del SDK de Ownmetry para Android.
 *
 *   Ownmetry.configure(OwnmetryConfig(...), context)
 *   Ownmetry.consent(true)
 *   Ownmetry.screen("/checkout")
 *   Ownmetry.track("compra", mapOf("plan" to "pro"))
 */
object Ownmetry {

    private const val NAME_PATTERN = "[a-z][a-z0-9_]{0,63}"

    private var config: OwnmetryConfig? = null
    private var appContext: Context? = null
    private var identity: IdentityStore? = null
    private var queue: EventQueue? = null

    @Volatile
    private var consented = false

    @Volatile
    private var currentPath = "/"

    /** Configura la fuente. Se llama una vez (p. ej. en Application.onCreate). */
    fun configure(cfg: OwnmetryConfig, context: Context) {
        val app = context.applicationContext
        config = cfg
        appContext = app
        identity = IdentityStore(app)
        queue = EventQueue(Transport(cfg))
        consented = false
    }

    /**
     * Señal de consentimiento. Sin `true` no se envía nada; `false` borra la
     * cola y detiene el envío. La UI de consentimiento es responsabilidad de la
     * app (Ownmetry no usa advertising ID ni requiere ATT).
     */
    fun consent(granted: Boolean) {
        consented = granted
        if (!granted) {
            queue?.clear()
            currentPath = "/"
        }
    }

    /** Registra una pantalla como page_view (equivale a una página) y la deja como ruta actual. */
    fun screen(path: String) {
        currentPath = normalizePath(path)
        track("page_view")
    }

    /** Registra un evento personalizado en la pantalla actual. */
    fun track(name: String, properties: Map<String, Any?> = emptyMap()) {
        if (!Regex(NAME_PATTERN).matches(name)) return
        val cfg = config ?: return
        val id = identity ?: return
        if (!consented) return

        val event = linkedMapOf<String, Any?>(
            "schema_version" to 1,
            "site_id" to cfg.siteId,
            "event_id" to UUID.randomUUID().toString(),
            "name" to name,
            "path" to currentPath,
            "client_at" to isoNow(),
            "session_id" to id.sessionId(cfg.sessionIdleMillis),
            "visitor_id" to id.visitorId(),
            "lang" to language(),
            "properties" to sanitize(properties),
            "consent" to "granted",
        )
        screenSize()?.let { event["screen"] = it }
        id.touch()
        queue?.enqueue(JSONObject(event).toString())
    }

    private fun normalizePath(path: String): String {
        val trimmed = path.trim().trimStart('/')
        return if (trimmed.isEmpty()) "/" else "/$trimmed"
    }

    private fun sanitize(properties: Map<String, Any?>): Map<String, Any> {
        val out = LinkedHashMap<String, Any>()
        for ((key, value) in properties) {
            if (out.size >= 10) break
            when (value) {
                is String -> if (value.length <= 128) out[key] = value
                is Boolean -> out[key] = value
                is Number -> if (value.toDouble().isFinite()) out[key] = value
            }
        }
        return out
    }

    private fun language(): String? {
        val tag = Locale.getDefault().toLanguageTag()
        return tag.takeIf { it.isNotBlank() }
    }

    private fun screenSize(): String? {
        val ctx = appContext ?: return null
        val metrics: DisplayMetrics = ctx.resources.displayMetrics
        val w = metrics.widthPixels
        val h = metrics.heightPixels
        return if (w > 0 && h > 0) "${w}x$h" else null
    }

    private fun isoNow(): String {
        // SimpleDateFormat no es thread-safe: se crea una instancia por llamada.
        val format = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US)
        format.timeZone = TimeZone.getTimeZone("UTC")
        return format.format(Date())
    }
}
