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
import com.app.barsys.models.BlogsModel
import com.bumptech.glide.Glide
import com.makeramen.roundedimageview.RoundedImageView


class RecipeIngredientAdapter(
    private val recipeIngredientList: List<BlogPostModel>,
    private val mContext: Context,
) :
    RecyclerView.Adapter<RecipeIngredientAdapter.RecipeIngredientViewHolder>() {

    inner class RecipeIngredientViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val ingredientItemTv: TextView = itemView.findViewById(R.id.ingredientItemTv)
        val ingredientValueTv: TextView = itemView.findViewById(R.id.ingredientValueTv)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecipeIngredientViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_recipe_ingredient, parent, false)
        return RecipeIngredientViewHolder(view)
    }

    override fun onBindViewHolder(holder: RecipeIngredientViewHolder, position: Int) {
        val blogPost = recipeIngredientList[position]
        holder.ingredientItemTv.text = blogPost.title
        holder.ingredientValueTv.text = blogPost.subTitle+" oz"

    }

    override fun getItemCount(): Int {
        return recipeIngredientList.size
    }
}