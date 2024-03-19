package com.app.barsys.activities

import android.content.res.ColorStateList
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.RelativeLayout
import android.widget.TextView
import com.app.barsys.R

class NewPaymentMethodActivity : AppCompatActivity() {
    lateinit var selectionCardIv: ImageView
    lateinit var cardIv: ImageView
    lateinit var selectionBankIv: ImageView
    lateinit var bankIv: ImageView
    lateinit var back_img: ImageView
    lateinit var cardTitleTv: TextView
    lateinit var bankTitleTv: TextView
    lateinit var cardLayout: RelativeLayout
    lateinit var bankLayout: RelativeLayout
    lateinit var bankDetailsLayout: RelativeLayout
    lateinit var cardDetailsLayout: RelativeLayout
    lateinit var expireDateET: EditText
    var isCardSelect = true
    private var isDeleting: Boolean = false
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_new_payment_method)
        init()
    }

    private fun init() {
        selectionCardIv = findViewById(R.id.selectionCardIv)
        cardIv = findViewById(R.id.cardIv)
        cardTitleTv = findViewById(R.id.cardTitleTv)
        selectionBankIv = findViewById(R.id.selectionBankIv)
        bankIv = findViewById(R.id.bankIv)
        bankTitleTv = findViewById(R.id.bankTitleTv)
        cardLayout = findViewById(R.id.cardLayout)
        bankLayout = findViewById(R.id.bankLayout)
        back_img = findViewById(R.id.back_img)
        bankDetailsLayout = findViewById(R.id.bankDetailsLayout)
        cardDetailsLayout = findViewById(R.id.cardDetailsLayout)
        expireDateET = findViewById(R.id.expireDateET)
        back_img.setOnClickListener { finish() }

        cardLayout.setOnClickListener {
            isCardSelect = true
            setSelection(isCardSelect)
        }
        bankLayout.setOnClickListener {
            isCardSelect = false
            setSelection(isCardSelect)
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

    private fun setSelection(isCardSelect: Boolean) {
        if (isCardSelect) {
            selectionCardIv.setImageResource(R.drawable.select_round_2)

            selectionCardIv!!.imageTintList =
                ColorStateList.valueOf(resources.getColor(R.color.like_color))

            cardIv!!.imageTintList =
                ColorStateList.valueOf(resources.getColor(R.color.like_color))
            cardTitleTv.setTextColor(resources.getColor(R.color.like_color))

            selectionBankIv.setImageResource(R.drawable.de_select_round_2)

            selectionBankIv!!.imageTintList =
                ColorStateList.valueOf(resources.getColor(R.color.white))

            bankIv!!.imageTintList =
                ColorStateList.valueOf(resources.getColor(R.color.white))
            bankTitleTv.setTextColor(resources.getColor(R.color.white))

            cardDetailsLayout.visibility = View.VISIBLE
            bankDetailsLayout.visibility = View.GONE
        } else {
            selectionBankIv.setImageResource(R.drawable.select_round_2)

            selectionBankIv!!.imageTintList =
                ColorStateList.valueOf(resources.getColor(R.color.like_color))

            bankIv!!.imageTintList =
                ColorStateList.valueOf(resources.getColor(R.color.like_color))
            bankTitleTv.setTextColor(resources.getColor(R.color.like_color))

            selectionCardIv.setImageResource(R.drawable.de_select_round_2)

            selectionCardIv!!.imageTintList =
                ColorStateList.valueOf(resources.getColor(R.color.white))

            cardIv!!.imageTintList =
                ColorStateList.valueOf(resources.getColor(R.color.white))
            cardTitleTv.setTextColor(resources.getColor(R.color.white))

            cardDetailsLayout.visibility = View.GONE
            bankDetailsLayout.visibility = View.VISIBLE
        }
    }

}