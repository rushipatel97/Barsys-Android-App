package com.app.barsys.activities

import android.app.Activity
import android.content.DialogInterface
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.ContextCompat
import com.app.barsys.R
import com.app.barsys.application.BarsysApplication
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.database.AppDatabase
import com.app.barsys.interfaces.ResponseInterface
import com.app.barsys.models.StationModel
import com.app.barsys.otamodule.app.ConnectionListener
import com.app.barsys.otamodule.app.ProgressListener
import com.app.barsys.services.BluetoothService
import com.app.barsys.utils.Config
import com.app.barsys.utils.Config.Companion.getWhichDeviceSelectFromStationId
import com.app.barsys.utils.Config.Companion.getWhichDeviceSelectFromStationName
import com.app.barsys.utils.Constants
import com.google.gson.JsonElement
import com.urbanairship.analytics.CustomEvent

class StationCleanAndFlushActivity : BaseActivity(), ProgressListener, ConnectionListener,
    ResponseInterface {
    private var isFromStationCleanUp = false
    private var whichStationSelected = 0
    private lateinit var stationProcessTv: TextView
    private lateinit var stationNameTv: TextView
    private lateinit var itemNameTv: TextView
    private lateinit var instructionTv: TextView
    private lateinit var infoTv: TextView
    private lateinit var buttonOneTv: TextView
    private lateinit var buttonTwoTv: TextView
    private lateinit var noTv: TextView
    private lateinit var yesTv: TextView
    private lateinit var yesNoLayout: LinearLayout
    private lateinit var continueTv: TextView
    private lateinit var instructTv: TextView
    private lateinit var timerTv: TextView
    private lateinit var startCraftingTv: TextView
    private lateinit var clCleanInstructions: ConstraintLayout
    private lateinit var clTimerLayout: ConstraintLayout
    private var isContinueFromCancel = false
    private var isPressWhichButton = -1 // 0 -> Pause, 1-> Stop
    private var isFromPerishableDialog = false
    private var isProcessCompletedScreen = false
    private var isTimeLayoutVisible = false
    private var perishableStationsList = ArrayList<String>()
    private val stationNames = arrayOf("A", "B", "C", "D", "E", "F")
    private var isFromContinueCleanUp = false
    private lateinit var unMatchedIngredients: ArrayList<StationModel>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_station_clean_and_flush)
        setOnResume()
        init()
    }

    private fun init() {
        registerScreenName(javaClass.simpleName)

        isFromStationCleanUp = intent.getBooleanExtra("isFromStationCleanUp", false)
        whichStationSelected = intent.getIntExtra("whichStationSelected", 0)
        unMatchedIngredients =
            intent.getSerializableExtra("unMatchedIngredientsList") as? ArrayList<StationModel>
                ?: arrayListOf()

        isFromPerishableDialog = intent.getBooleanExtra(Constants.isFromPerishableDialog, false)
        stationProcessTv = findViewById(R.id.stationProcessTv)
        stationNameTv = findViewById(R.id.stationNameTv)
        itemNameTv = findViewById(R.id.itemNameTv)
        instructionTv = findViewById(R.id.instructionTv)
        infoTv = findViewById(R.id.infoTv)
        buttonOneTv = findViewById(R.id.buttonOneTv)
        buttonTwoTv = findViewById(R.id.buttonTwoTv)
        yesNoLayout = findViewById(R.id.yesNoLayout)
        noTv = findViewById(R.id.noTv)
        yesTv = findViewById(R.id.yesTv)
        continueTv = findViewById(R.id.continueTv)
        instructTv = findViewById(R.id.instructTv)
        clCleanInstructions = findViewById(R.id.clCleanInstructions)
        timerTv = findViewById(R.id.timerTv)
        clTimerLayout = findViewById(R.id.clTimerLayout)
        startCraftingTv = findViewById(R.id.startCraftingTv)

        if (isFromStationCleanUp) {
            stationProcessTv.text = "Station Cleaning"
        } else {
            stationProcessTv.text = "Station Flushing"
        }

        whichDeviceSelect()

        isContinueFromCancel = false

        buttonOneTv.setOnClickListener {
            if (BluetoothService.mBindedService != null && BluetoothService.mBindedService!!.btConnect) {
                // Pause Button Press
                BluetoothService.mBindedService!!.sendMessage("227,406,")
                isPressWhichButton = 0
            } else {
                showToast(resources.getString(R.string.str_device_not_connected))
            }
        }
        if (isFromStationCleanUp) {
            runOnUiThread { showPourCleaningSolutionScreen() }
        } else {
            if (BluetoothService.mBindedService != null && BluetoothService.mBindedService!!.btConnect) {
                BluetoothService.mBindedService!!.sendMessage("227," + whichStationSelected + ",")
                runOnUiThread { showPlaceGlassScreen() }
            } else {
                showToast(resources.getString(R.string.str_device_not_connected))
            }
        }

        buttonTwoTv.setOnClickListener {
            if (BluetoothService.mBindedService != null && BluetoothService.mBindedService!!.btConnect) {
                if (buttonTwoTv.text.toString().equals("Stop", true)) {
                    if (itemNameTv.text.toString().equals("Dispensing from station", true)) {
                        if (BluetoothService.mBindedService != null && BluetoothService.mBindedService!!.btConnect) {
                            BluetoothService.mBindedService!!.sendMessage("227,222,")
                            isPressWhichButton = 1
                        } else {
                            showToast(resources.getString(R.string.str_device_not_connected))
                        }
                    } else {
                        if (BluetoothService.mBindedService != null && BluetoothService.mBindedService!!.btConnect) {
                            BluetoothService.mBindedService!!.sendMessage("202")
                        } else {
                            showToast(resources.getString(R.string.str_device_not_connected))
                        }
                    }
                } else if (buttonTwoTv.text.toString().equals("Continue", true)) {
                    if (isTimeLayoutVisible) {
                        showPlaceGlassScreen()
                    } else if (isContinueFromCancel) {
                        val intent = Intent(this, StationSelectionActivity::class.java)
                        intent.putExtra("isFromStationCleanUp", isFromStationCleanUp)
                        startActivity(intent)
                        finish()
                    } else {
                        if (BluetoothService.mBindedService != null && BluetoothService.mBindedService!!.btConnect) {
                            BluetoothService.mBindedService!!.sendMessage("227," + whichStationSelected + ",")
                            runOnUiThread { showPlaceGlassScreen() }
                        } else {
                            showToast(resources.getString(R.string.str_device_not_connected))
                        }
                    }
                } /*else if (buttonTwoTv.text.toString().equals("Stop", true)) {
                    if (BluetoothService.mBindedService != null && BluetoothService.mBindedService!!.btConnect) {
                        BluetoothService.mBindedService!!.sendMessage("227,222,")
                        isPressWhichButton = 1
                    } else {
                        showToast(resources.getString(R.string.str_device_not_connected))
                    }
                }*/ else if (buttonTwoTv.text.toString().equals("Finish", true)) {
                    finish()
                }
            }
        }

        noTv.setOnClickListener {
            if (infoTv.text.toString() == getString(R.string.like_to_flush_and_clean_other_stations)) {
                yesNoLayout.visibility = View.GONE
                infoTv.visibility = View.GONE
                itemNameTv.text = getString(R.string.process_completed_thank_you)
                instructionTv.text = getString(R.string.process_completed_great_job)
                instructionTv.visibility = View.VISIBLE
                startCraftingTv.visibility = View.VISIBLE
            } else {
                val intent = Intent(this, StationSelectionActivity::class.java)
                intent.putExtra("isFromStationCleanUp", isFromStationCleanUp)
                startActivity(intent)
                finish()
            }
        }
        yesTv.setOnClickListener {
            if (perishableStationsList.isNotEmpty()) {
                stationProcessTv.text = "Station Flushing"
                isFromContinueCleanUp = false
                stationNameTv.text =
                    String.format("%s", perishableStationsList[perishableStationsList.lastIndex])
                whichStationSelected =
                    getWhichDeviceSelectFromStationName(stationNameTv.text.toString())!!
                if (BluetoothService.mBindedService != null && BluetoothService.mBindedService!!.btConnect) {
                    BluetoothService.mBindedService!!.sendMessage("227," + whichStationSelected + ",")
                    runOnUiThread { showPlaceGlassScreen() }
                } else {
                    showToast(resources.getString(R.string.str_device_not_connected))
                }
                perishableStationsList.clear()
            } else {
                if (perishableStationsList.isEmpty()) {
                    val intent = Intent(this, StationSelectionActivity::class.java)
                    intent.putExtra("isFromStationCleanUp", isFromStationCleanUp)
                    startActivity(intent)
                    finish()
                } else {
                    runOnUiThread { showPourCleaningSolutionScreen() }
                }
            }
        }
        continueTv.setOnClickListener {
            isFromContinueCleanUp = true
            runOnUiThread { showPourCleaningSolutionScreen() }
            continueTv.visibility = View.GONE
        }
        startCraftingTv.setOnClickListener {
            //work to be done here
            finish()
        }
    }

    private fun whichDeviceSelect(): String {
        if (whichStationSelected == 1) {
            stationNameTv.text = "Station A"
        } else if (whichStationSelected == 2) {
            stationNameTv.text = "Station B"
        } else if (whichStationSelected == 3) {
            stationNameTv.text = "Station C"
        } else if (whichStationSelected == 4) {
            stationNameTv.text = "Station D"
        } else if (whichStationSelected == 5) {
            stationNameTv.text = "Station E"
        } else if (whichStationSelected == 6) {
            stationNameTv.text = "Station F"
        }
        return stationNameTv.text.toString()
    }

    fun sendCommand(s: String) {
        if (s.equals("Bluetooth", ignoreCase = true)) {
            BluetoothService.mBindedService!!.sendMessage(BarsysApplication.message)
        } else if (s.equals("BluetoothDisconnect", ignoreCase = true)) {
            showBluetoothDisconnected()
        }
    }

    fun setReadData(message: String) {
        if (message.equals("217,405", ignoreCase = true) || message.equals(
                "217,402",
                ignoreCase = true
            )
        ) {
            // waiting for glass
            runOnUiThread { showPlaceGlassScreen() }
        } else if (message.equals("218,$whichStationSelected,405", ignoreCase = true)) {

            runOnUiThread { showDispensingScreen() }
        } else if (message.equals("202,401", ignoreCase = true)) {
            if (BluetoothService.mBindedService != null && BluetoothService.mBindedService!!.btConnect) {
                runOnUiThread { showProcessCancelScreen() }
            } else {
                runOnUiThread { showProcessCancelWithButtonScreen() }
            }
        } else if (message.equals("227,401", ignoreCase = true)) {
            isProcessCompletedScreen = true
            Handler(Looper.getMainLooper()).postDelayed({
                if (isFromStationCleanUp) {
                    Handler(Looper.getMainLooper()).postDelayed(
                        { runOnUiThread { showProcessCompletedScreen() } },
                        1000
                    )
                } else {
                    if (isFromContinueCleanUp) {
                        runOnUiThread { showProcessCompletedScreen() }
                    } else {
                        runOnUiThread { showProcessCompletedFlushScreen() }
                    }
                }
            }, 1500)
        } else if (message.equals("221,405", ignoreCase = true)) {
            runOnUiThread { showRemoveGlassScreen() }
        } else if (message.equals("219,405", ignoreCase = true)) {
            runOnUiThread { showPlaceGlassScreen() }
        } else if (message.equals("221,401", ignoreCase = true)) {
            if (isPressWhichButton == 0) {
                runOnUiThread { showPlaceGlassScreen() }
            } else if (isPressWhichButton == 1) {
                isProcessCompletedScreen = true
                if (isFromStationCleanUp) {
                    runOnUiThread { showProcessCompletedScreen() }
                } else {
                    if (isFromContinueCleanUp) {
                        runOnUiThread { showProcessCompletedScreen() }
                    } else {
                        runOnUiThread { showProcessCompletedFlushScreen() }
                    }
                }
            }

        } else if (message.equals("227,$whichStationSelected,401", ignoreCase = true)) {
            if (!isProcessCompletedScreen) {
                finish()
            }
            isProcessCompletedScreen = false
        }
    }

    private fun showPourCleaningSolutionScreen() {
        stationProcessTv.text = "Station Cleaning"
        stationProcessTv.setTextColor(ContextCompat.getColor(this, R.color.dark_yellow))
        itemNameTv.visibility = View.GONE
        instructionTv.visibility = View.GONE
        infoTv.visibility = View.GONE
        yesNoLayout.visibility = View.GONE
        buttonOneTv.visibility = View.INVISIBLE
        buttonTwoTv.visibility = View.VISIBLE
        clCleanInstructions.visibility = View.VISIBLE
        isTimeLayoutVisible = true
        instructTv.text =
            "Please fill " + stationNameTv.text.toString() + " with the cleaning solution before proceeding."

        /*itemNameTv.text = "Pour Cleaning Solution"
        instructionTv.text =
            "Please fill " + stationNameTv.text.toString() + " with the cleaning solution before proceeding."*/

        buttonTwoTv.text = "Continue"
        isContinueFromCancel = false
    }

    private fun showPlaceGlassScreen() {
        if (isTimeLayoutVisible) {
            clTimerLayout.visibility = View.VISIBLE
            stationNameTv.visibility = View.GONE
            buttonTwoTv.text = "Continue"
            Config.setCountDownTimer(timerTv, 30000)
            isTimeLayoutVisible = false
        } else {
            clTimerLayout.visibility = View.GONE
            stationNameTv.visibility = View.VISIBLE
            itemNameTv.visibility = View.VISIBLE
            instructionTv.visibility = View.VISIBLE
            buttonOneTv.visibility = View.INVISIBLE
            buttonTwoTv.visibility = View.VISIBLE
            /*itemNameTv.text = "Place Glass"*/
            itemNameTv.text = "Place Container"
            buttonTwoTv.text = "Stop"
        }
        clCleanInstructions.visibility = View.GONE
        infoTv.visibility = View.GONE
        yesNoLayout.visibility = View.GONE

        if (isFromStationCleanUp) {
            instructionTv.text =
                "Place an empty glass on the glass tray to begin the cleaning process."
        } else {
            /*instructionTv.text = "Place an empty glass on the glass tray to resume the flushing process."*/
            instructionTv.text = getString(R.string.glassOverflowInstruction)
        }
    }

    private fun showRemoveGlassScreen() {
        itemNameTv.visibility = View.VISIBLE
        instructionTv.visibility = View.VISIBLE
        infoTv.visibility = View.GONE
        yesNoLayout.visibility = View.GONE
        buttonOneTv.visibility = View.INVISIBLE
        if (BluetoothService.mBindedService != null && BluetoothService.mBindedService!!.btConnect) {
            buttonTwoTv.visibility = View.INVISIBLE
        } else {
            buttonTwoTv.visibility = View.VISIBLE
        }

        /*itemNameTv.text = "Remove Glass"*/
        itemNameTv.text = "Remove Container"
        instructionTv.text =
            "Remove the glass from glass tray to continue"
        buttonTwoTv.text = "Stop"
    }

    private fun showProcessCancelScreen() {
        itemNameTv.visibility = View.VISIBLE
        instructionTv.visibility = View.VISIBLE
        infoTv.visibility = View.GONE
        yesNoLayout.visibility = View.GONE
        buttonOneTv.visibility = View.INVISIBLE
        buttonTwoTv.visibility = View.INVISIBLE

        itemNameTv.text = "Process Cancelled"
        instructionTv.text = "Remove the glass from the glass tray to continue."
        if (isFromContinueCleanUp) {
            runOnUiThread { stationCleaningCancelledCustomEvent() }
        } else {
            runOnUiThread { stationFlushCancelledCustomEvent() }
        }
    }

    private fun showProcessCancelWithButtonScreen() {
        itemNameTv.visibility = View.VISIBLE
        instructionTv.visibility = View.VISIBLE
        infoTv.visibility = View.GONE
        yesNoLayout.visibility = View.GONE
        buttonOneTv.visibility = View.INVISIBLE
        buttonTwoTv.visibility = View.VISIBLE

        itemNameTv.text = "Process Cancelled"
        instructionTv.text =
            "Remove the glass from the glass tray to continue."
        buttonTwoTv.text = "Continue"
        isContinueFromCancel = true
    }

    private fun showDispensingScreen() {
        itemNameTv.visibility = View.VISIBLE
        instructionTv.visibility = View.GONE
        infoTv.visibility = View.VISIBLE
        yesNoLayout.visibility = View.GONE
        buttonOneTv.visibility = View.VISIBLE
        buttonTwoTv.visibility = View.VISIBLE

        itemNameTv.text = "Dispensing from station"
        /*infoTv.text = "*Pause the process for changing the glass"*/
        infoTv.text = getString(R.string.pauseInstruction)

        buttonOneTv.text = "Pause"
        /*buttonTwoTv.text = "Stop"*/
        buttonTwoTv.text = "Stop"
        if (isTimeLayoutVisible || isFromStationCleanUp) {
            Config.cleanActivity(
                this@StationCleanAndFlushActivity,
                getWhichDeviceSelectFromStationId(whichStationSelected)!!
            )
        } else {
            Config.flushActivity(
                this@StationCleanAndFlushActivity,
                getWhichDeviceSelectFromStationId(whichStationSelected)!!
            )
        }
    }

    private fun showProcessCompletedFlushScreen() {
        Config.updateStations(this, stationNameTv.text.toString())
        (activity as BaseActivity).getStationsWithDeviceName(
            this,
            Constants.GetStations
        )
        val station = AppDatabase.getDatabase(this)?.stationDao()?.all
        if (!station.isNullOrEmpty()) {
            val stationIngredients = station.map { it.ingredient }.toSet()
            unMatchedIngredients.removeAll { it.ingredient !in stationIngredients }
        }

        stationProcessTv.text = "Flushing Completed"
        stationProcessTv.setTextColor(ContextCompat.getColor(this, R.color.progress_green))
        itemNameTv.visibility = View.VISIBLE
        instructionTv.visibility = View.GONE
        infoTv.visibility = View.VISIBLE
        continueTv.visibility = View.VISIBLE
        buttonOneTv.visibility = View.GONE
        buttonTwoTv.visibility = View.GONE

        Config.flushActivity(
            this@StationCleanAndFlushActivity,
            getWhichDeviceSelectFromStationId(whichStationSelected)!!
        )

        monitorStationFlushCustomEvent()
        itemNameTv.text = "Process Completed"
        /*infoTv.text = "Would you like to continue to cleaning process ?"*/
        infoTv.text =
            String.format("${getString(R.string.continueToCleanProcess)} ${whichDeviceSelect()}")
    }

    private fun showProcessCompletedScreen() {
        Config.deleteStations(this, stationNameTv.text.toString())
        Handler(Looper.getMainLooper()).postDelayed({
            (activity as BaseActivity).getStationsWithDeviceName(
                this,
                Constants.GetStations
            )
        }, 1000)

        Handler(Looper.getMainLooper()).postDelayed({
            stationProcessTv.text = "Cleaning Completed"
            stationProcessTv.setTextColor(ContextCompat.getColor(this, R.color.progress_green))
            itemNameTv.visibility = View.VISIBLE
            instructionTv.visibility = View.GONE
            infoTv.visibility = View.GONE
            yesNoLayout.visibility = View.GONE
            buttonOneTv.visibility = View.GONE
            buttonTwoTv.visibility = View.VISIBLE

            itemNameTv.text = "Process Completed"
            monitorStationCleaningCustomEvent()
            if (!isFromStationCleanUp) {
                if (perishableStationsList.isNotEmpty() && perishableStationsList.size > 1 &&
                    perishableStationsList[perishableStationsList.lastIndex] == stationNameTv.text.toString()
                ) {
                    perishableStationsList.remove(stationNameTv.text.toString())
                }
                if (checkPerishableIngredientsInStationsDialog() &&
                    (perishableStationsList[perishableStationsList.lastIndex] != stationNameTv.text.toString())
                ) {
                    infoTv.visibility = View.VISIBLE
                    buttonTwoTv.visibility = View.GONE
                    yesNoLayout.visibility = View.VISIBLE
                    infoTv.text =
                        String.format("Press yes to proceed to Flush ${perishableStationsList[perishableStationsList.lastIndex]}")
                } else {
                    if (checkPerishableIngredientsInStationsDialog() || !checkPerishableIngredientsInStationsDialog()) {
                        infoTv.visibility = View.VISIBLE
                        buttonTwoTv.visibility = View.GONE
                        yesNoLayout.visibility = View.VISIBLE
                        if (checkPerishableIngredientsInStationsDialog()) {
                            infoTv.text =
                                String.format("Press yes to proceed to Flush ${perishableStationsList[perishableStationsList.lastIndex]}")
                        } else {
                            infoTv.text = getString(R.string.like_to_flush_and_clean_other_stations)
                        }
                    } else {
                        buttonTwoTv.text = "Finish"
                    }
                }
            } else {
                buttonTwoTv.text = "Finish"
            }
            Config.cleanActivity(
                this@StationCleanAndFlushActivity,
                getWhichDeviceSelectFromStationId(whichStationSelected)!!
            )
        }, 3000)
    }

    private fun checkPerishableIngredientsInStationsDialog(): Boolean {
        perishableStationsList.clear()
        val stationsList = AppDatabase.getDatabase(this)?.stationDao()?.all
        if (stationsList!!.isNotEmpty()) {
            var perishableIngredient = false
            var isUnMatchedElement = false
            for (stationItem in stationsList) {
                val perishable =
                    AppDatabase.getDatabase(this)?.buParentIngredientDao()
                        ?.getPerishableById(stationItem.ingredient)
                stationItem.perishable = perishable
                if (stationItem.perishable!!) {
                    val timeStamp = stationItem.updated
                    val millisUpdated = Config.getMillisFromTimeStamp(timeStamp)
                    val currentTimeMillis = Config.getCurrentMillisForUTC()

                    if (millisUpdated < currentTimeMillis) {
                        perishableIngredient = true
                        if (stationNames.contains(stationNames[stationItem.station_name!!.toInt() - 1])) {
                            perishableStationsList.add("Station ${stationNames[stationItem.station_name!!.toInt() - 1]}")
                            whichStationSelected = stationItem.station_name!!.toInt()
                        }
                    }
                    break
                }
            }
            if (perishableIngredient) {
                perishableIngredient = false
                return true
            }
            if (unMatchedIngredients.isNotEmpty()) {
                isUnMatchedElement = true
                for (item in unMatchedIngredients) {
                    if (stationNames.contains(stationNames[item.station_name!!.toInt() - 1])) {
                        perishableStationsList.add("Station ${stationNames[item.station_name!!.toInt() - 1]}")
                        whichStationSelected = item.station_name!!.toInt()
                    }
                    break
                }
            }
            if (isUnMatchedElement) {
                isUnMatchedElement = false
                return true
            }
        }
        return false
    }

    private fun showBluetoothDisconnected() {
        AlertDialog.Builder(this, R.style.Theme_AppCompat_Dialog_Alert)
            .setMessage("The Barsys360 is disconnected, please connect to the Barsys360 to further process.")
            .setCancelable(false)
            .setPositiveButton(
                android.R.string.ok
            ) { _: DialogInterface?, _: Int -> finish() }
            .setIcon(android.R.drawable.ic_dialog_alert)
            .show()
    }

    override fun onConnectionChanged(state: Boolean) {

    }

    override fun onProgress(progress: Int, text: String) {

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

    fun stationCleaningCancelledCustomEvent() {
        val userID = Config.getPrefInt(Constants.userId).toString()
        val builder = CustomEvent.newBuilder("360_cleaning_station_without_complition")
        builder.addProperty("User_id", userID)
        builder.addProperty("Device_id", connectedDeviceName)
        builder.addProperty("Station", stationNameTv.text.toString())
        builder.addProperty("Date", System.currentTimeMillis())
        val customEvent = builder.build()
        customEvent.track()
    }

    fun stationFlushCancelledCustomEvent() {
        val userID = Config.getPrefInt(Constants.userId).toString()
        val builder = CustomEvent.newBuilder("360_flush_station_without_complition")
        builder.addProperty("User_id", userID)
        builder.addProperty("Device_id", connectedDeviceName)
        builder.addProperty("Station", stationNameTv.text.toString())
        builder.addProperty("Date", System.currentTimeMillis())
        val customEvent = builder.build()
        customEvent.track()
    }

    fun monitorStationCleaningCustomEvent() {
        val userID = Config.getPrefInt(Constants.userId).toString()
        val builder = CustomEvent.newBuilder("360_cleaning_station")
        builder.addProperty("User_id", userID)
        builder.addProperty("Device_id", connectedDeviceName)
        builder.addProperty("Station", stationNameTv.text.toString())
        builder.addProperty("Date", System.currentTimeMillis())
        val customEvent = builder.build()
        customEvent.track()
    }

    fun monitorStationFlushCustomEvent() {
        val userID = Config.getPrefInt(Constants.userId).toString()
        val builder = CustomEvent.newBuilder("360_flush_station")
        builder.addProperty("User_id", userID)
        builder.addProperty("Device_id", connectedDeviceName)
        builder.addProperty("Station", stationNameTv.text.toString())
        builder.addProperty("Date", System.currentTimeMillis())
        val customEvent = builder.build()
        customEvent.track()
    }
}


