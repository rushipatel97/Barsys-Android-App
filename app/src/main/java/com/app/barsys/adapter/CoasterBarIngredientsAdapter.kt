package com.app.barsys.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.databinding.ItemCoasterbaringredientsBinding


class CoasterBarIngredientsAdapter(private val items: List<String>) :
    RecyclerView.Adapter<CoasterBarIngredientsAdapter.MixerViewHolder>() {

    inner class MixerViewHolder(val binding: ItemCoasterbaringredientsBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MixerViewHolder {
        val binding = ItemCoasterbaringredientsBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return MixerViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MixerViewHolder, position: Int) {
        holder.binding.txtIngredientsName.text = items[position]
    }

    override fun getItemCount(): Int = items.size
}