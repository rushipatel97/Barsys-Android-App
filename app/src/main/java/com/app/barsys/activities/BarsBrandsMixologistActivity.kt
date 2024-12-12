package com.app.barsys.activities

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.adapter.BarsBrandsMixologistsAdapter
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.database.AppDatabase
import com.app.barsys.models.BarsBrandsMixologistsModel
import com.app.barsys.models.BarsModel
import com.app.barsys.models.MixologistModel
import com.app.barsys.utils.MoreOptionCustomDialog

class BarsBrandsMixologistActivity : BaseActivity() {
    private lateinit var backImg: ImageView
    private lateinit var moreIv: ImageView
    private lateinit var barsAndMixListRv: RecyclerView
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_bars_list)
        init()
        setData()
    }

    private fun setData() {
        val barsList: List<BarsModel> = AppDatabase.getDatabase(this)!!
            .barsDao()!!.all
        val mixologistList: List<MixologistModel> = AppDatabase.getDatabase(this)!!
            .mixologistsDao()!!.all

        val barsBrandsMixologistList: ArrayList<BarsBrandsMixologistsModel> = ArrayList()

        for (item in barsList) {
            val barsBrandsMixologistsModel = BarsBrandsMixologistsModel(
                item.id,
                item.name!!,
                "",
                "",
                "",
                "",
                "",
                "",
                "",
                -1,
                -1,
                item.slug!!,
                item.description!!,
                item.imageUrl!!,
                item.location!!,
                item.recipeCount
            )
            barsBrandsMixologistList.add(barsBrandsMixologistsModel)
        }

        for (item in mixologistList) {
            val barsBrandsMixologistsModel = BarsBrandsMixologistsModel(
                item.id,
                item.username!!,
                item.email!!,
                item.aboutMe!!,
                item.userCoverImage!!,
                item.userDisplayImage!!,
                item.facebook_profile_url!!,
                item.twitter_profile_url!!,
                item.instagram_profile_url!!,
                item.hasHardware,
                item.usertype,
                "",
                "",
                "",
                "",
                -1
            )
            barsBrandsMixologistList.add(barsBrandsMixologistsModel)
        }

        val layoutManager = LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)

        val readyAdapter = BarsBrandsMixologistsAdapter(barsBrandsMixologistList, this, false)
        barsAndMixListRv.layoutManager = layoutManager
        barsAndMixListRv.adapter = readyAdapter
        barsAndMixListRv.onFlingListener = null
    }

    private fun init() {
        backImg = findViewById(R.id.backImg)
        moreIv = findViewById(R.id.moreIv)
        barsAndMixListRv = findViewById(R.id.barsAndMixListRv)
        backImg.setOnClickListener { finish() }
        moreIv.setOnClickListener {
            val customDialog = MoreOptionCustomDialog(this, moreIv)
            customDialog.show()
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        val isTabSelected: Int? = data?.getIntExtra("tab", 0)
        if (isTabSelected != null && isTabSelected != 0) {
            val intent = Intent()
            intent.putExtra("tab", isTabSelected)
            setResult(RESULT_OK, intent)
            finish()
            return
        }
    }
}