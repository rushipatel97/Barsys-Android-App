package com.app.barsys.utils

import android.app.Activity
import android.app.Dialog
import android.content.Context
import android.content.Intent
import android.view.ViewGroup
import android.widget.TextView
import androidx.appcompat.widget.AppCompatButton
import com.app.barsys.R
import com.app.barsys.activities.HomeActivity
import com.app.barsys.activities.PartyModeReadyToPour
import com.app.barsys.activities.RecipeActivity
import com.app.barsys.activities.StationSelectionActivity
import com.app.barsys.database.AppDatabase
import com.app.barsys.models.StationModel

class PerishableIngredientsAvailableDialog(context: Context, stationsList: List<StationModel>?) :
    Dialog(context) {
    private val mContext = context

    init {
        setContentView(R.layout.dialog_perishable_ingredients_available)
        window?.setBackgroundDrawableResource(R.color.transparant)
        window?.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
        val ingredientNames = findViewById<TextView>(R.id.tvIngredientNames)
        val stationNames = findViewById<TextView>(R.id.tvStationNames)
        val btnFlushAndClean = findViewById<AppCompatButton>(R.id.btnFlushandClean)
        val btnGotIt = findViewById<AppCompatButton>(R.id.btnGotIt)

        val strIngredientNamesBuild = StringBuilder()
        val strStationNamesBuild = StringBuilder()
        val stationHostNames =
            arrayOf("A", "B", "C", "D", "E", "F")
        val perishableStationList = ArrayList<StationModel>()
        for (stationItem in stationsList!!) {
            val perishable = AppDatabase.getDatabase(context)?.buParentIngredientDao()
                ?.getPerishableById(stationItem.ingredient)
            if (perishable != null) {
                stationItem.perishable = perishable
                if (stationItem.perishable!!) {
                    val timeStamp = stationItem.updated
                    val millisUpdated = Config.getMillisFromTimeStamp(timeStamp)
                    val currentTimeMillis = Config.getCurrentMillisForUTC()
                    if (millisUpdated < currentTimeMillis) {
                        perishableStationList.add(stationItem)
                    }
                }
            }
        }
        for (item in perishableStationList) {
            val itemName =
                AppDatabase.getDatabase(context)?.buParentIngredientDao()?.getName(item.ingredient)

            strIngredientNamesBuild.append(itemName)
            strStationNamesBuild.append(stationHostNames[item.station_name!!.toInt() - 1])

            if (perishableStationList.size == 1) {
                strStationNamesBuild.append("")
            } else if (perishableStationList.size == 2) {
                if (perishableStationList[perishableStationList.size - 1].station_name != item.station_name) {
                    strIngredientNamesBuild.append("\n")
                    strStationNamesBuild.append(" and ")
                }
            } else if (perishableStationList.size > 2) {

                if (perishableStationList[perishableStationList.size - 1].station_name != item.station_name) {
                    strIngredientNamesBuild.append("\n")
                }

                if (perishableStationList[perishableStationList.size - 2].station_name != item.station_name &&
                    perishableStationList[perishableStationList.size - 1].station_name != item.station_name
                ) {
                    strStationNamesBuild.append(", ")
                }
                if (perishableStationList[perishableStationList.size - 2].station_name == item.station_name &&
                    perishableStationList[perishableStationList.size - 1].station_name != item.station_name
                ) {
                    strStationNamesBuild.append(" and ")
                }
            }

        }

        ingredientNames.text = strIngredientNamesBuild.toString()
        stationNames.text = String.format(
            "in ${if (perishableStationList.size > 1) "Stations" else "Station"} $strStationNamesBuild for over a 24 hour period. " +
                    "You will not be able to make any drinks until you flush and clean these stations."
        )

        btnFlushAndClean.setOnClickListener {
            val intent = Intent(context, StationSelectionActivity::class.java)
            intent.putExtra("isFromStationCleanUp", false)
            intent.putExtra(Constants.isFromPerishableDialog, true)
            if (HomeActivity.isFromPartyMode) {
                (mContext as Activity).startActivityForResult(intent, Constants.RESULT_CLOSE_ALL)
            } else {
                context.startActivity(intent)
            }
            dismiss()
        }
        btnGotIt.setOnClickListener {
            dismiss()
        }
        show()
    }
}