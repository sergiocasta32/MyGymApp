package com.sergiocv.mygymapp.data.remote

import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

/** Máximo de ejercicios por petición que permite la API. */
const val EXERCISE_DB_PAGE_SIZE = 25

/**
 * API gratuita de ExerciseDB V1 (AscendAPI). Retrofit genera la implementación a partir
 * de las anotaciones: @GET es la ruta y cada @Query un parámetro de la URL.
 * Al ser una interfaz, en los tests se sustituye por una falsa.
 */
interface ExerciseDbApi {

    /**
     * Una tanda de ejercicios. [after] = id del último recibido (null para la primera tanda).
     * Lanza IOException sin conexión y HttpException si el servidor responde con error.
     */
    @GET("exercises")
    suspend fun exercises(
        @Query("limit") limit: Int,
        @Query("after") after: String?,
    ): ExercisePageDto
}

fun createExerciseDbApi(baseUrl: String = "https://oss.exercisedb.dev/api/v1/"): ExerciseDbApi =
    Retrofit.Builder()
        .baseUrl(baseUrl)
        .addConverterFactory(exerciseDbJson.asConverterFactory("application/json".toMediaType()))
        .build()
        .create(ExerciseDbApi::class.java)
