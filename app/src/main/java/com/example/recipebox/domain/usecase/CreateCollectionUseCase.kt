package com.example.recipebox.domain.usecase

import com.example.recipebox.domain.model.RecipeCollection
import com.example.recipebox.domain.repository.CollectionRepository
import javax.inject.Inject

class CreateCollectionUseCase @Inject constructor(
    private val repo: CollectionRepository
) {
    suspend operator fun invoke(name: String, description: String = ""): Result<Long> = runCatching {
        val cleanName = name.trim()
        require(cleanName.isNotEmpty()) { "Collection name cannot be empty" }
        require(cleanName.length <= MAX_NAME_LENGTH) { "Keep the name under $MAX_NAME_LENGTH characters" }
        require(!repo.isNameTaken(cleanName)) { "You already have a collection called \"$cleanName\"" }
        repo.insertCollection(
            RecipeCollection(
                name = cleanName,
                description = description.trim()
            )
        )
    }

    companion object {
        const val MAX_NAME_LENGTH = 40
    }
}
