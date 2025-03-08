package com.app.barsys.activities

import android.app.Activity
import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.adapter.BlogPostAdapter
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.database.AppDatabase
import com.app.barsys.interfaces.ResponseInterface
import com.app.barsys.models.BlogsModel
import com.app.barsys.models.MedyoDataModel
import com.app.barsys.models.RecipeModel
import com.app.barsys.utils.AnalyticsEvent
import com.app.barsys.utils.Config
import com.app.barsys.utils.Constants
import com.app.barsys.utils.MoreOptionCustomDialog
import com.google.gson.Gson
import com.google.gson.JsonElement

class BlogListActivity : BaseActivity(), ResponseInterface {
    private lateinit var backImg: ImageView
    private lateinit var moreIv: ImageView
    private lateinit var titleTv: TextView
    private lateinit var noDataFoundTv: TextView
    private lateinit var blogPostListRv: RecyclerView
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_blog_list)
        init()
        val isFromMedyoData = intent.getBooleanExtra("isFromMedyoData", false)

        if (isFromMedyoData) {
            // moreIv.visibility=View.GONE
            val position = intent.getIntExtra("position", 0)
            val title = intent.getStringExtra("title")
            titleTv.text = title
            val fkUserId = Config.getPrefInt(Constants.userId)

            if (position == 3) {
                getBlogsMedyo(this, fkUserId.toString(), "getBlogsMedyo")
            } else if (position == 4) {
                getPopularBlogsMedyo(this, fkUserId.toString(), "getBlogsMedyo")
            }
        } else {
            setData()
        }
    }

    private fun setData() {
        val blogsModels: List<BlogsModel> = AppDatabase.getDatabase(this)!!
            .blogsDao()!!.allDesc

        val layoutManager = LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)

        val readyAdapter = BlogPostAdapter(blogsModels, this)
        blogPostListRv.layoutManager = layoutManager
        blogPostListRv.adapter = readyAdapter
        blogPostListRv.onFlingListener = null

        AnalyticsEvent().setPostCountFromVerticalRecyclerView(
            blogPostListRv, this, blogsModels, null,
            blogPostListRv.layoutManager as LinearLayoutManager
        )
    }

    private fun init() {
        registerScreenName(javaClass.simpleName)

        backImg = findViewById(R.id.backImg)
        moreIv = findViewById(R.id.moreIv)
        titleTv = findViewById(R.id.titleTv)
        noDataFoundTv = findViewById(R.id.noDataFoundTv)
        blogPostListRv = findViewById(R.id.blogPostListRv)
        backImg.setOnClickListener { finish() }
        moreIv.setOnClickListener {
            val customDialog = MoreOptionCustomDialog(this, moreIv)
            customDialog.show()
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == Constants.MoreOptionRequestCode && resultCode == Activity.RESULT_OK) {
            val isTabSelected: Int? = data?.getIntExtra("tab", 0)
            if (isTabSelected != null && isTabSelected != 0) {
                val intent = Intent()
                intent.putExtra("tab", isTabSelected)
                setResult(RESULT_OK, intent)
                finish()
            }
        }
    }

    override fun success(jsonElement: JsonElement?, tag: String?) {
        if (tag.equals("getBlogsMedyo", true)) {
            val response = parseJson(jsonElement!!)
            val blogsModels: ArrayList<BlogsModel> = ArrayList()

            if (response == null) {
                noDataFoundTv.visibility = View.VISIBLE
                return
            }

            for (item in response.items) {
                AppDatabase.getDatabase(this)?.blogsDao()?.get(item.itemId.toInt())?.let {
                    blogsModels.add(
                        it
                    )
                }
            }

            if (blogsModels.isNotEmpty()) {
                val layoutManager = LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)

                val readyAdapter = BlogPostAdapter(blogsModels, this)
                blogPostListRv.layoutManager = layoutManager
                blogPostListRv.adapter = readyAdapter
                blogPostListRv.onFlingListener = null

                AnalyticsEvent().setPostCountFromVerticalRecyclerView(
                    blogPostListRv, this, blogsModels, null,
                    blogPostListRv.layoutManager as LinearLayoutManager
                )
            }
        }
    }

    private fun parseJson(jsonString: JsonElement): MedyoDataModel? {
        if (jsonString.isJsonObject) {
            return Gson().fromJson(jsonString, MedyoDataModel::class.java)
        } else {
            return null
        }

    }
}