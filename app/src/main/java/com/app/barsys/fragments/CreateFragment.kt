package com.app.barsys.fragments

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.activities.AddLiquorAndMixerActivity
import com.app.barsys.activities.HomeActivity
import com.app.barsys.activities.MyFavoritesActivity
import com.app.barsys.adapter.SelectedLiquorAndMixerAdapter
import com.app.barsys.models.LiquorAndMixerItemModel
import com.app.barsys.utils.Config
import com.app.barsys.utils.Constants
import com.app.barsys.utils.CustomBottomSheetDialogFragment

class CreateFragment : Fragment(), SelectedLiquorAndMixerAdapter.UpdateQuantity,
    CustomBottomSheetDialogFragment.UpdateList {

    private lateinit var liqourButtonTv: TextView
    private lateinit var mixerButtonTv: TextView
    private lateinit var selectionTextTv: TextView
    private lateinit var itemTotalQtyTextTv: TextView
    private lateinit var itemCountTv: TextView
    private lateinit var userImg: ImageView
    private lateinit var addItemLayout: RelativeLayout
    private lateinit var singleItemSelectRv: RecyclerView
    lateinit var bottomViewRelativeLayout: RelativeLayout
    private var isLiquorSelect = true
    private var bottomSheetFragment: CustomBottomSheetDialogFragment? = null
    private var currentTime = 0L
    private var liquorAdapter: SelectedLiquorAndMixerAdapter? = null
    private var mixerAdapter: SelectedLiquorAndMixerAdapter? = null
    private var liquorItemList = ArrayList<LiquorAndMixerItemModel>()
    private var mixerItemList = ArrayList<LiquorAndMixerItemModel>()
    private var bothSelectedItemList = ArrayList<LiquorAndMixerItemModel>()
    private lateinit var likeImg: ImageView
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
    }

    private fun setLiquorData() {
        if (liquorItemList.size > 0) {
            singleItemSelectRv.visibility = View.VISIBLE
            liquorAdapter = SelectedLiquorAndMixerAdapter(liquorItemList, requireActivity(), this)
            itemCountTv.text = "(" + liquorItemList.size + ")"
            singleItemSelectRv.layoutManager =
                LinearLayoutManager(requireActivity(), LinearLayoutManager.VERTICAL, false)
            singleItemSelectRv.adapter = liquorAdapter
            singleItemSelectRv.onFlingListener = null
        } else {
            itemCountTv.text = "(" + liquorItemList.size + ")"
            singleItemSelectRv.visibility = View.GONE
        }

    }

    private fun setMixerData() {
        if (mixerItemList.size > 0) {
            singleItemSelectRv.visibility = View.VISIBLE
            mixerAdapter = SelectedLiquorAndMixerAdapter(mixerItemList, requireActivity(), this)
            itemCountTv.text = "(" + mixerItemList.size + ")"
            singleItemSelectRv.layoutManager =
                LinearLayoutManager(requireActivity(), LinearLayoutManager.VERTICAL, false)
            singleItemSelectRv.adapter = mixerAdapter
            singleItemSelectRv.onFlingListener = null
        } else {
            itemCountTv.text = "(" + mixerItemList.size + ")"
            singleItemSelectRv.visibility = View.GONE
        }

    }

    private fun init(view: View) {
        likeImg = view.findViewById(R.id.likeImg)
        liqourButtonTv = view.findViewById(R.id.liqourButtonTv)
        mixerButtonTv = view.findViewById(R.id.mixerButtonTv)
        addItemLayout = view.findViewById(R.id.addItemLayout)
        selectionTextTv = view.findViewById(R.id.selectionTextTv)
        itemCountTv = view.findViewById(R.id.itemCountTv)
        itemTotalQtyTextTv = view.findViewById(R.id.itemTotalQtyTextTv)
        singleItemSelectRv = view.findViewById(R.id.singleItemSelectRv)
        bottomViewRelativeLayout = view.findViewById(R.id.bottomViewRelativeLayout)
        userImg = view.findViewById(R.id.userImg)
        bottomViewRelativeLayout.visibility = View.GONE

        itemTotalQtyTextTv.text =
            (if (Config.getPrefBooleanDefTrue(Constants.isMlSelect)) "ml" else "oz")

        liqourButtonTv.setOnClickListener {
            mixerButtonTv.setBackgroundDrawable(resources.getDrawable(R.drawable.capsule_shape_round_corner_16))

            liqourButtonTv.setBackgroundDrawable(resources.getDrawable(R.drawable.capsule_shape_gray_fill_round_corner_16))
            isLiquorSelect = true
            selectionTextTv.text = "Add Liquor"
            setLiquorData()
        }

        mixerButtonTv.setOnClickListener {
            mixerButtonTv.setBackgroundDrawable(resources.getDrawable(R.drawable.capsule_shape_gray_fill_round_corner_16))

            liqourButtonTv.setBackgroundDrawable(resources.getDrawable(R.drawable.capsule_shape_round_corner_16))
            isLiquorSelect = false
            selectionTextTv.text = "Add Mixer"
            setMixerData()
        }

        likeImg.setOnClickListener {
            val intent = Intent(requireActivity(), MyFavoritesActivity::class.java)
            startActivity(intent)
        }

        addItemLayout.setOnClickListener {
            val intent = Intent(context, AddLiquorAndMixerActivity::class.java)
            intent.putExtra("isLiquorSelect", isLiquorSelect)
            startActivityForResult(intent, 111)
        }
        userImg.setOnClickListener {
            if (activity is HomeActivity) {
                (activity as HomeActivity).callDrawerMethod()
            }
        }

        bottomViewRelativeLayout.setOnTouchListener { view, motionEvent ->

            if ((currentTime + 3000) < System.currentTimeMillis()) {
                currentTime = System.currentTimeMillis()
                bothSelectedItemList.clear()
                bothSelectedItemList.addAll(liquorItemList)
                bothSelectedItemList.addAll(mixerItemList)
                bottomViewRelativeLayout.visibility = View.GONE
                bottomSheetFragment?.dismissAllowingStateLoss()
                bottomSheetFragment =
                    CustomBottomSheetDialogFragment(
                        this,
                        bothSelectedItemList,
                        liquorItemList,
                        mixerItemList,
                        this
                    )
                bottomSheetFragment!!.show(requireFragmentManager(), bottomSheetFragment!!.tag)

                return@setOnTouchListener true
            }
            return@setOnTouchListener false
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
                if (isLiquorSelect) {
                    liquorItemList.add(
                        LiquorAndMixerItemModel(
                            item.title,
                            "",
                            false,
                            "",
                            item.qty,
                            item.id,
                            item.brandId,
                            item.isCustom
                        )
                    )
                    setLiquorData()
                } else {
                    mixerItemList.add(
                        LiquorAndMixerItemModel(
                            item.title,
                            "",
                            false,
                            "",
                            item.qty,
                            item.id,
                            item.brandId,
                            item.isCustom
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
        itemTotalQtyTextTv.text =
            (if (Config.getPrefBooleanDefTrue(Constants.isMlSelect)) "ml" else "oz")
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
            }
        } else {
            if (isLiquorSelect) {
                liquorItemList[position].qty = qty
            } else {
                mixerItemList[position].qty = qty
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
                        item.qty = matchedItem.qty
                    }
            }
            adapter.notifyDataSetChanged()
        }
    }
}