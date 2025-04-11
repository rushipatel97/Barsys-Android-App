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
import com.app.barsys.database.AppDatabase
import com.app.barsys.database.PlayListsTable
import com.app.barsys.utils.Config
import com.app.barsys.utils.Constants
import com.app.barsys.utils.OpenWarningDialog
import com.bumptech.glide.Glide
import com.makeramen.roundedimageview.RoundedImageView

class PartyModeChooseMixlistElementAdapter(
    val context: Context,
    val playlist: List<PlayListsTable>
) : RecyclerView.Adapter<PartyModeChooseMixlistElementAdapter.ChooseMixlistBannerElementViewHolder>() {

    private var openWarningDialog: OpenWarningDialog? = null


    inner class ChooseMixlistBannerElementViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val recipeImg = view.findViewById<ImageView>(R.id.recipeImg)
        val titleTv = view.findViewById<TextView>(R.id.titleTv)
        val riBlurImg = view.findViewById<RoundedImageView>(R.id.riBlurImg)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ChooseMixlistBannerElementViewHolder {
        val vh = LayoutInflater.from(parent.context)
            .inflate(R.layout.rv_item_chooser_mixlist, parent, false)
        return ChooseMixlistBannerElementViewHolder(vh)
    }

    override fun getItemCount(): Int {
        return playlist.size
    }

    override fun onBindViewHolder(holder: ChooseMixlistBannerElementViewHolder, position: Int) {
        val obj: PlayListsTable = playlist[position]
        if (obj.viewType == 1) {
            setMixlistData(holder, obj)
        } else {
            setMixlistData(holder, obj)
        }
    }

    private fun setMixlistData(holder: ChooseMixlistBannerElementViewHolder, obj: PlayListsTable) {
        if (!obj.playListImage.isNullOrEmpty()) {
            Glide.with(context).load(obj.playListImage).into(holder.recipeImg)
        } else {
            Glide.with(context).load(R.drawable.craft_placeholder_img).into(holder.recipeImg)
        }
        if (!obj.name.isNullOrEmpty()) {
            holder.titleTv.text = obj.name
        } else {
            holder.titleTv.text = "Name not available"
        }
        if (obj.totalIngredients!! in 1..6) {
            holder.riBlurImg.visibility = View.GONE
            holder.itemView.setOnClickListener {
                val curatedMixlist =
                    AppDatabase.getDatabase(context)?.playlistDao()?.getName(obj.playListId)
                val intent = Intent(context, PartyModeMixlistDetailsActivity::class.java)
                intent.putExtra(Constants.playListId, obj.playListId)
                intent.putExtra(Constants.isFromMyMixList, curatedMixlist.isNullOrEmpty())
                context.startActivity(intent)
            }
        } else {
            holder.riBlurImg.visibility = View.VISIBLE
            holder.itemView.setOnClickListener {
                OpenWarningDialog(context, context.getString(R.string.str_selected_mixlist), "OK")
                openWarningDialog?.showDialog()
            }
        }
    }


}
