package com.app.barsys.activities

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.EditText
import android.widget.ImageView
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.app.barsys.R
import com.app.barsys.baseclass.BaseActivity

class NewPaymentMethodActivity : BaseActivity() {

    private lateinit var backImg: ImageView
    private lateinit var cardDetailsLayout: RelativeLayout
    private lateinit var expireDateET: EditText
    private lateinit var homeTv: TextView
    private lateinit var businessTv: TextView
    private lateinit var personalTv: TextView
    private var isDeleting: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_new_payment_method)

        init()
    }

    private fun init() {
        backImg = findViewById(R.id.back_img)
        cardDetailsLayout = findViewById(R.id.cardDetailsLayout)
        expireDateET = findViewById(R.id.expireDateET)
        homeTv = findViewById(R.id.homeTv)
        businessTv = findViewById(R.id.businessTv)
        personalTv = findViewById(R.id.personalTv)
        backImg.setOnClickListener { finish() }
        homeTv.setOnClickListener {
            homeTv.setTextColor(resources.getColor(R.color.black))
            homeTv.background =
                this.getDrawable(R.drawable.capsule_shape_fill_round_corner)

            businessTv.setTextColor(resources.getColor(R.color.white))
            businessTv.background = this.getDrawable(R.drawable.capsule_shape_round_corner)

            personalTv.setTextColor(resources.getColor(R.color.white))
            personalTv.background = this.getDrawable(R.drawable.capsule_shape_round_corner)

        }
        businessTv.setOnClickListener {
            businessTv.setTextColor(resources.getColor(R.color.black))
            businessTv.background =
                this.getDrawable(R.drawable.capsule_shape_fill_round_corner)

            homeTv.setTextColor(resources.getColor(R.color.white))
            homeTv.background = this.getDrawable(R.drawable.capsule_shape_round_corner)

            personalTv.setTextColor(resources.getColor(R.color.white))
            personalTv.background = this.getDrawable(R.drawable.capsule_shape_round_corner)

        }
        personalTv.setOnClickListener {
            personalTv.setTextColor(resources.getColor(R.color.black))
            personalTv.background =
                this.getDrawable(R.drawable.capsule_shape_fill_round_corner)

            businessTv.setTextColor(resources.getColor(R.color.white))
            businessTv.background = this.getDrawable(R.drawable.capsule_shape_round_corner)

            homeTv.setTextColor(resources.getColor(R.color.white))
            homeTv.background = this.getDrawable(R.drawable.capsule_shape_round_corner)

        }

        expireDateET.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
                isDeleting = count > after
            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
            }

            override fun afterTextChanged(s: Editable?) {
                if (!isDeleting && s?.length == 2) {
                    expireDateET.append("/")
                }
            }
        })
    }
}