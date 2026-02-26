package com.example.cookbook

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

// --- 3. Main Activity ---
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                CookbookApp()
            }
        }
    }
}

// --- 4. Navigation Host ---
@Composable
fun CookbookApp() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "recipe_list") {
        // Route: List of Recipes
        composable("recipe_list") {
            RecipeListScreen(
                recipes = RecipeRepository.recipes,
                onRecipeClick = { recipe ->
                    navController.navigate("recipe_detail/${recipe.id}")
                },
                onAddClick = { navController.navigate("recipe_create") }
            )
        }

        // Route: Recipe Details
        composable(
            route = "recipe_detail/{recipeId}",
            arguments = listOf(navArgument("recipeId") { type = NavType.IntType })
        ) { backStackEntry ->
            val recipeId = backStackEntry.arguments?.getInt("recipeId")
            val recipe = remember(recipeId) { RecipeRepository.getRecipe(recipeId ?: 0) }

            if (recipe != null) {
                RecipeDetailScreen(
                    recipe = recipe,
                    onBackClick = { navController.popBackStack() },
                    onEditClick = { navController.navigate("recipe_edit/${recipe.id}") }
                )
            }
        }

        // Route: Create Recipe
        composable("recipe_create") {
            RecipeCreateScreen(
                onSave = { recipe ->
                    RecipeRepository.addRecipe(recipe)
                    navController.popBackStack()
                },
                onBackClick = { navController.popBackStack() }
            )
        }

        // Route: Edit Recipe
        composable(
            route = "recipe_edit/{recipeId}",
            arguments = listOf(navArgument("recipeId") { type = NavType.IntType })
        ) { backStackEntry ->
            val recipeId = backStackEntry.arguments?.getInt("recipeId")
            val recipe = remember(recipeId) { RecipeRepository.getRecipe(recipeId ?: 0) }

            if (recipe != null) {
                RecipeCreateScreen(
                    recipeToEdit = recipe,
                    onSave = { updatedRecipe ->
                        RecipeRepository.updateRecipe(updatedRecipe)
                        navController.popBackStack()
                    },
                    onBackClick = { navController.popBackStack() }
                )
            }
        }
    }
}
