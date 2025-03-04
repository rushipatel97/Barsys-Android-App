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

@Entity(tableName = "garnish")
public class GarnishTable implements Parcelable {

    @PrimaryKey
    public int id;

    @ColumnInfo(name = "name")
    public String name;

    @ColumnInfo(name = "garnishSponsor")
    public String garnishSponsor;

    @ColumnInfo(name = "garnishSponsorImage")
    public String garnishSponsorImage;

    @ColumnInfo(name = "addedByAdminId")
    public int addedByAdminId;

    @ColumnInfo(name = "lastModifiedByAdminId")
    public int lastModifiedByAdminId;

    @ColumnInfo(name = "created")
    public String created;

    @ColumnInfo(name = "updated")
    public String updated;

    @ColumnInfo(name = "quantity")
    public String quantity;

    @ColumnInfo(name = "is_zero_proof")
    public String zero_proof = "0";

    @Ignore
    public String garnishQuantMetric;

    @Ignore
    public String garnishQuantValue;

    public static ArrayList<GarnishTable> getAllGarnish(JsonElement jsonElement) {
        ArrayList<GarnishTable> garnishModels = new ArrayList<>();
        if (jsonElement instanceof JsonArray) {
            JsonArray jsonArray = jsonElement.getAsJsonArray();
            for (int i = 0; i < jsonArray.size(); i++) {
                GarnishTable garnishModel = new GarnishTable();
                garnishModel.decodeJson(jsonArray.get(i).getAsJsonObject());
                garnishModels.add(garnishModel);
            }
        }
        return garnishModels;
    }

    private void decodeJson(JsonObject jsonObject) {
        id = Config.Companion.getJsonInt(jsonObject, "id");
        name = Config.Companion.getJsonString(jsonObject, "name");
        garnishSponsor = Config.Companion.getJsonString(jsonObject, "garnishSponsor");
        if (garnishSponsor.equalsIgnoreCase("")) {
            garnishSponsor = "none";
        }
        garnishSponsorImage = Config.Companion.getJsonString(jsonObject, "garnishSponsorImage");
        if (garnishSponsorImage.equalsIgnoreCase("")) {
            garnishSponsorImage = "none";
        }
        addedByAdminId = Config.Companion.getJsonInt(jsonObject, "addedByAdminId");
        lastModifiedByAdminId = Config.Companion.getJsonInt(jsonObject, "lastModifiedByAdminId");
        created = Config.Companion.getJsonString(jsonObject, "created");
        updated = Config.Companion.getJsonString(jsonObject, "updated");
        zero_proof = Config.Companion.getJsonString(jsonObject, "is_zero_proof");
    }

    public GarnishTable() {}

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(this.id);
        dest.writeString(this.name);
        dest.writeString(this.garnishSponsor);
        dest.writeString(this.garnishSponsorImage);
        dest.writeInt(this.addedByAdminId);
        dest.writeInt(this.lastModifiedByAdminId);
        dest.writeString(this.created);
        dest.writeString(this.updated);
        dest.writeString(this.quantity);
        dest.writeString(this.garnishQuantMetric);
        dest.writeString(this.zero_proof);
    }

    protected GarnishTable(Parcel in) {
        this.id = in.readInt();
        this.name = in.readString();
        this.garnishSponsor = in.readString();
        this.garnishSponsorImage = in.readString();
        this.addedByAdminId = in.readInt();
        this.lastModifiedByAdminId = in.readInt();
        this.created = in.readString();
        this.updated = in.readString();
        this.quantity = in.readString();
        this.garnishQuantMetric = in.readString();
        this.zero_proof = in.readString();
    }

    public static final Creator<GarnishTable> CREATOR = new Creator<GarnishTable>() {
        @Override
        public GarnishTable createFromParcel(Parcel source) {
            return new GarnishTable(source);
        }

        @Override
        public GarnishTable[] newArray(int size) {
            return new GarnishTable[size];
        }
    };
}