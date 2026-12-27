# Guía de desarrollo — Diccionario Visual

Estado: **prototipo funcional 0.1.0 (piloto) con rediseño visual y de juegos**. La app compila, pasan las pruebas unitarias (23), tiene 120 palabras en español e inglés, imágenes, audio sintético en español e inglés, y toda la interfaz de navegación, búsqueda, juegos, favoritos, progreso y ajustes. El quechua y su audio están pendientes de validación. Verifiqué el APK en BlueStacks (Inicio, Diccionario, Juegos, Ajustes, categorías, palabras, y los minijuegos).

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

## 4. Qué hace la versión 0.1.0 (con rediseño)

- Fondo animado global con `Canvas`: de día sol con rayos giratorios, halo y nubes a varias velocidades; de noche luna creciente con resplandor, 90 estrellas titilantes, estrella fugaz y nubes tenues. Respeta el tema claro/oscuro.
- Pantalla de inicio tipo home: saludo, tarjeta principal, accesos rápidos (Buscar y Favoritos), progreso, carrusel de categorías y banner de juegos.
- Barra inferior flotante con 4 pestañas: Inicio, Diccionario, Juegos y Ajustes. Las pantallas de detalle (categoría, palabra, juegos, buscar, favoritos, créditos) ocupan toda la pantalla con su propia barra superior.
- Pestaña Diccionario con buscador y las 12 categorías en cuadrícula con progreso.
- Pestaña Juegos con 4 minijuegos: «Escucha y encuentra» (audio → imagen), «Adivina la palabra» (imagen → palabra entre 4 opciones), «Memoria» (4 parejas de imágenes) y «El intruso» (3 imágenes de una categoría y 1 de otra).
- Categoría con 10 palabras (imagen, español, inglés).
- Detalle de palabra con imagen grande y tarjetas de español, quechua e inglés.
- Audio local en español e inglés (WAV sintético temporal). En quechua se muestra "Pendiente de validación" y el botón está deshabilitado.
- Búsqueda local tolerante a mayúsculas y tildes en español e inglés; quechua vacío hasta validar.
- Favoritos y progreso guardados con DataStore.
- Ajustes: tema Automático/Día/Noche, activar/desactivar sonido, reiniciar progreso con confirmación, créditos y privacidad. El botón del cielo en Inicio alterna día/noche.
- Sin anuncios, sin cuentas, sin internet, sin analítica, sin permisos.

## 5. Arquitectura

```text
app/src/main/java/com/cristoferdua/diccionariovisual/
  DiccionarioApp.kt          # Application + ImageLoader de Coil con soporte SVG
  MainActivity.kt            # edge-to-edge + Compose
  data/
    Models.kt                # Lexicon, Categoria, Palabra, Idioma, ModoTema
    ContentRepository.kt     # lee assets/lexicon.json
    PreferencesRepository.kt # DataStore: favoritos, vistas, sonido y modo de tema
  audio/AudioPlayer.kt       # Media3 ExoPlayer para assets/audio/*.wav
  domain/SearchAndQuiz.kt    # Buscador y QuizGenerator (lógica pura, con tests)
  domain/Games.kt            # VisualQuizGenerator, IntrusoGenerator, MemoriaGenerator
  ui/
    AppViewModel.kt          # estado UI combinando contenido + DataStore + audio
    DiccionarioVisualApp.kt  # cielo animado, NavHost, barra inferior, rutas, snackbar
    theme/                   # paleta clara/oscura, tipografía, formas
    components/              # CieloAnimado, BarraNavegacion, BarraSuperior, BotonAudio, tarjetas, estados vacíos
    screens/                 # Inicio (home), Diccionario, Juegos, Juego*, Categoría, Palabra, Buscar, Favoritos, Ajustes, Créditos
content/                     # fuente editable y assets empaquetados (ver content/README.md)
tools/validate-content.mjs   # validador de estructura y assets
app/src/test/...             # pruebas JUnit de búsqueda, quiz y minijuegos
```

Decisiones:

- **Sin servidor:** el contenido viaja dentro del APK; los datos de uso no salen del dispositivo.
- **Almacenamiento local:** `DataStore Preferences` para cuatro claves (favoritos, vistas, sonido y modo de tema). No hay base de datos relacional.
- **Fondo animado:** `CieloAnimado` usa `Canvas` + `rememberInfiniteTransition` (sin recursos externos). El tema oscuro se resuelve con `ModoTema` (Automático/Día/Noche) y `Theme.kt` define paletas clara y oscura.
- **Juegos:** la lógica de generación de rondas es pura y testeable (`SearchAndQuiz.kt` y `Games.kt`); solo se habilitan idiomas con texto (y audio en «Escucha y encuentra»). En «Escucha y encuentra» las opciones no revelan la palabra en `contentDescription`; en «Adivina la palabra» la imagen usa una descripción neutra.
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
