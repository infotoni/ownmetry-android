# Ownmetry SDK — Android (Kotlin)

Librería nativa para enviar eventos a [Ownmetry](https://ownmetry.com) desde
una app Android. Sin dependencias externas (solo `HttpURLConnection` y
`SharedPreferences`).

## Instalación

### Maven Central (próximamente)

```kotlin
implementation("com.ownmetry:ownmetry-android:0.1.0")
```

### JitPack

```kotlin
// settings.gradle.kts
dependencyResolutionManagement {
    repositories { maven { url = uri("https://jitpack.io") } }
}
// build.gradle.kts
implementation("com.github.infotoni:ownmetry-android:0.1.0")
```

### Sin gestor (desarrollo)

Copia la carpeta `ownmetry/src/main/kotlin` a tu módulo.

## Uso

```kotlin
// 1. Configura (una vez, p. ej. en Application.onCreate)
Ownmetry.configure(
    OwnmetryConfig(
        base = "https://tudominio.com/ownmetry/",
        siteId = "sitio_publico",
        token = "tok_xxx",   // Ajustes → "Fuentes API y móvil"
    ),
    context = this,
)

// 2. Consiente cuando el usuario acepta tu aviso de privacidad
Ownmetry.consent(true)

// 3. Registra pantallas y eventos
Ownmetry.screen("/checkout")
Ownmetry.track("compra", mapOf("plan" to "pro"))
```

## Requisitos

- `INTERNET` (ver `AndroidManifest.xml`).
- minSdk 21.

## Privacidad

- No se envía advertising ID (GAID) ni se hace fingerprinting.
- Sin `consent(true)` no se envía nada; `consent(false)` borra la cola.
- `visitor_id`/`session_id` son aleatorios, persistidos en la app.

## Documentación y soporte

- Producto: https://ownmetry.com
- Contrato HTTP: https://ownmetry.com (documentación de integración)

## Licencia

MIT. Ver `LICENSE`.
