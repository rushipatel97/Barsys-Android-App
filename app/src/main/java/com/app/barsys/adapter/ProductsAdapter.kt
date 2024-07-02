package com.app.barsys.adapter

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.activities.TermsConditionsScreen
import com.app.barsys.models.BlogPostModel
import com.bumptech.glide.Glide
import com.makeramen.roundedimageview.RoundedImageView

class ProductsAdapter(
    private val productsList: List<BlogPostModel>,
    private val mContext: Context,
) :
    RecyclerView.Adapter<ProductsAdapter.ProductsViewHolder>() {

    inner class ProductsViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val barsIv: RoundedImageView = itemView.findViewById(R.id.bars_iv)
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
            var url = "https://thebarsys.com/product-details.html"
            if (position == 0) {
                url = "https://thebarsys.com/barsys-360-product-details.html"
            } else if (position == 1) {
                url = "https://thebarsys.com/coaster-2-0-product-details.html"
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