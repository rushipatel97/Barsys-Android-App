package com.app.barsys.fragments

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.PopupWindow
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.app.barsys.R
import com.app.barsys.activities.AddStationIngredientsActivity
import com.app.barsys.activities.HomeActivity
import com.app.barsys.activities.MyFavoritesActivity
import com.app.barsys.activities.SelectQuantityActivity
import com.app.barsys.activities.StationActivity
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.database.AppDatabase
import com.app.barsys.models.LiquorAndMixerItemModel
import com.app.barsys.models.StationModel
import com.app.barsys.services.BluetoothService
import com.app.barsys.utils.Commons
import com.app.barsys.utils.Config
import com.app.barsys.utils.Config.Companion.getPrefInt
import com.app.barsys.utils.Constants
import com.app.barsys.utils.Constants.PostStations
import com.app.barsys.utils.Constants.PutStations
import com.app.barsys.utils.Constants.userId
import com.example.circularprogressbar.CircularProgressBar

class StationFragment : Fragment() {
    private lateinit var likeImg: ImageView
    private lateinit var profileImg: ImageView
    private lateinit var bluetoothImg: ImageView
    private lateinit var stationInfoIv: ImageView
    private lateinit var layoutOneStation: LinearLayout
    private lateinit var layoutTwoStation: LinearLayout
    private lateinit var layoutThreeStation: LinearLayout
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
    private lateinit var llHeadline: LinearLayout
    private lateinit var ivBack: ImageView
    private lateinit var ivInfo: ImageView
    private var isSelectedPosition = -1
    private var stationIngredientsList = ArrayList<StationModel>()
    private var isFromUpdateOrInsert = false

