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
import com.app.barsys.activities.MixListDetailsActivity
import com.app.barsys.activities.RecipeActivity
import com.app.barsys.database.AppDatabase
import com.app.barsys.database.UserPlayListsTable
import com.app.barsys.utils.Config
import com.app.barsys.utils.Constants
import com.app.barsys.utils.MoreOptionMixListCustomDialog
import com.bumptech.glide.Glide
import com.makeramen.roundedimageview.RoundedImageView

class MyMixListForDialogAdapter(
    private val allMixListList: ArrayList<UserPlayListsTable>,
    private val mContext: Context,
    private val recipeId: Int,
    private val isCustom: Boolean,
    private val onItemClick: (String) -> Unit
) :
    RecyclerView.Adapter<MyMixListForDialogAdapter.AllMixListViewHolder>() {

    inner class AllMixListViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val mixListIV: RoundedImageView = itemView.findViewById(R.id.mixListIV)
        val mixListTitleTv: TextView = itemView.findViewById(R.id.mixListTitleTv)
        val mixListMainLayout: RelativeLayout = itemView.findViewById(R.id.mixListMainLayout)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AllMixListViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_my_mixlist_dialog_layout, parent, false)
        return AllMixListViewHolder(view)
    }

    override fun onBindViewHolder(holder: AllMixListViewHolder, position: Int) {
        val allMixList = allMixListList[position]
        Glide.with(mContext).load(allMixList.playListImage)
            .placeholder(mContext.resources.getDrawable(R.drawable.thumbnail))
            .into(holder.mixListIV)
        holder.mixListTitleTv.text = allMixList.playListName

        holder.mixListMainLayout.setOnClickListener {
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
            intent.putExtra("recipeId", recipeId)
            intent.putExtra("isFromRecipe", true)
            intent.putExtra("isCustom", isCustom)
            (mContext as RecipeActivity).startActivityForResult(
                intent,
                Constants.MoreOptionRequestCode
            )
            onItemClick(allMixList.playListName)
        }
    }


    override fun getItemCount(): Int {
        return allMixListList.size
    }
}