package com.app.barsys.activities

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.adapter.BlogPostAdapter
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.database.AppDatabase
import com.app.barsys.models.BlogsModel
import com.app.barsys.utils.MoreOptionCustomDialog

class BlogListActivity : BaseActivity() {
    private lateinit var backImg: ImageView
    private lateinit var moreIv: ImageView
    private lateinit var blogPostListRv: RecyclerView
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_blog_list)
        init()
        setData()
    }

    private fun setData() {
        val blogsModels: List<BlogsModel> = AppDatabase.getDatabase(this)!!
            .blogsDao()!!.all

        val layoutManager = LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)

        val readyAdapter = BlogPostAdapter(blogsModels, this)
        blogPostListRv.layoutManager = layoutManager
        blogPostListRv.adapter = readyAdapter
        blogPostListRv.onFlingListener = null
    }

    private fun init() {
        backImg = findViewById(R.id.backImg)
        moreIv = findViewById(R.id.moreIv)
        blogPostListRv = findViewById(R.id.blogPostListRv)
        backImg.setOnClickListener { finish() }
        moreIv.setOnClickListener {
            val customDialog = MoreOptionCustomDialog(this, moreIv)
            customDialog.show()
        }
    }
}