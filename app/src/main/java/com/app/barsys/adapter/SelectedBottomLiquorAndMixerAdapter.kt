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
import com.app.barsys.application.BarsysApplication
import com.app.barsys.models.LiquorAndMixerItemModel
import com.app.barsys.services.BluetoothService
import com.app.barsys.utils.Config
import com.app.barsys.utils.Constants
import kotlin.math.round

class SelectedBottomLiquorAndMixerAdapter(
    private val itemList: List<LiquorAndMixerItemModel>,
    private val mContext: Context,
    private val updateQuantity: UpdateQuantity
) :
    RecyclerView.Adapter<SelectedBottomLiquorAndMixerAdapter.SelectedLiquorAndMixerViewHolder>() {
    interface UpdateQuantity {
        fun setQuantity(position: Int, qty: Double)
    }

    inner class SelectedLiquorAndMixerViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {
        val title: TextView = itemView.findViewById(R.id.titleTv)
        val qtyTv: TextView = itemView.findViewById(R.id.qtyTv)
        val view1: View = itemView.findViewById(R.id.view1)
        val minusSignTv: ImageView = itemView.findViewById(R.id.minusSignTv)
        val plusSignLayout: RelativeLayout = itemView.findViewById(R.id.plusSignLayout)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): SelectedBottomLiquorAndMixerAdapter.SelectedLiquorAndMixerViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_liquor_mixer_bottom_sheet, parent, false)
        return SelectedLiquorAndMixerViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: SelectedBottomLiquorAndMixerAdapter.SelectedLiquorAndMixerViewHolder,
        position: Int
    ) {
        val item = itemList.get(position)
        holder.title.text = item.title
        val isMlSelect = Config.getPrefBooleanDefTrue(Constants.isMlSelect)
        if (!isMlSelect) {
            holder.qtyTv.text = String.format("%.2f",Constants.ozConverter(item.qty)) + " oz"
        } else {
            holder.qtyTv.text = round(item.qty).toInt().toString() + " ml"
        }
        holder.minusSignTv.setOnClickListener {
            var qtyList = holder.qtyTv.text.toString().split(" ")
            var selectedQty: Double = qtyList[0].toDouble()
            if (selectedQty > 0) {
                if (isMlSelect) {
                    if (selectedQty >= 5) {
                        selectedQty -= 5.0
                    } else {
                        selectedQty = 0.0
                    }
                } else {
                    if (selectedQty >= 0.20) {
                        selectedQty -= 0.25
                    } else {
                        selectedQty = 0.0
                    }
                }
                var postFix = "ml"
                val isMlSelect = Config.getPrefBooleanDefTrue(Constants.isMlSelect)

                if (!isMlSelect) {
                    postFix = "oz"
                }

                if (isMlSelect) {
                    if (selectedQty <= 6.0){
                        selectedQty = 6.0
                    }
                    holder.qtyTv.text = "${selectedQty.toInt()} $postFix"
                } else {
                    if (selectedQty <= 0.20){
                        selectedQty = 0.20
                    }
                    holder.qtyTv.text = "%.2f".format(selectedQty)+" $postFix"
                }
                updateQuantity.setQuantity(position, selectedQty)
            }
        }
        holder.plusSignLayout.setOnClickListener {
            val qtyList = holder.qtyTv.text.toString().split(" ")
            var selectedQty: Double = qtyList[0].toDouble()

            if (BluetoothService.mBindedService != null && BluetoothService.mBindedService!!.btConnect &&
                BarsysApplication.whichDeviceSelect == Constants.IS_BARSYS_360) {
                if (isMlSelect && selectedQty < 750) {
                    selectedQty += if (selectedQty == 0.0) {
                        6.0
                    } else {
                        5.0
                    }
                } else if (!isMlSelect && selectedQty < 25.36) {
                    selectedQty += if (selectedQty == 0.0) {
                        0.20
                    } else {
                        0.25
                    }
                }

                if (isMlSelect && selectedQty > 750) {
                    selectedQty = 750.0
                } else if (!isMlSelect && selectedQty > 25.36) {
                    selectedQty = 25.36
                }
            } else {
                if (isMlSelect && selectedQty < 1500) {
                    selectedQty += 5.0
                } else if (!isMlSelect && selectedQty < 50.72) {
                    selectedQty += 0.25
                }

                if (isMlSelect && selectedQty > 1500) {
                    selectedQty = 1500.0
                } else if (!isMlSelect && selectedQty > 50.72) {
                    selectedQty = 50.72
                }
            }
            var postFix = "ml"
            val isMlSelect = Config.getPrefBooleanDefTrue(Constants.isMlSelect)
            if (!isMlSelect) {
                postFix = "oz"
            }

            if (isMlSelect) {
                holder.qtyTv.text = "${selectedQty.toInt()} $postFix"
            } else {
                holder.qtyTv.text = "%.2f".format(selectedQty)+" $postFix"
            }
            updateQuantity.setQuantity(position, selectedQty)
        }

        if (position == itemList.size - 1) {
            holder.view1.visibility = View.INVISIBLE
        } else {
            holder.view1.visibility = View.VISIBLE
        }

    }

    override fun getItemCount(): Int {
        return itemList.size
    }
}