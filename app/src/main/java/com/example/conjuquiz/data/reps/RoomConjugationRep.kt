package com.example.conjuquiz.data.reps

import com.example.conjuquiz.daos.ConjugationDAO
import com.example.conjuquiz.data.remote.Conjugation
import com.example.conjuquiz.data.remote.ConjugationApi
import com.example.conjuquiz.entities.CachedConjugation
import javax.inject.Inject
import kotlinx.serialization.json.Json

class RoomConjugationRep @Inject constructor(
    private val api: ConjugationApi,
    private val dao: ConjugationDAO,
    private val json: Json
) : ConjugationRep {

    override suspend fun getConjugation(verb: String): Conjugation {
        val key = verb.trim().lowercase()
        dao.getConjugation(key)?.let { cached ->
            return json.decodeFromString(Conjugation.serializer(), cached.json)
        }
        val fresh = api.conjugate(key).value
        dao.upsertConjugation(CachedConjugation(key, json.encodeToString(Conjugation.serializer(), fresh)))
        return fresh
    }

    override suspend fun prefetch(verbs: List<String>) {
        verbs.forEach { verb -> runCatching { getConjugation(verb) } }
    }
}