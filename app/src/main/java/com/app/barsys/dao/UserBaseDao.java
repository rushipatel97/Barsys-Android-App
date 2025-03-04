package com.app.barsys.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;


import com.app.barsys.database.UserBaseModel;

import java.util.List;

@Dao
public interface UserBaseDao {
    @Query("SELECT * FROM user_bases")
    List<UserBaseModel> getAll();

    @Query("DELETE FROM user_bases")
    void deleteAll();

    @Query("SELECT id FROM user_bases WHERE LOWER(name) LIKE LOWER(:name)")
    int getBaseId(String name);

    @Query("SELECT COUNT(*) FROM user_bases WHERE id = :id")
    int getCount(int id);

    @Query("SELECT name FROM user_bases WHERE id = :id")
    String getBaseName(int id);

    @Query("SELECT type FROM user_bases WHERE id = :id")
    String getType(int id);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(UserBaseModel userModel);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<UserBaseModel> userModels);

    @Delete
    void delete(UserBaseModel userModel);

    @Update
    void update(UserBaseModel userModel);
}
