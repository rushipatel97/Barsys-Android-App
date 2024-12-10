package com.app.barsys.activities

import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.animation.PropertyValuesHolder
import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.util.Log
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
import com.app.barsys.fragments.AboutBarsFragment
import com.app.barsys.fragments.CocktailBarsFragment
import com.app.barsys.interfaces.ResponseInterface
import com.app.barsys.models.BarsDetailsModel
import com.app.barsys.models.BarsModel
import com.app.barsys.models.RecipeModel
import com.app.barsys.utils.CenterCropPlayerView
import com.app.barsys.utils.Constants
import com.app.barsys.utils.MoreOptionCustomDialog
import com.bumptech.glide.Glide
import com.google.android.exoplayer2.MediaItem
import com.google.android.exoplayer2.Player
import com.google.android.exoplayer2.SimpleExoPlayer
import com.google.gson.JsonElement
import com.makeramen.roundedimageview.RoundedImageView

class BarsActivity : BaseActivity(), ResponseInterface {
    private lateinit var backImg: ImageView
    private lateinit var moreIv: ImageView
    private lateinit var shareImg: ImageView
    private lateinit var aboutTv: TextView
    private lateinit var cocktailsTv: TextView
    private lateinit var barsViewPager: ViewPager
    private lateinit var imageViewPager: RoundedImageView
    private lateinit var titleTv: TextView
    private lateinit var playerView: CenterCropPlayerView
    private var mixologist: BarsModel? = null
    private var player: SimpleExoPlayer? = null
    private lateinit var cocktailFragment: CocktailBarsFragment
    private lateinit var aboutBarsFragment: AboutBarsFragment
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_bars)

        init()
    }

    private fun init() {
        shareImg = findViewById(R.id.shareImg)
        backImg = findViewById(R.id.backImg)
        aboutTv = findViewById(R.id.aboutTv)
        moreIv = findViewById(R.id.moreIv)
        cocktailsTv = findViewById(R.id.cocktailsTv)
        barsViewPager = findViewById(R.id.barsViewPager)
        imageViewPager = findViewById(R.id.imageViewPager)
        titleTv = findViewById(R.id.titleTv)
        playerView = findViewById(R.id.playerView)

        backImg.setOnClickListener { finish() }

        val buttons = listOf(aboutTv, cocktailsTv)

        buttons.forEachIndexed { index, button ->
            button.setOnClickListener {
                // Change ViewPager page on button click
                barsViewPager.currentItem = index

                // Update button backgrounds
                updateButtonBackgrounds(index, buttons)
            }
        }
        updateButtonBackgrounds(0, buttons)

        mixologist = intent.getParcelableExtra("bars")

        Log.d("TAG", "init: ${mixologist?.slug}")

        if (mixologist == null) {
            finish()
            return
        }
        shareImg.setOnClickListener {
            createDyanmicLinkForAll(
                mixologist!!.id,
                "bars",
                mixologist!!.name!!,
                mixologist!!.description!!,
                mixologist!!.imageUrl!!,
                this
            )
        }

        Glide.with(this).load(mixologist?.imageUrl)
            .placeholder(resources.getDrawable(R.drawable.thumbnail)).into(imageViewPager)
        titleTv.text = mixologist?.name

        setViewPager(barsViewPager, buttons)
        getBarBySlug(this, mixologist?.slug!!, "getBarBySlug")


        moreIv.setOnClickListener {
            val customDialog = MoreOptionCustomDialog(this, moreIv)
            customDialog.show()
        }
    }

    private fun setViewPager(viewPager: ViewPager, buttons: List<TextView>) {
        val fragmentAdapter = ViewPagerAdapter(supportFragmentManager)

        cocktailFragment = CocktailBarsFragment()
        aboutBarsFragment = AboutBarsFragment(mixologist)

        fragmentAdapter.addFragment(aboutBarsFragment)
        fragmentAdapter.addFragment(cocktailFragment)
        viewPager.adapter = fragmentAdapter
        viewPager.offscreenPageLimit = 2
        barsViewPager.addOnPageChangeListener(object : ViewPager.OnPageChangeListener {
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

    override fun success(jsonElement: JsonElement?, tag: String?) {
        if (tag.equals("getBarBySlug", ignoreCase = true)) {
            val barsDetailsModel = BarsDetailsModel.getBarsBySlug(jsonElement!!)
            if (cocktailFragment.isAdded && !barsDetailsModel!!.recipeModel.isNullOrEmpty()) {
                val tempRecipeList = ArrayList<RecipeModel>()
                for (recipe in barsDetailsModel!!.recipeModel) {
                    val recipeTemp =
                        AppDatabase.getDatabase(this)?.recipeDao()?.getFromId(recipe.id)
                    if (recipeTemp != null) {
                        tempRecipeList.add(recipeTemp)
                    }
                }
                cocktailFragment.setAdapter(tempRecipeList)
            }
            if (aboutBarsFragment.isAdded && !barsDetailsModel!!.location.isNullOrEmpty()) {
                aboutBarsFragment.updateName(barsDetailsModel?.location!!)
            }
            setVideoView(barsDetailsModel)
        }
    }

    private fun setVideoView(barsDetailsModel: BarsDetailsModel?) {
        player = SimpleExoPlayer.Builder(this).build()
        val zoomIn = ObjectAnimator.ofPropertyValuesHolder(
            imageViewPager,
            PropertyValuesHolder.ofFloat("scaleX", 1.1f),
            PropertyValuesHolder.ofFloat("scaleY", 1.1f)
        ).apply {
            duration = 1200 // Set the duration of the animation in milliseconds
            repeatCount = ObjectAnimator.INFINITE
            repeatMode = ObjectAnimator.REVERSE
        }

        // Zoom out animation
        val zoomOut = ObjectAnimator.ofPropertyValuesHolder(
            imageViewPager,
            PropertyValuesHolder.ofFloat("scaleX", 0.9f),
            PropertyValuesHolder.ofFloat("scaleY", 0.9f)
        ).apply {
            duration = 1000 // Set the duration of the animation in milliseconds
            repeatCount = ObjectAnimator.INFINITE
            repeatMode = ObjectAnimator.REVERSE
        }

        playerView.player = player
        playerView.useController = false

        val mediaItem = MediaItem.fromUri(barsDetailsModel!!.videoUrl!!)
        player!!.setMediaItem(mediaItem)

        player!!.prepare()
        player!!.play()

        Glide.with(this).load(barsDetailsModel.thumbImage).centerCrop()
            .into(imageViewPager)
        val zoomInOutAnimatorSet = AnimatorSet()
        zoomInOutAnimatorSet.playSequentially(
            zoomIn,
            zoomOut
        )
        imageViewPager.visibility = View.VISIBLE
        zoomInOutAnimatorSet.start()

        player!!.seekTo(0)
        player!!.addListener(object : Player.Listener {
            override fun onPlaybackStateChanged(state: Int) {
                when (state) {
                    Player.STATE_READY -> {
                        imageViewPager.visibility = View.GONE
                        zoomInOutAnimatorSet.cancel()
                    }

                    Player.STATE_BUFFERING -> {

                    }

                    Player.STATE_ENDED -> {
                        player!!.seekTo(0)
                    }
                }
            }
        })
        player!!.volume = 0f

    }

    override fun onDestroy() {
        super.onDestroy()
        if (player != null) {
            player!!.stop()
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

                if (isTabSelected == 2) {
                    val fromRecipeDetails: Boolean? =
                        data?.getBooleanExtra("fromRecipeDetails", false)

                    if (fromRecipeDetails == true) {
                        val recipeId: Int? = data?.getIntExtra("recipeId", 0)
                        val isCustom: Boolean? =
                            data?.getBooleanExtra("isCustom", false)
                        intent.putExtra("recipeId", recipeId)
                        intent.putExtra("fromRecipeDetails", true)
                        intent.putExtra("isCustom", isCustom)

                        val isFromParentChildCheck: Boolean? =
                            data?.getBooleanExtra("isFromParentChildCheck", false)
                        if (isFromParentChildCheck == true) {
                            val parentChildMapJson = data?.getStringExtra("parentChildMapJson")
                            intent.putExtra("parentChildMapJson", parentChildMapJson)
                            intent.putExtra("isFromParentChildCheck", true)
                        }
                    }
                }

                setResult(RESULT_OK, intent)
                finish()
            }
        }
    }
}