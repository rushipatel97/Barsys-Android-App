package com.app.barsys.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.app.barsys.models.IngredientsBrand

@Dao
interface IngredientsBrandDao {
    @get:Query("SELECT * FROM ingredients_brand")
    val all: List<IngredientsBrand>

    @get:Query("SELECT * FROM ingredients_brand LIMIT 5")
    val allLimit: List<IngredientsBrand>

    @Query("SELECT * FROM ingredients_brand WHERE id IN (:ids)")
    fun getAll(ids: List<Int>): List<IngredientsBrand>

    @get:Query("SELECT * FROM ingredients_brand where isParentCompany != 1 ORDER BY brandName ASC")
    val allExceptParent: List<IngredientsBrand>

    @get:Query("SELECT * FROM ingredients_brand where isParentCompany != 1 ORDER BY brandName ASC LIMIT 5")
    val home: List<IngredientsBrand>

    @Query("SELECT * FROM ingredients_brand where id IN (:ids)")
    fun getByBrandIds(ids: List<Int>): List<IngredientsBrand>

    @Query("SELECT id FROM ingredients_brand WHERE brandName Like :name")
    fun getIngredient(name: String): List<Int>

    @Query("SELECT brandIcon FROM ingredients_brand WHERE id Like :id")
    fun getIcon(id: Int): String

    @Query("SELECT brandName FROM ingredients_brand WHERE id Like :id")
    fun getBrandName(id: Int): String

    @Query("SELECT id FROM ingredients_brand WHERE brandName LIKE :name")
    fun getBrandId(name: String): Int

    @Query("SELECT * FROM ingredients_brand WHERE id = :id")
    fun getIngredientById(id: Int): IngredientsBrand

    @Query("SELECT id FROM ingredients_brand WHERE parentCompanyName = :id")
    fun getIdsForParent(id: Int): List<Int>

    @Query("SELECT * FROM ingredients_brand WHERE parentCompanyName = :parentId AND id != :id")
    fun getIdsForParentExcept(parentId: Int, id: Int): List<IngredientsBrand>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insert(ingredients: IngredientsBrand)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertAll(ingredients: ArrayList<IngredientsBrand>)

    @Query("DELETE FROM ingredients_brand")
    fun deleteAll()

    @Delete
    fun delete(ingredients: IngredientsBrand)

    @Update
    fun update(ingredients: IngredientsBrand)
}
