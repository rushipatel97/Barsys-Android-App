package com.app.barsys.adapter

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.activities.AddLiquorAndMixerActivity.Companion.isLiquorSelect
import com.app.barsys.activities.SelectQuantityActivity
import com.app.barsys.models.LiquorAndMixerItemModel
import com.google.gson.Gson

class AddLiquorMixerAdapter(
    private val itemList: List<LiquorAndMixerItemModel>?,
    private val mContext: Context,
    private var isFromSearch: Boolean = false,
    private var isGarnishSelect: Int = -1

) :
    RecyclerView.Adapter<AddLiquorMixerAdapter.AddLiquorMixerViewHolder>() {

    inner class AddLiquorMixerViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val title: TextView = itemView.findViewById(R.id.title)
        val subTitle: TextView = itemView.findViewById(R.id.subTitle)
        val firstCharTv: TextView = itemView.findViewById(R.id.firstCharTv)
        val headerLayout: RelativeLayout = itemView.findViewById(R.id.headerLayout)
        val itemLayout: RelativeLayout = itemView.findViewById(R.id.itemLayout)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AddLiquorMixerViewHolder {
        var view: View? = null
        if(isFromSearch){
            view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_ingredient_search, parent, false)
        }else{
            view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_add_liquor_mixer, parent, false)
        }

        return AddLiquorMixerViewHolder(view)
    }

    override fun onBindViewHolder(holder: AddLiquorMixerViewHolder, position: Int) {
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
            if (!isFromSearch) {
                val intent = Intent(mContext, SelectQuantityActivity::class.java)
                intent.putExtra("item", item)
                intent.putExtra("isGarnishSelect", isGarnishSelect)
                (mContext as Activity).startActivityForResult(intent, 111)
            }

        }

    }

    override fun getItemCount(): Int {
        return itemList!!.size
    }
}