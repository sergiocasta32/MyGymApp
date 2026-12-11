package com.sergiocv.mygymapp.model

/**
 * Valor de una lista cerrada del catálogo (parte del cuerpo, material, músculo):
 * el texto tal como lo manda la API y su traducción para la pantalla.
 */
interface CatalogTag {
    val apiName: String
    val label: String
}

/** Busca por el nombre de la API sin distinguir mayúsculas ("Chest" = "chest"). */
fun <T : CatalogTag> List<T>.findByApiName(name: String): T? =
    firstOrNull { it.apiName.equals(name.trim(), ignoreCase = true) }
