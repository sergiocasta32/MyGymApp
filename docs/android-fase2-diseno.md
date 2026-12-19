# MyGymApp Android · Diseño de la fase 2 (rutinas y Firebase)

Fecha: 2026-12-12 · Estado: aprobado (2026-12-12)

Idea completa del producto: el documento de idea del proyecto
(fuera del repo). Fase anterior: `docs/android-fase1-diseno.md` (catálogo, implementada).
Referencia de código para login, Firestore y reglas: un proyecto personal anterior
(su login, su repositorio de Firestore, sus reglas y su guía de Firebase).

## Intención

Que cada usuaria, con su cuenta de Google, pueda **crear todas las rutinas que quiera**
y **añadirles ejercicios del catálogo**, con sus series, al estilo de Hevy. Las rutinas
se guardan en **Firebase** (Firestore): no se pierden al cambiar de móvil y la web de la
fase 5 las verá.

Para qué sirve:

1. **Uso real**: cuatro usuarias preparan sus rutinas para entrenar
   con ellas en la fase 3.
2. **Portfolio**: repositorio público. Login, Firestore con reglas de seguridad y una
   pantalla de edición compleja son buen material.
3. **Aprendizaje**: Firebase Auth, Firestore en tiempo real, reglas, estado de edición
   (borrador) y navegación con pestañas y resultados entre pantallas.

## Objetivos

- Login con Google. Sin sesión solo se ve la pantalla de login.
- Pantalla **Rutinas** (inicio): lista de rutinas en tiempo real, crear, abrir para
  editar, duplicar y borrar.
- **Editor de rutina**: nombre; ejercicios en orden, que se pueden reordenar y quitar;
  por ejercicio, nota, tiempo de descanso y series con kg y repeticiones.
- **Añadir ejercicios** desde el catálogo de la fase 1, con selección múltiple.
- Pestañas abajo: **Rutinas** y **Ejercicios** (el catálogo).
- Funciona sin conexión: se puede crear y editar sin red y se sincroniza al volver
  (caché de Firestore).
- Solo las 4 cuentas autorizadas pueden guardar. Cualquier otra puede entrar y ver el
  catálogo, pero sus escrituras se rechazan.
- El borrador del editor sobrevive a que Android cierre la app en segundo plano.

## No objetivos (fase 2)

Decididos el 2026-12-12:
- Superseries, tipos de serie (calentamiento, drop set, al fallo), rangos de
  repeticiones ("8–12"), carpetas de rutinas, compartir rutinas, ejercicios propios,
  rutinas predefinidas.
- Entrenar con la rutina, historial, temporizador (fase 3); progreso y récords en
  pantalla (fase 4); web (fase 5); modo demo, README con capturas y APK (fase 6).
- Reordenar arrastrando: en esta fase se reordena con "Subir" y "Bajar".
- Versión release firmada: solo depuración, con la SHA-1 de depuración registrada.

## Anti-objetivos (sería un fracaso aunque funcione)

- Perder cambios sin avisar: salir del editor con cambios sin guardar debe preguntar, y
  si Android cierra la app en segundo plano, al volver el borrador sigue ahí.
- Que la pantalla se quede esperando al servidor al guardar sin conexión.
- Guardar en Firestore el enlace del GIF o el nombre del ejercicio: solo `exerciseId`.
- Pesos en `Double`; textos de la UI en inglés.
- Datos personales en el repositorio (los commits van
  con el correo anónimo de GitHub, ya configurado en el repo). Los uid de las usuarias
  tampoco van en el repositorio: viven en Firestore (ver Reglas).

## Restricciones

- Todo lo de la fase 1 sigue valiendo: Kotlin 2.3.20 integrado en AGP 9.5.3, Compose +
  Material 3, MVVM, `AppContainer` + `Factory` sin Hilt, tests JUnit con fakes a mano,
  compilar solo desde Android Studio, versiones compatibles con Kotlin 2.3.
- Firebase plan Spark: solo Auth (Google) y Firestore. Sin Cloud Functions ni Admin SDK.
- `google-services.json` en `android/app/`, ignorado por git (ya está en `.gitignore`).
- Login con **Credential Manager** + `googleid`, como el proyecto de referencia.
- `firestore.rules` en la raíz del repo es la fuente de verdad; se despliega con la CLI
  de Firebase (`firebase deploy --only firestore:rules`).
