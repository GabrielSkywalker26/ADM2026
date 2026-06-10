package com.adm.perros2026.data.api

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException

object DogApiService {
    private const val BASE_URL = "https://dog.ceo/api"

    private val client = OkHttpClient()
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun fetchRandomDogImages(count: Int = 6): List<String> = withContext(Dispatchers.IO) {
        val request = Request.Builder()
            .url("$BASE_URL/breeds/image/random/$count")
            .build()
        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) throw IOException("HTTP ${response.code}")
            val body = response.body?.string() ?: throw IOException("Empty body")
            json.decodeFromString<RandomImagesResponse>(body).message
        }
    }

    suspend fun fetchBreeds(): Map<String, List<String>> = withContext(Dispatchers.IO) {
        val request = Request.Builder()
            .url("$BASE_URL/breeds/list/all")
            .build()
        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) throw IOException("HTTP ${response.code}")
            val body = response.body?.string() ?: throw IOException("Empty body")
            json.decodeFromString<BreedsResponse>(body).message
        }
    }

    suspend fun fetchRandomImageByBreed(breedValue: String): String = withContext(Dispatchers.IO) {
        val path = breedValue.split("/").let { parts ->
            if (parts.size == 2) {
                "/breed/${parts[0]}/${parts[1]}/images/random"
            } else {
                "/breed/$breedValue/images/random"
            }
        }
        val request = Request.Builder()
            .url("$BASE_URL$path")
            .build()
        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) throw IOException("HTTP ${response.code}")
            val body = response.body?.string() ?: throw IOException("Empty body")
            json.decodeFromString<SingleImageResponse>(body).message
        }
    }

    suspend fun fetchRandomBreedCards(
        count: Int,
        excludeValues: List<String> = emptyList()
    ): List<BreedCard> = withContext(Dispatchers.IO) {
        val allBreeds = fetchBreeds()
        val options = allBreeds.flatMap { (breed, subBreeds) ->
            if (subBreeds.isEmpty()) {
                listOf(BreedCardOption(breed, formatBreedName(breed)))
            } else {
                subBreeds.map { sub ->
                    BreedCardOption("$breed/$sub", "${formatBreedName(sub)} ${formatBreedName(breed)}")
                }
            }
        }

        val excluded = excludeValues.toSet()
        val available = options.filter { it.value !in excluded }
        val picked = available.shuffled().take(count)

        picked.map { option ->
            BreedCard(
                value = option.value,
                label = option.label,
                imageUrl = fetchRandomImageByBreed(option.value)
            )
        }
    }

    private fun formatBreedName(value: String): String {
        return value.split("/", "-").joinToString(" ") { part ->
            part.replaceFirstChar { it.uppercase() }
        }
    }

    private data class BreedCardOption(
        val value: String,
        val label: String
    )
}
