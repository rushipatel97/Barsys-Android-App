package com.app.barsys.activities

import android.content.res.ColorStateList
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.res.ResourcesCompat
import com.app.barsys.R
import com.app.barsys.baseclass.BaseActivity

class BarsysGuideActivity : BaseActivity() {
    private lateinit var imageView1: ImageView
    private lateinit var imageView2: ImageView
    private lateinit var imageView3: ImageView
    private lateinit var imageView4: ImageView
    private lateinit var imageView5: ImageView
    private lateinit var tabTextView1: TextView
    private lateinit var tabTextView2: TextView
    private lateinit var tabTextView3: TextView
    private lateinit var tabTextView4: TextView
    private lateinit var tabTextView5: TextView
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_barsys_guide)
        init()
    }

    private fun init() {
        val homeView: View = findViewById(R.id.homeView)
        val createView: View = findViewById(R.id.createView)
        val exploreView: View = findViewById(R.id.exploreView)
        val myBarView: View = findViewById(R.id.myBarView)
        val moreView: View = findViewById(R.id.moreView)

        imageView1 = homeView.findViewById(R.id.imageView)
        tabTextView1 = homeView.findViewById(R.id.tabTextView)

        imageView2 = createView.findViewById(R.id.imageView)
        tabTextView2 = createView.findViewById(R.id.tabTextView)

        imageView3 = exploreView.findViewById(R.id.imageView)
        tabTextView3 = exploreView.findViewById(R.id.tabTextView)

        imageView4 = myBarView.findViewById(R.id.imageView)
        tabTextView4 = myBarView.findViewById(R.id.tabTextView)

        imageView5 = moreView.findViewById(R.id.imageView)
        tabTextView5 = moreView.findViewById(R.id.tabTextView)

        tabTextView1.text = "Craft"
        tabTextView2.text = "Create"
        tabTextView3.text = "Explore"
        tabTextView4.text = "MyBar"
        tabTextView5.text = "Search"

        imageView1.setImageDrawable(
            ResourcesCompat.getDrawable(
                resources, R.drawable.home_img, null
            )
        )
        imageView2.setImageDrawable(
            ResourcesCompat.getDrawable(
                resources, R.drawable.create_img, null
            )
        )
        imageView3.setImageDrawable(
            ResourcesCompat.getDrawable(
                resources, R.drawable.barsys_icon_explore, null
            )
        )
        imageView4.setImageDrawable(
            ResourcesCompat.getDrawable(
                resources, R.drawable.my_bar_img, null
            )
        )
        imageView5.setImageDrawable(
            ResourcesCompat.getDrawable(
                resources, R.drawable.search_img2, null
            )
        )

        tabTextView1.setTextColor(resources.getColor(R.color.white))
        tabTextView2.setTextColor(resources.getColor(R.color.white))
        tabTextView3.setTextColor(resources.getColor(R.color.white))
        tabTextView4.setTextColor(resources.getColor(R.color.white))
        tabTextView5.setTextColor(resources.getColor(R.color.white))

        imageView1.imageTintList = ColorStateList.valueOf(resources.getColor(R.color.white))
        imageView3.imageTintList = ColorStateList.valueOf(resources.getColor(R.color.white))
        imageView4.imageTintList = ColorStateList.valueOf(resources.getColor(R.color.white))
        imageView5.imageTintList = ColorStateList.valueOf(resources.getColor(R.color.white))
    }
}