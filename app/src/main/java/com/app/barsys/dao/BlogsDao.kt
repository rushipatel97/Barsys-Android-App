package com.app.barsys.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.app.barsys.models.BlogsModel

@Dao
interface BlogsDao {
    @get:Query("SELECT * FROM blogs")
    val all: List<BlogsModel>

    @Query("SELECT * FROM blogs WHERE id==:id")
    operator fun get(id: Int): BlogsModel

    @Query("SELECT id FROM blogs WHERE slug==:slug")
    fun getBySlug(slug: String): Int

    @get:Query("SELECT * FROM blogs Order by id DESC LIMIT 3")
    val allLimit: List<BlogsModel>

    @get:Query("SELECT * FROM blogs Order by id DESC")
    val allDesc: List<BlogsModel>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insert(ingredients: BlogsModel)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertAll(ingredients: ArrayList<BlogsModel>)

    @Query("DELETE FROM blogs")
    fun deleteAll()

    @Delete
    fun delete(ingredients: BlogsModel)

    @Update
    fun update(ingredients: BlogsModel)
}
