package com.app.barsys.adapter

import android.content.Context
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.database.UserInventoryBaseModel
import com.app.barsys.database.UserInventoryMixerModel
import com.app.barsys.models.LiquorAndMixerItemModel
import com.app.barsys.utils.Config
import com.app.barsys.utils.Config.Companion.getPrefInt
import com.app.barsys.utils.Constants
import com.app.barsys.utils.Constants.AddUserInventoryBaseGetApiCall
import com.app.barsys.utils.Constants.AddUserInventoryMixerGetApiCall
import com.app.barsys.utils.Constants.userId

class AddIngredientsDialogAdapter(
    private var itemList: List<LiquorAndMixerItemModel>?,
    private val mContext: Context,
    private val selectType: Int,
    private val itemPosition: Int
) :
    RecyclerView.Adapter<AddIngredientsDialogAdapter.AddLiquorMixerInventoryViewHolder>() {
    var adapterCallback: AdapterCallback? = null

    interface AdapterCallback {
        fun onResultSelected(data: LiquorAndMixerItemModel, selectType: Int, position: Int)
    }

    inner class AddLiquorMixerInventoryViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {
        val title: TextView = itemView.findViewById(R.id.title)
        val subTitle: TextView = itemView.findViewById(R.id.subTitle)
        val firstCharTv: TextView = itemView.findViewById(R.id.firstCharTv)
        val headerLayout: RelativeLayout = itemView.findViewById(R.id.headerLayout)
        val itemLayout: RelativeLayout = itemView.findViewById(R.id.itemLayout)
        val iconIV: ImageView = itemView.findViewById(R.id.iconIV)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): AddLiquorMixerInventoryViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_add_liquor_mixer, parent, false)
        return AddLiquorMixerInventoryViewHolder(view)
    }

    override fun onBindViewHolder(holder: AddLiquorMixerInventoryViewHolder, position: Int) {
        Log.d("TAG", "checkMachineExistence API: ${Config.getPrefString(Constants.authToken)!!}")
        val item = itemList?.get(position)
        holder.firstCharTv.textSize = 20f
        holder.title.textSize = 16f
        holder.subTitle.textSize = 14f

        val layoutParams = holder.iconIV.layoutParams
        layoutParams.width = 30
        layoutParams.height = 30
        holder.iconIV.layoutParams = layoutParams

        if (item!!.showHeader!!) {
            holder.headerLayout.visibility = View.VISIBLE
            holder.firstCharTv.text = item.firstChar
        } else {
            holder.headerLayout.visibility = View.GONE
        }
        holder.title.text = item.title
        holder.subTitle.text = item.subTitle

        holder.itemLayout.setOnClickListener {
            adapterCallback?.onResultSelected(item, selectType, itemPosition)
        }
    }

    override fun getItemCount(): Int {
        return itemList!!.size
    }

    fun updateData(itemList: List<LiquorAndMixerItemModel>) {
        this.itemList = itemList
        notifyDataSetChanged()

    }

}