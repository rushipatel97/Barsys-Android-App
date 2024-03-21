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
import com.makeramen.roundedimageview.RoundedImageView

class ReadyToPourAdapter(
    private val readyToPourList: ArrayList<BlogPostModel>,
    private val mContext: Context
) :
    RecyclerView.Adapter<ReadyToPourAdapter.ReadyToPourViewHolder>() {
    inner class ReadyToPourViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val readyToPourIv: RoundedImageView = itemView.findViewById(R.id.readyToPourIv)
        val likeIv: ImageView = itemView.findViewById(R.id.likeIv)
        val readyToPourTitleTv: TextView = itemView.findViewById(R.id.readyToPourTitleTv)
        val infoTv: TextView = itemView.findViewById(R.id.infoTv)
        val countTv: TextView = itemView.findViewById(R.id.countTv)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ReadyToPourViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_ready_to_pour_layout, parent, false)
        return ReadyToPourViewHolder(view)
    }

    override fun onBindViewHolder(holder: ReadyToPourViewHolder, position: Int) {
        val readyToPour = readyToPourList[position]
        holder.readyToPourIv.setImageResource(readyToPour.imageUrl)
        holder.readyToPourTitleTv.text = readyToPour.title
        holder.infoTv.text = readyToPour.subTitle
        holder.countTv.text = "(" + readyToPour.readTime + ")"

    }

    override fun getItemCount(): Int {
        return readyToPourList.size
    }
}