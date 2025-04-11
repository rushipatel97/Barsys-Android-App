package com.app.barsys.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.app.barsys.models.PlayListCategoryModel

@Dao
interface PlayListRecipeDao {
    @Query("SELECT * FROM playlistrecipes where fkPlayList = :playListId")
    fun getAll(playListId: Int): List<PlayListCategoryModel>

    @Query("SELECT fkRecipeDisp FROM playlistrecipes where fkPlayList = :playListId Limit 6")
    fun getAllRecipesWithLimit(playListId: Int): List<Int>

    @Query("SELECT fkRecipeDisp FROM playlistrecipes where fkPlayList = :playListId")
    fun getAllRecipes(playListId: Int): List<Int>

    @Query("SELECT fkRecipeDisp FROM playlistrecipes where fkPlayList = :playListId")
    fun getAllIds(playListId: Int): List<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insert(recipeModel: PlayListCategoryModel)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertAll(recipeModel: ArrayList<PlayListCategoryModel>)

    @Query("DELETE FROM playlistrecipes")
    fun deleteAll()

    @Query("SELECT * FROM playlistrecipes where id = :id")
    fun getFromId(id: Int): PlayListCategoryModel

    @Delete
    fun delete(recipeModel: PlayListCategoryModel)

    @Update
    fun update(recipeModel: PlayListCategoryModel)
}
