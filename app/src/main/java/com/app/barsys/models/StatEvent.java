package com.app.barsys.models;

import java.util.ArrayList;

public class StatEvent {

    public int id;
    public int fkRecipeDisp;
    public int fkCustomRecipeDisp;
    public int fkSponsorId;
    public int fkPublishedBy;
    public int fkSessionId;
    public int isMixologistCurated;
    public int fkMixologistUserId;
    public String addedTime;
    public int isRecommended;
    public int addedDay;
    public int addedMonth;
    public int addedYear;
    public int isLike;
    public int completedMakeProcess;
    public String deviceId;
    public int isCreateScreenRecipe;
    public int fkCuratedRecipeDisp;
    public ArrayList<StatEventIngredients> stat_user_event_like_ingredient = new ArrayList<>();
    public ArrayList<StatEventIngredients> stat_user_event_view_ingredient = new ArrayList<>();
    public ArrayList<StatEventIngredients> stat_user_event_make_ingredient = new ArrayList<>();

    public StatEvent(int id, int fkRecipeDisp, int fkCustomRecipeDisp, int fkSponsorId, int fkPublishedBy,
                     int fkSessionId, int isMixologistCurated, int fkMixologistUserId, String addedTime,
                     int isRecommended, int addedDay, int addedMonth, int addedYear, int isLike,
                     ArrayList<StatEventIngredients> stat_user_event_like_ingredient) {
        this.id = id;
        this.fkRecipeDisp = fkRecipeDisp;
        this.fkCustomRecipeDisp = fkCustomRecipeDisp;
        this.fkSponsorId = fkSponsorId;
        this.fkPublishedBy = fkPublishedBy;
        this.fkSessionId = fkSessionId;
        this.isMixologistCurated = isMixologistCurated;
        this.fkMixologistUserId = fkMixologistUserId;
        this.addedTime = addedTime;
        this.isRecommended = isRecommended;
        this.addedDay = addedDay;
        this.addedMonth = addedMonth;
        this.addedYear = addedYear;
        this.isLike = isLike;
        this.stat_user_event_like_ingredient = stat_user_event_like_ingredient;
    }

    public StatEvent(int id, int fkRecipeDisp, int fkCustomRecipeDisp, int fkSponsorId, int fkPublishedBy,
                     int fkSessionId, int isMixologistCurated, int fkMixologistUserId, String addedTime,
                     int isRecommended, int addedDay, int addedMonth, int addedYear, int isLike,
                     ArrayList<StatEventIngredients> stat_user_event_view_ingredient, int event) {
        this.id = id;
        this.fkRecipeDisp = fkRecipeDisp;
        this.fkCustomRecipeDisp = fkCustomRecipeDisp;
        this.fkSponsorId = fkSponsorId;
        this.fkPublishedBy = fkPublishedBy;
        this.fkSessionId = fkSessionId;
        this.isMixologistCurated = isMixologistCurated;
        this.fkMixologistUserId = fkMixologistUserId;
        this.addedTime = addedTime;
        this.isRecommended = isRecommended;
        this.addedDay = addedDay;
        this.addedMonth = addedMonth;
        this.addedYear = addedYear;
        this.isLike = isLike;
        this.stat_user_event_view_ingredient = stat_user_event_view_ingredient;
    }

    public StatEvent(int id, int fkCuratedRecipeDisp, int fkCustomRecipeDisp, int fkSponsorId, int fkPublishedBy,
                     int fkSessionId, int isMixologistCurated, int fkMixologistUserId, String addedTime,
                     int isRecommended, int addedDay, int addedMonth, int addedYear, int isLike, int completedMakeProcess,
                     String deviceId, int isCreateScreenRecipe, ArrayList<StatEventIngredients> stat_user_event_make_ingredient) {
        this.id = id;
        this.fkCustomRecipeDisp = fkCustomRecipeDisp;
        this.fkSponsorId = fkSponsorId;
        this.fkPublishedBy = fkPublishedBy;
        this.fkSessionId = fkSessionId;
        this.isMixologistCurated = isMixologistCurated;
        this.fkMixologistUserId = fkMixologistUserId;
        this.addedTime = addedTime;
        this.isRecommended = isRecommended;
        this.addedDay = addedDay;
        this.addedMonth = addedMonth;
        this.addedYear = addedYear;
        this.isLike = isLike;
        this.completedMakeProcess = completedMakeProcess;
        this.deviceId = deviceId;
        this.isCreateScreenRecipe = isCreateScreenRecipe;
        this.fkCuratedRecipeDisp = fkCuratedRecipeDisp;
        this.stat_user_event_make_ingredient = stat_user_event_make_ingredient;
    }
}
