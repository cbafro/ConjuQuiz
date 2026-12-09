package com.example.conjuquiz.saved

import com.example.conjuquiz.MainDispatcherRule
import com.example.conjuquiz.fakes.FakeSavedAnswersRep
import com.example.conjuquiz.ui.components.ScreenStatus
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SavedAnswersVMTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val rep = FakeSavedAnswersRep()

    @Test
    fun noSavedAnswers_showsEmptyState() = runTest {
        val vm = SavedAnswersVM(rep)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }
        assertEquals(ScreenStatus.Empty, vm.uiState.value.status)
    }

    @Test
    fun savedAnswers_showContent() = runTest {
        rep.add("Tu as un chat.")
        val vm = SavedAnswersVM(rep)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }
        assertEquals(ScreenStatus.Content, vm.uiState.value.status)
        assertEquals("Tu as un chat.", vm.uiState.value.items.single().sentence)
    }

    @Test
    fun removeAnswer_removesItFromList() = runTest {
        rep.add("Tu as un chat.")
        rep.add("Nous avons faim.")
        val vm = SavedAnswersVM(rep)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }
        vm.removeAnswer(1)
        assertEquals(listOf("Nous avons faim."), vm.uiState.value.items.map { it.sentence })
    }
}