# Plan maestro — Diccionario Visual Trilingüe (español–quechua–inglés)

**Repositorio oficial:** <https://github.com/cristoferdua/Diccionario_Visual_C>  
**Rama principal:** `main`  
**Estado:** planificación. El repositorio todavía no contiene código de la app.  
**Documento base para próximas sesiones:** este archivo (`PLAN.md`).  
**Requisitos RENACYT revisados:** diciembre de 2026 (fuentes oficiales al final).  
**Supuestos de trabajo:** app para Android, niños de 4 a 8 años, 120 palabras iniciales, tres idiomas, uso sin internet.

> **Aviso importante:** este plan es una guía de trabajo, no una asesoría legal ni una garantía de calificación. La calificación RENACYT la realiza únicamente CONCYTEC según el reglamento y la evaluación oficial. Antes de postular hay que verificar la normativa vigente y, si es posible, confirmar por escrito los casos ambiguos con CONCYTEC.

---

## 0. Contexto para la próxima sesión

- **Repositorio:** <https://github.com/cristoferdua/Diccionario_Visual_C>
- **Rama:** `main`
- **Carpeta local actual:** `C:\Users\crist\Documents\PROYECTOS\diccionario visual`
- **Estado actual del repo:** prototipo Android 0.1.0 en `app/` y contenido en `content/` (12 categorías, 120 palabras en español e inglés, imágenes Twemoji provisionales y audio ES/EN sintético temporal). El quechua y su audio están pendientes de validación. Ver `docs/DESARROLLO.md` y `content/README.md`.
- **Remoto configurado:** `origin` apunta al repositorio de GitHub indicado arriba.

Antes de programar o crear contenido en una nueva sesión:

1. Leer este documento completo, en especial las secciones 2, 3 y 4.
2. Revisar las decisiones pendientes de la sección 10.
3. No inventar traducciones al quechua ni usar traducción automática sin revisión de un hablante nativo.
4. No prometer ni anunciar el registro RENACYT hasta contar con la constancia o resolución oficial.
5. No subir contraseñas, tokens, datos personales de niños, audios de menores ni documentos de identidad.
6. Actualizar este archivo cuando cambie una decisión importante.

Flujo de trabajo con Git:

```powershell
git pull
git add .
git commit -m "docs: descripción breve del cambio"
git push origin main
```

Para clonar en otra computadora:

```powershell
git clone https://github.com/cristoferdua/Diccionario_Visual_C.git
```

---

## 1. Resumen ejecutivo

### 1.1 Producto

Aplicación Android **offline** de diccionario visual trilingüe para niños de 4 a 8 años:

- **Idiomas:** español, quechua (una variedad validada) e inglés.
- **Primera versión:** 120 palabras en 12 categorías, 10 palabras por categoría.
- **Cada palabra:** imagen, texto en los tres idiomas y audio en los tres idiomas.
- **Modos:** explorar por categorías, buscar, escuchar y encontrar, favoritos.
- **Principios:** sin anuncios, sin cuentas, sin compras, sin internet y sin recolección de datos personales.
- **Accesibilidad:** audio primero, botones grandes, buen contraste, sin tiempos límite y compatible con TalkBack.

### 1.2 Hallazgo clave sobre RENACYT

La app por sí sola **no completa** los requisitos de RENACYT para un estudiante de pregrado:

- El **certificado de derecho de autor por software** otorgado por INDECOPI vale **1 punto**.
- Un **estudiante de pregrado** necesita como mínimo **9 puntos en Producción Total** y **1 punto en Formación** (constancia de matrícula) para llegar al mínimo de **10 puntos** del Nivel VII.
- Por lo tanto, **app + certificado de software = 2 puntos totales**, insuficiente.

La app debe ser la base de un proyecto más amplio: producto tecnológico + validación con usuarios + artículo científico + paquete tecnológico + registro de software. Este plan organiza todo eso.

### 1.3 Resultados esperados

1. App Android v1.0 firmada y funcional sin internet.
2. Certificado de derecho de autor por software (INDECOPI).
3. Informe de validación con docentes, hablantes de quechua y niños.
4. Paquete tecnológico armado con la oficina de transferencia de la universidad.
5. Artículo científico enviado a una revista indexada en Scopus, WoS o SciELO.
6. Carpeta de evidencias y postulación de Incorporación en CTI Vitae cuando se cumplan los puntos.

---

## 2. RENACYT: requisitos, puntajes y estrategia

### 2.1 Qué es y cómo se solicita

RENACYT es el Registro Nacional Científico, Tecnológico y de Innovación Tecnológica de CONCYTEC. La primera solicitud se llama **Incorporación** y se presenta por la plataforma **CTI Vitae**.

- Modalidad: **ventanilla abierta** durante todo el año.
- Plazo de respuesta: **30 días hábiles**, prorrogables hasta por **20 días hábiles** adicionales.
- Si no estás de acuerdo con la respuesta: reconsideración o apelación dentro de **15 días hábiles**.
- La información registrada tiene carácter de **declaración jurada**.
- La constancia de matrícula debe corresponder al semestre en que se solicita la calificación.

### 2.2 Criterios y puntajes relevantes