/*
package com.app.barsys.activities

import android.content.DialogInterface
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import com.app.barsys.R
import com.app.barsys.application.BarsysApplication
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.otamodule.app.ConnectionListener
import com.app.barsys.otamodule.app.ProgressListener
import com.app.barsys.services.BluetoothService

class StationCleanAndFlushActivity : BaseActivity(), ProgressListener, ConnectionListener {
    private var isFromStationCleanUp = true
    private var whichStationSelected = 0
    private lateinit var stationProcessTv: TextView
    private lateinit var stationNameTv: TextView
    private lateinit var itemNameTv: TextView
    private lateinit var instructionTv: TextView
    private lateinit var infoTv: TextView
    private lateinit var buttonOneTv: TextView
    private lateinit var buttonTwoTv: TextView
    private lateinit var noTv: TextView
    private lateinit var yesTv: TextView
    private lateinit var yesNoLayout: LinearLayout
    private var isContinueFromCancel = false
    private var isPressWhichButton = -1 // 0 -> Pause, 1-> Stop
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_station_clean_and_flush)
        setOnResume()
        init()
    }

    private fun init() {
        isFromStationCleanUp = intent.getBooleanExtra("isFromStationCleanUp", true)
        whichStationSelected = intent.getIntExtra("whichStationSelected", 0)
        stationProcessTv = findViewById(R.id.stationProcessTv)
        stationNameTv = findViewById(R.id.stationNameTv)
        itemNameTv = findViewById(R.id.itemNameTv)
        instructionTv = findViewById(R.id.instructionTv)
        infoTv = findViewById(R.id.infoTv)
        buttonOneTv = findViewById(R.id.buttonOneTv)
        buttonTwoTv = findViewById(R.id.buttonTwoTv)
        yesNoLayout = findViewById(R.id.yesNoLayout)
        noTv = findViewById(R.id.noTv)
        yesTv = findViewById(R.id.yesTv)

        if (isFromStationCleanUp) {
            stationProcessTv.text = "Station Cleaning"
        } else {
            stationProcessTv.text = "Station Flushing"
        }

        if (whichStationSelected == 1) {
            stationNameTv.text = "Station A"
        } else if (whichStationSelected == 2) {
            stationNameTv.text = "Station B"
        } else if (whichStationSelected == 3) {
            stationNameTv.text = "Station C"
        } else if (whichStationSelected == 4) {
            stationNameTv.text = "Station D"
        } else if (whichStationSelected == 5) {
            stationNameTv.text = "Station E"
        } else if (whichStationSelected == 6) {
            stationNameTv.text = "Station F"
        }
        isContinueFromCancel = false

        buttonOneTv.setOnClickListener {
            if (BluetoothService.mBindedService != null && BluetoothService.mBindedService!!.btConnect) {
                // Pause Button Press
                BluetoothService.mBindedService!!.sendMessage("227,406,")
                isPressWhichButton = 0
            } else {
                showToast(resources.getString(R.string.str_device_not_connected))
            }

        }
        if (isFromStationCleanUp) {
            runOnUiThread { showPourCleaningSolutionScreen() }
        } else {
            if (BluetoothService.mBindedService != null && BluetoothService.mBindedService!!.btConnect) {
                BluetoothService.mBindedService!!.sendMessage("227," + whichStationSelected + ",")
                runOnUiThread { showPlaceGlassScreen() }

            } else {
                showToast(resources.getString(R.string.str_device_not_connected))
            }

        }

        buttonTwoTv.setOnClickListener {
            if (BluetoothService.mBindedService != null && BluetoothService.mBindedService!!.btConnect) {

                if (buttonTwoTv.text.toString().equals("Cancel", true)) {
                    if (BluetoothService.mBindedService != null && BluetoothService.mBindedService!!.btConnect) {
                        BluetoothService.mBindedService!!.sendMessage("202")
                    } else {
                        showToast(resources.getString(R.string.str_device_not_connected))
                    }

                } else if (buttonTwoTv.text.toString().equals("Continue", true)) {
                    if (isContinueFromCancel) {
                        val intent = Intent(this, StationSelectionActivity::class.java)
                        intent.putExtra("isFromStationCleanUp", isFromStationCleanUp)
                        startActivity(intent)
                        finish()
                    } else {
                        if (BluetoothService.mBindedService != null && BluetoothService.mBindedService!!.btConnect) {
                            BluetoothService.mBindedService!!.sendMessage("227," + whichStationSelected + ",")
                            runOnUiThread { showPlaceGlassScreen() }
                        } else {
                            showToast(resources.getString(R.string.str_device_not_connected))
                        }

                    }
                } else if (buttonTwoTv.text.toString().equals("Stop", true)) {
                    if (BluetoothService.mBindedService != null && BluetoothService.mBindedService!!.btConnect) {
                        BluetoothService.mBindedService!!.sendMessage("227,222,")
                        isPressWhichButton = 1
                    } else {
                        showToast(resources.getString(R.string.str_device_not_connected))
                    }

                } else if (buttonTwoTv.text.toString().equals("Finish", true)) {
                    finish()
                }

            }
        }

        noTv.setOnClickListener {
            val intent = Intent(this, StationSelectionActivity::class.java)
            intent.putExtra("isFromStationCleanUp", isFromStationCleanUp)
            startActivity(intent)
            finish()
        }
        yesTv.setOnClickListener {
            isFromStationCleanUp = true
            runOnUiThread { showPourCleaningSolutionScreen() }
        }


    }

    fun sendCommand(s: String) {
        if (s.equals("Bluetooth", ignoreCase = true)) {
            BluetoothService.mBindedService!!.sendMessage(BarsysApplication.message)
        } else if (s.equals("BluetoothDisconnect", ignoreCase = true)) {
            showBluetoothDisconnected()
        }
    }

    fun setReadData(message: String) {
        if (message.equals("217,405", ignoreCase = true) || message.equals(
                "217,402",
                ignoreCase = true
            )
        ) {
            // waiting for glass
            runOnUiThread { showPlaceGlassScreen() }
        } else if (message.equals("218,$whichStationSelected,405", ignoreCase = true)) {
            runOnUiThread { showDispensingScreen() }
        } else if (message.equals("202,401", ignoreCase = true)) {
            if (BluetoothService.mBindedService != null && BluetoothService.mBindedService!!.btConnect) {
                runOnUiThread { showProcessCancelScreen() }
            } else {
                runOnUiThread { showProcessCancelWithButtonScreen() }

            }
        } else if (message.equals("227,401", ignoreCase = true)) {
            Handler().postDelayed(Runnable {
                if (isFromStationCleanUp) {
                    runOnUiThread { showProcessCompletedScreen() }
                } else {
                    runOnUiThread { showProcessCompletedFlushScreen() }

                }
            }, 1500)
        } else if (message.equals("221,405", ignoreCase = true)) {
            runOnUiThread { showRemoveGlassScreen() }

        } else if (message.equals("219,405", ignoreCase = true)) {
            runOnUiThread { showPlaceGlassScreen() }
        } else if (message.equals("221,401", ignoreCase = true)) {
            if (isPressWhichButton == 0) {
                runOnUiThread { showPlaceGlassScreen() }
            } else if (isPressWhichButton == 1) {
                if (isFromStationCleanUp) {
                    runOnUiThread { showProcessCompletedScreen() }
                } else {
                    runOnUiThread { showProcessCompletedFlushScreen() }
                }
            }

        } else if (message.equals("227,$whichStationSelected,401", ignoreCase = true)) {
            finish()
        }
    }

    private fun showPourCleaningSolutionScreen() {
        itemNameTv.visibility = View.VISIBLE
        instructionTv.visibility = View.VISIBLE
        infoTv.visibility = View.GONE
        yesNoLayout.visibility = View.GONE
        buttonOneTv.visibility = View.INVISIBLE
        buttonTwoTv.visibility = View.VISIBLE

        itemNameTv.text = "Pour Cleaning Solution"
        instructionTv.text =
            "Please fill " + stationNameTv.text.toString() + " with the cleaning solution before proceeding."

        buttonTwoTv.text = "Continue"
        isContinueFromCancel = false
    }

    private fun showPlaceGlassScreen() {
        itemNameTv.visibility = View.VISIBLE
        instructionTv.visibility = View.VISIBLE
        infoTv.visibility = View.GONE
        yesNoLayout.visibility = View.GONE
        buttonOneTv.visibility = View.INVISIBLE
        buttonTwoTv.visibility = View.VISIBLE
        itemNameTv.text = "Place Glass"
        if (isFromStationCleanUp) {
            instructionTv.text =
                "Place an empty glass on the glass tray to begin the cleaning process."
        } else {
            instructionTv.text =
                "Place an empty glass on the glass tray to resume the flushing process."
        }
        buttonTwoTv.text = "Cancel"
    }

    private fun showRemoveGlassScreen() {
        itemNameTv.visibility = View.VISIBLE
        instructionTv.visibility = View.VISIBLE
        infoTv.visibility = View.GONE
        yesNoLayout.visibility = View.GONE
        buttonOneTv.visibility = View.INVISIBLE
        if (BluetoothService.mBindedService != null && BluetoothService.mBindedService!!.btConnect) {
            buttonTwoTv.visibility = View.INVISIBLE
        } else {
            buttonTwoTv.visibility = View.VISIBLE
        }

        itemNameTv.text = "Remove Glass"
        instructionTv.text =
            "Remove the glass from glass tray to continue"
        buttonTwoTv.text = "Cancel"
    }

    private fun showProcessCancelScreen() {
        itemNameTv.visibility = View.VISIBLE
        instructionTv.visibility = View.VISIBLE
        infoTv.visibility = View.GONE
        yesNoLayout.visibility = View.GONE
        buttonOneTv.visibility = View.INVISIBLE
        buttonTwoTv.visibility = View.INVISIBLE

        itemNameTv.text = "Process Cancelled"
        instructionTv.text = "Remove the glass from the glass tray to continue."
    }

    private fun showProcessCancelWithButtonScreen() {
        itemNameTv.visibility = View.VISIBLE
        instructionTv.visibility = View.VISIBLE
        infoTv.visibility = View.GONE
        yesNoLayout.visibility = View.GONE
        buttonOneTv.visibility = View.INVISIBLE
        buttonTwoTv.visibility = View.VISIBLE

        itemNameTv.text = "Process Cancelled"
        instructionTv.text =
            "Remove the glass from the glass tray to continue."
        buttonTwoTv.text = "Continue"
        isContinueFromCancel = true
    }

    private fun showDispensingScreen() {
        itemNameTv.visibility = View.VISIBLE
        instructionTv.visibility = View.GONE
        infoTv.visibility = View.VISIBLE
        yesNoLayout.visibility = View.GONE
        buttonOneTv.visibility = View.VISIBLE
        buttonTwoTv.visibility = View.VISIBLE

        itemNameTv.text = "Dispensing from station"
        infoTv.text =
            "*Pause the process for changing the glass"

        buttonOneTv.text = "Pause"
        buttonTwoTv.text = "Stop"
    }

    private fun showProcessCompletedFlushScreen() {
        itemNameTv.visibility = View.VISIBLE
        instructionTv.visibility = View.GONE
        infoTv.visibility = View.VISIBLE
        yesNoLayout.visibility = View.VISIBLE
        buttonOneTv.visibility = View.GONE
        buttonTwoTv.visibility = View.GONE

        itemNameTv.text = "Process Completed"
        infoTv.text =
            "Would you like to continue to cleaning process ?"

    }

    private fun showProcessCompletedScreen() {
        itemNameTv.visibility = View.VISIBLE
        instructionTv.visibility = View.GONE
        infoTv.visibility = View.GONE
        yesNoLayout.visibility = View.GONE
        buttonOneTv.visibility = View.GONE
        buttonTwoTv.visibility = View.VISIBLE

        itemNameTv.text = "Process Completed"
        buttonTwoTv.text = "Finish"
    }


    private fun showBluetoothDisconnected() {
        AlertDialog.Builder(this, R.style.Theme_AppCompat_Dialog_Alert)
            .setMessage("The Barsys360 is disconnected, please connect to the Barsys360 to further process.")
            .setCancelable(false)
            .setPositiveButton(
                android.R.string.ok
            ) { _: DialogInterface?, _: Int -> finish() }
            .setIcon(android.R.drawable.ic_dialog_alert)
            .show()
    }

    override fun onConnectionChanged(state: Boolean) {

    }

    override fun onProgress(progress: Int, text: String) {

    }
}*/
