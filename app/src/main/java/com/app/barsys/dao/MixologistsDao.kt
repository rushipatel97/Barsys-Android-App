package com.app.barsys.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.app.barsys.models.MixologistModel
import com.app.barsys.models.RecipeModel

@Dao
interface MixologistsDao {
    @get:Query("SELECT * FROM mixologists")
    val all: List<MixologistModel>

    @Query("SELECT * FROM mixologists where id != :id")
    fun getAll(id: Int): List<MixologistModel>

    @get:Query("SELECT * FROM mixologists LIMIT 6")
    val allLimit5: List<MixologistModel>

    @Query("SELECT * FROM mixologists where id = :id")
    fun getFromId(id: Int): MixologistModel

    @Query("SELECT * FROM mixologists where username = :name")
    fun getFromName(name: String): MixologistModel

    @Query("SELECT * FROM mixologists where slug = :slug")
    fun getFromSlug(slug: String): MixologistModel

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insert(ingredients: MixologistModel)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertAll(ingredients: ArrayList<MixologistModel>)

    @Query("DELETE FROM mixologists")
    fun deleteAll()

    @Delete
    fun delete(ingredients: MixologistModel)

    @Update
    fun update(ingredients: MixologistModel)
}
