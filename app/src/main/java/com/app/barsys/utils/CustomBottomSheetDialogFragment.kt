package com.app.barsys.utils

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.TextView
import androidx.coordinatorlayout.widget.CoordinatorLayout
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.activities.EnterDrinkActivity
import com.app.barsys.adapter.SelectedBottomLiquorAndMixerAdapter
import com.app.barsys.fragments.CreateFragment
import com.app.barsys.models.LiquorAndMixerItemModel
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

class CustomBottomSheetDialogFragment : BottomSheetDialogFragment {

    private lateinit var createFragment: CreateFragment
    constructor()

    constructor(createFragment: CreateFragment){
        this.createFragment = createFragment
    }

    private lateinit var bottomSheetRv: RecyclerView
    private lateinit var saveTv: TextView
    private lateinit var craftTv: TextView

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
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

        val itemList = ArrayList<LiquorAndMixerItemModel>()
        itemList.add(LiquorAndMixerItemModel("Patron XO Cafe Liqueur", "", false, "", 0.50))
        itemList.add(LiquorAndMixerItemModel("Patron XO Cafe Liqueur", "", false, "", 0.75))

        val readyAdapter = SelectedBottomLiquorAndMixerAdapter(itemList, requireActivity())
        bottomSheetRv.layoutManager = LinearLayoutManager(requireActivity(), LinearLayoutManager.VERTICAL, false)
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
        }

        saveTv.setOnClickListener {
            dialog?.dismiss()
            val intent = Intent(requireActivity(), EnterDrinkActivity::class.java)
            startActivity(intent)
        }
    }

    override fun getTheme(): Int {
        return R.style.AppBottomSheetDialogTheme
    }
}