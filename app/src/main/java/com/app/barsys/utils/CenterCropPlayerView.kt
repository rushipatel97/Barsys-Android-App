package com.app.barsys.utils

import android.content.Context
import android.util.AttributeSet
import com.google.android.exoplayer2.ui.AspectRatioFrameLayout
import com.google.android.exoplayer2.ui.PlayerView

class CenterCropPlayerView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : PlayerView(context, attrs, defStyleAttr) {

    init {
        // Set the resize mode to ZOOM to achieve the CenterCrop effect
        resizeMode = AspectRatioFrameLayout.RESIZE_MODE_ZOOM
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val width = MeasureSpec.getSize(widthMeasureSpec)
        val height = MeasureSpec.getSize(heightMeasureSpec)

        val videoSize = player?.videoSize
        val videoAspectRatio =
            if (videoSize != null && videoSize.width != 0 && videoSize.height != 0) {
                videoSize.width / videoSize.height.toFloat()
            } else {
                1f // Default aspect ratio if videoSize is not available
            }

        var viewWidth = width
        var viewHeight = (width / videoAspectRatio).toInt()

        if (viewHeight < height) {
            viewHeight = height
            viewWidth = (height * videoAspectRatio).toInt()
        }

        setMeasuredDimension(viewWidth, viewHeight)

        val aspectRatioFrameLayout = getChildAt(0) as AspectRatioFrameLayout
        aspectRatioFrameLayout.measure(
            MeasureSpec.makeMeasureSpec(viewWidth, MeasureSpec.EXACTLY),
            MeasureSpec.makeMeasureSpec(viewHeight, MeasureSpec.EXACTLY)
        )
        aspectRatioFrameLayout.layout(0, 0, viewWidth, viewHeight)
    }
}
