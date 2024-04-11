package com.app.barsys.fragments

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.activities.AddLiquorAndMixerActivity
import com.app.barsys.adapter.SelectedLiquorAndMixerAdapter
import com.app.barsys.models.LiquorAndMixerItemModel
import com.app.barsys.utils.CustomBottomSheetDialogFragment

class CreateFragment : Fragment() {

    private lateinit var liqourButtonTv: TextView
    private lateinit var mixerButtonTv: TextView
    private lateinit var selectionTextTv: TextView
    private lateinit var itemCountTv: TextView
    private lateinit var addItemLayout: RelativeLayout
    private lateinit var singleItemSelectRv: RecyclerView
    lateinit var bottomViewRelativeLayout: RelativeLayout
    private var isLiquorSelect = true
    private lateinit var bottomSheetFragment: CustomBottomSheetDialogFragment
    private var currentTime = 0L
    private lateinit var readyAdapter : SelectedLiquorAndMixerAdapter
    private var itemList = ArrayList<LiquorAndMixerItemModel>()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_create, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        init(view)
        setData()
    }

    private fun setData() {
        readyAdapter = SelectedLiquorAndMixerAdapter(itemList, requireActivity())
        itemCountTv.text = "(" + itemList.size + ")"
        singleItemSelectRv.layoutManager = LinearLayoutManager(requireActivity(), LinearLayoutManager.VERTICAL, false)
        singleItemSelectRv.adapter = readyAdapter
        singleItemSelectRv.onFlingListener = null
    }

    private fun init(view: View) {
        liqourButtonTv = view.findViewById(R.id.liqourButtonTv)
        mixerButtonTv = view.findViewById(R.id.mixerButtonTv)
        addItemLayout = view.findViewById(R.id.addItemLayout)
        selectionTextTv = view.findViewById(R.id.selectionTextTv)
        itemCountTv = view.findViewById(R.id.itemCountTv)
        singleItemSelectRv = view.findViewById(R.id.singleItemSelectRv)
        bottomViewRelativeLayout = view.findViewById(R.id.bottomViewRelativeLayout)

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
            startActivityForResult(intent, 111)
        }

        bottomViewRelativeLayout.setOnTouchListener { view, motionEvent ->

            if((currentTime + 3000) < System.currentTimeMillis()){
                currentTime = System.currentTimeMillis()

                bottomViewRelativeLayout.visibility = View.GONE
                bottomSheetFragment = CustomBottomSheetDialogFragment(this)
                bottomSheetFragment.show(requireFragmentManager(), bottomSheetFragment.tag)
                return@setOnTouchListener true
            }
            return@setOnTouchListener false
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 111 && resultCode == Activity.RESULT_OK) {
            if (isLiquorSelect) {
                var item : LiquorAndMixerItemModel = data?.getSerializableExtra("item") as LiquorAndMixerItemModel
                itemList.add(LiquorAndMixerItemModel(item.title, "", false, "", item.qty))
            }
        }
    }
}