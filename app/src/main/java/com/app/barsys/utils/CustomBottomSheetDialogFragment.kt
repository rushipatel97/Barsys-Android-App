package com.app.barsys.utils

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.coordinatorlayout.widget.CoordinatorLayout
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.activities.PouringActivity
import com.app.barsys.activities.SaveDrinkActivity
import com.app.barsys.adapter.SelectedBottomLiquorAndMixerAdapter
import com.app.barsys.fragments.CreateFragment
import com.app.barsys.models.LiquorAndMixerItemModel
import com.app.barsys.services.BluetoothService
import com.app.barsys.utils.Constants.checkQuantities
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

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

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_bottom_sheet, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        bottomSheetRv = view.findViewById(R.id.bottomSheetRv)
        saveTv = view.findViewById(R.id.saveTv)
        craftTv = view.findViewById(R.id.craftTv)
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
                    bottomSheet.layoutParams as CoordinatorLayout.LayoutParams
                    val behavior = BottomSheetBehavior.from(bottomSheet)
                    //behavior.peekHeight = 200
                }
            true
        }

        dialog?.setOnDismissListener {
            createFragment.bottomViewRelativeLayout.visibility = View.VISIBLE
            updateList.updateQty(liquorItemList, mixerItemList)
        }

        craftTv.setOnClickListener {
            if (BluetoothService.mBindedService != null && BluetoothService.mBindedService!!.btConnect) {
                if (bothSelectedItemList.isNotEmpty()) {
                    if (!checkQuantities(bothSelectedItemList)) {
                        dialog?.dismiss()
                        val intent = Intent(requireActivity(), PouringActivity::class.java)
                        intent.putExtra("liquorItemList", liquorItemList)
                        intent.putExtra("mixerItemList", mixerItemList)
                        intent.putExtra("recipeId", 0)
                        startActivity(intent)
                    } else {
                        var isMlSelect = Config.getPrefBooleanDefTrue(Constants.isMlSelect)
                        if (isMlSelect) {
                            Commons.showMessage(
                                context,
                                requireContext().resources.getString(R.string.str_enter_quantity_5ml_or_above)
                            )
                        } else {
                            Commons.showMessage(
                                context,
                                requireContext().resources.getString(R.string.str_enter_quantity_0_2_oz_or_above)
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
            if (bothSelectedItemList.isNotEmpty()) {
                if (!checkQuantities(bothSelectedItemList)) {
                    dialog?.dismiss()
                    val intent = Intent(requireActivity(), SaveDrinkActivity::class.java)
                    intent.putExtra("liquorItemList", liquorItemList)
                    intent.putExtra("mixerItemList", mixerItemList)
                    if (isFromRecipeDetails) {
                        intent.putExtra("fromRecipeDetails", true)
                        intent.putExtra("isCustom", isCustom)
                        intent.putExtra("recipeId", recipeId)
                    }
                    requireActivity().startActivityForResult(intent, 111)
                } else {
                    var isMlSelect = Config.getPrefBooleanDefTrue(Constants.isMlSelect)
                    if (isMlSelect) {
                        Commons.showMessage(
                            context,
                            requireContext().resources.getString(R.string.str_enter_quantity_5ml_or_above)
                        )
                    } else {
                        Commons.showMessage(
                            context,
                            requireContext().resources.getString(R.string.str_enter_quantity_0_2_oz_or_above)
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