- Firestore no puede recorrer listas en las reglas: valida la forma de primer nivel
  (campos, tipos, longitud del nombre, número de ejercicios). El contenido de cada
  ejercicio y serie lo valida el cliente con `isValidRoutine`.

## Enfoques considerados

**Dónde vive la lista de cuentas que pueden guardar**
- **En Firestore, colección privada `allowedUsers/{uid}`** ← *elegido*. Los
  uid de las usuarias no se publican en el repositorio, y dar o quitar acceso es crear o
  borrar un documento en la consola, sin desplegar reglas. Coste: una lectura extra por
  escritura (irrelevante con 4 usuarias en el plan gratuito).
- En `firestore.rules`, como el proyecto de referencia. Descartado: publicaría los 4 uid en GitHub.

**Qué pasa si Android cierra la app con el editor abierto**
- **Se conserva el borrador** ← *elegido*. El borrador (incluidos los textos
  de kg y reps a medio escribir) y la selección del selector se guardan en
  `SavedStateHandle` como JSON (kotlinx.serialization), así que sobreviven a la muerte
  del proceso.
- Perderlo. Descartado: va contra el anti-objetivo de no perder cambios sin avisar.

**Cómo se guarda una rutina**
- **A · Un documento por rutina con ejercicios y series dentro** ← *elegido*.
  Una lectura y una escritura por rutina; las reglas validan el documento entero; una
  rutina ocupa pocos KB (límite: 1 MB).
- B · Subcolecciones por ejercicio. Descartado: más lecturas y escrituras y reglas más
  complejas sin ventaja.

**Cómo se edita**
- **A · Borrador en el ViewModel y botón "Guardar"**, como Hevy ← *elegido*.
  Una escritura al guardar; salir sin guardar pregunta.
- B · Guardado automático en cada cambio. Descartado: muchas escrituras y deshacer un
  error es más difícil.

## Diseño

### Pantallas

0. **Login**: título "MyGymApp", texto breve "Entra con tu cuenta de Google para crear
   tus rutinas" y botón "Entrar con Google". Si se cancela la ventana de Google, no se
   muestra error. Si falla, mensaje "No se ha podido iniciar sesión".

1. **Rutinas** (pestaña de inicio):

```
┌────────────────────────┐
│ Rutinas            ⋯   │  ⋯ = "Cerrar sesión" y "Créditos"
│ [+ Nueva rutina]       │
│ ┌────────────────────┐ │
│ │ Pierna A        ⋯  │ │  ⋯ = "Duplicar", "Borrar"
│ │ Sentadilla libre, …│ │  nombres de los 3 primeros ejercicios + "…"
│ └────────────────────┘ │  tocar → editor
├────────────────────────┤
│ Rutinas │ Ejercicios   │  pestañas
└────────────────────────┘
```

   - Orden: la editada más recientemente arriba (`updatedAt` descendente).
   - Vacía: "Todavía no tienes rutinas. Pulsa «Nueva rutina» para crear la primera."
   - "Borrar" pide confirmación: "¿Borrar «Pierna A»?" con "Borrar" y "Cancelar".
   - "Duplicar" crea "Pierna A (copia)" al momento, sin abrir el editor.
   - Los nombres de los ejercicios salen del catálogo local (en español). Si un id no
     está en el catálogo (catálogo aún descargando), se omite de la vista previa.

2. **Editor de rutina** (pantalla completa, para crear o editar):

