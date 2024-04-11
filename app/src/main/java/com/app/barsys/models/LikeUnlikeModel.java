package com.app.barsys.models;

public class LikeUnlikeModel {

    // isLike = 1 (Liked)
    // isLike = 0 (unliked)

    public int fkCuratedRecipeDisp;
    public int fkCustomRecipeDisp;
    public int isLike;

    public LikeUnlikeModel(int fkCuratedRecipeDisp, int fkCustomRecipeDisp, int isLike) {
        this.fkCuratedRecipeDisp = fkCuratedRecipeDisp;
        this.fkCustomRecipeDisp = fkCustomRecipeDisp;
        this.isLike = isLike;
    }
}
