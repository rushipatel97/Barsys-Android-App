package com.app.barsys.utils

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.coordinatorlayout.widget.CoordinatorLayout
import androidx.fragment.app.FragmentActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.activities.EnterDrinkActivity
import com.app.barsys.adapter.SelectedLiquorAndMixerAdapter
import com.app.barsys.models.LiquorAndMixerItemModel
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

class CustomBottomSheetDialogFragment() :
    BottomSheetDialogFragment() {
    lateinit var bottomSheetRv: RecyclerView
    lateinit var saveTv: TextView
    lateinit var makeTv: TextView
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_bottom_sheet, container, false)
        return view
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        bottomSheetRv = view.findViewById(R.id.bottomSheetRv)
        saveTv = view.findViewById(R.id.saveTv)
        makeTv = view.findViewById(R.id.makeTv)

    }

    override fun onStart() {
        super.onStart()

        var itemList = ArrayList<LiquorAndMixerItemModel>()
        itemList.add(LiquorAndMixerItemModel("Patron XO Cafe Liqueur", "", false, "", 0.50))
        itemList.add(LiquorAndMixerItemModel("Patron XO Cafe Liqueur", "", false, "", 0.75))
        val readyAdapter = SelectedLiquorAndMixerAdapter(itemList, requireActivity(), true)
        val layoutManager =
            LinearLayoutManager(requireActivity(), LinearLayoutManager.VERTICAL, false)

        bottomSheetRv.setLayoutManager(layoutManager)

        bottomSheetRv.setAdapter(readyAdapter)

        bottomSheetRv.viewTreeObserver.addOnPreDrawListener {
            //bottomSheetRv.viewTreeObserver.removeOnPreDrawListener(this)

            dialog?.findViewById<View>(com.google.android.material.R.id.design_bottom_sheet)
                ?.let { bottomSheet ->
                    val layoutParams = bottomSheet.layoutParams as CoordinatorLayout.LayoutParams

                    val behavior = BottomSheetBehavior.from(bottomSheet)
                    behavior.peekHeight = 200


                }

            true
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

    override fun onResume() {
        super.onResume()
        // Make the BottomSheet not hide on touch outside
    }
}