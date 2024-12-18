package com.app.barsys.fragments

import android.content.DialogInterface
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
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
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.content.res.ResourcesCompat
import androidx.fragment.app.Fragment
import com.app.barsys.R
import com.app.barsys.activities.HomeActivity
import com.app.barsys.activities.MyBarActivity
import com.app.barsys.activities.MyFavoritesActivity
import com.app.barsys.activities.StationActivity
import com.app.barsys.activities.StationSelectionActivity
import com.app.barsys.application.BarsysApplication
import com.app.barsys.application.BarsysApplication.Companion.whichDeviceSelect
import com.app.barsys.services.BluetoothService
import com.app.barsys.utils.Config
import com.app.barsys.utils.Constants
import io.flutter.embedding.engine.FlutterEngine
import io.flutter.embedding.engine.FlutterEngineCache
import io.flutter.embedding.engine.dart.DartExecutor
import io.flutter.plugin.common.MethodChannel

class ControlCenterFragment : Fragment() {
    private lateinit var likeImg: ImageView
    private lateinit var userImg: ImageView
    private lateinit var barsysImg: ImageView
    private lateinit var bluetoothImg: ImageView
    private lateinit var ivInfo: ImageView
    private lateinit var tvConnectedInfo: TextView
    private lateinit var ivConnectedInfo: ImageView
    private lateinit var llConnectedLayout: LinearLayout
    private lateinit var llStationClean: LinearLayout//360
    private lateinit var llStationFlush: LinearLayout//360
    private lateinit var llDisconnect: LinearLayout//360
    private lateinit var llSystemReset: LinearLayout//360
    private lateinit var llTutorial: LinearLayout//360
    private lateinit var llStationMenu: LinearLayout//360
    private lateinit var llDisconnectCoaster: LinearLayout//Coaster
    private lateinit var llSystemResetCoaster: LinearLayout//Coaster
    private lateinit var llTutorialCoaster: LinearLayout//Coaster
    private lateinit var llMyBar: LinearLayout//Coaster
    private lateinit var svBarsys360ControlCenter: ScrollView
    private lateinit var svBarsysCoasterControlCenter: ScrollView
    private lateinit var tvWhichCenter: TextView
    private lateinit var channel: MethodChannel
    private lateinit var flutterEngine: FlutterEngine

    private val instructions360 =
        "1. Connect Barsys 360: Pair your device to access all features.\n" +
                "2. Clean & Flush: Use these options to keep your Barsys 360 clean and ready to use.\n" +
                "3. System Reset: Restart to refresh settings.\n" +
                "4. Tutorials: View guides for using your Barsys 360.\n" +
                "5. Station Menu: Add ingredients for drink crafting.\n" +
                "6. Disconnect: Use this option to unpair your Barsys 360 when finished."

    private val instructionsCoaster =
        "1. Connect Coaster 2.0: Pair your coaster to unlock all features.\n" +
                "2. Disconnect: Unpair the coaster when you're done using it.\n" +
                "3. System Reset: Restart the coaster to refresh its settings.\n" +
                "4. Tutorials: Access step-by-step guides for using the Coaster 2.0.\n" +
                "5. My Bar: Input and manage your ingredients for drink preparation."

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
        llDisconnectCoaster = view.findViewById(R.id.llDisconnectCoaster)
        llTutorialCoaster = view.findViewById(R.id.llTutorialCoaster)
        llSystemResetCoaster = view.findViewById(R.id.llSystemResetCoaster)
        tvWhichCenter = view.findViewById(R.id.tvWhichCenter)
        llMyBar = view.findViewById(R.id.llMyBar)
        svBarsys360ControlCenter = view.findViewById(R.id.svBarsys360ControlCenter)
        svBarsysCoasterControlCenter = view.findViewById(R.id.svBarsysCoasterControlCenter)

