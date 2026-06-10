package com.adm.perros2026.ui.screens

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.adm.perros2026.DogApplication
import com.adm.perros2026.service.DownloadService
import com.adm.perros2026.ui.theme.NearBlackDark
import com.adm.perros2026.ui.theme.Orange
import com.adm.perros2026.ui.theme.Pink
import com.adm.perros2026.ui.theme.White
import com.adm.perros2026.viewmodel.BreedsViewModel
import com.adm.perros2026.viewmodel.BreedsViewModelFactory

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BreedsScreen(
    initialBreed: String = "",
) {
    val context = LocalContext.current
    val repository = (context.applicationContext as DogApplication).repository
    val viewModel: BreedsViewModel = viewModel(
        factory = BreedsViewModelFactory(repository)
    )
    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(initialBreed, state.breeds) {
        if (initialBreed.isNotEmpty() && state.breeds.isNotEmpty()) {
            val breedExists = state.breeds.any { it.value == initialBreed }
            if (breedExists && state.selectedBreed != initialBreed) {
                viewModel.selectBreed(initialBreed)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = "DOG API",
            style = MaterialTheme.typography.labelSmall,
            color = Orange
        )
        Text(
            text = "Ver razas",
            style = MaterialTheme.typography.headlineLarge
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Elegí una raza y navegá entre fotos con el botón siguiente.",
            style = MaterialTheme.typography.bodyLarge
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (state.error != null) {
            Text(
                text = state.error!!,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }

        Card(
            shape = RoundedCornerShape(8.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                var expanded by remember { mutableStateOf(false) }

                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded }
                ) {
                    OutlinedTextField(
                        value = state.breeds.find { it.value == state.selectedBreed }?.label ?: "",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Raza") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        state.breeds.forEach { breed ->
                            DropdownMenuItem(
                                text = { Text(breed.label) },
                                onClick = {
                                    viewModel.selectBreed(breed.value)
                                    expanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = { viewModel.loadNextImage() },
                    enabled = !state.loadingBreeds && !state.loadingImage && state.selectedBreed.isNotEmpty(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Orange,
                        contentColor = White
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        if (state.loadingImage) "Buscando..." else "Next"
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (state.loadingBreeds || state.loadingImage) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Orange)
            }
        } else if (state.currentImage != null) {
            val shareToWhatsApp = {
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, "¡Mirá esta raza en ADM Perros 2026!: ${state.currentImage}")
                    setPackage("com.whatsapp")
                }
                try {
                    context.startActivity(intent)
                } catch (e: Exception) {
                    val chooser = Intent.createChooser(Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, "¡Mirá esta raza en ADM Perros 2026!: ${state.currentImage}")
                    }, "Compartir con")
                    context.startActivity(chooser)
                }
            }

            val downloadImage = {
                val intent = Intent(context, DownloadService::class.java).apply {
                    putExtra("url", state.currentImage)
                }
                context.startService(intent)
                Unit
            }

            Card(
                shape = RoundedCornerShape(8.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    AsyncImage(
                        model = state.currentImage,
                        contentDescription = state.selectedBreed,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 10f),
                        contentScale = ContentScale.Crop
                    )
                    IconButton(
                        onClick = { viewModel.toggleFavorite() },
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                            .background(Color.Black.copy(alpha = 0.4f), RoundedCornerShape(50.dp))
                    ) {
                        val isFav = state.currentImage != null && state.favoriteUrls.contains(state.currentImage)
                        Icon(
                            imageVector = if (isFav) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = null,
                            tint = if (isFav) Pink else White
                        )
                    }

                    IconButton(
                        onClick = { downloadImage() },
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(8.dp)
                            .background(Color.Black.copy(alpha = 0.4f), RoundedCornerShape(50.dp))
                    ) {
                        Icon(
                            imageVector = Icons.Default.Download,
                            contentDescription = null,
                            tint = White
                        )
                    }
                }
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "RAZA",
                            style = MaterialTheme.typography.labelSmall,
                            color = White,
                            modifier = Modifier
                                .background(NearBlackDark, RoundedCornerShape(50.dp))
                                .padding(horizontal = 12.dp, vertical = 4.dp)
                        )

                        IconButton(
                            onClick = { shareToWhatsApp() },
                            modifier = Modifier
                                .size(40.dp)
                                .background(Color(0xFF25D366), RoundedCornerShape(50.dp))
                        ) {
                            Icon(
                                Icons.Default.Share,
                                contentDescription = null,
                                tint = White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = state.breeds.find { it.value == state.selectedBreed }?.label ?: "",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }
        }
    }
}
