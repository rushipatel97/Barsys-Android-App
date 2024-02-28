package com.app.barsys.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R


class HeaderItemAdapter(
    private val videoUrls: ArrayList<Int>,
    private val mContext: Context,
) :
    RecyclerView.Adapter<HeaderItemAdapter.VideoViewHolder>() {

    inner class VideoViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val imageView: ImageView = itemView.findViewById(R.id.imageView)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VideoViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.adapter_header_item, parent, false)
        return VideoViewHolder(view)
    }

    override fun onBindViewHolder(holder: VideoViewHolder, position: Int) {
        val videoUrl = videoUrls[position]
        holder.imageView.setImageResource(videoUrl)
    }

    override fun getItemCount(): Int {
        return videoUrls.size
    }
}