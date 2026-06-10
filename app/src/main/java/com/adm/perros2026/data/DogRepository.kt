package com.adm.perros2026.data

import com.adm.perros2026.data.local.DogFavorite
import com.adm.perros2026.data.local.DogFavoriteDao
import kotlinx.coroutines.flow.Flow

class DogRepository(private val dogFavoriteDao: DogFavoriteDao) {
    val allFavorites: Flow<List<DogFavorite>> = dogFavoriteDao.getAllFavorites()

    suspend fun addFavorite(imageUrl: String, breed: String) {
        dogFavoriteDao.insertFavorite(DogFavorite(imageUrl, breed))
    }

    suspend fun removeFavorite(imageUrl: String) {
        dogFavoriteDao.deleteFavorite(imageUrl)
    }

    fun isFavorite(imageUrl: String): Flow<Boolean> {
        return dogFavoriteDao.isFavorite(imageUrl)
    }
}
