package com.adm.perros2026.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.adm.perros2026.data.api.BreedCard
import com.adm.perros2026.ui.theme.*
import com.adm.perros2026.viewmodel.HomeViewModel

private const val BREEDS_PER_PAGE = 4
private const val BREED_SLIDER_PAGES = 3
private const val PHOTOS_PER_PAGE = 3
private const val PHOTO_SLIDER_PAGES = 3

private data class Product(val name: String, val price: String)

private val products = listOf(
    Product("Eukanuba", "$1900.99"),
    Product("Balanced", "$2500.99"),
    Product("Grain Plus", "$3500.99")
)

@Composable
fun HomeScreen(
    onNavigateToPhotos: () -> Unit = {},
    onNavigateToBreeds: () -> Unit = {},
    onNavigateToBreedDetail: (String) -> Unit = {},
    viewModel: HomeViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        HeroSection(onNavigateToPhotos, onNavigateToBreeds)
        BreedCarouselSection(
            state = state,
            onBreedClick = onNavigateToBreedDetail,
            onNext = { viewModel.moveBreedNext() },
            onPrev = { viewModel.moveBreedPrev() }
        )
        ProductsSection()
        PromoSection(onNavigateToBreeds)
        PhotosCarouselSection(
            state = state,
            onNext = { viewModel.movePhotoNext() },
            onPrev = { viewModel.movePhotoPrev() }
        )
        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun HeroSection(
    onNavigateToPhotos: () -> Unit,
    onNavigateToBreeds: () -> Unit
) {
    Column(modifier = Modifier.padding(16.dp)) {
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "DOG API",
            style = MaterialTheme.typography.labelSmall,
            color = Orange
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Encontrá las mejores\nfotos de perros!",
            style = MaterialTheme.typography.headlineLarge
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "Disfrutá de nuestra selección de fotos diarias y descubrí miles de ejemplares en nuestra búsqueda aleatoria!",
            style = MaterialTheme.typography.bodyLarge,
            maxLines = 4
        )
        Spacer(modifier = Modifier.height(20.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(
                onClick = onNavigateToPhotos,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Orange,
                    contentColor = White
                )
            ) {
                Text("Ver fotos")
            }
            Button(
                onClick = onNavigateToBreeds,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Orange,
                    contentColor = White
                )
            ) {
                Text("Mostrar por raza")
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun BreedCarouselSection(
    state: com.adm.perros2026.viewmodel.HomeUiState,
    onBreedClick: (String) -> Unit,
    onNext: () -> Unit,
    onPrev: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(White)
            .padding(vertical = 24.dp, horizontal = 16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Mostrar por raza",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Black,
                    fontSize = 22.sp
                )
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                CarouselArrow(
                    enabled = state.breedSlideIndex > 0 && !state.breedSliderLoading,
                    onClick = onPrev
                )
                CarouselArrow(
                    enabled = state.breedSlideIndex < BREED_SLIDER_PAGES - 1 && !state.breedSliderLoading,
                    loading = state.breedSliderLoading,
                    onClick = onNext
                )
            }
        }

        if (state.breedSliderError != null) {
            Text(
                text = state.breedSliderError,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(vertical = 8.dp)
            )
        }

        val pagerState = rememberPagerState(pageCount = { BREED_SLIDER_PAGES })
        LaunchedEffect(state.breedSlideIndex) {
            pagerState.animateScrollToPage(state.breedSlideIndex)
        }

        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp)
        ) { page ->
            Column {
                val startIndex = page * BREEDS_PER_PAGE
                for (row in 0..1) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        for (col in 0..1) {
                            val index = startIndex + row * 2 + col
                            if (index < state.breedCards.size) {
                                val card = state.breedCards[index]
                                BreedCardItem(
                                    breed = card,
                                    onClick = { card?.let { onBreedClick(it.value) } },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                    if (row == 0) Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }
}

@Composable
private fun BreedCardItem(
    breed: BreedCard?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.clickable(enabled = breed != null) { onClick() },
        shape = RoundedCornerShape(8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        if (breed != null) {
            AsyncImage(
                model = breed.imageUrl,
                contentDescription = breed.label,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f),
                contentScale = ContentScale.Crop
            )
            Column(modifier = Modifier.padding(8.dp)) {
                Text(
                    text = breed.label,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = NearBlack
                    )
                )
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .background(Color(0xFFECECEC)),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp,
                    color = Orange
                )
            }
            Column(modifier = Modifier.padding(8.dp)) {
                Text("Cargando...", style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
private fun CarouselArrow(
    enabled: Boolean,
    loading: Boolean = false,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(if (enabled) NearBlackDark else NearBlackDark.copy(alpha = 0.35f))
            .clickable(enabled = enabled) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(18.dp),
                strokeWidth = 2.dp,
                color = White
            )
        } else {
            Text(
                text = if (enabled) ">" else "",
                color = White,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
        }
    }
}

@Composable
private fun ProductsSection() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(BackgroundLight)
            .padding(vertical = 24.dp, horizontal = 16.dp)
    ) {
        Text(
            text = "Productos asociados",
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.Black,
                fontSize = 22.sp
            )
        )
        Spacer(modifier = Modifier.height(16.dp))
        products.chunked(3).forEach { rowProducts ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                rowProducts.forEach { product ->
                    ProductCard(product, modifier = Modifier.weight(1f))
                }
                repeat(3 - rowProducts.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun ProductCard(product: Product, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(4f / 3f)
                    .background(White),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = product.name.first().uppercase(),
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Black,
                    color = Orange
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = product.name,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.ExtraBold
                )
            )
            Text(
                text = product.price,
                color = Orange,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 15.sp
            )
        }
    }
}

