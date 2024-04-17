package com.app.barsys.database;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import com.app.barsys.utils.Config;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.util.ArrayList;

@Entity(tableName = "inter_curated_base_mapping")
public class InterCuratedBaseMapping {

    @PrimaryKey
    public int id;

    @ColumnInfo(name = "fkIngredientBase")
    public int fkIngredientBase;

    @ColumnInfo(name = "isChildOfBase")
    public int isChildOfBase;


    public static ArrayList<InterCuratedBaseMapping> getInterCuratedBase(JsonElement jsonElement) {
        ArrayList<InterCuratedBaseMapping> mixologistModels = new ArrayList<>();
        if (jsonElement instanceof JsonArray) {
            JsonArray jsonArray = jsonElement.getAsJsonArray();
            if (jsonArray != null) {
                for (int i = 0; i < jsonArray.size(); i++) {
                    InterCuratedBaseMapping interCuratedBaseMapping = new InterCuratedBaseMapping();
                    interCuratedBaseMapping.decodeJson(jsonArray.get(i).getAsJsonObject());
                    mixologistModels.add(interCuratedBaseMapping);
                }
            }
        }
        return mixologistModels;
    }

    private void decodeJson(JsonObject jsonObject) {
        id = Config.Companion.getJsonInt(jsonObject, "id");
        fkIngredientBase = Config.Companion.getJsonInt(jsonObject, "fkIngredientBase");
        isChildOfBase = Config.Companion.getJsonInt(jsonObject, "isChildOfBase");
    }
}
