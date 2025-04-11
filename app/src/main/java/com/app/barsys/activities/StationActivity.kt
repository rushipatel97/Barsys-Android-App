package com.app.barsys.activities

import android.Manifest
import android.app.Activity
import android.app.Dialog
import android.bluetooth.BluetoothAdapter
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.ViewGroup
import android.view.ViewOutlineProvider
import android.view.Window
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.app.ActivityCompat
import com.app.barsys.R
import com.app.barsys.application.BarsysApplication
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.bluetooth.Interchange
import com.app.barsys.database.AppDatabase
import com.app.barsys.fragments.StationFragment
import com.app.barsys.interfaces.ResponseInterface
import com.app.barsys.models.CuratedIngredientsBaseModel
import com.app.barsys.models.LiquorAndMixerItemModel
import com.app.barsys.models.StationModel
import com.app.barsys.otamodule.app.ConnectionListener
import com.app.barsys.otamodule.app.ConnectionReceiver
import com.app.barsys.otamodule.app.ProgressReceiver
import com.app.barsys.services.BluetoothService
import com.app.barsys.utils.Commons
import com.app.barsys.utils.Config
import com.app.barsys.utils.Constants
import com.google.gson.JsonElement
import eightbitlab.com.blurview.BlurView
import eightbitlab.com.blurview.RenderScriptBlur

