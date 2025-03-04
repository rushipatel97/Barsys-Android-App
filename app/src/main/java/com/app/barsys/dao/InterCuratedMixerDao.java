package com.app.barsys.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.app.barsys.database.InterCuratedMixerMapping;

import java.util.ArrayList;
import java.util.List;

@Dao
public interface InterCuratedMixerDao {

    @Query("SELECT * FROM inter_curated_mixer_mapping")
    List<InterCuratedMixerMapping> getAll();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(InterCuratedMixerMapping ingredients);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(ArrayList<InterCuratedMixerMapping> ingredients);

    @Query("DELETE FROM inter_curated_mixer_mapping")
    void deleteAll();

    @Delete
    void delete(InterCuratedMixerMapping ingredients);

    @Update
    void update(InterCuratedMixerMapping ingredients);
}
