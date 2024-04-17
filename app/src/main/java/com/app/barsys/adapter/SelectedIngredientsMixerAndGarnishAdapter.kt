package com.app.barsys.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.models.LiquorAndMixerItemModel

class SelectedIngredientsMixerAndGarnishAdapter(
    private val itemList: ArrayList<LiquorAndMixerItemModel>,
    private val mContext: Context
) :
    RecyclerView.Adapter<SelectedIngredientsMixerAndGarnishAdapter.SelectedIngredientsMixerAndGarnishViewHolder>() {
    inner class SelectedIngredientsMixerAndGarnishViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {
        val title: TextView = itemView.findViewById(R.id.titleTv)
        val qtyTv: TextView = itemView.findViewById(R.id.qtyTv)
        val cancelImg: ImageView = itemView.findViewById(R.id.cancelImg)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): SelectedIngredientsMixerAndGarnishAdapter.SelectedIngredientsMixerAndGarnishViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_selected_ingredient_mixer_garnish, parent, false)
        return SelectedIngredientsMixerAndGarnishViewHolder(view)

    }

    override fun onBindViewHolder(
        holder: SelectedIngredientsMixerAndGarnishAdapter.SelectedIngredientsMixerAndGarnishViewHolder,
        position: Int
    ) {
        val item = itemList.get(position)
        holder.title.text = item.title
        holder.qtyTv.text = item.qty.toString()
        holder.cancelImg.setOnClickListener {
            itemList.removeAt(position)
            notifyDataSetChanged()
        }

    }

    override fun getItemCount(): Int {
        return itemList.size
    }
}