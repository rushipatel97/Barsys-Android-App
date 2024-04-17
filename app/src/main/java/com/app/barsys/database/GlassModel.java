package com.app.barsys.database;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import com.app.barsys.utils.Config;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.util.ArrayList;

@Entity(tableName = "glass")
public class GlassModel {

    @PrimaryKey
    public int id;

    @ColumnInfo(name = "name")
    public String name;

    @ColumnInfo(name = "glassSponsor")
    public String glassSponsor;

    @ColumnInfo(name = "glassSponsorImage")
    public String glassSponsorImage;

    @ColumnInfo(name = "glassType")
    public int glassType;

    @ColumnInfo(name = "addedByAdminId")
    public int addedByAdminId;

    @ColumnInfo(name = "lastModifiedByAdminId")
    public int lastModifiedByAdminId;

    @ColumnInfo(name = "created")
    public String created;

    @ColumnInfo(name = "updated")
    public String updated;

    public static ArrayList<GlassModel> getAllGlass(JsonElement jsonElement) {
        ArrayList<GlassModel> glasses = new ArrayList<>();
        if (jsonElement instanceof JsonArray) {
            JsonArray jsonArray = jsonElement.getAsJsonArray();
            for (int i = 0; i < jsonArray.size(); i++) {
                GlassModel glass = new GlassModel();
                glass.decodeJson(jsonArray.get(i).getAsJsonObject());
                glasses.add(glass);
            }
        }
        return glasses;
    }

    private void decodeJson(JsonObject jsonObject) {
        id = Config.Companion.getJsonInt(jsonObject, "id");
        name = Config.Companion.getJsonString(jsonObject, "name");
        glassSponsor = Config.Companion.getJsonString(jsonObject, "glassSponsor");
        glassSponsorImage = Config.Companion.getJsonString(jsonObject, "glassSponsorImage");
        glassType = Config.Companion.getJsonInt(jsonObject, "glassType");
        addedByAdminId = Config.Companion.getJsonInt(jsonObject, "addedByAdminId");
        lastModifiedByAdminId = Config.Companion.getJsonInt(jsonObject, "lastModifiedByAdminId");
        created = Config.Companion.getJsonString(jsonObject, "created");
        updated = Config.Companion.getJsonString(jsonObject, "updated");
    }
}