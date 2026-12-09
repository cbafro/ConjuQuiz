package com.example.conjuquiz.daos

import android.content.Context
import androidx.room3.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.conjuquiz.data.ConjuDB
import com.example.conjuquiz.entities.SavedAnswerEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SavedAnswerDAOTest {

    private lateinit var db: ConjuDB
    private lateinit var dao: SavedAnswerDAO

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder<ConjuDB>(context)
            .setDriver(BundledSQLiteDriver())
            .build()
        dao = db.savedAnswerDao()
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun insert_thenObserveAllReturnsIt() = runTest {
        dao.insert(SavedAnswerEntity(text = "Tu as un chat."))
        val all = dao.observeAll().first()
        assertEquals(1, all.size)
        assertEquals("Tu as un chat.", all.first().text)
        assertTrue(all.first().id > 0)
    }

    @Test
    fun delete_removesOnlyThatAnswer() = runTest {
        dao.insert(SavedAnswerEntity(text = "Tu as un chat."))
        dao.insert(SavedAnswerEntity(text = "Nous avons faim."))
        val toDelete = dao.observeAll().first().first { it.text == "Tu as un chat." }
        dao.delete(toDelete.id)
        assertEquals(listOf("Nous avons faim."), dao.observeAll().first().map { it.text })
    }
}