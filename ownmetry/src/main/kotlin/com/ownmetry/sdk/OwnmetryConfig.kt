package com.ownmetry.sdk

/**
 * Configuracion de una fuente no-web (app movil).
 *
 * @param base  URL base de la instalacion de Ownmetry (termina en `/`).
 * @param siteId identificador publico del sitio (no es una credencial).
 * @param token token de la fuente, creado en Ajustes -> "Fuentes API y movil".
 */
data class OwnmetryConfig(
    val base: String,
    val siteId: String,
    val token: String,
    val sessionIdleMillis: Long = 30 * 60 * 1000L,
) {
    val endpoint: String
        get() = base.trimEnd('/') + "/collect.php"
}
