package com.app.barsys.activities

import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.animation.PropertyValuesHolder
import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.text.Html
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.core.widget.NestedScrollView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.adapter.AdapterWhattoPair
import com.app.barsys.adapter.RecipeAdapter
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.interfaces.ResponseInterface
import com.app.barsys.models.BarsDetailsModel
import com.app.barsys.models.BarsModel
import com.app.barsys.models.BlogsModel
import com.app.barsys.models.PostCountModel
import com.app.barsys.utils.AnalyticsEvent
import com.app.barsys.utils.CenterCropPlayerView
import com.app.barsys.utils.Config
import com.app.barsys.utils.Config.Companion.getPrefInt
import com.app.barsys.utils.Constants
import com.app.barsys.utils.Constants.PostCountApiCall
import com.app.barsys.utils.Constants.userId
import com.app.barsys.utils.MoreOptionCustomDialog
import com.bumptech.glide.Glide
import com.google.android.exoplayer2.MediaItem
import com.google.android.exoplayer2.Player
import com.google.android.exoplayer2.SimpleExoPlayer
import com.google.gson.JsonElement

class BlogDetailsActivity : BaseActivity(), ResponseInterface, RecipeAdapter.CraftCallBack {
    var blogPostId: Int = 0
    var fkUserId: Int = 0
    private lateinit var backImg: ImageView
    private lateinit var moreIv: ImageView
    private lateinit var blogImageView: ImageView
    private lateinit var videoImageView: ImageView
    private lateinit var playIcon: ImageView
    private lateinit var recipeTextView: TextView
    private var blogsModel: BlogsModel? = null
    private var recipesRecyclerView: RecyclerView? = null
    private var whatToPairRecyclerView: RecyclerView? = null
    private var whatToPairRecyclerView2: RecyclerView? = null
    private lateinit var playerView: CenterCropPlayerView
    private var player: SimpleExoPlayer? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_blog_details)
        init()
        blogPostId = intent.getIntExtra("blogPostId", 0)
        if (Config.getPrefString(Constants.authToken) != "") {
            updateViewOfNews(this, blogPostId, "updateviewofnews")
            fkUserId = getPrefInt(userId)
            getNewsdetails(this, blogPostId, "getNewsdetails")

            val postCountModel = PostCountModel(fkUserId, blogPostId, "2", 1)
            postCount(this, postCountModel, PostCountApiCall)
        } else {
            getCommonNewsDetails(this, blogPostId, "getNewsdetails")
        }


    }

    private fun init() {
        registerScreenName(javaClass.simpleName)

        backImg = findViewById(R.id.backImg)
        moreIv = findViewById(R.id.moreIv)
        recipeTextView = findViewById(R.id.recipeTextView)
        recipesRecyclerView = findViewById(R.id.recipesRecyclerView)
        whatToPairRecyclerView = findViewById(R.id.whatToPairRecyclerView)
        whatToPairRecyclerView2 = findViewById(R.id.whatToPairRecyclerView2)
        videoImageView = findViewById(R.id.videoImageView)
        playIcon = findViewById(R.id.playIcon)
        playerView = findViewById(R.id.playerView)
        backImg.setOnClickListener { finish() }
        moreIv.setOnClickListener {
            val customDialog = MoreOptionCustomDialog(this, moreIv)
            customDialog.show()
        }
    }

    override fun success(jsonElement: JsonElement?, tag: String?) {
        if (tag.equals("getNewsdetails", ignoreCase = true)) {
            blogsModel = BlogsModel.getBlog(jsonElement!!)

            val scrollView: NestedScrollView = findViewById(R.id.scrollView)

            val textView: TextView = findViewById(R.id.titleTextView)
            val readTimeTextView: TextView = findViewById(R.id.readTimeTextView)
            blogImageView = findViewById(R.id.imageView)

            val introductionView: View = findViewById(R.id.introductionView)
            val introTitle: TextView = introductionView.findViewById(R.id.headerTextView)
            val introDesc: TextView = introductionView.findViewById(R.id.seeAllTextView)

            val headingOneView: View = findViewById(R.id.headingOneView)
            val headingOneTitle: TextView = headingOneView.findViewById(R.id.headerTextView)
            val headingOneDesc: TextView = headingOneView.findViewById(R.id.seeAllTextView)

            val headingTwoView: View = findViewById(R.id.headingTwoView)
            val headingTwoTitle: TextView = headingTwoView.findViewById(R.id.headerTextView)
            val headingTwoDesc: TextView = headingTwoView.findViewById(R.id.seeAllTextView)

            val headingThreeView: View = findViewById(R.id.headingThreeView)
            val headingThreeTitle: TextView = headingThreeView.findViewById(R.id.headerTextView)
            val headingThreeDesc: TextView = headingThreeView.findViewById(R.id.seeAllTextView)

            val historyView: View = findViewById(R.id.historyView)
            val historyTitle: TextView = historyView.findViewById(R.id.headerTextView)
            val historyDesc: TextView = historyView.findViewById(R.id.seeAllTextView)

            val festiveView: View = findViewById(R.id.festiveView)
            val festiveTitle: TextView = festiveView.findViewById(R.id.headerTextView)
            val festiveDesc: TextView = festiveView.findViewById(R.id.seeAllTextView)

            val topTipsView: View = findViewById(R.id.topTipsView)
            val topTipsTitle: TextView = topTipsView.findViewById(R.id.headerTextView)
            val topTipsDesc: TextView = topTipsView.findViewById(R.id.seeAllTextView)

            val creativeWaysView: View = findViewById(R.id.creativeWaysView)
            val creativeWaysTitle: TextView = creativeWaysView.findViewById(R.id.headerTextView)
            val creativeWaysDesc: TextView = creativeWaysView.findViewById(R.id.seeAllTextView)

            val foodtoPairView: View = findViewById(R.id.foodtoPairView)
            val foodtoPairTitle: TextView = foodtoPairView.findViewById(R.id.headerTextView)
            val foodtoPairDesc: TextView = foodtoPairView.findViewById(R.id.seeAllTextView)

            val foodtoPairView2: View = findViewById(R.id.foodtoPairView2)
            val foodtoPair2Title: TextView = foodtoPairView2.findViewById(R.id.headerTextView)
            val foodtoPair2Desc: TextView = foodtoPairView2.findViewById(R.id.seeAllTextView)

            val conclusionView: View = findViewById(R.id.conclusionView)
            val conclusionTitle: TextView = conclusionView.findViewById(R.id.headerTextView)
            val conclusionDesc: TextView = conclusionView.findViewById(R.id.seeAllTextView)


            blogsModel = BlogsModel.getBlog(jsonElement)

            Glide.with(this).load(blogsModel!!.image_url)
                .placeholder(resources.getDrawable(R.drawable.thumbnail)).into(blogImageView)
            textView.text = blogsModel!!.title
            readTimeTextView.text = blogsModel!!.readtime

            if (!blogsModel!!.introduction_description!!.trim().equals("", ignoreCase = true)) {
                introTitle.text = Html.fromHtml(blogsModel!!.introduction_heading!!.trim())
                introDesc.text = Html.fromHtml(blogsModel!!.introduction_description!!.trim())
            } else {
                introductionView.visibility = View.GONE
            }

            if (!blogsModel!!.history_description!!.trim().equals("", ignoreCase = true)) {
                historyTitle.text = Html.fromHtml(blogsModel!!.history!!.trim())
                historyDesc.text = Html.fromHtml(blogsModel!!.history_description!!.trim())
            } else {
                historyView.visibility = View.GONE
            }

            if (!blogsModel!!.description!!.trim().equals("", ignoreCase = true)) {
                festiveTitle.text = Html.fromHtml(blogsModel!!.heading!!.trim())
                festiveDesc.text = Html.fromHtml(blogsModel!!.description!!.trim())
            } else {
                festiveView.visibility = View.GONE
            }

            if (!blogsModel!!.heading1!!.trim().equals("", ignoreCase = true)) {
                headingOneTitle.text = Html.fromHtml(blogsModel!!.heading1!!.trim())
            } else {
                headingOneTitle.visibility = View.GONE
            }

            if (!blogsModel!!.description1!!.trim().equals("", ignoreCase = true)) {
                headingOneDesc.text = Html.fromHtml(blogsModel!!.description1!!.trim())
            } else {
                headingOneDesc.visibility = View.GONE
            }

            if (!blogsModel!!.heading2!!.trim().equals("", ignoreCase = true)) {
                headingTwoTitle.text = Html.fromHtml(blogsModel!!.heading2!!.trim())
            } else {
                headingTwoTitle.visibility = View.GONE
            }

            if (!blogsModel!!.description2!!.trim().equals("", ignoreCase = true)) {
                headingTwoDesc.text = Html.fromHtml(blogsModel!!.description2!!.trim())
            } else {
                headingTwoDesc.visibility = View.GONE
            }

            if (!blogsModel!!.heading3!!.trim().equals("", ignoreCase = true)) {
                headingThreeTitle.text = Html.fromHtml(blogsModel!!.heading3!!.trim())
            } else {
                headingThreeTitle.visibility = View.GONE
            }

            if (!blogsModel!!.description3!!.trim().equals("", ignoreCase = true)) {
                headingThreeDesc.text = Html.fromHtml(blogsModel!!.description3!!.trim())
            } else {
                headingThreeDesc.visibility = View.GONE
            }

            if (blogsModel!!.recipeModel.isNotEmpty()) {
                val recipeModel = Config.getRecipes(this, blogsModel!!.recipeModel)

                val stationReadyHomeAdapter = RecipeAdapter(recipeModel, this, this)
                recipesRecyclerView!!.layoutManager = LinearLayoutManager(this)
                recipesRecyclerView!!.adapter = stationReadyHomeAdapter

                AnalyticsEvent().setRecipeCountFromVerticalRecyclerView(
                    recipesRecyclerView!!,
                    this,
                    recipeModel,
                    recipesRecyclerView!!.layoutManager as LinearLayoutManager
                )
            } else {
                recipesRecyclerView!!.visibility = View.GONE
                recipeTextView!!.visibility = View.GONE
            }

            if (!blogsModel!!.toptips!!.trim().equals("", ignoreCase = true)) {
                topTipsTitle.text = "Top Tips"
                topTipsDesc.text = Html.fromHtml(blogsModel!!.toptips!!.trim())
            } else {
                topTipsView.visibility = View.GONE
            }

            if (!blogsModel!!.creativeway!!.trim().equals("", ignoreCase = true)) {
                creativeWaysTitle.text = "Creative Way"
                creativeWaysDesc.text = Html.fromHtml(blogsModel!!.creativeway!!.trim())
            } else {
                creativeWaysView.visibility = View.GONE
            }

            /* if (!blogsModel!!.whattopair1_description!!.trim().equals("", ignoreCase = true)) {
                 whatToPairRecyclerView!!.visibility = View.VISIBLE
                 foodtoPairTitle.text = Html.fromHtml(blogsModel!!.whattopair1_heading!!.trim())
                 foodtoPairDesc.text = Html.fromHtml(blogsModel!!.whattopair1_description!!.trim())

                 val adapterWhattoPair = AdapterWhattoPair(this, blogsModel!!.whatToPairModel1)
                 whatToPairRecyclerView!!.layoutManager = LinearLayoutManager(this)
                 whatToPairRecyclerView!!.adapter = adapterWhattoPair

             } else {
                 foodtoPairView.visibility = View.GONE
                 whatToPairRecyclerView!!.visibility = View.GONE
             }*/

            // hide paire1
            foodtoPairView.visibility = View.GONE
            whatToPairRecyclerView!!.visibility = View.GONE

            if (!blogsModel!!.whattopair2_description!!.trim().equals("", ignoreCase = true)) {
                whatToPairRecyclerView2!!.visibility = View.VISIBLE
                foodtoPair2Title.text = Html.fromHtml(blogsModel!!.whattopair2_heading!!.trim())
                foodtoPair2Desc.text = Html.fromHtml(blogsModel!!.whattopair2_description!!.trim())

                val adapterWhattoPair2 = AdapterWhattoPair(this, blogsModel!!.whatToPairModel2)
                whatToPairRecyclerView2!!.layoutManager = LinearLayoutManager(this)
                whatToPairRecyclerView2!!.adapter = adapterWhattoPair2
            } else {
                foodtoPairView2.visibility = View.GONE
                whatToPairRecyclerView2!!.visibility = View.GONE
            }

            if (!blogsModel!!.conclusion!!.trim().equals("", ignoreCase = true)) {
                conclusionTitle.text = "Conclusion"
                conclusionDesc.text = Html.fromHtml(blogsModel!!.conclusion!!.trim())
            } else {
                conclusionView.visibility = View.GONE
            }

            if (!blogsModel!!.video_url.isNullOrEmpty()) {
                /* Glide.with(this).load(blogsModel!!.thumbimage)
                     .placeholder(resources.getDrawable(R.drawable.thumbnail)).into(videoImageView)
                 videoImageView.visibility = View.VISIBLE
                 playIcon.visibility = View.VISIBLE*/
                setVideoView(blogsModel)
                playerView.visibility = View.VISIBLE
            } else {
                /* videoImageView.visibility = View.GONE
                 playIcon.visibility = View.GONE*/
                playerView.visibility = View.GONE
            }
            /* videoImageView.setOnClickListener { v: View? ->
                 val intent = Intent(
                     this, VideoViewActivity::class.java
                 )
                 intent.putExtra("url", blogsModel!!.video_url)
                 startActivity(intent)
             }*/
            scrollView.visibility = View.VISIBLE

        }
    }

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
                        val isCustom: Boolean? = data?.getBooleanExtra("isCustom", false)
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

    private fun setVideoView(barsDetailsModel: BlogsModel?) {
        player = SimpleExoPlayer.Builder(this).build()
        val zoomIn = ObjectAnimator.ofPropertyValuesHolder(
            blogImageView,
            PropertyValuesHolder.ofFloat("scaleX", 1.1f),
            PropertyValuesHolder.ofFloat("scaleY", 1.1f)
        ).apply {
            duration = 1200 // Set the duration of the animation in milliseconds
            repeatCount = ObjectAnimator.INFINITE
            repeatMode = ObjectAnimator.REVERSE
        }

        // Zoom out animation
        val zoomOut = ObjectAnimator.ofPropertyValuesHolder(
            blogImageView,
            PropertyValuesHolder.ofFloat("scaleX", 0.9f),
            PropertyValuesHolder.ofFloat("scaleY", 0.9f)
        ).apply {
            duration = 1000 // Set the duration of the animation in milliseconds
            repeatCount = ObjectAnimator.INFINITE
            repeatMode = ObjectAnimator.REVERSE
        }

        playerView.player = player
        playerView.useController = false

        val mediaItem = MediaItem.fromUri(barsDetailsModel!!.video_url!!)
        player!!.setMediaItem(mediaItem)

        player!!.prepare()
        player!!.play()

        Glide.with(this).load(barsDetailsModel.thumbimage).centerCrop()
            .into(blogImageView)
        val zoomInOutAnimatorSet = AnimatorSet()
        zoomInOutAnimatorSet.playSequentially(
            zoomIn,
            zoomOut
        )
        blogImageView.visibility = View.VISIBLE
        zoomInOutAnimatorSet.start()

        player!!.seekTo(0)
        player!!.addListener(object : Player.Listener {
            override fun onPlaybackStateChanged(state: Int) {
                when (state) {
                    Player.STATE_READY -> {
                        blogImageView.visibility = View.GONE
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

    override fun onCraftClick(recipeId: Int) {

    }
}