package com.app.barsys.activities

import android.content.Intent
import android.graphics.Typeface
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.content.res.AppCompatResources
import com.app.barsys.R
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.utils.Commons
import com.app.barsys.utils.Config
import com.app.barsys.utils.Constants
import com.google.android.flexbox.FlexboxLayout

class LastQuestionActivity : BaseActivity() {

    private lateinit var optionLayout: LinearLayout
    private var selectedCategories = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_last_question)

        val backImageView: ImageView = findViewById(R.id.back_btn)
        val continueTv: TextView = findViewById(R.id.continueTv)
        optionLayout = findViewById(R.id.option_layout)

        backImageView.setOnClickListener { finish() }

        continueTv.setOnClickListener {
            if (selectedCategories < 3) {
                Commons.showMessage(this, "Select atleast 3 Categories")
                return@setOnClickListener
            }

            Config.setPrefBoolean(Constants.preferenceTwo, true)
            showToast("Preferences are registered")
            val intent = Intent(this, HomeActivity::class.java)
            startActivity(intent)
            finishAffinity()
           // finish()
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
            textView.text = categoryList[i]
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
            textView.background = AppCompatResources.getDrawable(this, R.drawable.capsule_shape_round_corner)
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
                typeface = resources.getFont(R.font.inter_medium)
            }
            if (typeface != null) {
                textView.typeface = typeface
            }
            textView.setTextColor(resources.getColor(R.color.white))

            textView.setOnClickListener {
                isItemClick = !isItemClick
                if (isItemClick) {
                    selectedCategories++
                    textView.setTextColor(resources.getColor(R.color.black))
                    textView.background =
                        AppCompatResources.getDrawable(this, R.drawable.capsule_shape_fill_round_corner)
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        typeface = resources.getFont(R.font.inter_semibold)
                    }
                    if (typeface != null) {
                        textView.typeface = typeface
                    }
                } else {
                    selectedCategories--
                    textView.setTextColor(resources.getColor(R.color.white))
                    textView.background = AppCompatResources.getDrawable(this, R.drawable.capsule_shape_round_corner)
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        typeface = resources.getFont(R.font.inter_medium)
                    }
                    if (typeface != null) {
                        textView.typeface = typeface
                    }
                }
            }
            flexboxLayout.addView(textView)
        }
    }
}