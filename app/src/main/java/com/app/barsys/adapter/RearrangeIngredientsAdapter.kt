package com.app.barsys.adapter

import android.annotation.SuppressLint
import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.database.AppDatabase
import com.app.barsys.databinding.ItemRearrangeIngredientsBinding
import com.app.barsys.databinding.StationItemRearrangeBinding
import com.app.barsys.models.StationModel
import com.app.barsys.utils.Config
import com.app.barsys.utils.Config.Companion.adjustByTen
import com.app.barsys.utils.Config.Companion.mlToOz
import com.app.barsys.utils.Config.Companion.toTwoDecimalPlaces
import com.app.barsys.utils.Constants

class RearrangeIngredientsAdapter(
    private val stations: List<StationModel>,
    private val context: Context,
    private val onItemClick: (StationModel, Int) -> Unit
) : RecyclerView.Adapter<RearrangeIngredientsAdapter.StationViewHolder>() {
    private val isML = Config.getPrefBooleanDefTrue(Constants.isMlSelect)

    inner class StationViewHolder(private val binding: ItemRearrangeIngredientsBinding) :
        RecyclerView.ViewHolder(binding.root) {

        @SuppressLint("SetTextI18n")
        fun bind(station: StationModel) {
            val stationName = AppDatabase.getDatabase(context)?.buParentIngredientDao()
                ?.getName(station.ingredient)
            binding.tvStationValue.text = stationName
            val quantity = if (isML) {
                station.quentity
            } else {
                station.quentity.mlToOz()
            }
            binding.root.setOnClickListener {
                onItemClick(station, bindingAdapterPosition)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): StationViewHolder {
        val binding = ItemRearrangeIngredientsBinding.inflate(LayoutInflater.from(context), parent, false)
        return StationViewHolder(binding)
    }

    override fun onBindViewHolder(holder: StationViewHolder, position: Int) {
        val station = stations[position]
        holder.bind(station)
    }

    override fun getItemCount(): Int = stations.size
}
