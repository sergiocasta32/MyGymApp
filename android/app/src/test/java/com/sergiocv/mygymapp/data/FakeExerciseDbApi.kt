package com.sergiocv.mygymapp.data

import com.sergiocv.mygymapp.data.remote.ExerciseDbApi
import com.sergiocv.mygymapp.data.remote.ExerciseDto
import com.sergiocv.mygymapp.data.remote.ExercisePageDto
import com.sergiocv.mygymapp.data.remote.PageMetaDto
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.ResponseBody.Companion.toResponseBody
import retrofit2.HttpException
import retrofit2.Response

/**
 * API falsa con 3 tandas de 2 ejercicios (6 en total):
 * after = null → a1, a2 · after = "a2" → b1, b2 · after = "b2" → c1, c2 (última).
 * Se le pueden programar errores para un cursor concreto con [failNext].
 */
class FakeExerciseDbApi : ExerciseDbApi {

    /** Valor de "after" de cada petición recibida, en orden. */
    val requests = mutableListOf<String?>()

    private val errors = mutableMapOf<String?, ArrayDeque<Throwable>>()

    /** Sustituye la respuesta para un cursor (para probar respuestas raras de la API). */
    fun replacePage(cursor: String?, page: ExercisePageDto) {
        pages[cursor] = page
    }

    private val pages: MutableMap<String?, ExercisePageDto> = mutableMapOf(
        null to page("a1", "a2", next = "a2"),
        "a2" to page("b1", "b2", next = "b2"),
        "b2" to page("c1", "c2", next = null),
    )

    /** Las próximas peticiones con after = [cursor] lanzarán [errors], una por petición. */
    fun failNext(cursor: String?, vararg errors: Throwable) {
        this.errors.getOrPut(cursor) { ArrayDeque() }.addAll(errors)
    }

    override suspend fun exercises(limit: Int, after: String?): ExercisePageDto {
        requests += after
        errors[after]?.removeFirstOrNull()?.let { throw it }
        return pages.getValue(after)
    }

    private fun page(vararg ids: String, next: String?) = ExercisePageDto(
        meta = PageMetaDto(total = 6, hasNextPage = next != null, nextCursor = next ?: ids.last()),
        data = ids.map { ExerciseDto(exerciseId = it, name = "exercise $it", bodyParts = listOf("chest")) },
    )
}

/**
 * Respuesta HTTP de error, como la que lanza Retrofit (429 = demasiadas peticiones).
 * [retryAfterSeconds]: cabecera Retry-After, con la que la API dice cuánto esperar.
 */
fun httpError(code: Int, retryAfterSeconds: Long? = null): HttpException {
    val raw = okhttp3.Response.Builder()
        .code(code)
        .message("error")
        .protocol(Protocol.HTTP_1_1)
        .request(Request.Builder().url("https://oss.exercisedb.dev/").build())
        .apply { if (retryAfterSeconds != null) header("Retry-After", retryAfterSeconds.toString()) }
        .build()
    return HttpException(Response.error<Any>("".toResponseBody(), raw))
}
