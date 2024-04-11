package com.app.barsys.database;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import com.app.barsys.utils.Config;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.util.ArrayList;

@Entity(tableName = "inter_curated_mixer_mapping")
public class InterCuratedMixerMapping {

    @PrimaryKey
    public int id;

    @ColumnInfo(name = "fkIngredientMixer")
    public int fkIngredientMixer;

    @ColumnInfo(name = "isChildOfMixer")
    public int isChildOfMixer;


    public static ArrayList<InterCuratedMixerMapping> getInterCuratedMixer(JsonElement jsonElement) {
        ArrayList<InterCuratedMixerMapping> mixologistModels = new ArrayList<>();
        if (jsonElement instanceof JsonArray) {
            JsonArray jsonArray = jsonElement.getAsJsonArray();
            if (jsonArray != null) {
                for (int i = 0; i < jsonArray.size(); i++) {
                    InterCuratedMixerMapping interCuratedBaseMapping = new InterCuratedMixerMapping();
                    interCuratedBaseMapping.decodeJson(jsonArray.get(i).getAsJsonObject());
                    mixologistModels.add(interCuratedBaseMapping);
                }
            }
        }
        return mixologistModels;
    }

    private void decodeJson(JsonObject jsonObject) {
        id = Config.Companion.getJsonInt(jsonObject, "id");
        fkIngredientMixer = Config.Companion.getJsonInt(jsonObject, "fkIngredientMixer");
        isChildOfMixer = Config.Companion.getJsonInt(jsonObject, "isChildOfMixer");
    }
}
