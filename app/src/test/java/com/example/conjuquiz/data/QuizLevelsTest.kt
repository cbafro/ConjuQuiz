package com.example.conjuquiz.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class QuizLevelsTest {

    @Test
    fun stripPronoun_removesRegularPronoun() {
        assertEquals("avons", stripPronoun("nous avons", "nous"))
    }

    @Test
    fun stripPronoun_removesElidedJe() {
        assertEquals("ai", stripPronoun("j'ai", "je"))
    }

    @Test
    fun stripPronoun_leavesFormWithoutPronoun() {
        assertEquals("ayons", stripPronoun("ayons", "nous"))
    }

    @Test
    fun normalizeAnswer_ignoresCaseAndOuterSpaces() {
        assertEquals("j'ai", normalizeAnswer("  J'AI  "))
    }

    @Test
    fun normalizeAnswer_convertsCurlyApostrophe() {
        assertEquals("j'ai", normalizeAnswer("j’ai"))
    }

    @Test
    fun normalizeAnswer_collapsesInnerSpaces() {
        assertEquals("nous avons", normalizeAnswer("nous    avons"))
    }

    @Test
    fun forLevel_returnsMatchingLevel() {
        assertEquals("aller", QuizLevels.forLevel(2).verb)
    }

    @Test
    fun forLevel_unknownLevelFallsBackToFirst() {
        assertEquals(1, QuizLevels.forLevel(99).number)
    }

    @Test
    fun hasNextLevel_trueForAllButLastLevel() {
        assertTrue(hasNextLevel(1))
        assertFalse(hasNextLevel(QuizLevels.all.last().number))
    }

    @Test
    fun everyQuestionHasExactlyOneBlank() {
        QuizLevels.all.flatMap { it.questions }.forEach { question ->
            assertEquals(question.sentence, 1, question.sentence.split("____").size - 1)
        }
    }
}