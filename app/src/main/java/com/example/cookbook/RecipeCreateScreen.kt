package com.example.cookbook

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

private data class IngredientInputState(
    val amount: String = "",
    val unit: String = "",
    val name: String = ""
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipeCreateScreen(recipeToEdit: Recipe? = null, onSave: (Recipe) -> Unit, onBackClick: () -> Unit) {
    var title by remember { mutableStateOf(recipeToEdit?.title ?: "") }
    var tags by remember { mutableStateOf(recipeToEdit?.tags?.joinToString(", ") ?: "") }

    val ingredients = remember {
        val initialList = recipeToEdit?.ingredients?.map { raw ->
            val parts = raw.split(" ", limit = 3)
            val amountVal = parts.firstOrNull()?.toFloatOrNull()
            if (amountVal != null) {
                IngredientInputState(
                    amount = parts[0],
                    unit = if (parts.size > 1) parts[1] else "",
                    name = if (parts.size > 2) parts[2] else ""
                )
            } else {
                IngredientInputState(name = raw)
            }
        } ?: listOf(IngredientInputState())
        mutableStateListOf(*initialList.toTypedArray())
    }

    var instructions by remember { mutableStateOf(recipeToEdit?.instructions ?: "") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (recipeToEdit != null) "Edit Recipe" else "Add New Recipe") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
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
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Title") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = tags,
                onValueChange = { tags = it },
                label = { Text("Tags (comma separated)") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text("Ingredients", style = MaterialTheme.typography.titleMedium)
            ingredients.forEachIndexed { index, ingredient ->
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 4.dp)) {
                    OutlinedTextField(
                        value = ingredient.amount,
                        onValueChange = { ingredients[index] = ingredient.copy(amount = it) },
                        label = { Text("Amount") },
                        modifier = Modifier.weight(1f),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    OutlinedTextField(
                        value = ingredient.unit,
                        onValueChange = { ingredients[index] = ingredient.copy(unit = it) },
                        label = { Text("Unit") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    OutlinedTextField(
                        value = ingredient.name,
                        onValueChange = { ingredients[index] = ingredient.copy(name = it) },
                        label = { Text("Name") },
                        modifier = Modifier.weight(2f),
                        singleLine = true
                    )
                    IconButton(onClick = { ingredients.removeAt(index) }) {
                        Icon(imageVector = Icons.Default.Delete, contentDescription = "Remove Ingredient")
                    }
                }
            }
            OutlinedButton(onClick = { ingredients.add(IngredientInputState()) }, modifier = Modifier.fillMaxWidth()) {
                Text("Add Ingredient")
            }
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = instructions,
                onValueChange = { instructions = it },
                label = { Text("Instructions") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 5
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = {
                    val newId = recipeToEdit?.id ?: ((RecipeRepository.recipes.maxOfOrNull { it.id } ?: 0) + 1)
                    val newRecipe = Recipe(
                        id = newId,
                        title = title,
                        tags = tags.split(",").map { it.trim() }.filter { it.isNotEmpty() },
                        ingredients = ingredients.map {
                            listOf(it.amount, it.unit, it.name)
                                .filter { part -> part.isNotBlank() }
                                .joinToString(" ")
                        }.filter { it.isNotBlank() },
                        instructions = instructions
                    )
                    onSave(newRecipe)
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Save Recipe")
            }
        }
    }
}