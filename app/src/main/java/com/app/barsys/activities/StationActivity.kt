package com.app.barsys.activities

import android.os.Bundle
import android.util.Log
import com.app.barsys.R
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.database.AppDatabase
import com.app.barsys.fragments.StationFragment
import com.app.barsys.interfaces.ResponseInterface
import com.app.barsys.models.StationModel
import com.app.barsys.utils.Constants
import com.google.gson.Gson
import com.google.gson.JsonElement

class StationActivity : BaseActivity(), ResponseInterface {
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

    override fun success(jsonElement: JsonElement?, tag: String?) {

        if (tag.equals(Constants.PostStations, ignoreCase = true)) {
            val stationModel = StationModel().getStation(jsonElement!!)
            AppDatabase.getDatabase(this)?.stationDao()!!.insert(stationModel!!)
            showToast(resources.getString(R.string.str_station_add_successfully))
            (activity as HomeActivity).upDateCreateScreenForStation()
        } else if (tag.equals(Constants.PutStations, ignoreCase = true)) {
            val stationModel = StationModel().getStation(jsonElement!!)
            AppDatabase.getDatabase(this)?.stationDao()!!.update(
                stationModel!!.station_name!!, stationModel.ingredient,
                stationModel.quentity, stationModel.type!!
            )
            showToast(resources.getString(R.string.str_station_update_successfully))
            (activity as HomeActivity).upDateCreateScreenForStation()
        } else if (tag.equals(Constants.GetStations, ignoreCase = true)) {
            val stationModel = StationModel().getAllStations(jsonElement!!)
            Log.d("TAG", "success: ${Gson().toJson(stationModel)}")
            Log.e("TAG", "success: Get the station data: ${Gson().toJson(stationModel)}")
            if (stationModel!!.isNotEmpty()) {
                val convertedList = stationModel.map { station ->
                    Constants.convertIfAlphabetical(station)
                } as ArrayList<StationModel>

                if (convertedList.isNotEmpty()) {
                    AppDatabase.getDatabase(this)?.stationDao()!!.deleteAll()
                    AppDatabase.getDatabase(this)?.stationDao()!!.insertAll(convertedList!!)
                }

            } else {
                AppDatabase.getDatabase(this)?.stationDao()!!.deleteAll()
            }
            (activity as HomeActivity).upDateCreateScreenForStation()
            (activity as HomeActivity).upDateStationScreen()
        } else if (tag.equals(Constants.DeleteStations, ignoreCase = true)) {
            showToast(resources.getString(R.string.str_station_delete_successfully))
            (activity as HomeActivity).upDateCreateScreenForStation()
        }
    }
}