| Criterio | Ítem | Puntos |
|---|---|---:|
| Formación | Constancia de matrícula en educación superior | 1 |
| Formación | Grado de bachiller o egresado | 2 |
| Formación | Título profesional | 4 |
| Formación | Grado de magíster | 6 |
| Formación | Grado de doctor | 10 |
| Producción Total | Artículo Scopus o WoS Q1 | 5 |
| Producción Total | Artículo Scopus o WoS Q2 | 4 |
| Producción Total | Artículo Scopus o WoS Q3 | 3 |
| Producción Total | Artículo Scopus o WoS Q4 | 2 |
| Producción Total | Conference Proceedings Scopus/WoS o artículo SciELO | 1 |
| Producción Total | Patente de invención, certificado de obtentor o paquete tecnológico | 3 |
| Producción Total | Patente de modelo de utilidad o certificado de derecho de autor por software | 1 |
| Producción Total | Libro de investigación con revisión por pares | 2 |
| Producción Total | Capítulo de libro de investigación con revisión por pares | 1 |
| Asesoría | Tesis de doctorado / magíster / bachiller o título | 2 / 1 / 0.5 |

Reglas adicionales:

- En Formación se considera solo el puntaje del **máximo grado o título** alcanzado, con un tope de 10 puntos.
- En Producción Total hay que cumplir como mínimo con uno de los indicadores de artículos, propiedad intelectual o libros.
- Para estudiantes de pregrado, el mínimo de **Producción Total es 9 puntos** (no 6).
- Debe existir al menos **una producción de los últimos 3 años**.
- Para propiedad intelectual solo cuentan registros **concedidos y registrados**; no basta una solicitud en trámite.
- En artículos se consideran Scopus, Web of Science (colección principal) y SciELO. El cuartil se determina según el año de publicación.
- No puntúan editoriales, cartas al editor, resúmenes de congresos, pósters, simposios, erratas ni otros documentos que no tengan estructura de artículo científico.
- Los libros y capítulos deben ser resultado de investigación y contar con revisión por pares.

### 2.3 Niveles

| Nivel | Puntaje total |
|---|---:|
| Investigador Distinguido | 200 a más, además de índice h ≥ 10 |
| Nivel I | 160–199 |
| Nivel II | 100–159 |
| Nivel III | 70–99 |
| Nivel IV | 50–69 |
| Nivel V | 35–49 |
| Nivel VI | 25–34 |
| Nivel VII | 10–24 |

Para un estudiante de pregrado, la entrada mínima es el **Nivel VII**: 9 puntos de producción + 1 de formación = 10.

### 2.4 Cuentas reales para este proyecto

La siguiente tabla es referencial. Todos los productos deben ser válidos y aceptados por CONCYTEC.

| Escenario (además de la app) | Producción | Formación | Total | ¿Alcanza para Nivel VII? |
|---|---:|---:|---:|---|
| Solo certificado de derecho de autor por software | 1 | 1 | 2 | No |
| Software + paquete tecnológico | 4 | 1 | 5 | No |
| Software + paquete tecnológico + artículo Q3 | 7 | 1 | 8 | No |
| Software + paquete tecnológico + artículo Q2 | 8 | 1 | 9 | No: falta 1 punto de producción y 1 de total |
| Software + paquete tecnológico + artículo Q1 | 9 | 1 | 10 | Sí, Nivel VII |
| Software + paquete tecnológico + artículo Q2 + SciELO o conference | 9 | 1 | 10 | Sí, Nivel VII |
| Sin paquete tecnológico: Q1 + Q2 + software | 10 | 1 | 11 | Sí, Nivel VII |
| **Meta recomendada con colchón:** Q1/Q2 + paquete tecnológico + software + 1 punto extra (SciELO, conference o capítulo) | **9–10** | **1** | **10–11** | **Sí, con margen** |

**Conclusión:** la meta realista es acumular **10 o 11 puntos de producción** (no solo 9) para tener margen ante una observación de CONCYTEC.

**Nota sobre el momento de postular:** si al presentar la solicitud ya cuentas con grado de bachiller o egresado y CONCYTEC no te clasifica como estudiante de pregrado, la formación podría valer 2 puntos y el mínimo de producción sería 6, pero el total mínimo sigue siendo 10; es decir, necesitarías 8 puntos de producción. Por ejemplo: software (1) + paquete tecnológico (3) + artículo Q2 (4) = 8, más 2 de formación = 10. **Confirmar este caso con CONCYTEC antes de decidir el momento de postular.**

### 2.5 Ruta RENACYT propuesta

