package com.app.barsys.adapter

import android.annotation.SuppressLint
import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.database.AppDatabase
import com.app.barsys.databinding.StationItemRearrangeBinding
import com.app.barsys.models.StationModel
import com.app.barsys.utils.Config
import com.app.barsys.utils.Config.Companion.adjustByTen
import com.app.barsys.utils.Config.Companion.mlToOz
import com.app.barsys.utils.Config.Companion.toTwoDecimalPlaces
import com.app.barsys.utils.Constants

class StationSummaryRearrangeAdapter(
    val stations: MutableList<StationModel>,
    private val context: Context,
    private val onItemClick: (
        List<StationModel>,
        String,
        Int,
        (oldValue: Int, newValue: Int, oldPos: Int, newPos: Int) -> Unit
    ) -> Unit
) : RecyclerView.Adapter<StationSummaryRearrangeAdapter.StationViewHolder>() {
    private val isML = Config.getPrefBooleanDefTrue(Constants.isMlSelect)
    private val stationNames = arrayOf("A", "B", "C", "D", "E", "F")

    inner class StationViewHolder(private val binding: StationItemRearrangeBinding) :
        RecyclerView.ViewHolder(binding.root) {

        @SuppressLint("SetTextI18n")
        fun bind(station: StationModel) {
            val stationName = AppDatabase.getDatabase(context)?.buParentIngredientDao()
                ?.getName(station.ingredient)
            binding.tvStationLabel.text =
                "Station ${stationNames[bindingAdapterPosition]}:"
            binding.tvStationValue.text = stationName
            val quantity = if (isML) {
                station.quentity
            } else {
                station.quentity.mlToOz()
            }
            binding.tvDrinkQuantity.text =
                if (isML) {
                    "${quantity.toInt()} Ml"
                } else {
                    "${quantity.toTwoDecimalPlaces()} Oz"
                }

            binding.btnIncrement.setOnClickListener {
                station.quentity = quantity.adjustByTen(
                    if (isML) "ml" else "oz",
                    true,
                    if (isML) 10.0 else 0.33814,
                    if (isML) 750.0 else 25.3605
                )
                if (station.quentity > 750.0) {
                    station.quentity = 750.0
                }
                notifyItemChanged(bindingAdapterPosition)
            }

            binding.btnDecrement.setOnClickListener {

                station.quentity = quantity.adjustByTen(
                    if (isML) "ml" else "oz",
                    false,
                    if (isML) 10.0 else 0.33814,
                    if (isML) 750.0 else 25.3605
                )
                if (station.quentity < 10.0) {
                    station.quentity = 10.0
                }
                notifyItemChanged(bindingAdapterPosition)
            }


            binding.lblStation.setOnClickListener {
                onItemClick(
                    stations,
                    binding.tvStationValue.text.toString(),              // show name
                    bindingAdapterPosition
                ) { _, _, oldPos, newPos ->
                    notifyItemChanged(oldPos)
                    notifyItemChanged(newPos)
                }
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): StationViewHolder {
        val binding =
            StationItemRearrangeBinding.inflate(LayoutInflater.from(context), parent, false)
        return StationViewHolder(binding)
    }

    override fun onBindViewHolder(holder: StationViewHolder, position: Int) {
        val station = stations[position]
        holder.bind(station)
    }

    override fun getItemCount(): Int = stations.size


}
