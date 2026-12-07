package com.example.conjuquiz.data.reps


import com.example.conjuquiz.daos.SavedAnswerDAO
import com.example.conjuquiz.entities.SavedAnswerEntity
import com.example.conjuquiz.saved.SavedAnswerr
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class RoomSavedAnswersRep @Inject constructor(
    private val dao: SavedAnswerDAO
) : SavedAnswersRep {

    override fun observeAll(): Flow<List<SavedAnswerr>> =
        dao.observeAll().map { list -> list.map { SavedAnswerr(it.id, it.text) } }

    override suspend fun add(text: String) {
        dao.insert(SavedAnswerEntity(text = text))
    }

    override suspend fun remove(id: Long) {
        dao.delete(id)
    }
}