package com.app.barsys.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.app.barsys.models.StationModel


@Dao
interface StationDao {

    @get:Query("SELECT * FROM stations")
    val all: List<StationModel>

    @Query("SELECT * FROM stations where station_name = :station")
    fun getAll(station: String): StationModel

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insert(iceModel: StationModel)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertAll(iceModel: ArrayList<StationModel>)

    @Query("DELETE FROM stations")
    fun deleteAll()

    @Delete
    fun delete(iceModel: StationModel)

    @Update
    fun update(iceModel: StationModel)

    @Query("UPDATE stations SET ingredient = :ingredient, quentity = :quentity, type = :type WHERE station_name = :station_name")
    fun update(station_name: String, ingredient: Int, quentity: Double, type: String)

    @Query("UPDATE stations SET  quentity = :quentity WHERE station_name = :station_name")
    fun update(station_name: String, quentity: Double)
}
