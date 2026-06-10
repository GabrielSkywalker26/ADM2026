package com.adm.perros2026.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.adm.perros2026.data.DogRepository
import com.adm.perros2026.data.api.DogApiService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class BreedOption(
    val value: String,
    val label: String
)

data class BreedsUiState(
    val breeds: List<BreedOption> = emptyList(),
    val selectedBreed: String = "",
    val currentImage: String? = null,
    val favoriteUrls: Set<String> = emptySet(),
    val loadingBreeds: Boolean = false,
    val loadingImage: Boolean = false,
    val error: String? = null
)

class BreedsViewModel(private val repository: DogRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(BreedsUiState())
    val uiState: StateFlow<BreedsUiState> = _uiState.asStateFlow()

    init {
        loadBreeds()
        observeFavorites()
    }

    private fun observeFavorites() {
        viewModelScope.launch {
            repository.allFavorites.collect { favorites ->
                _uiState.value = _uiState.value.copy(
                    favoriteUrls = favorites.map { it.imageUrl }.toSet()
                )
            }
        }
    }

    private fun loadBreeds() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(loadingBreeds = true)
            try {
                val breedsMap = DogApiService.fetchBreeds()
                val breeds = breedsMap.flatMap { (breed, subBreeds) ->
                    if (subBreeds.isEmpty()) {
                        listOf(BreedOption(breed, formatBreedName(breed)))
                    } else {
                        subBreeds.map { sub ->
                            BreedOption(
                                value = "$breed/$sub",
                                label = "${formatBreedName(sub)} ${formatBreedName(breed)}"
                            )
                        }
                    }
                }.sortedBy { it.label }

                val firstBreed = breeds.firstOrNull()?.value ?: ""
                var image: String? = null
                if (firstBreed.isNotEmpty()) {
                    try {
                        image = DogApiService.fetchRandomImageByBreed(firstBreed)
                    } catch (_: Exception) {}
                }

                _uiState.value = BreedsUiState(
                    breeds = breeds,
                    selectedBreed = firstBreed,
                    currentImage = image
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    loadingBreeds = false,
                    error = e.message ?: "Error al cargar razas"
                )
            }
        }
    }

    fun selectBreed(value: String) {
        _uiState.value = _uiState.value.copy(selectedBreed = value, loadingImage = true)
        loadBreedImage(value)
    }

    fun loadNextImage() {
        val breed = _uiState.value.selectedBreed
        if (breed.isNotEmpty()) loadBreedImage(breed)
    }

    fun toggleFavorite() {
        val currentImage = _uiState.value.currentImage
        val selectedBreed = _uiState.value.selectedBreed
        if (currentImage != null) {
            viewModelScope.launch {
                if (_uiState.value.favoriteUrls.contains(currentImage)) {
                    repository.removeFavorite(currentImage)
                } else if (selectedBreed.isNotEmpty()) {
                    repository.addFavorite(currentImage, selectedBreed)
                }
            }
        }
    }

    private fun loadBreedImage(breedValue: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(loadingImage = true, error = null)
            try {
                val image = DogApiService.fetchRandomImageByBreed(breedValue)
                _uiState.value = _uiState.value.copy(
                    currentImage = image,
                    loadingImage = false
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    loadingImage = false,
                    error = e.message ?: "Error al cargar imagen"
                )
            }
        }
    }

    private fun formatBreedName(value: String): String {
        return value.split("/", "-").joinToString(" ") { part ->
            part.replaceFirstChar { it.uppercase() }
        }
    }
}

class BreedsViewModelFactory(private val repository: DogRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(BreedsViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return BreedsViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
