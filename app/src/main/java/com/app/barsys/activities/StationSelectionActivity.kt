package com.app.barsys.activities

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import com.app.barsys.R
import com.app.barsys.application.BarsysApplication
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.database.AppDatabase
import com.app.barsys.database.BuParentIngredientsModel
import com.app.barsys.interfaces.ResponseInterface
import com.app.barsys.models.CuratedIngredientsBaseModel
import com.app.barsys.models.StationModel
import com.app.barsys.otamodule.app.ConnectionListener
import com.app.barsys.otamodule.app.ConnectionReceiver
import com.app.barsys.services.BluetoothService.Companion.mBindedService
import com.app.barsys.utils.Config
import com.app.barsys.utils.Config.Companion.setCircularProgressBarProgressColour
import com.app.barsys.utils.Constants
import com.example.circularprogressbar.CircularProgressBar
import com.google.gson.JsonElement
import kotlin.math.round

class StationSelectionActivity : BaseActivity(), ResponseInterface, ConnectionListener {
    private lateinit var backImg: ImageView
    private lateinit var titleTv: TextView
    private lateinit var subTitleTv: TextView
    private lateinit var startTv: TextView
    private lateinit var instructionTv: TextView
    private lateinit var nameOneStationIngredient: TextView
    private lateinit var nameTwoStationIngredient: TextView
    private lateinit var nameThreeStationIngredient: TextView
    private lateinit var nameFourStationIngredient: TextView
    private lateinit var nameFiveStationIngredient: TextView
    private lateinit var nameSixStationIngredient: TextView
    private lateinit var nameOneStation: TextView
    private lateinit var nameTwoStation: TextView
    private lateinit var nameThreeStation: TextView
    private lateinit var nameFourStation: TextView
    private lateinit var nameFiveStation: TextView
    private lateinit var nameSixStation: TextView
    private lateinit var layoutOneStation: LinearLayout
    private lateinit var layoutTwoStation: LinearLayout
    private lateinit var layoutThreeStation: LinearLayout
    private lateinit var layoutFourStation: LinearLayout
    private lateinit var layoutFiveStation: LinearLayout
    private lateinit var layoutSixStation: LinearLayout
    private lateinit var oneStationProgress: CircularProgressBar
    private lateinit var oneStationSelectionProgress: CircularProgressBar
    private lateinit var twoStationProgress: CircularProgressBar
    private lateinit var twoStationSelectionProgress: CircularProgressBar
    private lateinit var threeStationProgress: CircularProgressBar
    private lateinit var threeStationSelectionProgress: CircularProgressBar
    private lateinit var fourStationProgress: CircularProgressBar
    private lateinit var fourStationSelectionProgress: CircularProgressBar
    private lateinit var fiveStationProgress: CircularProgressBar
    private lateinit var fiveStationSelectionProgress: CircularProgressBar
    private lateinit var sixStationProgress: CircularProgressBar
    private lateinit var sixStationSelectionProgress: CircularProgressBar
    private lateinit var oneStationIv: ImageView
    private lateinit var twoStationIv: ImageView
    private lateinit var threeStationIv: ImageView
    private lateinit var fourStationIv: ImageView
    private lateinit var fiveStationIv: ImageView
    private lateinit var sixStationIv: ImageView
    private var isFromStationCleanUp = false
    private var isFromPerishableDialog = false
    private var whichStationSelected = 0
    private val stationsList = AppDatabase.getDatabase(this)?.stationDao()?.all
    private val ingredientsList by lazy { ArrayList<BuParentIngredientsModel>() }
    private val unMatchedIngredients by lazy { ArrayList<StationModel>() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_station_selection)
        ConnectionReceiver.bindListener(this)
        getIntentInfo()
        init()
    }

    override fun onResume() {
        super.onResume()
        (activity as BaseActivity).getStationsWithDeviceName(
            this,
            Constants.GetStations
        )
    }

    private fun getIntentInfo() {
        if (intent.extras != null) {
            if (intent?.extras!!.containsKey(Constants.bundleParams)) {
                val bundle = intent?.extras!!.getBundle(Constants.bundleParams)
                if (bundle != null) {
                    if (bundle.containsKey(Constants.isSerializableExtra)) {
                        val serializableData =
                            bundle.getParcelableArrayList<CuratedIngredientsBaseModel>(Constants.isSerializableExtra)
                        if (!serializableData.isNullOrEmpty()) {
                            val parentsList = Config.getParentIngredientsList(
                                this@StationSelectionActivity,
                                serializableData
                            )
                            ingredientsList.addAll(parentsList)
                            stationsList?.forEach { station ->
                                val stationIngredientName =
                                    AppDatabase.getDatabase(this@StationSelectionActivity)
                                        ?.buParentIngredientDao()
                                        ?.getName(station.ingredient)
                                val isMatched = stationIngredientName != null &&
                                        ingredientsList.any { it.name == stationIngredientName }
                                if (!isMatched) {
                                    unMatchedIngredients.add(station)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private fun init() {
        registerScreenName(javaClass.simpleName)

        backImg = findViewById(R.id.backImg)
        titleTv = findViewById(R.id.titleTv)
        subTitleTv = findViewById(R.id.subTitleTv)
        layoutOneStation = findViewById(R.id.layoutOneStation)
        layoutOneStation = findViewById(R.id.layoutOneStation)
        layoutTwoStation = findViewById(R.id.layoutTwoStation)
        layoutThreeStation = findViewById(R.id.layoutThreeStation)
        layoutFourStation = findViewById(R.id.layoutFourStation)
        layoutFiveStation = findViewById(R.id.layoutFiveStation)
        layoutSixStation = findViewById(R.id.layoutSixStation)
        oneStationProgress = findViewById(R.id.oneStationProgress)
        oneStationSelectionProgress = findViewById(R.id.oneStationSelectionProgress)
        twoStationProgress = findViewById(R.id.twoStationProgress)
        twoStationSelectionProgress = findViewById(R.id.twoStationSelectionProgress)
        threeStationProgress = findViewById(R.id.threeStationProgress)
        threeStationSelectionProgress = findViewById(R.id.threeStationSelectionProgress)
        fourStationProgress = findViewById(R.id.fourStationProgress)
        fourStationSelectionProgress = findViewById(R.id.fourStationSelectionProgress)
        fiveStationProgress = findViewById(R.id.fiveStationProgress)
        fiveStationSelectionProgress = findViewById(R.id.fiveStationSelectionProgress)
        sixStationProgress = findViewById(R.id.sixStationProgress)
        sixStationSelectionProgress = findViewById(R.id.sixStationSelectionProgress)
        oneStationIv = findViewById(R.id.oneStationIv)
        twoStationIv = findViewById(R.id.twoStationIv)
        threeStationIv = findViewById(R.id.threeStationIv)
        fourStationIv = findViewById(R.id.fourStationIv)
        fiveStationIv = findViewById(R.id.fiveStationIv)
        sixStationIv = findViewById(R.id.sixStationIv)
        startTv = findViewById(R.id.startTv)
        instructionTv = findViewById(R.id.instructionTv)
        nameOneStation = findViewById(R.id.nameOneStation)
        nameTwoStation = findViewById(R.id.nameTwoStation)
        nameThreeStation = findViewById(R.id.nameThreeStation)
        nameFourStation = findViewById(R.id.nameFourStation)
        nameFiveStation = findViewById(R.id.nameFiveStation)
        nameSixStation = findViewById(R.id.nameSixStation)
        nameOneStationIngredient = findViewById(R.id.nameOneStationIngredient)
        nameTwoStationIngredient = findViewById(R.id.nameTwoStationIngredient)
        nameThreeStationIngredient = findViewById(R.id.nameThreeStationIngredient)
        nameFourStationIngredient = findViewById(R.id.nameFourStationIngredient)
        nameFiveStationIngredient = findViewById(R.id.nameFiveStationIngredient)
        nameSixStationIngredient = findViewById(R.id.nameSixStationIngredient)
        whichStationSelected = 0

        isFromStationCleanUp = intent.getBooleanExtra("isFromStationCleanUp", false)
        isFromPerishableDialog = intent.getBooleanExtra(Constants.isFromPerishableDialog, false)

        if (!isFromStationCleanUp) {
            titleTv.text = "Station Flush"
            subTitleTv.text = "Please select the station you would like to flush"
            instructionTv.text =
                "Please make sure there no items placed on the glass tray before starting the flushing process"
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
                val stationsList = AppDatabase.getDatabase(this)?.stationDao()?.all
                if (mBindedService != null && mBindedService!!.btConnect) {
                    val stationModel =
                        stationsList!!.find { stationModel -> stationModel.station_name == whichStationSelected.toString() }
                    val intent = Intent(this, StationCleanAndFlushActivity::class.java)
                    if (stationModel != null && !isFromStationCleanUp) {
                        intent.putExtra("whichStationSelected", whichStationSelected)
                        isFromStationCleanUp = stationModel.quentity == 0.0
                        intent.putExtra("isFromStationCleanUp", isFromStationCleanUp)
                    } else {
                        intent.putExtra("whichStationSelected", whichStationSelected)
                        intent.putExtra("isFromStationCleanUp", true)
                    }
                    if (isFromPerishableDialog) {
                        intent.putExtra(Constants.isFromPerishableDialog, isFromPerishableDialog)
                    }
                    if (unMatchedIngredients.isNotEmpty()) {
                        intent.putExtra("unMatchedIngredientsList", unMatchedIngredients)
                    }
                    startActivity(intent)

                    if (HomeActivity.isFromPartyMode) {
                        val resultIntent = Intent()
                        resultIntent.putExtra("ABC", true)
                        setResult(Constants.RESULT_CLOSE_ALL, resultIntent)
                    }
                    finish()
                    /*Handler(Looper.getMainLooper()).postDelayed({ resetPreferences() }, 1000L)*/
                    /*Handler(Looper.getMainLooper()).postDelayed({ resetPreferences() }, 500L)*/
                } else {
                    showToast(resources.getString(R.string.str_device_not_connected))
                }
            } else {
                showToast(resources.getString(R.string.str_no_station_selected_please_select_a_station_first))
            }
        }
    }

    private fun setupStations() {
        if (stationsList!!.isNotEmpty()) {
            for (station in stationsList) {
                if (station.quentity <= 750) {
                    setStationData(station.station_name!!.toInt(), station)
                    setDefaultStationSelectionAndQuantity(
                        station.station_name!!.toInt(),
                        station.quentity,
                        station
                    )
                }
            }
        }
    }

    private fun setStationData(isSelectedPosition: Int, itemModel: StationModel) {
        if (mBindedService != null
            && mBindedService!!.btConnect
            && BarsysApplication.whichDeviceSelect == Constants.IS_BARSYS_360
        ) {
            when (isSelectedPosition) {
                1 -> {
                    if (itemModel.station_name == isSelectedPosition.toString()) {
                        setQtyNameOfStation(itemModel, nameOneStationIngredient)
                    }
                }

                2 -> {
                    if (itemModel.station_name == isSelectedPosition.toString()) {
                        setQtyNameOfStation(itemModel, nameTwoStationIngredient)
                    }
                }

                3 -> {
                    if (itemModel.station_name == isSelectedPosition.toString()) {
                        setQtyNameOfStation(itemModel, nameThreeStationIngredient)
                    }
                }

                4 -> {
                    if (itemModel.station_name == isSelectedPosition.toString()) {
                        setQtyNameOfStation(itemModel, nameFourStationIngredient)
                    }
                }

                5 -> {
                    if (itemModel.station_name == isSelectedPosition.toString()) {
                        setQtyNameOfStation(itemModel, nameFiveStationIngredient)
                    }
                }

                6 -> {
                    if (itemModel.station_name == isSelectedPosition.toString()) {
                        setQtyNameOfStation(itemModel, nameSixStationIngredient)
                    }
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
        nameTextView: TextView
    ) {

        var itemName = ""
        if (itemModel.type.equals("1")) {
//            itemName = AppDatabase.getDatabase(requireContext())!!.mixersDao()!!
//                .getName(itemModel.ingredient)
            itemName = AppDatabase.getDatabase(this)?.buParentIngredientDao()
                ?.getName(itemModel.ingredient) ?: ""
        } else {
//            itemName = AppDatabase.getDatabase(requireContext())!!.ingredientsDao()!!
//                .getName(itemModel.ingredient)
            itemName = AppDatabase.getDatabase(this)?.buParentIngredientDao()
                ?.getName(itemModel.ingredient) ?: ""
        }
        nameTextView.text = itemName

        if (!itemModel.updated.isNullOrEmpty()) {
            val perishable = AppDatabase.getDatabase(this)?.buParentIngredientDao()
                ?.getPerishableById(itemModel.ingredient)
            if (perishable != null) {
                itemModel.perishable = perishable
                val timeStamp = itemModel.updated
                val millisUpdated = Config.getMillisFromTimeStamp(timeStamp)
                val currentTimeMillis = Config.getCurrentMillisForUTC()

                if (itemModel.perishable!!) {
                    if (millisUpdated < currentTimeMillis) {
                        nameTextView.setTextColor(resources.getColor(R.color.progress_red))
                    }
                }
            }
        }
    }

    private fun resetPreferences() {
        whichStationSelected = 0
        isFromStationCleanUp = false
        oneStationSelectionProgress.progress = 0
        twoStationSelectionProgress.progress = 0
        threeStationSelectionProgress.progress = 0
        fourStationSelectionProgress.progress = 0
        fiveStationSelectionProgress.progress = 0
        sixStationSelectionProgress.progress = 0
    }

    private fun setStationSelection(position: Int) {
        resetPreferences()
        /*whichStationSelected = position
        oneStationProgress.progress = 0
        twoStationProgress.progress = 0
        threeStationProgress.progress = 0
        fourStationProgress.progress = 0
        fiveStationProgress.progress = 0
        sixStationProgress.progress = 0

        when (position) {
            1 -> {
                oneStationProgress.progress = 100
            }

            2 -> {
                twoStationProgress.progress = 100
            }

            3 -> {
                threeStationProgress.progress = 100
            }

            4 -> {
                fourStationProgress.progress = 100
            }

            5 -> {
                fiveStationProgress.progress = 100
            }

            6 -> {
                sixStationProgress.progress = 100
            }
        }*/

        val stationsList = AppDatabase.getDatabase(this)?.stationDao()?.all
        oneStationSelectionProgress.progress = 0
        twoStationSelectionProgress.progress = 0
        threeStationSelectionProgress.progress = 0
        fourStationSelectionProgress.progress = 0
        fiveStationSelectionProgress.progress = 0
        sixStationSelectionProgress.progress = 0
        nameOneStation.setTextColor(resources.getColor(R.color.white))
        nameTwoStation.setTextColor(resources.getColor(R.color.white))
        nameThreeStation.setTextColor(resources.getColor(R.color.white))
        nameFourStation.setTextColor(resources.getColor(R.color.white))
        nameFiveStation.setTextColor(resources.getColor(R.color.white))
        nameSixStation.setTextColor(resources.getColor(R.color.white))
        nameOneStationIngredient.setTextColor(resources.getColor(R.color.white))
        nameTwoStationIngredient.setTextColor(resources.getColor(R.color.white))
        nameThreeStationIngredient.setTextColor(resources.getColor(R.color.white))
        nameFourStationIngredient.setTextColor(resources.getColor(R.color.white))
        nameFiveStationIngredient.setTextColor(resources.getColor(R.color.white))
        nameSixStationIngredient.setTextColor(resources.getColor(R.color.white))

        when (position) {
            1 -> {
                if (oneStationSelectionProgress.visibility == View.VISIBLE) {
                    whichStationSelected = 0
                    oneStationSelectionProgress.visibility = View.GONE
                    oneStationProgress.visibility = View.VISIBLE
                    nameOneStation.setTextColor(resources.getColor(R.color.white))
                    nameOneStationIngredient.setTextColor(resources.getColor(R.color.white))
                } else {
                    nameOneStation.setTextColor(resources.getColor(R.color.like_color))
                    nameOneStationIngredient.setTextColor(resources.getColor(R.color.like_color))
                    nameOneStation
                    whichStationSelected = position
                    twoStationProgress.visibility = View.VISIBLE
                    twoStationSelectionProgress.visibility = View.GONE
                    threeStationProgress.visibility = View.VISIBLE
                    threeStationSelectionProgress.visibility = View.GONE
                    fourStationProgress.visibility = View.VISIBLE
                    fourStationSelectionProgress.visibility = View.GONE
                    fiveStationProgress.visibility = View.VISIBLE
                    fiveStationSelectionProgress.visibility = View.GONE
                    sixStationProgress.visibility = View.VISIBLE
                    sixStationSelectionProgress.visibility = View.GONE

                    oneStationProgress.visibility = View.GONE
                    oneStationSelectionProgress.visibility = View.VISIBLE

                    if (!stationsList.isNullOrEmpty()) {
                        for (stationItem in stationsList) {
                            if (stationItem.station_name == whichStationSelected.toString()) {
                                oneStationSelectionProgress.progress =
                                    stationItem.quentity.toInt() / 7
                                break
                            } else {
                                oneStationSelectionProgress.progress = 100
                            }
                        }
                    } else {
                        oneStationSelectionProgress.progress = 100
                    }
                }
            }

            2 -> {
                if (twoStationSelectionProgress.visibility == View.VISIBLE) {
                    whichStationSelected = 0
                    twoStationSelectionProgress.visibility = View.GONE
                    twoStationProgress.visibility = View.VISIBLE
                    nameTwoStation.setTextColor(resources.getColor(R.color.white))
                    nameTwoStationIngredient.setTextColor(resources.getColor(R.color.white))
                } else {
                    nameTwoStation.setTextColor(resources.getColor(R.color.like_color))
                    nameTwoStationIngredient.setTextColor(resources.getColor(R.color.like_color))
                    whichStationSelected = position
                    oneStationProgress.visibility = View.VISIBLE
                    oneStationSelectionProgress.visibility = View.GONE
                    threeStationProgress.visibility = View.VISIBLE
                    threeStationSelectionProgress.visibility = View.GONE
                    fourStationProgress.visibility = View.VISIBLE
                    fourStationSelectionProgress.visibility = View.GONE
                    fiveStationProgress.visibility = View.VISIBLE
                    fiveStationSelectionProgress.visibility = View.GONE
                    sixStationProgress.visibility = View.VISIBLE
                    sixStationSelectionProgress.visibility = View.GONE

                    twoStationProgress.visibility = View.GONE
                    twoStationSelectionProgress.visibility = View.VISIBLE
                    if (!stationsList.isNullOrEmpty()) {
                        for (stationItem in stationsList) {
                            if (stationItem.station_name == whichStationSelected.toString()) {
                                twoStationSelectionProgress.progress =
                                    stationItem.quentity.toInt() / 7
                                break
                            } else {
                                twoStationSelectionProgress.progress = 100
                            }
                        }
                    } else {
                        twoStationSelectionProgress.progress = 100
                    }
                }
            }

            3 -> {
                if (threeStationSelectionProgress.visibility == View.VISIBLE) {
                    whichStationSelected = 0
                    threeStationSelectionProgress.visibility = View.GONE
                    threeStationProgress.visibility = View.VISIBLE
                    nameThreeStation.setTextColor(resources.getColor(R.color.white))
                    nameThreeStationIngredient.setTextColor(resources.getColor(R.color.white))
                } else {
                    nameThreeStation.setTextColor(resources.getColor(R.color.like_color))
                    nameThreeStationIngredient.setTextColor(resources.getColor(R.color.like_color))
                    whichStationSelected = position
                    oneStationProgress.visibility = View.VISIBLE
                    oneStationSelectionProgress.visibility = View.GONE
                    twoStationProgress.visibility = View.VISIBLE
                    twoStationSelectionProgress.visibility = View.GONE
                    fourStationProgress.visibility = View.VISIBLE
                    fourStationSelectionProgress.visibility = View.GONE
                    fiveStationProgress.visibility = View.VISIBLE
                    fiveStationSelectionProgress.visibility = View.GONE
                    sixStationProgress.visibility = View.VISIBLE
                    sixStationSelectionProgress.visibility = View.GONE

                    threeStationProgress.visibility = View.GONE
                    threeStationSelectionProgress.visibility = View.VISIBLE
                    if (!stationsList.isNullOrEmpty()) {
                        for (stationItem in stationsList) {
                            if (stationItem.station_name == whichStationSelected.toString()) {
                                threeStationSelectionProgress.progress =
                                    stationItem.quentity.toInt() / 7
                                break
                            } else {
                                threeStationSelectionProgress.progress = 100
                            }
                        }
                    } else {
                        threeStationSelectionProgress.progress = 100
                    }
                }
            }

            4 -> {
                if (fourStationSelectionProgress.visibility == View.VISIBLE) {
                    whichStationSelected = 0
                    fourStationSelectionProgress.visibility = View.GONE
                    fourStationProgress.visibility = View.VISIBLE
                    nameFourStation.setTextColor(resources.getColor(R.color.white))
                    nameFourStationIngredient.setTextColor(resources.getColor(R.color.white))
                } else {
                    nameFourStation.setTextColor(resources.getColor(R.color.like_color))
                    nameFourStationIngredient.setTextColor(resources.getColor(R.color.like_color))
                    whichStationSelected = position
                    oneStationProgress.visibility = View.VISIBLE
                    oneStationSelectionProgress.visibility = View.GONE
                    twoStationProgress.visibility = View.VISIBLE
                    twoStationSelectionProgress.visibility = View.GONE
                    threeStationProgress.visibility = View.VISIBLE
                    threeStationSelectionProgress.visibility = View.GONE
                    fiveStationProgress.visibility = View.VISIBLE
                    fiveStationSelectionProgress.visibility = View.GONE
                    sixStationProgress.visibility = View.VISIBLE
                    sixStationSelectionProgress.visibility = View.GONE

                    fourStationProgress.visibility = View.GONE
                    fourStationSelectionProgress.visibility = View.VISIBLE
                    if (!stationsList.isNullOrEmpty()) {
                        for (stationItem in stationsList) {
                            if (stationItem.station_name == whichStationSelected.toString()) {
                                fourStationSelectionProgress.progress =
                                    stationItem.quentity.toInt() / 7
                                break
                            } else {
                                fourStationSelectionProgress.progress = 100
                            }
                        }
                    } else {
                        fourStationSelectionProgress.progress = 100
                    }
                }
            }

            5 -> {
                if (fiveStationSelectionProgress.visibility == View.VISIBLE) {
                    whichStationSelected = 0
                    fiveStationSelectionProgress.visibility = View.GONE
                    fiveStationProgress.visibility = View.VISIBLE
                    nameFiveStation.setTextColor(resources.getColor(R.color.white))
                    nameFiveStationIngredient.setTextColor(resources.getColor(R.color.white))
                } else {
                    nameFiveStation.setTextColor(resources.getColor(R.color.like_color))
                    nameFiveStationIngredient.setTextColor(resources.getColor(R.color.like_color))
                    whichStationSelected = position
                    oneStationProgress.visibility = View.VISIBLE
                    oneStationSelectionProgress.visibility = View.GONE
                    twoStationProgress.visibility = View.VISIBLE
                    twoStationSelectionProgress.visibility = View.GONE
                    threeStationProgress.visibility = View.VISIBLE
                    threeStationSelectionProgress.visibility = View.GONE
                    fourStationProgress.visibility = View.VISIBLE
                    fourStationSelectionProgress.visibility = View.GONE
                    sixStationProgress.visibility = View.VISIBLE
                    sixStationSelectionProgress.visibility = View.GONE

                    fiveStationProgress.visibility = View.GONE
                    fiveStationSelectionProgress.visibility = View.VISIBLE
                    if (!stationsList.isNullOrEmpty()) {
                        for (stationItem in stationsList) {
                            if (stationItem.station_name == whichStationSelected.toString()) {
                                fiveStationSelectionProgress.progress =
                                    stationItem.quentity.toInt() / 7
                                break
                            } else {
                                fiveStationSelectionProgress.progress = 100
                            }
                        }
                    } else {
                        fiveStationSelectionProgress.progress = 100
                    }
                }
            }

            6 -> {
                if (sixStationSelectionProgress.visibility == View.VISIBLE) {
                    whichStationSelected = 0
                    sixStationSelectionProgress.visibility = View.GONE
                    sixStationProgress.visibility = View.VISIBLE
                    nameSixStation.setTextColor(resources.getColor(R.color.white))
                    nameSixStationIngredient.setTextColor(resources.getColor(R.color.white))
                } else {
                    nameSixStation.setTextColor(resources.getColor(R.color.like_color))
                    nameSixStationIngredient.setTextColor(resources.getColor(R.color.like_color))
                    whichStationSelected = position
                    oneStationProgress.visibility = View.VISIBLE
                    oneStationSelectionProgress.visibility = View.GONE
                    twoStationProgress.visibility = View.VISIBLE
                    twoStationSelectionProgress.visibility = View.GONE
                    threeStationProgress.visibility = View.VISIBLE
                    threeStationSelectionProgress.visibility = View.GONE
                    fourStationProgress.visibility = View.VISIBLE
                    fourStationSelectionProgress.visibility = View.GONE
                    fiveStationProgress.visibility = View.VISIBLE
                    fiveStationSelectionProgress.visibility = View.GONE

                    sixStationProgress.visibility = View.GONE
                    sixStationSelectionProgress.visibility = View.VISIBLE
                    if (!stationsList.isNullOrEmpty()) {
                        for (stationItem in stationsList) {
                            if (stationItem.station_name == whichStationSelected.toString()) {
                                sixStationSelectionProgress.progress =
                                    stationItem.quentity.toInt() / 7
                                break
                            } else {
                                sixStationSelectionProgress.progress = 100
                            }
                        }
                    } else {
                        sixStationSelectionProgress.progress = 100
                    }
                }
            }
        }

    }

    private fun setDefaultStationSelectionAndQuantity(
        position: Int,
        qty: Double,
        stationModel: StationModel
    ) {
        /*whichStationSelected = position*/
        /*oneStationProgress.progress = 0
        twoStationProgress.progress = 0
        threeStationProgress.progress = 0
        fourStationProgress.progress = 0
        fiveStationProgress.progress = 0
        sixStationProgress.progress = 0*/

        when (position) {
            1 -> {
                oneStationProgress.progress = round(qty / 7.5).toInt()
                selectedStationData(stationModel, oneStationProgress, nameOneStationIngredient)
            }

            2 -> {
                twoStationProgress.progress = round(qty / 7.5).toInt()
                selectedStationData(stationModel, twoStationProgress, nameTwoStationIngredient)
            }

            3 -> {
                threeStationProgress.progress = round(qty / 7.5).toInt()
                selectedStationData(stationModel, threeStationProgress, nameThreeStationIngredient)
            }

            4 -> {
                fourStationProgress.progress = round(qty / 7.5).toInt()
                selectedStationData(stationModel, fourStationProgress, nameFourStationIngredient)
            }

            5 -> {
                fiveStationProgress.progress = round(qty / 7.5).toInt()
                selectedStationData(stationModel, fiveStationProgress, nameFiveStationIngredient)
            }

            6 -> {
                sixStationProgress.progress = round(qty / 7.5).toInt()
                selectedStationData(stationModel, sixStationProgress, nameSixStationIngredient)
            }
        }
    }

    private fun selectedStationData(
        itemModel: StationModel,
        progressBar: CircularProgressBar,
        nameTextView: TextView
    ) {
        if (!itemModel.updated.isNullOrEmpty()) {
            val perishable = AppDatabase.getDatabase(this)?.buParentIngredientDao()
                ?.getPerishableById(itemModel.ingredient)
            if (perishable != null) {
                itemModel.perishable = perishable
                val timeStamp = itemModel.updated
                val currentTimeMillis = Config.getCurrentMillisForUTC()
                val millisUpdated = Config.getMillisFromTimeStamp(timeStamp)

                if (!itemModel.perishable!!) {
                    setCircularProgressBarProgressColour(
                        this,
                        progressBar,
                        R.color.progress_green
                    )
                }

                if (itemModel.perishable!!) {
                    if (millisUpdated > currentTimeMillis) {
                        setCircularProgressBarProgressColour(
                            this,
                            progressBar,
                            R.color.progress_green
                        )
                    }
                    if (millisUpdated < currentTimeMillis) {
                        setCircularProgressBarProgressColour(
                            this,
                            progressBar,
                            R.color.progress_red
                        )
                        nameTextView.setTextColor(resources.getColor(R.color.progress_red))
                    }
                } else {
                    nameTextView.setTextColor(resources.getColor(R.color.white))
                }
            }
            if (unMatchedIngredients.isNotEmpty()) {
                val ingredientName = AppDatabase.getDatabase(this)?.buParentIngredientDao()
                    ?.getName(itemModel.ingredient)
                if (ingredientName != null) {
                    val unMatchedStationIngredient =
                        unMatchedIngredients.find { it.ingredient == itemModel.ingredient }
                    if (unMatchedStationIngredient != null) {
                        val unMatchedStationIngredientName =
                            AppDatabase.getDatabase(this)?.buParentIngredientDao()
                                ?.getName(unMatchedStationIngredient.ingredient)
                        if (ingredientName == unMatchedStationIngredientName) {
                            setCircularProgressBarProgressColour(
                                this,
                                progressBar,
                                R.color.progress_red
                            )
                            nameTextView.setTextColor(resources.getColor(R.color.progress_red))
                        }
                    }
                }
            }
        }
    }

    override fun success(jsonElement: JsonElement?, tag: String?) {
        if (tag.equals(Constants.GetStations, ignoreCase = true)) {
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
                }
            } else {
                AppDatabase.getDatabase(this)?.stationDao()!!.deleteAll()
            }
            setupStations()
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
                    Constants.PutStations
                )
            }
        }
        return true
    }

    override fun onConnectionChanged(state: Boolean) {
        if (!state) {
            BarsysApplication.whichDeviceSelect = -1
            Config.bluetoothOff(this, HomeActivity::class.java)
        }
    }
}


/*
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
}*/