| Fuente de puntaje | Puntos | Cómo se obtiene | Evidencia principal | Plazo y riesgo |
|---|---:|---|---|---|
| Certificado de derecho de autor por software | 1 | Registro del software ante INDECOPI | Certificado o título otorgado; código y documentación depositados | Hasta 120 días hábiles; tasa referencial S/ 357.70 (verificar TUPA vigente) |
| Paquete tecnológico | 3 | Documento integral del conocimiento y la tecnología listos para implementar y transferir, construido con la oficina de transferencia de la universidad | Dossier técnico, guías, costos, validación, plan de implementación y transferencia | No es automático: CONCYTEC evalúa el sustento. Confirmar criterios antes de invertir tiempo |
| Artículo científico Scopus/WoS | 2–5 | Artículo de investigación sobre el desarrollo y la validación de la app, con asesor y coautores | Artículo aceptado/publicado; revista y cuartil verificables en el año de publicación | Revisión por pares: normalmente varios meses; riesgo de rechazo |
| Artículo SciELO o conference Scopus/WoS | 1 | Artículo o ponencia publicada en medio indexado | Publicación verificable | Más alcanzable que Q1/Q2; sirve como punto extra |
| Libro o capítulo de investigación | 1–2 | Publicación derivada de la investigación, con revisión por pares | ISBN, dictamen de pares, validación institucional | Opcional; no sirve un manual sin revisión por pares |
| Formación | 1 | Constancia de matrícula del semestre en que se postula | Constancia oficial | Se obtiene al momento de postular |

Recomendaciones estratégicas:

- **Meta:** 10–11 puntos de producción + 1 de formación.
- **Prioridad 1:** registrar el software en INDECOPI apenas exista una versión estable v1.0.
- **Prioridad 2:** involucrar temprano a un docente asesor y a la oficina de transferencia tecnológica (OTRI) para validar la viabilidad del paquete tecnológico.
- **Prioridad 3:** diseñar el piloto con rigor suficiente para publicar. Para Q1/Q2 probablemente se necesite grupo comparativo y un diseño más robusto; definir con el asesor.
- **Prioridad 4:** obtener un punto extra con SciELO, conference o capítulo como respaldo.
- No fragmentar una misma app en varias solicitudes de software ni registrar trabajos triviales solo para sumar puntos. Debe ser producción genuina y trazable.
- Confirmar por escrito con CONCYTEC: tratamiento del paquete tecnológico, clasificación al egresar como bachiller, cuartil aplicable y fecha de vigencia de la constancia de matrícula.
- Usar el simulador oficial de RENACYT como referencia, sabiendo que no es vinculante.

### 2.6 Pasos para la Incorporación

1. Crear y actualizar el perfil en CTI Vitae; registrar ORCID, DNI, formación y producción.
2. Obtener los sustentos: certificado de software, artículo publicado, constancia de matrícula, dossier del paquete tecnológico.
3. Verificar el reglamento y la guía vigentes antes de enviar.
4. Presentar la solicitud de **Incorporación**.
5. Hacer seguimiento durante el plazo de 30 días hábiles (hasta 50 en total).
6. Si hay observaciones o respuesta negativa, evaluar reconsideración o apelación dentro de 15 días hábiles.

### 2.7 Fuentes oficiales consultadas

- Servicio RENACYT – requisitos, niveles, puntajes y plazos: <https://www.gob.pe/9648-ser-parte-del-registro-nacional-cientifico-tecnologico-y-de-innovacion-tecnologica-renacyt>
- Servicio RENACYT – preguntas frecuentes (puntajes, estudiantes, registro de propiedad intelectual, libros, paquete tecnológico): <https://servicio-renacyt.concytec.gob.pe/normativas/preguntas-frecuentes/>
- Base de conocimiento CONCYTEC – estudiantes necesitan 9 puntos de producción: <https://conocimiento.concytec.gob.pe/preguntas/renacyt/en-caso-de-los-estudiantes-es-de-cumplimiento-obligatorio-acumular-unpuntaje-minimo-de-seis-6-puntos-en-el-criterio-de-produccion-total/>
- Base de conocimiento CONCYTEC – definición de paquete tecnológico: <https://conocimiento.concytec.gob.pe/preguntas/renacyt/48-que-es-un-paquete-tecnologico/>
- Plataforma RENACYT – reglamento: <https://servicio-renacyt.concytec.gob.pe/normativas/reglamento/>
- INDECOPI – registrar una obra (incluye software): <https://www.gob.pe/83358-registrar-una-obra-en-el-indecopi>

---

## 3. Producto: Diccionario Visual Trilingüe

### 3.1 Público y propuesta de valor

- **Usuario principal:** niños de 4 a 8 años, con o sin experiencia lectora.
- **Usuarios secundarios:** padres, cuidadores y docentes de educación inicial, primaria y educación intercultural bilingüe.
- **Propuesta:** aprender palabras en español, quechua e inglés mediante imágenes, sonido y juego, sin internet y sin distracciones comerciales.
- **Nombre:** provisional “Diccionario Visual Trilingüe”. El nombre final, logo y paleta se definen en la fase 0.

### 3.2 Alcance del MVP

| Incluido en la primera versión | Fuera de la primera versión |
|---|---|
| Android, una sola aplicación | iOS, versión web, escritorio |
| 120 palabras en 12 categorías | 500 o más palabras |
| Tres idiomas: español, quechua, inglés | Otros idiomas o variedades de quechua |
| Imagen, texto y audio por palabra | Oraciones de ejemplo, conjugaciones, definiciones largas |
| Explorar por categorías, buscar, escuchar y encontrar, favoritos | Cuentas, nube, sincronización, redes sociales |
| Progreso local simple | Rankings, puntajes competitivos, monedas o recompensas adictivas |
| Sin anuncios, sin compras, sin internet | Publicidad, suscripciones, compras dentro de la app |
| Créditos y licencias visibles para adultos | Panel docente, reportes descargables |

### 3.3 Categorías y cantidad