```
┌────────────────────────┐
│ ✕  Nueva rutina Guardar│  "Editar rutina" si ya existía
│ Nombre de la rutina    │  campo de texto
│ ┌────────────────────┐ │
│ │▢ Sentadilla libre ⋯│ │  ⋯ = "Subir", "Bajar", "Quitar"
│ │ Nota               │ │  campo opcional, hasta 200 caracteres
│ │ Descanso: 1:30 ▾   │ │  Sin descanso, 0:30, 1:00 … 5:00 (cada 30 s)
│ │ SERIE  KG    REPS  │ │
│ │  1     60    10   ✕│ │  ✕ quita la serie (no aparece si solo queda una)
│ │  2     60    10   ✕│ │
│ │ [+ Añadir serie]   │ │  copia kg y reps de la última serie
│ └────────────────────┘ │
│ [+ Añadir ejercicio]   │
└────────────────────────┘
```

   - Al añadir un ejercicio: 3 series de 10 repeticiones y 0 kg, descanso 1:30, sin
     nota (Hevy empieza con una serie vacía).
   - KG: teclado decimal, se interpreta con `parseKgToGrams` (0 = peso corporal); vacío
     cuenta como 0. REPS: número entero de 1 a 999.
   - Un valor no válido marca el campo en error; "Guardar" no hace nada hasta corregirlo
     y aparece "Revisa los campos marcados".
   - "Guardar" exige nombre (1–100 caracteres tras recortar) y al menos un ejercicio; si
     falta algo: "Ponle un nombre a la rutina" / "Añade al menos un ejercicio".
   - "✕" o el botón Atrás con cambios sin guardar: diálogo "¿Descartar los cambios?"
     con "Descartar" y "Seguir editando". Sin cambios, sale directamente.
   - Al guardar se cierra el editor **sin esperar al servidor** (caché de Firestore).

3. **Añadir ejercicios** (desde el editor): el catálogo de la fase 1 (buscador y
   filtros) con una casilla en cada fila. Botón inferior "Añadir N ejercicios"
   (desactivado con 0). Los elegidos se añaden al final de la rutina, en el orden en que
   se marcaron. Tocar la fila marca o desmarca (no abre el detalle).

4. **Ejercicios** (pestaña): el catálogo de la fase 1 tal cual (lista → detalle).

### Mensajes de error del servidor

- Si Firestore rechaza una escritura (cuenta fuera de la lista de 4), `Snackbar`:
  "No tienes permiso para guardar rutinas con esta cuenta". La rutina desaparece de la
  lista al llegar el rechazo (Firestore deshace su caché local).
- Borrar o duplicar rechazado: el mismo mensaje.

### Modelo

Cambia el modelo de la Task 3 de la fase 1 (todavía no se guardaba en ningún sitio): el
descanso y la nota pasan a ser **por ejercicio**, como en Hevy.

- `RoutineSet(reps: Int, weightGrams: Long)`.
- `RoutineExercise(exerciseId: String, restSec: Int, note: String, sets: List<RoutineSet>)`.
- `Routine(id: String, name: String, exercises: List<RoutineExercise>, updatedAtMs: Long?)`.
- Validación `isValidRoutine` (cliente):
  - nombre 1–100 caracteres tras recortar;
  - 1–50 ejercicios;
  - por ejercicio: 1–20 series, nota ≤ 200 caracteres, descanso 0–600 s;
  - por serie: reps 1–999, peso entre 0 y `MAX_WEIGHT_GRAMS`.

### Firestore

```
users/{uid}/routines/{routineId}
  name: string
  exercises: [ { exerciseId: string, restSec: int, note: string,
                 sets: [ { reps: int, weightGrams: int } ] } ]
  createdAt: timestamp   (serverTimestamp, solo al crear)
  updatedAt: timestamp   (serverTimestamp, en cada escritura)
```

Reglas (`firestore.rules`, en la raíz del repo), con la estructura del proyecto de referencia:
- `isOwner()`: `request.auth.uid == uid`.
- `canWrite()`: `exists(/databases/$(database)/documents/allowedUsers/$(request.auth.uid))`.
  La colección `allowedUsers` se rellena desde la consola (un documento vacío
  por uid); las reglas la cierran para lectura y escritura desde la app.
- Lectura: `isOwner()`. Crear, editar y borrar: `isOwner() && canWrite()` y, al
  escribir, `isValidRoutine`: solo esos campos, `name` string de 1–100,
  `exercises` lista de 1–50, `createdAt`/`updatedAt` timestamps si vienen.
- Todo lo demás, cerrado.

### Arquitectura

