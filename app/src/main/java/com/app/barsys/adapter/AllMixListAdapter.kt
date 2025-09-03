package com.app.barsys.adapter

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.core.content.res.ResourcesCompat
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.activities.MixDetailsActivity
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.database.PlayListsTable
import com.app.barsys.utils.Constants
import com.bumptech.glide.Glide
import com.makeramen.roundedimageview.RoundedImageView


class AllMixListAdapter(
    private val allMixListList: List<PlayListsTable>,
    private val mContext: Context,
) :
    RecyclerView.Adapter<AllMixListAdapter.AllMixListViewHolder>() {
    var checkScreen = ""

    var onItemClickListener: OnItemClickListener? = null

    interface OnItemClickListener {
        fun onItemClick(item: PlayListsTable)
    }

    inner class AllMixListViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val mixListIV: RoundedImageView = itemView.findViewById(R.id.mixListIV)
        val mixListTitleTv: TextView = itemView.findViewById(R.id.mixListTitleTv)
        val mixListMainLayout: RelativeLayout = itemView.findViewById(R.id.mixListMainLayout)
        val mixListSubTitleTv: TextView = itemView.findViewById(R.id.mixListSubTitleTv)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AllMixListViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_mixlist_layout, parent, false)
        return AllMixListViewHolder(view)
    }

    override fun onBindViewHolder(holder: AllMixListViewHolder, position: Int) {
        val allMixList = allMixListList[position]

        Glide.with(mContext).load(allMixList.playListImage)
            .placeholder(
                ResourcesCompat.getDrawable(
                    mContext.resources,
                    R.drawable.thumbnail,
                    null
                )
            )
            .into(holder.mixListIV)
        holder.mixListTitleTv.text = allMixList.name
        holder.mixListSubTitleTv.text = allMixList.description

        holder.mixListMainLayout.setOnClickListener {
            if (checkScreen == "MultiMixList") {
                val item = allMixListList[position]
                onItemClickListener?.onItemClick(item)
            } else {
                val intent = Intent(mContext, MixDetailsActivity::class.java)
                intent.putExtra("playListId", allMixList.playListId)
                intent.putExtra("isFromMyMixList", false)
                (mContext as BaseActivity).startActivityForResult(
                    intent,
                    Constants.MoreOptionRequestCode
                )
            }

        }
    }

    override fun getItemCount(): Int {
        return allMixListList.size
    }
}