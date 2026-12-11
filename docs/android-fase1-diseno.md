# MyGymApp Android · Diseño de la fase 1 (modelo y catálogo)

Fecha: 2026-12-11 · Estado: implementado (2026-12-12)

Idea completa del producto: el documento de idea del proyecto
(fuera del repo). Arquitectura de referencia: un proyecto personal anterior
(su diseño y su código Android).

## Intención

Primera pieza de la app Android de MyGymApp: el **catálogo de ejercicios con GIF**,
guardado en el móvil, **en español** y con búsqueda y filtros, más las **clases del
modelo** de entrenamiento (series, volumen, 1RM, récords) con sus tests. Todavía sin
login ni Firebase: eso es la fase 2.

Para qué sirve:

1. **Uso real**: cuatro usuarias la usarán en el gimnasio.
   El catálogo es la base de las rutinas (fase 2) y del entreno en vivo (fase 3).
2. **Portfolio**: el repositorio es público (`github.com/sergiocasta32/MyGymApp`).
   El código y el historial de commits tienen que estar limpios y ser explicables.
3. **Aprendizaje**: Room,
   Retrofit, la descarga paginada y Coil son conceptos nuevos respecto al proyecto de referencia.

## Objetivos

- Descargar una vez los ~1.500 ejercicios de ExerciseDB V1 y guardarlos en Room.
- Nombres de ejercicio, partes del cuerpo, material y músculos **en español**.
- Buscar en español o en inglés, sin distinguir mayúsculas ni tildes.
- Filtrar por músculo principal y por material, como Hevy.
- Ver el detalle de un ejercicio con su GIF animado.
- Funcionar sin conexión una vez descargado el catálogo. Los GIF ya vistos quedan en
  la caché de imágenes.
- Modelo de entrenamiento en Kotlin puro con tests escritos primero en rojo.

## Cambios tras probar la app (2026-12-12)

- El catálogo debe sentirse **incluido en la app**, como en Hevy, Strong o Jefit: la descarga
  empieza al abrir la app (no al entrar en la pantalla), con 0,3 s de pausa entre tandas
  (~25 s en total, una sola vez) y sin aviso grande: solo una barra fina mientras descarga.
- Filtro por **músculo principal** (`targetMuscles`) en lugar de parte del cuerpo.
- Lista: imagen fija (primer fotograma). El GIF animado, solo en el detalle.
- Las rutinas (fase 2) se guardarán en Firebase con login de Google, como dice el PDF.

## No objetivos (fase 1)

- Login, Firebase, reglas de Firestore (fase 2). Sí se prepara el `.gitignore` para
  `google-services.json`, para cuando se cree el proyecto de Firebase.
- Pantallas de rutinas, entreno en vivo, historial y progreso (fases 2–4). El modelo
  de esas partes sí se escribe y se testea, sin UI.
- Ejercicios propios (necesitan Firestore).
- Exportar/importar JSON.
- Traducir las **instrucciones** paso a paso: se muestran en inglés.
- Actualizar el catálogo después de la primera descarga completa.
- Botón para alternar el tema: en la fase 1 la app sigue el tema claro/oscuro del sistema.
- Versión release firmada y publicación del APK.

## Anti-objetivos (sería un fracaso aunque funcione)

- Guardar en ningún sitio el enlace del GIF como dato propio: se guarda el
  `exerciseId` y el enlace se trata como dato de catálogo que puede cambiar.
- Subir GIF, instrucciones o el dataset de ExerciseDB al repositorio.
- Machacar la API: pedir el catálogo cada vez que se abre la app, o lanzar las ~60
  peticiones de golpe sin pausa.
- Pesos en `Double` o `Float`.
- Una búsqueda que solo funcione en inglés.
- Arquitectura difícil de explicar línea a línea.

## Restricciones

- Package / applicationId: `com.sergiocv.mygymapp` (ya está en el proyecto).
- Kotlin + Jetpack Compose + Material 3 + MVVM, como el proyecto de referencia.
- Proyecto de partida: `android/`, plantilla "No Activity" de vistas (`appcompat`,
  `material`), sin Compose y sin ninguna Activity. AGP 9.5.3 (Kotlin integrado: no hay
  plugin `kotlin-android`), `compileSdk`/`targetSdk` 37, `minSdk` 24.
