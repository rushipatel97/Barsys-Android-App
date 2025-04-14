package com.app.barsys.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.app.barsys.database.FrequentlyUsedIngredientsModel

@Dao
public interface FrequentlyUsedIngredientsDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertIngredients(ingredient: FrequentlyUsedIngredientsModel)

    @Query("SELECT * FROM frequently_used_ingredients WHERE name = :name LIMIT 1")
    fun getIngredientByName(name: String): FrequentlyUsedIngredientsModel?

    @Query("DELETE FROM frequently_used_ingredients WHERE name = :name")
    fun deleteIngredientByName(name: String): Int

    @Query("SELECT * FROM frequently_used_ingredients")
    fun getAllIngredients(): List<FrequentlyUsedIngredientsModel>
}