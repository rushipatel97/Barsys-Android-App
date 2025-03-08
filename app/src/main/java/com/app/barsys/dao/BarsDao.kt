package com.app.barsys.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.app.barsys.models.BarsModel

@Dao
interface BarsDao {
    @get:Query("SELECT * FROM bars")
    val all: List<BarsModel>

    @Query("SELECT * FROM bars where id != :id")
    fun getAll(id: Int): List<BarsModel>

    @Query("SELECT * FROM bars where slug == :name")
    fun getByName(name: String): BarsModel

    @get:Query("SELECT * FROM bars LIMIT 6")
    val allLimit5: List<BarsModel>

    @Query("SELECT * FROM bars where id = :id")
    fun getFromId(id: Int): BarsModel

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insert(ingredients: BarsModel)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertAll(ingredients: ArrayList<BarsModel>)

    @Query("DELETE FROM bars")
    fun deleteAll()

    @Delete
    fun delete(ingredients: BarsModel)

    @Update
    fun update(ingredients: BarsModel)
}
