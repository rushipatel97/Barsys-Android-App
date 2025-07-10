package com.app.barsys.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.app.barsys.models.RecipeCountModel

@Dao
interface RecipeCountDao {
    @Query("SELECT * FROM recipeCountModel")
    fun getAll(): List<RecipeCountModel>

    @Query("SELECT * FROM recipeCountModel WHERE fkRecipeDisp == :id")
    fun get(id: Int): RecipeCountModel

    @Query("SELECT * FROM recipeCountModel WHERE fkCustomRecipeDisp == :id")
    fun getCustom(id: Int): RecipeCountModel

    @Query("SELECT * FROM recipeCountModel ORDER BY id DESC LIMIT 3")
    fun getAllLimit(): List<RecipeCountModel>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insert(recipeCount: RecipeCountModel)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertAll(recipeCount: List<RecipeCountModel>)

    @Query("DELETE FROM recipeCountModel")
    fun deleteAll()

    @Delete
    fun delete(recipeCount: RecipeCountModel)

    @Query("DELETE FROM recipeCountModel WHERE fkRecipeDisp == :id")
    fun deleteForId(id: Int)

    @Update
    fun update(recipeCount: RecipeCountModel)
}
