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

@Entity(tableName = "user_bases")
public class UserBaseModel implements Parcelable {

    @PrimaryKey(autoGenerate = true)
    public int pId;

    @ColumnInfo(name = "id")
    public int id;

    @ColumnInfo(name = "name")
    public String name;

    @ColumnInfo(name = "fkBrand")
    public int fkBrand;

    @ColumnInfo(name = "fkNewBrand")
    public int fkNewBrand;

    @ColumnInfo(name = "fkUserId")
    public int fkUserId;

    @ColumnInfo(name = "fkIngredientBase")
    public int fkIngredientBase;

    @ColumnInfo(name = "created")
    public String created;

    @ColumnInfo(name = "updated")
    public String updated;

    @ColumnInfo(name = "type")
    public String type;

    @Ignore
    public String barcode;

    @Ignore
    public String location;

    public UserBaseModel() {
    }

    public UserBaseModel(int id, String name, int fkBrand, int fkNewBrand, int fkUserId, int fkIngredientBase, String type,
                         String barcode, String location) {
        this.id = id;
        this.name = name;
        this.fkBrand = fkBrand;
        this.fkNewBrand = fkNewBrand;
        this.fkUserId = fkUserId;
        this.fkIngredientBase = fkIngredientBase;
        this.type = type;
        this.barcode = barcode;
        this.location = location;
    }

    public static ArrayList<UserBaseModel> getAllUserBase(JsonElement jsonElement) {
        ArrayList<UserBaseModel> glasses = new ArrayList<>();
        if (jsonElement instanceof JsonArray) {
            JsonArray jsonArray = jsonElement.getAsJsonArray();
            for (int i = 0; i < jsonArray.size(); i++) {
                UserBaseModel glass = new UserBaseModel();
                glass.decodeJson(jsonArray.get(i).getAsJsonObject());
                glasses.add(glass);
            }
        }
        return glasses;
    }

    public static UserBaseModel getUserBase(JsonElement jsonElement) {
        if (jsonElement instanceof JsonObject) {
            UserBaseModel glass = new UserBaseModel();
            glass.decodeJson(jsonElement.getAsJsonObject());
            return glass;
        }
        return null;
    }

    private void decodeJson(JsonObject jsonObject) {
        id = Config.Companion.getJsonInt(jsonObject, "id");
        name = Config.Companion.getJsonString(jsonObject, "name");
        fkBrand = Config.Companion.getJsonInt(jsonObject, "fkBrand");
        fkNewBrand = Config.Companion.getJsonInt(jsonObject, "fkNewBrand");
        fkUserId = Config.Companion.getJsonInt(jsonObject, "fkUserId");
        fkIngredientBase = Config.Companion.getJsonInt(jsonObject, "fkIngredientBase");
        type = Config.Companion.getJsonString(jsonObject, "type");
        created = Config.Companion.getJsonString(jsonObject, "created");
        updated = Config.Companion.getJsonString(jsonObject, "updated");
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(this.id);
        dest.writeString(this.name);
        dest.writeInt(this.fkBrand);
        dest.writeInt(this.fkNewBrand);
        dest.writeInt(this.fkUserId);
        dest.writeInt(this.fkIngredientBase);
        dest.writeString(this.created);
        dest.writeString(this.updated);
        dest.writeString(this.type);
    }

    public void readFromParcel(Parcel source) {
        this.id = source.readInt();
        this.name = source.readString();
        this.fkBrand = source.readInt();
        this.fkNewBrand = source.readInt();
        this.fkUserId = source.readInt();
        this.fkIngredientBase = source.readInt();
        this.created = source.readString();
        this.updated = source.readString();
        this.type = source.readString();
    }

    protected UserBaseModel(Parcel in) {
        this.id = in.readInt();
        this.name = in.readString();
        this.fkBrand = in.readInt();
        this.fkNewBrand = in.readInt();
        this.fkUserId = in.readInt();
        this.fkIngredientBase = in.readInt();
        this.created = in.readString();
        this.updated = in.readString();
        this.type = in.readString();
    }

    public static final Creator<UserBaseModel> CREATOR = new Creator<UserBaseModel>() {
        @Override
        public UserBaseModel createFromParcel(Parcel source) {
            return new UserBaseModel(source);
        }

        @Override
        public UserBaseModel[] newArray(int size) {
            return new UserBaseModel[size];
        }
    };
}