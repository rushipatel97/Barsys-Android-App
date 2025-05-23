package com.app.barsys.utils

import android.app.Dialog
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.widget.AppCompatButton
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import com.app.barsys.R
import com.app.barsys.activities.StationSelectionActivity
import com.app.barsys.activities.StationSummaryActivity
import com.app.barsys.database.AppDatabase
import com.app.barsys.models.CuratedIngredientsBaseModel
import com.app.barsys.models.StationModel

class CocktailsStarterKitCleanupDialog(private val context: Context) : Dialog(context) {
    private val dialog = this
    private val ingredientsList by lazy { ArrayList<CuratedIngredientsBaseModel>() }
    private val differStationsList = ArrayList<StationModel>()

    init {
        dialog.setContentView(R.layout.dialog_cocktail_starter_kit_clean_up)
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        val layoutParams = ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        dialog.window?.setLayout(layoutParams.width, layoutParams.height)
        dialog.window?.setGravity(Gravity.CENTER)
        val tvCleanStations = dialog.findViewById<TextView>(R.id.tvCleanStation)
        val ivClose = dialog.findViewById<ImageView>(R.id.ivClose)

        ivClose.setOnClickListener {
            dialog.dismiss()
        }
        tvCleanStations.setOnClickListener {
            hideDialog()
            openStationSelectionActivity()
        }
    }

    private fun openStationSelectionActivity() {
        val intent = Intent(context, StationSelectionActivity::class.java)
        val bundle = Bundle()
        bundle.putParcelableArrayList(Constants.isSerializableExtra, ingredientsList)
        intent.putExtra(Constants.bundleParams, bundle)
        intent.putExtra(Constants.isFromStationCleanUp, false)
        ContextCompat.startActivity(context, intent, null)
    }

    fun setCustomViews(curatedIngredients: ArrayList<CuratedIngredientsBaseModel>) {
        ingredientsList.clear()
        differStationsList.clear()
        ingredientsList.addAll(curatedIngredients)
        val stationsList = AppDatabase.getDatabase(context)?.stationDao()?.all
        val btnContinue = dialog.findViewById<AppCompatButton>(R.id.btnContinue)
        var perishableIngredient = false

        if (stationsList!!.isNotEmpty()) {
            for (stationItem in stationsList) {
                val perishable =
                    AppDatabase.getDatabase(context)?.buParentIngredientDao()
                        ?.getPerishableById(stationItem.ingredient)
                if (perishable != null) {
                    stationItem.perishable = perishable
                    if (stationItem.perishable!!) {
                        val timeStamp = stationItem.updated
                        val millisUpdated = Config.getMillisFromTimeStamp(timeStamp)
                        val currentTimeMillis = Config.getCurrentMillisForUTC()
                        if (millisUpdated < currentTimeMillis) {
                            perishableIngredient = true
                        }
                        break
                    }
                }
                var foundMatch = false
                for (item in ingredientsList) {
                    val parent = Config.getParentIngredient(context, item)
                    if (parent != null && parent.id == stationItem.ingredient) {
                        foundMatch = true
                        break
                    }
                }
                if (!foundMatch) {
                    differStationsList.add(stationItem)
                }
            }
        }
        btnContinue.isEnabled = !(perishableIngredient || differStationsList.isNotEmpty())
        if (!btnContinue.isEnabled) {
            btnContinue.alpha = 0.5f
        }
        btnContinue.setOnClickListener {
            hideDialog()
            /*val bundle = Bundle()
            bundle.putParcelableArrayList(Constants.isSerializableExtra, curatedIngredients)
            bundle.putBoolean(Constants.isFromPartyModeMixlistDetails, true)
            val intent = Intent(context, StationActivity::class.java)
            intent.putExtra(Constants.bundleParams, bundle)
            ContextCompat.startActivity(context, intent, null)*/
            val bundle = Bundle()
            bundle.putParcelableArrayList(Constants.isSerializableExtra, ingredientsList)
            bundle.putBoolean(Constants.isFromPartyModeMixlistDetails, true)
            val intent = Intent(context, StationSummaryActivity::class.java)
            intent.putExtra(Constants.bundleParams, bundle)
            ContextCompat.startActivity(context, intent, null)
        }
    }

    fun showDialog() {
        dialog.show()
    }

    fun hideDialog() {
        dialog.dismiss()
    }
}