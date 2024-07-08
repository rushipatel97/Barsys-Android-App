package com.app.barsys.models

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.app.barsys.utils.Config
import com.google.gson.JsonArray
import com.google.gson.JsonElement
import com.google.gson.JsonObject

data class MedyoDataModel(
    val items: List<Item>
)

data class Item(
    val itemId: String
)