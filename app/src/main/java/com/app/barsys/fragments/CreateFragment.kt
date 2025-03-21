package com.app.barsys.fragments

import android.app.Activity
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.ViewTreeObserver
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RelativeLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.activities.AddLiquorAndMixerActivity
import com.app.barsys.activities.HomeActivity
import com.app.barsys.activities.MyFavoritesActivity
import com.app.barsys.activities.PouringActivity
import com.app.barsys.activities.SaveDrinkActivity
import com.app.barsys.adapter.SelectedBottomLiquorAndMixerAdapter
import com.app.barsys.adapter.SelectedLiquorAndMixerAdapter
import com.app.barsys.application.BarsysApplication
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.database.AppDatabase
import com.app.barsys.models.CuratedIngredientsBaseModel
import com.app.barsys.models.CuratedIngredientsGarnishModel
import com.app.barsys.models.CuratedMixersBaseModel
import com.app.barsys.models.LiquorAndMixerItemModel
import com.app.barsys.models.RecipeModel
import com.app.barsys.models.StationModel
import com.app.barsys.services.BluetoothService
import com.app.barsys.utils.Commons
import com.app.barsys.utils.Config
import com.app.barsys.utils.Constants
import com.app.barsys.utils.Constants.isLiquorOrMixerItemInList
import com.app.barsys.utils.CustomBottomSheetDialogFragment
import com.app.barsys.utils.PerishableIngredientsAvailableDialog
import com.google.common.reflect.TypeToken
import com.google.gson.Gson

