package com.example.recipebox.collection

import com.example.recipebox.domain.model.Recipe
import com.example.recipebox.domain.model.RecipeCollection
import com.example.recipebox.domain.repository.CollectionRepository
import com.example.recipebox.domain.usecase.AddToCollectionUseCase
import com.example.recipebox.domain.usecase.CreateCollectionUseCase
import com.example.recipebox.domain.usecase.DeleteCollectionUseCase
import com.example.recipebox.domain.usecase.EditCollectionUseCase
import com.example.recipebox.domain.usecase.RemoveFromCollectionUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/** In-memory stand-in for the Room-backed repository. */
private class FakeCollectionRepository : CollectionRepository {
    val collections = mutableMapOf<Long, RecipeCollection>()
    val saved = mutableSetOf<Pair<Long, Long>>() // recipeId to collectionId
    private var nextId = 1L

    override fun getAllCollections(): Flow<List<RecipeCollection>> =
        MutableStateFlow(collections.values.map { c -> c.copy(recipeCount = saved.count { it.second == c.id }) })

    override suspend fun getCollectionById(id: Long) = collections[id]

    override suspend fun insertCollection(collection: RecipeCollection): Long {
        val id = nextId++
        collections[id] = collection.copy(id = id)
        return id
    }

    override suspend fun updateCollection(collection: RecipeCollection) {
        collections[collection.id] = collection
    }

    override suspend fun deleteCollection(collection: RecipeCollection) {
        collections.remove(collection.id)
        saved.removeAll { it.second == collection.id } // same as the CASCADE foreign key
    }

    override suspend fun addRecipeToCollection(recipeId: Long, collectionId: Long) {
        saved += recipeId to collectionId
    }

    override suspend fun removeRecipeFromCollection(recipeId: Long, collectionId: Long) {
        saved -= recipeId to collectionId
    }

    override fun getRecipesInCollection(collectionId: Long): Flow<List<Recipe>> = flowOf(emptyList())

    override suspend fun isNameTaken(name: String, excludeId: Long) =
        collections.values.any { it.id != excludeId && it.name.equals(name.trim(), ignoreCase = true) }
}

class CollectionUseCasesTest {

    private lateinit var repo: FakeCollectionRepository
    private lateinit var create: CreateCollectionUseCase
    private lateinit var edit: EditCollectionUseCase

    @Before
    fun setUp() {
        repo = FakeCollectionRepository()
        create = CreateCollectionUseCase(repo)
        edit = EditCollectionUseCase(repo)
    }

    @Test
    fun `create trims the name and saves the collection`() = runBlocking {
        val id = create("  Weeknight dinners  ").getOrThrow()
        assertEquals("Weeknight dinners", repo.collections[id]?.name)
    }

    @Test
    fun `create rejects a blank name`() = runBlocking {
        val result = create("   ")
        assertTrue(result.isFailure)
        assertTrue(repo.collections.isEmpty())
    }

    @Test
    fun `create rejects a name that is too long`() = runBlocking {
        val result = create("x".repeat(CreateCollectionUseCase.MAX_NAME_LENGTH + 1))
        assertTrue(result.isFailure)
    }

    @Test
    fun `create rejects a duplicate name regardless of case`() = runBlocking {
        create("Desserts").getOrThrow()
        val result = create("desserts")
        assertTrue(result.isFailure)
        assertEquals(1, repo.collections.size)
    }

    @Test
    fun `rename to another collection's name fails`() = runBlocking {
        create("Soup").getOrThrow()
        val pastaId = create("Pasta").getOrThrow()
        val result = edit(repo.collections.getValue(pastaId).copy(name = "soup"))
        assertTrue(result.isFailure)
        assertEquals("Pasta", repo.collections[pastaId]?.name)
    }

    @Test
    fun `rename to a new casing of its own name is allowed`() = runBlocking {
        val id = create("pizza").getOrThrow()
        edit(repo.collections.getValue(id).copy(name = "Pizza")).getOrThrow()
        assertEquals("Pizza", repo.collections[id]?.name)
    }

    @Test
    fun `saving the same recipe twice keeps one entry`() = runBlocking {
        val id = create("Breakfast").getOrThrow()
        val add = AddToCollectionUseCase(repo)
        add(recipeId = 7, collectionId = id)
        add(recipeId = 7, collectionId = id)
        assertEquals(1, repo.saved.size)
    }

    @Test
    fun `removing a recipe and deleting a collection clean up saved recipes`() = runBlocking {
        val id = create("Cake").getOrThrow()
        val add = AddToCollectionUseCase(repo)
        add(1, id)
        add(2, id)
        RemoveFromCollectionUseCase(repo)(1, id)
        assertEquals(setOf(2L to id), repo.saved)

        DeleteCollectionUseCase(repo)(repo.collections.getValue(id))
        assertTrue(repo.saved.isEmpty())
    }
}
