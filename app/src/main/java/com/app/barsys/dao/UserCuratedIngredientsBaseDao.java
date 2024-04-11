package com.app.barsys.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.app.barsys.models.UserCuratedIngredientsBaseModel;

import java.util.List;

@Dao
public interface UserCuratedIngredientsBaseDao {
    @Query("SELECT * FROM user_ingredients_base")
    List<UserCuratedIngredientsBaseModel> getAll();

    @Query("SELECT * FROM user_ingredients_base where fkCustomRecipeDisp = :id")
    List<UserCuratedIngredientsBaseModel> getAll(int id);

    @Insert
    void insert(UserCuratedIngredientsBaseModel userCuratedIngredientsBaseModel);

    @Insert
    void insertAll(List<UserCuratedIngredientsBaseModel> userCuratedIngredientsGarnishModel);

    @Query("DELETE FROM user_ingredients_base")
    void deleteAll();

    @Delete
    void delete(UserCuratedIngredientsBaseModel userCuratedIngredientsBaseModel);

    @Query("DELETE FROM user_ingredients_base where fkCustomRecipeDisp = :id")
    void deleteAllForRecipe(int id);

    @Update
    void update(UserCuratedIngredientsBaseModel userCuratedIngredientsBaseModel);
}
