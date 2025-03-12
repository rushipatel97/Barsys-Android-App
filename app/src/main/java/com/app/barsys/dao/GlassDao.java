package com.app.barsys.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.app.barsys.database.GlassModel;

import java.util.ArrayList;
import java.util.List;

@Dao
public interface GlassDao {
    @Query("SELECT * FROM glass ORDER BY name ASC")
    List<GlassModel> getAll();

    @Query("SELECT name FROM glass where id = :id")
    String getById(int id);

    @Query("SELECT id FROM glass where name = :name")
    int getGlassIdByName(String name);

    @Query("SELECT glassSponsorImage FROM glass where id = :id")
    String getImage(int id);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(GlassModel iceModel);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(ArrayList<GlassModel> iceModel);

    @Query("DELETE FROM glass")
    void deleteAll();

    @Delete
    void delete(GlassModel iceModel);

    @Update
    void update(GlassModel iceModel);
}
