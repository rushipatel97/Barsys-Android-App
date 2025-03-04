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

@Entity(tableName = "mixers")
public class MixersTable implements Parcelable {

    @PrimaryKey
    public int id;

    @ColumnInfo(name = "name")
    public String name;

    @ColumnInfo(name = "fkBaseSponsor")
    public String fkBaseSponsor;

    @ColumnInfo(name = "baseSponsorImage")
    public String baseSponsorImage;

    @ColumnInfo(name = "addedByAdminId")
    public int addedByAdminId;

    @ColumnInfo(name = "parent_ingredient_id")
    public int parent_ingredient_id;

    @ColumnInfo(name = "lastModifiedByAdminId")
    public int lastModifiedByAdminId;

    @ColumnInfo(name = "created")
    public String created;

    @ColumnInfo(name = "updated")
    public String updated;

    @ColumnInfo(name = "is_zero_proof")
    public String zero_proof = "0";

    @Ignore
    public String quantity;

    @Ignore
    public int isCustom;

    public static ArrayList<MixersTable> getMixers(JsonElement jsonElement) {
        ArrayList<MixersTable> mixers = new ArrayList<>();
        if (jsonElement instanceof JsonArray) {
            JsonArray jsonArray = jsonElement.getAsJsonArray();
            for (int i = 0; i < jsonArray.size(); i++) {
                MixersTable mixer = new MixersTable();
                mixer.decodeJson(jsonArray.get(i).getAsJsonObject());
                mixers.add(mixer);
            }
        }
        return mixers;
    }

    private void decodeJson(JsonObject jsonObject) {
        id = Config.Companion.getJsonInt(jsonObject, "id");
        name = Config.Companion.getJsonString(jsonObject, "name");
        fkBaseSponsor = Config.Companion.getJsonString(jsonObject, "fkBaseSponsor");
        baseSponsorImage = Config.Companion.getJsonString(jsonObject, "baseSponsorImage");
        addedByAdminId = Config.Companion.getJsonInt(jsonObject, "addedByAdminId");
        parent_ingredient_id = Config.Companion.getJsonInt(jsonObject, "parent_ingredient_id");
        lastModifiedByAdminId = Config.Companion.getJsonInt(jsonObject, "lastModifiedByAdminId");
        created = Config.Companion.getJsonString(jsonObject, "created");
        updated = Config.Companion.getJsonString(jsonObject, "updated");
        zero_proof = Config.Companion.getJsonString(jsonObject, "is_zero_proof");
    }

    public MixersTable() {}

    public MixersTable(int id, String name,
                       String fkBaseSponsor, String baseSponsorImage,
                       int addedByAdminId, int parent_ingredient_id,
                       int lastModifiedByAdminId, String created, String updated, String quantity, int isCustom) {
        this.id = id;
        this.name = name;
        this.fkBaseSponsor = fkBaseSponsor;
        this.baseSponsorImage = baseSponsorImage;
        this.addedByAdminId = addedByAdminId;
        this.parent_ingredient_id = parent_ingredient_id;
        this.lastModifiedByAdminId = lastModifiedByAdminId;
        this.created = created;
        this.updated = updated;
        this.quantity = quantity;
        this.isCustom = isCustom;
        this.zero_proof = zero_proof;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(this.id);
        dest.writeString(this.name);
        dest.writeString(this.fkBaseSponsor);
        dest.writeString(this.baseSponsorImage);
        dest.writeInt(this.addedByAdminId);
        dest.writeInt(this.lastModifiedByAdminId);
        dest.writeString(this.created);
        dest.writeString(this.updated);
        dest.writeString(this.quantity);
        dest.writeInt(this.isCustom);
        dest.writeString(this.zero_proof);
    }

    protected MixersTable(Parcel in) {
        this.id = in.readInt();
        this.name = in.readString();
        this.fkBaseSponsor = in.readString();
        this.baseSponsorImage = in.readString();
        this.addedByAdminId = in.readInt();
        this.lastModifiedByAdminId = in.readInt();
        this.created = in.readString();
        this.updated = in.readString();
        this.quantity = in.readString();
        this.isCustom = in.readInt();
        this.zero_proof = in.readString();
    }

    public static final Creator<MixersTable> CREATOR = new Creator<MixersTable>() {
        @Override
        public MixersTable createFromParcel(Parcel source) {
            return new MixersTable(source);
        }

        @Override
        public MixersTable[] newArray(int size) {
            return new MixersTable[size];
        }
    };
}