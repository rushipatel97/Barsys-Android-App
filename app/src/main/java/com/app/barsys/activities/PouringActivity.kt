package com.app.barsys.activities

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.TypedValue
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import com.app.barsys.R
import com.app.barsys.utils.Commons

class PouringActivity : AppCompatActivity() {

    private lateinit var closeImg: ImageView
    private lateinit var nowCraftTv: TextView
    private lateinit var itemNameTv: TextView
    private lateinit var qtyTv: TextView
    private lateinit var addTv: TextView
    private lateinit var infoTv: TextView
    private lateinit var view1: CardView
    private lateinit var view2: CardView
    private lateinit var view3: CardView
    private lateinit var view4: CardView
    private lateinit var progressLayout: LinearLayout
    private val handler = Handler(Looper.getMainLooper())
    private val delayMillis: Long = 2000
    private var count = 0
    private lateinit var context: Context

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pouring)
        init()
    }

    private fun init() {
        closeImg = findViewById(R.id.close_img)
        nowCraftTv = findViewById(R.id.now_craft_tv)
        itemNameTv = findViewById(R.id.item_name_tv)
        progressLayout = findViewById(R.id.progressLayout)
        addTv = findViewById(R.id.add_tv)
        qtyTv = findViewById(R.id.qty_tv)
        infoTv = findViewById(R.id.info_tv)
        view1 = findViewById(R.id.view1)
        view2 = findViewById(R.id.view2)
        view3 = findViewById(R.id.view3)
        view4 = findViewById(R.id.view4)

        closeImg.setOnClickListener { finish() }

        handler.postDelayed(runnable, delayMillis)

        context = this
        count = 0
    }

    private val runnable = object : Runnable {
        override fun run() {
            handler.postDelayed(this, delayMillis)
            nowCraftTv.visibility = View.VISIBLE
            addTv.visibility = View.VISIBLE
            qtyTv.visibility = View.VISIBLE
            infoTv.visibility = View.VISIBLE
            progressLayout.visibility = View.VISIBLE

            val textSizeInPx = Commons().dpToPxForText(24, context)
            itemNameTv.setTextSize(TypedValue.COMPLEX_UNIT_PX, textSizeInPx)
            count++
            when (count) {
                1 -> {
                    itemNameTv.text = "Rum"
                }
                2 -> {
                    itemNameTv.text = "Gin"
                    view1.setCardBackgroundColor(context.resources.getColor(R.color.like_color))
                }
                3 -> {
                    itemNameTv.text = "Orange Juice"
                    view1.setCardBackgroundColor(context.resources.getColor(R.color.like_color))
                    view2.setCardBackgroundColor(context.resources.getColor(R.color.like_color))
                }
                4 -> {
                    itemNameTv.text = "Soda"
                    view1.setCardBackgroundColor(context.resources.getColor(R.color.like_color))
                    view2.setCardBackgroundColor(context.resources.getColor(R.color.like_color))
                    view3.setCardBackgroundColor(context.resources.getColor(R.color.like_color))
                }
                5 -> {
                    view1.setCardBackgroundColor(context.resources.getColor(R.color.like_color))
                    view2.setCardBackgroundColor(context.resources.getColor(R.color.like_color))
                    view3.setCardBackgroundColor(context.resources.getColor(R.color.like_color))
                    view4.setCardBackgroundColor(context.resources.getColor(R.color.like_color))
                    handler.removeCallbacks(this)
                    val intent = Intent(this@PouringActivity, PouringCompleteActivity::class.java)
                    startActivity(intent)
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacks(runnable)
    }
}