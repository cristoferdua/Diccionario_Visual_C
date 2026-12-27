# Diccionario Visual Trilingüe (español–quechua–inglés)

Aplicación Android **offline** de diccionario visual para niños de 4 a 8 años: imágenes, palabras y audio en español, quechua e inglés.

- **Repositorio oficial:** <https://github.com/cristoferdua/Diccionario_Visual_C>
- **Plan maestro y ruta RENACYT:** [PLAN.md](PLAN.md)
- **Guía de desarrollo y estado actual:** [docs/DESARROLLO.md](docs/DESARROLLO.md)
- **Contenido y licencias:** [content/README.md](content/README.md)

## Estado: prototipo 0.1.0 (piloto)

Ya existe la app Android (Kotlin + Jetpack Compose) con:

- 120 palabras en 12 categorías, en español e inglés.
- Imágenes provisionales Twemoji y audio sintético temporal en español e inglés.
- Inicio, categorías, tarjeta de palabra, búsqueda, juego «Escucha y encuentra», favoritos, progreso local y ajustes.
- Sin permisos, sin internet, sin anuncios, sin cuentas y sin recopilación de datos.

**Pendiente crítico:** el vocabulario y el audio en quechua no están completados. No se usó traducción automática: deben ser validados por un hablante nativo de la variedad que se decida. Hasta entonces, la app marca el quechua como «Pendiente de validación» y el validador `--release` falla a propósito.

## Compilar

Requisitos: JDK 17, Android SDK 35 y Node.js 20+ (solo para validar contenido).

```powershell
node tools/validate-content.mjs
.\gradlew.bat testDebugUnitTest assembleDebug
```

El APK de depuración queda en `app\build\outputs\apk\debug\app-debug.apk`. Más detalles en [docs/DESARROLLO.md](docs/DESARROLLO.md).

Antes de trabajar en el proyecto, leer [PLAN.md](PLAN.md), en especial las secciones 2 (RENACYT), 3 (producto) y 10 (decisiones pendientes).
