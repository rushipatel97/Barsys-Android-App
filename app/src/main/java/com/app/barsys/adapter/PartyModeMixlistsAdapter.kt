package com.app.barsys.adapter

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.activities.PartyModeMixlistDetailsActivity
import com.app.barsys.database.PlayListsTable
import com.app.barsys.utils.Constants
import com.bumptech.glide.Glide
import com.makeramen.roundedimageview.RoundedImageView

class PartyModeMixlistsAdapter(
    private var context: Context,
    private var mixlist: List<PlayListsTable>
) : RecyclerView.Adapter<PartyModeMixlistsAdapter.MixlistViewHolder>() {

    inner class MixlistViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val mixListTitleTv = view.findViewById<TextView>(R.id.mixListTitleTv)
        val ivMixlistImg = view.findViewById<ImageView>(R.id.ivMixlistImg)
        val riBlurImg = view.findViewById<RoundedImageView>(R.id.riBlurImg)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MixlistViewHolder {
        val vh =
            LayoutInflater.from(parent.context).inflate(R.layout.rv_item_mixlist, parent, false)
        return MixlistViewHolder(vh)
    }

    override fun getItemCount(): Int {
        return mixlist.size
    }

    override fun onBindViewHolder(holder: MixlistViewHolder, position: Int) {
        val obj = mixlist[position]
        setAllMixlistsData(holder, obj)
    }

    private fun setAllMixlistsData(holder: MixlistViewHolder, obj: PlayListsTable) {
        if (!obj.playListImage.isNullOrEmpty()) {
            Glide.with(context).load(obj.playListImage).into(holder.ivMixlistImg)
        } else {
            Glide.with(context).load(R.drawable.craft_placeholder_img).into(holder.ivMixlistImg)
        }
        holder.mixListTitleTv.text = String.format("%s", obj.name ?: "Name not available")
        if (obj.totalIngredients!! in 1..6) {
            holder.riBlurImg.visibility = View.GONE
            holder.itemView.setOnClickListener {
                /*val curatedMixlist = AppDatabase.getDatabase(context)?.playlistDao()?.getName(obj.playListId)*/
                val intent = Intent(context, PartyModeMixlistDetailsActivity::class.java)
                intent.putExtra(Constants.playListId, obj.playListId)
                intent.putExtra(
                    Constants.isFromMyMixList,
                    obj.viewType == 2
                ) /*curatedMixlist.isNullOrEmpty()*/
                context.startActivity(intent)
            }
        } else {
            holder.riBlurImg.visibility = View.VISIBLE
            holder.itemView.setOnClickListener(null)
        }
    }
}