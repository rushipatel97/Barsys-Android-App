package com.app.barsys.activities

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import com.app.barsys.R
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.services.BluetoothService.Companion.mBindedService
import com.example.circularprogressbar.CircularProgressBar


class StationSelectionActivity : BaseActivity() {
    private lateinit var backImg: ImageView
    private lateinit var titleTv: TextView
    private lateinit var subTitleTv: TextView
    private lateinit var startTv: TextView
    private lateinit var instructionTv: TextView
    private lateinit var layoutOneStation: LinearLayout
    private lateinit var layoutTwoStation: LinearLayout
    private lateinit var layoutThreeStation: LinearLayout
    private lateinit var layoutFourStation: LinearLayout
    private lateinit var layoutFiveStation: LinearLayout
    private lateinit var layoutSixStation: LinearLayout
    private lateinit var oneStationProgress: CircularProgressBar
    private lateinit var twoStationProgress: CircularProgressBar
    private lateinit var threeStationProgress: CircularProgressBar
    private lateinit var fourStationProgress: CircularProgressBar
    private lateinit var fiveStationProgress: CircularProgressBar
    private lateinit var sixStationProgress: CircularProgressBar
    private lateinit var oneStationIv: ImageView
    private lateinit var twoStationIv: ImageView
    private lateinit var threeStationIv: ImageView
    private lateinit var fourStationIv: ImageView
    private lateinit var fiveStationIv: ImageView
    private lateinit var sixStationIv: ImageView
    private var isFromStationCleanUp = true
    private var whichStationSelected = 0
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_station_selection)
        init()
    }

    private fun init() {
        backImg = findViewById(R.id.backImg)
        titleTv = findViewById(R.id.titleTv)
        subTitleTv = findViewById(R.id.subTitleTv)
        layoutOneStation = findViewById(R.id.layoutOneStation)
        layoutTwoStation = findViewById(R.id.layoutTwoStation)
        layoutThreeStation = findViewById(R.id.layoutThreeStation)
        layoutFourStation = findViewById(R.id.layoutFourStation)
        layoutFiveStation = findViewById(R.id.layoutFiveStation)
        layoutSixStation = findViewById(R.id.layoutSixStation)
        oneStationProgress = findViewById(R.id.oneStationProgress)
        twoStationProgress = findViewById(R.id.twoStationProgress)
        threeStationProgress = findViewById(R.id.threeStationProgress)
        fourStationProgress = findViewById(R.id.fourStationProgress)
        fiveStationProgress = findViewById(R.id.fiveStationProgress)
        sixStationProgress = findViewById(R.id.sixStationProgress)
        oneStationIv = findViewById(R.id.oneStationIv)
        twoStationIv = findViewById(R.id.twoStationIv)
        threeStationIv = findViewById(R.id.threeStationIv)
        fourStationIv = findViewById(R.id.fourStationIv)
        fiveStationIv = findViewById(R.id.fiveStationIv)
        sixStationIv = findViewById(R.id.sixStationIv)
        startTv = findViewById(R.id.startTv)
        instructionTv = findViewById(R.id.instructionTv)
        whichStationSelected = 0

        isFromStationCleanUp = intent.getBooleanExtra("isFromStationCleanUp", true)

        if (!isFromStationCleanUp) {
            titleTv.text = "Station Flush"
            subTitleTv.text = "Please select the station you would like to flush"
            instructionTv.text =
                "*Please make sure there no items placed on the glass tray before starting the flushing process"
            oneStationIv.setImageDrawable(resources.getDrawable(R.drawable.station_flush_icon))
            twoStationIv.setImageDrawable(resources.getDrawable(R.drawable.station_flush_icon))
            threeStationIv.setImageDrawable(resources.getDrawable(R.drawable.station_flush_icon))
            fourStationIv.setImageDrawable(resources.getDrawable(R.drawable.station_flush_icon))
            fiveStationIv.setImageDrawable(resources.getDrawable(R.drawable.station_flush_icon))
            sixStationIv.setImageDrawable(resources.getDrawable(R.drawable.station_flush_icon))
        }

        backImg.setOnClickListener {
            finish()
        }

        layoutOneStation.setOnClickListener {
            setStationSelection(1)
        }
        layoutTwoStation.setOnClickListener {
            setStationSelection(2)
        }
        layoutThreeStation.setOnClickListener {
            setStationSelection(3)
        }
        layoutFourStation.setOnClickListener {
            setStationSelection(4)
        }
        layoutFiveStation.setOnClickListener {
            setStationSelection(5)
        }
        layoutSixStation.setOnClickListener {
            setStationSelection(6)
        }

        startTv.setOnClickListener {
            if (whichStationSelected != 0) {
                if (mBindedService != null && mBindedService!!.btConnect) {
                    val intent = Intent(this, StationCleanAndFlushActivity::class.java)
                    intent.putExtra("whichStationSelected", whichStationSelected)
                    intent.putExtra("isFromStationCleanUp", isFromStationCleanUp)
                    startActivity(intent)
//                    finish()
                    Handler(Looper.getMainLooper()).postDelayed({resetPreferences()}, 1000L)
                } else {
                    showToast(resources.getString(R.string.str_device_not_connected))
                }
            } else {
                showToast(resources.getString(R.string.str_no_station_selected_please_select_a_station_first))
            }
        }
    }

    private fun resetPreferences() {
        whichStationSelected = 0
        isFromStationCleanUp = true
        oneStationProgress.progress = 0
        twoStationProgress.progress = 0
        threeStationProgress.progress = 0
        fourStationProgress.progress = 0
        fiveStationProgress.progress = 0
        sixStationProgress.progress = 0
    }

    private fun setStationSelection(position: Int) {
        whichStationSelected = position

        oneStationProgress.progress = 0
        twoStationProgress.progress = 0
        threeStationProgress.progress = 0
        fourStationProgress.progress = 0
        fiveStationProgress.progress = 0
        sixStationProgress.progress = 0

        if (position == 1) {
            oneStationProgress.progress = 100
        } else if (position == 2) {
            twoStationProgress.progress = 100
        } else if (position == 3) {
            threeStationProgress.progress = 100
        } else if (position == 4) {
            fourStationProgress.progress = 100
        } else if (position == 5) {
            fiveStationProgress.progress = 100
        } else if (position == 6) {
            sixStationProgress.progress = 100
        }
    }
}