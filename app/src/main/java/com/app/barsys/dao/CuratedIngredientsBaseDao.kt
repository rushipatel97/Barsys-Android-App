package com.app.barsys.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.app.barsys.models.CuratedIngredientsBaseModel

@Dao
interface CuratedIngredientsBaseDao {
    @get:Query("SELECT * FROM ingredients_base")
    val all: List<CuratedIngredientsBaseModel>

    @Query("SELECT * FROM ingredients_base where fkRecipeDisp = :id")
    fun getAll(id: Int): List<CuratedIngredientsBaseModel>

    @Query("SELECT fkIngredientBase FROM ingredients_base where fkRecipeDisp = :id")
    fun getAllids(id: Int): List<Int>

    @Query("SELECT id FROM ingredients_base WHERE name Like :name")
    fun getIngredient(name: String): List<Int>

    @Query("SELECT * FROM ingredients_base WHERE name Like :name")
    fun getIngredientModel(name: String): CuratedIngredientsBaseModel

    @Query("SELECT name FROM ingredients_base WHERE id = :id")
    fun getIngredientName(id: Int): String

    @Query("SELECT DISTINCT fkRecipeDisp FROM ingredients_base WHERE fkIngredientBase = :ids AND fkRecipeDisp != :recipeId LIMIT 2")
    fun getRecipeIds(ids: Int, recipeId: Int): List<Int>

    @Query("SELECT DISTINCT fkRecipeDisp FROM ingredients_base WHERE fkIngredientBase = :ids")
    fun getRecipeIds(ids: Int): List<Int>

    @Query("SELECT fkRecipeDisp FROM ingredients_base WHERE fkIngredientBase IN (:ids)")
    fun getRecipesids(ids: List<Int>): List<Int>

    @Query("SELECT fkRecipeDisp FROM ingredients_base WHERE fkIngredientBase IN (:ids) AND fkRecipeDisp != :id")
    fun getRecipesids(ids: List<Int>, id: Int): List<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insert(curatedIngredientsBaseModel: CuratedIngredientsBaseModel)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertAll(curatedIngredientsBaseModel: List<CuratedIngredientsBaseModel>)

    @Query("DELETE from ingredients_base")
    fun deleteAll()

    @Delete
    fun delete(curatedIngredientsBaseModel: CuratedIngredientsBaseModel)

    @Update
    fun update(curatedIngredientsBaseModel: CuratedIngredientsBaseModel)
}
