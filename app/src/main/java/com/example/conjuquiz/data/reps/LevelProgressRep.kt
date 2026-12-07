package com.example.conjuquiz.data.reps

import com.example.conjuquiz.daos.LevelProgressDAO
import com.example.conjuquiz.data.QuizLevels
import com.example.conjuquiz.entities.LevelProgressEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

data class LevelState(val number: Int, val verb: String, val unlocked: Boolean, val bestPercent: Int)

interface LevelProgressRep {
    fun observeLevels(): Flow<List<LevelState>>
    suspend fun recordResult(level: Int, percent: Int)
}

class RoomLevelProgressRep @Inject constructor(
    private val dao: LevelProgressDAO
) : LevelProgressRep {

    private val passPercent = 100 // score needed to unlock the next level

    override fun observeLevels(): Flow<List<LevelState>> =
        dao.observeAll().map { rows ->
            val byLevel = rows.associateBy { it.level }
            QuizLevels.all.map { lvl ->
                val row = byLevel[lvl.number]
                LevelState(
                    number = lvl.number,
                    verb = lvl.verb.replaceFirstChar { it.uppercase() },
                    unlocked = lvl.number == 1 || row?.unlocked == true,
                    bestPercent = row?.bestPercent ?: 0
                )
            }
        }

    override suspend fun recordResult(level: Int, percent: Int) {
        val current = dao.get(level)
        dao.upsert(
            LevelProgressEntity(
                level = level,
                unlocked = true,
                bestPercent = maxOf(current?.bestPercent ?: 0, percent)
            )
        )
        if (percent >= passPercent && QuizLevels.all.any { it.number == level + 1 }) {
            val next = dao.get(level + 1)
            dao.upsert(
                LevelProgressEntity(level + 1, unlocked = true, bestPercent = next?.bestPercent ?: 0)
            )
        }
    }
}