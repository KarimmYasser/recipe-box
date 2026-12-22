package com.example.recipebox.domain.usecase

import com.example.recipebox.domain.model.RecipeCollection
import com.example.recipebox.domain.repository.CollectionRepository
import javax.inject.Inject

class EditCollectionUseCase @Inject constructor(
    private val repo: CollectionRepository
) {
    suspend operator fun invoke(collection: RecipeCollection): Result<Unit> = runCatching {
        val cleanName = collection.name.trim()
        require(cleanName.isNotEmpty()) { "Collection name cannot be empty" }
        require(cleanName.length <= CreateCollectionUseCase.MAX_NAME_LENGTH) {
            "Keep the name under ${CreateCollectionUseCase.MAX_NAME_LENGTH} characters"
        }
        // Renaming to its own name (or a different casing of it) is fine.
        require(!repo.isNameTaken(cleanName, excludeId = collection.id)) {
            "You already have a collection called \"$cleanName\""
        }
        repo.updateCollection(collection.copy(name = cleanName, updatedAt = System.currentTimeMillis()))
    }
}
