package com.example.recipebox.presentation.collection

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.recipebox.domain.model.Recipe
import com.example.recipebox.domain.model.RecipeCollection
import com.example.recipebox.domain.usecase.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CollectionsUiState(
    val collections: List<RecipeCollection> = emptyList(),
    val loading: Boolean = false,
    val error: String? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class CollectionViewModel @Inject constructor(
    private val getCollections: GetCollectionsUseCase,
    private val createCollection: CreateCollectionUseCase,
    private val editCollection: EditCollectionUseCase,
    private val addToCollection: AddToCollectionUseCase,
    private val removeFromCollection: RemoveFromCollectionUseCase,
    private val getRecipesInCollection: GetRecipesInCollectionUseCase,
    private val deleteCollection: DeleteCollectionUseCase
) : ViewModel() {

    private val _ui = MutableStateFlow(CollectionsUiState(loading = true))
    val ui: StateFlow<CollectionsUiState> = _ui.asStateFlow()

    // The collection the detail screen is showing. Switching it cancels the
    // previous query, so only one Room query is ever collected at a time.
    private val selectedCollectionId = MutableStateFlow<Long?>(null)

    val recipes: StateFlow<List<Recipe>> = selectedCollectionId
        .filterNotNull()
        .flatMapLatest { id -> getRecipesInCollection(id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    init {
        viewModelScope.launch {
            getCollections()
                .catch { e -> _ui.update { it.copy(loading = false, error = e.message ?: "Could not load collections") } }
                .collect { list -> _ui.update { it.copy(collections = list, loading = false) } }
        }
    }

    fun loadRecipesForCollection(collectionId: Long) {
        selectedCollectionId.value = collectionId
    }

    fun getCollectionById(id: Long): RecipeCollection? = ui.value.collections.find { it.id == id }

    fun create(name: String, description: String = "") = viewModelScope.launch {
        createCollection(name, description).onFailure(::showError)
    }

    fun rename(collection: RecipeCollection, newName: String) = viewModelScope.launch {
        editCollection(collection.copy(name = newName)).onFailure(::showError)
    }

    // The recipe list is a Room Flow, so it updates on its own after these.
    fun addRecipe(recipeId: Long, collectionId: Long) = viewModelScope.launch {
        addToCollection(recipeId, collectionId).onFailure(::showError)
    }

    fun removeRecipe(recipeId: Long, collectionId: Long) = viewModelScope.launch {
        removeFromCollection(recipeId, collectionId).onFailure(::showError)
    }

    fun delete(collection: RecipeCollection, onDone: () -> Unit = {}) = viewModelScope.launch {
        deleteCollection(collection)
            .onSuccess { onDone() }
            .onFailure(::showError)
    }

    fun setError(error: String) = _ui.update { it.copy(error = error) }

    fun clearError() = _ui.update { it.copy(error = null) }

    private fun showError(e: Throwable) {
        _ui.update { it.copy(error = e.message ?: "Something went wrong") }
    }
}
