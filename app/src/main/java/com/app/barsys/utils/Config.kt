package com.app.barsys.utils

import android.app.Activity
import android.app.Dialog
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.DialogInterface
import android.content.Intent
import android.content.res.ColorStateList
import android.net.Uri
import android.text.Editable
import android.text.TextWatcher
import android.util.TypedValue
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.view.Window
import android.view.WindowManager
import android.view.inputmethod.InputMethodManager
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import com.app.barsys.R
import com.app.barsys.activities.HomeActivity
import com.app.barsys.application.BarsysApplication
import com.app.barsys.database.AppDatabase
import com.app.barsys.database.GarnishTable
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
import com.shawnlin.numberpicker.NumberPicker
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
                Config.openPassCodeExitDialog(context)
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
            val backBtn = dialog!!.findViewById<ImageView>(R.id.backBtn)
            val editText1 = dialog!!.findViewById<EditTextBackEvent>(R.id.editText1)
            val editText2 = dialog!!.findViewById<EditTextBackEvent>(R.id.editText2)
            val editText3 = dialog!!.findViewById<EditTextBackEvent>(R.id.editText3)
            val editText4 = dialog!!.findViewById<EditTextBackEvent>(R.id.editText4)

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
                    val hostModePassCode = Config.getPrefString(Constants.hostModePassCode)

                    if (hostModePassCode.equals(finalStr)) {
                        Config.setPrefString(Constants.hostModePassCode, "")
                        Commons.showMessage(context, "HostMode are Disabled!")
                        if (context is HomeActivity) {
                            (context as HomeActivity).checkCraftScreenLockButton()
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
            // fromWhichScreen= 0 => Ready to Pour, 1=> myBar 2=> Station
            val dialog = Dialog(context)
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
            dialog.setContentView(R.layout.dialog_screen_infor_layout)
            dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

            val pointOneTv = dialog.findViewById<TextView>(R.id.pointOneTv)
            val pointTwoTv = dialog.findViewById<TextView>(R.id.pointTwoTv)
            val pointThreeTv = dialog.findViewById<TextView>(R.id.pointThreeTv)
            val pointFourTv = dialog.findViewById<TextView>(R.id.pointFourTv)
            val pointFiveTv = dialog.findViewById<TextView>(R.id.pointFiveTv)
            val pointSixTv = dialog.findViewById<TextView>(R.id.pointSixTv)
            val pointFourLayout = dialog.findViewById<LinearLayout>(R.id.pointFourLayout)
            val pointFiveLayout = dialog.findViewById<LinearLayout>(R.id.pointFiveLayout)
            val pointSixLayout = dialog.findViewById<LinearLayout>(R.id.pointSixLayout)
            val triangleIv = dialog.findViewById<ImageView>(R.id.triangleIv)

            if (fromWhichScreen == 1) {
                pointOneTv.text = "Add liquor and mixer to \'My Bar.\'"
                pointTwoTv.text = "View cocktail recipes under \'Ready to Pour.\'"
                pointThreeTv.text = "Select a cocktail and enjoy!"
            } else if (fromWhichScreen == 2) {
                pointOneTv.text = "Add ingredients to \'Stations.\'"
                pointTwoTv.text = "View cocktail recipes under \'Ready to Pour.\'"
                pointThreeTv.text = "Select a cocktail and enjoy!"
            } else if (fromWhichScreen == 3) {
                if (BarsysApplication.whichDeviceSelect == Constants.IS_BARSYS_360) {
                    pointOneTv.text = "Connect Barsys 360: Pair your device to access all features."
                    pointTwoTv.text = "Clean & Flush: Use these options to keep your Barsys 360 clean and ready to use."
                    pointThreeTv.text = "System Reset: Restart to refresh settings."
                    pointFourTv.text = "Tutorials: View guides for using your Barsys 360."
                    pointFiveTv.text = "Station Menu: Add ingredients for drink crafting."
                    pointSixTv.text = "Disconnect: Use this option to unpair your Barsys 360 when finished."
                    pointFourLayout.visibility = View.VISIBLE
                    pointFiveLayout.visibility = View.VISIBLE
                    pointSixLayout.visibility = View.VISIBLE
                } else if (BarsysApplication.whichDeviceSelect == Constants.IS_BARSYS_COSTER) {
                    pointOneTv.text = "Connect Coaster 2.0: Pair your coaster to unlock all features."
                    pointTwoTv.text = "Disconnect: Unpair the coaster when you're done using it."
                    pointThreeTv.text = "System Reset: Restart the coaster to refresh its settings."
                    pointFourTv.text = "Tutorials: Access step-by-step guides for using the Coaster 2.0."
                    pointFiveTv.text = "My Bar: Input and manage your ingredients for drink preparation."
                    pointFourLayout.visibility = View.VISIBLE
                    pointFiveLayout.visibility = View.VISIBLE
                    pointSixLayout.visibility = View.GONE
                }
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



            dialog.show()

        }
    }
}