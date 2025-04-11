package com.app.barsys.adapter

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.activities.PartyModeReadyToPour
import com.app.barsys.activities.RecipeActivity
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.models.RecipeModel
import com.app.barsys.utils.Constants
import com.bumptech.glide.Glide

class PartyModeReadytoPourAdapter(
    private val context: Context,
    private val readyToPourList: List<RecipeModel>,
    private val craftCall: CraftCallBack
) :
    RecyclerView.Adapter<PartyModeReadytoPourAdapter.PartyModeReadytoPourViewHolder>() {

    interface CraftCallBack {
        fun onCraftClick(recipeId: Int)
    }

    inner class PartyModeReadytoPourViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val ivRecipeImage = view.findViewById<ImageView>(R.id.ivRecipeImage)
        val ivInfo = view.findViewById<ImageView>(R.id.ivInfo)
        val titleTv = view.findViewById<TextView>(R.id.titleTv)
        val subTitleTv = view.findViewById<TextView>(R.id.subTitleTv)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): PartyModeReadytoPourViewHolder {
        val vh = LayoutInflater.from(parent.context)
            .inflate(R.layout.rv_item_party_mode_ready_to_pour, parent, false)
        return PartyModeReadytoPourViewHolder(vh)
    }

    override fun getItemCount(): Int {
        return readyToPourList.size
    }

    override fun onBindViewHolder(holder: PartyModeReadytoPourViewHolder, position: Int) {
        val obj = readyToPourList[position]
        setData(holder, obj)
    }

    private fun setData(holder: PartyModeReadytoPourViewHolder, obj: RecipeModel) {
        Glide.with(context).load(obj.image).placeholder(R.drawable.craft_placeholder_img)
            .into(holder.ivRecipeImage)
        holder.titleTv.text = obj.name
        holder.subTitleTv.text = obj.recipesIngredients
        holder.ivInfo.setOnClickListener {
            val intent = Intent(context, RecipeActivity::class.java)
            intent.putExtra("recipeId", obj.id)
            intent.putExtra("isCustom", obj.isCustom == 1)
            intent.putExtra(Constants.isFromPartyModeMixlistDetails, true)
            (context as BaseActivity).startActivityForResult(intent, Constants.RESULT_CLOSE_ALL,null)
        }
        holder.itemView.setOnClickListener {
            craftCall.onCraftClick(obj.id)
        }
    }
}