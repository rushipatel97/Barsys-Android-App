package com.app.barsys.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.database.AppDatabase
import com.app.barsys.models.StationModel
import com.app.barsys.utils.Config

class PartyModeCreateYourMixlistIngredientAdapter(
    private val context: Context,
    private var stationsList: List<StationModel>
) : RecyclerView.Adapter<PartyModeCreateYourMixlistIngredientAdapter.PartyModeIngredientViewHolder>() {

    class PartyModeIngredientViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvPartyModeStationIngredients =
            view.findViewById<TextView>(R.id.tvPartyModeStationIngredients)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): PartyModeIngredientViewHolder {
        val vh = LayoutInflater.from(parent.context)
            .inflate(R.layout.rv_item_party_mode_station_ingredient, parent, false)
        return PartyModeIngredientViewHolder(vh)
    }

    override fun getItemCount(): Int {
        return stationsList.size
    }

    override fun onBindViewHolder(holder: PartyModeIngredientViewHolder, position: Int) {
        val obj = stationsList[position]
        setData(holder, obj)
    }

    private fun setData(holder: PartyModeIngredientViewHolder, obj: StationModel) {
        val parent_ingredient_name =
            AppDatabase.getDatabase(context)?.buParentIngredientDao()?.getName(obj.ingredient)
        holder.tvPartyModeStationIngredients.text =
            String.format(
                "${
                    Config.getWhichDeviceSelectFromStationId(
                        obj.station_name!!.trim().toInt()
                    )
                }: $parent_ingredient_name - 750 ml"
            )
    }
}