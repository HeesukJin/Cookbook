package com.example.cookbook

data class Recipe(
    val id: Int,
    val title: String,
    val tags: List<String>,
    val ingredients: List<String>,
    val instructions: String
)