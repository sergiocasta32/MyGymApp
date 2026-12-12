package com.sergiocv.mygymapp

import android.content.Context
import android.util.Log
import androidx.room.Room
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.firestore
import com.sergiocv.mygymapp.data.ExerciseCatalog
import com.sergiocv.mygymapp.data.ExerciseNames
import com.sergiocv.mygymapp.data.RoomExerciseCatalog
import com.sergiocv.mygymapp.data.auth.AuthRepository
import com.sergiocv.mygymapp.data.auth.AuthService
import com.sergiocv.mygymapp.data.loadExerciseNames
import com.sergiocv.mygymapp.data.local.CatalogDatabase
import com.sergiocv.mygymapp.data.remote.createExerciseDbApi
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

/**
 * Inyección de dependencias manual: el único sitio que crea los objetos "caros"
 * (base de datos, cliente de la API, catálogo) y se los pasa a quien los necesite.
 *
 * @param context el de la Application (vive tanto como la app; nunca el de una Activity).
 */
class AppContainer(private val context: Context) {

    /**
     * Corrutinas que viven tanto como la app, no como una pantalla: la descarga del catálogo.
     * SupervisorJob: si una falla, las demás siguen. El CoroutineExceptionHandler es una red de
     * seguridad: sin él, una excepción que nadie capture cerraría la app. Cada tarea debe tratar
     * sus propios errores; esto solo evita el cierre si se escapa alguno.
     */
    val appScope = CoroutineScope(
        SupervisorJob() + Dispatchers.Default + CoroutineExceptionHandler { _, error ->
            Log.e("AppContainer", "Error no capturado en appScope", error)
        },
    )

    val auth: FirebaseAuth = Firebase.auth
    val firestore: FirebaseFirestore = Firebase.firestore

    // Tipo de la interfaz: los ViewModel no saben que detrás están Firebase y Credential Manager.
    val authService: AuthService = AuthRepository(
        auth = auth,
        // Lo genera el plugin google-services a partir de google-services.json.
        webClientId = context.getString(R.string.default_web_client_id),
    )

    private val database: CatalogDatabase =
        Room.databaseBuilder(context, CatalogDatabase::class.java, "catalog.db").build()

    /**
     * La tabla de traducciones se lee del asset la primera vez que se pide (by lazy), no al
     * arrancar la app. Son ~80 KB: se lee una sola vez y se queda en memoria.
     */
    private val exerciseNames: ExerciseNames by lazy { loadExerciseNames(context) }

    // Tipo de la interfaz: quien lo use no sabe (ni le importa) que detrás están Room y Retrofit.
    val catalog: ExerciseCatalog by lazy {
        RoomExerciseCatalog(
            api = createExerciseDbApi(),
            dao = database.exerciseDao(),
            names = exerciseNames,
            scope = appScope,
        )
    }
}
