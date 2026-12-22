package com.example.recipebox.data.local.dao

import androidx.room.*
import com.example.recipebox.data.local.entity.CollectionEntity
import com.example.recipebox.data.local.entity.CollectionWithCount
import com.example.recipebox.data.local.entity.RecipeCollectionCrossRef
import com.example.recipebox.data.local.entity.RecipeEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CollectionDao {
    
    @Query("SELECT * FROM collections ORDER BY createdAt DESC")
    fun getAllCollections(): Flow<List<CollectionEntity>>

    // Room re-runs this whenever either table changes, so counts stay current
    // after a recipe is saved or removed.
    @Query(
        """
        SELECT c.*, COUNT(x.recipeId) AS recipeCount
        FROM collections c
        LEFT JOIN recipe_collection_cross_ref x ON x.collectionId = c.id
        GROUP BY c.id
        ORDER BY c.createdAt DESC
        """
    )
    fun getAllCollectionsWithCount(): Flow<List<CollectionWithCount>>

    @Query("SELECT COUNT(*) FROM collections WHERE LOWER(name) = LOWER(:name) AND id != :excludeId")
    suspend fun countWithName(name: String, excludeId: Long): Int
    
    @Query("SELECT * FROM collections WHERE id = :collectionId")
    suspend fun getCollectionById(collectionId: Long): CollectionEntity?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCollection(collection: CollectionEntity): Long
    
    @Update
    suspend fun updateCollection(collection: CollectionEntity)
    
    @Delete
    suspend fun deleteCollection(collection: CollectionEntity)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addRecipeToCollection(crossRef: RecipeCollectionCrossRef)
    
    @Delete
    suspend fun removeRecipeFromCollection(crossRef: RecipeCollectionCrossRef)
    
    @Query("SELECT * FROM recipe_collection_cross_ref WHERE collectionId = :collectionId")
    suspend fun getRecipesInCollection(collectionId: Long): List<RecipeCollectionCrossRef>
    @Query("""
    SELECT * FROM recipes 
    WHERE id IN (
        SELECT recipeId FROM recipe_collection_cross_ref WHERE collectionId = :collectionId
    )
""")
    fun getRecipesForCollection(collectionId: Long): Flow<List<RecipeEntity>>
}