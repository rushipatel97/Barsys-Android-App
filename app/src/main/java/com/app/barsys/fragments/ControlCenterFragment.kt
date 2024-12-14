package com.app.barsys.fragments

import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.Html
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.PopupWindow
import android.widget.ScrollView
import android.widget.TextView
import androidx.core.content.res.ResourcesCompat
import androidx.fragment.app.Fragment
import com.app.barsys.R
import com.app.barsys.activities.HomeActivity
import com.app.barsys.activities.MyFavoritesActivity
import com.app.barsys.application.BarsysApplication.Companion.whichDeviceSelect
import com.app.barsys.services.BluetoothService
import com.app.barsys.utils.Constants
import kotlin.math.roundToInt

class ControlCenterFragment: Fragment() {
    private lateinit var likeImg: ImageView
    private lateinit var userImg: ImageView
    private lateinit var barsysImg: ImageView
    private lateinit var bluetoothImg: ImageView
    private lateinit var ivInfo: ImageView
    private lateinit var tvConnectedInfo: TextView
    private lateinit var ivConnectedInfo: ImageView
    private lateinit var llConnectedLayout: LinearLayout
    private lateinit var llStationClean: LinearLayout
    private lateinit var llStationFlush: LinearLayout
    private lateinit var llDisconnect: LinearLayout
    private lateinit var llSystemReset: LinearLayout
    private lateinit var llTutorial: LinearLayout
    private lateinit var llStationMenu: LinearLayout
    private lateinit var llMenuBar: LinearLayout
    private lateinit var svBarsys360ControlCenter: ScrollView
    private lateinit var svBarsysCoasterControlCenter: ScrollView

    private val instructions360 = "<p><span style=\"font-family: Roboto, RobotoDraft, Helvetica, Arial, sans-serif; font-size: 13px; white-space: pre-wrap;\">" +
            "1.Connect Barsys 360: Pair your device to access all features.\r\n" +
            "2.Clean & Flush: Use these options to keep your Barsys 360 clean and ready to use.\r\n" +
            "3.System Reset: Restart to refresh settings.\r\n" +
            "4.Tutorials: View guides for using your Barsys 360.\r\n" +
            "5.Station Menu: Add ingredients for drink crafting.\r\n" +
            "6.Disconnect: Use this option to unpair your Barsys 360 when finished.</span><br></p>"

    private val instructionsCoaster = "<p><span style=\"font-family: Roboto, RobotoDraft, Helvetica, Arial, sans-serif; font-size: 13px; white-space: pre-wrap;\">" +
            "1.Connect Coaster 2.0: Pair your coaster to unlock all features.\r\n" +
            "2.Disconnect: Unpair the coaster when you're done using it.\r\n" +
            "3.System Reset: Restart the coaster to refresh its settings.\r\n" +
            "4.Tutorials: Access step-by-step guides for using the Coaster 2.0.\r\n" +
            "5.My Bar: Input and manage your ingredients for drink preparation.</span><br></p>"

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
//        return super.onCreateView(inflater, container, savedInstanceState)
        return inflater.inflate(R.layout.fragment_new_control_center, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        init(view)
    }

    private fun init(view: View) {
        likeImg = view.findViewById(R.id.likeImg)
        userImg = view.findViewById(R.id.userImg)
        barsysImg = view.findViewById(R.id.barsysImg)
        bluetoothImg = view.findViewById(R.id.bluetoothImg)
        ivInfo = view.findViewById(R.id.ivInfo)
        tvConnectedInfo = view.findViewById(R.id.tvConnectedInfo)
        ivConnectedInfo = view.findViewById(R.id.ivConnectedInfo)
        llConnectedLayout = view.findViewById(R.id.llConnectedLayout)
        llStationClean = view.findViewById(R.id.llStationClean)
        llStationFlush = view.findViewById(R.id.llStationFlush)
        llDisconnect = view.findViewById(R.id.llDisconnect)
        llSystemReset = view.findViewById(R.id.llSystemReset)
        llTutorial = view.findViewById(R.id.llTutorial)
        llStationMenu = view.findViewById(R.id.llStationMenu)
        llMenuBar = view.findViewById(R.id.llMenuBar)
        svBarsys360ControlCenter = view.findViewById(R.id.svBarsys360ControlCenter)
        svBarsysCoasterControlCenter = view.findViewById(R.id.svBarsysCoasterControlCenter)

        clickListeners()
        bluetoothIconService()
    }

