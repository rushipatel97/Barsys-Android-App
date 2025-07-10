package com.app.barsys.adapter

import android.content.Context
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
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

class AddLiquorMixerInventoryAdapter(
    private val itemList: List<LiquorAndMixerItemModel>?,
    private val mContext: Context,
    private val isLiquorInventorySelect: Boolean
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
        Log.d("TAG", "checkMachineExistence API: ${Config.getPrefString(Constants.authToken)!!}")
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
            //adapterCallback?.onResultSelected(Activity.RESULT_OK, item)

            if (!isLiquorInventorySelect) {
//                val brand: Int = AppDatabase.getDatabase(mContext)?.searchMappingDao()
//                    ?.getMixerBrandId(item.id)!!
                val userInventoryMixerModel = UserInventoryMixerModel(
                    0,
                    1,
                    0,
                    0,
                    0,
                    getPrefInt(userId),
                    item.id,
                    "0",
                    0,
                    0,
                    ""
                )
                (mContext as BaseActivity).addUserInventoryMixer(
                    mContext,
                    userInventoryMixerModel,
                    AddUserInventoryMixerGetApiCall
                )
            } else {
                val userInventoryBaseModel = UserInventoryBaseModel(
                    0,
                    1,
                    0,
                    0,
                    0,
                    getPrefInt(userId),
                    item.id,
                    "0",
                    0,
                    0,
                    ""
                )
                (mContext as BaseActivity).addUserInventoryBase(
                    mContext,
                    userInventoryBaseModel,
                    AddUserInventoryBaseGetApiCall
                )
            }
        }
    }

    override fun getItemCount(): Int {
        return itemList!!.size
    }
}