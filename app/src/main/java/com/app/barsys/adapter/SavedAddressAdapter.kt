package com.app.barsys.adapter

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.activities.AddAddressActivity
import com.app.barsys.activities.RecipeActivity
import com.app.barsys.models.BlogPostModel
import com.makeramen.roundedimageview.RoundedImageView

class SavedAddressAdapter(
    private val addressList: ArrayList<BlogPostModel>,
    private val mContext: Context
) :
    RecyclerView.Adapter<SavedAddressAdapter.SavedAddressViewHolder>() {
    inner class SavedAddressViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val selectionIv: ImageView = itemView.findViewById(R.id.selectionIv)
        val editIv: ImageView = itemView.findViewById(R.id.editIv)
        val titleAddressTv: TextView = itemView.findViewById(R.id.titleAddressTv)
        val subTitleTv: TextView = itemView.findViewById(R.id.subTitleTv)
        val addNewAddressTv: TextView = itemView.findViewById(R.id.addNewAddressTv)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SavedAddressViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_saved_address_layout, parent, false)
        return SavedAddressViewHolder(view)
    }

    @SuppressLint("NotifyDataSetChanged")
    override fun onBindViewHolder(holder: SavedAddressViewHolder, position: Int) {
        val address = addressList[position]
        holder.titleAddressTv.text = address.title
        holder.subTitleTv.text = address.subTitle
        if (address.isLike) {
            holder.selectionIv.setImageResource(R.drawable.select_round_2)
        } else {
            holder.selectionIv.setImageResource(R.drawable.de_select_round_2)
        }
        if (position == 0) {
            holder.addNewAddressTv.visibility = View.VISIBLE
        } else {
            holder.addNewAddressTv.visibility = View.GONE
        }
        holder.selectionIv.setOnClickListener {
            addressList.filter { it.isLike == true }.map { it.isLike = false }
            addressList.get(position).isLike = true
            notifyDataSetChanged()
        }
        holder.addNewAddressTv.setOnClickListener {
            val intent = Intent(mContext, AddAddressActivity::class.java)
            mContext.startActivity(intent)
        }
    }

    override fun getItemCount(): Int {
        return addressList.size
    }
}