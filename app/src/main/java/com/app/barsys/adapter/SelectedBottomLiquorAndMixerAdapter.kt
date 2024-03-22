package com.app.barsys.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.models.LiquorAndMixerItemModel

class SelectedBottomLiquorAndMixerAdapter(
    private val itemList: List<LiquorAndMixerItemModel>,
    private val mContext: Context
) :
    RecyclerView.Adapter<SelectedBottomLiquorAndMixerAdapter.SelectedLiquorAndMixerViewHolder>() {
    inner class SelectedLiquorAndMixerViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {
        val title: TextView = itemView.findViewById(R.id.titleTv)
        val qtyTv: TextView = itemView.findViewById(R.id.qtyTv)
        val view1: View = itemView.findViewById(R.id.view1)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): SelectedBottomLiquorAndMixerAdapter.SelectedLiquorAndMixerViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_liquor_mixer_bottom_sheet, parent, false)
        return SelectedLiquorAndMixerViewHolder(view)

    }

    override fun onBindViewHolder(
        holder: SelectedBottomLiquorAndMixerAdapter.SelectedLiquorAndMixerViewHolder,
        position: Int
    ) {
        val item = itemList.get(position)
        holder.title.text = item.title
        holder.qtyTv.text = item.qty.toString()
        if (position == itemList.size - 1) {
            holder.view1.visibility = View.GONE
        } else {
            holder.view1.visibility = View.VISIBLE
        }

    }

    override fun getItemCount(): Int {
        return itemList.size
    }
}