- Inyección de dependencias **manual** con `AppContainer` y un `Factory` por
  ViewModel. Sin Hilt.
- Se compila y se ejecutan los tests **desde Android Studio**, nunca con `gradlew`
  desde la terminal.
- Código e identificadores en inglés; textos de la UI en español.
- API: ExerciseDB V1 gratuita, `https://oss.exercisedb.dev/api/v1`, sin clave.
  Condiciones (de su especificación `/swagger`, consultada el 2026-12-11): permitida
  en "personal projects … non-commercial apps"; **crédito obligatorio a AscendAPI**;
  GIF de 180p; "strict rate limits apply" sin cifra publicada.
  - Listado: `GET /exercises?limit=25&after=<exerciseId>`. **Máximo 25 por petición**.
    La respuesta trae `meta.total`, `meta.hasNextPage` y `meta.nextCursor`.
  - Cada ejercicio: `exerciseId`, `name`, `gifUrl`
    (`https://static.exercisedb.dev/media/<id>.gif`), `bodyParts[]`, `equipments[]`,
    `targetMuscles[]`, `secondaryMuscles[]`, `instructions[]`. Todo en inglés.
  - Listas cerradas: `/bodyparts` (10), `/equipments` (30), `/muscles` (38).

## Enfoques considerados

**Nombres en español**
- **A · Tabla de traducciones dentro de la app** ← *elegido*. Un archivo
  `exerciseId → nombre en español` generado una vez durante el desarrollo y revisado
  a mano. Funciona sin conexión y la calidad la controlamos nosotros. Pegas:
  los ejercicios nuevos de la API salen en inglés hasta traducirlos, y la tabla es una
  traducción de sus nombres (solo ids y nombres: riesgo bajo, no nulo).
- B · Diccionario de palabras sueltas. Descartado: el orden sale mal ("barra banco press").
- C · Traducción automática en el móvil (ML Kit). Descartado: modelo de ~30 MB y mala
  calidad con la jerga del gimnasio.

**Almacenamiento local del catálogo**
- **Room** ← *elegido*. Cada tanda de 25 se guarda al recibirla, así que
  una descarga cortada sigue donde se quedó; los filtros son consultas; es un concepto
  nuevo y estándar en Android.
- Archivo JSON cargado en memoria. Descartado: más simple, pero continuar una descarga
  cortada habría que hacerlo a mano.

**Catálogo para la demo del portfolio**
- El PDF proponía dos catálogos (ExerciseDB para las usuarias y free-exercise-db para
  los visitantes) por una licencia sin confirmar. Las condiciones ya permiten este uso,
  así que **hay un solo catálogo**. Se mantiene la interfaz `ExerciseCatalog` para
  poder cambiar de fuente y para usar dobles falsos en los tests.

## Diseño

### Pantallas

1. **Catálogo** (pantalla de inicio en la fase 1):

```
┌─────────────────────────┐
│ Ejercicios           ⋯  │  ⋯ = menú: "Créditos"
│ 🔍 Buscar ejercicio      │
│ [Parte del cuerpo ▾][Material ▾]   chips; el activo se marca y tiene ✕
│ ┌──┐ Press de banca con barra │  miniatura = primer fotograma del GIF (estático)
│ └──┘ Pecho · Barra            │  parte del cuerpo · material
│ ┌──┐ Sentadilla con barra     │
│ └──┘ Piernas · Barra          │
└─────────────────────────┘
```

   Estados:
   - **Descargando**: "Descargando catálogo… 350 de 1.500" con barra de progreso.
     Lo ya descargado se puede ver y buscar mientras tanto.
   - **Sin conexión en la primera descarga**: "Necesitas conexión para descargar el
     catálogo la primera vez" y botón "Reintentar".
   - **Descarga interrumpida** (error o límite de la API): aviso con "Reintentar";
     sigue desde el último ejercicio guardado.
   - **Sin resultados**: "No hay ejercicios que coincidan".

2. **Detalle de ejercicio** (al tocar una fila): GIF animado grande, nombre en español
   y debajo el original en inglés, músculo principal, músculos secundarios, material y
   parte del cuerpo (en español), e instrucciones en inglés con la nota "Instrucciones
   en inglés". Si no hay conexión y el GIF no está en caché, se ve un hueco con el
   nombre, nunca un error.

