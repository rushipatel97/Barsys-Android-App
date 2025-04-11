package com.app.barsys.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.app.barsys.models.CuratedIngredientsBaseModel
import com.app.barsys.models.CuratedMixersBaseModel

@Dao
interface CuratedIngredientsMixerDao {
    @get:Query("SELECT * FROM ingredients_mixer")
    val all: List<CuratedMixersBaseModel>

    @Query("SELECT * FROM ingredients_mixer where fkRecipeDisp = :id")
    fun getAll(id: Int): List<CuratedMixersBaseModel>

    @Query("SELECT fkIngredientMixer FROM ingredients_mixer where fkRecipeDisp = :id")
    fun getAllids(id: Int): List<Int>

    @Query("SELECT id FROM ingredients_mixer WHERE name Like :name")
    fun getMixer(name: String): List<Int>

    @Query("SELECT fkRecipeDisp FROM ingredients_mixer WHERE fkIngredientMixer IN (:ids)")
    fun getRecipesids(ids: List<Int>): List<Int>

    @Query("SELECT name FROM ingredients_mixer WHERE id = :id")
    fun getIngredientName(id: Int): String

    @Query("SELECT DISTINCT fkRecipeDisp FROM ingredients_mixer WHERE fkIngredientMixer = :ids AND fkRecipeDisp != :recipeId LIMIT 2")
    fun getRecipeIds(ids: Int, recipeId: Int): List<Int>

    @Query("SELECT DISTINCT fkRecipeDisp FROM ingredients_mixer WHERE fkIngredientMixer = :ids")
    fun getRecipeIdsByMixer(ids: Int): List<Int>

    @Query("SELECT * FROM ingredients_mixer WHERE name Like :name")
    fun getMixerModel(name: String): CuratedMixersBaseModel

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insert(curatedMixersBaseModels: CuratedMixersBaseModel)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertAll(curatedMixersBaseModels: List<CuratedMixersBaseModel>)

    @Query("DELETE from ingredients_mixer")
    fun deleteAll()

    @Delete
    fun delete(curatedMixersBaseModels: CuratedIngredientsBaseModel)

    @Update
    fun update(curatedMixersBaseModels: CuratedIngredientsBaseModel)
}
