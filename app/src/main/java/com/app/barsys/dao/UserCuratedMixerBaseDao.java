package com.app.barsys.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.app.barsys.models.UserCuratedMixersBaseModel;

import java.util.List;

@Dao
public interface UserCuratedMixerBaseDao {
    @Query("SELECT * FROM user_mixers_base")
    List<UserCuratedMixersBaseModel> getAll();

    @Query("SELECT * FROM user_mixers_base where id = :id")
    UserCuratedMixersBaseModel getMixer(int id);

    @Query("SELECT * FROM user_mixers_base where fkCustomRecipeDisp = :id")
    List<UserCuratedMixersBaseModel> getAll(int id);

    @Query("SELECT fkCustomRecipeDisp FROM user_mixers_base WHERE fkIngredientMixer IN (:ids)")
    List<Integer> getRecipesids(List<Integer> ids);

    @Query("SELECT fkIngredientMixer FROM user_mixers_base where fkCustomRecipeDisp = :id")
    List<Integer> getAllIds(int id);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(UserCuratedMixersBaseModel userCuratedMixersBaseModel);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<UserCuratedMixersBaseModel> userCuratedMixersBaseModel);

    @Query("DELETE FROM user_mixers_base")
    void deleteAll();

    @Query("DELETE FROM user_mixers_base where id = :id")
    void delete(int id);

    @Query("DELETE FROM user_mixers_base where fkCustomRecipeDisp = :id")
    void deleteAllForRecipe(int id);

    @Delete
    void delete(UserCuratedMixersBaseModel userCuratedMixersBaseModel);

    @Update
    void update(UserCuratedMixersBaseModel userCuratedMixersBaseModel);
}
