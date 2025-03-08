package com.app.barsys.utils

import android.app.Activity
import android.app.Activity.RESULT_OK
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
import com.app.barsys.activities.MyDrinksActivity
import com.app.barsys.activities.MyFavoritesActivity
import com.app.barsys.activities.PreferenceActivity
import com.app.barsys.activities.TermsConditionsScreen
import com.urbanairship.UAirship

class MoreOptionForCraftDialog(private val mContext: Activity, private val anchorView: ImageView) :
    Dialog(mContext) {

    private var myDrinkLayout: LinearLayout? = null
    private var favoriteLayout: LinearLayout? = null
    private var preferenceLayout: LinearLayout? = null
    private var faqLayout: LinearLayout? = null
    private var closeIv: ImageView? = null

    private var craftClickListener: (() -> Unit)? = null
    private var createClickListener: (() -> Unit)? = null
    private var exploreClickListener: (() -> Unit)? = null
    private var myBarClickListener: (() -> Unit)? = null
    private var searchClickListener: (() -> Unit)? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestWindowFeature(Window.FEATURE_NO_TITLE)
        setContentView(R.layout.dialog_more_option_craft)

        UAirship.shared().analytics.trackScreen(this.javaClass.simpleName)

        window?.setBackgroundDrawableResource(android.R.color.transparent)
        myDrinkLayout = findViewById(R.id.myDrinkLayout)
        favoriteLayout = findViewById(R.id.favoriteLayout)
        preferenceLayout = findViewById(R.id.preferenceLayout)
        faqLayout = findViewById(R.id.faqLayout)
        closeIv = findViewById(R.id.closeIv)

        myDrinkLayout?.setOnClickListener {
            val intent = Intent(mContext, MyDrinksActivity::class.java)
            mContext.startActivityForResult(intent, Constants.MoreOptionRequestCode)
            dismiss()
        }

        faqLayout?.setOnClickListener {
            val intent = Intent(
                mContext,
                TermsConditionsScreen::class.java
            )
            intent.putExtra("url", "https://barsys.com/faqs")
            intent.putExtra("terms", "FAQs")
            mContext.startActivity(intent)
            dismiss()
        }
        preferenceLayout?.setOnClickListener {
            val intent = Intent(mContext, PreferenceActivity::class.java)
            mContext.startActivityForResult(intent, Constants.MoreOptionRequestCode)
            dismiss()
        }
        favoriteLayout?.setOnClickListener {
            val intent = Intent(mContext, MyFavoritesActivity::class.java)
            mContext.startActivityForResult(intent, Constants.MoreOptionRequestCode)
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
