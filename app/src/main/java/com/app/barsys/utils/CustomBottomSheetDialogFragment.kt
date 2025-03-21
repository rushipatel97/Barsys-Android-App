package com.app.barsys.utils

import android.content.Intent
import android.os.Bundle
import android.util.DisplayMetrics
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.ViewOutlineProvider
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.coordinatorlayout.widget.CoordinatorLayout
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.activities.HomeActivity
import com.app.barsys.activities.PouringActivity
import com.app.barsys.activities.SaveDrinkActivity
import com.app.barsys.adapter.SelectedBottomLiquorAndMixerAdapter
import com.app.barsys.application.BarsysApplication
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.database.AppDatabase
import com.app.barsys.fragments.CreateFragment
import com.app.barsys.models.LiquorAndMixerItemModel
import com.app.barsys.services.BluetoothService
import com.app.barsys.utils.Constants.checkQuantities
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.gson.Gson
import eightbitlab.com.blurview.BlurView
import eightbitlab.com.blurview.RenderScriptBlur

class CustomBottomSheetDialogFragment : BottomSheetDialogFragment,
    SelectedBottomLiquorAndMixerAdapter.UpdateQuantity {

    private lateinit var createFragment: CreateFragment
    private var bothSelectedItemList = ArrayList<LiquorAndMixerItemModel>()
    private var mixerItemList = ArrayList<LiquorAndMixerItemModel>()
    private var liquorItemList = ArrayList<LiquorAndMixerItemModel>()
    private lateinit var updateList: UpdateList
    private var isFromRecipeDetails: Boolean = false
    private var recipeId: Int = 0
    private var isCustom = false
    private var ivBsdfClose: ImageView? = null

    constructor()

    interface UpdateList {
        fun updateQty(
            liquorItemList: ArrayList<LiquorAndMixerItemModel>,
            mixerItemList: ArrayList<LiquorAndMixerItemModel>
        )
    }

    constructor(
        createFragment: CreateFragment,
        bothSelectedItemList: ArrayList<LiquorAndMixerItemModel>,
        liquorItemList: ArrayList<LiquorAndMixerItemModel>,
        mixerItemList: ArrayList<LiquorAndMixerItemModel>,
        updateList: UpdateList,
        isFromRecipeDetails: Boolean,
        recipeId: Int,
        isCustom: Boolean
    ) {
        this.bothSelectedItemList.clear()
        this.liquorItemList.clear()
        this.mixerItemList.clear()
        this.createFragment = createFragment
        this.bothSelectedItemList = bothSelectedItemList
        this.mixerItemList = mixerItemList
        this.liquorItemList = liquorItemList
        this.updateList = updateList
        this.isFromRecipeDetails = isFromRecipeDetails
        this.recipeId = recipeId
        this.isCustom = isCustom
    }

    constructor(
        createFragment: CreateFragment,
        bothSelectedItemList: ArrayList<LiquorAndMixerItemModel>,
        liquorItemList: ArrayList<LiquorAndMixerItemModel>,
        mixerItemList: ArrayList<LiquorAndMixerItemModel>,
        updateList: UpdateList
    ) {
        this.bothSelectedItemList.clear()
        this.liquorItemList.clear()
        this.mixerItemList.clear()
        this.createFragment = createFragment
        this.bothSelectedItemList = bothSelectedItemList
        this.mixerItemList = mixerItemList
        this.liquorItemList = liquorItemList
        this.updateList = updateList
        this.isFromRecipeDetails = false
    }

    private lateinit var bottomSheetRv: RecyclerView
    private lateinit var saveTv: TextView
    private lateinit var craftTv: TextView
    private lateinit var blurView: BlurView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_bottom_sheet, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        blurView = view.findViewById(R.id.blurView)
        bottomSheetRv = view.findViewById(R.id.bottomSheetRv)
        saveTv = view.findViewById(R.id.saveTv)
        craftTv = view.findViewById(R.id.craftTv)
        ivBsdfClose = view.findViewById<ImageView>(R.id.ivBsdfClose)

        setBlurView()
    }

    private fun setBlurView() {
        val radius = 5f
        val decorView = requireActivity().window.decorView
        val rootView = decorView.findViewById<ViewGroup>(android.R.id.content)
        blurView.setupWith(rootView, RenderScriptBlur(requireContext())).setBlurRadius(radius)
        blurView.outlineProvider = ViewOutlineProvider.BACKGROUND
        blurView.clipToOutline = true
        blurView.setBlurRadius(radius)
    }

    override fun onStart() {
        super.onStart()
        val readyAdapter =
            SelectedBottomLiquorAndMixerAdapter(bothSelectedItemList, requireActivity(), this)
        bottomSheetRv.layoutManager =
            LinearLayoutManager(requireActivity(), LinearLayoutManager.VERTICAL, false)
        bottomSheetRv.adapter = readyAdapter

        bottomSheetRv.viewTreeObserver.addOnPreDrawListener {
            dialog?.findViewById<View>(com.google.android.material.R.id.design_bottom_sheet)
                ?.let { bottomSheet ->
                    val behavior = BottomSheetBehavior.from(bottomSheet)
                    val displayMetrics = DisplayMetrics()
                    requireActivity().windowManager.defaultDisplay.getMetrics(displayMetrics)
                    val screenHeight = displayMetrics.heightPixels
                    val maxHeight = 1400
                    val layoutParams = bottomSheet.layoutParams
                    layoutParams.height = maxHeight
                    bottomSheet.layoutParams = layoutParams
                    behavior.peekHeight = maxHeight
                }
            true
        }

        dialog?.setOnDismissListener {
            createFragment.bottomViewRelativeLayout.visibility = View.VISIBLE
            updateList.updateQty(liquorItemList, mixerItemList)
        }

        craftTv.setOnClickListener {
            dialog?.dismiss()
            if (BluetoothService.mBindedService != null && BluetoothService.mBindedService!!.btConnect) {
                if (BarsysApplication.whichDeviceSelect == Constants.IS_BARSYS_360) {
                    if (checkPerishableIngredientsInStationsDialog()) {
                        return@setOnClickListener
                    }
                }

                if (bothSelectedItemList.isNotEmpty()) {
                    if (!checkQuantities(bothSelectedItemList)) {
                        val intent = Intent(requireActivity(), PouringActivity::class.java)
                        intent.putExtra("liquorItemList", liquorItemList)
                        intent.putExtra("mixerItemList", mixerItemList)
                        intent.putExtra("recipeId", 0)
                        startActivity(intent)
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
                /*Toast.makeText(
                    requireContext(),
                    requireContext().resources.getString(R.string.str_device_not_connected),
                    Toast.LENGTH_SHORT
                ).show()*/
                (activity as HomeActivity).openDeviceConnectPopup()
            }
        }

        saveTv.setOnClickListener {
            dialog?.dismiss()
            if (bothSelectedItemList.isNotEmpty()) {
                if (!checkQuantities(bothSelectedItemList)) {
                    val intent = Intent(requireActivity(), SaveDrinkActivity::class.java)
                    Log.d("TAG", "onStart: ${Gson().toJson(liquorItemList)}")
                    intent.putExtra("liquorItemList", liquorItemList)
                    intent.putExtra("mixerItemList", mixerItemList)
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

        ivBsdfClose!!.setOnClickListener {
            dialog?.dismiss()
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

    override fun getTheme(): Int {
        return R.style.AppBottomSheetDialogTheme
    }

    override fun setQuantity(position: Int, qty: Double) {
        var isMlSelect = Config.getPrefBooleanDefTrue(Constants.isMlSelect)
        bothSelectedItemList[position].qty = qty
        liquorItemList.filter { it.id == bothSelectedItemList[position].id }
            .map {
                it.qty =
                    if (isMlSelect) bothSelectedItemList[position].qty else Constants.getMLFromOz(
                        bothSelectedItemList[position].qty
                    )
            }
        mixerItemList.filter { it.id == bothSelectedItemList[position].id }
            .map {
                it.qty =
                    if (isMlSelect) bothSelectedItemList[position].qty else Constants.getMLFromOz(
                        bothSelectedItemList[position].qty
                    )
            }
    }
}