12 categorías × 10 palabras = **120 entradas**:

1. Animales
2. Cuerpo humano
3. Alimentos
4. Casa
5. Escuela
6. Naturaleza
7. Ropa
8. Medios de transporte
9. Oficios
10. Emociones
11. Acciones
12. Colores y formas

La lista exacta de palabras se aprueba en la fase 1. Debe evitar ambigüedades visuales, palabras demasiado abstractas para niños pequeños y términos con carga cultural delicada.

### 3.4 Experiencia de uso

1. **Inicio:** cuadrícula de categorías con ilustración y nombre; audio opcional al tocar.
2. **Categoría:** lista o cuadrícula de palabras con imagen.
3. **Tarjeta de palabra:** imagen grande, palabra en los tres idiomas y botón de audio por idioma. Se puede avanzar o retroceder sin volver al inicio.
4. **Buscar:** búsqueda por texto en español, inglés o quechua; tolerante a mayúsculas y tildes en español.
5. **Escuchar y encontrar:** suena una palabra en el idioma elegido y el niño elige entre 3 o 4 imágenes. Sin cronómetro, sin sonidos negativos, sin pérdida de progreso.
6. **Favoritos:** palabras guardadas en el dispositivo.
7. **Ajustes:** orden de idiomas, sonido activado/desactivado, reiniciar progreso, créditos y política de privacidad.
8. **Progreso local:** palabras exploradas y favoritas; se puede reiniciar. No se envía nada a ningún servidor.

### 3.5 Requisitos funcionales y criterios de aceptación

| ID | Requisito | Criterio de aceptación |
|---|---|---|
| RF-01 | Mostrar categorías | Se ven las 12 categorías, cada una abre su listado |
| RF-02 | Tarjeta de palabra | Muestra imagen, palabra en ES, EN y QU y tres botones de audio |
| RF-03 | Reproducir audio | Cada audio se reproduce completo, sin internet, y se detiene al salir de la pantalla |
| RF-04 | Navegar dentro de categoría | Se puede pasar a la palabra siguiente/anterior sin volver al inicio |
| RF-05 | Buscar | Encuentra por texto en cualquiera de los tres idiomas; muestra estado vacío claro |
| RF-06 | Escuchar y encontrar | Genera rondas con 3 o 4 opciones; retroalimentación positiva; no hay tiempo límite |
| RF-07 | Favoritos | Agregar y quitar favoritos; se conservan al cerrar y abrir la app |
| RF-08 | Progreso local | Registra palabras vistas; se puede reiniciar con confirmación |
| RF-09 | Ajustes | Orden de idiomas, sonido, reinicio, créditos y privacidad |
| RF-10 | Funcionamiento offline | La app funciona en modo avión; no declara permiso de internet |
| RF-11 | Accesibilidad | TalkBack, textos alternativos, escalado de fuente, objetivos táctiles de al menos 48 dp, contraste adecuado |

### 3.6 Requisitos no funcionales

- **Android mínimo:** API 24 (Android 7.0) o la versión que se decida al iniciar el proyecto; compatible con celulares de gama baja.
- **Tamaño:** APK inicial idealmente ≤ 60 MB; imágenes y audios comprimidos.
- **Rendimiento:** arranque fluido en un dispositivo de referencia de gama baja/media; sin bloqueos al reproducir audio.
- **Estabilidad:** sin crashes en los flujos principales; pruebas en al menos un dispositivo físico y un emulador.
- **Privacidad:** sin permisos peligrosos, sin SDK de anuncios ni analítica remota.
- **Idioma de la interfaz:** español inicialmente; textos de interfaz en quechua e inglés como fase posterior.
- **Accesibilidad:** no depender de la lectura para las funciones principales; audio siempre disponible; sin parpadeos ni animaciones intensas.

---

## 4. Contenido, quechua y calidad

### 4.1 Modelo de datos de una entrada

La fuente editable será un archivo CSV o JSON en `content/`; la app recibirá una versión JSON validada junto con las imágenes y audios.

```json
{
  "id": "ani_001",
  "categoria": "animales",
  "es": "",
  "en": "",
  "qu": "",
  "variedad_quechua": "",
  "imagen": "images/ani_001.webp",
  "audio": {
    "es": "audio/ani_001_es.ogg",
    "en": "audio/ani_001_en.ogg",
    "qu": "audio/ani_001_qu.ogg"
  },
  "alt": {
    "es": "",
    "en": "",
    "qu": ""
  },
  "estado": "borrador",
  "licencia_imagen": "",
  "licencia_audio": "",
  "validado_por": "",
  "fecha_validacion": "",
  "observaciones": ""
}
```

Reglas:

- `id` único e inmutable.
- Estados: `borrador` → `revisado` → `aprobado`.
- Solo las entradas `aprobado` se incluyen en una versión pública.
- Toda entrada debe tener imagen, tres textos, tres audios y textos alternativos.
- No se completan campos de quechua con traducción automática.

### 4.2 Proceso de producción de contenido

1. Definir las 120 palabras en español e inglés.
2. Seleccionar 10 palabras piloto y validar el flujo completo antes de producir las 120.
3. Producir las ilustraciones y revisar coherencia visual.
4. Grabar audios con hablantes nativos o voces autorizadas.
5. Validar el quechua con el hablante revisor.
6. Integrar, ejecutar el validador automático y hacer revisión de calidad.
7. Aprobar cada entrada y registrar quién validó y cuándo.

