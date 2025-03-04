package com.app.barsys.database;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

import com.app.barsys.utils.Config;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.util.ArrayList;

@Entity(tableName = "ingredients")
public class IngredientsTable implements Parcelable {

    @PrimaryKey
    public int id;

    @ColumnInfo(name = "name")
    public String name;

    @ColumnInfo(name = "baseSponsor")
    public String baseSponsor;

    @ColumnInfo(name = "baseSponsorImage")
    public String baseSponsorImage;

    @ColumnInfo(name = "addedByAdminId")
    public int addedByAdminId;

    @ColumnInfo(name = "lastModifiedByAdminId")
    public int lastModifiedByAdminId;

    @ColumnInfo(name = "created")
    public String created;

    @ColumnInfo(name = "updated")
    public String updated;

    @ColumnInfo(name = "ingredient_quantity")
    public int ingredient_quantity;

    @ColumnInfo(name = "upc_number")
    public String upc_number;

    @ColumnInfo(name = "brand")
    public int brand;

    @ColumnInfo(name = "parent_ingredient_id")
    public int parent_ingredient_id;

    @ColumnInfo(name = "is_zero_proof")
    public String zero_proof = "0";

    @Ignore
    public String quantity;

    @Ignore
    public int whichIngredient;

    @Ignore
    public int isCustom;

    public static ArrayList<IngredientsTable> getIngredients(JsonElement jsonElement) {
        ArrayList<IngredientsTable> ingredients = new ArrayList<>();
        if (jsonElement instanceof JsonArray) {
            JsonArray jsonArray = jsonElement.getAsJsonArray();
            for (int i = 0; i < jsonArray.size(); i++) {
                IngredientsTable ingredient = new IngredientsTable();
                ingredient.decodeJson(jsonArray.get(i).getAsJsonObject());
                ingredients.add(ingredient);
            }
        }
        return ingredients;
    }

    private void decodeJson(JsonObject jsonObject) {
        id = Config.Companion.getJsonInt(jsonObject, "id");
        name = Config.Companion.getJsonString(jsonObject, "name");
        baseSponsor = Config.Companion.getJsonString(jsonObject, "baseSponsor");
        if (baseSponsor.equalsIgnoreCase("")) {
            baseSponsor = "none";
        }
        baseSponsorImage = Config.Companion.getJsonString(jsonObject, "baseSponsorImage");
        addedByAdminId = Config.Companion.getJsonInt(jsonObject, "addedByAdminId");
        lastModifiedByAdminId = Config.Companion.getJsonInt(jsonObject, "lastModifiedByAdminId");
        created = Config.Companion.getJsonString(jsonObject, "created");
        updated = Config.Companion.getJsonString(jsonObject, "updated");
        upc_number = Config.Companion.getJsonString(jsonObject, "upc_number");
        ingredient_quantity = Config.Companion.getJsonInt(jsonObject, "ingredient_quantity");
        brand = Config.Companion.getJsonInt(jsonObject, "brand");
        parent_ingredient_id = Config.Companion.getJsonInt(jsonObject, "parent_ingredient_id");
        zero_proof = Config.Companion.getJsonString(jsonObject, "is_zero_proof");
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(this.id);
        dest.writeString(this.name);
        dest.writeString(this.baseSponsor);
        dest.writeString(this.baseSponsorImage);
        dest.writeInt(this.addedByAdminId);
        dest.writeInt(this.lastModifiedByAdminId);
        dest.writeString(this.created);
        dest.writeString(this.updated);
        dest.writeInt(this.ingredient_quantity);
        dest.writeString(this.upc_number);
        dest.writeInt(this.brand);
        dest.writeInt(this.parent_ingredient_id);
        dest.writeString(this.quantity);
        dest.writeInt(this.whichIngredient);
        dest.writeInt(this.isCustom);
        dest.writeString(this.zero_proof);
    }

    public void readFromParcel(Parcel source) {
        this.id = source.readInt();
        this.name = source.readString();
        this.baseSponsor = source.readString();
        this.baseSponsorImage = source.readString();
        this.addedByAdminId = source.readInt();
        this.lastModifiedByAdminId = source.readInt();
        this.created = source.readString();
        this.updated = source.readString();
        this.ingredient_quantity = source.readInt();
        this.upc_number = source.readString();
        this.brand = source.readInt();
        this.parent_ingredient_id = source.readInt();
        this.quantity = source.readString();
        this.whichIngredient = source.readInt();
        this.isCustom = source.readInt();
        this.zero_proof = source.readString();
    }

    public IngredientsTable() {
    }

    public IngredientsTable(int id, String name, String baseSponsor, String baseSponsorImage, int addedByAdminId, int lastModifiedByAdminId, String created,
                            String updated, String upc_number, int brand, int parent_ingredient_id, String quantity, int whichIngredient, int isCustom) {
        this.id = id;
        this.name = name;
        this.baseSponsor = baseSponsor;
        this.baseSponsorImage = baseSponsorImage;
        this.addedByAdminId = addedByAdminId;
        this.lastModifiedByAdminId = lastModifiedByAdminId;
        this.created = created;
        this.updated = updated;
        this.upc_number = upc_number;
        this.brand = brand;
        this.parent_ingredient_id = parent_ingredient_id;
        this.quantity = quantity;
        this.whichIngredient = whichIngredient;
        this.isCustom = isCustom;
        this.zero_proof = zero_proof;
    }

    protected IngredientsTable(Parcel in) {
        this.id = in.readInt();
        this.name = in.readString();
        this.baseSponsor = in.readString();
        this.baseSponsorImage = in.readString();
        this.addedByAdminId = in.readInt();
        this.lastModifiedByAdminId = in.readInt();
        this.created = in.readString();
        this.updated = in.readString();
        this.ingredient_quantity = in.readInt();
        this.upc_number = in.readString();
        this.brand = in.readInt();
        this.parent_ingredient_id = in.readInt();
        this.quantity = in.readString();
        this.whichIngredient = in.readInt();
        this.zero_proof = in.readString();
    }

    public static final Creator<IngredientsTable> CREATOR = new Creator<IngredientsTable>() {
        @Override
        public IngredientsTable createFromParcel(Parcel source) {
            return new IngredientsTable(source);
        }

        @Override
        public IngredientsTable[] newArray(int size) {
            return new IngredientsTable[size];
        }
    };
}