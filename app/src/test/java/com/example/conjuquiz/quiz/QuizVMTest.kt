package com.example.conjuquiz.quiz

import com.example.conjuquiz.MainDispatcherRule
import com.example.conjuquiz.fakes.FakeConjugationRep
import com.example.conjuquiz.fakes.FakeLevelProgressRep
import com.example.conjuquiz.fakes.FakeResultsRep
import com.example.conjuquiz.fakes.FakeSavedAnswersRep
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class QuizVMTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val conjugationRep = FakeConjugationRep()
    private val resultsRep = FakeResultsRep()
    private val savedAnswersRep = FakeSavedAnswersRep()
    private val levelProgressRep = FakeLevelProgressRep()

    private fun createVM(level: Int = 1) =
        QuizVM(level, conjugationRep, resultsRep, savedAnswersRep, levelProgressRep)

    private fun QuizVM.answer(text: String) {
        onAnswerChange(text)
        submit()
    }

    @Test
    fun load_buildsQuestionsFromApi() {
        val state = createVM().uiState.value
        assertFalse(state.isLoading)
        assertFalse(state.isError)
        assertEquals(5, state.questions.size)
        assertEquals("ai", state.questions.first().correctAnswer)
        assertEquals(listOf("avoir"), conjugationRep.requested)
    }

    @Test
    fun load_showsErrorWhenApiFails() {
        conjugationRep.shouldFail = true
        val state = createVM().uiState.value
        assertTrue(state.isError)
        assertTrue(state.questions.isEmpty())
    }

    @Test
    fun load_retryAfterErrorLoadsQuestions() {
        conjugationRep.shouldFail = true
        val vm = createVM()
        conjugationRep.shouldFail = false
        vm.load()
        assertFalse(vm.uiState.value.isError)
        assertEquals(5, vm.uiState.value.questions.size)
    }

    @Test
    fun submit_acceptsAnswerWithoutPronoun() {
        val vm = createVM()
        vm.answer("ai")
        assertTrue(vm.uiState.value.isCorrect)
        assertEquals(1, vm.uiState.value.correctCount)
    }

    @Test
    fun submit_acceptsAnswerWithPronounCapsAndSpaces() {
        val vm = createVM()
        vm.answer("  J'AI ")
        assertTrue(vm.uiState.value.isCorrect)
    }

    @Test
    fun submit_wrongAnswerIsRecordedAsMistake() {
        val vm = createVM()
        vm.answer("as")
        val state = vm.uiState.value
        assertFalse(state.isCorrect)
        assertEquals(0, state.correctCount)
        assertEquals(1, state.mistakes.size)
        assertEquals("ai", state.mistakes.first().correctAnswer)
    }

    @Test
    fun submit_blankAnswerIsIgnored() {
        val vm = createVM()
        vm.answer("   ")
        assertFalse(vm.uiState.value.checked)
    }

    @Test
    fun submit_sameQuestionCannotBeScoredTwice() {
        val vm = createVM()
        vm.answer("ai")
        vm.answer("ai")
        assertEquals(1, vm.uiState.value.correctCount)
    }

    @Test
    fun next_movesToNextQuestionAndClearsAnswer() {
        val vm = createVM()
        vm.answer("ai")
        vm.next()
        val state = vm.uiState.value
        assertEquals(1, state.index)
        assertEquals("", state.answer)
        assertFalse(state.checked)
    }

    @Test
    fun finishingQuiz_savesScoreAndPercent() {
        val vm = createVM()
        listOf("ai", "as", "nous avons", "wrong", "ont").forEach {
            vm.answer(it)
            vm.next()
        }
        assertEquals(1L, vm.uiState.value.finishedResultId)
        val (result, mistakes) = resultsRep.saved.single()
        assertEquals(1, result.level)
        assertEquals(4, result.score)
        assertEquals(5, result.totalQtns)
        assertEquals(1, mistakes.size)
        assertEquals(listOf(1 to 80), levelProgressRep.recorded)
    }

    @Test
    fun save_addsCompletedSentenceOnce() {
        val vm = createVM()
        vm.answer("ai")
        vm.next()
        vm.answer("as")
        vm.save()
        vm.save()
        assertEquals(listOf("Tu as un chat."), savedAnswersRep.current.map { it.sentence })
        assertTrue(vm.uiState.value.saved)
    }
}