# Guía de desarrollo — Diccionario Visual

Estado: **prototipo funcional 0.1.0 (piloto)**. La app compila, tiene 120 palabras en español e inglés, imágenes, audio sintético en español e inglés, y toda la interfaz de navegación, búsqueda, juego, favoritos, progreso y ajustes. El quechua y su audio están pendientes de validación.

## 1. Requisitos

- JDK 17.
- Android SDK con plataforma `android-35` y `build-tools;35.0.0` (o Android Studio reciente).
- Variable `ANDROID_HOME` apuntando al SDK (o `local.properties` con `sdk.dir`, que no se sube a Git).
- Node.js 20 o superior solo para validar contenido.

El repositorio incluye el wrapper de Gradle (`gradlew` / `gradlew.bat`).

## 2. Compilar y probar

```powershell
node tools/validate-content.mjs
.\gradlew.bat testDebugUnitTest assembleDebug
```

APK de depuración:

```text
app\build\outputs\apk\debug\app-debug.apk
```

Si PowerShell bloquea scripts:

```powershell
.\gradlew.bat --% :app:assembleDebug
```

o usar `gradlew.bat` desde CMD.

## 3. Instalar en un celular o emulador

```powershell
adb install -r app\build\outputs\apk\debug\app-debug.apk
```

La app se llama **Diccionario Visual**. No pide ningún permiso, incluido internet. Se puede usar en modo avión.

## 4. Qué hace la versión 0.1.0

- Inicio con 12 categorías y progreso local.
- Categoría con 10 palabras (imagen, español, inglés).
- Detalle de palabra con imagen grande y tarjetas de español, quechua e inglés.
- Audio local en español e inglés (WAV sintético temporal). En quechua se muestra "Pendiente de validación" y el botón está deshabilitado.
- Búsqueda local tolerante a mayúsculas y tildes en español e inglés; quechua vacío hasta validar.
- Juego "Escucha y encuentra" en español e inglés: audio de la palabra, 4 imágenes de la misma categoría, reintentos sin penalización, sin cronómetro.
- Favoritos y progreso guardados con DataStore.
- Ajustes: activar/desactivar sonido, reiniciar progreso con confirmación, créditos y privacidad.
- Sin anuncios, sin cuentas, sin internet, sin analítica, sin permisos.

## 5. Arquitectura

```text
app/src/main/java/com/cristoferdua/diccionariovisual/
  DiccionarioApp.kt          # Application + ImageLoader de Coil con soporte SVG
  MainActivity.kt            # edge-to-edge + Compose
  data/
    Models.kt                # Lexicon, Categoria, Palabra, Idioma
    ContentRepository.kt     # lee assets/lexicon.json
    PreferencesRepository.kt # DataStore: favoritos, vistas, sonido
  audio/AudioPlayer.kt       # Media3 ExoPlayer para assets/audio/*.wav
  domain/SearchAndQuiz.kt    # Buscador y QuizGenerator (lógica pura, con tests)
  ui/
    AppViewModel.kt          # estado UI combinando contenido + DataStore + audio
    DiccionarioVisualApp.kt  # NavHost, rutas, snackbar, estados de carga/error
    theme/                   # paleta, tipografía, formas
    components/              # BarraSuperior, BotonAudio, tarjetas, estados vacíos
    screens/                 # Inicio, Categoría, Palabra, Buscar, Juego, Favoritos, Ajustes, Créditos
content/                     # fuente editable y assets empaquetados (ver content/README.md)
tools/validate-content.mjs   # validador de estructura y assets
app/src/test/...             # pruebas JUnit de búsqueda y generación de rondas
```

Decisiones:

- **Sin servidor:** el contenido viaja dentro del APK; los datos de uso no salen del dispositivo.
- **Almacenamiento local:** `DataStore Preferences` para tres claves (favoritos, vistas, sonido). No hay base de datos relacional.
- **Audio:** un único `ExoPlayer` en el ViewModel; se detiene al salir de la pantalla y en `onStop`.
- **Contenido:** la carpeta `content/` se agrega como `assets` en Gradle. No hay que copiar archivos a `app/src/main/assets`.
- **Imágenes:** SVG de Twemoji cargados desde assets con Coil + `SvgDecoder`; nada se descarga en tiempo de ejecución.
- **Sin permiso INTERNET:** comprobable en `AndroidManifest.xml` y en el APK.

## 6. Limitaciones conocidas (a resolver antes de la versión final)

1. **Quechua pendiente.** Falta decidir variedad y contar con hablante nativo revisor. No se inventaron traducciones. La interfaz ya soporta `qu`, `audio.qu`, `alt.qu` y el juego las habilitará automáticamente cuando existan.
2. **Audio ES/EN sintético temporal.** Debe reemplazarse por locución humana con autorización; el juego y la app no distinguen el origen del WAV.
3. **Ilustraciones provisionales Twemoji.** Sirven para el prototipo, pero el plan pide ilustraciones propias o con licencia adecuada. Twemoji exige atribución CC-BY 4.0 (ya incluida en la app y en `content/licenses`). Si se cambian, actualizar `licenciaImagen` y créditos.
4. **Sin pruebas instrumentadas en dispositivo dentro de este entorno.** Las pruebas unitarias cubren búsqueda y quiz; falta ejecutar la app en un dispositivo físico y en un Android de gama baja.
5. **Sin keystore de release.** Solo se genera APK debug. Para el piloto firmado, crear keystore fuera del repositorio y respaldarlo.
6. **Accesibilidad:** hay buenas prácticas (objetivos grandes, textos alternativos, TalkBack en botones, sin texto en opciones del juego), pero falta una pasada completa con TalkBack y escalado de fuente en dispositivo real.
7. **El modo `--release` del validador falla a propósito** hasta completar quechua y audios.

## 7. Próximos pasos sugeridos

1. Decidir variedad de quechua y hablante nativo revisor.
2. Completar las 120 entradas en `content/lexicon.json` y grabar `audio/<id>_qu.wav`.
3. Reemplazar audio sintético ES/EN por voces humanas autorizadas.
4. Probar el APK en un celular físico (modo avión, TalkBack, fuente grande, gama baja).
5. Hacer la pasada de accesibilidad y corregir hallazgos.
6. Crear el keystore de piloto fuera del repo y firmar la versión 0.1.0 o 1.0.
7. Iniciar el registro de software en INDECOPI cuando exista una versión estable; actualizar `PLAN.md` con la fecha y el expediente.