class StationActivity : BaseActivity(), ResponseInterface, ConnectionListener {
    private lateinit var stationFragment: StationFragment
    private var isShowPerishableDialog: Boolean = false
    private var isFromPartyModeMixlistDetails: Boolean = false
    private val ingredientsList by lazy { ArrayList<CuratedIngredientsBaseModel>() }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_station)
        ConnectionReceiver.bindListener(this)
        getIntentInfo()
    }

    private fun getIntentInfo() {
        if (intent.extras != null) {
            if (intent?.extras!!.containsKey(Constants.bundleParams)) {
                val bundle = intent?.extras!!.getBundle(Constants.bundleParams)
                if (bundle != null) {
                    if (bundle.containsKey(Constants.isFromPartyModeMixlistDetails)) {
                        isFromPartyModeMixlistDetails =
                            bundle.getBoolean(Constants.isFromPartyModeMixlistDetails, false)
                    }
                    if (bundle.containsKey(Constants.isSerializableExtra)) {
                        val serializableData =
                            bundle.getParcelableArrayList<CuratedIngredientsBaseModel>(Constants.isSerializableExtra)
                        if (!serializableData.isNullOrEmpty()) {
                            ingredientsList.addAll(serializableData)
                        }
                    }
                }
            }
        }
    }

    private fun openStationFragment() {
        stationFragment = StationFragment()
        val bundle = Bundle()
        bundle.putBoolean(Constants.isFromStationActivity, true)
        bundle.putBoolean(Constants.isFromPartyModeMixlistDetails, isFromPartyModeMixlistDetails)
        bundle.putParcelableArrayList(Constants.isSerializableExtra, ingredientsList)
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
                    stationFragment.cleanStation(isSelectedPositionTemp)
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
        } else if(resultCode == Constants.RESULT_CLOSE_ALL) {
            val abc = data?.getBooleanExtra("ABC", false)
            if (abc != null) {
                if (abc) {
                    setResult(Constants.RESULT_CLOSE_ALL, data)
                    finish()
                }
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
        if (BluetoothService.mBindedService == null) {
            Config.bluetoothOff(this, HomeActivity::class.java)
        } else {
            openStationFragment()
        }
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

    override fun onConnectionChanged(state: Boolean) {
        if (!state) {
            BarsysApplication.bleManager = null
            BluetoothService.mBindedService = null
            BarsysApplication.whichDeviceSelect = -1
            Config.bluetoothOff(this, HomeActivity::class.java)
        }
    }

    private val BLUETOOTH_PERMISSIONS_S1 = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        arrayOf(Manifest.permission.BLUETOOTH_CONNECT)
    } else {
        arrayOf()
    }

    fun clickOnBluetooth() {
        if (BluetoothService.mBindedService != null && BluetoothService.mBindedService!!.btConnect) {
            openDeviceConnectedDialog()
        } else {
            val bluetoothAdapter = BluetoothAdapter.getDefaultAdapter()
            if (!bluetoothAdapter.isEnabled) {
                openBluetoothOnPermissionDialog()
            } else {
                openDialog()
            }
        }
    }

    fun openDialog() {
        val dialog = Dialog(this, R.style.CustomDialogStyle)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(true)
        dialog.setContentView(R.layout.dialog_choose_device)

        val closeImageView = dialog.findViewById<ImageView>(R.id.closeImageView)
        val barsysCoasterLayout = dialog.findViewById<LinearLayout>(R.id.barsys_coaster_layout)
        val barsys360Layout = dialog.findViewById<LinearLayout>(R.id.barsys360Layout)
        val blurView = dialog.findViewById<BlurView>(R.id.blurView)
        val radius = 20f

        val decorView = window.decorView
        val rootView = decorView.findViewById<ViewGroup>(android.R.id.content)

        blurView.setupWith(rootView, RenderScriptBlur(this))
            .setBlurRadius(radius)

        blurView.outlineProvider = ViewOutlineProvider.BACKGROUND
        blurView.clipToOutline = true
        blurView.setBlurRadius(20f)

        closeImageView.setOnClickListener {
            BarsysApplication.whichDeviceSelect = -1
            dialog.dismiss()
        }

        barsysCoasterLayout.setOnClickListener {
            dialog.dismiss()
            /*val isCoasterOnBoardOpen1 = getPrefBoolean(Constants.isCoasterOnBoardOpen)
             if (!isCoasterOnBoardOpen1) {
                flutterEngine = FlutterEngine(this)
                flutterEngine.navigationChannel.setInitialRoute("device_onboarding_only_coaster")
                callBackFromFlutterCode()

                whichDeviceSelect = Constants.IS_BARSYS_COSTER
                setPrefBoolean(Constants.isCoasterOnBoardOpen, true)
                openFlutterCode("device_onboarding_only_coaster", this)
                return@setOnClickListener
            }*/

            activity = this

            ConnectionReceiver.bindListener(this)

            setOnResume()
            bluetoothClick()
            BarsysApplication.isSearchDialogCancel = false
            BarsysApplication.whichDeviceSelect = Constants.IS_BARSYS_COSTER
            //openDialog2(HashMap())
        }
        barsys360Layout.setOnClickListener {
            dialog.dismiss()
            /*val is360OnBoardOpen1 = getPrefBoolean(Constants.is360OnBoardOpen)
            if (!is360OnBoardOpen1) {
                flutterEngine = FlutterEngine(this)
                flutterEngine.navigationChannel.setInitialRoute("device_onboarding_only_360")
                callBackFromFlutterCode()

                whichDeviceSelect = Constants.IS_BARSYS_360
                setPrefBoolean(Constants.is360OnBoardOpen, true)
                openFlutterCode("device_onboarding_only_360", this)
                return@setOnClickListener
            }*/

            activity = this

            ConnectionReceiver.bindListener(this)

            BarsysApplication.whichDeviceSelect = Constants.IS_BARSYS_360

            setOnResume()
            bluetoothClick()
            BarsysApplication.isSearchDialogCancel = false
            //openDialog2(HashMap())
        }
        dialog.show()
    }

    private fun openBluetoothOnPermissionDialog() {
        val dialog = Dialog(this, R.style.CustomDialogStyle)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(true)
        dialog.setContentView(R.layout.dialog_bluetooth_permission)

        val enableTv = dialog.findViewById<TextView>(R.id.enableTv)

        enableTv.setOnClickListener {
            dialog.dismiss()
            activity = this
            val enableBtIntent = Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (ActivityCompat.checkSelfPermission(
                        activity!!, Manifest.permission.BLUETOOTH_CONNECT
                    ) != PackageManager.PERMISSION_GRANTED
                ) {
                    ActivityCompat.requestPermissions(
                        activity!!, BLUETOOTH_PERMISSIONS_S1, 24
                    )
                    return@setOnClickListener
                }
            }
            startActivityForResult(enableBtIntent, 1)
        }

        dialog.show()
    }

    private fun openDeviceConnectedDialog() {
        val dialog = Dialog(this, R.style.CustomDialogStyle)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(true)
        dialog.setContentView(R.layout.dialog_device_connected)

        val closeImageView = dialog.findViewById<ImageView>(R.id.closeImageView)
        val deviceImg = dialog.findViewById<ImageView>(R.id.deviceImg)
        val deviceTitle = dialog.findViewById<TextView>(R.id.deviceTitle)
        val deviceName = dialog.findViewById<TextView>(R.id.deviceName)
        val disconnectTv = dialog.findViewById<TextView>(R.id.disconnectTv)
        val blurView = dialog.findViewById<BlurView>(R.id.blurView)
        val radius = 20f

        val decorView = window.decorView
        val rootView = decorView.findViewById<ViewGroup>(android.R.id.content)

        blurView.setupWith(rootView, RenderScriptBlur(this))
            .setBlurRadius(radius)

        blurView.outlineProvider = ViewOutlineProvider.BACKGROUND
        blurView.clipToOutline = true
        blurView.setBlurRadius(20f)

        closeImageView.setOnClickListener {
            dialog.dismiss()
        }
        disconnectTv.setOnClickListener {
            dialog.dismiss()
            if (BluetoothService.mBindedService != null && BluetoothService.mBindedService!!.btConnect) {
                if (BarsysApplication.whichDeviceSelect == Constants.IS_BARSYS_360) {
                    if (!this.isDestroyed) {
                        (activity as HomeActivity).updateViewPagerForControlCenter()
                        (activity as HomeActivity).updateViewPagerForMyBar()
                    }
                }
                BluetoothService.mBindedService!!.disconnectble(this)
            }
        }

        if (BarsysApplication.whichDeviceSelect == Constants.IS_BARSYS_360) {
            deviceImg.setImageDrawable(resources.getDrawable(R.drawable.barsys_360_device_img))
            deviceTitle.text = "Barsys360"
        }

        deviceName.text = Interchange.name

        dialog.show()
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
