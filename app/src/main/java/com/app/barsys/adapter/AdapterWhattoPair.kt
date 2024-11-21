package com.app.barsys.adapter

import android.content.Context
import android.text.Html
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.models.WhatToPairModel
import com.bumptech.glide.Glide

class AdapterWhattoPair(private val context: Context, private val whatToPairModel1: ArrayList<WhatToPairModel>) :
    RecyclerView.Adapter<AdapterWhattoPair.MyViewHolder>() {

    class MyViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val textView: TextView = view.findViewById(R.id.textView)
        val dateTextView: TextView = view.findViewById(R.id.dateTextView)
       // val imageView: ImageView = view.findViewById(R.id.imageView)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
        val itemView: View = LayoutInflater.from(parent.context)
            .inflate(R.layout.adapter_blogs_pair_new, parent, false)
        return MyViewHolder(itemView)
    }

    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        val whatToPairModel: WhatToPairModel = whatToPairModel1[holder.absoluteAdapterPosition]

        holder.textView.text = whatToPairModel.title
        holder.dateTextView.text = Html.fromHtml(whatToPairModel.description)
       // Glide.with(context).load(whatToPairModel.image).into(holder.imageView)
    }

    override fun getItemCount(): Int {
        return whatToPairModel1.size
    }

    override fun getItemId(position: Int): Long {
        return super.getItemId(position)
    }

    override fun getItemViewType(position: Int): Int {
        return super.getItemViewType(position)
    }
}