### 4.3 Protocolo de quechua

El quechua tiene varias variedades regionales; no existe un “quechua único” para todos los contextos. Antes de producir contenido hay que decidir:

- Variedad principal (por ejemplo, la variedad de la zona de los usuarios objetivo).
- Convención de escritura y alfabeto.
- Hablante nativo revisor.
- Tratamiento de préstamos, regionalismos y palabras con varias traducciones posibles.

Reglas:

- Una variedad principal para el MVP; la arquitectura queda preparada para agregar más.
- El revisor nativo aprueba palabra, escritura, audio y texto alternativo.
- El audio lo graba una voz nativa o se valida la pronunciación.
- Si una palabra no tiene equivalente claro o es culturalmente sensible, se reemplaza por otra.
- Registrar fuentes y decisiones en la columna de observaciones.
- Si se usa conocimiento comunitario, acordar reconocimiento y condiciones de uso.

### 4.4 Especificaciones de imagen y audio

**Imágenes**

- Formato WebP; alrededor de 768 px en el lado mayor; fondo limpio y consistente.
- Sin texto incrustado en la imagen.
- Estilo infantil, claro, respetuoso y libre de estereotipos.
- Texto alternativo breve en los tres idiomas.
- Registro de autoría, licencia y fecha.

**Audios**

- Una voz clara por idioma, tono amable, sin música de fondo.
- Duración aproximada: 1–3 segundos por palabra.
- Formato OGG/Opus o M4A/AAC; mono; volumen normalizado.
- Sin ruido de fondo notorio.
- Autorización firmada de la persona que presta la voz.

### 4.5 Licencias y propiedad intelectual

- **Código:** decidir licencia (por ejemplo, MIT o Apache 2.0) con el asesor; el repositorio ya es público.
- **Ilustraciones y audios:** crear un documento de cesión de derechos o licencia para cada aporte. Si se usan recursos libres, guardar enlace, autor, licencia y condiciones.
- **Contenido lingüístico:** acordar reconocimiento y condiciones con el revisor de quechua.
- **App:** revisar la política de propiedad intelectual de la universidad si se usan sus recursos, instalaciones o personal. Si corresponde, firmar un acuerdo de autoría y titularidad desde el inicio.
- **Terceros:** fuentes, iconos, librerías y modelos de ilustración deben tener licencia compatible.
- Si se busca transferencia tecnológica o comercialización, evitar licencias que prohíban el uso comercial en los activos centrales.

**Decisión pendiente:** licencia final del código y del contenido; debe resolverse antes de publicar la primera versión.

---

## 5. Plan técnico Android

### 5.1 Stack recomendado

App nativa Android con:

- **Kotlin** y **Jetpack Compose** (Material 3).
- **Navigation Compose** para pantallas.
- **ViewModel + StateFlow** para estado.
- **kotlinx.serialization** para leer el contenido JSON.
- **DataStore** para favoritos, progreso y ajustes.
- **Media3 ExoPlayer** para audio local.
- **Coil** para carga de imágenes locales.
- Inyección de dependencias manual y sencilla para el MVP; no hace falta un framework pesado.
- Sin servidor y sin base de datos relacional para 120 entradas.

### 5.2 Estructura propuesta

```text
app/
  src/main/java/.../
    data/          # modelos, repositorio de contenido, progreso local
    ui/            # tema, navegación, pantallas y componentes
    util/          # audio, texto, validaciones
  src/main/assets/
    content/       # lexicon.json, imágenes y audios de la app
  src/test/        # pruebas unitarias
  src/androidTest/ # pruebas de interfaz
content/           # fuente editable, guiones, metadatos y validadores
docs/              # decisiones, privacidad, guiones de prueba, evidencias
tools/             # scripts de validación de contenido
```

Responsabilidades:

- **Repositorio de contenido:** carga y filtra entradas aprobadas.
- **Almacén local:** favoritos, progreso y preferencias.
- **Generador de quiz:** elige opciones de la misma categoría y evita repeticiones inmediatas.
- **Controlador de audio:** un solo audio a la vez; se detiene al cambiar de pantalla.
- **Pantallas:** inicio, categoría, detalle de palabra, búsqueda, juego, favoritos, ajustes y créditos.

### 5.3 Flujo de datos

1. El equipo edita `content/` (JSON + imágenes + audios).
2. Un validador (`tools/validate-content.mjs`) comprueba campos obligatorios, IDs únicos, archivos existentes, formato y estado.
3. Gradle empaqueta la carpeta `content/` como assets de la app; no hay copia manual a `app/src/main/assets`.
4. La app lee el JSON y las imágenes/audios locales; nunca descarga contenido.
5. Favoritos, progreso y ajustes se guardan solo en el dispositivo.

