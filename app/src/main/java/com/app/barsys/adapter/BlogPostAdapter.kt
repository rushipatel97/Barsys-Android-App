package com.app.barsys.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.models.BlogPostModel
import com.makeramen.roundedimageview.RoundedImageView


class BlogPostAdapter(
    private val blogPostList: ArrayList<BlogPostModel>,
    private val mContext: Context,
) :
    RecyclerView.Adapter<BlogPostAdapter.BlogPostViewHolder>() {

    inner class BlogPostViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val blogPostIV: RoundedImageView = itemView.findViewById(R.id.blogPostIV)
        val likeBlogPost: ImageView = itemView.findViewById(R.id.likeBlogPost)
        val blogTitleTv: TextView = itemView.findViewById(R.id.blogTitleTv)
        val readTimeTv: TextView = itemView.findViewById(R.id.readTimeTv)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BlogPostViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_blog_post_layout, parent, false)
        return BlogPostViewHolder(view)
    }

    override fun onBindViewHolder(holder: BlogPostViewHolder, position: Int) {
        val blogPost = blogPostList[position]
        holder.blogPostIV.setImageResource(blogPost.imageUrl)
        holder.blogTitleTv.text = blogPost.title
        holder.readTimeTv.text = blogPost.readTime
    }

    override fun getItemCount(): Int {
        return blogPostList.size
    }
}