        clickListeners()
        bluetoothIconService()
    }

    override fun onResume() {
        super.onResume()
        if (whichDeviceSelect == Constants.IS_BARSYS_360) {
            tvWhichCenter.text = getString(R.string.controlCenter)
            svBarsysCoasterControlCenter.visibility = View.GONE
            svBarsys360ControlCenter.visibility = View.VISIBLE
        } else if (whichDeviceSelect == Constants.IS_BARSYS_COSTER) {
            tvWhichCenter.text = getString(R.string.controlCenter)
            svBarsysCoasterControlCenter.visibility = View.VISIBLE
            svBarsys360ControlCenter.visibility = View.GONE
        }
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
        llDisconnect.setOnClickListener {
            (activity as HomeActivity).clickOnBluetooth()
        }
        llDisconnectCoaster.setOnClickListener {
            (activity as HomeActivity).clickOnBluetooth()
        }
        llStationClean.setOnClickListener {
            val intent = Intent(requireActivity(), StationSelectionActivity::class.java)
            intent.putExtra("isFromStationCleanUp", true)
            startActivity(intent)
        }
        llStationFlush.setOnClickListener {
            val intent = Intent(requireActivity(), StationSelectionActivity::class.java)
            intent.putExtra("isFromStationCleanUp", false)
            startActivity(intent)
        }
        llSystemReset.setOnClickListener {
            if (BluetoothService.mBindedService != null && BluetoothService.mBindedService!!.btConnect) {
                val builder = AlertDialog.Builder(requireActivity(), R.style.CustomAlertDialogStyle)
                builder.setMessage("Are you sure you want to reset system?")
                    .setCancelable(false)
                    .setPositiveButton("Yes") { dialog: DialogInterface, _: Int ->
                        dialog.cancel()

                        BluetoothService.mBindedService!!.sendMessage("202")
                    }
                    .setNegativeButton("Not Now") { dialog: DialogInterface, _: Int -> dialog.cancel() }
                val alert = builder.create()
                alert.show()
            } else {
                Toast.makeText(
                    requireActivity(),
                    resources.getString(R.string.str_please_connect_to_360),
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
        llSystemResetCoaster.setOnClickListener {
            if (BluetoothService.mBindedService != null && BluetoothService.mBindedService!!.btConnect) {
                val builder = AlertDialog.Builder(requireActivity(), R.style.CustomAlertDialogStyle)
                builder.setMessage("Are you sure you want to reset system?")
                    .setCancelable(false)
                    .setPositiveButton("Yes") { dialog: DialogInterface, _: Int ->
                        dialog.cancel()
                        Toast.makeText(
                            requireActivity(),
                            Html.fromHtml("<font color='#4CD964' ><b>${getString(R.string.systemResetSuccessful)}</b></font>"),
                            Toast.LENGTH_SHORT
                        ).show()
                        BluetoothService.mBindedService!!.sendMessage("202")
                    }
                    .setNegativeButton("Not Now") { dialog: DialogInterface, _: Int -> dialog.cancel() }
                val alert = builder.create()
                alert.show()
            } else {
                Toast.makeText(
                    requireActivity(),
                    resources.getString(R.string.str_please_connect_to_coaster),
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
        llTutorial.setOnClickListener {
            barsysAppTutorial360()
        }
        llTutorialCoaster.setOnClickListener {
            barsysAppTutorialCoaster()
        }
        llStationMenu.setOnClickListener {
            startActivity(Intent(requireActivity(), StationActivity::class.java))
        }
        llMyBar.setOnClickListener {
            val intent = Intent(requireActivity(), MyBarActivity::class.java)
            intent.putExtra(Constants.isFromControlCenter, true)
            startActivityForResult(intent, 111)
        }
    }

    private fun barsysAppTutorial360() {
        flutterEngine = FlutterEngine(requireActivity())
        flutterEngine.navigationChannel.setInitialRoute("device_onboarding_only_360")
        callBackFromFlutterCode()

        whichDeviceSelect = Constants.IS_BARSYS_360
        Config.setPrefBoolean(Constants.is360OnBoardOpen, true)
        Constants.openFlutterCode("device_onboarding_only_360", requireActivity())
    }

    private fun barsysAppTutorialCoaster() {
        flutterEngine = FlutterEngine(requireActivity())
        flutterEngine.navigationChannel.setInitialRoute("device_onboarding_only_coaster")
        callBackFromFlutterCode()

        whichDeviceSelect = Constants.IS_BARSYS_COSTER
        Config.setPrefBoolean(Constants.isCoasterOnBoardOpen, true)
        Constants.openFlutterCode("device_onboarding_only_coaster", requireActivity())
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
                instructionsTv.text = instructions360.trim()
            } else {
                instructionsTv.text = instructionsCoaster.trim()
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
            tvConnectedInfo.setTextColor(
                ResourcesCompat.getColor(
                    resources,
                    R.color.bg_connected_Info,
                    null
                )
            )
            ivConnectedInfo.setColorFilter(requireActivity().resources.getColor(R.color.bg_connected_Info))
        } else {
            bluetoothImg.setImageDrawable(requireContext().resources.getDrawable(R.drawable.bluetooth_disable))
//            tvConnectedInfo.setTextColor(ResourcesCompat.getColor(resources, R.color.white, null))
//            ivConnectedInfo.setColorFilter(requireActivity().resources.getColor(R.color.white))
            llConnectedLayout.visibility = View.GONE
        }
    }

    private fun callBackFromFlutterCode() {
        flutterEngine.dartExecutor.executeDartEntrypoint(
            DartExecutor.DartEntrypoint.createDefault()
        )
        FlutterEngineCache.getInstance().put("my_engine_id", flutterEngine)

        channel =
            MethodChannel(
                flutterEngine.dartExecutor.binaryMessenger,
                "com.barsysapp/deviceSetup"
            )
        channel.setMethodCallHandler { call, result ->
            when (call.method) {
                "skipPressed", "finishPressed" -> {
                }

                else -> result.notImplemented()
            }
        }
    }
}