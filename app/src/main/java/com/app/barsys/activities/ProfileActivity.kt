package com.app.barsys.activities

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.RelativeLayout
import androidx.appcompat.app.AppCompatActivity
import com.app.barsys.R

class ProfileActivity : AppCompatActivity() {

    private lateinit var back_img: ImageView
    private lateinit var your_info_layout: RelativeLayout
    private lateinit var payment_method_layout: RelativeLayout
    private lateinit var shipping_address_layout: RelativeLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        back_img = findViewById(R.id.back_img)
        your_info_layout = findViewById(R.id.your_info_layout)
        payment_method_layout = findViewById(R.id.payment_method_layout)
        shipping_address_layout = findViewById(R.id.shipping_address_layout)

        back_img.setOnClickListener { finish() }

        your_info_layout.setOnClickListener {
            val intent = Intent(this, YourInfoActivity::class.java)
            startActivity(intent)
        }

        shipping_address_layout.setOnClickListener {
            val intent = Intent(this, SavedAddressActivity::class.java)
            startActivity(intent)
        }
        payment_method_layout.setOnClickListener {
            val intent = Intent(this, PaymentMethodActivity::class.java)
            startActivity(intent)
        }
    }
}