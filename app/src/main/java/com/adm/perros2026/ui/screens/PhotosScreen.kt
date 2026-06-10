package com.adm.perros2026.ui.screens

import android.content.Intent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.adm.perros2026.viewmodel.PhotosViewModel
import com.adm.perros2026.viewmodel.PhotosViewModelFactory

@Composable
fun PhotosScreen() {
    val context = LocalContext.current
    val repository = (context.applicationContext as DogApplication).repository
    val viewModel: PhotosViewModel = viewModel(
        factory = PhotosViewModelFactory(repository)
    )
    val state by viewModel.uiState.collectAsState()
    var selectedImage by remember { mutableStateOf<String?>(null) }

    Column(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "DOG API",
                style = MaterialTheme.typography.labelSmall,
                color = Orange
            )
            Text(
                text = "Fotos random",
                style = MaterialTheme.typography.headlineLarge
            )
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = { viewModel.loadImages() },
                enabled = !state.loading,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Orange,
                    contentColor = White
                )
            ) {
                Text(if (state.loading) "Cargando..." else "Ver otras fotos")
            }
        }

        if (state.error != null) {
            Text(
                text = state.error!!,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        if (state.loading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Orange)
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(state.images, key = { it }) { imageUrl ->
                    DogImageCard(
                        imageUrl = imageUrl,
                        isFavorite = state.favoriteUrls.contains(imageUrl),
                        onLike = { viewModel.toggleFavorite(imageUrl) },
                        onClick = { selectedImage = imageUrl }
                    )
                }
            }
        }
    }

    if (selectedImage != null) {
        AlertDialog(
            onDismissRequest = { selectedImage = null },
            modifier = Modifier.fillMaxWidth(0.95f),
            shape = RoundedCornerShape(8.dp),
            containerColor = NearBlackDark,
            title = {
                Text("Foto ampliada", color = White)
            },
            text = {
                AsyncImage(
                    model = selectedImage,
                    contentDescription = "Perro ampliado",
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 10f),
                    contentScale = ContentScale.Fit
                )
            },
            confirmButton = {
                Button(
                    onClick = { selectedImage = null },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = White,
                        contentColor = NearBlackDark
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Cerrar")
                }
            }
        )
    }
}

@Composable
private fun DogImageCard(
    imageUrl: String,
    isFavorite: Boolean,
    onLike: () -> Unit,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    
    val shareToWhatsApp = {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, "¡Mirá este perro en ADM Perros 2026!: $imageUrl")
            setPackage("com.whatsapp")
        }
        try {
            context.startActivity(intent)
        } catch (e: Exception) {
            val chooser = Intent.createChooser(Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, "¡Mirá este perro en ADM Perros 2026!: $imageUrl")
            }, "Compartir con")
            context.startActivity(chooser)
        }
    }

    val downloadImage = {
        val intent = Intent(context, DownloadService::class.java).apply {
            putExtra("url", imageUrl)
        }
        context.startService(intent)
    }

    Card(
        shape = RoundedCornerShape(8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = Modifier.clickable { onClick() }
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(4f / 3f)
            ) {
                AsyncImage(
                    model = imageUrl,
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                
                IconButton(
                    onClick = onLike,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(4.dp)
                        .background(Color.Black.copy(alpha = 0.4f), RoundedCornerShape(50.dp))
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Favorito",
                        tint = if (isFavorite) Pink else White
                    )
                }

                IconButton(
                    onClick = { downloadImage() },
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(4.dp)
                        .background(Color.Black.copy(alpha = 0.4f), RoundedCornerShape(50.dp))
                ) {
                    Icon(
                        imageVector = Icons.Default.Download,
                        contentDescription = "Descargar",
                        tint = White
                    )
                }
            }
            Column(modifier = Modifier.padding(8.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Ampliar",
                        color = White,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier
                            .background(NearBlackDark, RoundedCornerShape(50.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                    
                    IconButton(
                        onClick = shareToWhatsApp,
                        modifier = Modifier
                            .size(32.dp)
                            .background(Color(0xFF25D366), RoundedCornerShape(50.dp))
                    ) {
                        Icon(
                            Icons.Default.Share,
                            contentDescription = "WhatsApp",
                            tint = White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}
