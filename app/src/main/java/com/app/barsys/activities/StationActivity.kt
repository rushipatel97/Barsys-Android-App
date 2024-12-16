package com.app.barsys.activities

import android.Manifest
import android.app.Dialog
import android.bluetooth.BluetoothAdapter
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.ViewGroup
import android.view.ViewOutlineProvider
import android.view.Window
import android.widget.ImageView
import android.widget.TextView
import androidx.core.app.ActivityCompat
import com.app.barsys.R
import com.app.barsys.application.BarsysApplication
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.bluetooth.Interchange
import com.app.barsys.fragments.StationFragment
import com.app.barsys.services.BluetoothService
import com.app.barsys.utils.Constants
import eightbitlab.com.blurview.BlurView
import eightbitlab.com.blurview.RenderScriptBlur

class StationActivity : BaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_station)
        val stationFragment = StationFragment()
        val bundle = Bundle()
        bundle.putBoolean(Constants.isFromStationActivity, true)
        stationFragment.arguments = bundle
        supportFragmentManager
            .beginTransaction()
            .add(R.id.fragment_container_view, stationFragment, Constants.station)
            .disallowAddToBackStack()
            .commit()
    }

    fun finishStationActivity() {
        finish()
    }

    fun callFunctionAtHomeActivity() {
        (activity as HomeActivity).clickOnBluetooth()
    }
}