    private fun clickListeners() {
        bluetoothImg.setOnClickListener {
            if (activity is HomeActivity) {
                (activity as HomeActivity).clickOnBluetooth()
            }
        }
        likeImg.setOnClickListener {
            val intent = Intent(requireActivity(), MyFavoritesActivity::class.java)
            startActivity(intent)
        }
        userImg.setOnClickListener {
            if (activity is HomeActivity) {
                (activity as HomeActivity).callDrawerMethod()
            }
        }
        ivInfo.setOnClickListener {
            tooltipPopUpWindow()
        }
    }

    private fun tooltipPopUpWindow() {
        PopupWindow(ivInfo.context).apply {
            val inflater = LayoutInflater.from(ivInfo.context)
            contentView =
                inflater.inflate(R.layout.dialog_tooltip_info, null).apply {
                    measure(
                        View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED),
                        View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
                    )
                }
            val instructionsTv = contentView.findViewById<TextView>(R.id.tvInstructions)


            if (whichDeviceSelect == Constants.IS_BARSYS_360) {
                val stringValue = Html.fromHtml(instructions360.trim())
                var numericCounter = 1
                val numericString = stringValue.replace(Regex("\\•"), "${numericCounter++}.")
                val addedNumberPrefix = Constants.addNumericPrefixIfMissing(numericString, 0)
                val updatedText = addedNumberPrefix.replace(Regex("1\\.\\d+\\."), "1.")
                instructionsTv.text = Constants.addNewLinesIfMissingForTooltip(updatedText)
            } else {
                val stringValue = Html.fromHtml(instructionsCoaster.trim())
                var numericCounter = 1
                val numericString = stringValue.replace(Regex("\\•"), "${numericCounter++}.")
                val addedNumberPrefix = Constants.addNumericPrefixIfMissing(numericString, 0)
                val updatedText = addedNumberPrefix.replace(Regex("1\\.\\d+\\."), "1.")
                instructionsTv.text = Constants.addNewLinesIfMissingForTooltip(updatedText)
            }


            /*Handler(Looper.getMainLooper()).postDelayed(
                kotlinx.coroutines.Runnable { dismiss() },
                5000
            )*/
            isOutsideTouchable = true
            setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        }.also { popupWindow ->
            // Absolute location of the anchor view
            val location = IntArray(2).apply {
                ivInfo.getLocationOnScreen(this)
            }
//            val size = Size(
//                popupWindow.contentView.measuredWidth,
//                popupWindow.contentView.measuredHeight
//            )
            popupWindow.showAtLocation(
                ivInfo,
                Gravity.BOTTOM and Gravity.START,
                location[0] - 1000,
                location[1] + 55
            )
        }
    }

    fun bluetoothIconService() {
        if (BluetoothService.mBindedService != null && BluetoothService.mBindedService!!.btConnect) {
            bluetoothImg.setImageDrawable(requireContext().resources.getDrawable(R.drawable.bluetooth_enable))
            tvConnectedInfo.setTextColor(ResourcesCompat.getColor(resources, R.color.bg_connected_Info, null))
            ivConnectedInfo.setColorFilter(requireActivity().resources.getColor(R.color.bg_connected_Info))
        } else {
            bluetoothImg.setImageDrawable(requireContext().resources.getDrawable(R.drawable.bluetooth_disable))
//            tvConnectedInfo.setTextColor(ResourcesCompat.getColor(resources, R.color.white, null))
//            ivConnectedInfo.setColorFilter(requireActivity().resources.getColor(R.color.white))
            llConnectedLayout.visibility = View.GONE
        }

        if (whichDeviceSelect == Constants.IS_BARSYS_360) {
            svBarsysCoasterControlCenter.visibility = View.GONE
            svBarsys360ControlCenter.visibility = View.VISIBLE
        } else if (whichDeviceSelect == Constants.IS_BARSYS_COSTER) {
            svBarsysCoasterControlCenter.visibility = View.VISIBLE
            svBarsys360ControlCenter.visibility = View.GONE
        }
    }
}