class CreateFragment : Fragment(), SelectedLiquorAndMixerAdapter.UpdateQuantity,
    CustomBottomSheetDialogFragment.UpdateList, SelectedBottomLiquorAndMixerAdapter.UpdateQuantity {

    private lateinit var liqourButtonTv: TextView
    private lateinit var mixerButtonTv: TextView
    private lateinit var selectionTextTv: TextView
    private lateinit var itemTotalQtyTextTv: TextView
    private lateinit var itemCountTv: TextView
    private lateinit var craftTv: TextView
    private lateinit var saveTv: TextView
    private lateinit var placeHolderTextView: TextView
    private lateinit var userImg: ImageView
    private lateinit var barsys_img: ImageView
    private lateinit var addItemLayout: RelativeLayout
    private lateinit var singleItemSelectRv: RecyclerView
    private lateinit var stationCreateRv: RecyclerView
    lateinit var bottomViewRelativeLayout: RelativeLayout
    lateinit var myBarCreateLayout: ScrollView
    lateinit var stationCreateLayout: RelativeLayout
    lateinit var addIngredientLayout: RelativeLayout
    lateinit var bottomOptionLayout: LinearLayout
    lateinit var ivInfo: ImageView
    private var isLiquorSelect = true
    private var bottomSheetFragment: CustomBottomSheetDialogFragment? = null
    private var currentTime = 0L
    private var liquorAdapter: SelectedLiquorAndMixerAdapter? = null
    private var mixerAdapter: SelectedLiquorAndMixerAdapter? = null
    private var liquorItemList = ArrayList<LiquorAndMixerItemModel>()
    private var mixerItemList = ArrayList<LiquorAndMixerItemModel>()
    private var bothSelectedItemList = ArrayList<LiquorAndMixerItemModel>()
    private lateinit var likeImg: ImageView
    private lateinit var bluetoothImg: ImageView
    private lateinit var mainBGLayout: View
    private var recipeId = 0
    var isMlSelect = true
    var isFromRecipeDetails = false
    var isCustom = false
    var isFromParentChildCheck = false
    var isSelectedMl = true
    private var parentChildMap = HashMap<Int, Int>()
    private var parentChildMapJson = ""

    var liquorStationItemList = ArrayList<LiquorAndMixerItemModel>()
    var mixerStationItemList = ArrayList<LiquorAndMixerItemModel>()
    var bothSelectedStationItemList = ArrayList<LiquorAndMixerItemModel>()
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_create, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        init(view)
        setLiquorData()
        setLocalBroadCast()
    }

    fun resetCreateScreen() {
        stationCreateLayout.visibility = View.GONE
        myBarCreateLayout.visibility = View.VISIBLE
        mainBGLayout.setBackgroundDrawable(requireContext().resources.getDrawable(R.drawable.barsys_coaster_main_bg))

        if (liquorItemList.isEmpty() && mixerItemList.isEmpty()) {
            bottomViewRelativeLayout.visibility = View.GONE
        } else {
            bottomViewRelativeLayout.visibility = View.VISIBLE
        }
        resetData()
    }

    private fun setLiquorData() {
        isMlSelect = Config.getPrefBooleanDefTrue(Constants.isMlSelect)
        if (liquorItemList.size > 0) {
            singleItemSelectRv.visibility = View.VISIBLE
            itemCountTv.text = "(" + liquorItemList.size + ")"
            liquorAdapter = SelectedLiquorAndMixerAdapter(liquorItemList, requireActivity(), this)
            singleItemSelectRv.layoutManager =
                LinearLayoutManager(requireActivity(), LinearLayoutManager.VERTICAL, false)
            singleItemSelectRv.adapter = liquorAdapter
            singleItemSelectRv.onFlingListener = null
            setRecyclerViewHeightBehaviourDynamically()
            /* AnalyticsEvent().setIngredientCountFromVerticalRecyclerView(
                 singleItemSelectRv, requireContext(), liquorItemList,
                 null, null,
                 singleItemSelectRv.layoutManager as LinearLayoutManager
             )*/
        } else {
            itemCountTv.text = "(" + liquorItemList.size + ")"
            singleItemSelectRv.visibility = View.GONE
            resetData()
        }

    }

    private fun resetData() {
        if (liquorItemList.isEmpty() && mixerItemList.isEmpty()) {
            recipeId = 0
            isFromRecipeDetails = false
            isCustom = false
        }

    }

    private fun setMixerData() {
        isMlSelect = Config.getPrefBooleanDefTrue(Constants.isMlSelect)
        if (mixerItemList.size > 0) {
            singleItemSelectRv.visibility = View.VISIBLE
            itemCountTv.text = "(" + mixerItemList.size + ")"
            mixerAdapter = SelectedLiquorAndMixerAdapter(mixerItemList, requireActivity(), this)

            singleItemSelectRv.layoutManager =
                LinearLayoutManager(requireActivity(), LinearLayoutManager.VERTICAL, false)
            singleItemSelectRv.adapter = mixerAdapter
            singleItemSelectRv.onFlingListener = null
            setRecyclerViewHeightBehaviourDynamically()
            /* AnalyticsEvent().setIngredientCountFromVerticalRecyclerView(
                 singleItemSelectRv, requireContext(), null,
                 mixerItemList, null,
                 singleItemSelectRv.layoutManager as LinearLayoutManager
             )*/

        } else {
            itemCountTv.text = "(" + mixerItemList.size + ")"
            singleItemSelectRv.visibility = View.GONE
            resetData()
        }
    }

    private fun setRecyclerViewHeightBehaviourDynamically() {
        singleItemSelectRv.viewTreeObserver.addOnGlobalLayoutListener(object :
            ViewTreeObserver.OnGlobalLayoutListener {
            override fun onGlobalLayout() {
                singleItemSelectRv.viewTreeObserver.removeOnGlobalLayoutListener(this)
                /*val itemCount = singleItemSelectRv.childCount*/
                val itemCount = if (isLiquorSelect) {
                    liquorItemList.size
                } else {
                    mixerItemList.size
                }
                if (itemCount > 8) {
                    val layoutParams = singleItemSelectRv.layoutParams
                    layoutParams.height = 700
                    singleItemSelectRv.layoutParams = layoutParams
                } else {
                    val layoutParams = singleItemSelectRv.layoutParams
                    layoutParams.height = ViewGroup.LayoutParams.WRAP_CONTENT
                    singleItemSelectRv.layoutParams = layoutParams
                }
            }
        })
    }

    private fun resetRecyclerViewStates() {
        val layoutParams = singleItemSelectRv.layoutParams
        layoutParams.height = 0
        singleItemSelectRv.layoutParams = layoutParams
    }

    private fun init(view: View) {
        likeImg = view.findViewById(R.id.likeImg)
        bluetoothImg = view.findViewById(R.id.bluetoothImg)
        liqourButtonTv = view.findViewById(R.id.liqourButtonTv)
        mixerButtonTv = view.findViewById(R.id.mixerButtonTv)
        addItemLayout = view.findViewById(R.id.addItemLayout)
        selectionTextTv = view.findViewById(R.id.selectionTextTv)
        itemCountTv = view.findViewById(R.id.itemCountTv)
        itemTotalQtyTextTv = view.findViewById(R.id.itemTotalQtyTextTv)
        singleItemSelectRv = view.findViewById(R.id.singleItemSelectRv)
        bottomViewRelativeLayout = view.findViewById(R.id.bottomViewRelativeLayout)
        userImg = view.findViewById(R.id.userImg)
        barsys_img = view.findViewById(R.id.barsys_img)
        stationCreateLayout = view.findViewById(R.id.stationCreateLayout)
        myBarCreateLayout = view.findViewById(R.id.myBarCreateLayout)
        stationCreateRv = view.findViewById(R.id.stationCreateRv)
        craftTv = view.findViewById(R.id.craftTv)
        saveTv = view.findViewById(R.id.saveTv)
        placeHolderTextView = view.findViewById(R.id.placeHolderTextView)
        mainBGLayout = view.findViewById(R.id.mainBGLayout)
        ivInfo = view.findViewById(R.id.ivInfo)
        addIngredientLayout = view.findViewById(R.id.addIngredientLayout)
        bottomOptionLayout = view.findViewById(R.id.bottomOptionLayout)
        bottomViewRelativeLayout.visibility = View.GONE

        itemTotalQtyTextTv.text =
            (if (Config.getPrefBooleanDefTrue(Constants.isMlSelect)) "ml" else "oz")

        isMlSelect = Config.getPrefBooleanDefTrue(Constants.isMlSelect)
        isSelectedMl = isMlSelect
        isFromRecipeDetails = false

        liqourButtonTv.setOnClickListener {
            /*mixerButtonTv.setBackgroundDrawable(resources.getDrawable(R.drawable.capsule_shape_round_corner_16))
            liqourButtonTv.setBackgroundDrawable(resources.getDrawable(R.drawable.capsule_shape_gray_fill_round_corner_16))*/
            liqourButtonTv.setBackgroundDrawable(resources.getDrawable(R.drawable.capsule_shape_fill_round_corner))
            liqourButtonTv.setTextColor(Color.BLACK)
            mixerButtonTv.setBackgroundColor(Color.TRANSPARENT)
            mixerButtonTv.setTextColor(Color.WHITE)
            isLiquorSelect = true
            selectionTextTv.text = "Base Spirits"
            setLiquorData()
        }

        mixerButtonTv.setOnClickListener {

            /*mixerButtonTv.setBackgroundDrawable(resources.getDrawable(R.drawable.capsule_shape_gray_fill_round_corner_16))
            liqourButtonTv.setBackgroundDrawable(resources.getDrawable(R.drawable.capsule_shape_round_corner_16))*/
            mixerButtonTv.setBackgroundDrawable(resources.getDrawable(R.drawable.capsule_shape_fill_round_corner))
            mixerButtonTv.setTextColor(Color.BLACK)
            liqourButtonTv.setBackgroundColor(Color.TRANSPARENT)
            liqourButtonTv.setTextColor(Color.WHITE)
            isLiquorSelect = false
            selectionTextTv.text = "Mixers"
            setMixerData()
        }

        likeImg.setOnClickListener {
            val intent = Intent(requireActivity(), MyFavoritesActivity::class.java)
            /*startActivity(intent)*/
            (activity as HomeActivity).startActivityForResult(
                intent,
                Constants.MoreOptionRequestCode
            )
        }

        /*addItemLayout.setOnClickListener {
            val intent = Intent(context, AddLiquorAndMixerActivity::class.java)
            intent.putExtra("isLiquorSelect", isLiquorSelect)
            startActivityForResult(intent, 111)
        }*/
        addIngredientLayout.setOnClickListener {
            val intent = Intent(context, AddLiquorAndMixerActivity::class.java)
            intent.putExtra("isLiquorSelect", isLiquorSelect)
            startActivityForResult(intent, 111)
        }
        userImg.setOnClickListener {
            if (activity is HomeActivity) {
                (activity as HomeActivity).callDrawerMethod()
            }
        }
        bluetoothImg.setOnClickListener {
            if (activity is HomeActivity) {
                (activity as HomeActivity).clickOnBluetooth()
            }
        }

        barsys_img.setOnClickListener {
            (activity as HomeActivity).setTab(3)
        }

        ivInfo.setOnClickListener {
            Config.showCustomDialogForScreenInfo(ivInfo, requireContext(), 4)
        }

        bottomViewRelativeLayout.setOnTouchListener { view, motionEvent ->

            if ((currentTime + 3000) < System.currentTimeMillis()) {
                currentTime = System.currentTimeMillis()
                bothSelectedItemList.clear()
                bothSelectedItemList.addAll(liquorItemList)
                bothSelectedItemList.addAll(mixerItemList)
                bottomViewRelativeLayout.visibility = View.GONE
                bottomSheetFragment?.dismissAllowingStateLoss()
                if (isFromRecipeDetails) {
                    bottomSheetFragment =
                        CustomBottomSheetDialogFragment(
                            this,
                            bothSelectedItemList,
                            liquorItemList,
                            mixerItemList,
                            this,
                            isFromRecipeDetails,
                            recipeId,
                            isCustom
                        )
                } else {
                    bottomSheetFragment =
                        CustomBottomSheetDialogFragment(
                            this,
                            bothSelectedItemList,
                            liquorItemList,
                            mixerItemList,
                            this
                        )
                }

                bottomSheetFragment!!.show(requireFragmentManager(), bottomSheetFragment!!.tag)

                return@setOnTouchListener true
            }
            return@setOnTouchListener false
        }
    }

    fun setBluetoothIcon() {
        if (BluetoothService.mBindedService != null && BluetoothService.mBindedService!!.btConnect) {
            bluetoothImg.setImageDrawable(requireContext().resources.getDrawable(R.drawable.bluetooth_enable))
        } else {
            bluetoothImg.setImageDrawable(requireContext().resources.getDrawable(R.drawable.bluetooth_disable))
        }
    }

    private fun setLocalBroadCast() {
        val intentFilter = IntentFilter("deleteRecipeBroadcastReceiver")
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            requireActivity().registerReceiver(
                deleteRecipeBroadcastReceiver, intentFilter,
                AppCompatActivity.RECEIVER_EXPORTED
            )
        } else {
            requireActivity().registerReceiver(deleteRecipeBroadcastReceiver, intentFilter)
        }

    }

    val deleteRecipeBroadcastReceiver: BroadcastReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            clearAllData()
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 111 && resultCode == Activity.RESULT_OK) {
            isLiquorSelect = data?.getBooleanExtra("isLiquorSelect", false)!!
            val tabPosition = data.getIntExtra("tab", 0)
            if (tabPosition != 0) {
                if (activity is HomeActivity) {
                    (activity as HomeActivity).setTab(tabPosition)
                }
            } else {
                val item: LiquorAndMixerItemModel =
                    data.getSerializableExtra("item") as LiquorAndMixerItemModel
                val ingredient = AppDatabase.getDatabase(requireContext())?.ingredientsDao()
                    ?.getIngredientById(item.id)
                val mixer = AppDatabase.getDatabase(requireContext())?.mixersDao()
                    ?.getIngredientsById(item.id)
                if (isLiquorSelect) {
                    val isLiquorExist = isLiquorOrMixerItemInList(liquorItemList, item)
                    if (isLiquorExist) {
                        Commons.showMessage(
                            context,
                            requireContext().resources.getString(R.string.str_liquor_already_in_list)
                        )
                        return
                    }
                    liquorItemList.add(
                        LiquorAndMixerItemModel(
                            item.title,
                            "",
                            false,
                            "",
                            item.qty,
                            item.id,
                            item.brandId,
                            item.isCustom,
                            zeroProof = ingredient?.zero_proof!!
                        )
                    )
                    setLiquorData()
                } else {
                    val isMixerExist = isLiquorOrMixerItemInList(mixerItemList, item)
                    if (isMixerExist) {
                        Commons.showMessage(
                            context,
                            requireContext().resources.getString(R.string.str_mixer_already_in_list)
                        )
                        return
                    }
                    mixerItemList.add(
                        LiquorAndMixerItemModel(
                            item.title,
                            "",
                            false,
                            "",
                            item.qty,
                            item.id,
                            item.brandId,
                            item.isCustom,
                            zeroProof = mixer?.zero_proof!!
                        )
                    )
                    setMixerData()
                }
                if (liquorItemList.isEmpty() && mixerItemList.isEmpty()) {
                    bottomViewRelativeLayout.visibility = View.GONE
                } else {
                    bottomViewRelativeLayout.visibility = View.VISIBLE
                }
            }

        }
    }

    override fun onResume() {
        super.onResume()
        if (bottomSheetFragment != null && bottomViewRelativeLayout.visibility == View.VISIBLE) {
            bottomSheetFragment?.dismissAllowingStateLoss()
        }
        if (BarsysApplication.whichDeviceSelect == Constants.IS_BARSYS_360) {
            var isMlSelect = Config.getPrefBooleanDefTrue(Constants.isMlSelect)

            if (isSelectedMl != isMlSelect) {
                isSelectedMl = isMlSelect
                setStationData()
            }
            if (BluetoothService.mBindedService != null && BluetoothService.mBindedService!!.btConnect && myBarCreateLayout.visibility == View.VISIBLE) {
                setStationData()
            }

        } else {
            itemTotalQtyTextTv.text =
                (if (Config.getPrefBooleanDefTrue(Constants.isMlSelect)) "ml" else "oz")

            var isMlSelect = Config.getPrefBooleanDefTrue(Constants.isMlSelect)

            if (isSelectedMl != isMlSelect) {
                isSelectedMl = isMlSelect
                liqourButtonTv.performClick()
            }
            if (stationCreateLayout.visibility == View.VISIBLE) {
                resetCreateScreen()
            }
        }
        setBluetoothIcon()
    }

    override fun setQuantity(position: Int, qty: Double, isRemoved: Boolean) {
        if (isRemoved) {
            if (isLiquorSelect) {
                itemCountTv.text = "(" + liquorItemList.size + ")"
            } else {
                itemCountTv.text = "(" + mixerItemList.size + ")"
            }
            if (liquorItemList.isEmpty() && mixerItemList.isEmpty()) {
                bottomViewRelativeLayout.visibility = View.GONE
                setLiquorData()
                setMixerData()
            } else {
                setRecyclerViewHeightBehaviourDynamically()
            }
        } else {
            if (isLiquorSelect) {
                val isMlSelect = Config.getPrefBooleanDefTrue(Constants.isMlSelect)
                if (!isMlSelect) {
                    liquorItemList[position].qty = Constants.getMLFromOz(qty)
                } else {
                    /*liquorItemList[position].qty = String.format("%.2f", qty).toDouble()*/
                    liquorItemList[position].qty = qty.toInt().toDouble()
                }

            } else {
                val isMlSelect = Config.getPrefBooleanDefTrue(Constants.isMlSelect)
                if (!isMlSelect) {
                    mixerItemList[position].qty = Constants.getMLFromOz(qty)
                } else {
                    mixerItemList[position].qty = String.format("%.2f", qty).toDouble()
                }

            }
        }

    }

    override fun onPause() {
        super.onPause()
        if (bottomSheetFragment != null && bottomViewRelativeLayout.visibility == View.VISIBLE) {
            bottomSheetFragment?.dismissAllowingStateLoss()
        }
    }

    override fun updateQty(
        liquorItemTempList: ArrayList<LiquorAndMixerItemModel>,
        mixerItemTempList: ArrayList<LiquorAndMixerItemModel>
    ) {
        if (liquorAdapter != null) {
            updateItems(liquorItemList, liquorItemTempList, liquorAdapter!!)
        }
        if (mixerAdapter != null) {
            updateItems(mixerItemList, mixerItemTempList, mixerAdapter!!)
        }

    }

    private fun updateItems(
        itemList: ArrayList<LiquorAndMixerItemModel>,
        tempList: ArrayList<LiquorAndMixerItemModel>,
        adapter: SelectedLiquorAndMixerAdapter
    ) {
        if (tempList.isNotEmpty()) {
            itemList.forEach { item ->
                tempList.filter { it.id == item.id }
                    .firstOrNull()?.let { matchedItem ->
                        item.qty = String.format("%.2f", matchedItem.qty).toDouble()
                    }
            }
            adapter.notifyDataSetChanged()
        }
    }

    fun clearAllData() {
        liquorItemList.clear()
        mixerItemList.clear()
        resetData()
        if (liquorAdapter != null) {
            liquorAdapter!!.notifyDataSetChanged()
        }
        if (mixerAdapter != null) {
            mixerAdapter!!.notifyDataSetChanged()
        }

        liqourButtonTv.performClick()

        if (liquorItemList.isEmpty() && mixerItemList.isEmpty()) {
            bottomViewRelativeLayout.visibility = View.GONE
        } else {
            bottomViewRelativeLayout.visibility = View.VISIBLE
        }
    }

    fun setStationData(recipeModel: RecipeModel? = null) {
        if (BarsysApplication.whichDeviceSelect == Constants.IS_BARSYS_360) {
            if (recipeModel == null) {
                isFromRecipeDetails = false
                isCustom = false
                recipeId = 0
            }
            stationCreateLayout.visibility = View.VISIBLE
            myBarCreateLayout.visibility = View.GONE
            mainBGLayout.setBackgroundDrawable(requireContext().resources.getDrawable(R.drawable.barsys_360_main_bg))

            mixerStationItemList.clear()
            liquorStationItemList.clear()
            bothSelectedStationItemList.clear()
            val stationModelList =
                AppDatabase.getDatabase(requireContext())!!.stationDao().all

            for (itemModel in stationModelList) {
                var itemName = ""
                if (itemModel.type.equals("1")) {
//                    itemName = AppDatabase.getDatabase(requireContext())!!.mixersDao()!!
//                        .getName(itemModel.ingredient)
                    itemName = AppDatabase.getDatabase(requireContext())?.buParentIngredientDao()
                        ?.getName(itemModel.ingredient) ?: ""
                    val liquorAndMixerItemModel =
                        LiquorAndMixerItemModel(
                            itemName,
                            0.0,
                            itemModel.ingredient
                        )
                    mixerStationItemList.add(liquorAndMixerItemModel)
                } else {
//                    itemName = AppDatabase.getDatabase(requireContext())!!.ingredientsDao()!!
//                        .getName(itemModel.ingredient)
                    itemName = AppDatabase.getDatabase(requireContext())?.buParentIngredientDao()
                        ?.getName(itemModel.ingredient) ?: ""
                    val liquorAndMixerItemModel =
                        LiquorAndMixerItemModel(
                            itemName,
                            0.0,
                            itemModel.ingredient
                        )
                    liquorStationItemList.add(liquorAndMixerItemModel)
                }
            }

            if (isFromParentChildCheck && recipeModel != null) {
                isFromParentChildCheck = false
                /* for (rM in recipeModel.curatedIngredientsBaseModels) {
                     liquorStationItemList.add(
                         LiquorAndMixerItemModel(
                             rM.name,
                             "",
                             false,
                             "",
                             0.0,
                             rM.fkIngredientBase,
                             0,
                             0
                         )
                     )
                 }

                 for (rM in recipeModel.curatedMixersBaseModels) {
                     mixerStationItemList.add(
                         LiquorAndMixerItemModel(
                             rM.name,
                             "",
                             false,
                             "",
                             0.0,
                             rM.fkIngredientMixer,
                             0,
                             0
                         )
                     )
                 }*/
                for (station in stationModelList) {
                    val ingredient =
                        recipeModel.curatedIngredientsBaseModels.find {
                            it.fkIngredientBase == station.ingredient && station.type.equals(
                                "0"
                            )
                        }
                    if (ingredient != null) {
                        liquorStationItemList.find {
                            it.id == ingredient.fkIngredientBase && station.type.equals(
                                "0"
                            )
                        }!!.qty = ingredient.baseQuantValue
                    } else {
                        if (parentChildMap.isNotEmpty()) {
                            for ((originalId, stationId) in parentChildMap) {
                                if (stationId == station.ingredient) {
                                    val ingredient1 =
                                        recipeModel.curatedIngredientsBaseModels.find {
                                            it.fkIngredientBase == originalId && station.type.equals(
                                                "0"
                                            )
                                        }
                                    if (ingredient1 != null) {
                                        liquorStationItemList.find { it.id == stationId && station.type == "0" }
                                            ?.let { item ->
                                                item.qty = String.format(
                                                    "%.2f",
                                                    item.qty + ingredient1.baseQuantValue
                                                ).toDouble()
                                            }
                                    }
                                }
                            }
                        }
                    }
                }

                for (station in stationModelList) {
                    val ingredient =
                        recipeModel.curatedMixersBaseModels.find {
                            it.fkIngredientMixer == station.ingredient && station.type.equals(
                                "1"
                            )
                        }
                    if (ingredient != null) {
                        mixerStationItemList.find {
                            it.id == ingredient.fkIngredientMixer && station.type.equals(
                                "1"
                            )
                        }!!.qty = ingredient.mixerQuantValue
                    } else {
                        if (parentChildMap.isNotEmpty()) {
                            for ((originalId, stationId) in parentChildMap) {
                                if (stationId == station.ingredient) {
                                    val ingredient1 =
                                        recipeModel.curatedMixersBaseModels.find {
                                            it.fkIngredientMixer == originalId && station.type.equals(
                                                "1"
                                            )
                                        }
                                    if (ingredient1 != null) {
                                        mixerStationItemList.find { it.id == stationId && station.type == "1" }
                                            ?.let { item ->
                                                item.qty = String.format(
                                                    "%.2f",
                                                    item.qty + ingredient1.mixerQuantValue
                                                ).toDouble()
                                            }
                                    }
                                }
                            }
                        }

                    }
                }
            }

            if (liquorStationItemList.isNotEmpty() || mixerStationItemList.isNotEmpty()) {
                if (liquorStationItemList.isNotEmpty()) {
                    bothSelectedStationItemList.addAll(liquorStationItemList)
                }
                if (mixerStationItemList.isNotEmpty()) {
                    bothSelectedStationItemList.addAll(mixerStationItemList)
                }
            }

            if (bothSelectedStationItemList.isNotEmpty()) {
                placeHolderTextView.visibility = View.GONE
                stationCreateRv.visibility = View.VISIBLE
                bottomOptionLayout.visibility = View.VISIBLE

                val readyAdapter =
                    SelectedBottomLiquorAndMixerAdapter(
                        bothSelectedStationItemList,
                        requireActivity(),
                        this
                    )
                stationCreateRv.layoutManager =
                    LinearLayoutManager(requireActivity(), LinearLayoutManager.VERTICAL, false)
                stationCreateRv.adapter = readyAdapter

            } else {
                placeHolderTextView.visibility = View.VISIBLE
                stationCreateRv.visibility = View.GONE
                bottomOptionLayout.visibility = View.GONE
            }

            craftTv.setOnClickListener {
                if (BluetoothService.mBindedService != null && BluetoothService.mBindedService!!.btConnect) {
                    if (BarsysApplication.whichDeviceSelect == Constants.IS_BARSYS_360) {
                        if (checkPerishableIngredientsInStationsDialog()) {
                            return@setOnClickListener
                        }
                    }

                    if (bothSelectedStationItemList.isNotEmpty()) {
                        val filteredLiquorStationItemList =
                            liquorStationItemList.filter { it.qty > 0 } as ArrayList<LiquorAndMixerItemModel>
                        val filteredMixerStationItemList =
                            mixerStationItemList.filter { it.qty > 0 } as ArrayList<LiquorAndMixerItemModel>

                        var isLiqueurQuantityLow = false
                        var isMixerQuantityLow = false
                        val stationList =
                            AppDatabase.getDatabase(requireContext())?.stationDao()?.all
                        if (!stationList.isNullOrEmpty() && (filteredLiquorStationItemList.isNotEmpty() ||
                                    filteredMixerStationItemList.isNotEmpty())
                        ) {
                            for (item in stationList) {
                                for (lq in filteredLiquorStationItemList) {
                                    if (item.quentity < lq.qty && item.ingredient == lq.id) {
                                        isLiqueurQuantityLow = true
                                        break
                                    }
                                }
                                for (lq in filteredMixerStationItemList) {
                                    if (item.quentity < lq.qty && item.ingredient == lq.id) {
                                        isMixerQuantityLow = true
                                        break
                                    }
                                }
                            }
                            if (isMixerQuantityLow || isLiqueurQuantityLow) {
                                (activity as BaseActivity).showToast(getString(R.string.str_ingredients_quantity_not_much_available_into_station))
                                return@setOnClickListener
                            }
                        }

                        if ((filteredLiquorStationItemList.isNotEmpty() ||
                                    filteredMixerStationItemList.isNotEmpty()) &&
                            !Constants.checkQuantities(filteredLiquorStationItemList)
                            && !Constants.checkQuantities(filteredMixerStationItemList)
                        ) {
                            var isLiquorQtyAvailable = false
                            var isMixerQtyAvailable = false
                            if (liquorStationItemList.isNotEmpty()) {
                                for (station in liquorStationItemList) {
                                    if (isFromRecipeDetails && parentChildMap.isNotEmpty()) {
                                        isLiquorQtyAvailable =
                                            Constants.isStationQtyInCustomListParentCheck(
                                                stationModelList as ArrayList<StationModel>,
                                                station,
                                                parentChildMap,
                                                "0"
                                            )
                                    } else {
                                        isLiquorQtyAvailable = Constants.isStationQtyInCustomList(
                                            stationModelList as ArrayList<StationModel>,
                                            station,
                                            isLiquorQtyAvailable,
                                            "0"
                                        )
                                    }

                                    if (!isLiquorQtyAvailable) {
                                        break
                                    }
                                }
                            } else {
                                isLiquorQtyAvailable = true
                            }
                            if (mixerStationItemList.isNotEmpty()) {
                                for (station in mixerStationItemList) {
                                    if (isFromRecipeDetails && parentChildMap.isNotEmpty()) {
                                        isMixerQtyAvailable =
                                            Constants.isStationQtyInCustomListParentCheck(
                                                stationModelList as ArrayList<StationModel>,
                                                station,
                                                parentChildMap,
                                                "1"
                                            )
                                    } else {
                                        isMixerQtyAvailable = Constants.isStationQtyInCustomList(
                                            stationModelList as ArrayList<StationModel>,
                                            station,
                                            isLiquorQtyAvailable,
                                            "1"
                                        )
                                    }

                                    if (!isMixerQtyAvailable) {
                                        break
                                    }
                                }
                            } else {
                                isMixerQtyAvailable = true
                            }
                            if (isLiquorQtyAvailable && isMixerQtyAvailable) {
                                val filteredLiquorStationItemList =
                                    liquorStationItemList.filter { it.qty > 0 } as ArrayList<LiquorAndMixerItemModel>
                                val filteredMixerStationItemList =
                                    mixerStationItemList.filter { it.qty > 0 } as ArrayList<LiquorAndMixerItemModel>


                                val intent = Intent(requireActivity(), PouringActivity::class.java)
                                intent.putExtra("liquorItemList", filteredLiquorStationItemList)
                                intent.putExtra("mixerItemList", filteredMixerStationItemList)
                                intent.putExtra("recipeId", 0)

                                if (isFromRecipeDetails) {
                                    intent.putExtra("isFromParentChildCheck", true)
                                    intent.putExtra("parentChildMapJson", parentChildMapJson)
                                }
                                startActivity(intent)
                            } else {
                                Commons.showMessage(
                                    context,
                                    requireContext().resources.getString(R.string.str_ingredients_quantity_not_much_available_into_station)
                                )
                            }
                        } else {
                            val isMlSelect = Config.getPrefBooleanDefTrue(Constants.isMlSelect)
                            if (isMlSelect) {
                                Commons.showMessage(
                                    context,
                                    requireContext().resources.getString(R.string.str_enter_quantity_6ml_or_above)
                                )
                            } else {
                                Commons.showMessage(
                                    context,
                                    requireContext().resources.getString(R.string.str_enter_quantity_0_20_oz_or_above)
                                )
                            }
                        }
                    } else {
                        Commons.showMessage(
                            context,
                            requireContext().resources.getString(R.string.str_please_select_item)
                        )
                    }
                } else {
                    Toast.makeText(
                        requireContext(),
                        requireContext().resources.getString(R.string.str_device_not_connected),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
            saveTv.setOnClickListener {
                if (bothSelectedStationItemList.isNotEmpty()) {
                    val filteredLiquorStationItemList =
                        liquorStationItemList.filter { it.qty > 0 } as ArrayList<LiquorAndMixerItemModel>
                    val filteredMixerStationItemList =
                        mixerStationItemList.filter { it.qty > 0 } as ArrayList<LiquorAndMixerItemModel>

                    if ((filteredLiquorStationItemList.isNotEmpty() ||
                                filteredMixerStationItemList.isNotEmpty()) &&
                        !Constants.checkQuantities(filteredLiquorStationItemList)
                        && !Constants.checkQuantities(filteredMixerStationItemList)
                    ) {
                        val intent = Intent(requireActivity(), SaveDrinkActivity::class.java)
                        intent.putExtra("liquorItemList", filteredLiquorStationItemList)
                        intent.putExtra("mixerItemList", filteredMixerStationItemList)
                        if (isFromRecipeDetails) {
                            intent.putExtra("fromRecipeDetails", true)
                            intent.putExtra("isCustom", isCustom)
                            intent.putExtra("recipeId", recipeId)
                        }
                        requireActivity().startActivityForResult(intent, 111)
                    } else {
                        val isMlSelect = Config.getPrefBooleanDefTrue(Constants.isMlSelect)
                        if (isMlSelect) {
                            Commons.showMessage(
                                context,
                                requireContext().resources.getString(R.string.str_enter_quantity_6ml_or_above)
                            )
                        } else {
                            Commons.showMessage(
                                context,
                                requireContext().resources.getString(R.string.str_enter_quantity_0_20_oz_or_above)
                            )
                        }

                    }

                } else {
                    Commons.showMessage(
                        context,
                        requireContext().resources.getString(R.string.str_please_select_item)
                    )
                }
            }
        } else {
            stationCreateLayout.visibility = View.GONE
            myBarCreateLayout.visibility = View.VISIBLE
            mainBGLayout.setBackgroundDrawable(requireContext().resources.getDrawable(R.drawable.barsys_coaster_main_bg))

            if (liquorItemList.isEmpty() && mixerItemList.isEmpty()) {
                bottomViewRelativeLayout.visibility = View.GONE
            } else {
                bottomViewRelativeLayout.visibility = View.VISIBLE
            }
        }

    }


    fun addRecipeData(recipeId: Int, isCustom: Boolean) {
        isFromRecipeDetails = true
        this.recipeId = recipeId
        this.isCustom = isCustom
        if (isCustom) {
            var recipeModel = RecipeModel()

            val mixers: ArrayList<CuratedMixersBaseModel> = ArrayList()

            val userCuratedMixersBaseModels =
                AppDatabase.getDatabase(requireContext())?.userCuratedMixerBaseDao()
                    ?.getAll(recipeId)

            for (mixer in userCuratedMixersBaseModels!!) {
                val curatedMixer = CuratedMixersBaseModel()
                curatedMixer.id = mixer.id
                curatedMixer.mixerQuantValue = mixer.mixerQuantValue
                curatedMixer.mixerQuantMetric = mixer.mixerQuantMetric
                curatedMixer.fkIngredientMixer = mixer.fkIngredientMixer
                curatedMixer.fkNewIngredientMixer = mixer.fkNewIngredientMixer
                curatedMixer.name = mixer.name
                mixers.add(curatedMixer)
            }
            recipeModel.curatedMixersBaseModels = mixers

            val bases: ArrayList<CuratedIngredientsBaseModel> = ArrayList()

            val userCuratedIngredientsBaseModel =
                AppDatabase.getDatabase(requireContext())?.userCuratedIngredientsBaseDao()
                    ?.getAll(recipeId)

            for (mixer in userCuratedIngredientsBaseModel!!) {
                val curatedMixer = CuratedIngredientsBaseModel()
                curatedMixer.id = mixer.id
                curatedMixer.baseQuantValue = mixer.baseQuantValue!!.toDouble()
                curatedMixer.fkIngredientBase = mixer.fkIngredientBase
                curatedMixer.fkNewIngredientBase = mixer.fkNewIngredientBase
                curatedMixer.name = mixer.name
                bases.add(curatedMixer)
            }
            recipeModel.curatedIngredientsBaseModels = bases

            setRecipeModelData(recipeModel)
        } else {
            var recipeModel =
                AppDatabase.getDatabase(requireContext())?.recipeDao()?.getFromId(recipeId)
            if (recipeModel != null) {
                recipeModel = Config.getRecipe(requireContext(), recipeModel)
                recipeModel.curatedIngredientsGarnishModels =
                    AppDatabase.getDatabase(requireContext())?.curatedIngredientsGarnishDao()
                        ?.getAll(recipeId) as ArrayList<CuratedIngredientsGarnishModel>

                setRecipeModelData(recipeModel)

            }
        }

    }

    private fun checkPerishableIngredientsInStationsDialog(): Boolean {
        val stationsList = AppDatabase.getDatabase(requireContext())?.stationDao()?.all
        if (stationsList!!.isNotEmpty()) {
            var perishableIngredient = false
            for (stationItem in stationsList) {
                val perishable =
                    AppDatabase.getDatabase(requireContext())?.buParentIngredientDao()
                        ?.getPerishableById(stationItem.ingredient)
                stationItem.perishable = perishable
                if (stationItem.perishable!!) {
                    val timeStamp = stationItem.updated
                    val millisUpdated = Config.getMillisFromTimeStamp(timeStamp)
                    val currentTimeMillis = Config.getCurrentMillisForUTC()
                    if (millisUpdated < currentTimeMillis) {
                        perishableIngredient = true
                    }
                    break
                }
            }
            if (perishableIngredient) {
                PerishableIngredientsAvailableDialog(requireContext(), stationsList)
                perishableIngredient = false
                return true
            }
        }
        return false
    }

    fun customizeRecipe360Data(parentChildMapJson: String?, recipeId: Int?, isCustom: Boolean?) {
        val gson = Gson()
        val type = object : TypeToken<HashMap<Int, Int>>() {}.type
        if (!parentChildMapJson.isNullOrEmpty()) {
            this.parentChildMapJson = parentChildMapJson
            parentChildMap = gson.fromJson(parentChildMapJson, type)
        }

        isFromParentChildCheck = true
        isFromRecipeDetails = true
        this.recipeId = recipeId!!
        this.isCustom = isCustom!!

        if (isCustom) {
            var recipeModel = RecipeModel()

            val mixers: ArrayList<CuratedMixersBaseModel> = ArrayList()

            val userCuratedMixersBaseModels =
                AppDatabase.getDatabase(requireContext())?.userCuratedMixerBaseDao()
                    ?.getAll(recipeId)

            for (mixer in userCuratedMixersBaseModels!!) {
                val curatedMixer = CuratedMixersBaseModel()
                curatedMixer.id = mixer.id
                curatedMixer.mixerQuantValue = mixer.mixerQuantValue
                curatedMixer.mixerQuantMetric = mixer.mixerQuantMetric
                curatedMixer.fkIngredientMixer = mixer.fkIngredientMixer
                curatedMixer.fkNewIngredientMixer = mixer.fkNewIngredientMixer
                curatedMixer.name = mixer.name
                mixers.add(curatedMixer)
            }
            recipeModel.curatedMixersBaseModels = mixers

            val bases: ArrayList<CuratedIngredientsBaseModel> = ArrayList()

            val userCuratedIngredientsBaseModel =
                AppDatabase.getDatabase(requireContext())?.userCuratedIngredientsBaseDao()
                    ?.getAll(recipeId)

            for (mixer in userCuratedIngredientsBaseModel!!) {
                val curatedMixer = CuratedIngredientsBaseModel()
                curatedMixer.id = mixer.id
                curatedMixer.baseQuantValue = mixer.baseQuantValue!!.toDouble()
                curatedMixer.fkIngredientBase = mixer.fkIngredientBase
                curatedMixer.fkNewIngredientBase = mixer.fkNewIngredientBase
                curatedMixer.name = mixer.name
                bases.add(curatedMixer)
            }
            recipeModel.curatedIngredientsBaseModels = bases
            setStationData(recipeModel)

        } else {
            var recipeModel =
                AppDatabase.getDatabase(requireContext())?.recipeDao()?.getFromId(recipeId)
            if (recipeModel != null) {
                recipeModel = Config.getRecipe(requireContext(), recipeModel)
                recipeModel.curatedIngredientsGarnishModels =
                    AppDatabase.getDatabase(requireContext())?.curatedIngredientsGarnishDao()
                        ?.getAll(recipeId) as ArrayList<CuratedIngredientsGarnishModel>
                setStationData(recipeModel)
            }
        }
    }

    private fun setRecipeModelData(recipeModel: RecipeModel) {

        liquorItemList.clear()
        mixerItemList.clear()

        for (rM in recipeModel.curatedIngredientsBaseModels) {
            liquorItemList.add(
                LiquorAndMixerItemModel(
                    rM.name,
                    "",
                    false,
                    "",
                    rM.baseQuantValue,
                    rM.fkIngredientBase,
                    0,
                    0
                )
            )
        }
        /* for (rM in recipeModel.curatedIngredientsGarnishModels) {
             val name = AppDatabase.getDatabase(requireContext())?.garnishDao()
                 ?.getNameById(rM.fkIngredientGarnish)
             val garnishData = LiquorAndMixerItemModel(
                 name, "", false, "",
                 rM.garnishQuantValue, rM.fkIngredientGarnish,
                 0,
                 rM.requiredExtra
             )
             if (rM.requiredExtra == 1) {
                 additionalIngredientsItemList.add(garnishData)
             } else {
                 garnishItemList.add(garnishData)
             }
         }*/
        for (rM in recipeModel.curatedMixersBaseModels) {
            mixerItemList.add(
                LiquorAndMixerItemModel(
                    rM.name,
                    "",
                    false,
                    "",
                    rM.mixerQuantValue,
                    rM.fkIngredientMixer,
                    0,
                    0
                )
            )
        }

        liqourButtonTv.performClick()

        if (liquorItemList.isEmpty() && mixerItemList.isEmpty()) {
            bottomViewRelativeLayout.visibility = View.GONE
        } else {
            bottomViewRelativeLayout.visibility = View.VISIBLE
        }

    }

    override fun setQuantity(position: Int, qty: Double) {
        var isMlSelect = Config.getPrefBooleanDefTrue(Constants.isMlSelect)
        bothSelectedStationItemList[position].qty = qty
        liquorStationItemList.filter {
            it.id == bothSelectedStationItemList[position].id && it.title.equals(
                bothSelectedStationItemList[position].title
            )
        }
            .map {
                it.qty =
                    if (isMlSelect) bothSelectedStationItemList[position].qty else Constants.getMLFromOz(
                        bothSelectedStationItemList[position].qty
                    )
            }
        mixerStationItemList.filter {
            it.id == bothSelectedStationItemList[position].id && it.title.equals(
                bothSelectedStationItemList[position].title
            )
        }
            .map {
                it.qty =
                    if (isMlSelect) bothSelectedStationItemList[position].qty else Constants.getMLFromOz(
                        bothSelectedStationItemList[position].qty
                    )
            }
    }
}