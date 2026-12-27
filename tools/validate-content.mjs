#!/usr/bin/env node
// Valida la fuente de contenido (content/lexicon.json) y sus archivos.
// Uso:
//   node tools/validate-content.mjs            -> valida estructura y assets; permite borradores
//   node tools/validate-content.mjs --release  -> exige 120 entradas aprobadas y trilingües
import fs from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const release = process.argv.includes('--release');
const root = path.resolve(path.dirname(fileURLToPath(import.meta.url)), '..');
const contentDir = path.join(root, 'content');
const lexiconPath = path.join(contentDir, 'lexicon.json');

const errors = [];
const warnings = [];

function fail(message) {
  errors.push(message);
}

function warn(message) {
  warnings.push(message);
}

function fileExists(relative) {
  return typeof relative === 'string' && relative.trim() !== '' && fs.existsSync(path.join(contentDir, relative));
}

if (!fs.existsSync(lexiconPath)) {
  console.error('ERROR: no existe content/lexicon.json');
  process.exit(1);
}

let lexicon;
try {
  lexicon = JSON.parse(fs.readFileSync(lexiconPath, 'utf8'));
} catch (error) {
  console.error(`ERROR: content/lexicon.json no es JSON válido: ${error.message}`);
  process.exit(1);
}

const categorias = Array.isArray(lexicon.categorias) ? lexicon.categorias : [];
const palabras = Array.isArray(lexicon.palabras) ? lexicon.palabras : [];

if (!lexicon.version) fail('Falta version en lexicon.json');
if (!lexicon.actualizado) warn('Falta actualizado en lexicon.json');
if (categorias.length !== 12) fail(`Se esperaban 12 categorías y hay ${categorias.length}`);
if (palabras.length !== 120) {
  const msg = `Se esperaban 120 palabras y hay ${palabras.length}`;
  if (release) fail(msg); else warn(msg);
}

const idsCategorias = new Set();
for (const categoria of categorias) {
  if (!categoria.id) fail('Categoría sin id');
  if (idsCategorias.has(categoria.id)) fail(`Categoría duplicada: ${categoria.id}`);
  idsCategorias.add(categoria.id);
  if (!categoria.nombreEs) fail(`Categoría ${categoria.id}: falta nombreEs`);
  if (!categoria.icono || !fileExists(categoria.icono)) {
    fail(`Categoría ${categoria.id}: icono inexistente (${categoria.icono ?? 'vacío'})`);
  }
}

const idsPalabras = new Set();
const porCategoria = new Map();
let sinQuechua = 0;
let sinAudioEs = 0;
let sinAudioEn = 0;
let sinAudioQu = 0;
let aprobadas = 0;

