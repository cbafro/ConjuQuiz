package com.example.conjuquiz.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import retrofit2.http.GET
import retrofit2.http.Path

@Serializable
data class ConjugationResponse(val value: Conjugation)

@Serializable
data class Conjugation(
    val verb: VerbInfo,
    val moods: Map<String, Map<String, List<ConjugatedForm>>>
)

@Serializable
data class VerbInfo(
    val infinitive: String,
    @SerialName("translation_en") val translationEn: String? = null
)

@Serializable
data class ConjugatedForm(
    @SerialName("c") val forms: List<String> = emptyList(),
    @SerialName("pr") val pronoun: String? = null
)

interface ConjugationApi {
    @GET("conjugate/fr/{verb}")
    suspend fun conjugate(@Path("verb") verb: String): ConjugationResponse
}