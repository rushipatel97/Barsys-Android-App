package com.app.barsys.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;


import com.app.barsys.database.UserPlayListRecipes;

import java.util.ArrayList;
import java.util.List;

@Dao
public interface UserPlaylistRecipeDao {
    @Query("SELECT fkRecipeDisp FROM user_playlist_recipes where fkPlayList = :playListId")
    List<Integer> getAllRecipes(int playListId);

    @Query("SELECT * FROM user_playlist_recipes where fkPlayList = :playListId")
    List<UserPlayListRecipes> getAll(int playListId);

    @Query("SELECT fkRecipeDisp FROM user_playlist_recipes where fkPlayList = :playListId AND fkUserId = :userId")
    List<Integer> getAllIds(int playListId, int userId);

    @Query("SELECT fkCustomRecipeDisp FROM user_playlist_recipes where fkPlayList = :playListId AND fkUserId = :userId")
    List<Integer> getAllCustomIds(int playListId, int userId);

    @Query("SELECT id FROM user_playlist_recipes where fkRecipeDisp = :fkRecipeDisp AND fkUserId = :userId")
    int getId(int fkRecipeDisp, int userId);

    @Query("SELECT id FROM user_playlist_recipes where fkCustomRecipeDisp = :fkRecipeDisp AND fkUserId = :userId")
    int getCustomId(int fkRecipeDisp, int userId);

    @Query("SELECT * FROM user_playlist_recipes")
    List<UserPlayListRecipes> getAll();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(UserPlayListRecipes recipeModel);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(ArrayList<UserPlayListRecipes> playListsTable);

    @Query("DELETE FROM user_playlist_recipes")
    void deleteAll();

    @Query("DELETE FROM user_playlist_recipes where fkRecipeDisp = :id AND fkUserId = :userId")
    void delete(int id, int userId);

    @Query("DELETE FROM user_playlist_recipes where fkCustomRecipeDisp = :id AND fkUserId = :userId")
    void deleteCustom(int id, int userId);

    @Delete
    void delete(UserPlayListRecipes playListsTable);

    @Update
    void update(UserPlayListRecipes playListsTable);
}
