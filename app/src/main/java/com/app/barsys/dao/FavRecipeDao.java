package com.app.barsys.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;


import com.app.barsys.database.UserFavoritesModel;

import java.util.ArrayList;
import java.util.List;

@Dao
public interface FavRecipeDao {

    @Query("SELECT * FROM user_fav_receipe")
    List<UserFavoritesModel> getAll();

    @Query("SELECT * FROM user_fav_receipe where fkCuratedRecipeDisp = :id LIMIT 1")
    UserFavoritesModel getById(int id);

    @Query("SELECT * FROM user_fav_receipe where fkCustomRecipeDisp = :id LIMIT 1")
    UserFavoritesModel getByIdCustom(int id);

    @Query("DELETE FROM user_fav_receipe where fkCuratedRecipeDisp = :id")
    void delete(int id);

    @Query("DELETE FROM user_fav_receipe where fkCustomRecipeDisp = :id")
    void deleteCustom(int id);

    @Update
    void update(UserFavoritesModel recipeModel);

    @Query("DELETE FROM user_fav_receipe")
    void deleteAll();

    @Query("SELECT id FROM user_fav_receipe ORDER BY id DESC LIMIT 1")
    int getId();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(ArrayList<UserFavoritesModel> ingredients);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(UserFavoritesModel ingredients);
}