> **Nota de implementación (diciembre de 2026):** el prototipo ya está construido en `app/` (Kotlin + Jetpack Compose, Media3, Coil, DataStore, kotlinx.serialization). Ver `docs/DESARROLLO.md`. El contenido actual tiene 120 palabras en español e inglés, imágenes Twemoji provisionales y audio sintético ES/EN; el quechua y su audio están pendientes de validación, por lo que todas las entradas siguen en `borrador` y `node tools/validate-content.mjs --release` falla deliberadamente.
>
> **Rediseño visual y de juegos (implementado y verificado en BlueStacks):** fondo animado global con sol/nubes (día) y luna/estrellas (noche), pantalla de inicio tipo home, barra inferior con Inicio/Diccionario/Juegos/Ajustes, tema Automático/Día/Noche persistido en DataStore y pestaña de Juegos con 4 minijuegos (Escucha y encuentra, Adivina la palabra, Memoria y El intruso). Los minijuegos nuevos usan solo español e inglés mientras el quechua siga pendiente.

### 5.4 Pruebas y calidad

- **Unitarias:** carga de contenido, búsqueda normalizada, filtros, generación de quiz, cálculo de progreso.
- **Interfaz:** abrir categoría, reproducir audio, navegar, buscar, responder quiz, marcar favorito, reiniciar progreso.
- **Accesibilidad:** recorrido con TalkBack, escalado de fuente, contraste, descripciones.
- **Contenido:** prueba automática que falla si falta algún archivo o traducción aprobada.
- **Manuales:** modo avión, rotación si se permite, interrupciones de audio, celular de gama baja.
- **CI:** cuando exista código, GitHub Actions para compilar y ejecutar pruebas en cada push.

### 5.5 Compilación y distribución

- APK de depuración para pruebas internas.
- APK firmado de piloto con un keystore guardado **fuera** del repositorio y respaldado de forma segura.
- `versionCode` y `versionName`; changelog por versión.
- La publicación en Google Play es opcional; para el piloto puede bastar la instalación directa del APK con autorización.
- Política de privacidad sencilla y accesible desde la app y el repositorio.
- Sin credenciales, keystores ni datos personales en Git.

### 5.6 Definición de “v1.0 terminada”

- 120 entradas aprobadas con imagen, tres textos, tres audios y tres textos alternativos.
- Todos los requisitos funcionales RF-01 a RF-11 cumplidos.
- Funciona en modo avión en un dispositivo físico de gama baja.
- Sin crashes conocidos en flujos críticos.
- Pruebas automáticas pasando.
- Créditos, licencias y política de privacidad visibles.
- APK firmado, manual de usuario y documento técnico.
- Certificado de software solicitado en INDECOPI.

---

## 6. Validación, investigación y evidencia

### 6.1 Preguntas de investigación

- **P1:** ¿La app mejora el reconocimiento de palabras en español, quechua e inglés en niños de 4 a 8 años respecto de una evaluación inicial?
- **P2:** ¿Qué facilidad de uso y nivel de participación muestran los niños?
- **P3:** ¿Qué valoración hacen docentes y hablantes de quechua sobre la calidad lingüística, cultural y pedagógica?

### 6.2 Diseño sugerido

- Estudio exploratorio de métodos mixtos.
- Evaluación pre y post con las mismas palabras.
- Observación estructurada de sesiones de uso.
- Entrevista breve o encuesta a docentes/cuidadores.
- Juicio de expertos antes del piloto.
- Para aspirar a Q1/Q2, evaluar con el asesor un diseño con grupo comparativo y análisis más robusto; un piloto pequeño sin control no permite afirmar causalidad.

### 6.3 Participantes

- **Expertos:** 3 a 5 (docente de educación inicial/primaria, docente o lingüista de quechua, especialista en educación intercultural bilingüe, revisor de accesibilidad o desarrollador).
- **Piloto:** idealmente 20 a 30 niños de 4 a 8 años en una o dos instituciones educativas con familias hablantes de quechua. Ajustar según acceso, ética y tiempo.
- **Criterios:** consentimiento informado de padres/tutores, asentimiento del niño y autorización de la institución.

### 6.4 Instrumentos

- Prueba de vocabulario receptivo: el niño escucha una palabra y señala la imagen correcta. Evitar exigir lectura.
- Rúbrica de observación: completar tareas, solicitar ayuda, atención, frustración, disfrute.
- Escala breve de usabilidad adaptada a niños o registro observacional.
- Cuestionario para docentes/cuidadores.
- Lista de verificación para expertos: claridad visual, calidad de audio, propiedad del quechua, pertinencia cultural y accesibilidad.

### 6.5 Procedimiento y ética

1. Aprobación del asesor y, si corresponde, del comité de ética de la universidad.
2. Autorización de la institución educativa.
3. Consentimiento informado firmado por padres/tutores y asentimiento del niño.
4. Asignar códigos; no recolectar nombres ni datos identificatorios en la base de datos.
5. Sesiones breves de 15 a 25 minutos; el niño puede detenerse cuando quiera.
6. Evitar videos o fotografías de menores; si fueran imprescindibles, usar consentimiento específico y almacenamiento seguro.
7. Guardar los datos anonimizados fuera del repositorio público; en el repo solo van instrumentos en blanco, código y resultados agregados.
8. Cumplir la Ley N.° 29733 de protección de datos personales y las normas de la institución.

### 6.6 Análisis

