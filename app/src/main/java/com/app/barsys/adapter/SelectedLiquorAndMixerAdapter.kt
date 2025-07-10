package com.app.barsys.adapter

import android.content.Context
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

class SelectedLiquorAndMixerAdapter(
    private val itemList: ArrayList<LiquorAndMixerItemModel>,
    private val mContext: Context,
    private val updateQuantity: UpdateQuantity
) :
    RecyclerView.Adapter<SelectedLiquorAndMixerAdapter.SelectedLiquorAndMixerViewHolder>() {
    interface UpdateQuantity {
        fun setQuantity(position: Int, qty: Double, isRemoved: Boolean)
    }

    inner class SelectedLiquorAndMixerViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {
        val title: TextView = itemView.findViewById(R.id.titleTv)
        val qtyTv: TextView = itemView.findViewById(R.id.qtyTv)
        val qtyTextTv: TextView = itemView.findViewById(R.id.qtyTextTv)
        val cancelImg: ImageView = itemView.findViewById(R.id.cancelImg)
        val minusSignTv: ImageView = itemView.findViewById(R.id.minusSignTv)
        val plusSignLayout: RelativeLayout = itemView.findViewById(R.id.plusSignLayout)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): SelectedLiquorAndMixerAdapter.SelectedLiquorAndMixerViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_selected_liquor_mixer, parent, false)
        return SelectedLiquorAndMixerViewHolder(view)

    }

    override fun onBindViewHolder(
        holder: SelectedLiquorAndMixerAdapter.SelectedLiquorAndMixerViewHolder,
        position: Int
    ) {
        val item = itemList[position]
        holder.title.text = item.title
        var isMlSelect = Config.getPrefBooleanDefTrue(Constants.isMlSelect)
        if (!isMlSelect) {
            /*holder.qtyTv.text = Constants.getOZToML(item.qty.toString())*/
            holder.qtyTv.text = String.format("%.2f", Constants.ozConverter(item.qty))
            holder.qtyTextTv.text = "oz"
        } else {
            holder.qtyTv.text = round(item.qty).toInt().toString()
            holder.qtyTextTv.text = "ml"
        }

        holder.cancelImg.setOnClickListener {
            itemList.removeAt(position)
            updateQuantity.setQuantity(position, 0.0, true)
            notifyDataSetChanged()
        }
        holder.minusSignTv.setOnClickListener {
            var selectedQty: Double = holder.qtyTv.text.toString().toDouble()
            if (selectedQty > 0) {
                if (isMlSelect) {
                    if (selectedQty >= 5) {
                        selectedQty -= 5.0
                    } else {
                        selectedQty = 0.0
                    }
                } else {
                    if (selectedQty >= 0.25) {
//                        selectedQty -= 0.5
                        selectedQty -= 0.25
                    } else {

                        selectedQty = 0.0
                    }
                }

                if (isMlSelect) {
                    if (selectedQty <= 6.0) {
                        selectedQty = 6.0
                    }
                    holder.qtyTv.text = selectedQty.toInt().toString()
                    holder.qtyTextTv.text = "ml"
                } else {
                    if (selectedQty <= 0.20) {
                        selectedQty = 0.20
                    }
                    holder.qtyTv.text = "%.2f".format(selectedQty)
                    holder.qtyTextTv.text = "oz"
                }
                updateQuantity.setQuantity(position, selectedQty, false)
            }
        }
        holder.plusSignLayout.setOnClickListener {
            var selectedQty: Double = holder.qtyTv.text.toString().toDouble()
            if (BluetoothService.mBindedService != null && BluetoothService.mBindedService!!.btConnect &&
                BarsysApplication.whichDeviceSelect == Constants.IS_BARSYS_360
            ) {
                if (isMlSelect && selectedQty < 750) {
                    selectedQty += 5.0
                } else if (!isMlSelect && selectedQty < 25.36) {
                    selectedQty += 0.20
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
                    selectedQty += 0.20
                }

                if (isMlSelect && selectedQty > 1500) {
                    selectedQty = 1500.0
                } else if (!isMlSelect && selectedQty > 50.72) {
                    selectedQty = 50.72
                }
            }

            if (isMlSelect) {
                holder.qtyTv.text = selectedQty.toInt().toString()
                holder.qtyTextTv.text = "ml"
            } else {
                holder.qtyTv.text = "%.2f".format(selectedQty)
                holder.qtyTextTv.text = "oz"
            }
            updateQuantity.setQuantity(position, selectedQty, false)

        }
    }

    override fun getItemCount(): Int {
        return itemList.size
    }
}