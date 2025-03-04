package com.app.barsys.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.app.barsys.models.IngredientCountModel

@Dao
interface IngredientCountDao {
    @Query("SELECT * FROM ingredientCountModel")
    fun getAll(): List<IngredientCountModel>

    @Query("SELECT * FROM ingredientCountModel WHERE fkIngredientBase == :id")
    fun getBase(id: Int): IngredientCountModel

    @Query("SELECT * FROM ingredientCountModel WHERE fkIngredientMixer == :id")
    fun getMixer(id: Int): IngredientCountModel

    @Query("SELECT * FROM ingredientCountModel WHERE fkIngredientGarnish == :id")
    fun getGarnish(id: Int): IngredientCountModel

    @Query("SELECT * FROM ingredientCountModel ORDER BY id DESC LIMIT 3")
    fun getAllLimit(): List<IngredientCountModel>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insert(ingredientCount: IngredientCountModel)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertAll(ingredientCount: List<IngredientCountModel>)

    @Query("DELETE FROM ingredientCountModel")
    fun deleteAll()

    @Delete
    fun delete(ingredientCount: IngredientCountModel)

    @Update
    fun update(ingredientCount: IngredientCountModel)
}
