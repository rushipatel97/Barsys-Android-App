package com.app.barsys.database;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import com.app.barsys.utils.Config;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.util.ArrayList;

@Entity(tableName = "ice")
public class IceModel {

    @PrimaryKey
    public int id;

    @ColumnInfo(name = "iceName")
    public String iceName;

    @ColumnInfo(name = "iceImage")
    public String iceImage;

    @ColumnInfo(name = "addedByAdminId")
    public int addedByAdminId;

    @ColumnInfo(name = "lastModifiedByAdminId")
    public int lastModifiedByAdminId;

    @ColumnInfo(name = "created")
    public String created;

    @ColumnInfo(name = "updated")
    public String updated;

    public static ArrayList<IceModel> getAllIce(JsonElement jsonElement) {
        ArrayList<IceModel> ices = new ArrayList<>();
        if (jsonElement instanceof JsonObject) {
            JsonArray jsonArray = jsonElement.getAsJsonObject().get("data").getAsJsonArray();
            for (int i = 0; i < jsonArray.size(); i++) {
                IceModel ice = new IceModel();
                ice.decodeJson(jsonArray.get(i).getAsJsonObject());
                ices.add(ice);
            }
        }
        return ices;
    }

    private void decodeJson(JsonObject jsonObject) {
        id = Config.Companion.getJsonInt(jsonObject, "id");
        iceName = Config.Companion.getJsonString(jsonObject, "iceName");
        iceImage = Config.Companion.getJsonString(jsonObject, "iceImage");
        addedByAdminId = Config.Companion.getJsonInt(jsonObject, "addedByAdminId");
        lastModifiedByAdminId = Config.Companion.getJsonInt(jsonObject, "lastModifiedByAdminId");
        created = Config.Companion.getJsonString(jsonObject, "created");
        updated = Config.Companion.getJsonString(jsonObject, "updated");
    }
}