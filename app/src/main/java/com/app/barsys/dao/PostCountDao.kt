package com.app.barsys.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.app.barsys.models.PostCountModel

@Dao
interface PostCountDao {
    @Query("SELECT * FROM postCountModel")
    fun getAll(): List<PostCountModel>

    @Query("SELECT * FROM postCountModel ORDER BY id DESC LIMIT 3")
    fun getAllLimit(): List<PostCountModel>

    @Query("SELECT * FROM postCountModel WHERE fk_post_id = :id AND post_type = :type")
    fun getPost(id: Int, type: Int): PostCountModel?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insert(postCountModel: PostCountModel)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertAll(postCountModels: List<PostCountModel>)

    @Query("DELETE FROM postCountModel")
    fun deleteAll()

    @Delete
    fun delete(postCountModel: PostCountModel)

    @Update
    fun update(postCountModel: PostCountModel)
}
