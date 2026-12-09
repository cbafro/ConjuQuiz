package com.example.conjuquiz.data

import com.example.conjuquiz.data.reps.RoomLevelProgressRep
import com.example.conjuquiz.fakes.FakeLevelProgressDAO
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LevelProgressRepTest {

    private val dao = FakeLevelProgressDAO()
    private val rep = RoomLevelProgressRep(dao)

    @Test
    fun onlyLevelOneIsUnlockedAtStart() = runTest {
        val levels = rep.observeLevels().first()
        assertEquals(listOf(true, false, false, false), levels.map { it.unlocked })
    }

    @Test
    fun perfectScoreUnlocksNextLevel() = runTest {
        rep.recordResult(level = 1, percent = 100)
        val levels = rep.observeLevels().first()
        assertTrue(levels[1].unlocked)
        assertFalse(levels[2].unlocked)
    }

    @Test
    fun scoreBelowPassDoesNotUnlockNextLevel() = runTest {
        rep.recordResult(level = 1, percent = 80)
        val levels = rep.observeLevels().first()
        assertFalse(levels[1].unlocked)
        assertEquals(80, levels[0].bestPercent)
    }

    @Test
    fun bestPercentKeepsHighestScore() = runTest {
        rep.recordResult(level = 1, percent = 80)
        rep.recordResult(level = 1, percent = 40)
        assertEquals(80, rep.observeLevels().first()[0].bestPercent)
    }

    @Test
    fun perfectScoreOnLastLevelDoesNotAddExtraLevel() = runTest {
        rep.recordResult(level = 4, percent = 100)
        assertEquals(4, rep.observeLevels().first().size)
    }
}