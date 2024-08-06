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

        } else if (message.equals("218," + whichStationSelected + ",405", ignoreCase = true)) {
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

        } else if (message.equals("227," + whichStationSelected + ",401", ignoreCase = true)) {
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
}