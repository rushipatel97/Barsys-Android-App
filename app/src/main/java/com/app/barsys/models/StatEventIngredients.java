package com.app.barsys.models;

public class StatEventIngredients {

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
}
