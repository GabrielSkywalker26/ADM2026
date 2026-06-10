package com.adm.perros2026.viewmodel

import com.adm.perros2026.data.DogRepository
import com.adm.perros2026.data.api.DogApiService
import com.adm.perros2026.data.local.DogFavorite
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkAll
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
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
class BreedsViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var repository: DogRepository
    private lateinit var viewModel: BreedsViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        repository = mockk(relaxed = true)
        mockkObject(DogApiService)

        every { repository.allFavorites } returns flowOf(emptyList())
        
        coEvery { DogApiService.fetchBreeds() } returns mapOf("labrador" to emptyList())
        coEvery { DogApiService.fetchRandomImageByBreed("labrador") } returns "https://example.com/dog.jpg"
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
        unmockkAll()
    }

    @Test
    fun `loadBreeds should update state with breeds and first breed image`() = runTest {
        viewModel = BreedsViewModel(repository)
        
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(1, state.breeds.size)
        assertEquals("labrador", state.breeds[0].value)
        assertEquals("Labrador", state.breeds[0].label)
        assertEquals("labrador", state.selectedBreed)
        assertEquals("https://example.com/dog.jpg", state.currentImage)
    }

    @Test
    fun `toggleFavorite should call repository addFavorite if not in favorites`() = runTest {
        coEvery { DogApiService.fetchRandomImageByBreed(any()) } returns "https://example.com/dog.jpg"
        
        viewModel = BreedsViewModel(repository)
        advanceUntilIdle()

        viewModel.toggleFavorite()
        advanceUntilIdle()

        coEvery { repository.addFavorite("https://example.com/dog.jpg", "labrador") }
    }
}
