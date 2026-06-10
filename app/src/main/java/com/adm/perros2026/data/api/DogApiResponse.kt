package com.adm.perros2026.data.api

import kotlinx.serialization.Serializable

@Serializable
data class RandomImagesResponse(
    val message: List<String>,
    val status: String
)

@Serializable
data class BreedsResponse(
    val message: Map<String, List<String>>,
    val status: String
)

@Serializable
data class SingleImageResponse(
    val message: String,
    val status: String
)

data class BreedCard(
    val value: String,
    val label: String,
    val imageUrl: String
)
