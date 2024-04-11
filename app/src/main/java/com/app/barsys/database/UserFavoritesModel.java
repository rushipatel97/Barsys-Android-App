package com.app.barsys.database;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import com.app.barsys.utils.Config;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.util.ArrayList;
@Entity(tableName = "user_fav_receipe")
public class UserFavoritesModel {

    @PrimaryKey (autoGenerate = true)
    public int id;

    @ColumnInfo(name = "fkUserId")
    public int fkUserId;

    @ColumnInfo(name = "fkCuratedRecipeDisp")
    public int fkCuratedRecipeDisp;

    @ColumnInfo(name = "fkCustomRecipeDisp")
    public int fkCustomRecipeDisp;

    @ColumnInfo(name = "isLike")
    public int isLike;

    @ColumnInfo(name = "ismixologist")
    public int ismixologist;

    public static ArrayList<UserFavoritesModel> getUserFavorite(JsonElement jsonElement) {
        ArrayList<UserFavoritesModel> userFavoritesModels = new ArrayList<>();

        if (jsonElement instanceof JsonArray) {
            JsonArray jsonArray = jsonElement.getAsJsonArray();
            if (jsonArray != null) {
                for (int i = 0; i < jsonArray.size(); i++) {
                    UserFavoritesModel userFavoritesModel = new UserFavoritesModel();
                    userFavoritesModel.decodeJson(jsonArray.get(i).getAsJsonObject());
                    userFavoritesModels.add(userFavoritesModel);
                }
            }
        }
        return userFavoritesModels;
    }

    private void decodeJson(JsonObject jsonObject) {
        id = Config.Companion.getJsonInt(jsonObject, "id");
        fkUserId = Config.Companion.getJsonInt(jsonObject, "fkUserId");
        fkCuratedRecipeDisp = Config.Companion.getJsonInt(jsonObject, "fkCuratedRecipeDisp");
        fkCustomRecipeDisp = Config.Companion.getJsonInt(jsonObject, "fkCustomRecipeDisp");
        isLike = Config.Companion.getJsonInt(jsonObject, "isLike");
        ismixologist = Config.Companion.getJsonInt(jsonObject, "ismixologist");
    }
}