@Composable
private fun PromoSection(onNavigateToBreeds: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Orange)
            .padding(vertical = 32.dp, horizontal = 16.dp)
    ) {
        Text(
            text = "DOG API",
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.85f)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "El mejor lugar para\nencontrar fotos de perros!",
            style = MaterialTheme.typography.headlineLarge.copy(color = White)
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "Disfrutá ahora de nuestra sección RAZAS para que tu búsqueda sea directa y divertida!",
            style = MaterialTheme.typography.bodyLarge.copy(
                color = Color.White.copy(alpha = 0.88f)
            )
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = onNavigateToBreeds,
            colors = ButtonDefaults.buttonColors(
                containerColor = White,
                contentColor = Orange
            )
        ) {
            Text("Ver razas", fontWeight = FontWeight.Bold)
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun PhotosCarouselSection(
    state: com.adm.perros2026.viewmodel.HomeUiState,
    onNext: () -> Unit,
    onPrev: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(White)
            .padding(vertical = 24.dp, horizontal = 16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Fotos Random",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Black,
                    fontSize = 22.sp
                )
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                CarouselArrow(
                    enabled = state.photoSlideIndex > 0 && !state.photoSliderLoading,
                    onClick = onPrev
                )
                CarouselArrow(
                    enabled = state.photoSlideIndex < PHOTO_SLIDER_PAGES - 1 && !state.photoSliderLoading,
                    loading = state.photoSliderLoading,
                    onClick = onNext
                )
            }
        }

        if (state.photoSliderError != null) {
            Text(
                text = state.photoSliderError,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(vertical = 8.dp)
            )
        }

        val pagerState = rememberPagerState(pageCount = { PHOTO_SLIDER_PAGES })
        LaunchedEffect(state.photoSlideIndex) {
            pagerState.animateScrollToPage(state.photoSlideIndex)
        }

        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp)
        ) { page ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                for (col in 0 until PHOTOS_PER_PAGE) {
                    val index = page * PHOTOS_PER_PAGE + col
                    if (index < state.photoItems.size) {
                        val photo = state.photoItems[index]
                        PhotoCard(photo = photo, modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun PhotoCard(photo: String?, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        if (photo != null) {
            AsyncImage(
                model = photo,
                contentDescription = null,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 10f),
                contentScale = ContentScale.Crop
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 10f)
                    .background(Color(0xFFECECEC)),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp,
                    color = Orange
                )
            }
        }
    }
}
