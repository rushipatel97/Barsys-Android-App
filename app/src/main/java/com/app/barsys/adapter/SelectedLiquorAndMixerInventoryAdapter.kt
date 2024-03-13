package com.app.barsys.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.models.LiquorAndMixerItemModel

class SelectedLiquorAndMixerInventoryAdapter(
    private val itemList: List<LiquorAndMixerItemModel>,
    private val mContext: Context
) :
    RecyclerView.Adapter<SelectedLiquorAndMixerInventoryAdapter.SelectedLiquorAndMixerViewHolder>() {
    inner class SelectedLiquorAndMixerViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {
        val title: TextView = itemView.findViewById(R.id.titleTv)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): SelectedLiquorAndMixerInventoryAdapter.SelectedLiquorAndMixerViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_selected_liquor_mixer_inventory, parent, false)
        return SelectedLiquorAndMixerViewHolder(view)

    }

    override fun onBindViewHolder(
        holder: SelectedLiquorAndMixerInventoryAdapter.SelectedLiquorAndMixerViewHolder,
        position: Int
    ) {
        val item = itemList.get(position)
        holder.title.text = item.title
    }

    override fun getItemCount(): Int {
        return itemList.size
    }
}