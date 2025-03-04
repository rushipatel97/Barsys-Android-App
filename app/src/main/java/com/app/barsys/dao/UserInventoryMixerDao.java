package com.app.barsys.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.app.barsys.database.UserInventoryMixerModel;

import java.util.ArrayList;
import java.util.List;

@Dao
public interface UserInventoryMixerDao {
    @Query("SELECT * FROM user_inventory_mixer")
    List<UserInventoryMixerModel> getAll();

    @Query("SELECT * FROM user_inventory_mixer where fkIngredientMixer != 0")
    List<UserInventoryMixerModel> getAllCurated();

    @Query("SELECT fkIngredientMixer FROM user_inventory_mixer where fkIngredientMixer != 0")
    List<Integer> getAllCuratedIds();

    @Query("SELECT * FROM user_inventory_mixer where fkIngredientMixer = 0")
    List<UserInventoryMixerModel> getAllUser();

    @Query("DELETE FROM user_inventory_mixer where id = :id")
    void delete(int id);

    @Query("SELECT COUNT(*) FROM user_inventory_mixer WHERE id = :id")
    int getCount(int id);

    @Delete
    void delete(UserInventoryMixerModel userInventoryMixerModel);

    @Update
    void update(UserInventoryMixerModel userInventoryMixerModel);

    @Query("DELETE FROM user_inventory_mixer")
    void deleteAll();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(ArrayList<UserInventoryMixerModel> userInventoryMixerModels);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(UserInventoryMixerModel userInventoryMixerModels);
}
