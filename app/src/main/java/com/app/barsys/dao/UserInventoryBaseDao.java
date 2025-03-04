package com.app.barsys.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.app.barsys.database.UserInventoryBaseModel;

import java.util.ArrayList;
import java.util.List;

@Dao
public interface UserInventoryBaseDao {
    @Query("SELECT * FROM user_inventory_base")
    List<UserInventoryBaseModel> getAll();

    @Query("SELECT * FROM user_inventory_base where fkIngredientBase != 0")
    List<UserInventoryBaseModel> getAllCurated();

    @Query("SELECT fkIngredientBase FROM user_inventory_base where fkIngredientBase != 0")
    List<Integer> getAllCuratedIds();

    @Query("SELECT * FROM user_inventory_base where fkIngredientBase = 0")
    List<UserInventoryBaseModel> getAllUser();

    @Query("SELECT COUNT(*) FROM user_inventory_base WHERE id = :id")
    int getCount(int id);

    @Delete
    void delete(UserInventoryBaseModel userInventoryBaseModel);

    @Query("DELETE FROM user_inventory_base where id = :id")
    void delete(int id);

    @Update
    void update(UserInventoryBaseModel userInventoryBaseModel);

    @Query("DELETE FROM user_inventory_base")
    void deleteAll();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(ArrayList<UserInventoryBaseModel> userInventoryBaseModels);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(UserInventoryBaseModel userInventoryBaseModels);
}
