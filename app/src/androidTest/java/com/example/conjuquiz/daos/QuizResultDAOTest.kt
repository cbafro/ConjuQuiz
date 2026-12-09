package com.example.conjuquiz.daos

import android.content.Context
import androidx.room3.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.conjuquiz.data.ConjuDB
import com.example.conjuquiz.entities.Mistake
import com.example.conjuquiz.entities.QuizResult
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class QuizResultDAOTest {

    private lateinit var db: ConjuDB
    private lateinit var dao: QuizResultDAO

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder<ConjuDB>(context)
            .setDriver(BundledSQLiteDriver())
            .build()
        dao = db.quizResultDao()
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun resultWithMistakes_isReturnedById() = runTest {
        val id = dao.insertResult(QuizResult(level = 1, score = 4, totalQtns = 5))
        dao.insertMistakes(
            listOf(Mistake(resultId = id, questionText = "Vous avont raison.", correctAnswer = "avez"))
        )
        val loaded = dao.observeResultById(id).first()
        assertNotNull(loaded)
        assertEquals(4, loaded!!.result.score)
        assertEquals(5, loaded.result.totalQtns)
        assertEquals(1, loaded.mistakes.size)
        assertEquals("avez", loaded.mistakes.first().correctAnswer)
    }

    @Test
    fun unknownId_returnsNull() = runTest {
        assertNull(dao.observeResultById(999).first())
    }
}