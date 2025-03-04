package com.app.barsys.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;


import com.app.barsys.database.SearchMappingModel;

import java.util.ArrayList;
import java.util.List;

@Dao
public interface SearchMappingDao {
    @Query("SELECT * FROM search_mapping")
    List<SearchMappingModel> getAll();

    @Query("SELECT * FROM search_mapping where name LIKE :name LIMIT 50 OFFSET :offset")
    List<SearchMappingModel> getAllLimit(int offset, String name);

    @Query("SELECT * FROM search_mapping LIMIT 50 OFFSET :offset")
    List<SearchMappingModel> getAllLimitNoSearch(int offset);

    @Query("SELECT * FROM search_mapping where fkIngredientBase = :id AND name != :name")
    List<SearchMappingModel> getByFkIngredientBase(int id, String name);

    @Query("SELECT fkbrand FROM search_mapping where fkIngredientBase = :id AND name != :name")
    int getBrandId(int id, String name);

    @Query("SELECT name FROM search_mapping where id = :id")
    String getName(int id);

    @Query("SELECT fkbrand FROM search_mapping where fkIngredientBase = :id")
    int getBaseBrandId(int id);

    @Query("SELECT fkbrand FROM search_mapping where fkIngredientMixer = :id")
    int getMixerBrandId(int id);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(SearchMappingModel searchMappingModel);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(ArrayList<SearchMappingModel> searchMappingModel);

    @Query("DELETE FROM search_mapping")
    void deleteAll();

    @Delete
    void delete(SearchMappingModel searchMappingModel);

    @Update
    void update(SearchMappingModel searchMappingModel);
}