```
MainActivity ── MyGymApp()
   ├─ AuthViewModel ──► AuthRepository ──► FirebaseAuth + Credential Manager
   │    sin sesión → Login · con sesión → pestañas
   ├─ Pestaña Rutinas
   │    RoutinesViewModel ──► RoutinesRepository (watch, duplicar, borrar)
   │                       └► ExerciseCatalog (nombres para la vista previa)
   │    Editor (grafo de navegación propio)
   │      RoutineEditorViewModel (borrador) ──► RoutinesRepository (crear, actualizar)
   │      ExercisePicker ──► selección compartida con el editor
   └─ Pestaña Ejercicios ── CatalogScreen / ExerciseDetailScreen (fase 1)

RoutinesRepository (interfaz) ◄── FirestoreRoutinesRepository (callbackFlow + await)
UserSession (interfaz: uid) ◄── AuthRepository
AppContainer: añade FirebaseAuth, FirebaseFirestore, AuthRepository, RoutinesRepository.
```

- `RoutinesRepository`: `watch(uid): Flow<List<Routine>>`, `create(uid, routine)`,
  `update(uid, routine)`, `delete(uid, id)`, `duplicate(uid, routine)`. Las escrituras
  terminan cuando el servidor acepta y lanzan si rechaza; quien llama no las espera
  para cerrar pantallas (patrón del proyecto de referencia).
- Un mapper puro `Routine` ⇄ mapa de Firestore, con tests: un documento raro (campo
  ausente o de otro tipo) se omite en vez de cerrar la app.
- La caché sin conexión de Firestore viene activada por defecto en Android.
- La lógica del editor (añadir/quitar/reordenar, añadir serie copiando la última,
  validar, detectar cambios sin guardar) va en funciones puras sobre un `RoutineDraft`,
  con tests, y el ViewModel solo las aplica. `RoutineDraft` es `@Serializable` y guarda
  los kg y las reps como **texto** (lo que hay escrito), para poder restaurar un campo a
  medio escribir; se convierte a `Routine` solo al guardar.
- El editor y el selector reciben `SavedStateHandle` (desde el `Factory`) y guardan ahí
  el borrador y la selección.
- El catálogo necesita una consulta nueva: `observeByIds(ids): Flow<List<Exercise>>`
  (para la vista previa y las tarjetas del editor), que incluye los duplicados ocultos.

### Configuración de Firebase

Pasos:
1. Crear el proyecto `MyGymApp` con la CLI de Firebase (ya tiene sesión) y la base de
   datos Firestore en `europe-southwest1` (Madrid; no se puede cambiar después).
2. Registrar la app Android `com.sergiocv.mygymapp` y descargar `google-services.json`.
3. En la consola: activar el proveedor Google en Authentication y pasar la
   SHA-1 de depuración (Gradle → `signingReport`), que se registra en la app.
4. Desplegar `firestore.rules`.
5. **Cada usuaria** entra una vez; se copia su uid (consola → Authentication →
   Usuarios) y crea el documento `allowedUsers/{uid}` en Firestore. Sin desplegar nada.
6. `docs/SETUP_FIREBASE.md` con estos pasos, como en el proyecto de referencia.

## Forma de trabajo

- TDD: cada test se escribe primero y se ve fallar antes de implementar.
- Pasos pequeños; cada uno termina compilando y con los tests en verde.
- Commits pequeños y en español.

## Decisiones de implementación abiertas

- Versiones de Firebase BoM, `credentials`, `googleid` y `kotlinx-coroutines-play-services`
  (partir de las del proyecto de referencia y comprobar que van con Kotlin 2.3.20).
- Cómo comparte el selector los ejercicios elegidos con el editor (ViewModel del grafo
  del editor o resultado por `SavedStateHandle`).
- Componente de las pestañas (`NavigationBar` de Material 3) y si las pestañas
  conservan su pila de navegación al cambiar.
- Cómo se muestra el selector de descanso (menú desplegable o diálogo).
- Estructura de paquetes nuevos (`ui/auth`, `ui/routines`, `ui/editor`…).
- Decididas tras la revisión del diseño: el mismo ejercicio puede
  aparecer más de una vez en una rutina (Hevy lo permite); al duplicar, si
  "<nombre> (copia)" pasa de 100 caracteres se recorta el nombre original.
