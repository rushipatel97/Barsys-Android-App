package com.app.barsys.utils

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.DialogInterface
import android.content.Intent
import android.net.Uri
import android.util.TypedValue
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import com.app.barsys.R
import com.app.barsys.database.AppDatabase
import com.app.barsys.models.CuratedIngredientsBaseModel
import com.app.barsys.models.CuratedIngredientsGarnishModel
import com.app.barsys.models.CuratedMixersBaseModel
import com.app.barsys.models.RecipeModel
import com.app.barsys.models.UserCuratedIngredientsBaseModel
import com.app.barsys.models.UserCuratedMixersBaseModel
import com.app.barsys.models.UserRecipeModel
import com.devhoony.lottieproegressdialog.LottieProgressDialog
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import org.json.JSONObject
import java.text.Normalizer
import java.util.Locale

class Config {

    companion object {
        fun getJSONObject(jsonObject: JSONObject?, key: String): JSONObject? {
            return try {
                if (jsonObject == null || !jsonObject.has(key)) {
                    return null
                }
                if (!jsonObject.isNull(key)) {
                    jsonObject.getJSONObject(key)
                } else null
            } catch (e: Exception) {
                e.printStackTrace()
                null
            }
        }

        fun getJSONString(jsonObject: JSONObject?, key: String): String {
            return try {
                if (jsonObject == null || !jsonObject.has(key)) {
                    return ""
                }
                if (!jsonObject.isNull(key)) {
                    jsonObject.getString(key)
                } else ""
            } catch (e: Exception) {
                e.printStackTrace()
                ""
            }
        }

        fun getJsonObject(jsonObject: JsonObject?, key: String?): JsonObject? {
            return try {
                if (jsonObject == null || !jsonObject.has(key)) {
                    return null
                }
                if (jsonObject[key] != null) {
                    if (jsonObject[key] != null && !jsonObject[key].isJsonNull && jsonObject[key].asJsonObject != null) {
                        return jsonObject[key].asJsonObject
                    }
                }
                null
            } catch (e: Exception) {
                e.printStackTrace()
                null
            }
        }

        fun getJsonArray(jsonObject: JsonObject?, key: String?): JsonArray? {
            return try {
                if (jsonObject == null || !jsonObject.has(key)) {
                    return null
                }
                if (jsonObject[key] != null) {
                    if (jsonObject[key] != null && !jsonObject[key].isJsonNull && jsonObject[key].asJsonArray != null) {
                        return jsonObject[key].asJsonArray
                    }
                }
                null
            } catch (e: Exception) {
                e.printStackTrace()
                null
            }
        }

        fun getJsonString(jsonObject: JsonObject?, key: String?): String {
            return try {
                if (jsonObject == null || !jsonObject.has(key)) {
                    return ""
                }
                if (jsonObject[key] != null) {
                    if (jsonObject[key] != null && !jsonObject[key].isJsonNull) {
                        return jsonObject[key].asString
                    }
                }
                ""
            } catch (e: Exception) {
                e.printStackTrace()
                ""
            }
        }

        fun getJsonLong(jsonObject: JsonObject?, key: String?): Long {
            return try {
                if (jsonObject == null || !jsonObject.has(key)) {
                    return 0
                }
                if (jsonObject[key] != null) {
                    if (jsonObject[key] != null && !jsonObject[key].isJsonNull) {
                        return jsonObject[key].asLong
                    }
                }
                0
            } catch (e: Exception) {
                e.printStackTrace()
                0
            }
        }

        fun getJsonInt(jsonObject: JsonObject?, key: String?): Int {
            return try {
                if (jsonObject == null || !jsonObject.has(key)) {
                    return 0
                }
                if (!jsonObject[key].isJsonNull && jsonObject[key] != null && jsonObject[key].asString != null && !jsonObject[key].asString.equals(
                        "",
                        ignoreCase = true
                    )
                ) {
                    jsonObject[key].asString.toInt()
                } else 0
            } catch (e: Exception) {
                e.printStackTrace()
                0
            }
        }

        fun getJsonBoolean(jsonObject: JsonObject?, key: String?): Boolean {
            return try {
                if (jsonObject == null || !jsonObject.has(key)) {
                    return false
                }
                if (!jsonObject[key].isJsonNull && jsonObject[key] != null) {
                    jsonObject[key].asBoolean
                } else false
            } catch (e: Exception) {
                e.printStackTrace()
                false
            }
        }

        fun getJsonDouble(jsonObject: JsonObject?, key: String): Double {
            try {
                if (jsonObject == null || !jsonObject.has(key)) {
                    return 0.0
                }
                if (jsonObject.get(key) != null) {
                    if (!jsonObject.get(key).isJsonNull) {
                        return jsonObject.get(key).asString.toDouble()
                    }
                }
                return 0.0
            } catch (e: Exception) {
                e.printStackTrace()
                return 0.0
            }
        }

        fun setPrefString(key: String?, value: String?) {
            AppPreferences.instance.editor!!.putString(key, value).apply()
        }

        fun setPrefBoolean(key: String?, value: Boolean) {
            AppPreferences.instance.editor!!.putBoolean(key, value).apply()
        }

        fun setPrefInt(key: String?, value: Int) {
            AppPreferences.instance.editor!!.putInt(key, value).apply()
        }

        fun setPrefLong(key: String?, value: Long) {
            AppPreferences.instance.editor!!.putLong(key, value).apply()
        }

        fun getPrefString(key: String): String? {
            return AppPreferences.instance.pref!!.getString(key, "")
        }

        fun getPrefLong(key: String): Long? {
            return AppPreferences.instance.pref!!.getLong(key, 0)
        }

        fun getPrefInt(key: String?): Int {
            return AppPreferences.instance.pref!!.getInt(key, 0)
        }

        fun getPrefBoolean(key: String?): Boolean {
            return AppPreferences.instance.pref!!.getBoolean(key, false)
        }

        fun getPrefBooleanDefTrue(key: String?): Boolean {
            return AppPreferences.instance.pref!!.getBoolean(key, true)
        }

        fun getEditText(quantity: String?): String {
            var quantity = quantity ?: return "0"
            if (quantity.trim { it <= ' ' }.equals("", ignoreCase = true)) {
                return "0"
            }
            quantity = quantity.replace(",", "")
            val f = quantity.trim { it <= ' ' }.toFloat()
            return String.format("%.2f", f)
        }

        fun getMlToOZ(quantity: String): String {
            val unit = AppPreferences.instance.pref!!.getInt("unit", 1)
            val f: Float = if (unit == 1) {
                quantity.toFloat()
            } else {
                0.033814.toFloat() * quantity.toFloat()
            }
            return String.format("%.2f", f)
        }

        fun getOZToML(quantity: String?): String {
            var quantity = quantity ?: return "0"
            quantity = quantity.replace(",", ".")
            if (quantity.trim { it <= ' ' }.equals("", ignoreCase = true)) {
                return "0"
            }
            val f = (quantity.toFloat() * 29.5735).toFloat()
            return String.format("%.2f", f)
        }

        fun getMLFromOZ(quantity: String): String {
            return if (quantity.equals("25", ignoreCase = true)) {
                "750"
            } else {
                "1000"
            }
        }

        fun getOZToML2(quantity: String): String {
            val f = (quantity.toFloat() * 29.5735).toFloat()
            return String.format("%.0f", f)
        }

        fun addMinusToMLOZ(quantity: String?, isPlus: Boolean): String {
            var quantity = quantity ?: return "0"
            quantity = quantity.replace(",", ".")
            if (quantity.trim { it <= ' ' }.equals("", ignoreCase = true)) {
                return "0"
            }
            var f = quantity.toFloat()
            if (isPlus) {
                f = (f + 0.5).toFloat()
            } else {
                if ((f - 0.5).toFloat() > 0) {
                    f = (f - 0.5).toFloat()
                }
            }
            return String.format("%.2f", f)
        }

        fun hideKeyboard(activity: Activity) {
            val imm = activity.getSystemService(Activity.INPUT_METHOD_SERVICE) as InputMethodManager
            //Find the currently focused view, so we can grab the correct window token from it.
            var view = activity.currentFocus
            //If no view currently has focus, create a new one, just so we can grab a window token from it
            if (view == null) {
                view = View(activity)
            }
            imm.hideSoftInputFromWindow(view.windowToken, 0)
        }

        fun showDialogRating(context: Context) {
            val builder = AlertDialog.Builder(context)
            builder.setMessage("Please rate us and help you serve better")
                .setCancelable(false)
                .setPositiveButton("Ok") { dialog: DialogInterface, _: Int ->
                    dialog.cancel()
                    val appPackageName = context.packageName
                    try {
                        context.startActivity(
                            Intent(
                                Intent.ACTION_VIEW, Uri.parse(
                                    "market://details?id=$appPackageName"
                                )
                            )
                        )
                    } catch (anfe: ActivityNotFoundException) {
                        context.startActivity(
                            Intent(
                                Intent.ACTION_VIEW, Uri.parse(
                                    "https://play.google.com/store/apps/details?id=$appPackageName"
                                )
                            )
                        )
                    }
                }
                .setNegativeButton("Not Now") { dialog: DialogInterface, _: Int -> dialog.cancel() }
            val alert = builder.create()
            alert.show()
        }

        fun dpToPx(dp: Int, context: Context): Int {
            //   return (int) (dp * Resources.getSystem().getDisplayMetrics().density);
            return TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP,
                dp.toFloat(),
                context.resources.displayMetrics
            ).toInt()
        }

