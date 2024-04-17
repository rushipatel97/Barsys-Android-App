package com.app.barsys.database;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import com.app.barsys.utils.Config;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.util.ArrayList;

@Entity(tableName = "user_playlist_recipes")
public class UserPlayListRecipes {

    @PrimaryKey
    public int id;

    @ColumnInfo(name = "fkPlayList")
    public int fkPlayList;

    @ColumnInfo(name = "fkRecipeDisp")
    public int fkRecipeDisp;

    @ColumnInfo(name = "fkCustomRecipeDisp")
    public int fkCustomRecipeDisp;

    @ColumnInfo(name = "fkUserId")
    public int fkUserId;

    @ColumnInfo(name = "lastModifiedByAdminId")
    public int lastModifiedByAdminId;

    @ColumnInfo(name = "addedByAdminId")
    public int addedByAdminId;

    public UserPlayListRecipes() {

    }

    public static ArrayList<UserPlayListRecipes> getAllRecipes(JsonElement jsonElement) {
        ArrayList<UserPlayListRecipes> userGarnishes = new ArrayList<>();
        if (jsonElement instanceof JsonArray) {
            JsonArray jsonArray = jsonElement.getAsJsonArray();
            for (int i = 0; i < jsonArray.size(); i++) {
                UserPlayListRecipes userGarnish = new UserPlayListRecipes();
                userGarnish.decodeJson(jsonArray.get(i).getAsJsonObject());
                userGarnishes.add(userGarnish);
            }
        }
        return userGarnishes;
    }

    public static UserPlayListRecipes getRecipe(JsonElement jsonElement) {
        try {
            if (jsonElement instanceof JsonObject) {
                UserPlayListRecipes userGarnish = new UserPlayListRecipes();
                userGarnish.decodeJson(jsonElement.getAsJsonObject());
                return userGarnish;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    private void decodeJson(JsonObject jsonObject) {
        id = Config.Companion.getJsonInt(jsonObject, "id");
        fkPlayList = Config.Companion.getJsonInt(jsonObject, "fkPlayList");
        fkRecipeDisp = Config.Companion.getJsonInt(jsonObject, "fkRecipeDisp");
        fkCustomRecipeDisp = Config.Companion.getJsonInt(jsonObject, "fkCustomRecipeDisp");
        fkUserId = Config.Companion.getJsonInt(jsonObject, "fkUserId");
        addedByAdminId = Config.Companion.getJsonInt(jsonObject, "addedByAdminId");
        lastModifiedByAdminId = Config.Companion.getJsonInt(jsonObject, "lastModifiedByAdminId");
    }
}