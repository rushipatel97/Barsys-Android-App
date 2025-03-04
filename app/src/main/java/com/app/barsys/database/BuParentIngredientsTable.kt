package com.app.barsys.database
import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.app.barsys.utils.Config
import com.google.gson.JsonArray
import com.google.gson.JsonElement
import com.google.gson.JsonObject

@Entity(tableName = "bu_parent_ingredients")
class BuParentIngredientsModel {

    @PrimaryKey
    var id = 0

    @ColumnInfo(name = "category_name")
    var category_name: String? = null

    @ColumnInfo(name = "ingredient_category_id")
    var ingredient_category_id: Int = 0

    @ColumnInfo(name = "name")
    var name: String? = null

    @ColumnInfo(name = "is_perishable")
    var perishable: Boolean? = null

    companion object {
        fun getAllBuParentIngredients(jsonElement: JsonElement): ArrayList<BuParentIngredientsModel>? {
            val getAllBuParentIngredients = ArrayList<BuParentIngredientsModel>()
            if (jsonElement is JsonArray) {
                val jsonArray = jsonElement.getAsJsonArray()
                for (i in 0 until jsonArray.size()) {
                    val buParentIngredientsModel = BuParentIngredientsModel()
                    buParentIngredientsModel.decodeJson(jsonArray[i].asJsonObject)
                    getAllBuParentIngredients.add(buParentIngredientsModel)
                }
            }
            return getAllBuParentIngredients
        }
    }

    private fun decodeJson(jsonObject: JsonObject) {
        id = Config.getJsonInt(jsonObject, "id")
        category_name = Config.getJsonString(jsonObject, "category_name")
        ingredient_category_id = Config.getJsonInt(jsonObject, "ingredient_category_id")
        name = Config.getJsonString(jsonObject, "name")
        perishable = Config.getJsonBoolean(jsonObject, "is_perishable")
    }

}