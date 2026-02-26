package com.example.cookbook

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.text.DecimalFormat
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipeDetailScreen(recipe: Recipe, onBackClick: () -> Unit, onEditClick: () -> Unit) {
    var scale by remember { mutableStateOf(1.0f) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(recipe.title) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onEditClick) {
                        Icon(imageVector = Icons.Default.Edit, contentDescription = "Edit Recipe")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            if (recipe.tags.isNotEmpty()) {
                Text(
                    text = "Tags: ${recipe.tags.joinToString(", ")}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.secondary
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
            Text(
                text = "Scale: ${((scale * 10).roundToInt() / 10.0)}x",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Slider(
                value = scale,
                onValueChange = { scale = it },
                valueRange = 0.5f..4f,
                steps = 6
            )
            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Ingredients",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(8.dp))
            recipe.ingredients.forEach { ingredient ->
                Text(text = "• ${scaleIngredient(ingredient, scale)}", style = MaterialTheme.typography.bodyLarge)
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Instructions",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = recipe.instructions, style = MaterialTheme.typography.bodyLarge)
        }
    }
}

// --- Unit Conversion ---

private val unitConversions = mapOf(
    "tsp" to (3f to "tbsp"),
    "tbsp" to (16f to "cup"),
    "cup" to (2f to "pint"),
    "pint" to (2f to "quart"),
    "quart" to (4f to "gallon")
)

private val unitSynonyms = mapOf(
    "teaspoon" to "tsp",
    "teaspoons" to "tsp",
    "tablespoon" to "tbsp",
    "tablespoons" to "tbsp",
    "cups" to "cup",
    "pints" to "pint",
    "quarts" to "quart",
    "gallons" to "gallon"
)

private val unitDisplayNames = mapOf(
    "tsp" to ("teaspoon" to "teaspoons"),
    "tbsp" to ("tablespoon" to "tablespoons"),
    "cup" to ("cup" to "cups"),
    "pint" to ("pint" to "pints"),
    "quart" to ("quart" to "quarts"),
    "gallon" to ("gallon" to "gallons")
)

private fun scaleIngredient(ingredient: String, scale: Float): String {
    val parts = ingredient.split(" ", limit = 3)
    val amount = parts.firstOrNull()?.toFloatOrNull()

    if (amount == null || parts.size < 2) {
        return ingredient
    }

    var currentAmount = amount * scale
    val unitPart = parts[1]
    val restOfIngredient = if (parts.size > 2) parts[2] else ""

    var currentUnit = unitSynonyms.getOrDefault(unitPart.lowercase(), unitPart.lowercase())

    while (unitConversions.containsKey(currentUnit)) {
        val (factor, nextUnit) = unitConversions[currentUnit]!!
        if (currentAmount >= factor) {
            currentAmount /= factor
            currentUnit = nextUnit
        } else {
            break
        }
    }

    val formatter = DecimalFormat("0.##")
    val formattedAmount = formatter.format(currentAmount)

    val displayNames = unitDisplayNames[currentUnit]
    val finalUnit = if (displayNames != null) {
        if (formattedAmount == "1") displayNames.first else displayNames.second
    } else {
        if (formattedAmount == "1") currentUnit else currentUnit + "s"
    }

    return "$formattedAmount $finalUnit $restOfIngredient".trim()
}