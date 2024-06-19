package com.app.barsys.models;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;

import com.app.barsys.utils.Config;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.util.ArrayList;

public class StatEventIngredients implements Parcelable {

    public int id;
    public int fkUserEventId;
    public int fkIngredientBase;
    public double baseQuantValue;
    public String baseQuantMetric;
    public int fkIngredientMixer;
    public double mixerQuantValue;
    public String mixerQuantMetric;
    public int fkIngredientGarnish;
    public double garnishQuantValue;
    public String garnishQuantMetric;
    public int fkSponsorId;
    public int fkPublishedBy;
    public int fkBarsysCuratedBrand;
    public int fkUserNewBrand;
    public int completedPourProcess;
    public int fkNewIngredientBase;
    public int fkNewIngredientGarnish;
    public int fkNewIngredientMixer;
    public int isLike;

    public StatEventIngredients(int id, int fkUserEventId, int fkIngredientBase, double baseQuantValue,
                                String baseQuantMetric, int fkIngredientMixer, double mixerQuantValue, String mixerQuantMetric,
                                int fkIngredientGarnish, double garnishQuantValue, String garnishQuantMetric, int fkSponsorId,
                                int fkPublishedBy, int fkNewIngredientBase, int fkNewIngredientGarnish, int fkNewIngredientMixer,
                                int isLike, int fkBarsysCuratedBrand, int fkUserNewBrand, int completedPourProcess) {
        this.id = id;
        this.fkUserEventId = fkUserEventId;
        this.fkIngredientBase = fkIngredientBase;
        this.baseQuantValue = baseQuantValue;
        this.baseQuantMetric = baseQuantMetric;
        this.fkIngredientMixer = fkIngredientMixer;
        this.mixerQuantValue = mixerQuantValue;
        this.mixerQuantMetric = mixerQuantMetric;
        this.fkIngredientGarnish = fkIngredientGarnish;
        this.garnishQuantValue = garnishQuantValue;
        this.garnishQuantMetric = garnishQuantMetric;
        this.fkSponsorId = fkSponsorId;
        this.fkPublishedBy = fkPublishedBy;
        this.fkBarsysCuratedBrand = fkBarsysCuratedBrand;
        this.fkUserNewBrand = fkUserNewBrand;
        this.completedPourProcess = completedPourProcess;
        this.fkNewIngredientBase = fkNewIngredientBase;
        this.fkNewIngredientGarnish = fkNewIngredientGarnish;
        this.fkNewIngredientMixer = fkNewIngredientMixer;
        this.isLike = isLike;
    }

    protected StatEventIngredients(Parcel in) {
        id = in.readInt();
        fkUserEventId = in.readInt();
        fkIngredientBase = in.readInt();
        baseQuantValue = in.readDouble();
        baseQuantMetric = in.readString();
        fkIngredientMixer = in.readInt();
        mixerQuantValue = in.readDouble();
        mixerQuantMetric = in.readString();
        fkIngredientGarnish = in.readInt();
        garnishQuantValue = in.readDouble();
        garnishQuantMetric = in.readString();
        fkSponsorId = in.readInt();
        fkPublishedBy = in.readInt();
        fkBarsysCuratedBrand = in.readInt();
        fkUserNewBrand = in.readInt();
        completedPourProcess = in.readInt();
        fkNewIngredientBase = in.readInt();
        fkNewIngredientGarnish = in.readInt();
        fkNewIngredientMixer = in.readInt();
        isLike = in.readInt();
    }

    public StatEventIngredients() {

    }

    public static ArrayList<StatEventIngredients> getAllStateEventIngredients(JsonElement jsonElement) {
        ArrayList<StatEventIngredients> curatedIngredientsBaseModels = new ArrayList<>();
        if (jsonElement instanceof JsonArray) {
            JsonArray jsonArray = jsonElement.getAsJsonArray();
            for (int i = 0; i < jsonArray.size(); i++) {
                StatEventIngredients curatedIngredientsBaseModel = new StatEventIngredients();
                curatedIngredientsBaseModel.decodeJson(jsonArray.get(i).getAsJsonObject());
                curatedIngredientsBaseModels.add(curatedIngredientsBaseModel);
            }
        }
        return curatedIngredientsBaseModels;
    }

    public void decodeJson(JsonObject jsonObject) {
        id = Config.Companion.getJsonInt(jsonObject, "id");
        fkUserEventId = Config.Companion.getJsonInt(jsonObject, "fkUserEventId");
        fkIngredientBase = Config.Companion.getJsonInt(jsonObject, "fkIngredientBase");
        baseQuantValue = Config.Companion.getJsonDouble(jsonObject, "baseQuantValue");
        mixerQuantValue = Config.Companion.getJsonDouble(jsonObject, "mixerQuantValue");
        garnishQuantValue = Config.Companion.getJsonDouble(jsonObject, "garnishQuantValue");
        baseQuantMetric = Config.Companion.getJsonString(jsonObject, "baseQuantMetric");
        mixerQuantMetric = Config.Companion.getJsonString(jsonObject, "mixerQuantMetric");
        fkIngredientMixer = Config.Companion.getJsonInt(jsonObject, "fkIngredientMixer");
        fkIngredientGarnish = Config.Companion.getJsonInt(jsonObject, "fkIngredientGarnish");
        fkSponsorId = Config.Companion.getJsonInt(jsonObject, "fkSponsorId");
        fkPublishedBy = Config.Companion.getJsonInt(jsonObject, "fkPublishedBy");
        fkBarsysCuratedBrand = Config.Companion.getJsonInt(jsonObject, "fkBarsysCuratedBrand");
        fkUserNewBrand = Config.Companion.getJsonInt(jsonObject, "fkUserNewBrand");
        completedPourProcess = Config.Companion.getJsonInt(jsonObject, "completedPourProcess");
        fkNewIngredientBase = Config.Companion.getJsonInt(jsonObject, "fkNewIngredientBase");
        fkNewIngredientGarnish = Config.Companion.getJsonInt(jsonObject, "fkNewIngredientGarnish");
        fkNewIngredientMixer = Config.Companion.getJsonInt(jsonObject, "fkNewIngredientMixer");
        isLike = Config.Companion.getJsonInt(jsonObject, "isLike");
        garnishQuantMetric = Config.Companion.getJsonString(jsonObject, "garnishQuantMetric");

    }

    public static final Creator<StatEventIngredients> CREATOR = new Creator<StatEventIngredients>() {
        @Override
        public StatEventIngredients createFromParcel(Parcel in) {
            return new StatEventIngredients(in);
        }

        @Override
        public StatEventIngredients[] newArray(int size) {
            return new StatEventIngredients[size];
        }
    };

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeInt(id);
        dest.writeInt(fkUserEventId);
        dest.writeInt(fkIngredientBase);
        dest.writeDouble(baseQuantValue);
        dest.writeString(baseQuantMetric);
        dest.writeInt(fkIngredientMixer);
        dest.writeDouble(mixerQuantValue);
        dest.writeString(mixerQuantMetric);
        dest.writeInt(fkIngredientGarnish);
        dest.writeDouble(garnishQuantValue);
        dest.writeString(garnishQuantMetric);
        dest.writeInt(fkSponsorId);
        dest.writeInt(fkPublishedBy);
        dest.writeInt(fkBarsysCuratedBrand);
        dest.writeInt(fkUserNewBrand);
        dest.writeInt(completedPourProcess);
        dest.writeInt(fkNewIngredientBase);
        dest.writeInt(fkNewIngredientGarnish);
        dest.writeInt(fkNewIngredientMixer);
        dest.writeInt(isLike);
    }
}
