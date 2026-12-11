package com.sergiocv.mygymapp.model

/** Músculos de ExerciseDB (principales y secundarios). */
enum class Muscle(override val apiName: String, override val label: String) : CatalogTag {
    PECTORALS("pectorals", "Pectorales"),
    LATISSIMUS_DORSI("latissimus dorsi", "Dorsal ancho"),
    UPPER_BACK("upper back", "Espalda alta"),
    BACK("back", "Espalda"),
    TRAPEZIUS("trapezius", "Trapecio"),
    RHOMBOIDS("rhomboids", "Romboides"),
    ERECTOR_SPINAE("erector spinae", "Erectores espinales"),
    DELTOIDS("deltoids", "Deltoides"),
    REAR_DELTOIDS("rear deltoids", "Deltoides posterior"),
    ROTATOR_CUFF("rotator cuff", "Manguito rotador"),
    SERRATUS_ANTERIOR("serratus anterior", "Serrato anterior"),
    BICEPS("biceps", "Bíceps"),
    TRICEPS("triceps", "Tríceps"),
    BRACHIALIS("brachialis", "Braquial"),
    FOREARMS("forearms", "Antebrazos"),
    WRIST_FLEXORS("wrist flexors", "Flexores de muñeca"),
    WRIST_EXTENSORS("wrist extensors", "Extensores de muñeca"),
    GRIP_MUSCLES("grip muscles", "Músculos del agarre"),
    WRISTS("wrists", "Muñecas"),
    HANDS("hands", "Manos"),
    ABDOMINALS("abdominals", "Abdominales"),
    OBLIQUES("obliques", "Oblicuos"),
    CORE("core", "Core"),
    HIP_FLEXORS("hip flexors", "Flexores de cadera"),
    GLUTES("glutes", "Glúteos"),
    QUADRICEPS("quadriceps", "Cuádriceps"),
    HAMSTRINGS("hamstrings", "Isquiotibiales"),
    ADDUCTORS("adductors", "Aductores"),
    ABDUCTORS("abductors", "Abductores"),
    CALVES("calves", "Gemelos"),
    SOLEUS("soleus", "Sóleo"),
    TIBIALIS_ANTERIOR("tibialis anterior", "Tibial anterior"),
    ANKLES("ankles", "Tobillos"),
    ANKLE_STABILIZERS("ankle stabilizers", "Estabilizadores del tobillo"),
    FEET("feet", "Pies"),
    LEVATOR_SCAPULAE("levator scapulae", "Elevador de la escápula"),
    STERNOCLEIDOMASTOID("sternocleidomastoid", "Esternocleidomastoideo"),
    CARDIOVASCULAR_SYSTEM("cardiovascular system", "Sistema cardiovascular"),
    ;

    companion object {
        fun fromApi(name: String): Muscle? = entries.findByApiName(name)

        /** Texto en español; si la API manda un valor nuevo, se muestra tal cual. */
        fun labelOf(name: String): String = fromApi(name)?.label ?: name
    }
}
