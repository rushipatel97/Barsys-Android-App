package com.app.barsys.activities

import android.content.Context
import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.util.TypedValue
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.cardview.widget.CardView
import com.app.barsys.R
import com.app.barsys.utils.Commons

class PouringActivity : AppCompatActivity() {
    lateinit var close_img: ImageView
    lateinit var now_craft_tv: TextView
    lateinit var item_name_tv: TextView
    lateinit var qty_tv: TextView
    lateinit var add_tv: TextView
    lateinit var info_tv: TextView
    lateinit var view1: CardView
    lateinit var view2: CardView
    lateinit var view3: CardView
    lateinit var view4: CardView
    lateinit var progressLayout: LinearLayout
    private val handler = Handler(Looper.getMainLooper())
    private val delayMillis: Long = 2000
    var count = 0
    lateinit var context: Context
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pouring)
        init()
    }

    private fun init() {
        close_img = findViewById(R.id.close_img)
        now_craft_tv = findViewById(R.id.now_craft_tv)
        item_name_tv = findViewById(R.id.item_name_tv)
        add_tv = findViewById(R.id.add_tv)
        qty_tv = findViewById(R.id.qty_tv)
        info_tv = findViewById(R.id.info_tv)
        view1 = findViewById(R.id.view1)
        view2 = findViewById(R.id.view2)
        view3 = findViewById(R.id.view3)
        view4 = findViewById(R.id.view4)
        progressLayout = findViewById(R.id.progressLayout)
        close_img.setOnClickListener { finish() }
        context = this
        count = 0
        handler.postDelayed(runnable, delayMillis)

    }

    private val runnable = object : Runnable {
        override fun run() {
            handler.postDelayed(this, delayMillis)
            now_craft_tv.visibility = View.VISIBLE
            add_tv.visibility = View.VISIBLE
            qty_tv.visibility = View.VISIBLE
            info_tv.visibility = View.VISIBLE
            progressLayout.visibility = View.VISIBLE

            val textSizeInPx = Commons().dpToPxForText(24, context)
            item_name_tv.setTextSize(TypedValue.COMPLEX_UNIT_PX, textSizeInPx)
            count++
            if (count == 1) {
                item_name_tv.setText("Rum")
            } else if (count == 2) {
                item_name_tv.setText("Gin")
                view1.setCardBackgroundColor(context.resources.getColor(R.color.like_color))
            } else if (count == 3) {
                item_name_tv.setText("Orange Juice")
                view1.setCardBackgroundColor(context.resources.getColor(R.color.like_color))
                view2.setCardBackgroundColor(context.resources.getColor(R.color.like_color))
            } else if (count == 4) {
                item_name_tv.setText("Soda")
                view1.setCardBackgroundColor(context.resources.getColor(R.color.like_color))
                view2.setCardBackgroundColor(context.resources.getColor(R.color.like_color))
                view3.setCardBackgroundColor(context.resources.getColor(R.color.like_color))
            } else if (count == 5) {
                view1.setCardBackgroundColor(context.resources.getColor(R.color.like_color))
                view2.setCardBackgroundColor(context.resources.getColor(R.color.like_color))
                view3.setCardBackgroundColor(context.resources.getColor(R.color.like_color))
                view4.setCardBackgroundColor(context.resources.getColor(R.color.like_color))
                handler.removeCallbacks(this)
                val intent = Intent(this@PouringActivity, PouringCompleteActivity::class.java)
                this@PouringActivity.startActivity(intent)
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacks(runnable)
    }
}