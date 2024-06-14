package com.app.barsys.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.core.text.isDigitsOnly
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.models.LiquorAndMixerItemModel
import com.app.barsys.utils.Commons
import com.app.barsys.utils.Config
import com.app.barsys.utils.Constants

class SelectedIngredientsMixerAndGarnishAdapter(
    private val itemList: ArrayList<LiquorAndMixerItemModel>,
    private val mContext: Context,
    private val selectedType: Int,
    private val updateQuantity: UpdateQuantity
) :
    RecyclerView.Adapter<SelectedIngredientsMixerAndGarnishAdapter.SelectedIngredientsMixerAndGarnishViewHolder>() {
    interface UpdateQuantity {
        fun setQuantity(position: Int, qty: Double, selectedType: Int, isRemoved: Boolean)
    }

    inner class SelectedIngredientsMixerAndGarnishViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {
        val title: TextView = itemView.findViewById(R.id.titleTv)
        val qtyTv: TextView = itemView.findViewById(R.id.qtyTv)
        val qtyTextTv: TextView = itemView.findViewById(R.id.qtyTextTv)
        val cancelImg: ImageView = itemView.findViewById(R.id.cancelImg)
        val minusSignTv: ImageView = itemView.findViewById(R.id.minusSignTv)
        val plusSignLayout: RelativeLayout = itemView.findViewById(R.id.plusSignLayout)
        val optionLayout: LinearLayout = itemView.findViewById(R.id.optionLayout)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): SelectedIngredientsMixerAndGarnishAdapter.SelectedIngredientsMixerAndGarnishViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_selected_ingredient_mixer_garnish, parent, false)
        return SelectedIngredientsMixerAndGarnishViewHolder(view)

    }

    override fun onBindViewHolder(
        holder: SelectedIngredientsMixerAndGarnishAdapter.SelectedIngredientsMixerAndGarnishViewHolder,
        position: Int
    ) {
        val item = itemList.get(position)
        holder.title.text = item.title
        var qty = item.qty.toString()
        holder.qtyTv.text = qty

        if (selectedType == 2) {
            holder.optionLayout.visibility = View.GONE
        } else {
            holder.optionLayout.visibility = View.VISIBLE
        }
        if (selectedType == 3) {
            holder.qtyTextTv.visibility = View.VISIBLE

            if (item.garnishQuantMetric.isNotEmpty() && item.garnishQuantMetric.isDigitsOnly()) {
                holder.qtyTextTv.text =
                    if (Commons.pickerValue.size > item.garnishQuantMetric.toInt()) Commons.pickerValue[item.garnishQuantMetric.toInt()] else "Piece(s)"
            }
        } else {
            holder.qtyTextTv.visibility = View.GONE
        }

        var isMlSelect = Config.getPrefBooleanDefTrue(Constants.isMlSelect)

        holder.cancelImg.setOnClickListener {
            updateQuantity.setQuantity(position, 0.0, selectedType, true)
        }
        holder.minusSignTv.setOnClickListener {
            var selectedQty: Double = holder.qtyTv.text.toString().toDouble()
            if (selectedQty > 0) {
                if (selectedType == 3) {
                    selectedQty -= 1
                } else {
                    if (isMlSelect) {
                        if (selectedQty >= 5) {
                            selectedQty -= 5
                        } else {
                            selectedQty = 0.0
                        }
                    } else {
                        if (selectedQty >= 0.5) {
                            selectedQty -= 0.5
                        } else {
                            selectedQty = 0.0
                        }

                    }
                }

                // selectedQty -= 0.5
                holder.qtyTv.text = "%.2f".format(selectedQty)
                updateQuantity.setQuantity(position, selectedQty, selectedType, false)
            }
        }
        holder.plusSignLayout.setOnClickListener {
            var selectedQty: Double = holder.qtyTv.text.toString().toDouble()
            if (selectedQty <= 270) {
                if (selectedType == 3) {
                    selectedQty += 1
                } else {
                    if (isMlSelect && selectedQty < 270) {
                        selectedQty += 5.0
                    } else if (!isMlSelect && selectedQty < 34) {
                        selectedQty += 0.5
                    }
                }

                holder.qtyTv.text = "%.2f".format(selectedQty)
                updateQuantity.setQuantity(position, selectedQty, selectedType, false)
            }
        }

    }

    override fun getItemCount(): Int {
        return itemList.size
    }
}