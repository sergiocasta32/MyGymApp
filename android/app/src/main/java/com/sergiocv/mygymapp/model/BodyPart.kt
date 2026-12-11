package com.sergiocv.mygymapp.model

/** Partes del cuerpo de ExerciseDB. El orden es el de los filtros en pantalla. */
enum class BodyPart(override val apiName: String, override val label: String) : CatalogTag {
    CHEST("chest", "Pecho"),
    BACK("back", "Espalda"),
    SHOULDERS("shoulders", "Hombros"),
    UPPER_ARMS("upper arms", "Brazos"),
    LOWER_ARMS("lower arms", "Antebrazos"),
    UPPER_LEGS("upper legs", "Piernas"),
    LOWER_LEGS("lower legs", "Pantorrillas"),
    WAIST("waist", "Abdomen"),
    NECK("neck", "Cuello"),
    CARDIO("cardio", "Cardio"),
    ;

    companion object {
        fun fromApi(name: String): BodyPart? = entries.findByApiName(name)

        /** Texto en español; si la API manda un valor nuevo, se muestra tal cual. */
        fun labelOf(name: String): String = fromApi(name)?.label ?: name
    }
}
