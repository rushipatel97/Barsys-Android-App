package com.app.barsys.activities

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.ImageView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.adapter.FavoritesAdapter
import com.app.barsys.adapter.SavedAddressAdapter
import com.app.barsys.models.BlogPostModel

class SavedAddressActivity : AppCompatActivity() {

    lateinit var back_img: ImageView
    lateinit var addressRv: RecyclerView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_saved_address)
        back_img = findViewById(R.id.back_img)
        addressRv = findViewById(R.id.addressRv)
        back_img.setOnClickListener { finish() }
        setData()
    }

    private fun setData() {
        var addressList: ArrayList<BlogPostModel> = ArrayList()
        addressList.add(
            BlogPostModel(
                0,
                "Home",
                "Lorem ipsum dolor sit amet, consectetur adipiscing elit, sed do eiusmod tempor incididunt ut labore et dolore magna aliqua.",
                true,
                ""
            )
        )
        addressList.add(
            BlogPostModel(
                0,
                "Work",
                "Lorem ipsum dolor sit amet, consectetur adipiscing elit, sed do eiusmod tempor incididunt ut labore et dolore magna aliqua.",
                false,
                ""
            )
        )
        val layoutManager = LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)

        val readyAdapter = SavedAddressAdapter(addressList, this)
        addressRv.setLayoutManager(layoutManager)
        addressRv.setAdapter(readyAdapter)
        addressRv.setOnFlingListener(null)
    }
}