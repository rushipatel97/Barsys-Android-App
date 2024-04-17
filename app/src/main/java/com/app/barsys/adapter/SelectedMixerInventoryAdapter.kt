package com.app.barsys.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.database.UserInventoryBaseModel
import com.app.barsys.database.UserInventoryMixerModel
import com.app.barsys.models.LiquorAndMixerItemModel

class SelectedMixerInventoryAdapter(
    private val itemList: List<UserInventoryMixerModel>,
    private val mContext: Context
) :
    RecyclerView.Adapter<SelectedMixerInventoryAdapter.SelectedLiquorAndMixerViewHolder>() {
    inner class SelectedLiquorAndMixerViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {
        val title: TextView = itemView.findViewById(R.id.titleTv)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): SelectedMixerInventoryAdapter.SelectedLiquorAndMixerViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_selected_liquor_mixer_inventory, parent, false)
        return SelectedLiquorAndMixerViewHolder(view)

    }

    override fun onBindViewHolder(
        holder: SelectedMixerInventoryAdapter.SelectedLiquorAndMixerViewHolder,
        position: Int
    ) {
        val item = itemList[position]
        holder.title.text = item.name
    }

    override fun getItemCount(): Int {
        return itemList.size
    }
}