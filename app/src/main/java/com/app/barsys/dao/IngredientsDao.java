package com.app.barsys.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;


import com.app.barsys.database.IngredientsTable;

import java.util.ArrayList;
import java.util.List;

@Dao
public interface IngredientsDao {
    @Query("SELECT * FROM ingredients  ORDER BY name ASC")
    List<IngredientsTable> getAlls();

    @Query("SELECT * FROM ingredients WHERE brand = 0 AND parent_ingredient_id = 0 ORDER BY name ASC")
    List<IngredientsTable> getAllGeneric();

    @Query("SELECT * FROM ingredients WHERE brand != 0 OR parent_ingredient_id != 0 ORDER BY name ASC")
    List<IngredientsTable> getAllBranded();

    @Query("SELECT * FROM ingredients WHERE brand != 0 OR parent_ingredient_id != 0 ORDER BY name ASC LIMIT 50 OFFSET :offset")
    List<IngredientsTable> getAllBrandedOfset(int offset);

    @Query("SELECT * FROM ingredients WHERE brand == :brandId ORDER BY name ASC")
    List<IngredientsTable> getAllBranded(int brandId);

    @Query("SELECT * FROM ingredients WHERE name NOT In ('Vodka', 'Whiskey', 'Bourbon Whiskey', 'Tequila', 'Gin', 'White Rum', 'Black Rum') ORDER BY name ASC")
    List<IngredientsTable> getAll();

    @Query("SELECT * FROM ingredients WHERE name IN (:strings) ORDER BY name")
    List<IngredientsTable> getAll(List<String> strings);

    @Query("SELECT * FROM ingredients LIMIT 50 OFFSET :offset")
    List<IngredientsTable> getAllLimitNoSearch(int offset);

    @Query("SELECT * FROM ingredients where REPLACE(LOWER(name), '''', '') LIKE :name LIMIT 50 OFFSET :offset")
    List<IngredientsTable> getAllLimit(int offset, String name);

    @Query("SELECT * FROM ingredients where REPLACE(LOWER(name), '''', '') LIKE :name")
    List<IngredientsTable> getAllLimit(String name);

    @Query("SELECT * FROM ingredients WHERE id IN (:ids)")
    List<IngredientsTable> getAllByIds(List<Integer> ids);

    @Query("SELECT * FROM ingredients LIMIT 5")
    List<IngredientsTable> getHome();

    @Query("SELECT name FROM ingredients WHERE id = :id")
    String getIngredientName(int id);

    @Query("SELECT baseSponsorImage FROM ingredients WHERE id = :id")
    String getIngredientImage(int id);

    @Query("SELECT * FROM ingredients WHERE name Like :name LIMIT 1")
    IngredientsTable getIngredient(String name);

    @Query("SELECT * FROM ingredients WHERE name Like :name")
    List<IngredientsTable> getIngredients(String name);

    @Query("SELECT * FROM ingredients WHERE name = :name")
    IngredientsTable getIngredientsByName(String name);

    @Query("SELECT id FROM ingredients WHERE name = :name")
    int getIngredientIdByName(String name);

    @Query("SELECT parent_ingredient_id FROM ingredients WHERE name = :name")
    int getParentIngredientIdByName(String name);

    @Query("SELECT ingredient_quantity FROM ingredients WHERE id = :id")
    int getQuantity(int id);

    @Query("SELECT brand FROM ingredients WHERE id = :id")
    int getBrand(int id);

    @Query("SELECT name FROM ingredients WHERE id = :id")
    String getName(int id);

    @Query("SELECT baseSponsorImage FROM ingredients WHERE id = :id")
    String getImage(int id);

    @Query("SELECT parent_ingredient_id FROM ingredients WHERE id = :id")
    int getParentIngredientId(int id);

    @Query("SELECT * FROM ingredients WHERE parent_ingredient_id = :parent_ingredient_id")
    List<IngredientsTable> getIngredientsByParentId(int parent_ingredient_id);

    @Query("SELECT * FROM ingredients WHERE id = :id")
    IngredientsTable getIngredientById(int id);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(IngredientsTable ingredients);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(ArrayList<IngredientsTable> ingredients);

    @Query("DELETE FROM ingredients")
    void deleteAll();

    @Delete
    void delete(IngredientsTable ingredients);

    @Update
    void update(IngredientsTable ingredients);
}
