package com.app.barsys.activities

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.adapter.AllMixListAdapter
import com.app.barsys.adapter.MixListDetailsAdapter
import com.app.barsys.models.BlogPostModel

class MixListDetailsActivity : AppCompatActivity() {
    lateinit var back_img: ImageView
    lateinit var titleTv: TextView
    lateinit var mixListDetailsRv: RecyclerView
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_mix_list_details)
        init()
        setData()
    }

    private fun setData() {
        var allMixList: ArrayList<BlogPostModel> = ArrayList()
        allMixList.add(
            BlogPostModel(
                R.drawable.mixlist_details_bg_1,
                "Lorem ipsum dolor",
                "Lorem ipsum, Lorem ipsum",
                false,
                "2"
            )
        )
        allMixList.add(
            BlogPostModel(
                R.drawable.mixlist_details_bg_2,
                "Lorem ipsum dolor",
                "Lorem ipsum, Lorem ipsum",
                false,
                "2"
            )
        )
        allMixList.add(
            BlogPostModel(
                R.drawable.mixlist_details_bg_1,
                "Lorem ipsum dolor",
                "Lorem ipsum, Lorem ipsum",
                false,
                "2"
            )
        )
        allMixList.add(
            BlogPostModel(
                R.drawable.mixlist_details_bg_2,
                "Lorem ipsum dolor",
                "Lorem ipsum, Lorem ipsum",
                false,
                "2"
            )
        )
        allMixList.add(
            BlogPostModel(
                R.drawable.mixlist_details_bg_1,
                "Lorem ipsum dolor",
                "Lorem ipsum, Lorem ipsum",
                false,
                "2"
            )
        )
        allMixList.add(
            BlogPostModel(
                R.drawable.mixlist_details_bg_2,
                "Lorem ipsum dolor",
                "Lorem ipsum, Lorem ipsum",
                false,
                "2"
            )
        )


        val readyAdapter = MixListDetailsAdapter(allMixList, this)
        val layoutManager = LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)
        mixListDetailsRv.setLayoutManager(layoutManager)

        mixListDetailsRv.setAdapter(readyAdapter)
        mixListDetailsRv.setOnFlingListener(null)
    }

    private fun init() {
        back_img = findViewById(R.id.back_img)
        titleTv = findViewById(R.id.titleTv)
        mixListDetailsRv = findViewById(R.id.mixListDetailsRv)
        back_img.setOnClickListener {
            finish()
        }
    }
}