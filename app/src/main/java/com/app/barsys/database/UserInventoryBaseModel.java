package com.app.barsys.database;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

import com.app.barsys.utils.Config;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.util.ArrayList;

@Entity(tableName = "user_inventory_base")
public class UserInventoryBaseModel {

    @PrimaryKey
    public int id;

    @ColumnInfo(name = "isActive")
    public int isActive;

    @ColumnInfo(name = "fkNewIngredientBase")
    public int fkNewIngredientBase;

    @ColumnInfo(name = "fkbrand")
    public int fkbrand;

    @ColumnInfo(name = "fkNewBrand")
    public int fkNewBrand;

    @ColumnInfo(name = "fkUserId")
    public int fkUserId;

    @ColumnInfo(name = "fkIngredientBase")
    public int fkIngredientBase;

    @ColumnInfo(name = "image")
    public String image;

    @ColumnInfo(name = "bar_name")
    public String bar_name;

    @ColumnInfo(name = "originalQuanity")
    public int originalQuanity;

    @ColumnInfo(name = "remaingQuantity")
    public int remaingQuantity;

    @Ignore
    public String name;

    @Ignore
    public String barcode;

    public UserInventoryBaseModel() {

    }
    public UserInventoryBaseModel(int fkIngredientBase) {
        this.fkIngredientBase = fkIngredientBase;
    }

    public UserInventoryBaseModel(int id, int isActive, int fkNewIngredientBase, int fkbrand, int fkNewBrand,
                                  int fkUserId, int fkIngredientBase, String image, int originalQuanity, int remaingQuantity, String barcode) {
        this.id = id;
        this.isActive = isActive;
        this.fkNewIngredientBase = fkNewIngredientBase;
        this.fkbrand = fkbrand;
        this.fkNewBrand = fkNewBrand;
        this.fkUserId = fkUserId;
        this.fkIngredientBase = fkIngredientBase;
        this.image = image;
        this.originalQuanity = originalQuanity;
        this.remaingQuantity = remaingQuantity;
        this.barcode = barcode;
    }

    public static ArrayList<UserInventoryBaseModel> getAllBaseInventory(JsonElement jsonElement) {
        ArrayList<UserInventoryBaseModel> glasses = new ArrayList<>();
        if (jsonElement instanceof JsonArray) {
                JsonArray jsonArray = jsonElement.getAsJsonArray();
                if (jsonArray != null) {
                    for (int i = 0; i < jsonArray.size(); i++) {
                        UserInventoryBaseModel userInventoryBaseModel = new UserInventoryBaseModel();
                        userInventoryBaseModel.decodeJson(jsonArray.get(i).getAsJsonObject());
                        glasses.add(userInventoryBaseModel);
                    }
            }
        }
        return glasses;
    }

    public static UserInventoryBaseModel getBaseInventory(JsonElement jsonElement) {
        UserInventoryBaseModel userInventoryBaseModel = new UserInventoryBaseModel();
        if (jsonElement instanceof JsonObject) {
            JsonObject jsonObject = jsonElement.getAsJsonObject();
            if (jsonObject != null) {
                userInventoryBaseModel.decodeJson(jsonObject);
            }
        }
        return userInventoryBaseModel;
    }

    private void decodeJson(JsonObject jsonObject) {
        id = Config.Companion.getJsonInt(jsonObject, "id");
        isActive = Config.Companion.getJsonInt(jsonObject, "isActive");
        fkNewIngredientBase = Config.Companion.getJsonInt(jsonObject, "fkNewIngredientBase");
        fkbrand = Config.Companion.getJsonInt(jsonObject, "fkbrand");
        fkNewBrand = Config.Companion.getJsonInt(jsonObject, "fkNewBrand");
        fkUserId = Config.Companion.getJsonInt(jsonObject, "fkUserId");
        fkIngredientBase = Config.Companion.getJsonInt(jsonObject, "fkIngredientBase");
        image = Config.Companion.getJsonString(jsonObject, "image");
        originalQuanity = Config.Companion.getJsonInt(jsonObject, "originalQuanity");
        remaingQuantity = Config.Companion.getJsonInt(jsonObject, "remaingQuantity");
        bar_name = Config.Companion.getJsonString(jsonObject, "bar_name");
    }
}