        fun getNormalizedString(text: String): String {
            var text = text
            text = text.replace("'", "")
            return Normalizer.normalize(text.lowercase(Locale.getDefault()), Normalizer.Form.NFD)
                .replace("[^\\p{ASCII}]".toRegex(), "")
        }

        fun customProgressBar(context: Activity): LottieProgressDialog {
            val lottieProgressDialog = LottieProgressDialog(
                context, false,
                null, null, null, null,
                LottieProgressDialog.SAMPLE_6, "Downloading data...", View.VISIBLE
            )
            lottieProgressDialog.show()
            return lottieProgressDialog
        }

        fun customProgressBar2(context: Activity?): LottieProgressDialog {
            val lottieProgressDialog = LottieProgressDialog(
                context!!, false,
                null, null, null, null,
                LottieProgressDialog.SAMPLE_5, "Updating Coaster", View.VISIBLE
            )
            lottieProgressDialog.show()
            return lottieProgressDialog
        }

        fun dismissCustomProgress(lottieProgressDialog: LottieProgressDialog?, context: Activity?) {
            if (context != null && !context.isDestroyed && lottieProgressDialog != null) {
                try {
                    lottieProgressDialog.dismiss()
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }

        fun getTagList(tag: String?, count: Int): String {
            if (tag != null && !tag.equals("", ignoreCase = true)) {
                val tagsList =
                    tag.split(",".toRegex()).dropLastWhile { it.isEmpty() }.toTypedArray()
                val stringBuilder = StringBuilder()
                for (i in tagsList.indices) {
                    if (count == i) {
                        break
                    }
                    if (tagsList.size == i + 1) {
                        stringBuilder.append(tagsList[i])
                    } else if (count == i + 1) {
                        stringBuilder.append(tagsList[i])
                    } else {
                        stringBuilder.append(tagsList[i]).append("  •  ")
                    }
                }
                return stringBuilder.toString()
            }
            return ""
        }

        fun getRecipes(context: Context, recipeModels: List<RecipeModel>): List<RecipeModel> {
            for (i in recipeModels.indices) {
                val stringBuilder = java.lang.StringBuilder()
                val arrayList: List<CuratedIngredientsBaseModel> =
                    AppDatabase.getDatabase(context)!!.curatedIngredientsBaseDao()!!.getAll(
                        recipeModels[i].id
                    )
                val arrayList2: List<CuratedMixersBaseModel> =
                    AppDatabase.getDatabase(context)!!.curatedIngredientsMixerDao()!!.getAll(
                        recipeModels[i].id
                    )
                for (j in arrayList.indices) {
                    recipeModels[i].curatedIngredientsBaseModels.add(arrayList[j])
                    stringBuilder.append(recipeModels[i].curatedIngredientsBaseModels[j].name)
                        .append(", ")
                }
                for (j in arrayList2.indices) {
                    recipeModels[i].curatedMixersBaseModels.add(arrayList2[j])
                    stringBuilder.append(recipeModels[i].curatedMixersBaseModels[j].name)
                        .append(", ")
                }
                var s = stringBuilder.toString().trim { it <= ' ' }
                if (s.endsWith(",")) {
                    s = s.substring(0, s.length - 1)
                }
                recipeModels[i].recipesIngredients = s
            }
            return recipeModels
        }

        fun getRecipe(context: Context, recipeModels: RecipeModel): RecipeModel {
            val stringBuilder = java.lang.StringBuilder()
            val arrayList: List<CuratedIngredientsBaseModel> =
                AppDatabase.getDatabase(context)!!.curatedIngredientsBaseDao()!!.getAll(
                    recipeModels.id
                )
            val arrayList2: List<CuratedMixersBaseModel> =
                AppDatabase.getDatabase(context)!!.curatedIngredientsMixerDao()!!.getAll(
                    recipeModels.id
                )
            for (j in arrayList.indices) {
                recipeModels.curatedIngredientsBaseModels.add(arrayList[j])
                stringBuilder.append(recipeModels.curatedIngredientsBaseModels[j].name)
                    .append(", ")
            }
            for (j in arrayList2.indices) {
                recipeModels.curatedMixersBaseModels.add(arrayList2[j])
                stringBuilder.append(recipeModels.curatedMixersBaseModels[j].name)
                    .append(", ")
            }
            var s = stringBuilder.toString().trim { it <= ' ' }
            if (s.endsWith(",")) {
                s = s.substring(0, s.length - 1)
            }
            recipeModels.recipesIngredients = s
            return recipeModels
        }

        fun getUserRecipes(
            context: Context?,
            recipeModels: List<UserRecipeModel>
        ): List<UserRecipeModel> {
            for (i in recipeModels.indices) {
                val stringBuilder = java.lang.StringBuilder()
                val arrayList: List<UserCuratedIngredientsBaseModel> = AppDatabase.getDatabase(
                    context!!
                )!!.userCuratedIngredientsBaseDao().getAll(recipeModels[i].id)
                val arrayList2: List<UserCuratedMixersBaseModel> = AppDatabase.getDatabase(
                    context
                )!!.userCuratedMixerBaseDao().getAll(recipeModels[i].id)
                for (j in arrayList.indices) {
                    recipeModels[i].userCuratedIngredientsBaseModels.add(arrayList[j])
                    stringBuilder.append(recipeModels[i].userCuratedIngredientsBaseModels.get(j).name)
                        .append(", ")
                }
                for (j in arrayList2.indices) {
                    recipeModels[i].userCuratedMixersBaseModels.add(arrayList2[j])
                    stringBuilder.append(recipeModels[i].userCuratedMixersBaseModels.get(j).name)
                        .append(", ")
                }
                var s = stringBuilder.toString().trim { it <= ' ' }
                if (s.endsWith(",")) {
                    s = s.substring(0, s.length - 1)
                }
                recipeModels[i].recipesIngredients = s
            }
            return recipeModels
        }

        fun getMixologistRecipe(
            context: Context,
            recipeModels: List<UserRecipeModel>
        ): List<UserRecipeModel> {
            for (recipeModel in recipeModels) {
                val stringBuilder = StringBuilder()

                recipeModel.userCuratedIngredientsBaseModels?.forEach { ingredientModel ->
                    val name = AppDatabase.getDatabase(context)!!.ingredientsDao()!!
                        .getName(ingredientModel.fkIngredientBase)
                    stringBuilder.append("$name, ")
                }

                recipeModel.userCuratedMixersBaseModels?.forEach { mixerModel ->
                    val name = AppDatabase.getDatabase(context)!!.mixersDao()!!
                        .getName(mixerModel.fkIngredientMixer)
                    stringBuilder.append("$name, ")
                }

                var s = stringBuilder.toString().trim()
                if (s.endsWith(",")) {
                    s = s.substring(0, s.length - 1)
                }
                recipeModel.recipesIngredients = s
            }
            return recipeModels
        }


        fun getNonRequiredGarnish(
            context: Context,
            recipeId: Int,
            isNotesTab: Boolean
        ): ArrayList<String>? {
            val garnishModels: List<CuratedIngredientsGarnishModel>? =
                AppDatabase.getDatabase(context)?.curatedIngredientsGarnishDao()
                    ?.getAllNotRequired(recipeId)
            val stringBuilder = java.lang.StringBuilder()
            val requiredUnits = java.lang.StringBuilder()
            for (i in garnishModels!!.indices) {
                val name: String = AppDatabase.getDatabase(context)?.garnishDao()?.getNameById(
                    garnishModels[i].fkIngredientGarnish
                )!!
                val quanity: Double =
                    AppDatabase.getDatabase(context)?.curatedIngredientsGarnishDao()
                        ?.getQuantValue(recipeId, garnishModels[i].fkIngredientGarnish)!!
                val metric: String = Constants.getMetricName(
                    AppDatabase.getDatabase(context)?.curatedIngredientsGarnishDao()
                        ?.garnishQuantMetric(recipeId, garnishModels[i].fkIngredientGarnish) as Int
                )
                if (i + 1 == garnishModels.size) {
                    stringBuilder.append(name)
                    requiredUnits.append(Math.round(quanity).toInt()).append(" ").append(metric)
                } else {
                    if (isNotesTab) {
                        stringBuilder.append(name).append(", ")
                    } else {
                        stringBuilder.append(name).append("\n")
                    }
                    requiredUnits.append(Math.round(quanity).toInt()).append(" ").append(metric)
                        .append("\n")
                }
            }
            val response = ArrayList<String>()
            response.add(stringBuilder.toString())
            response.add(requiredUnits.toString())
            return response
        }

        fun setMixTechnique(value: String?, shakenTextTextView: TextView) {
            if (value == null || value.equals("", ignoreCase = true)) {
                shakenTextTextView.visibility = View.GONE
                return
            }
            if (value.equals("1", ignoreCase = true)) {
                shakenTextTextView.text = "Shaken"
            } else if (value.equals("2", ignoreCase = true)) {
                shakenTextTextView.text = "Stirred"
            } else if (value.equals("3", ignoreCase = true)) {
                shakenTextTextView.text = "Stir with Ice and Strain"
            } else {
                shakenTextTextView.visibility = View.GONE
            }
        }

        fun setLikeDislike(likedByYou: Int, likeIv: ImageView) {
            if (likedByYou == 0) {
                likeIv.setImageResource(R.drawable.heart_crowd_fav)
            } else {
                likeIv.setImageResource(R.drawable.heart_red_header_icon)
            }
        }
    }
}