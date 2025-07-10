package com.app.barsys.adapter

import android.app.AlertDialog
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
import com.app.barsys.activities.AllMixListActivity
import com.app.barsys.activities.CreateEditMixListActivity
import com.app.barsys.activities.MixDetailsActivity
import com.app.barsys.database.AppDatabase
import com.app.barsys.database.UserPlayListsTable
import com.app.barsys.utils.Config
import com.app.barsys.utils.Constants
import com.app.barsys.utils.MoreOptionMixListCustomDialog
import com.bumptech.glide.Glide
import com.makeramen.roundedimageview.RoundedImageView

class MyMixListAdapter(
    private val allMixListList: ArrayList<UserPlayListsTable>,
    private val mContext: Context,
    private val deleteItem: DeleteItem,
) :
    RecyclerView.Adapter<MyMixListAdapter.AllMixListViewHolder>() {
    interface DeleteItem {
        fun getDeleteItemPosition(position: Int, playListId: Int)
    }

    inner class AllMixListViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val mixListIV: RoundedImageView = itemView.findViewById(R.id.mixListIV)
        val mixListTitleTv: TextView = itemView.findViewById(R.id.mixListTitleTv)
        val mixListSubTitleTv: TextView = itemView.findViewById(R.id.mixListSubTitleTv)
        val mixListMainLayout: RelativeLayout = itemView.findViewById(R.id.mixListMainLayout)

        //        val moreOptionIv: ImageView = itemView.findViewById(R.id.moreOptionIv)
        val rightArrowIv: ImageView = itemView.findViewById(R.id.rightArrowIv)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AllMixListViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_mixlist_gridview_layout, parent, false)
        return AllMixListViewHolder(view)
    }

    override fun onBindViewHolder(holder: AllMixListViewHolder, position: Int) {
        val allMixList = allMixListList[position]
        Glide.with(mContext).load(allMixList.playListImage)
            .placeholder(mContext.resources.getDrawable(R.drawable.thumbnail))
            .into(holder.mixListIV)
        holder.mixListTitleTv.text = allMixList.playListName
        holder.rightArrowIv.visibility = View.VISIBLE

        holder.mixListMainLayout.setOnClickListener {
//            val intent = Intent(mContext, MixListDetailsActivity::class.java)
            val intent = Intent(mContext, MixDetailsActivity::class.java)
            intent.putExtra("playListId", allMixList.playListId)
            intent.putExtra("isFromMyMixList", true)
            /*(mContext as AllMixListActivity).startActivityForResult(intent, 222)*/
            (mContext as AllMixListActivity).startActivityForResult(intent, 555)
        }
        holder.rightArrowIv.setOnClickListener {
            val customDialog = MoreOptionMixListCustomDialog(mContext, holder.rightArrowIv, true)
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
                (mContext as AllMixListActivity).startActivityForResult(intent, 222)
            }

            customDialog.setDeleteClickListener {
                deletePlayList(allMixList.playListId, position)
            }

            customDialog.show()
        }
    }

    private fun deletePlayList(shoppingId: Int, position: Int) {
        val builder = AlertDialog.Builder(mContext, R.style.CustomAlertDialogStyle)
        builder.setMessage("Are you sure you want to delete?")
            .setCancelable(false)
            .setPositiveButton("Yes") { dialog, id ->
                dialog.cancel()
                deleteItem.getDeleteItemPosition(position, shoppingId)
            }
            .setNegativeButton("Cancel") { dialog, id -> dialog.cancel() }
        val alert = builder.create()
        alert.show()
    }


    override fun getItemCount(): Int {
        return allMixListList.size
    }
}