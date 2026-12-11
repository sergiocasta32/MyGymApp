package com.sergiocv.mygymapp.model

/** Material de ExerciseDB. El orden es el de los filtros en pantalla: lo más habitual primero. */
enum class Equipment(override val apiName: String, override val label: String) : CatalogTag {
    BARBELL("barbell", "Barra"),
    DUMBBELL("dumbbell", "Mancuerna"),
    CABLE("cable", "Polea"),
    LEVERAGE_MACHINE("leverage machine", "Máquina de palanca"),
    SMITH_MACHINE("smith machine", "Máquina Smith"),
    BODYWEIGHT("bodyweight", "Peso corporal"),
    KETTLEBELL("kettlebell", "Kettlebell"),
    EZ_BAR("EZ bar", "Barra Z"),
    OLYMPIC_BARBELL("olympic barbell", "Barra olímpica"),
    TRAP_BAR("trap bar", "Barra hexagonal"),
    RESISTANCE_BAND("resistance band", "Banda elástica"),
    MEDICINE_BALL("medicine ball", "Balón medicinal"),
    STABILITY_BALL("stability ball", "Fitball"),
    BOSU_BALL("bosu ball", "Bosu"),
    WEIGHTED("weighted", "Con lastre"),
    ASSISTED("assisted", "Asistido"),
    SUSPENSION_TRAINER("suspension trainer", "Entrenamiento en suspensión"),
    ROPE("rope", "Cuerda"),
    ROLLER("roller", "Rodillo"),
    AB_WHEEL("ab wheel", "Rueda abdominal"),
    SLED_MACHINE("sled machine", "Trineo"),
    TIRE("tire", "Neumático"),
    HAMMER("hammer", "Martillo"),
    TOWEL("towel", "Toalla"),
    TENNIS_BALL("tennis ball", "Pelota de tenis"),
    STATIONARY_BIKE("stationary bike", "Bici estática"),
    ELLIPTICAL_MACHINE("elliptical machine", "Elíptica"),
    STEPMILL_MACHINE("stepmill machine", "Escaladora"),
    SKI_ERGOMETER("ski ergometer", "Ergómetro de esquí"),
    UPPER_BODY_ERGOMETER("upper body ergometer", "Ergómetro de brazos"),
    ;

    companion object {
        fun fromApi(name: String): Equipment? = entries.findByApiName(name)

        /** Texto en español; si la API manda un valor nuevo, se muestra tal cual. */
        fun labelOf(name: String): String = fromApi(name)?.label ?: name
    }
}
