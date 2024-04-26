package com.app.barsys.utils

import android.app.Activity
import android.app.Dialog
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.Gravity
import android.view.Window
import android.view.WindowManager
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import com.app.barsys.R
import com.app.barsys.activities.HomeActivity

class MoreOptionCustomDialog(private val mContext: Activity, private val anchorView: ImageView) :
    Dialog(mContext) {

    private var craftLayout: LinearLayout? = null
    private var createLayout: LinearLayout? = null
    private var exploreLayout: LinearLayout? = null
    private var myBarLayout: LinearLayout? = null
    private var searchLayout: LinearLayout? = null
    private var closeIv: ImageView? = null

    private var craftClickListener: (() -> Unit)? = null
    private var createClickListener: (() -> Unit)? = null
    private var exploreClickListener: (() -> Unit)? = null
    private var myBarClickListener: (() -> Unit)? = null
    private var searchClickListener: (() -> Unit)? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestWindowFeature(Window.FEATURE_NO_TITLE)
        setContentView(R.layout.dialog_more_option)
        window?.setBackgroundDrawableResource(android.R.color.transparent)
        craftLayout = findViewById(R.id.craftLayout)
        createLayout = findViewById(R.id.createLayout)
        exploreLayout = findViewById(R.id.exploreLayout)
        myBarLayout = findViewById(R.id.myBarLayout)
        searchLayout = findViewById(R.id.searchLayout)
        closeIv = findViewById(R.id.closeIv)

        craftLayout?.setOnClickListener {
            //craftClickListener?.invoke()
            val intent = Intent(mContext,HomeActivity::class.java)
            intent.putExtra("tab", 1)
            mContext.startActivity(intent)
            mContext.finish()

            dismiss()
        }

        createLayout?.setOnClickListener {
           // createClickListener?.invoke()
            val intent = Intent(mContext,HomeActivity::class.java)
            intent.putExtra("tab", 2)
            mContext.startActivity(intent)
            mContext.finish()
            dismiss()
        }
        exploreLayout?.setOnClickListener {
           // exploreClickListener?.invoke()
            val intent = Intent(mContext,HomeActivity::class.java)
            intent.putExtra("tab", 3)
            mContext.startActivity(intent)
            mContext.finish()
            dismiss()
        }
        myBarLayout?.setOnClickListener {
           // myBarClickListener?.invoke()
            val intent = Intent(mContext,HomeActivity::class.java)
            intent.putExtra("tab", 4)
            mContext.startActivity(intent)
            mContext.finish()
            dismiss()
        }
        searchLayout?.setOnClickListener {
           // searchClickListener?.invoke()
            val intent = Intent(mContext,HomeActivity::class.java)
            intent.putExtra("tab", 5)
            mContext.startActivity(intent)
            mContext.finish()
            dismiss()
        }
        closeIv?.setOnClickListener {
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
        windowParams?.gravity = Gravity.START  // Aligns to the right and top
        windowParams?.y =
            anchorY + anchorView.height // Adjust vertical position to below the anchorView
        window?.attributes = windowParams
    }

    fun setCraftClickListener(listener: () -> Unit) {
        craftClickListener = listener
    }

    fun setCreateClickListener(listener: () -> Unit) {
        createClickListener = listener
    }

    fun setExploreClickListener(listener: () -> Unit) {
        exploreClickListener = listener
    }

    fun setMyBarClickListener(listener: () -> Unit) {
        myBarClickListener = listener
    }

    fun setSearchClickListener(listener: () -> Unit) {
        searchClickListener = listener
    }

    private fun dpToPx(dp: Int): Float {
        val density = context.resources.displayMetrics.density
        return (dp * density).toFloat()
    }
}
