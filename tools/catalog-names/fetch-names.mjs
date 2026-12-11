// Descarga los nombres en inglés de todos los ejercicios de ExerciseDB V1 (versión gratuita)
// y los guarda en out/names_en.json como { "<exerciseId>": "<name>" }.
//
// Sirve para preparar la tabla de traducciones de la app
// (android/app/src/main/assets/exercise_names_es.json). La carpeta out/ no se sube al
// repositorio: son datos de la API.
//
// Uso: node fetch-names.mjs   (Node 18 o superior, sin dependencias)

import { mkdir, writeFile } from "node:fs/promises";
import { dirname, join } from "node:path";
import { fileURLToPath } from "node:url";

const BASE_URL = "https://oss.exercisedb.dev/api/v1/exercises";
const PAGE_SIZE = 25; // máximo que permite la API
const PAUSE_MS = 1500; // pausa entre peticiones, para respetar sus límites
const MAX_RETRIES = 4;

const outFile = join(dirname(fileURLToPath(import.meta.url)), "out", "names_en.json");
const sleep = (ms) => new Promise((resolve) => setTimeout(resolve, ms));

async function fetchPage(after) {
  const url = new URL(BASE_URL);
  url.searchParams.set("limit", String(PAGE_SIZE));
  if (after) url.searchParams.set("after", after);

  for (let attempt = 0; ; attempt++) {
    const response = await fetch(url);
    if (response.ok) return response.json();

    const retryable = response.status === 429 || response.status >= 500;
    if (!retryable || attempt >= MAX_RETRIES) {
      throw new Error(`HTTP ${response.status} en ${url}`);
    }
    const wait = PAUSE_MS * 2 ** (attempt + 1);
    console.warn(`HTTP ${response.status}; reintento en ${wait} ms`);
    await sleep(wait);
  }
}

const names = {};
let cursor = null;
let total = null;

do {
  const page = await fetchPage(cursor);
  for (const exercise of page.data) names[exercise.exerciseId] = exercise.name;
  total = page.meta.total;
  cursor = page.meta.hasNextPage ? page.meta.nextCursor : null;
  console.log(`${Object.keys(names).length} de ${total}`);
  if (cursor) await sleep(PAUSE_MS);
} while (cursor);

await mkdir(dirname(outFile), { recursive: true });
await writeFile(outFile, JSON.stringify(names, null, 2) + "\n");
console.log(`Guardados ${Object.keys(names).length} nombres (la API dice ${total}) en ${outFile}`);
