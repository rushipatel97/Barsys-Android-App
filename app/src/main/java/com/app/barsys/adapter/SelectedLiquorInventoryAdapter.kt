package com.app.barsys.adapter

import android.app.AlertDialog
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.database.AppDatabase
import com.app.barsys.database.UserInventoryBaseModel
import com.app.barsys.utils.Constants.DeleteUserInventoryBaseGetApiCall

class SelectedLiquorInventoryAdapter(
    private val itemList: MutableList<UserInventoryBaseModel>,
    private val mContext: Context,
    private val deleteItem: DeleteItem
) :
    RecyclerView.Adapter<SelectedLiquorInventoryAdapter.SelectedLiquorAndMixerViewHolder>() {
    interface DeleteItem {
        fun getDeleteItemPosition(position: Int, playListId: Int)
    }

    inner class SelectedLiquorAndMixerViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {
        val title: TextView = itemView.findViewById(R.id.titleTv)
        val deleteIv: ImageView = itemView.findViewById(R.id.deleteIv)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): SelectedLiquorInventoryAdapter.SelectedLiquorAndMixerViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_selected_liquor_mixer_inventory, parent, false)
        return SelectedLiquorAndMixerViewHolder(view)

    }

    override fun onBindViewHolder(
        holder: SelectedLiquorInventoryAdapter.SelectedLiquorAndMixerViewHolder,
        position: Int
    ) {
        val item = itemList[position]
        holder.title.text = item.name

        holder.deleteIv.setOnClickListener {
            deleteInventory(item.id, position, item.fkIngredientBase)
        }
    }

    private fun deleteInventory(shoppingId: Int, pos: Int, baseId: Int) {
        if (mContext != null && !(mContext as? BaseActivity)?.isDestroyed!! ?: false) {
            val builder = AlertDialog.Builder(mContext, R.style.CustomAlertDialogStyle)
            builder.setMessage("Are you sure you want to delete?")
                .setCancelable(false)
                .setPositiveButton("Yes") { dialog, id ->
                    dialog.cancel()
                    AppDatabase.getDatabase(mContext)!!.userInventoryBaseDao().delete(shoppingId)
                    (mContext as BaseActivity).deleteUserInventoryBase(
                        mContext,
                        shoppingId,
                        baseId,
                        DeleteUserInventoryBaseGetApiCall
                    )
                    deleteItem.getDeleteItemPosition(pos, shoppingId)
                }
                .setNegativeButton("Cancel") { dialog, id -> dialog.cancel() }
            val alert = builder.create()
            alert.show()
        }
    }


    override fun getItemCount(): Int {
        return itemList.size
    }
}