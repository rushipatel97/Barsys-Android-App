package com.app.barsys.fragments

import android.content.DialogInterface
import android.content.Intent
import android.graphics.drawable.Drawable
import android.os.Bundle
import android.text.Html
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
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


class ControlCenterFragment : Fragment() {
    private lateinit var likeImg: ImageView
    private lateinit var userImg: ImageView
    private lateinit var barsysImg: ImageView
    private lateinit var bluetoothImg: ImageView
    private lateinit var ivInfo: ImageView
    private lateinit var tvConnectedInfo: TextView
    private lateinit var ivConnectedInfo: ImageView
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
    private lateinit var viewBackGround: View
    private lateinit var tvWhichCenter: TextView
    /*private lateinit var channel: MethodChannel
    private lateinit var flutterEngine: FlutterEngine*/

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
        llStationClean = view.findViewById(R.id.llStationClean)
        llStationFlush = view.findViewById(R.id.llStationFlush)
        llDisconnect = view.findViewById(R.id.llDisconnect)
        llSystemReset = view.findViewById(R.id.llSystemReset)
        /*llTutorial = view.findViewById(R.id.llTutorial)*/
        llStationMenu = view.findViewById(R.id.llStationMenu)
        llDisconnectCoaster = view.findViewById(R.id.llDisconnectCoaster)
        /*llTutorialCoaster = view.findViewById(R.id.llTutorialCoaster)*/
        llSystemResetCoaster = view.findViewById(R.id.llSystemResetCoaster)
        tvWhichCenter = view.findViewById(R.id.tvWhichCenter)
        llMyBar = view.findViewById(R.id.llMyBar)
        svBarsys360ControlCenter = view.findViewById(R.id.svBarsys360ControlCenter)
        svBarsysCoasterControlCenter = view.findViewById(R.id.svBarsysCoasterControlCenter)
        viewBackGround = view.findViewById(R.id.viewBackGround)

        clickListeners()
    }

    override fun onResume() {
        super.onResume()
        resourceBackgroundAndName()
        bluetoothIconService()
    }

    private fun resourceBackgroundAndName() {
        val centerName = getString(R.string.controlCenter)
        if (whichDeviceSelect == Constants.IS_BARSYS_360) {
            val background =
                ResourcesCompat.getDrawable(resources, R.drawable.barsys_360_main_bg, null)
            val barsysCoasterVisibility = View.GONE
            val barsys360Visibility = View.VISIBLE
            val drawable = ContextCompat.getDrawable(requireContext(), R.drawable.icon_device_360)
            drawable!!.setTint(ContextCompat.getColor(requireContext(), R.color.connected_blue))
            setBackgroundResourceAndName(
                background,
                centerName,
                barsysCoasterVisibility,
                barsys360Visibility,
                drawable
            )
        } else if (whichDeviceSelect == Constants.IS_BARSYS_COSTER) {
            val background =
                ResourcesCompat.getDrawable(resources, R.drawable.barsys_coaster_main_bg, null)
            val barsysCoasterVisibility = View.VISIBLE
            val barsys360Visibility = View.GONE
            val drawable =
                ContextCompat.getDrawable(requireContext(), R.drawable.icon_device_coaster)
            drawable!!.setTint(ContextCompat.getColor(requireContext(), R.color.connected_blue))
            setBackgroundResourceAndName(
                background,
                centerName,
                barsysCoasterVisibility,
                barsys360Visibility,
                drawable
            )
        }
    }

    private fun setBackgroundResourceAndName(
        background: Drawable?,
        whichCenterName: String?,
        barsysCoasterVisibility: Int,
        barsys360Visibility: Int,
        connectionIconDrawable: Drawable?
    ) {
        viewBackGround.background = background
        tvWhichCenter.text = whichCenterName
        svBarsysCoasterControlCenter.visibility = barsysCoasterVisibility
        svBarsys360ControlCenter.visibility = barsys360Visibility
        ivConnectedInfo.setImageDrawable(connectionIconDrawable)
    }

    private fun clickListeners() {
        bluetoothImg.setOnClickListener {
            if (activity is HomeActivity) {
                (activity as HomeActivity).clickOnBluetooth()
            }
        }
        likeImg.setOnClickListener {
            val intent = Intent(requireActivity(), MyFavoritesActivity::class.java)
            /*startActivity(intent)*/
            (activity as HomeActivity).startActivityForResult(
                intent,
                Constants.MoreOptionRequestCode
            )
        }
        userImg.setOnClickListener {
            if (activity is HomeActivity) {
                (activity as HomeActivity).callDrawerMethod()
            }
        }
        ivInfo.setOnClickListener {
            Config.showCustomDialogForScreenInfo(ivInfo, requireContext(), 3)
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
        barsysImg.setOnClickListener {
            (activity as HomeActivity).setTab(3)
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
        /*llTutorial.setOnClickListener {
            barsysAppTutorial360()
        }
        llTutorialCoaster.setOnClickListener {
            barsysAppTutorialCoaster()
        }*/
        llStationMenu.setOnClickListener {
            startActivity(Intent(requireActivity(), StationActivity::class.java))
        }
        llMyBar.setOnClickListener {
            val intent = Intent(requireActivity(), MyBarActivity::class.java)
            intent.putExtra(Constants.isFromControlCenter, true)
            (activity as HomeActivity).startActivityForResult(intent, 111)
        }
    }

    /*private fun barsysAppTutorial360() {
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
    }*/

    fun bluetoothIconService() {
        if (BluetoothService.mBindedService != null && BluetoothService.mBindedService!!.btConnect && whichDeviceSelect != -1) {
            bluetoothImg.setImageDrawable(requireContext().resources.getDrawable(R.drawable.bluetooth_enable))
        } else {
            bluetoothImg.setImageDrawable(requireContext().resources.getDrawable(R.drawable.bluetooth_disable))
        }
    }

    /*private fun callBackFromFlutterCode() {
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
    }*/
}