package com.app.barsys.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;


import com.app.barsys.database.InterCuratedBaseMapping;

import java.util.ArrayList;
import java.util.List;

@Dao
public interface InterCuratedBaseDao {

    @Query("SELECT * FROM inter_curated_base_mapping")
    List<InterCuratedBaseMapping> getAll();

    @Query("SELECT fkIngredientBase FROM inter_curated_base_mapping where isChildOfBase = :isChildOfBase")
    List<Integer> getAll(int isChildOfBase);

    @Query("SELECT fkIngredientBase FROM inter_curated_base_mapping where isChildOfBase = :id")
    List<Integer> getAllByParent(int id);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(InterCuratedBaseMapping ingredients);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(ArrayList<InterCuratedBaseMapping> ingredients);

    @Query("DELETE FROM inter_curated_base_mapping")
    void deleteAll();

    @Delete
    void delete(InterCuratedBaseMapping ingredients);

    @Update
    void update(InterCuratedBaseMapping ingredients);
}
