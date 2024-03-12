package com.app.barsys.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.models.LiquorAndMixerItemModel

class SelectedLiquorAndMixerAdapter(
    private val itemList: List<LiquorAndMixerItemModel>,
    private val mContext: Context,
    private val isFromBottomSheet: Boolean
) :
    RecyclerView.Adapter<SelectedLiquorAndMixerAdapter.SelectedLiquorAndMixerViewHolder>() {
    inner class SelectedLiquorAndMixerViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {
        val title: TextView = itemView.findViewById(R.id.titleTv)
        val qtyTv: TextView = itemView.findViewById(R.id.qtyTv)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): SelectedLiquorAndMixerAdapter.SelectedLiquorAndMixerViewHolder {
        if (isFromBottomSheet) {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_liquor_mixer_bottom_sheet, parent, false)
            return SelectedLiquorAndMixerViewHolder(view)
        } else {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_selected_liquor_mixer, parent, false)
            return SelectedLiquorAndMixerViewHolder(view)
        }

    }

    override fun onBindViewHolder(
        holder: SelectedLiquorAndMixerAdapter.SelectedLiquorAndMixerViewHolder,
        position: Int
    ) {
        val item = itemList.get(position)
        holder.title.text = item.title
        holder.qtyTv.text = item.qty.toString()
    }

    override fun getItemCount(): Int {
        return itemList.size
    }
}