package com.example.recipebox.domain.model

data class RecipeCollection(
    val id: Long = 0,
    val name: String,
    val description: String = "",
    val image: String = "all",
    val recipeCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
