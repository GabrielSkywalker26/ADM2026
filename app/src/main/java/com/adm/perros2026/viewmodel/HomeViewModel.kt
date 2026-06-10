package com.adm.perros2026.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adm.perros2026.data.api.BreedCard
import com.adm.perros2026.data.api.DogApiService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

private const val BREEDS_PER_PAGE = 4
private const val BREED_SLIDER_PAGES = 3
private const val BREED_BATCH_SIZE = 4
private const val PHOTOS_PER_PAGE = 3
private const val PHOTO_SLIDER_PAGES = 3
private const val PHOTO_BATCH_SIZE = 3

data class HomeUiState(
    val breedCards: List<BreedCard?> = emptyList(),
    val breedSlideIndex: Int = 0,
    val breedSliderLoading: Boolean = false,
    val breedSliderError: String? = null,
    val photoItems: List<String?> = emptyList(),
    val photoSlideIndex: Int = 0,
    val photoSliderLoading: Boolean = false,
    val photoSliderError: String? = null
)

class HomeViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private val loadedBreedBatches = mutableSetOf<Int>()
    private val loadedPhotoBatches = mutableSetOf<Int>()
    private val usedBreedValues = mutableListOf<String>()

    init {
        initializeBreedSlots()
        initializePhotoSlots()
        loadBreedBatch(0)
        loadPhotoBatch(0)
    }

    private fun initializeBreedSlots() {
        _uiState.value = _uiState.value.copy(
            breedCards = List(BREED_SLIDER_PAGES * BREEDS_PER_PAGE) { null }
        )
    }

    private fun initializePhotoSlots() {
        _uiState.value = _uiState.value.copy(
            photoItems = List(PHOTO_SLIDER_PAGES * PHOTOS_PER_PAGE) { null }
        )
    }

    private fun loadBreedBatch(batchIndex: Int) {
        if (loadedBreedBatches.contains(batchIndex)) return
        loadedBreedBatches.add(batchIndex)

        viewModelScope.launch {
            try {
                val cards = DogApiService.fetchRandomBreedCards(
                    count = BREED_BATCH_SIZE,
                    excludeValues = usedBreedValues
                )
                usedBreedValues.addAll(cards.map { it.value })

                val current = _uiState.value.breedCards.toMutableList()
                val startIndex = batchIndex * BREED_BATCH_SIZE
                cards.forEachIndexed { index, card ->
                    current[startIndex + index] = card
                }
                _uiState.value = _uiState.value.copy(breedCards = current)
            } catch (e: Exception) {
                loadedBreedBatches.remove(batchIndex)
                _uiState.value = _uiState.value.copy(
                    breedSliderError = e.message ?: "Error al cargar razas"
                )
            }
        }
    }

    private fun loadPhotoBatch(batchIndex: Int) {
        if (loadedPhotoBatches.contains(batchIndex)) return
        loadedPhotoBatches.add(batchIndex)

        viewModelScope.launch {
            try {
                val images = DogApiService.fetchRandomDogImages(PHOTO_BATCH_SIZE)
                val current = _uiState.value.photoItems.toMutableList()
                val startIndex = batchIndex * PHOTO_BATCH_SIZE
                images.forEachIndexed { index, image ->
                    current[startIndex + index] = image
                }
                _uiState.value = _uiState.value.copy(photoItems = current)
            } catch (e: Exception) {
                loadedPhotoBatches.remove(batchIndex)
                _uiState.value = _uiState.value.copy(
                    photoSliderError = e.message ?: "Error al cargar fotos"
                )
            }
        }
    }

    fun moveBreedNext() {
        val state = _uiState.value
        if (state.breedSlideIndex >= BREED_SLIDER_PAGES - 1) return
        val nextSlide = state.breedSlideIndex + 1
        _uiState.value = state.copy(breedSlideIndex = nextSlide, breedSliderLoading = true)
        loadBreedBatch(nextSlide)
        _uiState.value = _uiState.value.copy(breedSliderLoading = false)
    }

    fun moveBreedPrev() {
        val state = _uiState.value
        if (state.breedSlideIndex <= 0) return
        _uiState.value = state.copy(breedSlideIndex = state.breedSlideIndex - 1)
    }

    fun movePhotoNext() {
        val state = _uiState.value
        if (state.photoSlideIndex >= PHOTO_SLIDER_PAGES - 1) return
        val nextSlide = state.photoSlideIndex + 1
        _uiState.value = state.copy(photoSlideIndex = nextSlide, photoSliderLoading = true)
        loadPhotoBatch(nextSlide)
        _uiState.value = _uiState.value.copy(photoSliderLoading = false)
    }

    fun movePhotoPrev() {
        val state = _uiState.value
        if (state.photoSlideIndex <= 0) return
        _uiState.value = state.copy(photoSlideIndex = state.photoSlideIndex - 1)
    }
}
