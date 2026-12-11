# Nombres del catálogo

`fetch-names.mjs` descarga los nombres en inglés de los ~1.500 ejercicios de
[ExerciseDB V1](https://oss.exercisedb.dev/docs) (versión gratuita, de
AscendAPI) y los guarda en `out/names_en.json`.

Ese archivo sirve para preparar y revisar la tabla de traducciones de la app,
`android/app/src/main/assets/exercise_names_es.json`, que solo contiene
`id → nombre en español`.

```bash
cd tools/catalog-names
node fetch-names.mjs      # Node 18 o superior, sin dependencias
```

- Pide los ejercicios de 25 en 25 (el máximo de la API), con una pausa de
  1,5 s entre peticiones y reintentos si la API responde 429 o 5xx.
- `out/` está en el `.gitignore`: son datos de la API y no se suben.
- Al cambiar o añadir traducciones, sube `version` en el JSON de la app para
  que los móviles que ya tienen el catálogo recalculen los nombres.
