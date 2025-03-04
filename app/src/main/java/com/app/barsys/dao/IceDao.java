package com.app.barsys.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;


import com.app.barsys.database.IceModel;

import java.util.ArrayList;
import java.util.List;

@Dao
public interface IceDao {
    @Query("SELECT * FROM ice ORDER BY iceName ASC")
    List<IceModel> getAll();

    @Query("SELECT iceName FROM ice where id = :id")
    String getById(int id);
    @Query("SELECT id FROM ice where iceName = :name")
    Integer getIdByName(String name);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(IceModel iceModel);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(ArrayList<IceModel> iceModel);

    @Query("DELETE FROM ice")
    void deleteAll();

    @Delete
    void delete(IceModel iceModel);

    @Update
    void update(IceModel iceModel);
}