    private val instructionsMyBar =
        "1. Add ingredients to Stations.\n" +
                "2. View cocktail recipes under Ready to Pour.\n" +
                "3. Select a cocktail and enjoy!\n"




    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_station, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        init(view)
        // (requireActivity() as BaseActivity).getStations(requireContext(), Constants.GetStations)
        (requireActivity() as BaseActivity).getStationsWithDeviceName(
            requireContext(),
            Constants.GetStations
        )
    }

    private fun init(view: View) {
        likeImg = view.findViewById(R.id.likeImg)
        profileImg = view.findViewById(R.id.profileImg)
        bluetoothImg = view.findViewById(R.id.bluetoothImg)
        layoutOneStation = view.findViewById(R.id.layoutOneStation)
        layoutTwoStation = view.findViewById(R.id.layoutTwoStation)
        layoutThreeStation = view.findViewById(R.id.layoutThreeStation)
        layoutFourStation = view.findViewById(R.id.layoutFourStation)
        layoutFiveStation = view.findViewById(R.id.layoutFiveStation)
        layoutSixStation = view.findViewById(R.id.layoutSixStation)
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
        llHeadline = view.findViewById(R.id.llHeadline)
        ivBack = view.findViewById(R.id.ivBack)
        ivInfo = view.findViewById(R.id.ivInfo)

        val arg = arguments
        if (arg != null && arg.containsKey(Constants.isFromStationActivity)) {
            val isFromStationActivity = arg.getBoolean(Constants.isFromStationActivity, false)
            if (isFromStationActivity) {
                llHeadline.visibility = View.VISIBLE
                profileImg.visibility = View.GONE
            }
            ivBack.setOnClickListener {
                (activity as StationActivity).finishStationActivity()
            }
            ivInfo.setOnClickListener {
                tooltipPopUpWindow()
            }
            setBluetoothIcon()
        }
        stationInfoIv = view.findViewById(R.id.stationInfoIv)

        likeImg.setOnClickListener {
            val intent = Intent(requireActivity(), MyFavoritesActivity::class.java)
            (requireContext() as BaseActivity).startActivityForResult(
                intent,
                Constants.MoreOptionRequestCode
            )
        }
        bluetoothImg.setOnClickListener {
            if (activity is HomeActivity) {
                (activity as HomeActivity).clickOnBluetooth()
            } else if (activity is StationActivity) {
                (activity as StationActivity).callFunctionAtHomeActivity()
                (activity as StationActivity).finish()
            }
        }
        stationInfoIv.setOnClickListener {
            Config.showCustomDialogForScreenInfo(stationInfoIv, requireContext(), 2)
        }

        profileImg.setOnClickListener {
            if (activity is HomeActivity) {
                (activity as HomeActivity).callDrawerMethod()
            }
        }
        layoutOneStation.setOnClickListener {
            setIntent(1)
        }
        layoutTwoStation.setOnClickListener {
            setIntent(2)
        }
        layoutThreeStation.setOnClickListener {
            setIntent(3)
        }
        layoutFourStation.setOnClickListener {
            setIntent(4)
        }
        layoutFiveStation.setOnClickListener {
            setIntent(5)
        }
        layoutSixStation.setOnClickListener {
            setIntent(6)
        }
    }

    private fun tooltipPopUpWindow() {
        PopupWindow(ivInfo.context).apply {
            val inflater = LayoutInflater.from(ivInfo.context)
            contentView =
                inflater.inflate(R.layout.dialog_tooltip_for_station, null).apply {
                    measure(
                        View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED),
                        View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
                    )
                }
            val instructionsTv = contentView.findViewById<TextView>(R.id.tvInstructions)
            instructionsTv.text = instructionsMyBar.trim()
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

    override fun onResume() {
        super.onResume()
        if (!isFromUpdateOrInsert) {
            stationIngredientsList.clear()
            stationIngredientsList = AppDatabase.getDatabase(requireContext())
                ?.stationDao()!!.all as ArrayList<StationModel>

            if (stationIngredientsList.isNotEmpty()) {
                for (station in stationIngredientsList) {
                    setStationData(station.station_name!!.toInt(), station)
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
        val currentTime = System.currentTimeMillis()
        if (currentTime - lastClickTime >= 5000) {
            lastClickTime = currentTime
            clearAllData()
            Handler().postDelayed(Runnable {
                stationIngredientsList.clear()
                stationIngredientsList = AppDatabase.getDatabase(requireContext())
                    ?.stationDao()!!.all as ArrayList<StationModel>
                if (stationIngredientsList.isNotEmpty()) {
                    for (station in stationIngredientsList) {
                        setStationData(station.station_name!!.toInt(), station)
                    }
                }
            }, 20)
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
            AppDatabase.getDatabase(requireContext())!!.stationDao()
                .getAll(isSelectedPosition.toString())

        if (stationModel1 != null) {
            var itemName = ""
            var liquorAndMixerItemModel: LiquorAndMixerItemModel
            if (stationModel1.type.equals("1")) {
//                itemName = AppDatabase.getDatabase(requireContext())!!.mixersDao()!!
//                    .getName(stationModel1.ingredient)
//                val ingredientId = AppDatabase.getDatabase(requireContext())!!.mixersDao()!!
//                    .getIngredientIdByName(itemName)
                itemName = AppDatabase.getDatabase(requireContext())?.buParentIngredientDao()
                    ?.getName(stationModel1.ingredient) ?: ""
                val ingredientId =
                    AppDatabase.getDatabase(requireContext())?.buParentIngredientDao()
                        ?.getIngredientIdByName(itemName) ?: 0
                liquorAndMixerItemModel =
                    LiquorAndMixerItemModel(
                        itemName,
                        stationModel1.quentity.toDouble(),
                        ingredientId
                    )
            } else {
//                itemName = AppDatabase.getDatabase(requireContext())!!.ingredientsDao()!!
//                    .getName(stationModel1.ingredient)
//                val ingredientId = AppDatabase.getDatabase(requireContext())!!.ingredientsDao()!!
//                    .getIngredientIdByName(itemName)
                itemName = AppDatabase.getDatabase(requireContext())?.buParentIngredientDao()
                    ?.getName(stationModel1.ingredient) ?: ""
                val ingredientId =
                    AppDatabase.getDatabase(requireContext())?.buParentIngredientDao()
                        ?.getIngredientIdByName(itemName) ?: 0
                liquorAndMixerItemModel =
                    LiquorAndMixerItemModel(
                        itemName,
                        stationModel1.quentity.toDouble(),
                        ingredientId
                    )
            }
            val intent = Intent(requireActivity(), SelectQuantityActivity::class.java)
            intent.putExtra("item", liquorAndMixerItemModel)
            intent.putExtra("isFromStation", true)
            intent.putExtra("isSelectedPosition", isSelectedPosition)
            startActivityForResult(intent, 111)
        } else {
            val intent = Intent(requireActivity(), AddStationIngredientsActivity::class.java)
            intent.putExtra("isSelectedPosition", isSelectedPosition)
            startActivityForResult(intent, 111)
        }

    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 111 && resultCode == Activity.RESULT_OK) {
            val tabPosition = data?.getIntExtra("tab", 0)
            val isFromChangeItem = data?.getBooleanExtra("isFromChangeItem", false)
            if (tabPosition != 0) {
                if (activity is HomeActivity) {
                    (activity as HomeActivity).setTab(tabPosition!!)
                }
            } else if (isFromChangeItem == true) {
                val isSelectedPositionTemp = data?.getIntExtra("isSelectedPosition", 0)
                val intent =
                    Intent(requireActivity(), AddStationIngredientsActivity::class.java)
                intent.putExtra("isSelectedPosition", isSelectedPositionTemp)
                startActivityForResult(intent, 111)

                stationIngredientsList.clear()
                stationIngredientsList = AppDatabase.getDatabase(requireContext())
                    ?.stationDao()!!.all as ArrayList<StationModel>

                Handler(Looper.getMainLooper()).postDelayed(Runnable {
                    isFromUpdateOrInsert = true
                }, 100)
            } else {
                val removeStation = data?.getBooleanExtra("removeStation", false)
                if (removeStation == false) {
                    val item: LiquorAndMixerItemModel =
                        data?.getSerializableExtra("item") as LiquorAndMixerItemModel
                    val isSelectedPositionTemp = data?.getIntExtra("isSelectedPosition", 0)

                    val stationModel = StationModel()
                    stationModel.station_name = isSelectedPositionTemp.toString()

                    var deviceName360 = Config.getPrefString(Constants.deviceName360)
                    if (!deviceName360.isNullOrEmpty()) {
                        stationModel.device_name = deviceName360
                    }

                    val stationModel1 =
                        AppDatabase.getDatabase(requireContext())!!.stationDao()
                            .getAll(stationModel.station_name!!)

                    //stationModel.fkUserId = getPrefInt(userId)
                    stationModel.ingredient = item.id
                    stationModel.quentity = item.qty.toInt()
                    var getCategoryId =
                        AppDatabase.getDatabase(requireContext())!!.buParentIngredientDao()!!
                            .getCategoryId(item.id)
                    if (getCategoryId == 2) {
                        stationModel.type = "1"
                    } else {
                        stationModel.type = "0"
                    }

                    val isLiquorExist =
                        Constants.isStationInList(stationIngredientsList, stationModel)
                    if (isLiquorExist) {
                        Commons.showMessage(
                            context,
                            requireContext().resources.getString(R.string.str_item_already_in_list)
                        )
                        return
                    }

                    stationIngredientsList.add(stationModel)
                    setStationData(isSelectedPositionTemp!!, stationModel)

                    if (stationModel1 != null) {
                        stationModel.id = stationModel1.id
                        (requireActivity() as BaseActivity).updateStations(
                            requireContext(),
                            stationModel,
                            PutStations
                        )
                    } else {
                        (requireActivity() as BaseActivity).addStations(
                            requireContext(),
                            stationModel,
                            PostStations
                        )
                    }
                } else {
                    val isSelectedPositionTemp = data?.getIntExtra("isSelectedPosition", 0)
                    cleanStation(isSelectedPositionTemp!!)
                }
            }
        }

    }

    private fun cleanStation(isSelectedPosition: Int) {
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

        if (isSelectedPosition == 1) {
            qtyOneStationProgress.progress = 0
            qtyOneStation.text = "+"
            nameOneStation.text = ""
        } else if (isSelectedPosition == 2) {
            qtyTwoStationProgress.progress = 0
            qtyTwoStation.text = "+"
            nameTwoStation.text = ""
        } else if (isSelectedPosition == 3) {
            qtyThreeStationProgress.progress = 0
            qtyThreeStation.text = "+"
            nameThreeStation.text = ""
        } else if (isSelectedPosition == 4) {
            qtyFourStationProgress.progress = 0
            qtyFourStation.text = "+"
            nameFourStation.text = ""
        } else if (isSelectedPosition == 5) {
            qtyFiveStationProgress.progress = 0
            qtyFiveStation.text = "+"
            nameFiveStation.text = ""
        } else if (isSelectedPosition == 6) {
            qtySixStationProgress.progress = 0
            qtySixStation.text = "+"
            nameSixStation.text = ""
        }
    }


    private fun setStationData(isSelectedPosition: Int, itemModel: StationModel) {
        if (isSelectedPosition == 1) {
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
        }
    }

    private fun setQtyNameOfStation(
        itemModel: StationModel,
        qtyTextView: TextView,
        nameTextView: TextView
    ) {
        var isMlSelect = Config.getPrefBooleanDefTrue(Constants.isMlSelect)
        if (!isMlSelect) {
            qtyTextView.text = Constants.getOZToML(itemModel.quentity.toString()) + "oz"
        } else {
            qtyTextView.text = itemModel.quentity.toString() + "ml"
        }

        var itemName = ""
        if (itemModel.type.equals("1")) {
//            itemName = AppDatabase.getDatabase(requireContext())!!.mixersDao()!!
//                .getName(itemModel.ingredient)
            itemName = AppDatabase.getDatabase(requireContext())?.buParentIngredientDao()
                ?.getName(itemModel.ingredient) ?: ""
        } else {
//            itemName = AppDatabase.getDatabase(requireContext())!!.ingredientsDao()!!
//                .getName(itemModel.ingredient)
            itemName = AppDatabase.getDatabase(requireContext())?.buParentIngredientDao()
                ?.getName(itemModel.ingredient) ?: ""
        }
        nameTextView.text = itemName

    }
}