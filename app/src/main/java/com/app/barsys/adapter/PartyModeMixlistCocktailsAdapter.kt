package com.app.barsys.adapter

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.activities.RecipeActivity
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.models.RecipeModel
import com.app.barsys.utils.Constants
import com.bumptech.glide.Glide
import com.makeramen.roundedimageview.RoundedImageView


class PartyModeMixlistCocktailsAdapter(
    private val mixListDetailsList: List<RecipeModel>,
    private val mContext: Context
) :
    RecyclerView.Adapter<PartyModeMixlistCocktailsAdapter.MixListDetailsViewHolder>() {

    inner class MixListDetailsViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val mixlistDetailsIv: RoundedImageView = itemView.findViewById(R.id.mixlistDetailsIv)
        val titleTv: TextView = itemView.findViewById(R.id.titleTv)
        val subTitleTv: TextView = itemView.findViewById(R.id.subTitleTv)
        val heartIv: ImageView = itemView.findViewById(R.id.heartIv)
        val tvCraft: TextView = itemView.findViewById(R.id.tvCraft)
        val rlCocktailItemLayout: RelativeLayout = itemView.findViewById(R.id.rlCocktailItemLayout)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MixListDetailsViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_mixlist_details_layout, parent, false)
        return MixListDetailsViewHolder(view)
    }

    override fun onBindViewHolder(holder: MixListDetailsViewHolder, position: Int) {
        val allMixList = mixListDetailsList[position]

        holder.tvCraft.visibility = View.GONE
        holder.heartIv.visibility = View.GONE
        Glide.with(mContext).load(allMixList.image)
            .placeholder(R.drawable.craft_placeholder_img)
            .into(holder.mixlistDetailsIv)
        holder.titleTv.text = allMixList.name
        holder.subTitleTv.text = allMixList.recipesIngredients

        /*holder.rlCocktailItemLayout.setOnClickListener {
            val intent = Intent(mContext, RecipeActivity::class.java)
            intent.putExtra("recipeId", allMixList.id)
            if (allMixList.isCustom == 1) {
                intent.putExtra("isCustom", true)
            }
            (mContext as BaseActivity).startActivityForResult(
                intent,
                Constants.MoreOptionRequestCode
            )
        }*/
    }

    override fun getItemCount(): Int {
        return mixListDetailsList.size
    }
}