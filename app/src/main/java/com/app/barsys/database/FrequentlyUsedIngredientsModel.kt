package com.app.barsys.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "frequently_used_ingredients")
data class FrequentlyUsedIngredientsModel(
    @PrimaryKey val name: String,
    val count: Int,
    val createdAt: Int,
    val dateAfterTwoMonths: Int
)