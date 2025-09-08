package com.app.barsys.fragments

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.appcompat.widget.AppCompatButton
import androidx.fragment.app.Fragment
import com.app.barsys.R
import com.app.barsys.activities.AddStationIngredientsActivity
import com.app.barsys.activities.HomeActivity
import com.app.barsys.activities.MyFavoritesActivity
import com.app.barsys.activities.SelectQuantityActivity
import com.app.barsys.activities.StationActivity
import com.app.barsys.application.BarsysApplication
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.database.AppDatabase
import com.app.barsys.models.LiquorAndMixerItemModel
import com.app.barsys.models.StationModel
import com.app.barsys.services.BluetoothService
import com.app.barsys.utils.Config
import com.app.barsys.utils.Config.Companion.checkPerishableIngredientsInStationsDialog
import com.app.barsys.utils.Config.Companion.getPrefLong
import com.app.barsys.utils.Constants
import com.app.barsys.utils.Constants.PostStations
import com.app.barsys.utils.Constants.PutStations
import com.app.barsys.utils.Constants.isDeviceConnectRedirection
import com.app.barsys.utils.Constants.isScreenRedirection
import com.app.barsys.utils.OpenWarningDialog
import com.app.barsys.utils.OverPouringWarningFor360StationsDialog
import com.example.circularprogressbar.CircularProgressBar
import com.urbanairship.UAirship
import kotlin.math.round

