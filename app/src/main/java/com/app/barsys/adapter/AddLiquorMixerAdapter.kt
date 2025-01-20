package com.app.barsys.adapter

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.activities.AddLiquorAndMixerActivity
import com.app.barsys.activities.AddLiquorAndMixerActivity.Companion.isLiquorSelect
import com.app.barsys.activities.SelectQuantityActivity
import com.app.barsys.application.BarsysApplication
import com.app.barsys.models.LiquorAndMixerItemModel
import com.app.barsys.utils.Constants

class AddLiquorMixerAdapter(
    private val itemList: List<LiquorAndMixerItemModel>?,
    private val mContext: Context,
    private var isFromSearch: Boolean = false,
    private var isGarnishSelect: Int = -1,
    private var isIceSelect: Int = -1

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
        if (isFromSearch) {
            view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_ingredient_search, parent, false)
        } else {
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
            if (!isFromSearch && isIceSelect == -1 && isGarnishSelect != 1) {
                Log.e("TAG", "onBindViewHolder: 1=" )
                val intent = Intent(mContext, SelectQuantityActivity::class.java)
                intent.putExtra("item", item)
                intent.putExtra("isGarnishSelect", isGarnishSelect)
                if (BarsysApplication.whichDeviceSelect == Constants.IS_BARSYS_360) {
                 intent.putExtra("isFromStation", true)
                 intent.putExtra("checkozMlValidation", true)
                }
                (mContext as Activity).startActivityForResult(intent, 111)
            } else if (isIceSelect != -1 || isGarnishSelect == 1) {
                Log.e("TAG", "onBindViewHolder: 2=" )
                val intent = Intent()
                intent.putExtra("isLiquorSelect", isLiquorSelect)
                intent.putExtra("isGarnishSelect", AddLiquorAndMixerActivity.isGarnishSelect)
                intent.putExtra("isIceSelect", AddLiquorAndMixerActivity.isIceSelect)
                intent.putExtra("checkozMlValidation", false)
                intent.putExtra("item", item)
                (mContext as AddLiquorAndMixerActivity).setResult(
                    AppCompatActivity.RESULT_OK,
                    intent
                )
                (mContext as AddLiquorAndMixerActivity).finish()
            }

        }

    }

    override fun getItemCount(): Int {
        return itemList!!.size
    }
}