package com.app.barsys.fragments

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.coordinatorlayout.widget.CoordinatorLayout
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.activities.AddLiquorAndMixerActivity
import com.app.barsys.adapter.SelectedLiquorAndMixerAdapter
import com.app.barsys.models.LiquorAndMixerItemModel
import com.app.barsys.utils.CustomBottomSheetDialogFragment
import com.google.android.material.bottomsheet.BottomSheetBehavior

class CreateFragment : Fragment() {
    lateinit var like_img: ImageView
    lateinit var liqourButtonTv: TextView
    lateinit var mixerButtonTv: TextView
    lateinit var selectionTextTv: TextView
    lateinit var itemCountTv: TextView
    lateinit var addItemLayout: RelativeLayout
    lateinit var singleItemSelectRv: RecyclerView
    var isLike = false
    var isLiquorSelect = true
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_create, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        init(view)
        setData()

    }

    private fun setData() {
        var itemList = ArrayList<LiquorAndMixerItemModel>()
        itemList.add(LiquorAndMixerItemModel("Patron XO Cafe Liqueur", "", false, "", 0.50))
        val readyAdapter = SelectedLiquorAndMixerAdapter(itemList, requireActivity())
        val layoutManager =
            LinearLayoutManager(requireActivity(), LinearLayoutManager.VERTICAL, false)
        itemCountTv.text = "(" + itemList.size + ")"
        singleItemSelectRv.setLayoutManager(layoutManager)

        singleItemSelectRv.setAdapter(readyAdapter)
        singleItemSelectRv.setOnFlingListener(null)

    }

    private fun init(view: View) {
        like_img = view.findViewById(R.id.like_img)
        liqourButtonTv = view.findViewById(R.id.liqourButtonTv)
        mixerButtonTv = view.findViewById(R.id.mixerButtonTv)
        addItemLayout = view.findViewById(R.id.addItemLayout)
        selectionTextTv = view.findViewById(R.id.selectionTextTv)
        itemCountTv = view.findViewById(R.id.itemCountTv)
        singleItemSelectRv = view.findViewById(R.id.singleItemSelectRv)


        like_img.setOnClickListener {
            isLike = !isLike
            if (isLike) {
                like_img.setImageResource(R.drawable.heart_create_red)
            } else {
                like_img.setImageResource(R.drawable.heart_create)
            }
        }
        liqourButtonTv.setOnClickListener {
            mixerButtonTv.setBackgroundDrawable(resources.getDrawable(R.drawable.capsule_shape_round_corner_16))

            liqourButtonTv.setBackgroundDrawable(resources.getDrawable(R.drawable.capsule_shape_gray_fill_round_corner_16))
            isLiquorSelect = true
            selectionTextTv.text = "Add Liquor"
        }
        mixerButtonTv.setOnClickListener {
            mixerButtonTv.setBackgroundDrawable(resources.getDrawable(R.drawable.capsule_shape_gray_fill_round_corner_16))

            liqourButtonTv.setBackgroundDrawable(resources.getDrawable(R.drawable.capsule_shape_round_corner_16))
            isLiquorSelect = false
            selectionTextTv.text = "Add Mixer"
        }
        addItemLayout.setOnClickListener {
            val intent = Intent(context, AddLiquorAndMixerActivity::class.java)
            intent.putExtra("isLiquorSelect", isLiquorSelect)
            startActivity(intent)
        }
    }

    override fun setMenuVisibility(menuVisible: Boolean) {
        super.setMenuVisibility(menuVisible)
        val bottomSheetFragment = CustomBottomSheetDialogFragment()

        if (menuVisible) {
            bottomSheetFragment.show(requireFragmentManager(), bottomSheetFragment.tag)
        } else {
            //bottomSheetFragment.dismiss()
        }
    }

}