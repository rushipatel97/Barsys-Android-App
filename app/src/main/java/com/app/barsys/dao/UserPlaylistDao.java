package com.app.barsys.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.app.barsys.database.UserPlayListsTable;

import java.util.List;


@Dao
public interface UserPlaylistDao {
    @Query("SELECT * FROM user_playlists where playListId = :playListId")
    List<UserPlayListsTable> getAll(int playListId);

    @Query("SELECT * FROM user_playlists where fkUserId = :userId")
    List<UserPlayListsTable> getAllRecipe(int userId);

    /*"SELECT * FROM user_playlists where fkUserId = :userId order by id desc limit 12"*/
    @Query("SELECT * FROM user_playlists where fkUserId = :userId order by id desc")
    List<UserPlayListsTable> getLimitedPlaylists(int userId);

    @Query("SELECT COUNT(*) FROM user_playlists")
    int getCount();

    @Query("SELECT name FROM user_playlists where playListId = :playListId")
    String getName(int playListId);

    @Query("SELECT playListImage FROM user_playlists where playListId = :playListId")
    String getPlayListImage(int playListId);

    @Query("SELECT * FROM user_playlists WHERE name LIKE '%' || :search || '%'")
    List<UserPlayListsTable> getSearchMixList(String search);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(UserPlayListsTable recipeModel);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<UserPlayListsTable> playListsTable);

    @Query("DELETE FROM user_playlists")
    void deleteAll();

    @Query("Delete FROM user_playlists where playListId = :playListId")
    void delete(int playListId);

    @Delete
    void delete(UserPlayListsTable playListsTable);

    @Update
    void update(UserPlayListsTable playListsTable);

    @Query("UPDATE user_playlists SET name = :playListName, playListImage = :playListImage, description = :description WHERE playListId = :playListId")
    void updatesByPlayListId(int playListId, String playListName, String playListImage, String description);
}
