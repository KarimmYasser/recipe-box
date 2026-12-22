package com.example.recipebox.data.local.entity

import androidx.room.Embedded

/** A collection row plus how many recipes are saved in it, read in one query. */
data class CollectionWithCount(
    @Embedded val collection: CollectionEntity,
    val recipeCount: Int
)
