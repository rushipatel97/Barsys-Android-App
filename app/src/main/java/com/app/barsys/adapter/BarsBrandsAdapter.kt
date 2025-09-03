package com.app.barsys.adapter

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.activities.ShowMixlistActivity
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.databinding.ItemMixlistLayoutBinding
import com.app.barsys.models.BarsModel
import com.app.barsys.models.RecipeIDNameModel
import com.app.barsys.utils.Constants
import com.bumptech.glide.Glide

class BarsBrandsAdapter(
    private val barsList: List<BarsModel>,
    private val mContext: Context
) : RecyclerView.Adapter<BarsBrandsAdapter.BarsViewHolder>() {
    var checkScreen = ""

    var onItemClickListener: OnItemClickListener? = null

    interface OnItemClickListener {
        fun onItemClick(playListId: String, recipeList: ArrayList<RecipeIDNameModel>)
    }

    inner class BarsViewHolder(val binding: ItemMixlistLayoutBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BarsViewHolder {
        val binding = ItemMixlistLayoutBinding.inflate(LayoutInflater.from(mContext), parent, false)
        return BarsViewHolder(binding)
    }

    override fun onBindViewHolder(holder: BarsViewHolder, position: Int) {
        val crowdFavorite = barsList[position]
        with(holder.binding) {
            Glide.with(mContext)
                .load(crowdFavorite.imageUrl)
                .placeholder(mContext.resources.getDrawable(R.drawable.thumbnail))
                .into(mixListIV)

            mixListTitleTv.text = crowdFavorite.name

            root.setOnClickListener {
                if (checkScreen == "MultiMixList") {
                    val item = barsList[position]
                    onItemClickListener?.onItemClick(
                        crowdFavorite.name.toString(),
                        ArrayList(crowdFavorite.recipes)
                    )
                } else {
                    val intent = Intent(mContext, ShowMixlistActivity::class.java)
                    intent.putExtra("barBrands", crowdFavorite.name)
                    intent.putParcelableArrayListExtra(
                        "recipeList",
                        ArrayList(crowdFavorite.recipes)
                    )
                    intent.putExtra("isFromMyMixList", false)
                    (mContext as BaseActivity).startActivityForResult(
                        intent,
                        Constants.MoreOptionRequestCode
                    )
                }
            }
        }
    }

    override fun getItemCount(): Int = barsList.size
}
