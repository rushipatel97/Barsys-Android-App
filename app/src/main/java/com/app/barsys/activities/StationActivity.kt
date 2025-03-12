package com.app.barsys.activities

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import com.app.barsys.R
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.database.AppDatabase
import com.app.barsys.fragments.StationFragment
import com.app.barsys.interfaces.ResponseInterface
import com.app.barsys.models.LiquorAndMixerItemModel
import com.app.barsys.models.StationModel
import com.app.barsys.utils.Commons
import com.app.barsys.utils.Config
import com.app.barsys.utils.Constants
import com.google.gson.Gson
import com.google.gson.JsonElement
import kotlinx.coroutines.delay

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

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 111 && resultCode == Activity.RESULT_OK) {
            var tabPosition: Int = 0
            var isFromChangeItem: Boolean = false
            if (data?.hasExtra("tab")!!) {
                tabPosition = data.getIntExtra("tab", 0)
            }
            if (data.hasExtra("isFromChangeItem")) {
                isFromChangeItem = data.getBooleanExtra("isFromChangeItem", false)
            }
            if (tabPosition != 0) {
                if (activity is HomeActivity) {
                    (activity as HomeActivity).setTab(tabPosition)
                }
            } else if (isFromChangeItem) {
                val isSelectedPositionTemp = data.getIntExtra("isSelectedPosition", 0)
                val intent =
                    Intent(this, AddStationIngredientsActivity::class.java)
                intent.putExtra("isSelectedPosition", isSelectedPositionTemp)
                startActivityForResult(intent, 111)

                stationFragment.stationIngredientsList.clear()
                stationFragment.stationIngredientsList = AppDatabase.getDatabase(this)
                    ?.stationDao()!!.all as ArrayList<StationModel>

                Handler(Looper.getMainLooper()).postDelayed(Runnable {
                    stationFragment.isFromUpdateOrInsert = true
                }, 100)
            } else {
                val removeStation = data.getBooleanExtra("removeStation", false)
                if (removeStation == false) {
                    val item: LiquorAndMixerItemModel =
                        data.getSerializableExtra("item") as LiquorAndMixerItemModel
                    val isSelectedPositionTemp = data.getIntExtra("isSelectedPosition", 0)

                    val stationModel = StationModel()
                    stationModel.station_name = isSelectedPositionTemp.toString()

                    val deviceName360 = Config.getPrefString(Constants.deviceName360)
                    if (!deviceName360.isNullOrEmpty()) {
                        stationModel.device_name = deviceName360
                    }

                    val stationModel1 =
                        AppDatabase.getDatabase(this)!!.stationDao()
                            .getAll(stationModel.station_name!!)

                    //stationModel.fkUserId = getPrefInt(userId)
                    stationModel.ingredient = item.id
                    stationModel.quentity = item.qty
                    val getCategoryId =
                        AppDatabase.getDatabase(this)!!.buParentIngredientDao()
                            .getCategoryId(item.id)
                    if (getCategoryId == 2) {
                        stationModel.type = "1"
                    } else {
                        stationModel.type = "0"
                    }

                    val isLiquorExist =
                        Constants.isStationInList(
                            stationFragment.stationIngredientsList,
                            stationModel
                        )
                    if (isLiquorExist) {
                        Commons.showMessage(
                            this,
                            resources.getString(R.string.str_item_already_in_list)
                        )
                        return
                    }

                    stationFragment.stationIngredientsList.remove(stationModel)
                    Log.e("TAG", "onActivityResult: here i am")

                    /*setStationData(isSelectedPositionTemp!!, stationModel)*/

                    if (stationModel1 != null) {
                        stationModel.id = stationModel1.id
                        (activity as BaseActivity).updateStations(
                            this,
                            stationModel,
                            Constants.PutStations
                        )
                    } else {
                        (activity as BaseActivity).addStations(
                            this,
                            stationModel,
                            Constants.PostStations
                        )
                    }
                } else {
                    val isSelectedPositionTemp = data.getIntExtra("isSelectedPosition", 0)
                    stationFragment.cleanStation(isSelectedPositionTemp!!)
                }
            }
        } else if (requestCode == Constants.MoreOptionRequestCode && resultCode == Activity.RESULT_OK) {
            val isTabSelected: Int? = data?.getIntExtra("tab", 0)
            if (isTabSelected != null && isTabSelected != 0) {
                val intent = Intent()
                intent.putExtra("tab", isTabSelected)

                if (isTabSelected == 2) {
                    val fromRecipeDetails: Boolean =
                        data.getBooleanExtra("fromRecipeDetails", false)
                    if (fromRecipeDetails == true) {
                        val recipeId: Int = data.getIntExtra("recipeId", 0)
                        val isCustom: Boolean =
                            data.getBooleanExtra("isCustom", false)
                        intent.putExtra("recipeId", recipeId)
                        intent.putExtra("fromRecipeDetails", true)
                        intent.putExtra("isCustom", isCustom)

                        val isFromParentChildCheck: Boolean =
                            data.getBooleanExtra("isFromParentChildCheck", false)
                        if (isFromParentChildCheck == true) {
                            val parentChildMapJson = data.getStringExtra("parentChildMapJson")
                            intent.putExtra("parentChildMapJson", parentChildMapJson)
                            intent.putExtra("isFromParentChildCheck", true)
                        }
                    }
                }

                setResult(RESULT_OK, intent)
                finish()
                return
            }
        }
    }

    override fun success(jsonElement: JsonElement?, tag: String?) {
        if (tag.equals(Constants.PostStations, ignoreCase = true)) {
            val stationModel = StationModel().getStation(jsonElement!!)
            /*AppDatabase.getDatabase(this)?.stationDao()!!.insert(stationModel!!)*/
            /*showToast(resources.getString(R.string.str_station_add_successfully))*/
            callGetStationsApi()
            /*(activity as HomeActivity).upDateCreateScreenForStation()*/
        } else if (tag.equals(Constants.PutStations, ignoreCase = true)) {
            val stationModel = StationModel().getStation(jsonElement!!)
            /*AppDatabase.getDatabase(this)?.stationDao()!!.update(
                stationModel!!.station_name!!, stationModel.ingredient,
                stationModel.quentity, stationModel.type!!
            )*/
            /*showToast(resources.getString(R.string.str_station_update_successfully))*/
            callGetStationsApi()
            /*if (stationFragment != null) {
                stationFragment.onResume()
            }*/
            /*(activity as HomeActivity).upDateCreateScreenForStation()*/
        } else if (tag.equals(Constants.GetStations, ignoreCase = true)) {
            val stationModel = StationModel().getAllStations(jsonElement!!)
            if (stationModel.isNotEmpty()) {
                if (validatestatedata(stationModel, this)) {
                    val convertedList = stationModel.map { station ->
                        Constants.convertIfAlphabetical(station)
                    } as ArrayList<StationModel>
                    if (convertedList.isNotEmpty()) {
                        AppDatabase.getDatabase(this)?.stationDao()!!.deleteAll()
                        AppDatabase.getDatabase(this)?.stationDao()!!.insertAll(convertedList)
                    }
                } else {
                    AppDatabase.getDatabase(this)?.stationDao()!!.deleteAll()
                }
            } else {
                AppDatabase.getDatabase(this)?.stationDao()!!.deleteAll()
            }
            Handler().postDelayed({
                callStationsOnResponse()
            }, 1000)
        } else if (tag.equals(Constants.DeleteStations, ignoreCase = true)) {
            /*showToast(resources.getString(R.string.str_station_delete_successfully))*/
            /*(activity as HomeActivity).upDateCreateScreenForStation()*/
            callGetStationsApi()
        }
    }

    private fun callGetStationsApi() {
        (activity as BaseActivity).getStationsWithDeviceName(
            this,
            Constants.GetStations
        )
    }

    private fun callStationsOnResponse() {
        if (!isShowPerishableDialog) {
            isShowPerishableDialog = true
            if (stationFragment.isResumed) stationFragment.checkPerishableIngredientsInStationsDialog()
        }

        if (stationFragment.isResumed) stationFragment.onResume()
        if (activity is HomeActivity) {
            (activity as HomeActivity).upDateStationScreen()
            (activity as HomeActivity).upDateCreateScreenForStationFromStation()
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