for (const palabra of palabras) {
  const id = palabra.id || '(sin id)';
  if (!palabra.id) fail('Palabra sin id');
  if (idsPalabras.has(palabra.id)) fail(`Palabra duplicada: ${id}`);
  idsPalabras.add(palabra.id);

  if (!idsCategorias.has(palabra.categoria)) {
    fail(`${id}: categoría desconocida (${palabra.categoria ?? 'vacío'})`);
  }
  porCategoria.set(palabra.categoria, (porCategoria.get(palabra.categoria) ?? 0) + 1);

  for (const campo of ['es', 'en']) {
    if (!palabra[campo] || !String(palabra[campo]).trim()) fail(`${id}: falta ${campo}`);
  }
  if (!palabra.imagen || !fileExists(palabra.imagen)) {
    fail(`${id}: imagen inexistente (${palabra.imagen ?? 'vacío'})`);
  }

  for (const [campo, valor] of Object.entries(palabra.audio ?? {})) {
    if (valor && !fileExists(valor)) {
      fail(`${id}: audio.${campo} apunta a un archivo inexistente (${valor})`);
    }
  }
  if (!palabra.audio?.es) sinAudioEs += 1;
  if (!palabra.audio?.en) sinAudioEn += 1;

  const estadosValidos = new Set(['borrador', 'revisado', 'aprobado']);
  if (!estadosValidos.has(palabra.estado)) {
    fail(`${id}: estado inválido (${palabra.estado ?? 'vacío'})`);
  }

  if (!palabra.qu || !String(palabra.qu).trim()) sinQuechua += 1;
  if (!palabra.audio?.qu) sinAudioQu += 1;
  if (palabra.estado === 'aprobado') {
    aprobadas += 1;
    for (const campo of ['qu', 'variedadQuechua', 'validadoPor', 'fechaValidacion', 'licenciaImagen', 'licenciaAudio']) {
      if (!palabra[campo] || !String(palabra[campo]).trim()) {
        fail(`${id}: aprobada pero falta ${campo}`);
      }
    }
    for (const campo of ['qu', 'es', 'en']) {
      if (!palabra.alt?.[campo] || !String(palabra.alt[campo]).trim()) {
        fail(`${id}: aprobada pero falta alt.${campo}`);
      }
      if (!palabra.audio?.[campo]) {
        fail(`${id}: aprobada pero falta audio.${campo}`);
      }
    }
  }

  if (release) {
    if (palabra.estado !== 'aprobado') fail(`${id}: en modo release debe estar aprobada`);
    for (const campo of ['qu', 'variedadQuechua', 'validadoPor', 'fechaValidacion']) {
      if (!palabra[campo] || !String(palabra[campo]).trim()) {
        fail(`${id}: en modo release falta ${campo}`);
      }
    }
    for (const campo of ['qu', 'es', 'en']) {
      if (!palabra.audio?.[campo] || !fileExists(palabra.audio[campo])) {
        fail(`${id}: en modo release falta el audio ${campo}`);
      }
      if (!palabra.alt?.[campo]) {
        fail(`${id}: en modo release falta alt.${campo}`);
      }
    }
  }
}

for (const categoria of categorias) {
  const cantidad = porCategoria.get(categoria.id) ?? 0;
  if (cantidad === 0) fail(`Categoría ${categoria.id}: no tiene palabras`);
  if (release && cantidad !== 10) fail(`Categoría ${categoria.id}: se esperaban 10 palabras y hay ${cantidad}`);
}

if (!fs.existsSync(path.join(contentDir, 'licenses', 'TWEMOJI-CC-BY-4.0.txt'))) {
  fail('Falta content/licenses/TWEMOJI-CC-BY-4.0.txt');
}

const resumen = [
  `Modo: ${release ? 'release' : 'desarrollo'}`,
  `Versión: ${lexicon.version ?? '(sin versión)'}`,
  `Categorías: ${categorias.length}`,
  `Palabras: ${palabras.length}`,
  `Aprobadas: ${aprobadas}`,
  `Sin término en quechua: ${sinQuechua}`,
  `Sin audio ES / EN / QU: ${sinAudioEs} / ${sinAudioEn} / ${sinAudioQu}`,
];
console.log(resumen.join('\n'));

if (warnings.length) {
  console.log(`\nAdvertencias (${warnings.length}):`);
  for (const mensaje of warnings) console.log(`  - ${mensaje}`);
}

if (errors.length) {
  console.error(`\nErrores (${errors.length}):`);
  for (const mensaje of errors.slice(0, 60)) console.error(`  - ${mensaje}`);
  if (errors.length > 60) console.error(`  ... y ${errors.length - 60} errores más`);
  process.exit(1);
}

if (release && aprobadas !== palabras.length) {
  console.error('\nERROR: el modo release exige que todas las palabras estén aprobadas.');
  process.exit(1);
}

console.log('\nContenido validado correctamente.');
if (!release && (sinQuechua > 0 || sinAudioQu > 0)) {
  console.log('Nota: aún hay entradas pendientes de quechua/audio. El modo --release fallará hasta completarlas.');
}
