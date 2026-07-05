package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.camera.CameraScreen
import com.example.camera.CameraViewModel
import com.example.camera.CameraViewModelFactory
import com.example.data.AppDatabase
import com.example.data.FoodRepository
import com.example.editor.EditorScreen
import com.example.editor.EditorViewModel
import com.example.editor.EditorViewModelFactory
import com.example.gallery.GalleryScreen
import com.example.gallery.GalleryViewModel
import com.example.gallery.GalleryViewModelFactory
import com.example.home.HomeScreen
import com.example.recipes.RecipeScreen
import com.example.recipes.RecipeViewModel
import com.example.recipes.RecipeViewModelFactory
import com.example.restaurant.RestaurantScreen
import com.example.restaurant.RestaurantViewModel
import com.example.restaurant.RestaurantViewModelFactory
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Initialize SQLite Room Database
        val database = AppDatabase.getDatabase(applicationContext)
        val repository = FoodRepository(database.foodDao())

        // Create ViewModel instances with their respective Factories
        val cameraViewModel = ViewModelProvider(
            this, CameraViewModelFactory(repository)
        )[CameraViewModel::class.java]

        val editorViewModel = ViewModelProvider(
            this, EditorViewModelFactory(repository)
        )[EditorViewModel::class.java]

        val recipeViewModel = ViewModelProvider(
            this, RecipeViewModelFactory(repository)
        )[RecipeViewModel::class.java]

        val galleryViewModel = ViewModelProvider(
            this, GalleryViewModelFactory(repository)
        )[GalleryViewModel::class.java]

        val restaurantViewModel = ViewModelProvider(
            this, RestaurantViewModelFactory(repository)
        )[RestaurantViewModel::class.java]

        setContent {
            MyApplicationTheme {
                val navController = rememberNavController()
                
                NavHost(
                    navController = navController,
                    startDestination = "home"
                ) {
                    // Route: Home Dashboard
                    composable("home") {
                        HomeScreen(
                            hasApiKey = cameraViewModel.hasApiKey,
                            onNavigate = { route ->
                                if (route == "editor") {
                                    // Default load fallback template coffee
                                    editorViewModel.loadSourceImage(null, R.drawable.img_sample_coffee_1783225466787)
                                }
                                navController.navigate(route)
                            }
                        )
                    }

                    // Route: Interactive Camera
                    composable("camera") {
                        CameraScreen(
                            viewModel = cameraViewModel,
                            onNavigateToGallery = {
                                navController.navigate("gallery")
                            }
                        )
                    }

                    // Route: Photo Editor Workbench
                    composable(
                        route = "editor?imageUri={imageUri}",
                        arguments = listOf(
                            navArgument("imageUri") {
                                type = NavType.StringType
                                nullable = true
                                defaultValue = null
                            }
                        )
                    ) { backStackEntry ->
                        val imageUri = backStackEntry.arguments?.getString("imageUri")
                        LaunchedEffect(imageUri) {
                            if (imageUri != null) {
                                editorViewModel.loadSourceImage(imageUri, R.drawable.img_sample_pizza_1783225455729)
                            }
                        }
                        EditorScreen(
                            viewModel = editorViewModel,
                            onNavigateBack = {
                                navController.popBackStack()
                            }
                        )
                    }

                    // Route: saved photo gallery browser
                    composable("gallery") {
                        GalleryScreen(
                            viewModel = galleryViewModel,
                            onNavigateBack = {
                                navController.popBackStack()
                            },
                            onNavigateToEditor = { uri ->
                                navController.navigate("editor?imageUri=$uri")
                            }
                        )
                    }

                    // Route: AI recipe creator & active timer
                    composable("recipes") {
                        RecipeScreen(
                            viewModel = recipeViewModel,
                            onNavigateBack = {
                                navController.popBackStack()
                            }
                        )
                    }

                    // Route: Restaurant brand menu flyer builder
                    composable("restaurant") {
                        RestaurantScreen(
                            viewModel = restaurantViewModel,
                            onNavigateBack = {
                                navController.popBackStack()
                            }
                        )
                    }
                }
            }
        }
    }
}
