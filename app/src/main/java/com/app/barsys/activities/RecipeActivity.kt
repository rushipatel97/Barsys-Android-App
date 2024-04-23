package com.app.barsys.activities

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.FragmentPagerAdapter
import androidx.viewpager.widget.ViewPager
import com.app.barsys.R
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.database.AppDatabase
import com.app.barsys.fragments.AboutRecipeFragment
import com.app.barsys.fragments.RecipeDetailsFragment
import com.app.barsys.models.RecipeModel
import com.app.barsys.otamodule.app.ConnectionListener
import com.app.barsys.otamodule.app.ConnectionReceiver
import com.app.barsys.otamodule.app.ProgressListener
import com.app.barsys.otamodule.app.ProgressReceiver
import com.app.barsys.services.BluetoothService.Companion.mBindedService
import com.app.barsys.utils.Config
import com.app.barsys.utils.MoreOptionCustomDialog
import com.bumptech.glide.Glide

class RecipeActivity : BaseActivity(), ProgressListener, ConnectionListener {

    private lateinit var backImg: ImageView
    private lateinit var moreImg: ImageView
    private lateinit var likeImg: ImageView
    private lateinit var craftTv: TextView
    private lateinit var aboutTv: TextView
    private lateinit var recipeTv: TextView
    private lateinit var recipeViewPager: ViewPager
    private var isLike = false
    private lateinit var recipeModel: RecipeModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_recipe)

        activity = this
        ProgressReceiver.bindListener(this)
        ConnectionReceiver.bindListener(this)
        /*        setOnResume()
                bluetoothClick()*/
        val recipeId = intent.getIntExtra("recipeId", 0)
        recipeModel = AppDatabase.getDatabase(this)?.recipeDao()?.getFromId(recipeId)!!

        recipeModel = Config.getRecipe(this, recipeModel)

        init()
    }

    private fun init() {
        val imageViewPager = findViewById<ImageView>(R.id.imageViewPager)
        val titleTv = findViewById<TextView>(R.id.titleTv)
        val drinkByTextView = findViewById<TextView>(R.id.drinkByTextView)
        backImg = findViewById(R.id.back_img)
        likeImg = findViewById(R.id.like_img)
        aboutTv = findViewById(R.id.aboutTv)
        recipeTv = findViewById(R.id.recipeTv)
        craftTv = findViewById(R.id.craftTv)
        moreImg = findViewById(R.id.moreImg)
        recipeViewPager = findViewById(R.id.recipeViewPager)

        backImg.setOnClickListener {
            finish()
        }

        likeImg.setOnClickListener {
            isLike = !isLike
            if (isLike) {
                likeImg.setImageResource(R.drawable.heart_red_header_icon)
            } else {
                likeImg.setImageResource(R.drawable.heart_header_icon)
            }
        }

        Config.setLikeDislike(recipeModel.likedByYou, likeImg)

        craftTv.setOnClickListener {
            if (mBindedService != null && mBindedService!!.btConnect) {
                val recipeModel = AppDatabase.getDatabase(this)?.recipeDao()?.all
                val rModel = recipeModel!![15]

                val intent = Intent(this, PouringActivity::class.java)
                intent.putExtra("recipeModel", rModel)
                startActivity(intent)
            }
        }

        val buttons = listOf<TextView>(aboutTv, recipeTv)
        setViewPager(recipeViewPager, buttons)

        buttons.forEachIndexed { index, button ->
            button.setOnClickListener {
                // Change ViewPager page on button click
                recipeViewPager.currentItem = index

                // Update button backgrounds
                updateButtonBackgrounds(index, buttons)
            }
        }
        updateButtonBackgrounds(0, buttons)

        Glide.with(this).load(recipeModel.image).into(imageViewPager)
        titleTv.text = recipeModel.name
        val tags: String = Config.getTagList(recipeModel.tagName, -1)
        if (!tags.equals("", ignoreCase = true)) {
            drinkByTextView.text = tags
        } else {
            drinkByTextView.visibility = View.GONE
        }
        moreImg.setOnClickListener {
            val customDialog = MoreOptionCustomDialog(this, moreImg)
            customDialog.setCraftClickListener {
                val intent = Intent()
                intent.putExtra("tab", 1)
                setResult(RESULT_OK, intent)
                finish()
            }
            customDialog.setCreateClickListener {
                val intent = Intent()
                intent.putExtra("tab", 2)
                setResult(RESULT_OK, intent)
                finish()
            }
            customDialog.setExploreClickListener {
                val intent = Intent()
                intent.putExtra("tab", 3)
                setResult(RESULT_OK, intent)
                finish()
            }
            customDialog.setMyBarClickListener {
                val intent = Intent()
                intent.putExtra("tab", 4)
                setResult(RESULT_OK, intent)
                finish()
            }
            customDialog.setSearchClickListener {
                val intent = Intent()
                intent.putExtra("tab", 5)
                setResult(RESULT_OK, intent)
                finish()
            }

            customDialog.show()
        }
    }

    private fun setViewPager(viewPager: ViewPager, buttons: List<TextView>) {
        val fragmentAdapter = ViewPagerAdapter(supportFragmentManager)
        fragmentAdapter.addFragment(AboutRecipeFragment(recipeModel))
        fragmentAdapter.addFragment(RecipeDetailsFragment(recipeModel))
        viewPager.adapter = fragmentAdapter
        viewPager.offscreenPageLimit = 2
        recipeViewPager.addOnPageChangeListener(object : ViewPager.OnPageChangeListener {
            override fun onPageScrolled(
                position: Int,
                positionOffset: Float,
                positionOffsetPixels: Int
            ) {
                // Not needed for this example
            }

            override fun onPageSelected(position: Int) {
                // Update button backgrounds when ViewPager page changes
                updateButtonBackgrounds(position, buttons)
            }

            override fun onPageScrollStateChanged(state: Int) {
                // Not needed for this example
            }
        })
    }

    private fun updateButtonBackgrounds(selectedIndex: Int, buttons: List<TextView>) {
        // Update button backgrounds based on the selected index
        buttons.forEachIndexed { index, button ->
            val isSelected = index == selectedIndex
            val backgroundResource =
                if (isSelected) R.drawable.capsule_shape_fill_round_corner else R.drawable.capsule_shape_gray_fill_round_corner_28
            val textColor =
                if (isSelected) resources.getColor(R.color.black) else resources.getColor(R.color.white)
            button.setBackgroundResource(backgroundResource)
            button.setTextColor(textColor)
        }
    }

    private class ViewPagerAdapter constructor(manager: FragmentManager) :
        FragmentPagerAdapter(manager, BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT) {
        private val mFragmentList: MutableList<Fragment> = ArrayList()
        override fun getItem(position: Int): Fragment {
            return mFragmentList[position]
        }

        override fun getCount(): Int {
            return mFragmentList.size
        }

        fun addFragment(fragment: Fragment) {
            mFragmentList.add(fragment)
        }
    }

    override fun onConnectionChanged(state: Boolean) {

    }

    override fun onProgress(progress: Int, text: String) {
    }
}