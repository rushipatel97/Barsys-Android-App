package com.app.barsys.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.app.barsys.models.RecipeModel

@Dao
interface RecipeDao {
    @get:Query("SELECT COUNT(*) FROM receipe")
    val count: Int

    @get:Query("SELECT * FROM receipe ORDER BY name ASC")
    val all: List<RecipeModel>

    @Query("SELECT * FROM receipe ORDER BY name ASC LIMIT 50 OFFSET :offset")
    fun getAllLimit(offset: Int): List<RecipeModel>

    @Query("SELECT * FROM receipe where LOWER(name) LIKE :name ORDER BY name ASC LIMIT 50 OFFSET :offset")
    fun getAllSearch(name: String, offset: Int): List<RecipeModel>

    @Query("SELECT * FROM receipe where slug = :slug")
    fun getFromSlug(slug: String): RecipeModel

    // @Query("SELECT * FROM receipe WHERE LOWER(name) LIKE :name OR LOWER(recipesIngredients) LIKE :name ORDER BY name ASC LIMIT 50 OFFSET :offset")
    @Query("SELECT * FROM receipe WHERE LOWER(name) LIKE :name OR LOWER(recipesIngredients) LIKE :name OR :name = '' ORDER BY CASE WHEN :name = '' THEN name ELSE NULL END, name ASC LIMIT 100 OFFSET :offset")

    fun getAllSearchWithIngredient(name: String, offset: Int): List<RecipeModel>

    @Query("SELECT * FROM receipe where id = :id1")
    fun getAllById(id1: Int): List<RecipeModel>

    @Query("SELECT fkPublishedBy FROM receipe where id = :id")
    fun getPublishedBy(id: Int): Int

    @Query("SELECT * FROM receipe where fkPublishedBy = :id")
    fun getAllByBrandId(id: Int): List<RecipeModel>

    @Query("SELECT * FROM receipe where fkPublishedBy = :id LIMIT 5")
    fun getAllByBrandIdLimit5(id: Int): List<RecipeModel>

    @Query("SELECT * FROM receipe where fkPublishedBy = :id LIMIT 5")
    fun getAllByBrandIdLimit5ASC(id: Int): List<RecipeModel>

    @Query("SELECT * FROM receipe where id IN (:ids)")
    fun getAllById(ids: List<Int>): List<RecipeModel>

    @Query("SELECT * FROM receipe where id IN (:ids) LIMIT 5")
    fun getAllByIdLimit(ids: List<Int>): List<RecipeModel>

    @Query("SELECT * FROM receipe where id IN (:ids) LIMIT :limit")
    fun getAllById(ids: List<Int>, limit: Int): List<RecipeModel>

    @Query("SELECT * FROM receipe where id IN (:ids) ORDER BY name ASC")
    fun getAllByIdAsc(ids: List<Int>): List<RecipeModel>

    @Query("SELECT * FROM receipe where id IN (:ids) ORDER BY name DESC")
    fun getAllByIdDsc(ids: List<Int>): List<RecipeModel>

    @Query("SELECT * FROM receipe where id IN (:ids) LIMIT 5")
    fun getAllByIdLimit5(ids: List<Int>): List<RecipeModel>

    @get:Query("SELECT * FROM receipe where fkPublishedBy != 0 LIMIT 7")
    val recipeForBrand: List<RecipeModel>

    @Query("SELECT * FROM receipe where fkPublishedBy In (:ids) LIMIT 7")
    fun getRecipesForBrandIds(ids: List<Int>): List<RecipeModel>

    @Query("SELECT * FROM receipe where fkPublishedBy != 0 AND fkPublishedBy NOT IN (:ids)")
    fun getAllRecipeForBrand(ids: List<Int>): List<RecipeModel>

    @get:Query("SELECT * FROM receipe where fkPublishedBy != 0")
    val allRecipeForBrand: List<RecipeModel>

    @get:Query("SELECT * FROM receipe ORDER BY likecount, makecount DESC LIMIT 6")
    val crowdFav: List<RecipeModel>

    @get:Query("SELECT * FROM receipe ORDER BY likecount, makecount DESC")
    val allCrowdFav: List<RecipeModel>

    @get:Query("SELECT * FROM receipe ORDER BY likecount DESC LIMIT 6")
    val popularCocktails: List<RecipeModel>

    @get:Query("SELECT * FROM receipe ORDER BY likecount DESC")
    val allPopularCocktails: List<RecipeModel>

    @get:Query("SELECT * FROM receipe ORDER BY makecount DESC LIMIT 6")
    val communityMaking: List<RecipeModel>

    @get:Query("SELECT * FROM receipe ORDER BY makecount DESC")
    val allCommunityMaking: List<RecipeModel>

    @get:Query("Select * from receipe where tagName LIKE '%Winter%' LIMIT 6")
    val winterCocktails: List<RecipeModel>

    @get:Query("Select * from receipe where tagName LIKE '%Winter%'")
    val allWinterCocktails: List<RecipeModel>

    @get:Query("Select * from receipe where tagName LIKE '%Strong%' LIMIT 6")
    val strongCocktails: List<RecipeModel>

    @get:Query("Select * from receipe where tagName LIKE '%Strong%'")
    val allStrongCocktails: List<RecipeModel>

    @Query("SELECT * FROM receipe where (fkPublishedBy IN (:ids)) AND (fkPublishedBy != :fkPublishedBy) LIMIT 5")
    fun getAllByBrandId(ids: List<Int>, fkPublishedBy: Int): List<RecipeModel>

    @Query("SELECT * FROM receipe where tagName LIKE :tagName")
    fun getAllByTags(tagName: String): List<RecipeModel>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insert(recipeModel: RecipeModel)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertAll(recipeModel: ArrayList<RecipeModel>)

    @Query("DELETE FROM receipe")
    fun deleteAll()

    @Query("SELECT * FROM receipe where id = :id")
    fun getFromId(id: Int): RecipeModel

    @Query("SELECT isLikedByYou FROM receipe where id = :id")
    fun getLikeById(id: Int): Int

    @Query("SELECT * FROM receipe where name = :name")
    fun getFromName(name: String): RecipeModel

    @Delete
    fun delete(recipeModel: RecipeModel)

    @Update
    fun update(recipeModel: RecipeModel)

    @Update
    fun update(recipeModel: List<RecipeModel>)

    @Query("UPDATE receipe SET isLikedByYou = :isLikedBy WHERE id = :id")
    fun update(id: Int, isLikedBy: Int)
}
