package com.app.barsys.database

import com.app.barsys.dao.IngredientsDao

import android.content.Context
import androidx.room.Room
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class FrequentlyUsedIngredientsRepository(context: Context) {

    private val db = Room.databaseBuilder(context, AppDatabase::class.java, "app_database")
        .build()

    private val dao = db.frequentlyUsedIngredientsDao()

    suspend fun saveIngredientArray(ingredientArray: List<FrequentlyUsedIngredientsModel>) {
        withContext(Dispatchers.IO) {
            ingredientArray.forEach { ingredient ->
                val existingIngredient = getIngredientFromName(ingredient.name ?: "")
                if (existingIngredient != null) {
                    val updatedIngredient = existingIngredient.copy(
                        count = existingIngredient.count + (ingredient.count ?: 0),
                        dateAfterTwoMonths = ingredient.dateAfterTwoMonths ?: existingIngredient.dateAfterTwoMonths
                    )
                    dao.insertIngredients(updatedIngredient)
                } else {
                    val newIngredient = FrequentlyUsedIngredientsModel(
                        name = ingredient.name ?: "",
                        count = ingredient.count ?: 0,
                        createdAt = ingredient.createdAt ?: 0,
                        dateAfterTwoMonths = ingredient.dateAfterTwoMonths ?: 0
                    )
                    dao.insertIngredients(newIngredient)
                }
            }
        }
    }

    suspend fun getIngredientFromName(name: String): FrequentlyUsedIngredientsModel? {
        return withContext(Dispatchers.IO) {
            dao.getIngredientByName(name)
        }
    }

    suspend fun deleteIngredient(from: String): Boolean {
        return withContext(Dispatchers.IO) {
            val rowsDeleted = dao.deleteIngredientByName(from)
            rowsDeleted > 0
        }
    }
}