3. **Créditos** (desde ⋯): "Datos y animaciones de ejercicios: ExerciseDB por
   AscendAPI" con enlace a `https://ascendapi.com`. Es obligatorio por sus condiciones.

### Comportamiento

- Al abrir la app, si el catálogo no está completo, la descarga empieza (o continúa)
  sola. Si ya está completo, no se llama a la API.
- Descarga: peticiones de 25 **una detrás de otra**, con una pausa entre ellas
  (punto de partida: 1 s). Cada tanda se guarda en Room en cuanto llega.
  El cursor para continuar es `meta.nextCursor` de la última tanda guardada, que se
  persiste junto con el progreso. Al terminar (`hasNextPage = false`) se marca el
  catálogo como completo.
- Si la API responde con error o con "demasiadas peticiones" (HTTP 429), se reintenta
  unas pocas veces esperando cada vez más; si sigue fallando, se para y se muestra
  el aviso con "Reintentar".
- La descarga vive en el `appScope` del `AppContainer` (no en la pantalla), para que
  girar el móvil o salir del catálogo no la corte. Si se cierra la app, la siguiente
  vez continúa desde el cursor guardado.
- Búsqueda: el texto se normaliza (minúsculas, sin tildes ni diéresis) y se parte en
  palabras; un ejercicio coincide si **todas** las palabras aparecen en su nombre en
  español o en inglés, también normalizados. "press banca" encuentra "Press de banca
  con barra"; "jalon" encuentra "Jalón al pecho".
- Filtros: una parte del cuerpo y un material como máximo cada uno (o ninguno). Se
  combinan con la búsqueda.
- Orden de la lista: alfabético por nombre en español.

### Traducciones

- **Listas cerradas** (10 partes del cuerpo, 30 materiales, 38 músculos): en el
  código, como `enum` o mapa con el valor de la API y su texto en español. Un valor
  desconocido se muestra tal cual, en inglés.
- **Nombres de ejercicio**: archivo `exercise_names_es.json` dentro de la app
  (`assets/` o `res/raw/`), con `exerciseId → nombre en español`. **Los ~1.500 nombres
  se traducen** en una tarea propia del plan, sin servicios externos
  en el script: el script solo baja los nombres en inglés y el JSON resultante es un
  archivo de datos normal. Se revisan poco a poco los que se usan, corrigiendo el
  mismo archivo. Si un id no está en la tabla, se muestra y se busca por el nombre en
  inglés.
- **Las correcciones llegan a los móviles que ya tienen el catálogo**. La tabla lleva un número de versión. Al abrir la app, si la versión
  incluida es distinta de la guardada, se recalculan **en local** el nombre en español
  y el texto de búsqueda de todos los ejercicios de Room, sin llamar a la API, y se
  guarda la versión nueva. Así una versión nueva de la app con mejores traducciones
  se ve sin reinstalar ni volver a descargar.
- La tabla contiene **solo ids y nombres traducidos**: nada de GIF, instrucciones ni
  músculos.

### Modelo de entrenamiento (Kotlin puro, sin UI en esta fase)

Coincide con el borrador de Firestore del PDF para que la fase 2 solo añada el mapeo.

- `Weight`: gramos en `Long` (82,5 kg → 82500). Parseo de texto como en `Money` de
  el proyecto de referencia: `"82"`, `"82,5"`, `"82.5"`, como mucho 3 decimales de kg; nunca `Double`.
  Formato en la UI: `82,5 kg`.
- `RoutineSet`: `reps`, `weightGrams`, `restSec`. `RoutineExercise`: `exerciseId` +
  lista de series. `Routine`: `id`, `name`, ejercicios.
- `WorkoutSet`: `reps`, `weightGrams`, `done`. `WorkoutExercise`: `exerciseId` + series.
  `Workout`: `id`, `date: LocalDate`, `routineId?`, ejercicios.
- Validación como en las reglas previstas: reps > 0, peso ≥ 0, nombre de rutina de
  1–100 caracteres.
- Cálculos (solo con series hechas, `done = true`):
  - **Volumen** de un ejercicio o de un entreno: suma de `reps × peso`.
  - **1RM estimado** con la fórmula de **Epley**: `peso × (1 + reps / 30)`; con 1
    repetición, el propio peso. Resultado en gramos, redondeado.
  - **Récords personales** por ejercicio a partir de una lista de entrenos: peso
    máximo, mejor 1RM estimado y mayor volumen en un solo entreno, cada uno con su fecha.

