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

data class PhotosUiState(
    val images: List<String> = emptyList(),
    val favoriteUrls: Set<String> = emptySet(),
    val loading: Boolean = false,
    val error: String? = null
)

class PhotosViewModel(private val repository: DogRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(PhotosUiState())
    val uiState: StateFlow<PhotosUiState> = _uiState.asStateFlow()

    init {
        loadImages()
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

    fun loadImages() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(loading = true, error = null)
            try {
                val images = DogApiService.fetchRandomDogImages(10)
                _uiState.value = _uiState.value.copy(images = images, loading = false)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    loading = false,
                    error = e.message ?: "Error al cargar fotos"
                )
            }
        }
    }

    fun toggleFavorite(imageUrl: String) {
        viewModelScope.launch {
            if (_uiState.value.favoriteUrls.contains(imageUrl)) {
                repository.removeFavorite(imageUrl)
            } else {
                val breed = extractBreedFromUrl(imageUrl)
                repository.addFavorite(imageUrl, breed)
            }
        }
    }

    private fun extractBreedFromUrl(url: String): String {
        return try {
            val parts = url.split("/")
            val breedPart = parts[parts.indexOf("breeds") + 1]
            breedPart.replace("-", " ")
        } catch (e: Exception) {
            "Desconocida"
        }
    }
}

class PhotosViewModelFactory(private val repository: DogRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(PhotosViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return PhotosViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
