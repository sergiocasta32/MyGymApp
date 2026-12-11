package com.sergiocv.mygymapp

import android.content.Context
import androidx.room.Room
import com.sergiocv.mygymapp.data.ExerciseCatalog
import com.sergiocv.mygymapp.data.ExerciseNames
import com.sergiocv.mygymapp.data.RoomExerciseCatalog
import com.sergiocv.mygymapp.data.loadExerciseNames
import com.sergiocv.mygymapp.data.local.CatalogDatabase
import com.sergiocv.mygymapp.data.remote.createExerciseDbApi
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
     * SupervisorJob: si una falla, las demás siguen.
     */
    val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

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
