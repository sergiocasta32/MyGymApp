package com.sergiocv.mygymapp.model

/** Peso máximo de una serie: 1.000 kg. Más que eso es un error al escribir. */
const val MAX_WEIGHT_GRAMS = 1_000_000L

/** Hasta 4 cifras de kilos y, opcionalmente, coma o punto con 1–3 decimales (gramos). */
private val WEIGHT_REGEX = Regex("""(\d{1,4})(?:[.,](\d{1,3}))?""")

/**
 * Texto del formulario ("82", "82,5", " 82.5 ") → gramos.
 * Devuelve null si el texto no es un peso válido o está fuera de 0..[MAX_WEIGHT_GRAMS].
 * El 0 es válido: ejercicios con el peso del cuerpo.
 */
fun parseKgToGrams(text: String): Long? {
    val match = WEIGHT_REGEX.matchEntire(text.trim()) ?: return null
    val kilos = match.groupValues[1].toLong()
    // Grupo opcional sin coincidencia → "". "5" → "500" gramos; "" → "000".
    val grams = match.groupValues[2].padEnd(3, '0').toLong()
    val total = kilos * 1000 + grams
    return total.takeIf(::isValidWeightGrams)
}

/** Peso guardable: entre 0 (peso corporal) y [MAX_WEIGHT_GRAMS]. */
fun isValidWeightGrams(grams: Long): Boolean = grams in 0..MAX_WEIGHT_GRAMS

/** Gramos → texto para la UI: 82500 → "82,5 kg"; 80000 → "80 kg". */
fun formatGrams(grams: Long): String = "${gramsToInput(grams)} kg"

/** Gramos → texto editable del formulario: 82500 → "82,5"; 80000 → "80". */
fun gramsToInput(grams: Long): String {
    val kilos = grams / 1000
    // Los gramos con 3 cifras (5 → "005") y sin los ceros del final ("500" → "5").
    val decimals = (grams % 1000).toString().padStart(3, '0').trimEnd('0')
    return if (decimals.isEmpty()) "$kilos" else "$kilos,$decimals"
}
