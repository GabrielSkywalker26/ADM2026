package com.adm.perros2026.viewmodel

import com.adm.perros2026.data.api.BreedCard
import com.adm.perros2026.data.api.DogApiService
import io.mockk.coEvery
import io.mockk.mockkObject
import io.mockk.unmockkAll
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var viewModel: HomeViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        mockkObject(DogApiService)

        coEvery { DogApiService.fetchRandomBreedCards(any(), any()) } returns listOf(
            BreedCard("beagle", "Beagle", "url1")
        )
        coEvery { DogApiService.fetchRandomDogImages(any()) } returns listOf("img1")
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
        unmockkAll()
    }

    @Test
    fun `initialization should load first batch of breeds and photos`() = runTest {
        viewModel = HomeViewModel()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals("beagle", state.breedCards[0]?.value)
        assertEquals("img1", state.photoItems[0])
    }

    @Test
    fun `moveBreedNext should increment index and load next batch`() = runTest {
        viewModel = HomeViewModel()
        advanceUntilIdle()

        coEvery { DogApiService.fetchRandomBreedCards(any(), any()) } returns listOf(
            BreedCard("boxer", "Boxer", "url2")
        )

        viewModel.moveBreedNext()
        advanceUntilIdle()

        assertEquals(1, viewModel.uiState.value.breedSlideIndex)
        assertEquals("boxer", viewModel.uiState.value.breedCards[4]?.value)
    }
}
