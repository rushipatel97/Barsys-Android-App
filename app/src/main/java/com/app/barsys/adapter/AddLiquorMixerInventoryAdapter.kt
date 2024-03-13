package com.app.barsys.adapter

import android.app.Activity
import android.app.Activity.RESULT_OK
import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.models.LiquorAndMixerItemModel
import com.google.gson.Gson


class AddLiquorMixerInventoryAdapter(
    private val itemList: List<LiquorAndMixerItemModel>?,
    private val mContext: Context
) :
    RecyclerView.Adapter<AddLiquorMixerInventoryAdapter.AddLiquorMixerInventoryViewHolder>() {
    var adapterCallback: AdapterCallback? = null

    interface AdapterCallback {
        fun onResultSelected(resultCode: Int, data: LiquorAndMixerItemModel?)
    }

    inner class AddLiquorMixerInventoryViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {
        val title: TextView = itemView.findViewById(R.id.title)
        val subTitle: TextView = itemView.findViewById(R.id.subTitle)
        val firstCharTv: TextView = itemView.findViewById(R.id.firstCharTv)
        val headerLayout: RelativeLayout = itemView.findViewById(R.id.headerLayout)
        val itemLayout: RelativeLayout = itemView.findViewById(R.id.itemLayout)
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
        val item = itemList?.get(position)
        if (item!!.showHeader!!) {
            holder.headerLayout.visibility = View.VISIBLE
            holder.firstCharTv.text = item.firstChar
        } else {
            holder.headerLayout.visibility = View.GONE
        }
        holder.title.text = item.title
        holder.subTitle.text = item.subTitle

        holder.itemLayout.setOnClickListener {
            adapterCallback?.onResultSelected(Activity.RESULT_OK, item)
        }

    }

    override fun getItemCount(): Int {
        return itemList!!.size
    }
}