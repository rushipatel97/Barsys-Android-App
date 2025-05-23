package com.app.barsys.models

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.app.barsys.utils.Config
import com.google.gson.JsonArray
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import java.io.Serializable

@Entity(tableName = "stations")
class StationModel : Serializable {

    companion object {
        @JvmField
        val serialVersionUID = 1L
    }

    @PrimaryKey
    var id = 0

    @ColumnInfo(name = "station_name")
    var station_name: String? = null

    @ColumnInfo(name = "device_name")
    var device_name: String? = null

    @ColumnInfo(name = "fkUserId")
    var fkUserId = 0

    @ColumnInfo(name = "ingredient")
    var ingredient = 0

    @ColumnInfo(name = "quentity")
    var quentity = 0.0

    @ColumnInfo(name = "type")
    var type: String? = null

    @ColumnInfo(name = "created")
    var created: String? = null

    @ColumnInfo(name = "updated")
    var updated: String? = null

    @ColumnInfo(name = "perishable")
    var perishable: Boolean? = null

    @ColumnInfo(name = "updateQtydate")
    var updateQtydate: Int = 1

    fun getAllStations(jsonElement: JsonElement): ArrayList<StationModel> {
        val userGarnishes = ArrayList<StationModel>()
        if (jsonElement is JsonArray) {
            val jsonArray = jsonElement.getAsJsonArray()
            for (i in 0 until jsonArray.size()) {
                val stationModel = StationModel()
                stationModel.decodeJson(jsonArray[i].asJsonObject)
                userGarnishes.add(stationModel)
            }
        }
        return userGarnishes
    }

    fun getStation(jsonElement: JsonElement): StationModel? {
        if (jsonElement is JsonObject) {
            val jsonObject = jsonElement.getAsJsonObject()
            val userGarnish = StationModel()
            userGarnish.decodeJson(jsonObject)
            return userGarnish
        }
        return null
    }

    fun decodeJson(jsonObject: JsonObject) {
        id = Config.getJsonInt(jsonObject, "id")
        station_name = Config.getJsonString(jsonObject, "station_name")
        device_name = Config.getJsonString(jsonObject, "device_name")
        ingredient = Config.getJsonInt(jsonObject, "ingredient")
        quentity = Config.getJsonDouble(jsonObject, "quentity")
        fkUserId = Config.getJsonInt(jsonObject, "fkUserId")
        type = Config.getJsonString(jsonObject, "type")
        created = Config.getJsonString(jsonObject, "created")
        updated = Config.getJsonString(jsonObject, "updated")
        updateQtydate = Config.getJsonInt(jsonObject, "updateQtydate")
    }
}
