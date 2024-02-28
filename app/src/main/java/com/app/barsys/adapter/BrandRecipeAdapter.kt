package com.app.barsys.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.models.BlogPostModel


class BrandRecipeAdapter(
    private val brandRecipeList: ArrayList<BlogPostModel>,
    private val mContext: Context,
) :
    RecyclerView.Adapter<BrandRecipeAdapter.BrandRecipeViewHolder>() {

    inner class BrandRecipeViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val brand_recipe_iv: ImageView = itemView.findViewById(R.id.brand_recipe_iv)
        val titleTv: TextView = itemView.findViewById(R.id.titleTv)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BrandRecipeViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_brand_recipe_layout, parent, false)
        return BrandRecipeViewHolder(view)
    }

    override fun onBindViewHolder(holder: BrandRecipeViewHolder, position: Int) {
        val crowdFavorite = brandRecipeList[position]
        holder.brand_recipe_iv.setImageResource(crowdFavorite.imageUrl)
        holder.titleTv.text = crowdFavorite.title
    }

    override fun getItemCount(): Int {
        return brandRecipeList.size
    }
}