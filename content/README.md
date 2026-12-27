# Contenido del diccionario

Esta carpeta es la **fuente editable** del contenido y, a la vez, se empaqueta como `assets/` de la app (ver `app/build.gradle.kts`). No edites archivos dentro de `app/build/`.

## Estructura

```text
content/
  lexicon.json              # 12 categorías y 120 palabras
  images/
    <id>.svg                # una ilustración por palabra
    categories/<id>.svg     # icono por categoría
  audio/
    <id>_es.wav             # audio en español
    <id>_en.wav             # audio en inglés
    <id>_qu.wav             # pendiente: grabación validada en quechua
  licenses/
    TWEMOJI-CC-BY-4.0.txt   # licencia de las ilustraciones
```

Las rutas de `imagen` y `audio` en `lexicon.json` son relativas a esta carpeta y se cargan como `file:///android_asset/...` o `asset:///...` dentro de la app.

## Campos de una palabra

| Campo | Obligatorio | Descripción |
|---|---|---|
| `id` | Sí | Identificador único e inmutable (`ani_001`, `cas_003`, …). |
| `categoria` | Sí | Debe coincidir con un `id` de `categorias`. |
| `es`, `en` | Sí | Palabra en español e inglés. |
| `qu` | Sí en versión final | Palabra en quechua, **solo** tras validación de un hablante nativo. |
| `variedadQuechua` | Sí en versión final | Variedad acordada (por ejemplo, la variedad que se decida con el revisor). |
| `imagen` | Sí | Ruta relativa, por ejemplo `images/ani_001.svg`. |
| `audio.es`, `audio.en`, `audio.qu` | Sí en versión final | Rutas relativas; en el piloto `es`/`en` existen y `qu` está vacío. |
| `alt.es`, `alt.en`, `alt.qu` | Sí en versión final | Texto alternativo breve para accesibilidad. |
| `estado` | Sí | `borrador`, `revisado` o `aprobado`. |
| `licenciaImagen`, `licenciaAudio` | Sí en versión final | Origen y licencia de cada aporte. |
| `validadoPor`, `fechaValidacion` | Sí en versión final | Responsable de la validación y fecha. |
| `observaciones` | Recomendado | Fuentes, decisiones y pendientes. |

## Estado actual del piloto (diciembre de 2026)

- 120 palabras en español e inglés, 12 categorías.
- Imágenes **provisionales**: Twemoji (CC-BY 4.0). Se usan sin modificaciones; la atribución está en la app y en `licenses/`.
- Audio en español e inglés **sintético temporal** (voces del sistema SAPI). No es la voz infantil final; debe reemplazarse por locución humana con autorización firmada.
- Quechua: **todo pendiente**. No se completó con traducción automática. Cada `qu`, `variedadQuechua`, `alt.qu` y `audio.qu` se llenará con el hablante nativo revisor y una sola variedad acordada.
- Por eso todas las entradas están en `borrador` y `node tools/validate-content.mjs --release` debe fallar hasta completar el quechua.

## Cómo completar una entrada en quechua

1. Acordar la variedad de quechua y el hablante revisor.
2. Editar `qu`, `variedadQuechua`, `alt.qu` y `audio.qu` (archivo `.wav`).
3. Completar `validadoPor`, `fechaValidacion`, `licenciaAudio` y `observaciones`.
4. Cambiar `estado` a `aprobado` solo cuando texto, imagen, audio y textos alternativos estén revisados.
5. Ejecutar `node tools/validate-content.mjs` y luego `node tools/validate-content.mjs --release`.

No divides una palabra en varias entradas ni elimines palabras para "cuadrar" el conteo: la lista de 120 se aprueba antes de producir el lote final.

## Audio

Los WAV actuales son mono, 16 kHz, 16 bits, generados con las voces `Microsoft Helena Desktop` (es-ES) y `Microsoft Zira Desktop` (en-US). Para la versión final se recomienda una voz clara por idioma, 1–3 segundos por palabra, sin música de fondo, con autorización de la persona que presta la voz. La app acepta `.wav`; si se cambia el formato, actualizar las rutas de `lexicon.json`.

## Validación

```powershell
node tools/validate-content.mjs
node tools/validate-content.mjs --release
```

El primer comando permite borradores y avisa cuántos faltan. El segundo exige 120 entradas aprobadas, trilingües, con los tres audios y textos alternativos.
