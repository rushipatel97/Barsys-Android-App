package com.app.barsys.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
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

    @Query("SELECT * FROM user_ingredients_base where id = :id")
    UserCuratedIngredientsBaseModel getIngredient(int id);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(UserCuratedIngredientsBaseModel userCuratedIngredientsBaseModel);

    @Query("SELECT fkCustomRecipeDisp FROM user_ingredients_base WHERE fkIngredientBase IN (:ids)")
    List<Integer> getRecipesids(List<Integer> ids);

    @Query("SELECT fkIngredientBase FROM user_ingredients_base where fkCustomRecipeDisp = :id")
    List<Integer> getAllIds(int id);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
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
