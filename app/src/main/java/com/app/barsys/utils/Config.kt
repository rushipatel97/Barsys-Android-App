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
import androidx.appcompat.app.AlertDialog
import com.app.barsys.database.AppDatabase
import com.app.barsys.models.CuratedIngredientsBaseModel
import com.app.barsys.models.CuratedMixersBaseModel
import com.app.barsys.models.RecipeModel
import com.devhoony.lottieproegressdialog.LottieProgressDialog
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import org.json.JSONObject
import java.text.Normalizer
import java.util.Locale

object Config {
    fun getJSONObject(jsonObject: JSONObject?, key: String?): JSONObject? {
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

    fun getJSONString(jsonObject: JSONObject?, key: String?): String {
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

    fun getPrefString(key: String?): String? {
        return AppPreferences.instance.pref!!.getString(key, "")
    }

    fun getPrefInt(key: String?): Int {
        return AppPreferences.instance.pref!!.getInt(key, 0)
    }

    fun getPrefBoolean(key: String?): Boolean {
        return AppPreferences.instance.pref!!.getBoolean(key, false)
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
        val f: Float
        f = if (unit == 1) {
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
        imm?.hideSoftInputFromWindow(view.windowToken, 0)
    }

    fun showDialogRating(context: Context) {
        val builder = AlertDialog.Builder(context)
        builder.setMessage("Please rate us and help you serve better")
            .setCancelable(false)
            .setPositiveButton("Ok") { dialog: DialogInterface, id: Int ->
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
            .setNegativeButton("Not Now") { dialog: DialogInterface, id: Int -> dialog.cancel() }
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

    fun customProgressBar(context: Activity?): LottieProgressDialog {
        val lottieProgressDialog = LottieProgressDialog(
            context!!, false,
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
            val tagsList = tag.split(",".toRegex()).dropLastWhile { it.isEmpty() }.toTypedArray()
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
                stringBuilder.append(recipeModels[i].curatedIngredientsBaseModels.get(j).name)
                    .append(", ")
            }
            for (j in arrayList2.indices) {
                recipeModels[i].curatedMixersBaseModels.add(arrayList2[j])
                stringBuilder.append(recipeModels[i].curatedMixersBaseModels.get(j).name)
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
}