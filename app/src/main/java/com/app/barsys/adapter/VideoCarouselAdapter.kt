package com.app.barsys.adapter

import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.animation.PropertyValuesHolder
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.graphics.drawable.Drawable
import android.media.MediaPlayer
import android.net.Uri
import android.provider.Settings
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.activities.BlogDetailsActivity
import com.app.barsys.activities.RecipeActivity
import com.app.barsys.activities.TermsConditionsScreen
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.database.AppDatabase
import com.app.barsys.models.ExploreVideoModel
import com.app.barsys.utils.CenterCropPlayerView
import com.app.barsys.utils.Config
import com.app.barsys.utils.Constants
import com.appsflyer.AppsFlyerLib
import com.bumptech.glide.Glide
import com.bumptech.glide.request.target.CustomTarget
import com.bumptech.glide.request.transition.Transition
import com.google.android.exoplayer2.MediaItem
import com.google.android.exoplayer2.Player
import com.google.android.exoplayer2.SimpleExoPlayer
import com.makeramen.roundedimageview.RoundedImageView

class VideoCarouselAdapter(
    private val videoUrls: List<ExploreVideoModel>,
    private val mContext: Context,
    private var isSoundOn: Boolean = false
) :
    RecyclerView.Adapter<VideoCarouselAdapter.VideoViewHolder>() {

    // lateinit var mediaPlayer: MediaPlayer
    private var isFirstCall = true

    private val viewHolderMap = mutableMapOf<Int, VideoViewHolder>()
    var mediaPlayer = MediaPlayer()
    var videoViewHolder: VideoCarouselAdapter.VideoViewHolder? = null

    inner class VideoViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val thumbnail: RoundedImageView = itemView.findViewById(R.id.thumbnail)
        val playerView: CenterCropPlayerView = itemView.findViewById(R.id.playerView)
        val player = SimpleExoPlayer.Builder(mContext).build()
        val zoomIn = ObjectAnimator.ofPropertyValuesHolder(
            thumbnail,
            PropertyValuesHolder.ofFloat("scaleX", 1.1f),
            PropertyValuesHolder.ofFloat("scaleY", 1.1f)
        ).apply {
            duration = 1200 // Set the duration of the animation in milliseconds
            repeatCount = ObjectAnimator.INFINITE
            repeatMode = ObjectAnimator.REVERSE
        }

        // Zoom out animation
        val zoomOut = ObjectAnimator.ofPropertyValuesHolder(
            thumbnail,
            PropertyValuesHolder.ofFloat("scaleX", 0.9f),
            PropertyValuesHolder.ofFloat("scaleY", 0.9f)
        ).apply {
            duration = 1000 // Set the duration of the animation in milliseconds
            repeatCount = ObjectAnimator.INFINITE
            repeatMode = ObjectAnimator.REVERSE
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VideoViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.adapter_header_item, parent, false)
        return VideoViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: VideoViewHolder,
        @SuppressLint("RecyclerView") position: Int
    ) {
        val videoUrl = videoUrls[position]
        val videoUri = Uri.parse(videoUrl.url)

        viewHolderMap[position] = holder
        holder.playerView.player = holder.player
        holder.playerView.useController = false
        //holder.playerView.setResizeMode(AspectRatioFrameLayout.RESIZE_MODE_FILL)
        //holder.playerView.setResizeMode(AspectRatioFrameLayout.RESIZE_MODE_FIT)
        Glide.with(mContext)
            .load(videoUrl.thumbimage) // Replace with your placeholder image resource
            .into(object : CustomTarget<Drawable>() {
                override fun onResourceReady(
                    resource: Drawable,
                    transition: Transition<in Drawable>?
                ) {
                    holder.playerView.defaultArtwork = resource
                }

                override fun onLoadCleared(placeholder: Drawable?) {
                    // Implementation if needed
                }
            })
        val mediaItem = MediaItem.fromUri(videoUri)
        holder.player.setMediaItem(mediaItem)

        if (videoUrls.size > 1) {
            holder.playerView.setOnClickListener {

                setVideoEvent(videoUrl.name)

                pauseVideo(position)
                if (videoUrl.type.equals("0")) {
                    //Product
                    val intent = Intent(mContext, TermsConditionsScreen::class.java)
                    intent.putExtra("javaScript", true)
                    intent.putExtra("url", videoUrl.productLink)
                    intent.putExtra("terms", videoUrl.name)
                    mContext.startActivity(intent)
                } else if (videoUrl.type.equals("1")) {
                    //Blog
                    val intent = Intent(mContext, BlogDetailsActivity::class.java)
                    intent.putExtra("blogPostId", videoUrl.fkPostId)
                    (mContext as BaseActivity).startActivityForResult(
                        intent,
                        Constants.MoreOptionRequestCode
                    )
                } else if (videoUrl.type.equals("2")) {
                    //Recipe
                    var recipeModel =
                        AppDatabase.getDatabase(mContext)!!.recipeDao()!!
                            .getFromName(videoUrl.name!!)
                    if (recipeModel == null) {
                        recipeModel =
                            AppDatabase.getDatabase(mContext)!!.recipeDao()!!
                                .getFromId(videoUrl.fkPostId)
                    }
                    if (recipeModel != null) {
                        val intent = Intent(mContext, RecipeActivity::class.java)
                        if (recipeModel.isCustom == 1) {
                            intent.putExtra("isCustom", true)
                            intent.putExtra("recipeId", recipeModel.id)
                        } else if (recipeModel.isCustom == 2) {
                            intent.putExtra("isCustom", true)
                            intent.putExtra("isMixoLogist", true)
                            intent.putExtra("recipeId", recipeModel.id)
                        } else {
                            intent.putExtra("recipeId", recipeModel.id)
                        }
                        (mContext as BaseActivity).startActivityForResult(
                            intent,
                            Constants.MoreOptionRequestCode
                        )
                    }
                } else {
                    //Recipe
                    val recipeModel =
                        AppDatabase.getDatabase(mContext)!!.recipeDao()!!
                            .getFromName(videoUrl.name!!)
                    if (recipeModel != null) {
                        val intent = Intent(mContext, RecipeActivity::class.java)
                        if (recipeModel.isCustom == 1) {
                            intent.putExtra("isCustom", true)
                            intent.putExtra("recipeId", recipeModel.id)
                        } else if (recipeModel.isCustom == 2) {
                            intent.putExtra("isCustom", true)
                            intent.putExtra("isMixoLogist", true)
                            intent.putExtra("recipeId", recipeModel.id)
                        } else {
                            intent.putExtra("recipeId", recipeModel.id)
                        }
                        (mContext as BaseActivity).startActivityForResult(
                            intent,
                            Constants.MoreOptionRequestCode
                        )
                    }
                }
            }
        }


    }

    private fun setVideoEvent(videoTitle: String?) {
        if (Config.getPrefInt(Constants.userId).toString() == "0") {
            val androidId = Settings.Secure.getString(
                mContext.contentResolver,
                Settings.Secure.ANDROID_ID
            )

            val eventValues = mapOf(
                "user_id" to androidId,
                "video_title" to videoTitle,
                "date" to System.currentTimeMillis()
            )

            AppsFlyerLib.getInstance().logEvent(mContext, "video_seen", eventValues)
        } else {
            val eventValues = mapOf(
                "user_id" to Config.getPrefInt(Constants.userId).toString(),
                "video_title" to videoTitle,
                "date" to System.currentTimeMillis()
            )

            AppsFlyerLib.getInstance().logEvent(mContext, "video_seen", eventValues)
        }
    }

    fun stopVideo(position: Int) {
        if (!isFirstCall) {
            val viewHolder = getViewHolderForPosition(position)
            Log.e("getVideoPosition", ": " + position)
            if (viewHolder != null) {
                viewHolder.player.stop()
            }
        } else {
            isFirstCall = false
        }
    }

    fun pauseVideo(position: Int) {
        val viewHolder = getViewHolderForPosition(position)
        Log.e("getVideoPosition", ": " + position)
        if (viewHolder != null) {
            viewHolder.player.pause()
        }
    }

    fun playAgainVideo(position: Int) {
        val viewHolder = getViewHolderForPosition(position)
        Log.e("getVideoPosition", ": $position")
        if (viewHolder != null && !viewHolder.player.isPlaying) {
            if (viewHolder.player.playbackState != Player.STATE_READY) {
                playVideo(position)
                return
            }
            viewHolder.player.play()
        }
    }

    fun playVideo(position: Int) {
        videoViewHolder = getViewHolderForPosition(position)
        if (videoViewHolder != null) {
            videoViewHolder!!.player.prepare()
            videoViewHolder!!.player.play()

            Glide.with(mContext).load(videoUrls[position].thumbimage).centerCrop()
                .into(videoViewHolder!!.thumbnail)
            val zoomInOutAnimatorSet = AnimatorSet()
            zoomInOutAnimatorSet.playSequentially(
                videoViewHolder!!.zoomIn,
                videoViewHolder!!.zoomOut
            )
            videoViewHolder!!.thumbnail.visibility = View.VISIBLE
            zoomInOutAnimatorSet.start()
            videoViewHolder!!.player.seekTo(0)
            videoViewHolder!!.player.addListener(object : Player.Listener {
                override fun onPlaybackStateChanged(state: Int) {
                    when (state) {
                        Player.STATE_READY -> {
                            videoViewHolder!!.thumbnail.visibility = View.GONE
                            zoomInOutAnimatorSet.cancel()
                        }

                        Player.STATE_BUFFERING -> {

                        }

                        Player.STATE_ENDED -> {
                            /* videoViewHolder!!.thumbnail.visibility = View.VISIBLE
                             zoomInOutAnimatorSet.start()*/
                            videoViewHolder!!.player.seekTo(0)
                        }
                    }
                }
            })
            if (isSoundOn) {
                videoViewHolder!!.player.volume = 1f
            } else {
                videoViewHolder!!.player.volume = 0f
            }
        }
    }

    fun getViewHolderForPosition(position: Int): VideoViewHolder? {
        return viewHolderMap[position]
    }

    fun updateSoundMode(isSoundOn: Boolean) {
        this.isSoundOn = isSoundOn
        if (videoViewHolder != null) {
            if (isSoundOn) {
                videoViewHolder!!.player.volume = 1f
            } else {
                videoViewHolder!!.player.volume = 0f
            }
        }

    }

    override fun getItemCount(): Int {
        return videoUrls.size
    }
}