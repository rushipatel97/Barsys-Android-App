package com.app.barsys.activities

import android.content.res.ColorStateList
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.core.content.res.ResourcesCompat
import com.app.barsys.R
import com.app.barsys.baseclass.BaseActivity

class BarsysGuideActivity : BaseActivity() {
    private lateinit var imageView1: ImageView
    private lateinit var imageView2: ImageView
    private lateinit var imageView3: ImageView
    private lateinit var imageView4: ImageView
    private lateinit var barsysImg: ImageView
    private lateinit var exploreArrowIv: ImageView
    private lateinit var menuArrowIv: ImageView
    private lateinit var nextIv: ImageView
    private lateinit var myBarArrowIv: ImageView
    private lateinit var createArrowIv: ImageView
    private lateinit var craftArrowIv: ImageView
    private lateinit var tabTextView1: TextView
    private lateinit var tabTextView2: TextView
    private lateinit var tabTextView3: TextView
    private lateinit var tabTextView4: TextView
    private lateinit var titleTv: TextView
    private lateinit var descriptionTv: TextView
    private lateinit var skipTv: TextView
    private lateinit var exploreHighLightIv: RelativeLayout
    private lateinit var myBarHighLightIv: RelativeLayout
    private lateinit var craftHighLightIv: RelativeLayout
    private lateinit var createHighLightIv: RelativeLayout
    private lateinit var menuLayout: RelativeLayout
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_barsys_guide)
        init()
        clickListener()
    }

    private fun clickListener() {
        skipTv.setOnClickListener {
            finish()
        }
        nextIv.setOnClickListener {
            if (exploreHighLightIv.visibility == View.VISIBLE) {
                exploreHighLightIv.visibility = View.INVISIBLE
                exploreArrowIv.visibility = View.GONE
                myBarHighLightIv.visibility = View.VISIBLE
                myBarArrowIv.visibility = View.VISIBLE
                titleTv.text = "My Bar"
                descriptionTv.text =
                    "Easily add, track, and manage your liquor and mixer inventory in one place!"
            } else if (myBarHighLightIv.visibility == View.VISIBLE) {
                myBarHighLightIv.visibility = View.INVISIBLE
                myBarArrowIv.visibility = View.GONE
                craftHighLightIv.visibility = View.VISIBLE
                craftArrowIv.visibility = View.VISIBLE
                titleTv.text = "Craft"
                descriptionTv.text =
                    "Discover cocktail recipes you can mix with your current inventory from \"My Bar\"!"
            } else if (craftHighLightIv.visibility == View.VISIBLE) {
                craftHighLightIv.visibility = View.INVISIBLE
                craftArrowIv.visibility = View.GONE
                createHighLightIv.visibility = View.VISIBLE
                createArrowIv.visibility = View.VISIBLE
                titleTv.text = "Create"
                descriptionTv.text =
                    "Craft unique cocktails from your inventory, or explore Barsys-curated recipes and customize them as you like!"
            } else if (createHighLightIv.visibility == View.VISIBLE) {
                createHighLightIv.visibility = View.INVISIBLE
                createArrowIv.visibility = View.GONE
                menuLayout.visibility = View.VISIBLE
                menuArrowIv.visibility = View.VISIBLE
                titleTv.text = "Menu"
                descriptionTv.text =
                    "Your one-stop destination for managing your account and customizing your app experience."
            } else if (menuLayout.visibility == View.VISIBLE) {
                finish()
            }
        }
        barsysImg.setOnClickListener {
            finish()
        }
    }

    private fun init() {
        val homeView: View = findViewById(R.id.homeView)
        val createView: View = findViewById(R.id.createView)
        val exploreView: View = findViewById(R.id.exploreView)
        val myBarView: View = findViewById(R.id.myBarView)
        exploreHighLightIv = findViewById(R.id.exploreHighLightIv)
        myBarHighLightIv = findViewById(R.id.myBarHighLightIv)
        craftHighLightIv = findViewById(R.id.craftHighLightIv)
        createHighLightIv = findViewById(R.id.createHighLightIv)
        titleTv = findViewById(R.id.titleTv)
        descriptionTv = findViewById(R.id.descriptionTv)
        skipTv = findViewById(R.id.skipTv)
        nextIv = findViewById(R.id.nextIv)
        exploreArrowIv = findViewById(R.id.exploreArrowIv)
        myBarArrowIv = findViewById(R.id.myBarArrowIv)
        craftArrowIv = findViewById(R.id.craftArrowIv)
        createArrowIv = findViewById(R.id.createArrowIv)
        menuArrowIv = findViewById(R.id.menuArrowIv)
        menuLayout = findViewById(R.id.menuLayout)
        barsysImg = findViewById(R.id.barsysImg)

        exploreHighLightIv.visibility = View.VISIBLE
        exploreArrowIv.visibility = View.VISIBLE

        imageView1 = homeView.findViewById(R.id.imageView)
        tabTextView1 = homeView.findViewById(R.id.tabTextView)

        imageView2 = createView.findViewById(R.id.imageView)
        tabTextView2 = createView.findViewById(R.id.tabTextView)

        imageView3 = exploreView.findViewById(R.id.imageView)
        tabTextView3 = exploreView.findViewById(R.id.tabTextView)

        imageView4 = myBarView.findViewById(R.id.imageView)
        tabTextView4 = myBarView.findViewById(R.id.tabTextView)

        tabTextView1.text = "Craft"
        tabTextView2.text = "Create"
        tabTextView3.text = "Explore"
        tabTextView4.text = "MyBar"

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

        tabTextView1.setTextColor(resources.getColor(R.color.white))
        tabTextView2.setTextColor(resources.getColor(R.color.white))
        tabTextView3.setTextColor(resources.getColor(R.color.white))
        tabTextView4.setTextColor(resources.getColor(R.color.white))

        imageView1.imageTintList = ColorStateList.valueOf(resources.getColor(R.color.white))
        imageView2.imageTintList = ColorStateList.valueOf(resources.getColor(R.color.white))
        imageView3.imageTintList = ColorStateList.valueOf(resources.getColor(R.color.white))
        imageView4.imageTintList = ColorStateList.valueOf(resources.getColor(R.color.white))
    }

    override fun onBackPressed() {

    }
}