package com.app.barsys.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.app.barsys.models.CuratedIngredientsGarnishModel

@Dao
interface CuratedIngredientsGarnishDao {
    @get:Query("SELECT * FROM ingredients_garnish")
    val all: List<CuratedIngredientsGarnishModel>

    @Query("SELECT * FROM ingredients_garnish where fkRecipeDisp = :recipeId")
    fun getAll(recipeId: Int): List<CuratedIngredientsGarnishModel>

    @Query("SELECT * FROM ingredients_garnish where fkRecipeDisp = :recipeId AND isRequiredExtra = 1")
    fun getAllRequired(recipeId: Int): List<CuratedIngredientsGarnishModel>

    @Query("SELECT * FROM ingredients_garnish where fkRecipeDisp = :recipeId AND isRequiredExtra != 1")
    fun getAllNotRequired(recipeId: Int): List<CuratedIngredientsGarnishModel>

    @Query("SELECT * FROM ingredients_garnish where fkRecipeDisp = :recipeId")
    fun getAllGarnish(recipeId: Int): List<CuratedIngredientsGarnishModel>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insert(curatedIngredientsGarnishModel: CuratedIngredientsGarnishModel)

    @Query("SELECT * FROM ingredients_garnish where fkRecipeDisp = :id")
    fun getAllById(id: Int): List<CuratedIngredientsGarnishModel>

    @Query("SELECT garnishQuantValue FROM ingredients_garnish where fkRecipeDisp = :id AND fkIngredientGarnish = :garnishId")
    fun getQuantValue(id: Int, garnishId: Int): Double

    @Query("SELECT garnishQuantMetric FROM ingredients_garnish where fkRecipeDisp = :id AND fkIngredientGarnish = :garnishId")
    fun garnishQuantMetric(id: Int, garnishId: Int): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertAll(curatedIngredientsGarnishModel: List<CuratedIngredientsGarnishModel>)

    @Query("DELETE from ingredients_garnish")
    fun deleteAll()

    @Delete
    fun delete(curatedIngredientsGarnishModel: CuratedIngredientsGarnishModel)

    @Update
    fun update(curatedIngredientsGarnishModel: CuratedIngredientsGarnishModel)
}