- Estadística descriptiva de aciertos pre/post y tiempos de tarea.
- Comparación pre/post con prueba adecuada al tamaño de muestra y distribución; reportar tamaño del efecto.
- Análisis temático de observaciones y entrevistas.
- Interpretar con cautela; no afirmar mejoras causales sin diseño que lo permita.

### 6.7 Productos esperados

- Informe de validación con expertos y piloto.
- Artículo científico para revista indexada; validar cuartil e indexación antes de enviar.
- Dossier de paquete tecnológico con apoyo de la OTRI.
- Certificado de software.
- Carpeta de evidencias para CTI Vitae.
- Base de datos anonimizada y cuaderno de análisis, si el asesor lo considera necesario.

---

## 7. Cronograma referencial

Los tiempos son estimaciones para trabajo constante y pueden variar por la validación de quechua, la disponibilidad de la escuela, la revisión por pares y los plazos de INDECOPI.

### 7.1 Fases del producto

| Fase | Tiempo referencial | Entregables | Criterio de salida |
|---|---|---|---|
| F0. Decisiones y base | Semana 0–1 | Decisiones de la sección 10, asesor, revisor de quechua, esqueleto Android, esquema de contenido | Decisiones clave registradas |
| F1. Contenido y diseño | Semana 1–3 | Lista de 120 palabras ES/EN, guion visual, wireframes, 10 entradas piloto | 10 entradas aprobadas con imagen y audio |
| F2. Núcleo de la app | Semana 2–5 | Categorías, tarjeta, audio, navegación, búsqueda | RF-01 a RF-05 funcionando |
| F3. Juego y accesibilidad | Semana 4–6 | Quiz, favoritos, progreso, ajustes, accesibilidad | RF-06 a RF-11 funcionando |
| F4. Producción de contenido | Semana 4–8 | 120 ilustraciones, 360 audios, validación de quechua | 120 entradas aprobadas |
| F5. QA y beta | Semana 7–9 | Pruebas, correcciones, créditos, privacidad, APK firmado | v1.0 candidata estable |
| F6. Validación y piloto | Semana 8–12 | Juicio de expertos, piloto, análisis, informe | Informe de validación |
| F7. Documentación y cierre | Semana 10–12 | Manual, documento técnico, artículo en borrador, expediente de software | Paquete de evidencias listo |

### 7.2 Ruta RENACYT (en paralelo)

| Momento | Acción |
|---|---|
| Semana 1–2 | Crear perfil en CTI Vitae. Contactar asesor y OTRI. Enviar consulta escrita a CONCYTEC si hay dudas sobre paquete tecnológico o clasificación. |
| Semana 4–6 | Definir con el asesor la revista objetivo y el diseño del piloto. |
| Semana 8–10 | Con v1.0 estable, iniciar registro de software en INDECOPI (puede tardar hasta 120 días hábiles). |
| Semana 8–12 | Ejecutar piloto; redactar artículo y dossier de paquete tecnológico. |
| Mes 4–6 | Enviar artículo; armar expediente de paquete tecnológico con la OTRI. |
| Mes 6–12+ | Responder observaciones del artículo; obtener certificado de software; completar sustentos. |
| Cuando se cumpla | Presentar Incorporación en CTI Vitae con constancia de matrícula vigente y producción de los últimos 3 años. |

**Expectativa realista:** la app puede estar lista en 2–3 meses; los puntos RENACYT pueden tomar entre 9 y 18 meses o más, dependiendo de la publicación y de los trámites. El cuello de botella no es la app, sino la evidencia de investigación y la propiedad intelectual.

---

## 8. Recursos y presupuesto referencial

| Rubro | Estimación | Notas |
|---|---|---|
| Registro de software en INDECOPI | S/ 357.70 | Tasa referencial 2026; verificar TUPA antes de pagar |
| Ilustraciones | Por definir | Puede ser producción propia o con colaboradores; acordar cesión de derechos |
| Audios | Por definir | Locución de hablantes nativos; presupuestar o acordar aporte voluntario con autorización |
| Dispositivo de prueba | Por definir | Al menos un Android de gama baja/media |
| Piloto | Por definir | Copias impresas, pasajes, refrigerios si aplica |
| Publicación de artículo | Variable | Evitar pagar APC sin revisar financiamiento institucional o exoneración |
| Registro de derecho de autor adicional | Según necesidad | No registrar variantes artificiales solo para sumar puntos |

---

## 9. Riesgos y mitigaciones

| Riesgo | Impacto | Mitigación |
|---|---|---|
| Cambios en el reglamento o criterios de CONCYTEC | Alto | Revisar normativa antes de postular; guardar consultas escritas; usar el simulador oficial solo como referencia |
| La app sola no alcanza para RENACYT | Alto | Planificar desde el inicio artículo, paquete tecnológico y registro de software |
| El paquete tecnológico no es aceptado como se esperaba | Alto | Validar con la OTRI y CONCYTEC antes de invertir tiempo; tener ruta alternativa con publicaciones |
| Artículo rechazado o demorado | Alto | Elegir revista realista con el asesor; presupuestar tiempo; preparar manuscrito sólido y revista alterna |
| Registro de software demora más de lo previsto | Medio | Iniciar el trámite apenas exista v1.0 estable; hacer seguimiento |
| Validación de quechua se retrasa | Medio | Elegir variedad y revisor desde la semana 1; producir primero 10 entradas piloto |
| Problemas de derechos de autor | Medio | Contratos de cesión, registro de licencias y acuerdos de autoría desde el inicio |
| Baja accesibilidad o mal rendimiento en gama baja | Medio | Pruebas tempranas en dispositivo real; presupuesto de tamaño y rendimiento |
| Datos personales de menores expuestos | Alto | No usar datos identificatorios; consentimiento; almacenamiento seguro; nada sensible en GitHub |
| Poco tiempo o equipo pequeño | Medio | Limitar el MVP a 120 palabras; no agregar funciones fuera de alcance; revisar hitos semanales |
| Prácticas académicas cuestionables | Alto | No fabricar producción, no usar revistas depredadoras, no dividir obras artificialmente |

