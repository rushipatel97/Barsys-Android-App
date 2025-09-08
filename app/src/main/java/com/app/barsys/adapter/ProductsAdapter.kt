package com.app.barsys.adapter

import android.content.Context
import android.content.Intent
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.activities.TermsConditionsScreen
import com.app.barsys.models.BlogPostModel
import com.app.barsys.utils.Config
import com.app.barsys.utils.Constants
import com.bumptech.glide.Glide

class ProductsAdapter(
    private val productsList: List<BlogPostModel>,
    private val mContext: Context,
) :
    RecyclerView.Adapter<ProductsAdapter.ProductsViewHolder>() {

    inner class ProductsViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val barsIv: ImageView = itemView.findViewById(R.id.bars_iv)
        val titleTv: TextView = itemView.findViewById(R.id.titleTv)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductsViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_bars_layout, parent, false)
        return ProductsViewHolder(view)
    }

    override fun onBindViewHolder(holder: ProductsViewHolder, position: Int) {
        val bars = productsList[position]

        Glide.with(mContext).load(bars.imageUrl)
            .placeholder(mContext.resources.getDrawable(R.drawable.thumbnail)).into(holder.barsIv)
        holder.titleTv.text = bars.title

        holder.itemView.setOnClickListener {
            val intent = Intent(mContext, TermsConditionsScreen::class.java)
            val phoneNumber = Config.getPrefString(Constants.phoneNumber) ?: ""
            var url =   if (phoneNumber.startsWith("+91")) {
                "https://barsys.com/in/product/barsys-20"

                Log.d("PhoneCheck", "Starts with +91")
            } else {
                "https://barsys.com/us/product/barsys-20"
                Log.d("PhoneCheck", "Other country code")
            }
            if (position == 0) {
                 url =   if (phoneNumber.startsWith("+91")) {
                    "https://barsys.com/in/product/coaster-20"

                    Log.d("PhoneCheck", "Starts with +91")
                } else {
                    "https://barsys.com/us/product/coaster-20"
                    Log.d("PhoneCheck", "Other country code")
                }
            } else if (position == 1) {
                 url =   if (phoneNumber.startsWith("+91")) {
                    "https://barsys.com/in/product/barsys-360"

                    Log.d("PhoneCheck", "Starts with +91")
                } else {
                    "https://barsys.com/us/product/barsys-360"
                    Log.d("PhoneCheck", "Other country code")
                }
            }
            intent.putExtra("url", url)
            intent.putExtra("terms", bars.title)
            mContext.startActivity(intent)
        }
    }

    override fun getItemCount(): Int {
        return productsList.size
    }
}