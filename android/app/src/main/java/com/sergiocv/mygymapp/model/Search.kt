package com.sergiocv.mygymapp.model

import java.text.Normalizer
import java.util.Locale

/** Marcas que Unicode separa de su letra al descomponer: tildes, diéresis, la virgulilla de la ñ. */
private val DIACRITICS = Regex("""\p{Mn}+""")
private val SPACES = Regex("""\s+""")

/**
 * Texto preparado para comparar: minúsculas, sin tildes y con un solo espacio entre palabras.
 * "  Jalón   al PECHO " → "jalon al pecho".
 */
fun normalizeForSearch(text: String): String =
    Normalizer.normalize(text.lowercase(Locale.ROOT), Normalizer.Form.NFD)
        .replace(DIACRITICS, "")
        .replace(SPACES, " ")
        .trim()

/** Texto donde se busca: el nombre en español (si lo hay) y el inglés, normalizados. */
fun searchTextOf(spanishName: String?, englishName: String): String =
    normalizeForSearch(listOfNotNull(spanishName, englishName).joinToString(" "))

/**
 * true si TODAS las palabras de [query] aparecen en [searchText], en cualquier orden.
 * Una búsqueda vacía lo encuentra todo.
 */
fun matchesQuery(searchText: String, query: String): Boolean =
    normalizeForSearch(query)
        .split(' ')
        .filter { it.isNotEmpty() }
        .all { word -> word in searchText }
