package com.app.barsys.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.models.BlogPostModel
import com.app.barsys.models.BlogsModel
import com.app.barsys.models.LiqourAndMixerItemModel
import com.bumptech.glide.Glide
import com.makeramen.roundedimageview.RoundedImageView


class AddLiqourMixerAdapter(
    private val itemList: List<LiqourAndMixerItemModel>,
    private val mContext: Context,
) :
    RecyclerView.Adapter<AddLiqourMixerAdapter.AddLiqourMixerViewHolder>() {

    inner class AddLiqourMixerViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val title: TextView = itemView.findViewById(R.id.title)
        val subTitle: TextView = itemView.findViewById(R.id.subTitle)
        val firstCharTv: TextView = itemView.findViewById(R.id.firstCharTv)
        val headerLayout: RelativeLayout = itemView.findViewById(R.id.headerLayout)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AddLiqourMixerViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_add_liqour_mixer, parent, false)
        return AddLiqourMixerViewHolder(view)
    }

    override fun onBindViewHolder(holder: AddLiqourMixerViewHolder, position: Int) {
        val item = itemList[position]
        if (item.showHeader!!) {
            holder.headerLayout.visibility = View.VISIBLE
            holder.firstCharTv.text = item.firstChar
        } else {
            holder.headerLayout.visibility = View.GONE
        }
        holder.title.text = item.title
        holder.subTitle.text = item.subTitle

    }

    override fun getItemCount(): Int {
        return itemList.size
    }
}