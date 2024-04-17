package com.app.barsys.activities

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.adapter.EditMixListRecipeAdapter
import com.app.barsys.adapter.MixListDetailsAdapter
import com.app.barsys.models.BlogPostModel
import com.app.barsys.utils.Config

class CreateEditMixListActivity : AppCompatActivity() {
    private lateinit var backImg: ImageView
    private lateinit var titleTv: TextView
    private lateinit var editImageTv: TextView
    private lateinit var noDataFoundTv: TextView
    private lateinit var mixListNameEt: EditText
    private lateinit var mixListRecipeRv: RecyclerView
    private var isFromCreateMixList: Boolean = true
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_create_edit_mix_list)
        init()
        setData()
    }

    private fun setData() {
        if (isFromCreateMixList) {
            titleTv.text = "Create your Mixlist"
            editImageTv.text = "Add"
            noDataFoundTv.visibility = View.VISIBLE
            mixListRecipeRv.visibility = View.GONE
        } else {
            titleTv.text = "Edit your Mixlist"
            editImageTv.text = "Edit"
            var mixListName = intent.getStringExtra("mixListName")
            mixListNameEt.setText(mixListName)
            noDataFoundTv.visibility = View.GONE
            mixListRecipeRv.visibility = View.VISIBLE
            setAdapter()
        }
    }

    private fun setAdapter() {
        var blogPostModelList = ArrayList<BlogPostModel>()
        blogPostModelList.add(
            BlogPostModel(
                R.drawable.explore_recipe_item_bg_img,
                "Lorem ipsum dolor (2)",
                "Lorem ipsum, Lorem ipsum",
                false,
                "2"
            )
        )
        blogPostModelList.add(
            BlogPostModel(
                R.drawable.explore_recipe_item_bg_img,
                "Lorem ipsum dolor (2)",
                "Lorem ipsum, Lorem ipsum",
                false,
                "2"
            )
        )
        blogPostModelList.add(
            BlogPostModel(
                R.drawable.explore_recipe_item_bg_img,
                "Lorem ipsum dolor (2)",
                "Lorem ipsum, Lorem ipsum",
                false,
                "2"
            )
        )
        val readyAdapter = EditMixListRecipeAdapter(blogPostModelList, this)
        val layoutManager = LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)
        mixListRecipeRv.layoutManager = layoutManager
        mixListRecipeRv.adapter = readyAdapter
        mixListRecipeRv.onFlingListener = null
    }

    private fun init() {
        backImg = findViewById(R.id.backImg)
        titleTv = findViewById(R.id.titleTv)
        mixListNameEt = findViewById(R.id.mixListNameEt)
        editImageTv = findViewById(R.id.editImageTv)
        mixListRecipeRv = findViewById(R.id.mixListRecipeRv)
        noDataFoundTv = findViewById(R.id.noDataFoundTv)
        backImg.setOnClickListener { finish() }
        isFromCreateMixList = intent.getBooleanExtra("isFromCreateMixList", true)
    }
}