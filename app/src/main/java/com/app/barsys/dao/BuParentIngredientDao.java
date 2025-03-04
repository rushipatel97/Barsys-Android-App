package com.app.barsys.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.app.barsys.database.BuParentIngredientsModel;

import java.util.List;

@Dao
public interface BuParentIngredientDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<BuParentIngredientsModel> buParentIngredientsModels);

    @Query("delete from bu_parent_ingredients")
    void deleteAll();

    @Query("select * from bu_parent_ingredients")
    List<BuParentIngredientsModel> getAll();

    @Query("select * from bu_parent_ingredients where ingredient_category_id = :ingredient_category_id")
    List<BuParentIngredientsModel> getAllByCategoryId(int ingredient_category_id);

    @Query("select * from bu_parent_ingredients where REPLACE(LOWER(name), '''', '') like :name and ingredient_category_id = :type")
    List<BuParentIngredientsModel> getAllLimit(String name, int type);

    @Query("select name from bu_parent_ingredients where id = :id")
    String getName(int id);

    @Query("select ingredient_category_id from bu_parent_ingredients where id = :id")
    int getCategoryId(int id);

    @Query("select id from bu_parent_ingredients where name = :name")
    int getIngredientIdByName(String name);

    @Query("select is_perishable from bu_parent_ingredients where id = :id")
    Boolean getPerishableById(int id);

    @Query("select * from bu_parent_ingredients where id = :id")
    BuParentIngredientsModel getAllById(int id);
}
