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
import com.app.barsys.activities.MixListDetailsActivity
import com.app.barsys.models.BlogPostModel
import com.app.barsys.models.BlogsModel
import com.bumptech.glide.Glide
import com.makeramen.roundedimageview.RoundedImageView


class AllMixListAdapter(
    private val allMixListList: List<BlogPostModel>,
    private val mContext: Context,
) :
    RecyclerView.Adapter<AllMixListAdapter.AllMixListViewHolder>() {

    inner class AllMixListViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val mixListIV: RoundedImageView = itemView.findViewById(R.id.mixListIV)
        val mixListTitleTv: TextView = itemView.findViewById(R.id.mixListTitleTv)
        val mixListSubTitleTv: TextView = itemView.findViewById(R.id.mixListSubTitleTv)
        val mixListMainLayout: RelativeLayout = itemView.findViewById(R.id.mixListMainLayout)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AllMixListViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_mixlist_layout, parent, false)
        return AllMixListViewHolder(view)
    }

    override fun onBindViewHolder(holder: AllMixListViewHolder, position: Int) {
        val allMixList = allMixListList[position]
        Glide.with(mContext).load(allMixList.imageUrl).into(holder.mixListIV)
        holder.mixListTitleTv.text = allMixList.title
        holder.mixListSubTitleTv.text = allMixList.subTitle
        holder.mixListMainLayout.setOnClickListener {
            val intent = Intent(mContext, MixListDetailsActivity::class.java)
            mContext.startActivity(intent)
        }
    }

    override fun getItemCount(): Int {
        return allMixListList.size
    }
}