---

## 10. Decisiones pendientes y próximos pasos

### 10.1 Decisiones que debe confirmar el responsable

| Tema | Valor por defecto en este plan | Estado |
|---|---|---|
| Plataforma | Solo Android | Confirmado por el usuario |
| Público | Niños de 4 a 8 años | Supuesto |
| Palabras MVP | 120 en 12 categorías | Propuesto |
| Variedad de quechua | Por definir según usuarios y revisor nativo | **Pendiente** |
| Revisor de quechua | Por elegir | **Pendiente** |
| Nombre y logo | “Diccionario Visual Trilingüe” (provisional) | **Pendiente** |
| Docente asesor | Por elegir | **Pendiente** |
| OTRI / oficina de transferencia | Por contactar | **Pendiente** |
| Objetivo exacto | Registro RENACYT por Incorporación | Supuesto; confirmar si es otro trámite o fondo |
| Fecha objetivo de postulación | Cuando se alcancen los puntos | **Pendiente** |
| Licencia de código y contenido | Por definir | **Pendiente** |
| Presupuesto para ilustraciones/audios | Por definir | **Pendiente** |
| Restos del proyecto anterior | APK, código, capturas, lista de palabras | **Pendiente** |

### 10.2 Primeros 7 días

1. Confirmar las decisiones anteriores o indicar “usar valores por defecto”.
2. Crear el perfil en CTI Vitae y reunir documentos académicos.
3. Identificar y contactar a un docente asesor y a la OTRI de la universidad.
4. Elegir la variedad de quechua y contactar al revisor nativo.
5. Seleccionar las 10 palabras piloto y las 12 categorías definitivas.
6. Crear el proyecto Android mínimo y los wireframes de las pantallas principales.
7. Enviar a CONCYTEC las consultas escritas sobre paquete tecnológico y clasificación como bachiller.

### 10.3 Consultas sugeridas para CONCYTEC

- ¿Qué documento de sustento exacto se requiere para acreditar un paquete tecnológico en el marco de este proyecto?
- ¿Un mismo software puede sustentarse simultáneamente como certificado de derecho de autor y como parte de un paquete tecnológico sin que se considere duplicado?
- Si el solicitante obtiene el grado de bachiller antes de postular, ¿se le sigue aplicando el mínimo de 9 puntos de producción o el de 6, considerando que el total mínimo es 10?
- ¿Qué documento acredita la revisión por pares de un libro o capítulo publicado por una editorial peruana?
- ¿La constancia de matrícula debe ser del semestre en curso al momento de enviar la solicitud?

---

## 11. Fuentes y control de cambios

### 11.1 Fuentes oficiales

Consultadas en diciembre de 2026:

- CONCYTEC / Gob.pe – Ser parte del Registro Nacional Científico, Tecnológico y de Innovación Tecnológica (RENACYT): <https://www.gob.pe/9648-ser-parte-del-registro-nacional-cientifico-tecnologico-y-de-innovacion-tecnologica-renacyt>
- Servicio RENACYT – Preguntas frecuentes: <https://servicio-renacyt.concytec.gob.pe/normativas/preguntas-frecuentes/>
- Base de conocimiento CONCYTEC – Pregunta 28 (mínimo de 9 puntos para estudiantes): <https://conocimiento.concytec.gob.pe/preguntas/renacyt/en-caso-de-los-estudiantes-es-de-cumplimiento-obligatorio-acumular-unpuntaje-minimo-de-seis-6-puntos-en-el-criterio-de-produccion-total/>
- Base de conocimiento CONCYTEC – Pregunta 48 (paquete tecnológico): <https://conocimiento.concytec.gob.pe/preguntas/renacyt/48-que-es-un-paquete-tecnologico/>
- Servicio RENACYT – Reglamento: <https://servicio-renacyt.concytec.gob.pe/normativas/reglamento/>
- INDECOPI / Gob.pe – Registrar una obra en el Indecopi: <https://www.gob.pe/83358-registrar-una-obra-en-el-indecopi>

### 11.2 Control de cambios

| Fecha | Cambio |
|---|---|
| Diciembre de 2026 | Creación del plan maestro, investigación de requisitos RENACYT y definición del alcance Android. |
| 27 de diciembre de 2026 | Prototipo Android 0.1.0: 120 palabras ES/EN, Twemoji provisional, audio SAPI temporal, búsqueda, juego, favoritos, progreso, ajustes, validador y CI. Quechua y su audio pendientes de validación. |
