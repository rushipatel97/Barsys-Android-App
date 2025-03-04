package com.app.barsys.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.app.barsys.models.ExploreVideoModel

@Dao
interface ExploreVideosDao {
    @get:Query("SELECT * FROM explore_video WHERE type IS NOT NULL AND type != ''")
    val getAll: List<ExploreVideoModel>

    @get:Query("SELECT * FROM explore_video LIMIT 6")
    val getAllLimit: List<ExploreVideoModel>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insert(ingredients: ExploreVideoModel)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertAll(ingredients: ArrayList<ExploreVideoModel>)

    @Query("DELETE FROM explore_video WHERE type IS NOT NULL AND type != ''")
    fun deleteAll()

    @Delete
    fun delete(ingredients: ExploreVideoModel)

    @Update
    fun update(ingredients: ExploreVideoModel)
}
