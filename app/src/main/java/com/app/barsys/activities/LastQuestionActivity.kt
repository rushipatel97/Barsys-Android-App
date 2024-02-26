package com.app.barsys.activities

import android.content.Intent
import android.graphics.Typeface
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.app.barsys.R
import com.app.barsys.utils.Commons
import com.google.android.flexbox.FlexboxLayout

class LastQuestionActivity : AppCompatActivity() {
    lateinit var option_layout: LinearLayout
    var selectedCategories = 0
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        /* window.setFlags(
             WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
             WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS
         )*/
        setContentView(R.layout.activity_last_question)
        val isForEmail = intent.getBooleanExtra("isForEmail", false)
        val backImageView: ImageView = findViewById(R.id.back_btn)
        option_layout = findViewById(R.id.option_layout)
        backImageView.setOnClickListener { v: View? -> finish() }
        val continueTv: TextView = findViewById(R.id.continueTv)
        continueTv.setOnClickListener { v: View? ->
            if (selectedCategories < 3) {
                Commons.showMessage(this, "Select atleast 3 Categories")
                return@setOnClickListener
            }
            val intent = Intent(this, InfoActivity::class.java)
            intent.putExtra("isForEmail", isForEmail)
            startActivity(intent)
        }

        val flexboxLayout: FlexboxLayout = findViewById(R.id.flexboxLayout)
        val categoryList = listOf(
            "Boozy",
            "Sweet",
            "Sour",
            "Astringent",
            "Spicy",
            "Minty",
            "Bitter",
            "Umami",
            "Salty",
            "Astringent",
            "Spicy",
            "Minty"
        )
        for (i in categoryList.indices) {
            var isItemClick = false
            val textView = TextView(this)
            textView.setText(categoryList.get(i))
            val layoutParams = FlexboxLayout.LayoutParams(
                FlexboxLayout.LayoutParams.WRAP_CONTENT,
                Commons().dpToPx2(38, this).toInt()
            )
            layoutParams.setMargins(
                0,
                Commons().dpToPx2(5, this).toInt(),
                Commons().dpToPx2(5, this).toInt(),
                0
            )
            textView.layoutParams = layoutParams
            textView.gravity = Gravity.CENTER
            textView.background = this.getDrawable(R.drawable.capsule_shape_round_corner)
            textView.setPadding(
                Commons().dpToPx2(17, this).toInt(),
                Commons().dpToPx2(5, this).toInt(),
                Commons().dpToPx2(17, this).toInt(),
                Commons().dpToPx2(5, this).toInt()
            )
            textView.textSize = Commons()
                .dpToPx2(4, this)
            var typeface: Typeface? = null
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                typeface = getResources().getFont(R.font.inter_medium)
            }
            if (typeface != null) {
                textView.setTypeface(typeface)
            }
            textView.setTextColor(resources.getColor(R.color.white))

            textView.setOnClickListener { view: View? ->
                isItemClick = !isItemClick
                if (isItemClick) {
                    selectedCategories++
                    textView.setTextColor(resources.getColor(R.color.black))
                    textView.background =
                        this.getDrawable(R.drawable.capsule_shape_fill_round_corner)
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        typeface = getResources().getFont(R.font.inter_semibold)
                    }
                    if (typeface != null) {
                        textView.setTypeface(typeface)
                    }
                } else {
                    selectedCategories--
                    textView.setTextColor(resources.getColor(R.color.white))
                    textView.background = this.getDrawable(R.drawable.capsule_shape_round_corner)
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        typeface = getResources().getFont(R.font.inter_medium)
                    }
                    if (typeface != null) {
                        textView.setTypeface(typeface)
                    }
                }
            }
            flexboxLayout.addView(textView)
        }
    }
}