package com.app.barsys.utils

import android.app.Dialog
import android.content.Context
import android.os.Bundle
import android.view.Gravity
import android.view.Window
import android.view.WindowManager
import android.widget.ImageView
import android.widget.LinearLayout
import androidx.cardview.widget.CardView
import com.app.barsys.R

class ImagePickerCustomDialog(
    context: Context,
    private val anchorView: CardView
) :
    Dialog(context) {

    private var galleryLayout: LinearLayout? = null
    private var cameraLayout: LinearLayout? = null

    private var galleryClickListener: (() -> Unit)? = null
    private var cameraClickListener: (() -> Unit)? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestWindowFeature(Window.FEATURE_NO_TITLE)
        setContentView(R.layout.dialog_image_picker)
        window?.setBackgroundDrawableResource(android.R.color.transparent)
        galleryLayout = findViewById(R.id.galleryLayout)
        cameraLayout = findViewById(R.id.cameraLayout)

        galleryLayout?.setOnClickListener {
            galleryClickListener?.invoke()
            dismiss()
        }

        cameraLayout?.setOnClickListener {
            cameraClickListener?.invoke()
            dismiss()
        }

        // Calculate position of anchorView on screen
        val location = IntArray(2)
        anchorView.getLocationOnScreen(location)
        val anchorX = location[0]
        val anchorY = location[1]

        // Set dialog position relative to anchorView
        val windowParams = window?.attributes
        windowParams?.width = WindowManager.LayoutParams.WRAP_CONTENT
        windowParams?.gravity = Gravity.CENTER
      /*  windowParams?.y =
            anchorY + anchorView.height*/ // Adjust vertical position to below the anchorView
        window?.attributes = windowParams
    }

    fun setGalleryClickListener(listener: () -> Unit) {
        galleryClickListener = listener
    }

    fun setCameraClickListener(listener: () -> Unit) {
        cameraClickListener = listener
    }

    private fun dpToPx(dp: Int): Float {
        val density = context.resources.displayMetrics.density
        return (dp * density).toFloat()
    }
}
