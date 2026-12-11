package com.sergiocv.mygymapp.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

/**
 * Base de datos local del catálogo. Es una copia de la API, así que se puede volver a descargar:
 * por eso no exporta el esquema ni tiene migraciones (exportSchema = false).
 * Si un día guarda datos que no se puedan recuperar, habrá que exportar el esquema y migrar.
 */
@Database(
    entities = [ExerciseEntity::class, SyncStateEntity::class],
    version = 1,
    exportSchema = false,
)
@TypeConverters(Converters::class)
abstract class CatalogDatabase : RoomDatabase() {
    abstract fun exerciseDao(): ExerciseDao
}
