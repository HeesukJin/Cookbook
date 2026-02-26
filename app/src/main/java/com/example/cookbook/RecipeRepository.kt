package com.example.cookbook

import androidx.compose.runtime.mutableStateListOf

object RecipeRepository {
    val recipes = mutableStateListOf(
        Recipe(
            1,
            "Classic Pancakes",
            listOf("Breakfast", "American"),
            listOf("2 cups Flour", "2 Eggs", "1.5 cups Milk", "2 tsp Baking Powder"),
            "1. Mix dry ingredients.\n2. Mix wet ingredients.\n3. Combine.\n4. Cook on griddle."
        ),
        Recipe(
            2,
            "Spaghetti Aglio e Olio",
            listOf("Dinner", "Italian", "Pasta"),
            listOf("Spaghetti", "4 cloves Garlic", "Olive Oil", "Red Pepper Flakes", "Parsley"),
            "1. Boil pasta.\n2. Sauté garlic in oil.\n3. Toss pasta in oil.\n4. Garnish with parsley."
        ),
        Recipe(
            3,
            "Guacamole",
            listOf("Dip", "Mexican", "Snack"),
            listOf("3 Avocados", "1 Lime", "1 tsp Salt", "Onion", "Cilantro"),
            "1. Mash avocados.\n2. Add lime juice and salt.\n3. Mix in chopped onion and cilantro."
        )
    )

    fun getRecipe(id: Int): Recipe? = recipes.find { it.id == id }

    fun addRecipe(recipe: Recipe) {
        recipes.add(recipe)
    }

    fun updateRecipe(updatedRecipe: Recipe) {
        val index = recipes.indexOfFirst { it.id == updatedRecipe.id }
        if (index != -1) {
            recipes[index] = updatedRecipe
        }
    }
}