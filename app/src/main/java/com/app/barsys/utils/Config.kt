package com.app.barsys.utils

import android.app.Activity
import android.app.Dialog
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.DialogInterface
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.drawable.InsetDrawable
import android.net.Uri
import android.os.Bundle
import android.os.CountDownTimer
import android.text.Editable
import android.text.TextWatcher
import android.util.TypedValue
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.view.Window
import android.view.WindowManager
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.CheckBox
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import com.app.barsys.R
import com.app.barsys.activities.HomeActivity
import com.app.barsys.activities.PartyModeReadyToPour
import com.app.barsys.application.BarsysApplication
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.database.AppDatabase
import com.app.barsys.database.BuParentIngredientsModel
import com.app.barsys.database.PlayListsTable
import com.app.barsys.models.ActInfo
import com.app.barsys.models.CuratedIngredientsBaseModel
import com.app.barsys.models.CuratedIngredientsGarnishModel
import com.app.barsys.models.CuratedMixersBaseModel
import com.app.barsys.models.RecipeModel
import com.app.barsys.models.StationModel
import com.app.barsys.models.UserCuratedIngredientsBaseModel
import com.app.barsys.models.UserCuratedMixersBaseModel
import com.app.barsys.models.UserRecipeModel
import com.devhoony.lottieproegressdialog.LottieProgressDialog
import com.example.circularprogressbar.CircularProgressBar
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import org.json.JSONObject
import java.text.Normalizer
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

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

        fun getPrefLong(key: String): Long {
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

        fun getPrefStringDefValueNull(key: String): String? {
            return AppPreferences.instance.pref!!.getString(key, null)
        }

        fun remove(key: String?) {
            AppPreferences.instance.editor?.remove(key)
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
                val arrayList3: List<UserCuratedIngredientsBaseModel> =
                    AppDatabase.getDatabase(context)?.userCuratedIngredientsBaseDao()?.getAll(
                        recipeModels[i].id
                    )!!
                val arrayList4: List<UserCuratedMixersBaseModel> =
                    AppDatabase.getDatabase(context)?.userCuratedMixerBaseDao()?.getAll(
                        recipeModels[i].id
                    )!!
                for (j in arrayList3.indices) {
                    val curatedIngredientsBaseModel = CuratedIngredientsBaseModel()
                    curatedIngredientsBaseModel.id = arrayList3[j].id
                    curatedIngredientsBaseModel.name = arrayList3[j].name
                    curatedIngredientsBaseModel.fkIngredientBase = arrayList3[j].fkIngredientBase
                    curatedIngredientsBaseModel.baseQuantValue =
                        arrayList3[j].baseQuantValue?.toDouble()!!
                    recipeModels[i].curatedIngredientsBaseModels.add(curatedIngredientsBaseModel)
                    stringBuilder.append(recipeModels[i].curatedIngredientsBaseModels[j].name)
                        .append(", ")
                }
                for (j in arrayList4.indices) {
                    val curatedMixersBaseModel = CuratedMixersBaseModel()
                    curatedMixersBaseModel.id = arrayList4[j].id
                    curatedMixersBaseModel.name = arrayList4[j].name
                    curatedMixersBaseModel.fkIngredientMixer = arrayList4[j].fkIngredientMixer
                    curatedMixersBaseModel.mixerQuantValue = arrayList4[j].mixerQuantValue
                    recipeModels[i].curatedMixersBaseModels.add(curatedMixersBaseModel)
                    stringBuilder.append(recipeModels[i].curatedMixersBaseModels[j].name)
                        .append(", ")
                }
                if (arrayList.isNotEmpty() && arrayList2.isNotEmpty()) {
                    recipeModels[i].recipesIngredients = setRecipeIngredients(stringBuilder)
                } else {
                    recipeModels[i].recipesIngredients = setRecipeIngredients(stringBuilder)
                }
            }
            return recipeModels
        }

        private fun setRecipeIngredients(stringBuilder: StringBuilder): String {
            var s = stringBuilder.toString().trim { it <= ' ' }
            if (s.endsWith(",")) {
                s = s.substring(0, s.length - 1)
            }
            return s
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

        fun getUserRecipe(context: Context, userRecipeModels: UserRecipeModel): UserRecipeModel {
            val stringBuilder = java.lang.StringBuilder()
            val arrayList: List<UserCuratedIngredientsBaseModel> =
                AppDatabase.getDatabase(context)?.userCuratedIngredientsBaseDao()?.getAll(
                    userRecipeModels.id
                )!!
            val arrayList2: List<UserCuratedMixersBaseModel> =
                AppDatabase.getDatabase(context)?.userCuratedMixerBaseDao()?.getAll(
                    userRecipeModels.id
                )!!
            for (j in arrayList.indices) {
                userRecipeModels.userCuratedIngredientsBaseModels.add(arrayList[j])
                stringBuilder.append(userRecipeModels.userCuratedIngredientsBaseModels[j].name)
                    .append(", ")
            }
            for (j in arrayList2.indices) {
                userRecipeModels.userCuratedMixersBaseModels.add(arrayList2[j])
                stringBuilder.append(userRecipeModels.userCuratedMixersBaseModels[j].name)
                    .append(", ")
            }
            var s = stringBuilder.toString().trim { it <= ' ' }
            if (s.endsWith(",")) {
                s = s.substring(0, s.length - 1)
            }
            userRecipeModels.recipesIngredients = s
            return userRecipeModels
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

                val userCuratedIngredientsGarnishModels =
                    AppDatabase.getDatabase(context)?.userCuratedIngredientsGarnishDao()
                        ?.getAllById(recipeModels[i].id)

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

                if (!userCuratedIngredientsGarnishModels.isNullOrEmpty()) {
                    for (mixer in userCuratedIngredientsGarnishModels) {
                        if (mixer.requiredExtra == 1) {
                            stringBuilder.append(
                                AppDatabase.getDatabase(context)?.garnishDao()
                                    ?.getNameById(mixer.fkIngredientGarnish)
                            )
                                .append(", ")
                        }

                    }
                }


                var s = stringBuilder.toString().trim { it <= ' ' }
                if (s.endsWith(",")) {
                    s = s.substring(0, s.length - 1)
                }
                s = s.split(",").joinToString(", ") { word ->
                    word.trim().lowercase().replaceFirstChar {
                        if (it.isLowerCase()) it.titlecase() else it.toString()
                    }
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

                recipeModel.userCuratedIngredientsBaseModels.forEach { ingredientModel ->
                    val name = AppDatabase.getDatabase(context)!!.ingredientsDao()!!
                        .getName(ingredientModel.fkIngredientBase)
                    stringBuilder.append("$name, ")
                }

                recipeModel.userCuratedMixersBaseModels.forEach { mixerModel ->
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
        ): ArrayList<String> {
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
                        ?.garnishQuantMetric(recipeId, garnishModels[i].fkIngredientGarnish) ?: 0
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
                likeIv.setImageResource(R.drawable.heart_recipes)
            } else {
                likeIv.setImageResource(R.drawable.heart_recipes_like)
            }
        }

        fun openExitHostModeConfirmationDialog(context: Context) {
            val dialog = Dialog(context, R.style.CustomDialogStyle)
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
            dialog.setCancelable(false)
            dialog.setContentView(R.layout.dialog_host_exit_confirmation)

            val enterPinTv = dialog.findViewById<TextView>(R.id.enterPinTv)
            val cancelTv = dialog.findViewById<TextView>(R.id.cancelTv)

            enterPinTv.setOnClickListener {
                dialog.dismiss()
                openPassCodeExitDialog(context)
            }
            cancelTv.setOnClickListener {
                dialog.dismiss()
            }

            dialog.show()
        }

        fun openPassCodeExitDialog(context: Context) {
            val dialog = Dialog(context, R.style.CustomDialogStyle)
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
            dialog.setCancelable(false)
            dialog.setContentView(R.layout.dialog_enter_passcode)
            val nextTv = dialog.findViewById<TextView>(R.id.nextTv)
            val titleTextView = dialog.findViewById<TextView>(R.id.titleTextView)
            val subTitleTv = dialog.findViewById<TextView>(R.id.subTitleTv)
            val errorTv = dialog.findViewById<TextView>(R.id.errorTv)
            val backBtn = dialog.findViewById<ImageView>(R.id.backBtn)
            val editText1 = dialog.findViewById<EditTextBackEvent>(R.id.editText1)
            val editText2 = dialog.findViewById<EditTextBackEvent>(R.id.editText2)
            val editText3 = dialog.findViewById<EditTextBackEvent>(R.id.editText3)
            val editText4 = dialog.findViewById<EditTextBackEvent>(R.id.editText4)

            editText1.isCursorVisible = false
            editText2.isCursorVisible = false
            editText3.isCursorVisible = false
            editText4.isCursorVisible = false

            textWatcher(editText1, editText2, editText1, context)
            textWatcher(editText2, editText3, editText1, context)
            textWatcher(editText3, editText4, editText2, context)
            textWatcher(editText4, editText4, editText3, context)

            editTextBackKeyListener(editText2, editText1)
            editTextBackKeyListener(editText3, editText2)
            editTextBackKeyListener(editText4, editText3)

            titleTextView.text = "Exit Locked Screen mode?"
            subTitleTv.text = "Are you sure you would want to exit Locked screen mode?"
            nextTv.text = "Confirm"
            errorTv.text = "Incorrect Passcode. Try Again"


            nextTv.setOnClickListener {
                val editText1Str = editText1.text.toString().trim()
                val editText2Str = editText2.text.toString().trim()
                val editText3Str = editText3.text.toString().trim()
                val editText4Str = editText4.text.toString().trim()
                val finalStr = editText1Str + editText2Str + editText3Str + editText4Str

                editText1.backgroundTintList =
                    ColorStateList.valueOf(context.resources.getColor(R.color.white))
                editText1.setTextColor(context.resources.getColor(R.color.white))

                editText2.backgroundTintList =
                    ColorStateList.valueOf(context.resources.getColor(R.color.white))
                editText2.setTextColor(context.resources.getColor(R.color.white))

                editText3.backgroundTintList =
                    ColorStateList.valueOf(context.resources.getColor(R.color.white))
                editText3.setTextColor(context.resources.getColor(R.color.white))

                editText4.backgroundTintList =
                    ColorStateList.valueOf(context.resources.getColor(R.color.white))
                editText4.setTextColor(context.resources.getColor(R.color.white))
                errorTv.visibility = View.INVISIBLE

                if (finalStr.length >= 4) {
                    val hostModePassCode = getPrefString(Constants.hostModePassCode)

                    if (hostModePassCode.equals(finalStr)) {
                        setPrefString(Constants.hostModePassCode, "")
                        Commons.showMessage(context, "HostMode are Disabled!")
                        if (context is HomeActivity) {
                            context.checkCraftScreenLockButton()
                        }
                        if (context is PartyModeReadyToPour) {
                            context.checkLockIcon()
                        }
                        dialog.dismiss()
                    } else {
                        errorTv.visibility = View.VISIBLE
                        editText1.backgroundTintList =
                            ColorStateList.valueOf(context.resources.getColor(R.color.dark_red))
                        editText1.setTextColor(context.resources.getColor(R.color.dark_red))

                        editText2.backgroundTintList =
                            ColorStateList.valueOf(context.resources.getColor(R.color.dark_red))
                        editText2.setTextColor(context.resources.getColor(R.color.dark_red))

                        editText3.backgroundTintList =
                            ColorStateList.valueOf(context.resources.getColor(R.color.dark_red))
                        editText3.setTextColor(context.resources.getColor(R.color.dark_red))

                        editText4.backgroundTintList =
                            ColorStateList.valueOf(context.resources.getColor(R.color.dark_red))
                        editText4.setTextColor(context.resources.getColor(R.color.dark_red))
                    }

                } else {
                    Commons.showMessage(
                        context,
                        context.resources.getString(R.string.enter_valid_passcode)
                    )
                }
            }
            backBtn.setOnClickListener {
                dialog.dismiss()
            }

            dialog.show()
        }

        private fun textWatcher(
            editText: EditTextBackEvent,
            nextEditText: EditTextBackEvent,
            previousEditText: EditTextBackEvent,
            context: Context
        ) {
            editText.addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(
                    s: CharSequence,
                    start: Int,
                    count: Int,
                    after: Int
                ) {
                }

                override fun onTextChanged(s: CharSequence, start: Int, before: Int, count: Int) {
                    if (s.isEmpty()) {
                        // If text is empty, move focus to the previous EditText
                        previousEditText.requestFocus()
                        previousEditText.setSelection(previousEditText.text!!.length)
                    } else if (s.length > 1) {
                        if (nextEditText.text.toString() != s.toString()) {
                            // Save the new value
                            val newValue = s.subSequence(0, 1)
                            val oldValue = s.get(1)
                            // Remove the new value from the current EditText
                            editText.setText(newValue)
                            // Set the new value in the next EditText
                            nextEditText.setText(oldValue.toString())
                            nextEditText.setSelection(nextEditText.text!!.length)
                            nextEditText.requestFocus()
                            // Move cursor to the end of the text
                        }
                    }
                }

                override fun afterTextChanged(s: Editable) {
                }
            })
        }

        private fun editTextBackKeyListener(
            editText: EditTextBackEvent,
            previousEditText: EditTextBackEvent
        ) {
            editText.setOnKeyListener { _, keyCode, event ->
                if (event.action == KeyEvent.ACTION_DOWN && (keyCode == KeyEvent.KEYCODE_DEL || keyCode == KeyEvent.KEYCODE_CLEAR)) {
                    if (editText.text!!.isEmpty()) {
                        previousEditText.requestFocus()
                        return@setOnKeyListener true
                    }
                }
                false
            }
        }

        fun showCustomDialogForScreenInfo(anchor: View, context: Context, fromWhichScreen: Int) {
            // fromWhichScreen: 0=> Ready to Pour, 1=> myBar 2=> Station
            val dialog = Dialog(context)
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
            if (fromWhichScreen == 0 || fromWhichScreen == 1 || fromWhichScreen == 2 || fromWhichScreen == 3 || fromWhichScreen == 5) {
                dialog.setContentView(R.layout.dialog_screen_infor_layout)
            } else if (fromWhichScreen == 4) {
                dialog.setContentView(R.layout.dialog_create_custom_screen_info)
            }

            val pointOneTv = dialog.findViewById<TextView>(R.id.pointOneTv)
            val pointTwoTv = dialog.findViewById<TextView>(R.id.pointTwoTv)
            val pointThreeTv = dialog.findViewById<TextView>(R.id.pointThreeTv)
            val pointFourTv = dialog.findViewById<TextView>(R.id.pointFourTv)
            val pointFiveTv = dialog.findViewById<TextView>(R.id.pointFiveTv)
            val pointSixTv = dialog.findViewById<TextView>(R.id.pointSixTv)
            val tvIndentFive = dialog.findViewById<TextView>(R.id.tvIndentFive)
            val tvIndentSix = dialog.findViewById<TextView>(R.id.tvIndentSix)
            val pointThreeLayout = dialog.findViewById<LinearLayout>(R.id.pointThreeLayout)
            val pointFourLayout = dialog.findViewById<LinearLayout>(R.id.pointFourLayout)
            val pointFiveLayout = dialog.findViewById<LinearLayout>(R.id.pointFiveLayout)
            val pointSixLayout = dialog.findViewById<LinearLayout>(R.id.pointSixLayout)
            val triangleIv = dialog.findViewById<ImageView>(R.id.triangleIv)

            if (fromWhichScreen == 1) {
                pointOneTv.text = "Add base spirit and mixer to \"My Bar.\""
                pointTwoTv.text = "View cocktail recipes under \"Ready to Pour.\""
                pointThreeTv.text = "Select a cocktail and enjoy!"
            } else if (fromWhichScreen == 2) {
                pointOneTv.text = "Add ingredients to \"Stations.\""
                pointTwoTv.text = "View cocktail recipes under \"Ready to Pour.\""
                pointThreeTv.text = "Select a cocktail and enjoy!"
            } else if (fromWhichScreen == 3) {
                if (BarsysApplication.whichDeviceSelect == Constants.IS_BARSYS_360) {
                    pointOneTv.text = "Connect Barsys 360: Pair your device to access all features."
                    pointTwoTv.text =
                        "Clean & Flush: Use these options to keep your Barsys 360 clean and ready to use."
                    pointThreeTv.text = "System Reset: Restart to refresh settings."
                    pointFourTv.text = "Tutorials: View guides for using your Barsys 360."
                    pointFiveTv.text = "Station Menu: Add ingredients for drink crafting."
                    pointSixTv.text =
                        "Disconnect: Use this option to unpair your Barsys 360 when finished."
                    tvIndentFive.text = String.format("4. ")
                    tvIndentSix.text = String.format("5. ")
                    pointFourLayout.visibility = View.GONE
                    pointFiveLayout.visibility = View.VISIBLE
                    pointSixLayout.visibility = View.VISIBLE
                } else if (BarsysApplication.whichDeviceSelect == Constants.IS_BARSYS_COSTER) {
                    pointOneTv.text =
                        "Connect Coaster 2.0: Pair your coaster to unlock all features."
                    pointTwoTv.text = "Disconnect: Unpair the coaster when you're done using it."
                    pointThreeTv.text = "System Reset: Restart the coaster to refresh its settings."
                    pointFourTv.text =
                        "Tutorials: Access step-by-step guides for using the Coaster 2.0."
                    pointFiveTv.text =
                        "My Bar: Input and manage your ingredients for drink preparation."
                    tvIndentFive.text = String.format("4. ")
                    pointFourLayout.visibility = View.GONE
                    pointFiveLayout.visibility = View.VISIBLE
                    pointSixLayout.visibility = View.GONE
                }
            } else if (fromWhichScreen == 4) {
                /*val info = dialog.findViewById<TextView>(R.id.info)*/
                pointOneTv.text =
                    "Add Ingredients: Use new or existing ingredients from your Station or My Bar."
                pointTwoTv.text =
                    "Set Quantities: Adjust ingredient amounts to suit your preferences."
                pointThreeTv.text =
                    "Create Your Recipe: Mix ingredients to craft your custom drink."
                pointFourTv.text =
                    "Save Your Recipe: Swipe up and save your recipe with a unique name."
                pointFiveTv.text =
                    "Find Your Drink: Access saved recipes in “My Drinks” under Craft."
                pointFourLayout.visibility = View.VISIBLE
                pointFiveLayout.visibility = View.VISIBLE
                pointSixLayout.visibility = View.GONE
            } else if (fromWhichScreen == 5) {
                val titleTv = dialog.findViewById<TextView>(R.id.titleTv)
                titleTv.text = "Here you can select a mixlist for your party from either:"
                pointOneTv.text =
                    "Our ever growing list of Barsys cocktail starter kits curated especially for use with Barsys 360  for different moods and occasions."
                pointTwoTv.text =
                    "Your own personally curated mixlists from the 'My Mixlist' section (Mixlists that require more than 6 ingredients are incompatible with the Barsys 360 and will be inaccessible for Party Mode)."
                pointThreeLayout.visibility = View.GONE
            }

            val location = IntArray(2)
            anchor.getLocationOnScreen(location)
            val anchorX = location[0]
            val anchorY = location[1]

            val statusBarHeight =
                context.resources.getIdentifier("status_bar_height", "dimen", "android").let {
                    if (it > 0) context.resources.getDimensionPixelSize(it) else 0
                }

            val layoutParams = triangleIv.layoutParams as RelativeLayout.LayoutParams
            layoutParams.leftMargin = anchorX // Align triangle horizontally with the anchor
            triangleIv.layoutParams = layoutParams

            val windowParams = dialog.window?.attributes
            windowParams?.width = WindowManager.LayoutParams.WRAP_CONTENT
            windowParams?.height = WindowManager.LayoutParams.WRAP_CONTENT
            windowParams?.gravity = Gravity.TOP or Gravity.START // Position relative to the screen
            windowParams?.x = 15 // Center align with anchor
            windowParams?.y = anchorY - statusBarHeight + anchor.height // Place below the anchor
            dialog.window?.attributes = windowParams
            dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
            dialog.show()
        }

        fun set360RecipeAlert(context: Context, chkbox360: CheckBox, messageTxt: String) {
            Dialog(context).apply {
                setContentView(R.layout.errordialog_layout)
                val okBtn = findViewById<TextView>(R.id.okaybtn)
                val message = findViewById<TextView>(R.id.message)
                message.text = messageTxt
                window?.setBackgroundDrawableResource(android.R.color.transparent)
                val inset = InsetDrawable(
                    ResourcesCompat.getDrawable(
                        context.resources,
                        R.drawable.dialogbg,
                        null
                    ), 60
                )
                window!!.setBackgroundDrawable(inset)
                window?.setGravity(Gravity.CENTER)
                setCanceledOnTouchOutside(false)
                setCancelable(false)
                okBtn.setOnClickListener {
                    dismiss()
                    /*chkbox360.isChecked = false*/
                }
                show()
            }
        }

        fun getSevenDaysAfterDate(): Long {
            val cal: Calendar = Calendar.getInstance()
            cal.add(Calendar.DATE, +7)
            val date = cal.time
            val format = SimpleDateFormat("EEE MMM dd HH:mm:ss z yyyy", Locale.ENGLISH)
            val dateFormat = format.parse(date.toString())
            val millis = dateFormat!!.time
            return millis
        }

        fun set24HoursForOverPouring(): Long {
            val cal: Calendar = Calendar.getInstance()
            cal.add(Calendar.DATE, +1)
            val date = cal.time
            val format = SimpleDateFormat("EEE MMM dd HH:mm:ss z yyyy", Locale.ENGLISH)
            val dateFormat = format.parse(date.toString())
            val millis = dateFormat!!.time
            return millis
        }

        fun getCurrentTimeMillis(): Long {
            val cal: Calendar = Calendar.getInstance()
            cal.add(Calendar.DATE, 0)
            val date = cal.time
            val format = SimpleDateFormat("EEE MMM dd HH:mm:ss z yyyy", Locale.ENGLISH)
            val dateFormat = format.parse(date.toString())
            val millis = dateFormat!!.time
            return millis
        }

        fun getMillisFromTimeStamp(timeStamp: String?): Long {
            val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSSSS'Z'", Locale.getDefault())
            sdf.timeZone = TimeZone.getTimeZone("UTC")
            val date: Date? = sdf.parse(timeStamp!!)
            return date!!.time + (24 * 60 * 60 * 1000) //24 hours - client's
            /*return date!!.time + (60000)*/ //1 minute
            /*return date!!.time + (120000)*/ //2 minutes
            /*return date!!.time + (300000)*/ //5 minutes
            /*return date!!.time + (600000)*/ //10 minutes
            /*return date!!.time + (900000)*/ //15 minutes
            /*return date!!.time + (1800000)*/ //30 minutes
        }

        fun getCurrentMillisForUTC(): Long {
            val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSSSS'Z'", Locale.getDefault())
            sdf.timeZone = TimeZone.getTimeZone("UTC")
            val currentTime = Date()
            val formattedTime = sdf.format(currentTime)
            val parsedDate = sdf.parse(formattedTime)
            return parsedDate?.time ?: 0L
        }

        fun setCircularProgressBarProgressColour(
            context: Context,
            progressBar: CircularProgressBar,
            color: Int
        ) {
            progressBar.setColorProgress(
                ContextCompat.getColor(
                    context,
                    color
                )
            )
        }

        private var currentTimer: CountDownTimer? = null
        fun setCountDownTimer(textView: TextView, time: Long) {
            currentTimer?.cancel()
            currentTimer = null
            currentTimer = object : CountDownTimer(time, 1000) {
                override fun onTick(millisUntilFinished: Long) {
                    textView.text = String.format("00:%02d", (millisUntilFinished / 1000).toInt())
                }

                override fun onFinish() {
                    textView.text = "00:00"
                }
            }.start()
        }

        fun getWhichDeviceSelectFromStationName(stationName: String): Int? {
            when (stationName) {
                "Station A" -> return 1
                "Station B" -> return 2
                "Station C" -> return 3
                "Station D" -> return 4
                "Station E" -> return 5
                "Station F" -> return 6
            }
            return null
        }

        fun getWhichDeviceSelectFromStationId(stationId: Int): String? {
            when (stationId) {
                1 -> return "Station A"
                2 -> return "Station B"
                3 -> return "Station C"
                4 -> return "Station D"
                5 -> return "Station E"
                6 -> return "Station F"
            }
            return null
        }

        fun updateStations(context: Context, stationName: String) {
            val stationsList = AppDatabase.getDatabase(context)?.stationDao()?.all
            for (stationItem in stationsList!!) {
                if (stationItem.station_name ==
                    getWhichDeviceSelectFromStationName(stationName).toString()
                ) {
                    val stationModel = StationModel()
                    stationModel.quentity = 0.0
                    stationModel.id = stationItem.id
                    stationModel.fkUserId = stationItem.fkUserId
                    stationModel.ingredient = stationItem.ingredient
                    stationModel.device_name = stationItem.device_name
                    stationModel.station_name = stationItem.station_name
                    stationModel.type = stationItem.type
                    stationModel.updateQtydate = 0
                    (BaseActivity.activity as BaseActivity).updateStations(
                        BaseActivity.activity,
                        stationModel,
                        Constants.PutStations
                    )
                    break
                }
            }
        }

        fun deleteStations(context: Context, stationName: String) {
            val stationsList = AppDatabase.getDatabase(context)?.stationDao()?.all
            for (stationItem in stationsList!!) {
                if (stationItem.station_name ==
                    getWhichDeviceSelectFromStationName(stationName).toString()
                ) {
                    val stationModel = StationModel()
                    stationModel.id = stationItem.id
                    (BaseActivity.activity as BaseActivity).deleteStations(
                        BaseActivity.activity,
                        stationModel.id,
                        Constants.DeleteStations
                    )
                    break
                }
            }
        }

        fun View.hideKeyboard() {
            val inputMethodManager =
                context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            inputMethodManager.hideSoftInputFromWindow(windowToken, 0)
        }

        fun EditText.onDone(callback: () -> Unit) {
            imeOptions = EditorInfo.IME_ACTION_DONE
            maxLines = 1
            setOnEditorActionListener { _, actionId, _ ->
                if (actionId == EditorInfo.IME_ACTION_DONE) {
                    callback.invoke()
                }
                false
            }
        }

        /*fun getIndentationString(txt: String): String {
            //"abcd defg ijkl mnop"
            val str = " $txt"
            var indentations = 1
            var result = ""
            for (i in str.indices) {
                if (str[i] == ' ' && str[i] != indentations.toString()[0]) {
                    result += if (indentations != 1) {
                        "\n $indentations."
                    } else {
                        "$indentations."
                    }
                    indentations++
                } else {
                    result += str[i]
                }
            }
            return result
        }*/

        /*fun getIndentationString(txt: String): String {
            //"1.abcd 2.defg 3.ijkl 4.mnop"
            val str = " $txt"
            var indentations = 1
            var result = ""
            for (i in str.indices) {
                if (str[i] == ' ') {
                    result += "\n "
                    indentations++
                } else {
                    result += str[i]
                }
            }
            return result
        }*/

        fun startNewActivity(context: Context, cls: Class<out Any>, bundleParams: Bundle?) {
            val intent = Intent(context, cls)
            if (bundleParams != null) intent.putExtra(Constants.bundleParams, bundleParams)
            context.startActivity(intent)
        }

        fun updateButtonBackgrounds(context: Context, selectedIndex: Int, buttons: List<TextView>) {
            buttons.forEachIndexed { index, button ->
                val isSelected = index == selectedIndex
                val backgroundResource =
                    if (isSelected) R.drawable.capsule_shape_fill_round_corner else R.drawable.capsule_shape_gray_fill_round_corner_28
                val textColor =
                    if (isSelected) context.resources.getColor(R.color.black) else context.resources.getColor(
                        R.color.white
                    )
                button.setBackgroundResource(backgroundResource)
                button.setTextColor(textColor)
            }
        }

        fun getMixlistIngredientsSize(
            context: Context,
            userRecipeModels: ArrayList<UserRecipeModel>?,
            recipeModels: ArrayList<RecipeModel>?
        ): Int {
            val ingredientList by lazy { ArrayList<CuratedIngredientsBaseModel>() }
            val recipeList by lazy { ArrayList<RecipeModel>() }
            val userRecipeList by lazy { ArrayList<UserRecipeModel>() }

            if (!userRecipeModels.isNullOrEmpty()) {
                userRecipeList.addAll(userRecipeModels)
            }

            if (userRecipeList.isNotEmpty()) {
                for (ur in userRecipeList) {
                    val recipeModel = Constants.setCustomRecipeData(context, ur.id)
                    if (recipeModel == null) {
                        val rm = AppDatabase.getDatabase(context)?.recipeDao()?.getFromId(ur.id)
                        if (rm != null) {
                            rm.curatedIngredientsBaseModels =
                                AppDatabase.getDatabase(context)?.curatedIngredientsBaseDao()
                                    ?.getAll(rm.id) as ArrayList<CuratedIngredientsBaseModel>
                            rm.curatedMixersBaseModels =
                                AppDatabase.getDatabase(context)?.curatedIngredientsMixerDao()
                                    ?.getAll(rm.id) as ArrayList<CuratedMixersBaseModel>
                            recipeList.add(rm)
                        }
                    } else {
                        recipeList.add(recipeModel)
                    }
                }
            }

            if (!recipeModels.isNullOrEmpty()) {
                for (rm in recipeModels) {
                    val recipeModel =
                        AppDatabase.getDatabase(context)?.recipeDao()?.getFromId(rm.id)
                    if (recipeModel != null) {
                        recipeModel.id = rm.id
                        recipeModel.name = rm.name
                        recipeModel.curatedIngredientsBaseModels =
                            AppDatabase.getDatabase(context)?.curatedIngredientsBaseDao()
                                ?.getAll(rm.id) as ArrayList<CuratedIngredientsBaseModel>
                        recipeModel.curatedMixersBaseModels =
                            AppDatabase.getDatabase(context)?.curatedIngredientsMixerDao()
                                ?.getAll(rm.id) as ArrayList<CuratedMixersBaseModel>
                        recipeList.add(recipeModel)
                    }
                }
            }

            for (recipe in recipeList) {
                for (mixer in recipe.curatedMixersBaseModels) {
                    val curatedBaseModel = CuratedIngredientsBaseModel()
                    curatedBaseModel.name = mixer.name
                    curatedBaseModel.baseQuantValue = mixer.mixerQuantValue
                    curatedBaseModel.id = mixer.fkIngredientMixer
                    curatedBaseModel.brand = mixer.brand
                    curatedBaseModel.brandIcon = mixer.brandIcon
                    curatedBaseModel.recipeName.add(recipe.name)
                    recipe.curatedIngredientsBaseModels.add(curatedBaseModel)
                }
                for (ingredient in recipe.curatedIngredientsBaseModels) {
                    var isAlreadyInList = false
                    for (ing in ingredientList) {
                        if (ing.name == ingredient.name) {
                            ing.baseQuantValue += ingredient.baseQuantValue
                            ing.recipeName.addAll(ingredient.recipeName)
                            isAlreadyInList = true
                            break
                        }
                    }
                    if (!isAlreadyInList) {
                        ingredientList.add(ingredient)
                    }
                }
            }

            //check for child ingredients whose parent id is 0
            var isParentIdZero = false
            if (ingredientList.size <= 6) {
                outer@ for (ingr in ingredientList) {
                    val mixer =
                        AppDatabase.getDatabase(context)?.mixersDao()?.getIngredientsById(ingr.id)
                    if (mixer != null && mixer.parent_ingredient_id == 0) {
                        isParentIdZero = true
                        break@outer
                    }
                    val liqueur = AppDatabase.getDatabase(context)?.ingredientsDao()
                        ?.getIngredientById(ingr.id)
                    if (liqueur != null && liqueur.parent_ingredient_id == 0) {
                        isParentIdZero = true
                        break@outer
                    }
                }
            }

            return if (isParentIdZero) {
                7
            } else {
                ingredientList.size
            }
        }

        fun bluetoothOff(activity: Activity, cls: Class<out Any>) {
            val intent = Intent(activity.applicationContext, cls)
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            activity.applicationContext.startActivity(intent)
            activity.finishAffinity()
        }

        fun getMixologistRecipe(context: Context, recipeId: Int): RecipeModel {
            val recipeModel = RecipeModel()
            val userRecipeModel =
                AppDatabase.getDatabase(context)?.userRecipeDao()?.getById(recipeId)
            userRecipeModel?.let { urm ->
                recipeModel.id = urm.id
                recipeModel.name = urm.name
                recipeModel.authorName = urm.authorName
                recipeModel.isCustom = 1
                recipeModel.likedByYou = urm.likedByYou
                recipeModel.description = urm.description
                recipeModel.mixTechnique = urm.mixTechnique
                recipeModel.image = urm.image
                recipeModel.recipesIngredients = urm.recipesIngredients
                recipeModel.additionalInstrucutions = urm.additionalInstrucutions
                val userIngredients =
                    AppDatabase.getDatabase(context)?.userCuratedIngredientsBaseDao()
                        ?.getAll(recipeId)
                userIngredients?.let { uingre ->
                    for (item in uingre) {
                        val curatedIngredientsBaseModel = CuratedIngredientsBaseModel()
                        curatedIngredientsBaseModel.id = item.id
                        curatedIngredientsBaseModel.name = item.name
                        curatedIngredientsBaseModel.fkIngredientBase = item.fkIngredientBase
                        curatedIngredientsBaseModel.baseQuantMetric = item.baseQuantMetric
                        curatedIngredientsBaseModel.fkRecipeDisp = item.fkCustomRecipeDisp
                        curatedIngredientsBaseModel.baseQuantValue =
                            if (item.baseQuantValue.isNullOrEmpty()) 0.0 else item.baseQuantValue?.toDouble()!!
                        recipeModel.curatedIngredientsBaseModels.add(curatedIngredientsBaseModel)
                    }
                }
                val userMixers =
                    AppDatabase.getDatabase(context)?.userCuratedMixerBaseDao()?.getAll(recipeId)
                userMixers?.let { umxr ->
                    for (item in umxr) {
                        val curatedMixersBaseModel = CuratedMixersBaseModel()
                        curatedMixersBaseModel.id = item.id
                        curatedMixersBaseModel.name = item.name
                        curatedMixersBaseModel.fkIngredientMixer = item.fkIngredientMixer
                        curatedMixersBaseModel.mixerQuantMetric = item.mixerQuantMetric
                        curatedMixersBaseModel.fkRecipeDisp = item.fkCustomRecipeDisp
                        curatedMixersBaseModel.mixerQuantValue = item.mixerQuantValue
                        recipeModel.curatedMixersBaseModels.add(curatedMixersBaseModel)
                    }
                }
                val userGarnishes =
                    AppDatabase.getDatabase(context)?.userCuratedIngredientsGarnishDao()
                        ?.getAllById(recipeId)
                userGarnishes?.let { ugarnshes ->
                    for (item in ugarnshes) {
                        val curatedGarnishBaseModel = CuratedIngredientsGarnishModel()
                        curatedGarnishBaseModel.id = item.id
                        val garnishName =
                            AppDatabase.getDatabase(context)?.garnishDao()?.getNameById(item.id)
                        curatedGarnishBaseModel.name = garnishName
                        curatedGarnishBaseModel.fkIngredientGarnish = item.fkIngredientGarnish
                        curatedGarnishBaseModel.garnishQuantMetric =
                            if (item.garnishQuantMetric.isNullOrEmpty()) 0 else item.garnishQuantMetric?.toInt()!!
                        curatedGarnishBaseModel.fkRecipeDisp = item.fkCustomRecipeDisp
                        curatedGarnishBaseModel.requiredExtra = item.requiredExtra
                        curatedGarnishBaseModel.garnishQuantMetricName =
                            AppDatabase.getDatabase(context)?.garnishDao()?.getNameById(item.id)
                        recipeModel.curatedIngredientsGarnishModels.add(curatedGarnishBaseModel)
                    }
                }
            }
            return recipeModel
        }

        fun getStationDataForPartyMode(
            context: Context,
            index: Int,
            curatedIngredientsBaseModel: CuratedIngredientsBaseModel
        ): StationModel {
            val stationModel = StationModel()
            val parent_base = AppDatabase.getDatabase(context)?.ingredientsDao()
                ?.getParentIngredientIdByName(curatedIngredientsBaseModel.name)
            if (parent_base == null || parent_base == 0) {
                val parent_mixer = AppDatabase.getDatabase(context)?.mixersDao()
                    ?.getParentIngredientIdByName(curatedIngredientsBaseModel.name)
                if (parent_mixer != null) {
                    stationModel.ingredient = parent_mixer
                    val parent_mixer_perishable =
                        AppDatabase.getDatabase(context)?.buParentIngredientDao()
                            ?.getPerishableById(parent_mixer)
                    stationModel.perishable = parent_mixer_perishable
                }
            } else {
                stationModel.ingredient = parent_base
                val parent_base_perishable =
                    AppDatabase.getDatabase(context)?.buParentIngredientDao()
                        ?.getPerishableById(parent_base)
                stationModel.perishable = parent_base_perishable
            }
            stationModel.station_name = (index + 1).toString()
            val deviceName360 = getPrefString(Constants.deviceName360)
            if (!deviceName360.isNullOrEmpty()) {
                stationModel.device_name = deviceName360
            }
            stationModel.quentity = curatedIngredientsBaseModel.baseQuantValue
            stationModel.fkUserId = getPrefInt(Constants.userId)
            stationModel.type = if (parent_base == 0) "1" else "0"
            return stationModel
        }

        fun fakeFillStationData(
            context: Context,
            tvName: TextView,
            tvQuantity: TextView,
            circularProgressBar: CircularProgressBar,
            stationModel: StationModel
        ) {
            tvName.text = AppDatabase.getDatabase(context)?.buParentIngredientDao()
                ?.getName(stationModel.ingredient)
            val isML = getPrefBooleanDefTrue(Constants.isMlSelect)
            if (isML) {
                tvQuantity.text = "${stationModel.quentity.toInt()} Ml"
            } else {
                tvQuantity.text = "${stationModel.quentity.mlToOz().toTwoDecimalPlaces()} Oz"
            }
            circularProgressBar.progress = (stationModel.quentity.toInt() / 7)
            circularProgressBar.setColorProgress(context.getColor(R.color.progress_green))
        }

        fun checkPerishableIngredientsInStationsDialog(context: Context): Boolean {
            val stationsList = AppDatabase.getDatabase(context)?.stationDao()?.all
            if (stationsList!!.isNotEmpty()) {
                var perishableIngredient = false
                for (stationItem in stationsList) {
                    val perishable =
                        AppDatabase.getDatabase(context)?.buParentIngredientDao()
                            ?.getPerishableById(stationItem.ingredient)
                    if (perishable != null) {
                        stationItem.perishable = perishable
                        if (stationItem.perishable!!) {
                            val timeStamp = stationItem.updated
                            val millisUpdated = getMillisFromTimeStamp(timeStamp)
                            val currentTimeMillis = getCurrentMillisForUTC()
                            if (millisUpdated < currentTimeMillis) {
                                perishableIngredient = true
                            }
                            break
                        }
                    }
                }
                if (perishableIngredient) {
                    PerishableIngredientsAvailableDialog(context, stationsList)
                    return true
                }
            }
            return false
        }

        fun Double.mlToOz(): Double {
            return this / 29.5735
        }

        fun Double.ozToMl(): Double {
            return this * 29.5735
        }

        fun Double.toTwoDecimalPlaces(): String {
            return String.format("%.2f", this)
        }

        fun Double.adjustByTen(
            unit: String,
            increase: Boolean,
            min: Double,
            max: Double
        ): Double {
            val step = when (unit.lowercase()) {
                "ml" -> 10.0
                "oz" -> 0.33814
                else -> throw IllegalArgumentException("Unsupported unit: $unit")
            }
            println("Adjusting: value=$this, unit=$unit, increase=$increase, step=$step, min=$min, max=$max")
            val adjusted = if (increase) this + step else this - step
            return if (unit == "oz") adjusted.ozToMl() else adjusted
        }

        fun getParentIngredientsList(
            context: Context,
            curatedIngredients: List<CuratedIngredientsBaseModel>
        ): List<BuParentIngredientsModel> {
            val parentsList = ArrayList<BuParentIngredientsModel>()
            for (item in curatedIngredients) {
                val baseParentId = AppDatabase.getDatabase(context)?.ingredientsDao()
                    ?.getParentIngredientIdByName(item.name)
                if (baseParentId != null && baseParentId != 0) {
                    val baseParent = AppDatabase.getDatabase(context)?.buParentIngredientDao()
                        ?.getAllById(baseParentId)
                    if (baseParent != null) {
                        parentsList.add(baseParent)
                    }
                } else {
                    val mixerParentId = AppDatabase.getDatabase(context)?.mixersDao()
                        ?.getParentIngredientIdByName(item.name)
                    if (mixerParentId != null) {
                        val mixerParent = AppDatabase.getDatabase(context)?.buParentIngredientDao()
                            ?.getAllById(mixerParentId)
                        if (mixerParent != null) {
                            parentsList.add(mixerParent)
                        }
                    }
                }
            }
            return parentsList
        }

        fun getParentIngredient(
            context: Context,
            curatedIngredient: CuratedIngredientsBaseModel
        ): BuParentIngredientsModel? {
            val baseParentId = AppDatabase.getDatabase(context)?.ingredientsDao()
                ?.getParentIngredientIdByName(curatedIngredient.name)
            if (baseParentId != null && baseParentId != 0) {
                return AppDatabase.getDatabase(context)?.buParentIngredientDao()
                    ?.getAllById(baseParentId)
            } else {
                val mixerParentId = AppDatabase.getDatabase(context)?.mixersDao()
                    ?.getParentIngredientIdByName(curatedIngredient.name)
                if (mixerParentId != null) {
                    val mixerParent = AppDatabase.getDatabase(context)?.buParentIngredientDao()
                        ?.getAllById(mixerParentId)
                    if (mixerParent != null) {
                        return AppDatabase.getDatabase(context)?.buParentIngredientDao()
                            ?.getAllById(mixerParentId)
                    }
                }
            }
            return null
        }

        fun get360FilteredMixlist(
            context: Context,
            mixlists: List<PlayListsTable>
        ): List<PlayListsTable> {
            val recipeModels = ArrayList<RecipeModel>()
            val playlistWith6Ingredients = ArrayList<PlayListsTable>()
            for (item in mixlists) {
                recipeModels.clear()
                val playlistRecipes =
                    AppDatabase.getDatabase(context)?.playListRecipeDao()
                        ?.getAllRecipes(item.playListId)
                if (playlistRecipes != null) {
                    for (r in playlistRecipes) {
                        val recipe =
                            AppDatabase.getDatabase(context)?.recipeDao()
                                ?.getFromId(r)
                        if (recipe != null) {
                            recipeModels.add(recipe)
                        }
                    }
                }
                val mixlistIngredientSize =
                    getMixlistIngredientsSize(
                        context,
                        null,
                        recipeModels
                    )
                val playListsTable = PlayListsTable()
                playListsTable.id = item.id
                playListsTable.playListId = item.playListId
                playListsTable.playListImage = item.playListImage
                playListsTable.name = item.name
                playListsTable.description = item.description
                playListsTable.likedByYou = item.likedByYou
                playListsTable.recipes = item.recipes
                playListsTable.starterKit = item.starterKit
                if (mixlistIngredientSize in 1..6) {
                    playListsTable.totalIngredients = mixlistIngredientSize
                    playlistWith6Ingredients.add(playListsTable)
                }
            }
            return playlistWith6Ingredients
        }

        fun getValidStarterKit(context: Context, playListId: Int): Boolean {
            var isContainsPlaylist = false
            val playLists = AppDatabase.getDatabase(context)?.playlistDao()?.allStarterKit
            if (!playLists.isNullOrEmpty()) {
                val filteredMixlistsFor360 = get360FilteredMixlist(context, playLists)
                for (p in filteredMixlistsFor360) {
                    if (p.playListId == playListId) {
                        println("Hello I am in falsessssssssss:::::::::::::::::::::::: ${p.id}")
                        isContainsPlaylist = true
                        break
                    }
                }
            }
            return isContainsPlaylist
        }

        fun callAddActivity(context: Context, activityType: Int, deviceType: String?) {
            val actInfo = ActInfo(
                activityType,
                Constants.deviceType,
                deviceType ?: "Barsys"
            )
            (context as BaseActivity).addActivity(context, actInfo, Constants.addActivity)
        }

        fun flushActivity(context: Context, stationName: String) {
            when (stationName) {
                "Station A" -> {
                    callAddActivity(
                        context,
                        Act.stationAFlushingCompleted.value,
                        getPrefString(Constants.deviceName360)
                    )
                }

                "Station B" -> {
                    callAddActivity(
                        context,
                        Act.stationBFlushingCompleted.value,
                        getPrefString(Constants.deviceName360)
                    )
                }

                "Station C" -> {
                    callAddActivity(
                        context,
                        Act.stationCFlushingCompleted.value,
                        getPrefString(Constants.deviceName360)
                    )
                }

                "Station D" -> {
                    callAddActivity(
                        context,
                        Act.stationDFlushingCompleted.value,
                        getPrefString(Constants.deviceName360)
                    )
                }

                "Station E" -> {
                    callAddActivity(
                        context,
                        Act.stationEFlushingCompleted.value,
                        getPrefString(Constants.deviceName360)
                    )
                }

                "Station F" -> {
                    callAddActivity(
                        context,
                        Act.stationFFlushingCompleted.value,
                        getPrefString(Constants.deviceName360)
                    )
                }
            }
        }

        fun cleanActivity(context: Context, stationName: String) {
            when (stationName) {
                "Station A" -> {
                    callAddActivity(
                        context,
                        Act.stationACleaningCompleted.value,
                        getPrefString(Constants.deviceName360)
                    )
                }

                "Station B" -> {
                    callAddActivity(
                        context,
                        Act.stationBCleaningCompleted.value,
                        getPrefString(Constants.deviceName360)
                    )
                }

                "Station C" -> {
                    callAddActivity(
                        context,
                        Act.stationCCleaningCompleted.value,
                        getPrefString(Constants.deviceName360)
                    )
                }

                "Station D" -> {
                    callAddActivity(
                        context,
                        Act.stationDCleaningCompleted.value,
                        getPrefString(Constants.deviceName360)
                    )
                }

                "Station E" -> {
                    callAddActivity(
                        context,
                        Act.stationECleaningCompleted.value,
                        getPrefString(Constants.deviceName360)
                    )
                }

                "Station F" -> {
                    callAddActivity(
                        context,
                        Act.stationFCleaningCompleted.value,
                        getPrefString(Constants.deviceName360)
                    )
                }
            }
        }
    }
}

fun String.isBarsys360() : Boolean {
    return this.contains(Constants.barsys_360) || this.contains(Constants.basys_360)
}

fun String.isBarsysCoaster() : Boolean {
    return this.contains(Constants.barsys_C)
}

enum class Act(val value: Int) {
    craft360(1),
    craftCoaster(2),
    connected360(3),
    connectedCoaster(4),
    disconnect360(5),
    disconnectCoaster(6),
    stationACleaningCompleted(7),
    stationBCleaningCompleted(8),
    stationCCleaningCompleted(9),
    stationDCleaningCompleted(10),
    stationECleaningCompleted(11),
    stationFCleaningCompleted(12),
    stationAFlushingCompleted(13),
    stationBFlushingCompleted(14),
    stationCFlushingCompleted(15),
    stationDFlushingCompleted(16),
    stationEFlushingCompleted(17),
    stationFFlushingCompleted(18)
}