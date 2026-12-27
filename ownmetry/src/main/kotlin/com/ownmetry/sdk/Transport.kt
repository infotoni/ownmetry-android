package com.ownmetry.sdk

import java.net.HttpURLConnection
import java.net.URL

/**
 * Envio HTTP al collector. Sin dependencias externas. Reintenta con backoff
 * solo ante errores transitorios (red / 5xx); los errores 4xx no se reintentan.
 */
internal class Transport(private val config: OwnmetryConfig) {

    /** @return true si el evento quedo confirmado (204). */
    fun send(payload: String): Boolean {
        var attempt = 0
        while (attempt < MAX_ATTEMPTS) {
            val status = post(payload)
            if (status == 204) return true
            if (status in 400..499) return false // error del cliente
            attempt++
            if (attempt < MAX_ATTEMPTS) {
                try {
                    Thread.sleep(BACKOFF_MS * attempt)
                } catch (_: InterruptedException) {
                    return false
                }
            }
        }
        return false
    }

    private fun post(payload: String): Int {
        val conn = URL(config.endpoint).openConnection() as HttpURLConnection
        return try {
            conn.requestMethod = "POST"
            conn.setRequestProperty("Content-Type", "application/json")
            conn.setRequestProperty("Accept", "*/*")
            conn.setRequestProperty("Authorization", "Bearer ${config.token}")
            conn.connectTimeout = TIMEOUT_MS
            conn.readTimeout = TIMEOUT_MS
            conn.doOutput = true
            conn.outputStream.use { it.write(payload.toByteArray(Charsets.UTF_8)) }
            conn.responseCode
        } catch (_: Exception) {
            0
        } finally {
            conn.disconnect()
        }
    }

    private companion object {
        const val MAX_ATTEMPTS = 3
        const val TIMEOUT_MS = 5_000
        const val BACKOFF_MS = 500L
    }
}
