# Configurar Firebase

Firebase guarda las rutinas (Firestore) y gestiona el login con Google (Authentication).
Plan Spark, gratuito: no hace falta tarjeta. Se necesita la
[CLI de Firebase](https://firebase.google.com/docs/cli) con sesión iniciada
(`firebase login`). En los comandos, `<id>` es el id de tu proyecto y `<appId>` el de
la app Android.

## 1. Proyecto, base de datos y app Android

```bash
firebase projects:create <id> --display-name MyGymApp
firebase apps:create android "MyGymApp Android" --package-name com.sergiocv.mygymapp --project <id>
```

En un proyecto recién creado, la API de Firestore puede venir desactivada. Actívala en
`https://console.developers.google.com/apis/api/firestore.googleapis.com/overview?project=<id>`
(botón **Habilitar**) y crea la base de datos:

```bash
firebase firestore:databases:create "(default)" --location europe-southwest1 --project <id>
```

> ⚠️ Crea la base de datos **antes** de desplegar las reglas. Si no existe, el despliegue
> la crea solo en Estados Unidos (`nam5`), y la ubicación no se puede cambiar después.

## 2. Login con Google (consola)

Authentication → **Comenzar** → **Google** → **Habilitar** → correo de asistencia →
**Guardar**.

## 3. Huella SHA-1 y `google-services.json`

Cada clave con la que se firma la app (la de depuración de cada ordenador y la de release)
necesita su SHA-1 registrada. Si no, el login falla con `UNREGISTERED_ON_API_CONSOLE`.

En Android Studio: **Ctrl** dos veces → `gradle signingReport` → copia la línea `SHA1` de
la variante `debug`. Después:

```bash
firebase apps:android:sha:create <appId> <SHA1> --project <id>
firebase apps:sdkconfig ANDROID <appId> --project <id> -o android/app/google-services.json
```

`google-services.json` está en el `.gitignore`: cada uno usa el de su propio proyecto.
Descárgalo **después** de activar Google y registrar la SHA-1, para que incluya los clientes
de OAuth del login.

## 4. Reglas de seguridad

`firestore.rules`, en la raíz del repositorio, es la fuente de verdad:

```bash
firebase deploy --only firestore:rules --project <id>
```

## 5. Dar acceso a una cuenta

Solo pueden guardar rutinas las cuentas que tengan un documento en `allowedUsers`:

1. La persona entra una vez en la app con su cuenta de Google.
2. En la consola: Authentication → **Usuarios** → copia su **UID de usuario**.
3. Firestore → **Iniciar colección** (la primera vez) `allowedUsers` → id del documento =
   ese UID → sin campos → **Guardar**.

Para quitar el acceso, borra ese documento. No hace falta desplegar nada.