class StationFragment : Fragment(), OverPouringWarningFor360StationsDialog.OpenStation {
    private lateinit var likeImg: ImageView
    private lateinit var profileImg: ImageView
    private lateinit var bluetoothImg: ImageView
    private lateinit var layoutOneStation: LinearLayout
    private lateinit var layoutTwoStation: LinearLayout
    private lateinit var layoutThreeStation: LinearLayout
    private lateinit var headerIconLayout: LinearLayout
    private lateinit var layoutFourStation: LinearLayout
    private lateinit var layoutFiveStation: LinearLayout
    private lateinit var layoutSixStation: LinearLayout
    private lateinit var qtyOneStationProgress: CircularProgressBar
    private lateinit var qtyTwoStationProgress: CircularProgressBar
    private lateinit var qtyThreeStationProgress: CircularProgressBar
    private lateinit var qtyFourStationProgress: CircularProgressBar
    private lateinit var qtyFiveStationProgress: CircularProgressBar
    private lateinit var qtySixStationProgress: CircularProgressBar
    private lateinit var qtyOneStation: TextView
    private lateinit var qtyTwoStation: TextView
    private lateinit var qtyThreeStation: TextView
    private lateinit var qtyFourStation: TextView
    private lateinit var qtyFiveStation: TextView
    private lateinit var qtySixStation: TextView
    private lateinit var nameOneStation: TextView
    private lateinit var nameTwoStation: TextView
    private lateinit var nameThreeStation: TextView
    private lateinit var nameFourStation: TextView
    private lateinit var nameFiveStation: TextView
    private lateinit var nameSixStation: TextView
    private lateinit var ivBack: ImageView
    private lateinit var ivInfo: ImageView
    private lateinit var stationMainLayout: RelativeLayout
    private lateinit var topLayout: RelativeLayout
    private lateinit var stationBgView: View
    private lateinit var ll_start_hosting: LinearLayout
    private lateinit var btnStartHosting: AppCompatButton
    private var isSelectedPosition = -1
    var stationIngredientsList = ArrayList<StationModel>()
    var isFromUpdateOrInsert = false
    var isFromPartyModeMixlistDetails: Boolean = false
    private var openWarningDialog: OpenWarningDialog? = null
    //    private lateinit var stationInfoIv: ImageView

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_station, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        init(view)
        getArgumentInfo()
        // (requireActivity() as BaseActivity).getStations(requireContext(), Constants.GetStations)
    }

    private fun init(view: View) {
        UAirship.shared().analytics.trackScreen(this.javaClass.simpleName)
        likeImg = view.findViewById(R.id.likeImg)
        profileImg = view.findViewById(R.id.profileImg)
        bluetoothImg = view.findViewById(R.id.bluetoothImg)
        layoutOneStation = view.findViewById(R.id.layoutOneStation)
        layoutTwoStation = view.findViewById(R.id.layoutTwoStation)
        layoutThreeStation = view.findViewById(R.id.layoutThreeStation)
        layoutFourStation = view.findViewById(R.id.layoutFourStation)
        layoutFiveStation = view.findViewById(R.id.layoutFiveStation)
        layoutSixStation = view.findViewById(R.id.layoutSixStation)
        headerIconLayout = view.findViewById(R.id.headerIconLayout)
        qtyOneStationProgress = view.findViewById(R.id.qtyOneStationProgress)
        qtyTwoStationProgress = view.findViewById(R.id.qtyTwoStationProgress)
        qtyThreeStationProgress = view.findViewById(R.id.qtyThreeStationProgress)
        qtyFourStationProgress = view.findViewById(R.id.qtyFourStationProgress)
        qtyFiveStationProgress = view.findViewById(R.id.qtyFiveStationProgress)
        qtySixStationProgress = view.findViewById(R.id.qtySixStationProgress)
        qtyOneStation = view.findViewById(R.id.qtyOneStation)
        qtyTwoStation = view.findViewById(R.id.qtyTwoStation)
        qtyThreeStation = view.findViewById(R.id.qtyThreeStation)
        qtyFourStation = view.findViewById(R.id.qtyFourStation)
        qtyFiveStation = view.findViewById(R.id.qtyFiveStation)
        qtySixStation = view.findViewById(R.id.qtySixStation)
        nameOneStation = view.findViewById(R.id.nameOneStation)
        nameTwoStation = view.findViewById(R.id.nameTwoStation)
        nameThreeStation = view.findViewById(R.id.nameThreeStation)
        nameFourStation = view.findViewById(R.id.nameFourStation)
        nameFiveStation = view.findViewById(R.id.nameFiveStation)
        nameSixStation = view.findViewById(R.id.nameSixStation)
//        stationInfoIv = view.findViewById(R.id.ivInfo)
        ivBack = view.findViewById(R.id.ivBack)
        ivInfo = view.findViewById(R.id.ivInfo)
        stationBgView = view.findViewById(R.id.stationBgView)
        stationMainLayout = view.findViewById(R.id.stationMainLayout)
        topLayout = view.findViewById(R.id.topLayout)
        ll_start_hosting = view.findViewById(R.id.ll_start_hosting)
        btnStartHosting = view.findViewById(R.id.btnStartHosting)

        likeImg.setOnClickListener {
            val intent = Intent(requireActivity(), MyFavoritesActivity::class.java)
            (requireContext() as BaseActivity).startActivityForResult(
                intent,
                Constants.MoreOptionRequestCode
            )
            if (isFromPartyModeMixlistDetails) {
                requireActivity().finish()
            }
        }
        bluetoothImg.setOnClickListener {
            (activity as StationActivity).clickOnBluetooth()
        }

        ivInfo.setOnClickListener {
            Config.showCustomDialogForScreenInfo(ivInfo, requireContext(), 2)
        }

        if (activity is HomeActivity) {
            stationMainLayout.setBackgroundColor(resources.getColor(R.color.transparant))
            topLayout.setBackgroundColor(resources.getColor(R.color.transparant))
            stationBgView.visibility = View.GONE
            headerIconLayout.visibility = View.GONE
        } else {
            headerIconLayout.visibility = View.VISIBLE
        }

        /*profileImg.setOnClickListener {
            if (activity is HomeActivity) {
                (activity as HomeActivity).callDrawerMethod()
            }
        }*/
    }

    private fun addIngredientsToStations() {
        layoutOneStation.setOnClickListener {

            if (checkPerishableIngredientsInStationsDialog(requireContext())) {
                return@setOnClickListener
            }

            val currentTimeMillis = Config.getCurrentTimeMillis()
            if (currentTimeMillis > getPrefLong(Constants.setSevenDaysAfterTime)
                && getPrefLong(Constants.setOneDayAfterDate) < currentTimeMillis
            ) {
                OverPouringWarningFor360StationsDialog(requireContext(), 1, this)
            } else {
                setIntent(1)
            }
        }
        layoutTwoStation.setOnClickListener {

            if (checkPerishableIngredientsInStationsDialog(requireContext())) {
                return@setOnClickListener
            }

            val currentTimeMillis = Config.getCurrentTimeMillis()
            if (currentTimeMillis > getPrefLong(Constants.setSevenDaysAfterTime)
                && getPrefLong(Constants.setOneDayAfterDate) < currentTimeMillis
            ) {
                OverPouringWarningFor360StationsDialog(requireContext(), 2, this)
            } else {
                setIntent(2)
            }
        }
        layoutThreeStation.setOnClickListener {

            if (checkPerishableIngredientsInStationsDialog(requireContext())) {
                return@setOnClickListener
            }

            val currentTimeMillis = Config.getCurrentTimeMillis()
            if (currentTimeMillis > getPrefLong(Constants.setSevenDaysAfterTime)
                && getPrefLong(Constants.setOneDayAfterDate) < currentTimeMillis
            ) {
                OverPouringWarningFor360StationsDialog(requireContext(), 3, this)
            } else {
                setIntent(3)
            }
        }
        layoutFourStation.setOnClickListener {
            if (checkPerishableIngredientsInStationsDialog(requireContext())) {
                return@setOnClickListener
            }
            val currentTimeMillis = Config.getCurrentTimeMillis()
            if (currentTimeMillis > getPrefLong(Constants.setSevenDaysAfterTime)
                && getPrefLong(Constants.setOneDayAfterDate) < currentTimeMillis
            ) {
                OverPouringWarningFor360StationsDialog(requireContext(), 4, this)
            } else {
                setIntent(4)
            }
        }
        layoutFiveStation.setOnClickListener {
            if (checkPerishableIngredientsInStationsDialog(requireContext())) {
                return@setOnClickListener
            }
            val currentTimeMillis = Config.getCurrentTimeMillis()
            if (currentTimeMillis > getPrefLong(Constants.setSevenDaysAfterTime)
                && getPrefLong(Constants.setOneDayAfterDate) < currentTimeMillis
            ) {
                OverPouringWarningFor360StationsDialog(requireContext(), 5, this)
            } else {
                setIntent(5)
            }
        }
        layoutSixStation.setOnClickListener {
            if (checkPerishableIngredientsInStationsDialog(requireContext())) {
                return@setOnClickListener
            }
            val currentTimeMillis = Config.getCurrentTimeMillis()
            if (currentTimeMillis > getPrefLong(Constants.setSevenDaysAfterTime) &&
                getPrefLong(Constants.setOneDayAfterDate) < currentTimeMillis
            ) {
                OverPouringWarningFor360StationsDialog(requireContext(), 6, this)
            } else {
                setIntent(6)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (!isFromPartyModeMixlistDetails) {
            updateStations()
        }
    }

    private fun getArgumentInfo() {
        val arg = arguments
        if (arg != null) {
            if (arg.containsKey(Constants.isFromStationActivity)) {
                val isFromStationActivity = arg.getBoolean(Constants.isFromStationActivity, false)
                if (isFromStationActivity) {
                    ivBack.visibility = View.VISIBLE
                }
                ivBack.setOnClickListener {
                    (activity as StationActivity).finish()
                }
                setBluetoothIcon()

                (activity as BaseActivity).getStationsWithDeviceName(
                    requireContext(),
                    Constants.GetStations
                )
            }
            if (arg.containsKey(Constants.isFromPartyModeMixlistDetails)) {
                isFromPartyModeMixlistDetails =
                    arg.getBoolean(Constants.isFromPartyModeMixlistDetails, false)
                if (isFromPartyModeMixlistDetails) {
                    ll_start_hosting.visibility = View.VISIBLE
                    openWarningDialog = OpenWarningDialog(
                        requireContext(),
                        getString(R.string.str_fill_stations_ingredients),
                        "Continue"
                    )
                    openWarningDialog?.showDialog()

                    for (i in (activity as StationActivity).ingredientsList.indices) {
                        addFakeStationDataForPartyMode(i)
                    }
                    var currentTimeMillis: Long? = null
                    btnStartHosting.setOnClickListener {
                        ivBack.isEnabled = false
                        if (currentTimeMillis != null) {
                            if (currentTimeMillis!! + 5000 > System.currentTimeMillis()) {
                                (requireContext() as BaseActivity).showToast(context?.getString(R.string.str_screen_is_loading))
                                return@setOnClickListener
                            }
                        }
                        currentTimeMillis = System.currentTimeMillis()
                        val stationsList =
                            AppDatabase.getDatabase(requireContext())?.stationDao()?.all
                        /*if (!stationsList.isNullOrEmpty()) {
                            for (i in (activity as StationActivity).ingredientsList.indices) {
                                val ingredient = (activity as StationActivity).ingredientsList[i]
                                val parent = Config.getParentIngredient(requireContext(), ingredient)
                                if (parent != null) {
                                    for (station in stationsList) {
                                        if (station.ingredient == parent.id) {
                                            station.quentity = ingredient.baseQuantValue
                                            (activity as BaseActivity).updateStations(requireContext(), station, Constants.PutStations)
                                        } else {
                                            val stationModel = StationModel()
                                            stationModel.station_name = (i + 1).toString()
                                            val deviceName360 = Config.getPrefString(Constants.deviceName360)
                                            if (!deviceName360.isNullOrEmpty()) {
                                                stationModel.device_name = deviceName360
                                            }
                                            stationModel.ingredient = parent.id
                                            stationModel.quentity = ingredient.baseQuantValue
                                            val getCategoryId =
                                                AppDatabase.getDatabase(requireContext())!!.buParentIngredientDao()
                                                    .getCategoryId(parent.id)
                                            if (getCategoryId == 2) {
                                                stationModel.type = "1"
                                            } else {
                                                stationModel.type = "0"
                                            }
                                            (activity as BaseActivity).addStations(requireContext(), stationModel, Constants.PostStations)
                                        }
                                    }

                                    *//*
                                    (activity as BaseActivity).deleteStations(
                                        requireContext(),
                                        station.id,
                                        Constants.DeleteStations
                                    )
                                    *//*
                                }
                            }

                        } else {
                            if ((activity as StationActivity).ingredientsList.isNotEmpty() ) {
                                for (index in 0 until (activity as StationActivity).ingredientsList.size) {
                                    val station = Config.getStationDataForPartyMode(
                                        requireContext(),
                                        index,
                                        (activity as StationActivity).ingredientsList[index]
                                    )
                                    (activity as BaseActivity).addStations(
                                        requireContext(),
                                        station,
                                        PostStations
                                    )
                                }
                            }
                        }*/
                        if (!stationsList.isNullOrEmpty()) {
                            for (station in stationsList) {
                                (activity as BaseActivity).deleteStations(
                                    requireContext(),
                                    station.id,
                                    Constants.DeleteStations
                                )
                            }
                        }
                        AppDatabase.getDatabase(requireContext())?.stationDao()?.deleteAll()
                        if ((activity as StationActivity).ingredientsList.isNotEmpty()) {
                            for (index in 0 until (activity as StationActivity).ingredientsList.size) {
                                val station = Config.getStationDataForPartyMode(
                                    requireContext(),
                                    index,
                                    (activity as StationActivity).ingredientsList[index]
                                )
                                (activity as BaseActivity).addStations(
                                    requireContext(),
                                    station,
                                    PostStations
                                )
                            }
                        }

                        /*Handler(Looper.getMainLooper()).postDelayed({
                            Config.startNewActivity(
                                requireContext(),
                                PartyModeReadyToPour::class.java,
                                null
                            )*/
                        Handler(Looper.getMainLooper()).postDelayed({
                            isDeviceConnectRedirection = "0"
                            isScreenRedirection = "1"
                            Config.startNewActivity(
                                requireContext(),
                                HomeActivity::class.java,
                                null
                            )
                            (activity as StationActivity).finish()
                            /*(activity as StationActivity).startActivityForResult(
                                intent,
                                Constants.RESULT_CLOSE_ALL,
                                null
                            )*/
                        }, 5000)
                    }
                }
            }
        }
        if (!isFromPartyModeMixlistDetails) {
            addIngredientsToStations()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        openWarningDialog?.hideDialog()
    }

    private fun addFakeStationDataForPartyMode(index: Int) {
        val stationModel =
            Config.getStationDataForPartyMode(
                requireContext(),
                index,
                (activity as StationActivity).ingredientsList[index]
            )
        when (index) {
            0 -> {
                Config.fakeFillStationData(
                    requireContext(),
                    nameOneStation,
                    qtyOneStation,
                    qtyOneStationProgress,
                    stationModel
                )
            }

            1 -> {
                Config.fakeFillStationData(
                    requireContext(),
                    nameTwoStation,
                    qtyTwoStation,
                    qtyTwoStationProgress,
                    stationModel
                )
            }

            2 -> {
                Config.fakeFillStationData(
                    requireContext(),
                    nameThreeStation,
                    qtyThreeStation,
                    qtyThreeStationProgress,
                    stationModel
                )
            }

            3 -> {
                Config.fakeFillStationData(
                    requireContext(),
                    nameFourStation,
                    qtyFourStation,
                    qtyFourStationProgress,
                    stationModel
                )
            }

            4 -> {
                Config.fakeFillStationData(
                    requireContext(),
                    nameFiveStation,
                    qtyFiveStation,
                    qtyFiveStationProgress,
                    stationModel
                )
            }

            5 -> {
                Config.fakeFillStationData(
                    requireContext(),
                    nameSixStation,
                    qtySixStation,
                    qtySixStationProgress,
                    stationModel
                )
            }
        }
    }

    private fun updateStations() {
        if (!isFromUpdateOrInsert) {
            stationIngredientsList.clear()
            /*stationIngredientsList = AppDatabase.getDatabase(requireContext())
                ?.stationDao()!!.all as ArrayList<StationModel>*/
            val stationsList = AppDatabase.getDatabase(requireActivity())?.stationDao()?.all
            stationIngredientsList.addAll(stationsList!!)
            if (stationIngredientsList.isNotEmpty()) {
                for (station in stationIngredientsList) {
                    if (station.quentity <= 750) {
                        setStationData(station.station_name!!.toInt(), station)
                    }
                }
            }
        } else {
            isFromUpdateOrInsert = false
        }
    }

    fun setBluetoothIcon() {
        if (BluetoothService.mBindedService != null && BluetoothService.mBindedService!!.btConnect) {
            bluetoothImg.setImageDrawable(requireContext().resources.getDrawable(R.drawable.bluetooth_enable))
        } else {
            bluetoothImg.setImageDrawable(requireContext().resources.getDrawable(R.drawable.bluetooth_disable))
        }
    }

    var lastClickTime: Long = 0
    fun updateStationData() {
        if (!isFromPartyModeMixlistDetails) {
            val currentTime = System.currentTimeMillis()
            if (currentTime - lastClickTime >= 500) {
                lastClickTime = currentTime
                clearAllData()
                Handler().postDelayed(Runnable {
                    stationIngredientsList.clear()
                    context?.let { ctx ->
                        stationIngredientsList = AppDatabase.getDatabase(ctx)
                            ?.stationDao()!!.all as ArrayList<StationModel>
                    }

                    if (stationIngredientsList.isNotEmpty()) {
                        var resetdata = false
                        for (station in stationIngredientsList) {
                            if (station.quentity > 750) {
                                resetdata = true
                                break
                            }
                        }
                        if (resetdata) {
                            if (validatestatedata(stationIngredientsList, requireActivity())) {
                                Handler().postDelayed({
                                    stationIngredientsList.clear()
                                    stationIngredientsList =
                                        AppDatabase.getDatabase(requireContext())
                                            ?.stationDao()!!.all as ArrayList<StationModel>
                                    for (station in stationIngredientsList) {
                                        setStationData(station.station_name!!.toInt(), station)
                                    }
                                }, 1000)
                            }
                            //  onResume()
                        } else {
                            for (station in stationIngredientsList) {
                                setStationData(station.station_name!!.toInt(), station)
                            }
                        }
                    }
                }, 500)
            }
        }
    }

    private fun clearAllData() {
        qtyOneStationProgress.progress = 0
        qtyOneStation.text = "+"
        nameOneStation.text = ""
        qtyTwoStationProgress.progress = 0
        qtyTwoStation.text = "+"
        nameTwoStation.text = ""
        qtyThreeStationProgress.progress = 0
        qtyThreeStation.text = "+"
        nameThreeStation.text = ""
        qtyFourStationProgress.progress = 0
        qtyFourStation.text = "+"
        nameFourStation.text = ""
        qtyFiveStationProgress.progress = 0
        qtyFiveStation.text = "+"
        nameFiveStation.text = ""
        qtySixStationProgress.progress = 0
        qtySixStation.text = "+"
        nameSixStation.text = ""
    }

    private fun setIntent(position: Int) {
        isSelectedPosition = position
        isFromUpdateOrInsert = true
        val stationModel1 =
            AppDatabase.getDatabase(requireContext())?.stationDao()
                ?.getAll(isSelectedPosition.toString())

        if (stationModel1 != null && !isFromPartyModeMixlistDetails) {
            val liquorAndMixerItemModel: LiquorAndMixerItemModel
            if (stationModel1.type.equals("1")) {
                /*itemName = AppDatabase.getDatabase(requireContext())!!.mixersDao()!!.getName(stationModel1.ingredient)
                val ingredientId = AppDatabase.getDatabase(requireContext())!!.mixersDao()!!.getIngredientIdByName(itemName)*/
                val itemName = AppDatabase.getDatabase(requireContext())?.buParentIngredientDao()
                    ?.getName(stationModel1.ingredient)
                val ingredientId =
                    AppDatabase.getDatabase(requireContext())?.buParentIngredientDao()
                        ?.getIngredientIdByName(itemName) ?: 0
                liquorAndMixerItemModel =
                    LiquorAndMixerItemModel(
                        itemName,
                        stationModel1.quentity,
                        ingredientId
                    )
            } else {
                /*itemName = AppDatabase.getDatabase(requireContext())!!.ingredientsDao()!!.getName(stationModel1.ingredient)
                val ingredientId = AppDatabase.getDatabase(requireContext())!!.ingredientsDao()!!.getIngredientIdByName(itemName)*/
                val itemName = AppDatabase.getDatabase(requireContext())?.buParentIngredientDao()
                    ?.getName(stationModel1.ingredient)
                val ingredientId =
                    AppDatabase.getDatabase(requireContext())?.buParentIngredientDao()
                        ?.getIngredientIdByName(itemName) ?: 0
                liquorAndMixerItemModel =
                    LiquorAndMixerItemModel(
                        itemName,
                        stationModel1.quentity,
                        ingredientId
                    )
            }
            val intent = Intent(requireActivity(), SelectQuantityActivity::class.java)
            intent.putExtra("item", liquorAndMixerItemModel)
            intent.putExtra("isFromStation", true)
            intent.putExtra("isSelectedPosition", isSelectedPosition)
            if (activity is HomeActivity) {
                (activity as HomeActivity).startActivityForResult(intent, 111)
            } else {
                (activity as StationActivity).startActivityForResult(intent, 111)
            }

        } else {
            val intent = Intent(requireActivity(), AddStationIngredientsActivity::class.java)
            intent.putExtra("isSelectedPosition", isSelectedPosition)
            if (activity is HomeActivity) {
                (activity as HomeActivity).startActivityForResult(intent, 111)
            } else {
                (activity as StationActivity).startActivityForResult(intent, 111)
            }
        }
    }

    fun cleanStation(isSelectedPosition: Int) {
        val stationModel1 =
            AppDatabase.getDatabase(requireContext())!!.stationDao()
                .getAll(isSelectedPosition.toString())
        AppDatabase.getDatabase(requireContext())?.stationDao()!!.delete(stationModel1)
        stationIngredientsList.removeAll { it.ingredient == stationModel1.ingredient }
        (requireActivity() as BaseActivity).deleteStations(
            requireContext(),
            stationModel1.id,
            Constants.DeleteStations
        )
        when (isSelectedPosition) {
            1 -> {
                qtyOneStationProgress.progress = 0
                qtyOneStation.text = "+"
                nameOneStation.text = ""
            }

            2 -> {
                qtyTwoStationProgress.progress = 0
                qtyTwoStation.text = "+"
                nameTwoStation.text = ""
            }

            3 -> {
                qtyThreeStationProgress.progress = 0
                qtyThreeStation.text = "+"
                nameThreeStation.text = ""
            }

            4 -> {
                qtyFourStationProgress.progress = 0
                qtyFourStation.text = "+"
                nameFourStation.text = ""
            }

            5 -> {
                qtyFiveStationProgress.progress = 0
                qtyFiveStation.text = "+"
                nameFiveStation.text = ""
            }

            6 -> {
                qtySixStationProgress.progress = 0
                qtySixStation.text = "+"
                nameSixStation.text = ""
            }
        }
    }


    private fun setStationData(isSelectedPosition: Int, itemModel: StationModel) {
        if (BluetoothService.mBindedService != null
            && BluetoothService.mBindedService!!.btConnect
            && BarsysApplication.whichDeviceSelect == Constants.IS_BARSYS_360
        ) {
            when (isSelectedPosition) {
                1 -> {
                    qtyOneStationProgress.progress = (itemModel.quentity.toInt() / 7)
                    setQtyNameOfStation(
                        itemModel,
                        qtyOneStation,
                        nameOneStation,
                        qtyOneStationProgress
                    )
                }

                2 -> {
                    qtyTwoStationProgress.progress = (itemModel.quentity.toInt() / 7)
                    setQtyNameOfStation(
                        itemModel,
                        qtyTwoStation,
                        nameTwoStation,
                        qtyTwoStationProgress
                    )
                }

                3 -> {
                    qtyThreeStationProgress.progress = (itemModel.quentity.toInt() / 7)
                    setQtyNameOfStation(
                        itemModel,
                        qtyThreeStation,
                        nameThreeStation,
                        qtyThreeStationProgress
                    )
                }

                4 -> {
                    qtyFourStationProgress.progress = (itemModel.quentity.toInt() / 7)
                    setQtyNameOfStation(
                        itemModel,
                        qtyFourStation,
                        nameFourStation,
                        qtyFourStationProgress
                    )
                }

                5 -> {
                    qtyFiveStationProgress.progress = (itemModel.quentity.toInt() / 7)
                    setQtyNameOfStation(
                        itemModel,
                        qtyFiveStation,
                        nameFiveStation,
                        qtyFiveStationProgress
                    )
                }

                6 -> {
                    qtySixStationProgress.progress = (itemModel.quentity.toInt() / 7)
                    setQtyNameOfStation(
                        itemModel,
                        qtySixStation,
                        nameSixStation,
                        qtySixStationProgress
                    )
                }
            }
        }
        /*if (isSelectedPosition == 1) {
                qtyOneStationProgress.progress = (itemModel.quentity.toInt() / 10)
                setQtyNameOfStation(itemModel, qtyOneStation, nameOneStation)
            } else if (isSelectedPosition == 2) {
                qtyTwoStationProgress.progress = (itemModel.quentity.toInt() / 10)
                setQtyNameOfStation(itemModel, qtyTwoStation, nameTwoStation)
            } else if (isSelectedPosition == 3) {
                qtyThreeStationProgress.progress = (itemModel.quentity.toInt() / 10)
                setQtyNameOfStation(itemModel, qtyThreeStation, nameThreeStation)
            } else if (isSelectedPosition == 4) {
                qtyFourStationProgress.progress = (itemModel.quentity.toInt() / 10)
                setQtyNameOfStation(itemModel, qtyFourStation, nameFourStation)
            } else if (isSelectedPosition == 5) {
                qtyFiveStationProgress.progress = (itemModel.quentity.toInt() / 10)
                setQtyNameOfStation(itemModel, qtyFiveStation, nameFiveStation)
            } else if (isSelectedPosition == 6) {
                qtySixStationProgress.progress = (itemModel.quentity.toInt() / 10)
                setQtyNameOfStation(itemModel, qtySixStation, nameSixStation)
            }*/
    }

    private fun setQtyNameOfStation(
        itemModel: StationModel,
        qtyTextView: TextView,
        nameTextView: TextView,
        qtyStationProgress: CircularProgressBar
    ) {
        val isMlSelect = Config.getPrefBooleanDefTrue(Constants.isMlSelect)
        if (!isMlSelect) {
            val formattedQuantity = String.format("%.2f", Constants.ozConverter(itemModel.quentity))
            qtyTextView.text = "$formattedQuantity oz"
        } else {
            qtyTextView.text = round(itemModel.quentity).toInt().toString() + "ml"
        }
        val itemName = if (itemModel.type.equals("1")) {
            /*AppDatabase.getDatabase(requireContext())!!.mixersDao()!!.getName(itemModel.ingredient)*/
            AppDatabase.getDatabase(requireContext())?.buParentIngredientDao()
                ?.getName(itemModel.ingredient)
        } else {
            /*AppDatabase.getDatabase(requireContext())!!.ingredientsDao()!!.getName(itemModel.ingredient)*/
            AppDatabase.getDatabase(requireContext())?.buParentIngredientDao()
                ?.getName(itemModel.ingredient)
        }
        nameTextView.text = itemName ?: ""

        if (!itemModel.updated.isNullOrEmpty()) {
            val perishable = AppDatabase.getDatabase(requireContext())?.buParentIngredientDao()
                ?.getPerishableById(itemModel.ingredient)
            if (perishable != null) {
                itemModel.perishable = perishable
                val timeStamp = itemModel.updated
                val currentTimeMillis = Config.getCurrentMillisForUTC()
                val millisUpdated = Config.getMillisFromTimeStamp(timeStamp)
                if (!itemModel.perishable!!) {
                    Config.setCircularProgressBarProgressColour(
                        requireContext(),
                        qtyStationProgress,
                        R.color.progress_green
                    )
                }

                if (itemModel.perishable!!) {
                    if (millisUpdated > currentTimeMillis) {
                        Config.setCircularProgressBarProgressColour(
                            requireContext(),
                            qtyStationProgress,
                            R.color.progress_green
                        )
                    }
                    if (millisUpdated < currentTimeMillis) {
                        Config.setCircularProgressBarProgressColour(
                            requireContext(),
                            qtyStationProgress,
                            R.color.progress_red
                        )
                        nameTextView.setTextColor(resources.getColor(R.color.progress_red))
                    }
                } else {
                    nameTextView.setTextColor(resources.getColor(R.color.white))
                }
            }
        }
    }

    private fun validatestatedata(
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
                    PutStations
                )
            }
        }
        return true
    }

    override fun openStation(intentSet: Int) {
        setIntent(intentSet)
    }
}