package com.sergiocv.mygymapp.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Progreso de la descarga del catálogo. Una sola fila (id = 0).
 *
 * @param nextCursor id del último ejercicio guardado: la siguiente petición pide los de después.
 * @param total cuántos ejercicios dice la API que hay (null hasta la primera respuesta).
 * @param complete true cuando ya se ha descargado todo: no se vuelve a llamar a la API.
 * @param namesVersion versión de la tabla de traducciones con la que se calcularon los nombres.
 */
@Entity(tableName = "sync_state")
data class SyncStateEntity(
    @PrimaryKey val id: Int = 0,
    val nextCursor: String?,
    val total: Int?,
    val complete: Boolean,
    val namesVersion: Int,
)
