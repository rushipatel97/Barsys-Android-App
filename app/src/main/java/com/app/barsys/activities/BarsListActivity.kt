package com.app.barsys.activities

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.adapter.BarsAdapter
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.database.AppDatabase
import com.app.barsys.models.BarsModel
import com.app.barsys.models.MixologistModel
import com.app.barsys.utils.MoreOptionCustomDialog

class BarsListActivity : BaseActivity() {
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
        val mixologistModels: List<BarsModel> = AppDatabase.getDatabase(this)!!
            .barsDao()!!.all

        val layoutManager = LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)

        val readyAdapter = BarsAdapter(mixologistModels, this, false)
        barsAndMixListRv.layoutManager = layoutManager
        barsAndMixListRv.adapter = readyAdapter
        barsAndMixListRv.onFlingListener = null
    }

    private fun init() {
        registerScreenName(javaClass.simpleName)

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