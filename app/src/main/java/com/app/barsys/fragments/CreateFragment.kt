package com.app.barsys.fragments

import android.app.Activity
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.activities.AddLiquorAndMixerActivity
import com.app.barsys.activities.HomeActivity
import com.app.barsys.activities.MyFavoritesActivity
import com.app.barsys.adapter.SelectedLiquorAndMixerAdapter
import com.app.barsys.database.AppDatabase
import com.app.barsys.models.CuratedIngredientsBaseModel
import com.app.barsys.models.CuratedIngredientsGarnishModel
import com.app.barsys.models.CuratedMixersBaseModel
import com.app.barsys.models.LiquorAndMixerItemModel
import com.app.barsys.models.RecipeModel
import com.app.barsys.utils.Commons
import com.app.barsys.utils.Config
import com.app.barsys.utils.Constants
import com.app.barsys.utils.Constants.isLiquorOrMixerItemInList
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
    private var recipeId = 0
    var isMlSelect = true
    var isFromRecipeDetails = false
    var isCustom = false
    var isSelectedMl = true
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
        } else {
            itemCountTv.text = "(" + mixerItemList.size + ")"
            singleItemSelectRv.visibility = View.GONE
            resetData()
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

        isMlSelect = Config.getPrefBooleanDefTrue(Constants.isMlSelect)
        isSelectedMl = isMlSelect
        isFromRecipeDetails = false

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
                if (isLiquorSelect) {
                    val isLiquorExist = isLiquorOrMixerItemInList(liquorItemList, item)
                    if (isLiquorExist) {
                        Commons.showMessage(context, "Liquor already in list")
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
                            item.isCustom
                        )
                    )
                    setLiquorData()
                } else {
                    val isMixerExist = isLiquorOrMixerItemInList(mixerItemList, item)
                    if (isMixerExist) {
                        Commons.showMessage(context, "Mixer already in list")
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

        var isMlSelect = Config.getPrefBooleanDefTrue(Constants.isMlSelect)

        if (isSelectedMl != isMlSelect) {
            isSelectedMl = isMlSelect
            liqourButtonTv.performClick()
        }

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
            }
        } else {
            if (isLiquorSelect) {
                var isMlSelect = Config.getPrefBooleanDefTrue(Constants.isMlSelect)
                if (!isMlSelect) {
                    liquorItemList[position].qty = Constants.getMLFromOz(qty)
                } else {
                    liquorItemList[position].qty = qty
                }

            } else {
                var isMlSelect = Config.getPrefBooleanDefTrue(Constants.isMlSelect)
                if (!isMlSelect) {
                    mixerItemList[position].qty = Constants.getMLFromOz(qty)
                } else {
                    mixerItemList[position].qty = qty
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
                        item.qty = matchedItem.qty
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
                curatedMixer.fkIngredientBase = mixer.fkIngredientBase!!
                curatedMixer.fkNewIngredientBase = mixer.fkNewIngredientBase!!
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
}