package com.app.barsys.utils

import android.app.Activity
import android.app.Activity.RESULT_OK
import android.app.Dialog
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.Window
import android.view.WindowManager
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import com.app.barsys.R
import com.app.barsys.activities.HomeActivity
import com.app.barsys.application.BarsysApplication

class MoreOptionCustomDialog(private val mContext: Activity, private val anchorView: ImageView) :
    Dialog(mContext) {

    private var craftLayout: LinearLayout? = null
    private var createLayout: LinearLayout? = null
    private var exploreLayout: LinearLayout? = null
    private var myBarLayout: LinearLayout? = null
    private var stationsLayout: LinearLayout? = null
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
        stationsLayout = findViewById(R.id.stationsLayout)
        searchLayout = findViewById(R.id.searchLayout)
        closeIv = findViewById(R.id.closeIv)

        if (BarsysApplication.whichDeviceSelect == Constants.IS_BARSYS_360) {
            stationsLayout!!.visibility = View.VISIBLE
            myBarLayout!!.visibility = View.GONE
        } else {
            stationsLayout!!.visibility = View.GONE
            myBarLayout!!.visibility = View.VISIBLE
        }

        craftLayout?.setOnClickListener {
            //craftClickListener?.invoke()
            if (!Commons.isSuccessLogin(mContext)) {
                Commons.showLoginAskingDialog(mContext)
                return@setOnClickListener
            } else {
                if (!LoginFlowDialogs.checkAllDataUpdatedForNavigation(mContext)) {
                    return@setOnClickListener
                }
            }

            val intent = Intent()
            intent.putExtra("tab", 1)
            mContext.setResult(RESULT_OK, intent)
            mContext.finish()

            dismiss()
        }

        createLayout?.setOnClickListener {
            // createClickListener?.invoke()
            if (!Commons.isSuccessLogin(mContext)) {
                Commons.showLoginAskingDialog(mContext)
                return@setOnClickListener
            } else {
                if (!LoginFlowDialogs.checkAllDataUpdatedForNavigation(mContext)) {
                    return@setOnClickListener
                }
            }

            val intent = Intent()
            intent.putExtra("tab", 2)
            mContext.setResult(RESULT_OK, intent)
            mContext.finish()
            dismiss()
        }
        exploreLayout?.setOnClickListener {
            // exploreClickListener?.invoke()
            val intent = Intent()
            intent.putExtra("tab", 3)
            mContext.setResult(RESULT_OK, intent)
            mContext.finish()
            dismiss()
        }
        myBarLayout?.setOnClickListener {
            // myBarClickListener?.invoke()
            if (!Commons.isSuccessLogin(mContext)) {
                Commons.showLoginAskingDialog(mContext)
                return@setOnClickListener
            } else {
                if (!LoginFlowDialogs.checkAllDataUpdatedForNavigation(mContext)) {
                    return@setOnClickListener
                }
            }

            val intent = Intent()
            intent.putExtra("tab", 1)
            mContext.setResult(RESULT_OK, intent)
            mContext.finish()
            dismiss()
        }
        stationsLayout?.setOnClickListener {
            val intent = Intent()
            intent.putExtra("tab", 5)
            mContext.setResult(RESULT_OK, intent)
            mContext.finish()
            dismiss()
        }
        searchLayout?.setOnClickListener {
            // searchClickListener?.invoke()
            val intent = Intent()
            intent.putExtra("tab", 4)
            mContext.setResult(RESULT_OK, intent)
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
