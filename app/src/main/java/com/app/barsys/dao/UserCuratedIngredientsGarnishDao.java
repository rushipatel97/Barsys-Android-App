package com.app.barsys.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.app.barsys.models.UserCuratedIngredientsGarnishModel;

import java.util.List;

@Dao
public interface UserCuratedIngredientsGarnishDao {
    @Query("SELECT * FROM user_ingredients_garnish")
    List<UserCuratedIngredientsGarnishModel> getAll();

    @Query("SELECT * FROM user_ingredients_garnish where fkCustomRecipeDisp = :id")
    List<UserCuratedIngredientsGarnishModel> getAllById(int id);

    @Query("SELECT * FROM user_ingredients_garnish where fkCustomRecipeDisp = :recipeId AND isRequiredExtra != 1")
    List<UserCuratedIngredientsGarnishModel> getAllNotRequired(int recipeId);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(UserCuratedIngredientsGarnishModel userCuratedIngredientsGarnishModel);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<UserCuratedIngredientsGarnishModel> userCuratedIngredientsGarnishModel);

    @Query("DELETE FROM user_ingredients_garnish")
    void deleteAll();

    @Query("DELETE FROM user_ingredients_garnish where fkCustomRecipeDisp = :id")
    void deleteAllForRecipe(int id);

    @Delete
    void delete(UserCuratedIngredientsGarnishModel userCuratedIngredientsGarnishModel);

    @Update
    void update(UserCuratedIngredientsGarnishModel userCuratedIngredientsGarnishModel);
}
