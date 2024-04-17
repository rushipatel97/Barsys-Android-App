package com.app.barsys.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.google.android.exoplayer2.ui.PlayerView
import com.makeramen.roundedimageview.RoundedImageView

class HeaderItemAdapter(
    private val videoUrls: ArrayList<Int>,
    private val mContext: Context,
) :
    RecyclerView.Adapter<HeaderItemAdapter.VideoViewHolder>() {

    inner class VideoViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val imageView: ImageView = itemView.findViewById(R.id.imageView)
        val playerView: PlayerView = itemView.findViewById(R.id.playerView)
        val thumbnail: RoundedImageView = itemView.findViewById(R.id.thumbnail)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VideoViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.adapter_header_item, parent, false)
        return VideoViewHolder(view)
    }

    override fun onBindViewHolder(holder: VideoViewHolder, position: Int) {
        val videoUrl = videoUrls[position]
        holder.playerView.visibility = View.GONE
        holder.thumbnail.visibility = View.GONE
        holder.imageView.visibility = View.VISIBLE
        holder.imageView.setImageResource(videoUrl)
    }

    override fun getItemCount(): Int {
        return videoUrls.size
    }
}