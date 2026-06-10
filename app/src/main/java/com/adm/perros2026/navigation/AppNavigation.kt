package com.adm.perros2026.navigation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.adm.perros2026.DogApplication
import com.adm.perros2026.ui.screens.AboutScreen
import com.adm.perros2026.ui.screens.BreedsScreen
import com.adm.perros2026.ui.screens.FavoritesScreen
import com.adm.perros2026.ui.screens.HomeScreen
import com.adm.perros2026.ui.screens.PhotosScreen
import com.adm.perros2026.viewmodel.FavoritesViewModel
import com.adm.perros2026.viewmodel.FavoritesViewModelFactory
import java.net.URLDecoder

sealed class Screen(val route: String, val label: String, val icon: ImageVector) {
    data object Home : Screen("home", "Home", Icons.Default.Home)
    data object Photos : Screen("fotos", "Fotos", Icons.Default.PhotoLibrary)
    data object Breeds : Screen("razas", "Razas", Icons.Default.Pets)
    data object Favorites : Screen("favoritos", "Favoritos", Icons.Default.Favorite)
    data object About : Screen("aboutus", "About", Icons.Default.Info)
}

private val screens = listOf(
    Screen.Home,
    Screen.Photos,
    Screen.Breeds,
    Screen.Favorites,
    Screen.About
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    val context = androidx.compose.ui.platform.LocalContext.current
    val repository = (context.applicationContext as DogApplication).repository
    val favoritesViewModel: FavoritesViewModel = viewModel(
        factory = FavoritesViewModelFactory(repository)
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("BuscaPerros") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        },
        bottomBar = {
            NavigationBar {
                screens.forEach { screen ->
                    val selected = currentDestination?.hierarchy?.any {
                        it.route == screen.route
                    } == true

                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            navController.navigate(screen.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(screen.icon, contentDescription = screen.label) },
                        label = { Text(screen.label) }
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding)) {
            NavHost(
                navController = navController,
                startDestination = Screen.Home.route,
                modifier = Modifier.fillMaxSize()
            ) {
                composable(Screen.Home.route) {
                    HomeScreen(
                        onNavigateToPhotos = {
                            navController.navigate(Screen.Photos.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        onNavigateToBreeds = {
                            navController.navigate(Screen.Breeds.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        onNavigateToBreedDetail = { breedValue ->
                            navController.navigate("${Screen.Breeds.route}?breed=$breedValue") {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
                composable(Screen.Photos.route) { PhotosScreen() }
                composable(Screen.Favorites.route) {
                    FavoritesScreen(viewModel = favoritesViewModel)
                }
                composable(
                    route = "${Screen.Breeds.route}?breed={breed}",
                    arguments = listOf(
                        navArgument("breed") {
                            type = NavType.StringType
                            defaultValue = ""
                        }
                    )
                ) { backStackEntry ->
                    val breed = backStackEntry.arguments?.getString("breed") ?: ""
                    val decodedBreed = URLDecoder.decode(breed, "UTF-8")
                    BreedsScreen(initialBreed = decodedBreed)
                }
                composable(Screen.About.route) { AboutScreen() }
            }
        }
    }
}
