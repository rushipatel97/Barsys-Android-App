package com.app.barsys.database;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import com.app.barsys.utils.Config;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.util.ArrayList;

@Entity(tableName = "user_playlists")
public class UserPlayListsTable implements Parcelable {

    @PrimaryKey(autoGenerate = true)
    public int id;

    @ColumnInfo(name = "name")
    public String playListName;

    @ColumnInfo(name = "playListId")
    public int playListId;

    @ColumnInfo(name = "playListImage")
    public String playListImage;

    @ColumnInfo(name = "description")
    public String description;

    @ColumnInfo(name = "fkUserId")
    public int fkUserId;

    public UserPlayListsTable(int id, String playListName, int playListId, String playListImage, String description, int fkUserId) {
        this.id = id;
        this.playListName = playListName;
        this.playListId = playListId;
        this.playListImage = playListImage;
        this.description = description;
        this.fkUserId = fkUserId;
    }

    public static ArrayList<UserPlayListsTable> getPlayListArray(JsonElement jsonElement) {
        ArrayList<UserPlayListsTable> recipeModelss = new ArrayList<>();
        if (jsonElement instanceof JsonArray) {
            JsonArray jsonArray = jsonElement.getAsJsonArray();
            for (int i = 0; i < jsonArray.size(); i++) {
                UserPlayListsTable recipeModels = new UserPlayListsTable();
                recipeModels.decodeJson(jsonArray.get(i).getAsJsonObject());
                recipeModelss.add(recipeModels);
            }
        }
        return recipeModelss;
    }

    public static UserPlayListsTable getPlayList(JsonElement jsonElement) {
        if (jsonElement instanceof JsonObject) {
            UserPlayListsTable recipeModels = new UserPlayListsTable();
            recipeModels.decodeJson(jsonElement.getAsJsonObject());
            return recipeModels;
        }
        return null;
    }

    public void decodeJson(JsonObject jsonObject) {
        playListId = Config.Companion.getJsonInt(jsonObject, "id");
        playListName = Config.Companion.getJsonString(jsonObject, "playListName");
        playListImage = Config.Companion.getJsonString(jsonObject, "playListImage");
        description = Config.Companion.getJsonString(jsonObject, "description");
        fkUserId = Config.Companion.getJsonInt(jsonObject, "fkUserId");
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(this.id);
        dest.writeString(this.playListName);
        dest.writeInt(this.playListId);
        dest.writeString(this.playListImage);
        dest.writeString(this.description);
        dest.writeInt(this.fkUserId);
    }

    public UserPlayListsTable() {
    }

    protected UserPlayListsTable(Parcel in) {
        this.id = in.readInt();
        this.playListName = in.readString();
        this.playListId = in.readInt();
        this.playListImage = in.readString();
        this.description = in.readString();
        this.fkUserId = in.readInt();
    }

    public static final Creator<UserPlayListsTable> CREATOR = new Creator<UserPlayListsTable>() {
        @Override
        public UserPlayListsTable createFromParcel(Parcel source) {
            return new UserPlayListsTable(source);
        }

        @Override
        public UserPlayListsTable[] newArray(int size) {
            return new UserPlayListsTable[size];
        }
    };
}