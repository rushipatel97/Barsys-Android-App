package com.app.barsys.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;


import com.app.barsys.models.UserRecipeModel;

import java.util.ArrayList;
import java.util.List;

@Dao
public interface UserRecipeDao {
    /*@Query("SELECT * FROM user_receipe WHERE fkUserId = :userId ORDER BY name ASC")
    List<UserRecipeModel> getAll(int userId);*/

    @Query("SELECT * FROM user_receipe WHERE fkUserId = :userId")
    List<UserRecipeModel> getAll(int userId);

    @Query("SELECT * FROM user_receipe WHERE id = :id")
    UserRecipeModel getById(int id);

    @Query("SELECT * FROM user_receipe where id IN (:ids)")
    List<UserRecipeModel> getAllById(List<Integer> ids);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(UserRecipeModel userRecipeModel);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(ArrayList<UserRecipeModel> userRecipeModel);

    @Query("DELETE FROM user_receipe")
    void deleteAll();

    @Delete
    void delete(UserRecipeModel userRecipeModel);

    @Query("DELETE FROM user_receipe where fkUserId = :fk_user_id")
    void deleteByUser(int fk_user_id);

    @Query("DELETE FROM user_receipe where id = :id")
    void delete(int id);
    @Query("SELECT likedByYou FROM user_receipe where id = :id")
    Integer getLikeById(int id);

    @Update
    void update(UserRecipeModel userRecipeModel);

    @Query("UPDATE user_receipe SET likedByYou = :isLikedBy WHERE id = :id")
    void update(int id, int isLikedBy);

    @Update
    void update(List<UserRecipeModel> userRecipeModel);

    /*@Query("UPDATE user_receipe SET isLikedByYou = :isLikedBy WHERE id = :id")
    void update(int id, int isLikedBy);*/
}
