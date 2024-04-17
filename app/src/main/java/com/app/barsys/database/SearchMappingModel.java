package com.app.barsys.database;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import com.app.barsys.utils.Config;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.util.ArrayList;

@Entity(tableName = "search_mapping")
public class SearchMappingModel {

    @PrimaryKey
    public int id;

    @ColumnInfo(name = "type")
    public int type;

    @ColumnInfo(name = "name")
    public String name;

    @ColumnInfo(name = "fkIngredientBase")
    public int fkIngredientBase;

    @ColumnInfo(name = "fkIngredientMixer")
    public int fkIngredientMixer;

    @ColumnInfo(name = "fkbrand")
    public int fkbrand;

    @ColumnInfo(name = "fkIngredientGarnish")
    public int fkIngredientGarnish;

    @ColumnInfo(name = "fkRecipeDisp")
    public int fkRecipeDisp;

    @ColumnInfo(name = "fkPlayList")
    public int fkPlayList;

    @ColumnInfo(name = "fkPlayListCategory")
    public int fkPlayListCategory;

    @ColumnInfo(name = "addedByAdminId")
    public int addedByAdminId;

    @ColumnInfo(name = "lastModifiedByAdminId")
    public int lastModifiedByAdminId;

    @ColumnInfo(name = "image")
    public String image;

    @ColumnInfo(name = "icon")
    public String icon;

    @ColumnInfo(name = "created")
    public String created;

    @ColumnInfo(name = "updated")
    public String updated;

    public static ArrayList<SearchMappingModel> getSearchMapping(JsonElement jsonElement) {
        ArrayList<SearchMappingModel> searchMappingModels = new ArrayList<>();
        if (jsonElement instanceof JsonArray) {
            JsonArray jsonArray = jsonElement.getAsJsonArray();
            for (int i = 0; i < jsonArray.size(); i++) {
                SearchMappingModel ingredient = new SearchMappingModel();
                ingredient.decodeJson(jsonArray.get(i).getAsJsonObject());
                searchMappingModels.add(ingredient);
            }
        }
        return searchMappingModels;
    }

    private void decodeJson(JsonObject jsonObject) {
        id = Config.Companion.getJsonInt(jsonObject, "id");
        type = Config.Companion.getJsonInt(jsonObject, "type");
        name = Config.Companion.getJsonString(jsonObject, "name");
        fkIngredientBase = Config.Companion.getJsonInt(jsonObject, "fkIngredientBase");
        fkIngredientMixer = Config.Companion.getJsonInt(jsonObject, "fkIngredientMixer");
        fkbrand = Config.Companion.getJsonInt(jsonObject, "fkbrand");
        fkIngredientGarnish = Config.Companion.getJsonInt(jsonObject, "fkIngredientGarnish");
        fkRecipeDisp = Config.Companion.getJsonInt(jsonObject, "fkRecipeDisp");
        fkPlayList = Config.Companion.getJsonInt(jsonObject, "fkPlayList");
        fkPlayListCategory = Config.Companion.getJsonInt(jsonObject, "fkPlayListCategory");
        addedByAdminId = Config.Companion.getJsonInt(jsonObject, "addedByAdminId");
        lastModifiedByAdminId = Config.Companion.getJsonInt(jsonObject, "lastModifiedByAdminId");
        image = Config.Companion.getJsonString(jsonObject, "image");
        icon = Config.Companion.getJsonString(jsonObject, "icon");
        created = Config.Companion.getJsonString(jsonObject, "created");
        updated = Config.Companion.getJsonString(jsonObject, "updated");
    }
}
