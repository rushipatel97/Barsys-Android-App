package com.app.barsys.adapter

import android.content.Context
import android.graphics.Color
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
import com.app.barsys.application.BarsysApplication
import com.app.barsys.application.BarsysApplication.Companion.whichDeviceSelect
import com.app.barsys.models.LiquorAndMixerItemModel
import com.app.barsys.services.BluetoothService
import com.app.barsys.utils.Commons
import com.app.barsys.utils.Config
import com.app.barsys.utils.Constants
import kotlin.math.round

class SelectedIngredientsMixerAndGarnishAdapter(
    private val itemList: ArrayList<LiquorAndMixerItemModel>,
    private val mContext: Context,
    private val selectedType: Int,
    private val updateQuantity: UpdateQuantity,
    private val ingredientsDialog: IngredientsDialog? = null
) :
    RecyclerView.Adapter<SelectedIngredientsMixerAndGarnishAdapter.SelectedIngredientsMixerAndGarnishViewHolder>() {

    private var str_zero_proof: String = "0"

    interface UpdateQuantity {
        fun setQuantity(position: Int, qty: Double, selectedType: Int, isRemoved: Boolean)
    }

    interface IngredientsDialog {
        fun openIngredientsDialog(position: Int, selectedType: Int, item: LiquorAndMixerItemModel)
    }

    inner class SelectedIngredientsMixerAndGarnishViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {
        val title: TextView = itemView.findViewById(R.id.titleTv)
        val qtyTv: TextView = itemView.findViewById(R.id.qtyTv)
        val qtyTextTv: TextView = itemView.findViewById(R.id.qtyTextTv)
        val qtyTxtTv: TextView = itemView.findViewById(R.id.qtyTxtTv)
        val dropDownTitleTv: TextView = itemView.findViewById(R.id.dropDownTitleTv)
        val cancelImg: ImageView = itemView.findViewById(R.id.cancelImg)
        val minusSignTv: ImageView = itemView.findViewById(R.id.minusSignTv)
        val plusSignLayout: RelativeLayout = itemView.findViewById(R.id.plusSignLayout)
        val dropDownLayout: RelativeLayout = itemView.findViewById(R.id.dropDownLayout)
        val optionLayout: LinearLayout = itemView.findViewById(R.id.optionLayout)
        val qtyunit: TextView = itemView.findViewById(R.id.qtyTextTv)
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
        val item = itemList[position]
        val isMlSelect = Config.getPrefBooleanDefTrue(Constants.isMlSelect)

        if (isMlSelect) {
            val qty = round(item.qty).toInt().toString()
            holder.qtyTv.text = qty
            holder.qtyTxtTv.text = "ml"
        } else {
            val qty = String.format("%.2f", item.qty)
            holder.qtyTv.text = qty
            holder.qtyTxtTv.text = "oz"
        }

        if (whichDeviceSelect == Constants.IS_BARSYS_360 && (selectedType == 0 || selectedType == 1)) {
            holder.dropDownLayout.visibility = View.VISIBLE
            holder.qtyTxtTv.visibility = View.VISIBLE
            holder.dropDownTitleTv.text = item.title
            holder.title.text = item.parentTitle
            holder.dropDownLayout.setOnClickListener {
                if (ingredientsDialog != null) {
                    ingredientsDialog.openIngredientsDialog(position, selectedType, item)
                }
            }
        } else {
            holder.qtyTxtTv.visibility = View.VISIBLE
            holder.dropDownLayout.visibility = View.GONE
            holder.title.text = item.title
        }

        if (selectedType == 2) {
            holder.qtyTxtTv.visibility = View.GONE
            holder.optionLayout.visibility = View.GONE
        } else {
            holder.optionLayout.visibility = View.VISIBLE
        }
        if (selectedType == 3) {
            holder.qtyTxtTv.visibility = View.GONE
            holder.qtyTextTv.visibility = View.VISIBLE

            if (item.garnishQuantMetric.isNotEmpty() && item.garnishQuantMetric.isDigitsOnly()) {
                holder.qtyTextTv.text =
                    if (Commons.pickerValue.size > item.garnishQuantMetric.toInt()) Commons.pickerValue[item.garnishQuantMetric.toInt()] else "Piece(s)"
            }
        } else {
            holder.qtyTextTv.visibility = View.GONE
        }

        holder.cancelImg.setOnClickListener {
            updateQuantity.setQuantity(position, 0.0, selectedType, true)
        }

        holder.minusSignTv.setOnClickListener {
            var selectedQty: Double = holder.qtyTv.text.toString().toDouble()
            if (selectedQty > 0) {
                if (selectedType == 3) {
                    selectedQty -= 1.0
                    if (selectedQty > 50.0) {
                        selectedQty = 50.0
                    }
                    if (selectedQty <= 1) {
                        selectedQty = 1.0
                    }
                } else {
                    if (isMlSelect) {
                        if (selectedQty >= 5) {
                            selectedQty -= 5.0
                        } else {
                            selectedQty = 0.0
                        }
                    } else {
                        /*if (selectedQty >= 0.5) {
                            selectedQty -= 0.5
                        } else {
                            selectedQty = 0.0
                        }*/
                        if (selectedQty >= 0.25) {
                            selectedQty -= 0.25
                        } else {
                            selectedQty = 0.0
                        }
                    }
                }

                // selectedQty -= 0.5
                if (isMlSelect) {
                    if (selectedType == 3) {
                        if (selectedQty <= 1.0){
                            selectedQty = 1.0
                        }
                    } else {
                        if (selectedQty <= 6.0){
                            selectedQty = 6.0
                        }
                    }
                    holder.qtyTv.text = "${selectedQty.toInt()}"
                } else {
                    if (selectedQty <= 0.20){
                        selectedQty = 0.20
                    }
                    holder.qtyTv.text = "%.2f".format(selectedQty)
                }
                updateQuantity.setQuantity(position, selectedQty, selectedType, false)
            }
        }
        holder.plusSignLayout.setOnClickListener {
            var selectedQty: Double = holder.qtyTv.text.toString().toDouble()
            if (BluetoothService.mBindedService != null
                && BluetoothService.mBindedService!!.btConnect
                && whichDeviceSelect == Constants.IS_BARSYS_360
            ) {
                if (selectedQty < 750) {
                    if (selectedType == 3) {
                        selectedQty += 1
                        if (selectedQty > 50.0) {
                            selectedQty = 50.0
                        }
                        if (selectedQty <= 1) {
                            selectedQty = 1.0
                        }
                    } else {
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
                    }
                    if (isMlSelect) {
                        holder.qtyTv.text = "${selectedQty.toInt()}"
                    } else {
                        holder.qtyTv.text = "%.2f".format(selectedQty)
                    }
                    updateQuantity.setQuantity(position, selectedQty, selectedType, false)
                }
            } else {
                if (selectedQty < 1500) {
                    if (selectedType == 3) {
                        selectedQty += 1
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
                        holder.qtyTv.text = "${selectedQty.toInt()}"
                    } else {
                        holder.qtyTv.text = "%.2f".format(selectedQty)
                    }
                    updateQuantity.setQuantity(position, selectedQty, selectedType, false)
                }
            }
        }

        if (str_zero_proof == "1" && item.zeroProof == "0") {
            holder.title.setTextColor(Color.parseColor("#FF8F7B"))
            holder.qtyTv.setTextColor(Color.parseColor("#FF8F7B"))
            holder.qtyunit.setTextColor(Color.parseColor("#FF8F7B"))
            holder.qtyTextTv.setTextColor(Color.parseColor("#FF8F7B"))
        } else {
            holder.title.setTextColor(Color.parseColor("#FFFFFF"))
            holder.qtyTv.setTextColor(Color.parseColor("#FFFFFF"))
            holder.qtyunit.setTextColor(Color.parseColor("#FFFFFF"))
            holder.qtyTextTv.setTextColor(Color.parseColor("#FFFFFF"))
        }

    }
    override fun getItemCount(): Int {
        return itemList.size
    }

    fun setZeroProofIdentification(str_zero_proof: String) {
        this.str_zero_proof = str_zero_proof
        notifyDataSetChanged()
    }
}