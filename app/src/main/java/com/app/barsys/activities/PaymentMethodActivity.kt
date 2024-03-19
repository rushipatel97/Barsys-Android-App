package com.app.barsys.activities

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.ImageView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.adapter.PaymentMethodAdapter
import com.app.barsys.adapter.SavedAddressAdapter
import com.app.barsys.models.BlogPostModel

class PaymentMethodActivity : AppCompatActivity() {
    lateinit var back_img: ImageView
    lateinit var paymentMethodRv: RecyclerView
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_payment_method)
        back_img = findViewById(R.id.back_img)
        paymentMethodRv = findViewById(R.id.paymentMethodRv)
        back_img.setOnClickListener { finish() }
        setData()
    }

    private fun setData() {
        var paymentMethodList: ArrayList<BlogPostModel> = ArrayList()
        paymentMethodList.add(
            BlogPostModel(
                0,
                "XXXX XXXX XXXX 1234",
                "Credit/Debit Card",
                true,
                "Name of the Bank"
            )
        )
        paymentMethodList.add(
            BlogPostModel(
                0,
                "XXXX XXXX XXXX 5678",
                "Credit/Debit Card",
                false,
                "Name of the Bank"
            )
        )
        val layoutManager = LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)

        val readyAdapter = PaymentMethodAdapter(paymentMethodList, this)
        paymentMethodRv.setLayoutManager(layoutManager)
        paymentMethodRv.setAdapter(readyAdapter)
        paymentMethodRv.setOnFlingListener(null)
    }
}