package com.app.barsys.models;

import java.util.ArrayList;

public class PostRecipeModel {

    public int id;
    public String name;
    public String description;
    public String image;
    public int fkIngrediendGlass;
    public int fkIngredientIce;
    public int iceQuantValue;
    public String additionalInstrucutions;
    public int hasTags;
    public String tagName;
    public int hasNewTechnique;
    public String mixTechnique;
    public int fkNewTechnique;
    public int fkUserId;
    public int byMixologist;
    public int isPublic;
    public int isActive;
    public int fkVideoMapping;
    public String created;
    public String updated;
    public String authorName;
    public String is_zero_proof;
    public String is_barsys_360_recipe;
    public ArrayList<UserCuratedIngredientsBaseModel> custom_recipe_ingredient_base;
    public ArrayList<UserCuratedIngredientsGarnishModel> custom_recipe_ingredient_garnish;
    public ArrayList<UserCuratedMixersBaseModel> custom_recipe_ingredient_mixer;

    public PostRecipeModel(int id, String name, String description, String image,
                           int fkIngrediendGlass, int fkIngredientIce, int iceQuantValue,
                           String additionalInstrucutions, int hasTags, String tagName,
                           int hasNewTechnique, String mixTechnique, int fkNewTechnique, int fkUserId,
                           int byMixologist, int isActive, int isPublic, int fkVideoMapping,
                           ArrayList<UserCuratedIngredientsBaseModel> custom_recipe_ingredient_base,
                           ArrayList<UserCuratedIngredientsGarnishModel> custom_recipe_ingredient_garnish,
                           ArrayList<UserCuratedMixersBaseModel> custom_recipe_ingredient_mixer, String authorName,
                           String is_zero_proof, String is_barsys_360_recipe) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.image = image;
        this.fkIngrediendGlass = fkIngrediendGlass;
        this.fkIngredientIce = fkIngredientIce;
        this.iceQuantValue = iceQuantValue;
        this.additionalInstrucutions = additionalInstrucutions;
        this.fkVideoMapping = fkVideoMapping;
        this.hasTags = hasTags;
        this.tagName = tagName;
        this.hasNewTechnique = hasNewTechnique;
        this.mixTechnique = mixTechnique;
        this.fkNewTechnique = fkNewTechnique;
        this.byMixologist = byMixologist;
        this.isPublic = isPublic;
        this.isActive = isActive;
        this.fkUserId = fkUserId;
        this.custom_recipe_ingredient_base = custom_recipe_ingredient_base;
        this.custom_recipe_ingredient_garnish = custom_recipe_ingredient_garnish;
        this.custom_recipe_ingredient_mixer = custom_recipe_ingredient_mixer;
        this.authorName = authorName;
        this.is_zero_proof = is_zero_proof;
        this.is_barsys_360_recipe = is_barsys_360_recipe;
    }
}
