package com.sergiocv.mygymapp.data.local

import androidx.room.TypeConverter
import kotlinx.serialization.json.Json

/**
 * SQLite no tiene columnas de tipo lista. Room usa estas funciones para guardar una
 * List<String> como texto JSON (["chest","back"]) y para leerla de vuelta.
 * Que cada valor vaya entre comillas permite filtrar con LIKE '%"chest"%' (ver [ExerciseDao]).
 */
class Converters {

    @TypeConverter
    fun fromList(list: List<String>): String = Json.encodeToString(list)

    @TypeConverter
    fun toList(json: String): List<String> = Json.decodeFromString(json)
}
