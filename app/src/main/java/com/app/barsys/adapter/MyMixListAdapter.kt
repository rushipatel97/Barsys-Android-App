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
import com.app.barsys.activities.CreateEditMixListActivity
import com.app.barsys.activities.MixListDetailsActivity
import com.app.barsys.database.AppDatabase
import com.app.barsys.database.UserPlayListsTable
import com.app.barsys.utils.Config
import com.app.barsys.utils.Constants
import com.app.barsys.utils.MoreOptionCustomDialog
import com.bumptech.glide.Glide
import com.makeramen.roundedimageview.RoundedImageView

class MyMixListAdapter(
    private val allMixListList: List<UserPlayListsTable>,
    private val mContext: Context,
) :
    RecyclerView.Adapter<MyMixListAdapter.AllMixListViewHolder>() {

    inner class AllMixListViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val mixListIV: RoundedImageView = itemView.findViewById(R.id.mixListIV)
        val mixListTitleTv: TextView = itemView.findViewById(R.id.mixListTitleTv)
        val mixListSubTitleTv: TextView = itemView.findViewById(R.id.mixListSubTitleTv)
        val mixListMainLayout: RelativeLayout = itemView.findViewById(R.id.mixListMainLayout)
        val rightArrowIv: ImageView = itemView.findViewById(R.id.rightArrowIv)
        val moreOptionIv: ImageView = itemView.findViewById(R.id.moreOptionIv)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AllMixListViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_mixlist_layout, parent, false)
        return AllMixListViewHolder(view)
    }

    override fun onBindViewHolder(holder: AllMixListViewHolder, position: Int) {
        val allMixList = allMixListList[position]

        Glide.with(mContext).load(allMixList.playListImage).into(holder.mixListIV)
        holder.mixListTitleTv.text = allMixList.playListName
        holder.mixListSubTitleTv.text = allMixList.description
        holder.rightArrowIv.visibility = View.INVISIBLE
        holder.moreOptionIv.visibility = View.VISIBLE

        holder.mixListMainLayout.setOnClickListener {
            val intent = Intent(mContext, MixListDetailsActivity::class.java)
            intent.putExtra("playListId", allMixList.playListId)
            intent.putExtra("isFromMyMixList", true)
            mContext.startActivity(intent)
        }
        holder.moreOptionIv.setOnClickListener {
            val customDialog = MoreOptionCustomDialog(mContext)
            customDialog.setEditClickListener {
                val userPlayList =
                    AppDatabase.getDatabase(mContext)?.userPlaylistDao()?.getAllRecipe(
                        Config.getPrefInt(
                            Constants.userId
                        )
                    )

                var categoryPlayListsTable = UserPlayListsTable()
                for (userPlayListsTable in userPlayList!!) {
                    if (userPlayListsTable.playListId == allMixList.playListId) {
                        categoryPlayListsTable = userPlayListsTable
                        break
                    }
                }

                val intent = Intent(mContext, CreateEditMixListActivity::class.java)
                intent.putExtra("isFromEdit", true)
                intent.putExtra("mixListName", allMixList.playListName)
                intent.putExtra("categoryPlayListsTable", categoryPlayListsTable)
                mContext.startActivity(intent)
            }

            customDialog.setDeleteClickListener {

            }

            customDialog.show()
        }
    }

    override fun getItemCount(): Int {
        return allMixListList.size
    }
}