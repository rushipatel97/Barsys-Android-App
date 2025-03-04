package com.app.barsys.activities

import android.annotation.SuppressLint
import android.app.Activity
import android.os.Bundle
import android.os.Handler
import android.os.Looper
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
    private lateinit var stationFragment: StationFragment
    private var isShowPerishableDialog: Boolean = false
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_station)
        stationFragment = StationFragment()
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
            /*AppDatabase.getDatabase(this)?.stationDao()!!.insert(stationModel!!)*/
            showToast(resources.getString(R.string.str_station_add_successfully))
            (activity as BaseActivity).getStationsWithDeviceName(
                this,
                Constants.GetStations
            )
            /*(activity as HomeActivity).upDateCreateScreenForStation()*/
        } else if (tag.equals(Constants.PutStations, ignoreCase = true)) {
            val stationModel = StationModel().getStation(jsonElement!!)
            Log.d("TAG", "success: ${Gson().toJson(stationModel)}")
            /*AppDatabase.getDatabase(this)?.stationDao()!!.update(
                stationModel!!.station_name!!, stationModel.ingredient,
                stationModel.quentity, stationModel.type!!
            )*/
            Log.e("TAG", "success: Get update data on station screen 2" + stationFragment)
            showToast(resources.getString(R.string.str_station_update_successfully))
            (activity as BaseActivity).getStationsWithDeviceName(
                this,
                Constants.GetStations
            )
            /*if (stationFragment != null) {
                stationFragment.onResume()
            }*/
            /*(activity as HomeActivity).upDateCreateScreenForStation()*/
        } else if (tag.equals(Constants.GetStations, ignoreCase = true)) {
            val stationModel = StationModel().getAllStations(jsonElement!!)
            if (stationModel!!.isNotEmpty()) {
                if (validatestatedata(stationModel, this)) {
                    val convertedList = stationModel.map { station ->
                        Constants.convertIfAlphabetical(station)
                    } as ArrayList<StationModel>
                    if (convertedList.isNotEmpty()) {
                        AppDatabase.getDatabase(this)?.stationDao()!!.deleteAll()
                        AppDatabase.getDatabase(this)?.stationDao()!!.insertAll(convertedList)
                        callStationsOnResponse()
                    }
                } else {
                    AppDatabase.getDatabase(this)?.stationDao()!!.deleteAll()
                    callStationsOnResponse()
                }
            } else {
                AppDatabase.getDatabase(this)?.stationDao()!!.deleteAll()
                callStationsOnResponse()
            }
            /*AppDatabase.getDatabase(this)?.stationDao()!!.deleteAll()
            if (stationModel.isNotEmpty()) {
                AppDatabase.getDatabase(this)?.stationDao()!!.insertAll(stationModel)
            }
            Thread(Runnable {  }, ).start()*/
        } else if (tag.equals(Constants.DeleteStations, ignoreCase = true)) {
            showToast(resources.getString(R.string.str_station_delete_successfully))
            (activity as BaseActivity).getStationsWithDeviceName(
                this,
                Constants.GetStations
            )
            /*(activity as HomeActivity).upDateCreateScreenForStation()*/
        }
    }

    private fun callStationsOnResponse() {
        if (!isShowPerishableDialog) {
            isShowPerishableDialog = true
            stationFragment.checkPerishableIngredientsInStationsDialog()
        }
        stationFragment.onResume()
        if (activity is HomeActivity) {
            (activity as HomeActivity).upDateStationScreen()
            (activity as HomeActivity).upDateCreateScreenForStation()
        }
    }

    override fun onResume() {
        super.onResume()
        stationFragment = StationFragment()
        val bundle = Bundle()
        bundle.putBoolean(Constants.isFromStationActivity, true)
        stationFragment.arguments = bundle
        supportFragmentManager
            .beginTransaction()
            .replace(R.id.fragment_container_view, stationFragment, Constants.station)
            .disallowAddToBackStack()
            .commit()
    }

    fun validatestatedata(
        stationModellist: ArrayList<StationModel>?,
        activity: Activity,
    ): Boolean {
        for (i in 0..<stationModellist!!.size) {
            val stationModel = StationModel()
            if (stationModellist[i].quentity > 750) {
                Log.e("TAG", "success: getresponse2")
                stationModel.quentity = 750.0
                stationModel.id = stationModellist.get(i).id
                stationModel.fkUserId = stationModellist.get(i).fkUserId
                stationModel.ingredient = stationModellist.get(i).ingredient
                stationModel.device_name = stationModellist.get(i).device_name
                stationModel.station_name = stationModellist.get(i).station_name
                stationModel.type = stationModellist.get(i).type
                (activity as BaseActivity).updateStations(
                    activity,
                    stationModel,
                    Constants.PutStations
                )
            }
        }
        return true
    }
}












/*
package com.app.barsys.activities

import android.annotation.SuppressLint
import android.app.Activity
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
    lateinit var stationFragment : StationFragment
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_station)
         stationFragment = StationFragment()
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

    @SuppressLint("SuspiciousIndentation")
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
            Log.e("TAG", "success: Get update data on station screen 2" + stationFragment)
            if (stationFragment != null) {
                stationFragment.onResume()
            }
            showToast(resources.getString(R.string.str_station_update_successfully))
            (activity as HomeActivity).upDateCreateScreenForStation()
        } else if (tag.equals(Constants.GetStations, ignoreCase = true)) {
            Log.e("TAG", "success: Get data on station screen 1")
            val stationModel = StationModel().getAllStations(jsonElement!!)
            if (stationModel!!.isNotEmpty()) {
                if (validatestatedata(stationModel!!, this)) {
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
    fun validatestatedata(
        stationModellist: ArrayList<StationModel>?,
        activity: Activity,
    ) : Boolean{
        for (i in 0..stationModellist!!.size-1) {
            var stationModel = StationModel()
            if (stationModellist.get(i).quentity > 750) {
                Log.e("TAG", "success: getresponse2" )
                stationModel.quentity = 750.0
                stationModel.id = stationModellist.get(i).id
                stationModel.fkUserId = stationModellist.get(i).fkUserId
                stationModel.ingredient = stationModellist.get(i).ingredient
                stationModel.device_name = stationModellist.get(i).device_name
                stationModel.station_name = stationModellist.get(i).station_name
                stationModel.type = stationModellist.get(i).type
                (activity as BaseActivity).updateStations(
                    activity,
                    stationModel,
                    Constants.PutStations
                )
            }
        }
     return true
    }

}*/
