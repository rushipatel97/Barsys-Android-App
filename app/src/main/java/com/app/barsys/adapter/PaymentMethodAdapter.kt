package com.app.barsys.adapter

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.activities.AddAddressActivity
import com.app.barsys.activities.NewPaymentMethodActivity
import com.app.barsys.activities.RecipeActivity
import com.app.barsys.models.BlogPostModel
import com.makeramen.roundedimageview.RoundedImageView

class PaymentMethodAdapter(
    private val paymentList: ArrayList<BlogPostModel>,
    private val mContext: Context
) :
    RecyclerView.Adapter<PaymentMethodAdapter.SavedAddressViewHolder>() {
    inner class SavedAddressViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val selectionIv: ImageView = itemView.findViewById(R.id.selectionIv)
        val editIv: ImageView = itemView.findViewById(R.id.editIv)
        val cardNumberTv: TextView = itemView.findViewById(R.id.cardNumberTv)
        val cardNameTv: TextView = itemView.findViewById(R.id.cardNameTv)
        val nameTv: TextView = itemView.findViewById(R.id.nameTv)
        val addPaymentMethodTv: TextView = itemView.findViewById(R.id.addPaymentMethodTv)
        val titleTv: TextView = itemView.findViewById(R.id.titleTv)
        val addPaymentMethodLayout: RelativeLayout =
            itemView.findViewById(R.id.addPaymentMethodLayout)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SavedAddressViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_payment_method_layout, parent, false)
        return SavedAddressViewHolder(view)
    }

    @SuppressLint("NotifyDataSetChanged")
    override fun onBindViewHolder(holder: SavedAddressViewHolder, position: Int) {
        val paymentMethod = paymentList[position]
        holder.cardNumberTv.text = paymentMethod.title
        holder.cardNameTv.text = paymentMethod.subTitle
        holder.nameTv.text = paymentMethod.readTime
        if (paymentMethod.isLike) {
            holder.selectionIv.setImageResource(R.drawable.select_round_2)
        } else {
            holder.selectionIv.setImageResource(R.drawable.de_select_round_2)
        }
        if (position == paymentList.size - 1) {
            holder.addPaymentMethodLayout.visibility = View.VISIBLE
        } else {
            holder.addPaymentMethodLayout.visibility = View.GONE
        }
        holder.selectionIv.setOnClickListener {
            paymentList.filter { it.isLike == true }.map { it.isLike = false }
            paymentList.get(position).isLike = true
            notifyDataSetChanged()
        }
        holder.addPaymentMethodTv.setOnClickListener {
            val intent = Intent(mContext, NewPaymentMethodActivity::class.java)
            mContext.startActivity(intent)
        }
    }

    override fun getItemCount(): Int {
        return paymentList.size
    }
}