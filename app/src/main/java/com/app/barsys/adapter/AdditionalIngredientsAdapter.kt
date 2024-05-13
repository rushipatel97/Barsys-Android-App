package com.app.barsys.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.database.AppDatabase
import com.app.barsys.models.BlogPostModel
import com.app.barsys.models.CuratedIngredientsGarnishModel
import com.app.barsys.utils.Commons
import com.bumptech.glide.Glide
import com.makeramen.roundedimageview.RoundedImageView


class AdditionalIngredientsAdapter(
    private val garnishModel: List<CuratedIngredientsGarnishModel>,
    private val mContext: Context,
) :
    RecyclerView.Adapter<AdditionalIngredientsAdapter.BarsViewHolder>() {

    inner class BarsViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val nameTextView: TextView = itemView.findViewById(R.id.nameTextView)
        val valueTextView: TextView = itemView.findViewById(R.id.valueTextView)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BarsViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.adapter_additional_ingredients, parent, false)
        return BarsViewHolder(view)
    }

    override fun onBindViewHolder(holder: BarsViewHolder, position: Int) {
        val garnish = garnishModel[position]
        val name: String = AppDatabase.getDatabase(mContext)!!.garnishDao()!!
            .getNameById(garnish.fkIngredientGarnish)
        holder.nameTextView.text = name
        if (garnish.garnishQuantMetricName == null) {
            holder.valueTextView.text =
                garnish.garnishQuantValue.toString() + " " + if (Commons.pickerValue.size > garnish.garnishQuantMetric) Commons.pickerValue[garnish.garnishQuantMetric] else "Piece(s)"
        } else {
            holder.valueTextView.text =
                garnish.garnishQuantValue.toString() + " " + garnish.garnishQuantMetricName.toString()
        }
      //  holder.valueTextView.text = garnish.garnishQuantMetric.toString() + " " + garnish.garnishQuantMetricName
    }

    override fun getItemCount(): Int {
        return garnishModel.size
    }
}