### Arquitectura

```
MainActivity ── setContent { MyGymTheme { MyGymApp() } }  (navegación entre 3 pantallas)
     │
     ├─ CatalogViewModel ──► ExerciseCatalog (interfaz)
     │    (StateFlow<CatalogUiState>)   observar ejercicios con búsqueda y filtros
     │                                  estado de la descarga + iniciar/reintentar
     └─ ExerciseDetailViewModel ──► ExerciseCatalog  (un ejercicio por id)

ExerciseCatalog ◄── implementación con Room + API:
     ├─ ExerciseDbApi (Retrofit)        GET /exercises paginado
     ├─ ExerciseDao (Room)              insertar tandas, consultas con filtros
     ├─ SyncState (Room o DataStore)    cursor, cantidad, completo
     └─ ExerciseNames (tabla es)        nombre en español por id

AppContainer (creado en MyGymApplication): crea Retrofit, la base de datos Room,
la tabla de traducciones, el catálogo y el appScope; cada ViewModel tiene su Factory.
```

- Paquetes como el proyecto de referencia: `model/` (Kotlin puro: modelo de entrenamiento, `Weight`,
  partes del cuerpo/material/músculos, normalización de búsqueda), `data/` (API, Room,
  catálogo, traducciones), `ui/` (una carpeta por pantalla con su ViewModel y su
  UiState, más `theme/`).
- Entre la API y Room hay un mapper (DTO → entidad) con su test: añade el nombre en
  español y el texto de búsqueda normalizado.
- Imágenes con **Coil**: en la lista, primer fotograma estático; en el detalle, GIF
  animado. Coil ya guarda en disco lo descargado, así que lo visto funciona sin red.
- Permiso `INTERNET` en el manifiesto.

### Tests (JUnit, escritos primero en rojo)

- Modelo: `Weight` (parseo y formato), volumen, 1RM de Epley, récords, validación.
- Normalización de búsqueda (tildes, mayúsculas, varias palabras).
- Traducciones: id conocido → español; id desconocido → inglés; valores desconocidos
  de las listas cerradas → tal cual; al cambiar la versión de la tabla se recalculan
  los nombres y el texto de búsqueda sin llamar a la API.
- Mapper DTO → entidad.
- Descarga: con una API falsa, que guarda cada tanda, sigue desde el cursor tras un
  corte, marca completo al final y se para con "Reintentar" tras varios 429.
- `CatalogViewModel` con un `ExerciseCatalog` falso (fakes a mano, sin MockK, con
  `MainDispatcherRule` como en el proyecto de referencia).

## Forma de trabajo

- TDD: cada test se escribe primero y se ve fallar antes de implementar.
- Pasos pequeños; cada uno termina compilando y con los tests en verde.
- Commits pequeños y en español.

## Decisiones de implementación abiertas

- Versiones exactas: Compose BoM, Room, KSP, Retrofit, kotlinx.serialization, Coil,
  lifecycle, navegación. Usar estables actuales. KSP (lo necesita Room) funciona con
  el Kotlin integrado de AGP 9 desde KSP 2.3; hay un fallo conocido al combinar una
  `@Entity` de Room con `@Parcelize` (issue google/ksp #3053), así que **las
  entidades no usan `@Parcelize`**. Si aun así KSP fallara, la salida es desactivar el
  Kotlin integrado y aplicar el plugin `org.jetbrains.kotlin.android` (solo cambia la configuración de Gradle, no el diseño).
- Cómo pasar el proyecto de vistas a Compose (como en el proyecto de referencia: plugin de Compose,
  quitar `appcompat`/`material` si sobran, tema XML mínimo).
- `minSdk`: subir de 24 a 26 como en el proyecto de referencia (`java.time` sin desugaring).
- Librería de navegación entre las 3 pantallas.
- Cómo guardar en Room las listas (músculos, material): columna con separador o
  tabla aparte, siempre que los filtros funcionen.
- Dónde guardar el estado de la descarga (tabla de Room o DataStore).
- Pausa exacta entre peticiones y número de reintentos.
- Cómo se generan los 1.500 nombres en español (un script fuera de la app que baja
  los nombres con pausas y produce el JSON) y dónde vive ese script.
- Color de marca del tema (provisional hasta decidir el nombre de la app).
