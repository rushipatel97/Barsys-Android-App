package com.app.barsys.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.app.barsys.database.GarnishTable;

import java.util.ArrayList;
import java.util.List;


@Dao
public interface GarnishDao {
    @Query("SELECT * FROM garnish ORDER BY name ASC")
    List<GarnishTable> getAll();

    @Query("SELECT * FROM garnish where id = :id")
    GarnishTable getGarnishById(int id);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(GarnishTable garnishModel);

    @Query("Select name FROM garnish where id = :id")
    String getNameById(int id);

    @Query("Select garnishSponsor FROM garnish where id = :id")
    String getSponsorById(int id);

    @Query("Select garnishSponsorImage FROM garnish where id = :id")
    String getSponsorImageById(int id);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(ArrayList<GarnishTable> garnishModel);

    @Query("DELETE FROM garnish")
    void deleteAll();

    @Delete
    void delete(GarnishTable garnishModel);

    @Update
    void update(GarnishTable garnishModel);
}
