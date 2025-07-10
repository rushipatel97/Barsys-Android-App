package com.app.barsys.activities

import android.os.Bundle
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.adapter.PaymentMethodAdapter
import com.app.barsys.models.BlogPostModel

class PaymentMethodActivity : AppCompatActivity() {

    private lateinit var backImg: ImageView
    private lateinit var paymentMethodRv: RecyclerView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_payment_method)

        backImg = findViewById(R.id.back_img)
        paymentMethodRv = findViewById(R.id.paymentMethodRv)

        backImg.setOnClickListener { finish() }
        setData()
    }

    private fun setData() {
        val paymentMethodList: ArrayList<BlogPostModel> = ArrayList()
        paymentMethodList.add(
            BlogPostModel(
                0,
                "XXXX XXXX XXXX 1234",
                "Credit/Debit Card",
                true,
                "Test User"
            )
        )
        paymentMethodList.add(
            BlogPostModel(
                0,
                "XXXX XXXX XXXX 5678",
                "Credit/Debit Card",
                false,
                "Test User2"
            )
        )
        val readyAdapter = PaymentMethodAdapter(paymentMethodList, this)
        paymentMethodRv.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)
        paymentMethodRv.adapter = readyAdapter
        paymentMethodRv.onFlingListener = null
    }
}