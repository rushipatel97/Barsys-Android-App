package com.app.barsys.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.app.barsys.database.PlayListsTable

@Dao
interface PlaylistDao {
    @Query("SELECT * FROM playlists where playListId = :playListId")
    fun getAll(playListId: Int): List<PlayListsTable>

    @get:Query("SELECT * FROM playlists ORDER BY id DESC")
    val all: List<PlayListsTable>

    @Query("SELECT * FROM playlists where LOWER(name) LIKE :name ORDER BY id DESC")
    fun getAllsearch(name: String): List<PlayListsTable>

    @Query("SELECT * FROM playlists where LOWER(name) LIKE :name ORDER BY id DESC")
    fun getBySlugName(name: String): List<PlayListsTable>

    @get:Query("SELECT * FROM playlists ORDER BY id DESC LIMIT 12")
    val allLimit5: List<PlayListsTable>

    @get:Query("SELECT * FROM playlists where isStarterKit = 1 ORDER BY id DESC LIMIT 12")
    val allStarterKitLimit: List<PlayListsTable>

    @get:Query("SELECT * FROM playlists where isStarterKit = 1 ORDER BY id DESC")
    val allStarterKitLimited: List<PlayListsTable>

    @get:Query("SELECT * FROM playlists where isStarterKit = 1 ORDER BY id DESC")
    val allStarterKit: List<PlayListsTable>

    @Query("SELECT name FROM playlists where playListId = :playListId")
    fun getName(playListId: Int): String

    @Query("SELECT isLikedByYou FROM playlists where playListId = :playListId")
    fun getIsLikedByYou(playListId: Int): Int

    @Query("SELECT description FROM playlists where playListId = :playListId")
    fun getDescription(playListId: Int): String

    @Query("SELECT playListImage FROM playlists where playListId = :playListId")
    fun getPlayListImage(playListId: Int): String

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insert(recipeModel: PlayListsTable)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertAll(playListsTable: ArrayList<PlayListsTable>)

    @Query("DELETE FROM playlists")
    fun deleteAll()

    @Delete
    fun delete(playListsTable: PlayListsTable)

    @Update
    fun update(playListsTable: PlayListsTable)
}
