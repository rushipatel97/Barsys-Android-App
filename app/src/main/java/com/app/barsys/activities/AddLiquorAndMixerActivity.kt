package com.app.barsys.activities

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.AsyncTask
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.adapter.AddLiquorMixerAdapter
import com.app.barsys.adapter.AddLiquorMixerInventoryAdapter
import com.app.barsys.application.BarsysApplication
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.database.AppDatabase
import com.app.barsys.database.GlassModel
import com.app.barsys.database.IceModel
import com.app.barsys.database.IngredientsTable
import com.app.barsys.database.MixersTable
import com.app.barsys.database.UserInventoryBaseModel
import com.app.barsys.database.UserInventoryMixerModel
import com.app.barsys.interfaces.ResponseInterface
import com.app.barsys.models.LiquorAndMixerItemModel
import com.app.barsys.utils.Constants
import com.app.barsys.utils.Constants.getFinalLiquors
import com.app.barsys.utils.Constants.getFinalMixers
import com.app.barsys.utils.Constants.isCraftScreenRedirection
import com.app.barsys.utils.MoreOptionCustomDialog
import com.app.barsys.utils.MyProgressDialog
import com.google.gson.JsonElement
import com.urbanairship.analytics.CustomEvent
import kotlin.concurrent.thread

class AddLiquorAndMixerActivity : BaseActivity(), AddLiquorMixerInventoryAdapter.AdapterCallback,
    ResponseInterface {
    private lateinit var backImg: ImageView
    private lateinit var moreIv: ImageView
    private lateinit var searchIcon: ImageView
    private lateinit var noDataFoundTv: TextView
    private lateinit var searchEditText: EditText
    private lateinit var itemRecyclerview: RecyclerView
    private lateinit var searchLayout: RelativeLayout
    private lateinit var mainBGLayout: View
    private var asyncTask: getAllIngredients? = null

    companion object {
        var isLiquorSelect = true
        var isGarnishSelect = -1
        var isIceSelect = -1
        var isFromMyBar = false
        var isZeroProof = "0"
    }

    // isGarnishSelect= 0 -> Additional Ingredients  isGarnishSelect = 1 -> Garnish
    // isIceSelect= 0 -> Glass , isIceSelect = 1 -> Ice

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_liquor_mixer)
        init()
        setData("")
    }

    private class getAllIngredients(
        private val search: String,
        private val context: Context,
        private val itemRecyclerview: RecyclerView,
        private val isLiquorSelect: Boolean,
        private val isGarnishSelect: Int,
        private val isIceSelect: Int,
        private val noDataFound: TextView,
        private val searchLayout: RelativeLayout
    ) :
        AsyncTask<Void, Void, ArrayList<LiquorAndMixerItemModel>>() {

        private var myProgressDialog: MyProgressDialog? = null
        private var search1 = ""

        init {
            if (!search.equals("", ignoreCase = true)) {
                this.search1 = "%$search%"
            }
        }

        override fun onPreExecute() {
            super.onPreExecute()

            if (search.equals("", ignoreCase = true)) {
                myProgressDialog = MyProgressDialog.show(context, "", "")
            }
        }

        override fun doInBackground(vararg voids: Void): ArrayList<LiquorAndMixerItemModel> {
            var ingredientsModels: ArrayList<IngredientsTable> = ArrayList()
            var mixersModels: ArrayList<MixersTable> = ArrayList()
            var iceModels: List<IceModel> = ArrayList()
            var glassModels: List<GlassModel> = ArrayList()
            var filterItemList: ArrayList<LiquorAndMixerItemModel> = ArrayList()

            if (isGarnishSelect == -1) {
                if (isIceSelect == -1) {
                    if (isLiquorSelect) {
                        if (search1.equals("", ignoreCase = true)) {
                            ingredientsModels.clear()
                            if (!isFromMyBar) {
                                val ingredientsList =
                                    AppDatabase.getDatabase(context)!!.ingredientsDao()!!.allBranded
                                ingredientsModels.addAll(ingredientsList)
                                val topListLiquors: List<IngredientsTable> =
                                    getFinalLiquors(context)
                                val generic = AppDatabase.getDatabase(context)!!
                                    .ingredientsDao()!!.allGeneric
                                ingredientsModels.addAll(0, generic)
                                ingredientsModels.addAll(0, topListLiquors)
                            } else {
                                val buParentIngredientsBase =
                                    AppDatabase.getDatabase(context)?.buParentIngredientDao()
                                        ?.getAllByCategoryId(1)
                                for (parentIngredient in buParentIngredientsBase!!) {
                                    ingredientsModels.add(
                                        IngredientsTable(
                                            0,
                                            parentIngredient.name,
                                            null,
                                            null,
                                            0,
                                            0,
                                            null,
                                            null,
                                            null,
                                            0,
                                            parentIngredient.id,
                                            null,
                                            0,
                                            0,
                                        )
                                    )
                                }
                            }
                        } else {
                            ingredientsModels.clear()
                            if (!isFromMyBar) {
                                val b = AppDatabase.getDatabase(context)!!.ingredientsDao()
                                    ?.getAllLimit(search1)!!
                                ingredientsModels.addAll(b)
                            } else {
                                val searchData =
                                    AppDatabase.getDatabase(context)!!.buParentIngredientDao()
                                        .getAllLimit(search1, 1)!!
                                for (search in searchData) {
                                    ingredientsModels.add(
                                        IngredientsTable(
                                            0,
                                            search.name,
                                            null,
                                            null,
                                            0,
                                            0,
                                            null,
                                            null,
                                            null,
                                            0,
                                            search.id,
                                            null,
                                            0,
                                            0
                                        )
                                    )
                                }
                            }
                        }

                        if (!isFromMyBar) {
                            for (lq in ingredientsModels) {
                                Log.d("TAG", "doInBackground: ${lq.zero_proof}")
//                                val brandName =
//                                    AppDatabase.getDatabase(context)?.ingredientsBrandDao()
//                                        ?.getBrandName(lq.brand)
                                val finalItem = LiquorAndMixerItemModel(
                                    lq.name,
                                    "Liquor",
                                    false,
                                    "",
                                    0.0,
                                    lq.id,
                                    lq.brand,
                                    lq.isCustom,
                                    zeroProof = lq.zero_proof
                                )
                                if (isZeroProof == "1") {
                                    if (lq.zero_proof == isZeroProof) {
                                        var isAlreadyInList = false
                                        for (ing in filterItemList) {
                                            if (ing.title == lq.name) {
                                                isAlreadyInList = true
                                                break
                                            }
                                        }
                                        if (!isAlreadyInList) {
                                            filterItemList.add(
                                                finalItem
                                            )
                                        }
                                    }
                                } else {
                                    filterItemList.add(
                                        finalItem
                                    )
                                }
                            }
                        } else {
                            for (lq in ingredientsModels) {
                                val finalItem = LiquorAndMixerItemModel(
                                    lq.name,
                                    "Liquor",
                                    false,
                                    "",
                                    0.0,
                                    lq.parent_ingredient_id,
                                    0,
                                    0,
                                    zeroProof = lq.zero_proof
                                )

                                filterItemList.add(
                                    finalItem
                                )
                            }
                        }
                    } else {
                        if (search1.equals("", ignoreCase = true)) {
                            mixersModels.clear()
                            if (!isFromMyBar) {
                                val m = AppDatabase.getDatabase(context)!!.mixersDao()!!.allExcept
                                mixersModels.addAll(m)
                            } else {
                                val buParentIngredientsMixer =
                                    AppDatabase.getDatabase(context)?.buParentIngredientDao()
                                        ?.getAllByCategoryId(2)
                                for (parentIngredient in buParentIngredientsMixer!!) {
                                    mixersModels.add(
                                        MixersTable(
                                            0,
                                            parentIngredient.name,
                                            null,
                                            null,
                                            0,
                                            parentIngredient.id,
                                            0,
                                            null,
                                            null,
                                            null,
                                            0
                                        )
                                    )
                                }
                            }
                        } else {
                            mixersModels.clear()
                            if (!isFromMyBar) {
                                val m = AppDatabase.getDatabase(context)!!.mixersDao()!!
                                    .getIngredientsByNames(search1)
                                mixersModels.addAll(m)
                            } else {
                                val searchData =
                                    AppDatabase.getDatabase(context)!!.buParentIngredientDao()
                                        .getAllLimit(search1, 2)!!
                                for (search in searchData) {
                                    mixersModels.add(
                                        MixersTable(
                                            0,
                                            search.name,
                                            null,
                                            null,
                                            0,
                                            search.id,
                                            0,
                                            null,
                                            null,
                                            null,
                                            0
                                        )
                                    )
                                }
                            }
                        }
                        if (!isFromMyBar) {
                            if (search.equals("", ignoreCase = true)) {
                                val topMixersLiquors: List<MixersTable> = getFinalMixers(context)
                                mixersModels.addAll(0, topMixersLiquors)
                            }
                            for (lq in mixersModels) {
                                val finalItem = LiquorAndMixerItemModel(
                                    lq.name,
                                    "Mixer",
                                    false,
                                    "",
                                    0.0,
                                    lq.id,
                                    0,
                                    lq.isCustom,
                                    zeroProof = lq.zero_proof
                                )

                                if (isZeroProof == "1") {
                                    if (lq.zero_proof == isZeroProof) {
                                        var isAlreadyInList = false
                                        for (ing in filterItemList) {
                                            if (ing.title == lq.name) {
                                                isAlreadyInList = true
                                                break
                                            }
                                        }
                                        if (!isAlreadyInList) {
                                            filterItemList.add(
                                                finalItem
                                            )
                                        }
                                    }
                                } else {
                                    filterItemList.add(
                                        finalItem
                                    )
                                }
                                /*filterItemList.add(
                                    finalItem
                                )*/
                            }
                        } else {
                            for (lq in mixersModels) {
                                val finalItem = LiquorAndMixerItemModel(
                                    lq.name,
                                    "Mixer",
                                    false,
                                    "",
                                    0.0,
                                    lq.parent_ingredient_id,
                                    0,
                                    0,
                                    zeroProof = lq.zero_proof
                                )
                                filterItemList.add(
                                    finalItem
                                )
                            }
                        }
                    }
                } else {
                    if (isIceSelect == 1) {
                        iceModels = AppDatabase.getDatabase(context)!!.iceDao()!!.all
                        for (lq in iceModels) {
                            val finalItem =
                                LiquorAndMixerItemModel(lq.iceName, "Ice", false, "", 0.0, lq.id, 0)

                            if (!search.isEmpty()) {
                                if (lq.iceName.contains(search, true)) {
                                    filterItemList.add(finalItem)
                                }
                            } else {
                                filterItemList.add(
                                    finalItem
                                )
                            }
                        }
                    } else {
                        glassModels = AppDatabase.getDatabase(context)!!.glassDao()!!.all
                        for (lq in glassModels) {
                            val finalItem =
                                LiquorAndMixerItemModel(lq.name, "Glass", false, "", 0.0, lq.id, 0)

                            if (!search.isEmpty()) {
                                if (lq.name.contains(search, true)) {
                                    filterItemList.add(finalItem)
                                }
                            } else {
                                filterItemList.add(
                                    finalItem
                                )
                            }
                        }
                    }
                }
            } else {
                if (Companion.isGarnishSelect == 1 || Companion.isGarnishSelect == 0) {
                    val garnish = AppDatabase.getDatabase(context)?.garnishDao()?.all
                    for (lq in garnish!!) {
                        val finalItem =
                            LiquorAndMixerItemModel(
                                lq.name,
                                "",
                                false,
                                "",
                                0.0,
                                lq.id,
                                0,
                                zeroProof = lq.zero_proof
                            )
                        if (!search.isEmpty()) {
                            if (lq.name.contains(search, true)) {
                                if (isZeroProof == "1") {
                                    if (lq.zero_proof == isZeroProof) {
                                        var isAlreadyInList = false
                                        for (ing in filterItemList) {
                                            if (ing.title == lq.name) {
                                                isAlreadyInList = true
                                                break
                                            }
                                        }
                                        if (!isAlreadyInList) {
                                            filterItemList.add(
                                                finalItem
                                            )
                                        }
                                    }
                                } else {
                                    filterItemList.add(
                                        finalItem
                                    )
                                }
                            }
                        } else {
                            if (isZeroProof == "1") {
                                if (lq.zero_proof == isZeroProof) {
                                    var isAlreadyInList = false
                                    for (ing in filterItemList) {
                                        if (ing.title == lq.name) {
                                            isAlreadyInList = true
                                            break
                                        }
                                    }
                                    if (!isAlreadyInList) {
                                        filterItemList.add(
                                            finalItem
                                        )
                                    }
                                }
                            } else {
                                filterItemList.add(
                                    finalItem
                                )
                            }
                            /*filterItemList.add(
                                finalItem
                            )*/
                        }
                    }
                }
            }

            return filterItemList
        }

        override fun onPostExecute(filterItemList: ArrayList<LiquorAndMixerItemModel>?) {
            super.onPostExecute(filterItemList)

            if (myProgressDialog != null && myProgressDialog!!.isShowing) {
                myProgressDialog!!.dismiss()
            }
            if (search.isEmpty()) {
                filterItemList!!.sortBy { it.title }
            } else {
                filterItemList!!.sortBy {
                    when {
                        it.title!!.startsWith(
                            search,
                            ignoreCase = true
                        ) -> -1 // Search term appears at the beginning
                        it.title!!.contains(
                            search,
                            ignoreCase = true
                        ) -> 0 // Search term appears anywhere
                        else -> 1 // Search term doesn't appear
                    }
                }
                /*filterItemList!!.sortWith(
                    compareBy(
                        { !it.title.equals(search, ignoreCase = true) },
                        { it.title })
                )*/
            }
            var currentHeaderChar = '0'

            for (model in filterItemList) {
                val titleFirstChar = model.title!!.firstOrNull()?.uppercaseChar()

                if (titleFirstChar != null /*&& titleFirstChar.isLetter()*/) {
                    if (titleFirstChar != currentHeaderChar) {
                        model.showHeader = true
                        model.firstChar = titleFirstChar.toString()
                        currentHeaderChar = titleFirstChar
                    }
                } /*else if (titleFirstChar != null && titleFirstChar.isDigit()) {
                    model.showHeader = true
                    model.firstChar = titleFirstChar.toString()
                }*/
            }
            if (isFromMyBar) {
                if (filterItemList.isNullOrEmpty()) {
                    noDataFound.visibility = View.VISIBLE
                    noDataFound.text =
                        "We’re currently unable to display the content you are looking for at the moment. Please try again shortly."
                } else {
                    noDataFound.visibility = View.GONE
                }
                val readyAdapter =
                    AddLiquorMixerInventoryAdapter(filterItemList, context, isLiquorSelect)
                val layoutManager =
                    LinearLayoutManager(context, LinearLayoutManager.VERTICAL, false)
                readyAdapter.adapterCallback = (context as AddLiquorAndMixerActivity)
                itemRecyclerview.layoutManager = layoutManager
                itemRecyclerview.adapter = readyAdapter
                itemRecyclerview.onFlingListener = null
            } else {
                if (filterItemList.isNullOrEmpty()) {
                    noDataFound.visibility = View.VISIBLE
                } else {
                    noDataFound.visibility = View.GONE
                }
                val readyAdapter =
                    AddLiquorMixerAdapter(
                        filterItemList,
                        context,
                        false,
                        isGarnishSelect,
                        isIceSelect
                    )
                val layoutManager =
                    LinearLayoutManager(context, LinearLayoutManager.VERTICAL, false)
                itemRecyclerview.layoutManager = layoutManager
                itemRecyclerview.adapter = readyAdapter
                itemRecyclerview.onFlingListener = null
            }

            /* if (isGarnishSelect == -1) {
                 if (isIceSelect == -1) {
                     if (isLiquorSelect) {
                         AnalyticsEvent().setIngredientCountFromVerticalRecyclerView(
                             itemRecyclerview, context, filterItemList,
                             null, null,
                             itemRecyclerview.layoutManager as LinearLayoutManager
                         )
                     } else {
                         AnalyticsEvent().setIngredientCountFromVerticalRecyclerView(
                             itemRecyclerview, context, null,
                             filterItemList, null,
                             itemRecyclerview.layoutManager as LinearLayoutManager
                         )
                     }
                 }

             } else {
                 if (Companion.isGarnishSelect == 1 || Companion.isGarnishSelect == 0) {
                     AnalyticsEvent().setIngredientCountFromVerticalRecyclerView(
                         itemRecyclerview, context, null,
                         null, filterItemList,
                         itemRecyclerview.layoutManager as LinearLayoutManager
                     )
                 }
             }*/
        }
    }


    private fun setData(searchTerm: String) {
        asyncTask?.let {
            if (!it.isCancelled) {
                it.cancel(true)
            }
        }

        asyncTask = getAllIngredients(
            searchTerm,
            this,
            itemRecyclerview,
            isLiquorSelect,
            isGarnishSelect,
            isIceSelect,
            noDataFoundTv,
            searchLayout
        )
        asyncTask?.execute()
    }

    private fun init() {
        registerScreenName(javaClass.simpleName)

        backImg = findViewById(R.id.back_img)
        searchEditText = findViewById(R.id.searchEditText)
        itemRecyclerview = findViewById(R.id.item_recyclerview)
        searchIcon = findViewById(R.id.searchIcon)
        moreIv = findViewById(R.id.moreIv)
        searchLayout = findViewById(R.id.searchLayout)
        noDataFoundTv = findViewById(R.id.noDataFoundTv)
        mainBGLayout = findViewById(R.id.mainBGLayout)
        isZeroProof = "0"
        isLiquorSelect = intent.getBooleanExtra("isLiquorSelect", true)
        isFromMyBar = intent.getBooleanExtra("isFromMyBar", false)
        isGarnishSelect = intent.getIntExtra("isGarnishSelect", -1)
        isIceSelect = intent.getIntExtra("isIceSelect", -1)
        if (intent != null && intent.hasExtra(Constants.isZeroProof)) {
            isZeroProof = intent.getStringExtra(Constants.isZeroProof)!!
        }

        backImg.setOnClickListener {
            finish()
        }
        moreIv.setOnClickListener {
            val customDialog = MoreOptionCustomDialog(this, moreIv)
            customDialog.show()
        }

        if (BarsysApplication.whichDeviceSelect == Constants.IS_BARSYS_360) {
            mainBGLayout.setBackgroundDrawable(resources.getDrawable(R.drawable.barsys_360_main_bg))
        } else {
            mainBGLayout.setBackgroundDrawable(resources.getDrawable(R.drawable.barsys_coaster_main_bg))
        }

        searchEditText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {

            }

            override fun onTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {
                if (p0.toString().length > 0) {
                    searchIcon.setImageResource(R.drawable.close_img)
                } else {
                    searchIcon.setImageResource(R.drawable.search_icon)
                }
                if (p0.toString().trim().length >= 3) {
                    airshipMixListSearch(searchEditText.text.toString())
                }
                setData(p0.toString())
            }

            override fun afterTextChanged(p0: Editable?) {
            }

        })
        searchIcon.setOnClickListener {
            if (searchEditText.text.isNotEmpty()) {
                searchEditText.setText("")
            }
        }
    }

    private fun airshipMixListSearch(recipeName: String) {
        thread(start = true) {
            //custom event track
            val builder =
                CustomEvent.newBuilder("searched_mixlist_by_user") //"device_connection_seen"
            builder.addProperty("recipeName", recipeName)
            val customEvent = builder.build()
            customEvent.track()
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == 111 && resultCode == RESULT_OK) {
            val isTabSelected: Int? = data?.getIntExtra("tab", 0)
            if (isTabSelected != null && isTabSelected != 0) {
                val intent = Intent()
                intent.putExtra("tab", isTabSelected)
                setResult(RESULT_OK, intent)
                finish()
                return
            }
            val item: LiquorAndMixerItemModel =
                data?.getSerializableExtra("item") as LiquorAndMixerItemModel
            val intent = Intent()
            intent.putExtra("item", item)
            intent.putExtra("isLiquorSelect", isLiquorSelect)
            intent.putExtra("isGarnishSelect", isGarnishSelect)
            intent.putExtra("isIceSelect", isIceSelect)
            setResult(RESULT_OK, intent)
            finish()
        }
    }

    override fun onResultSelected(resultCode: Int, data: LiquorAndMixerItemModel?) {
        val resultIntent = Intent()
        resultIntent.putExtra("data", data)
        resultIntent.putExtra("isLiquorSelect", isLiquorSelect)
        setResult(Activity.RESULT_OK, resultIntent)
        finish()
    }

    override fun success(jsonElement: JsonElement?, tag: String?) {
        if (tag == Constants.AddUserInventoryBaseGetApiCall ||
            tag == Constants.AddUserInventoryMixerGetApiCall
        ) {
            if (!isLiquorSelect) {
                val inventoryMixerModel: UserInventoryMixerModel =
                    UserInventoryMixerModel.getMixerInventory(jsonElement)
                val count = AppDatabase.getDatabase(this)!!.userInventoryMixerDao()
                    .getCount(inventoryMixerModel.id)
                if (count > 0) {
                    showToast(resources.getString(R.string.str_mixer_already_in_list))
                    AppDatabase.getDatabase(this)!!.userInventoryMixerDao()
                        .update(inventoryMixerModel)
                } else {
                    showToast(resources.getString(R.string.str_mixer_ingredient_added))
                    AppDatabase.getDatabase(this)!!.userInventoryMixerDao()
                        .insert(inventoryMixerModel)
                }
            } else {
                val userInventoryBaseModel: UserInventoryBaseModel =
                    UserInventoryBaseModel.getBaseInventory(jsonElement)
                val count = AppDatabase.getDatabase(this)!!.userInventoryBaseDao()
                    .getCount(userInventoryBaseModel.id)
                if (count > 0) {
                    showToast(resources.getString(R.string.str_liquor_already_in_list))
                    AppDatabase.getDatabase(this)!!.userInventoryBaseDao()
                        .update(userInventoryBaseModel)
                } else {
                    showToast(resources.getString(R.string.str_liquor_ingredient_added))
                    AppDatabase.getDatabase(this)!!.userInventoryBaseDao()
                        .insert(userInventoryBaseModel)
                }
            }
            isCraftScreenRedirection = "MyBarFragment"
            val intent = Intent()
            setResult(RESULT_OK, intent)
            finish()
        }
    }
}


/*
package com.app.barsys.activities

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.AsyncTask
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.adapter.AddLiquorMixerAdapter
import com.app.barsys.adapter.AddLiquorMixerInventoryAdapter
import com.app.barsys.application.BarsysApplication
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.database.AppDatabase
import com.app.barsys.database.GlassModel
import com.app.barsys.database.IceModel
import com.app.barsys.database.IngredientsTable
import com.app.barsys.database.MixersTable
import com.app.barsys.database.UserInventoryBaseModel
import com.app.barsys.database.UserInventoryMixerModel
import com.app.barsys.interfaces.ResponseInterface
import com.app.barsys.models.LiquorAndMixerItemModel
import com.app.barsys.utils.Constants
import com.app.barsys.utils.Constants.getFinalLiquors
import com.app.barsys.utils.Constants.getFinalMixers
import com.app.barsys.utils.MoreOptionCustomDialog
import com.app.barsys.utils.MyProgressDialog
import com.google.gson.JsonElement

class AddLiquorAndMixerActivity : BaseActivity(), AddLiquorMixerInventoryAdapter.AdapterCallback,
    ResponseInterface {

    private lateinit var backImg: ImageView
    private lateinit var moreIv: ImageView
    private lateinit var searchIcon: ImageView
    private lateinit var noDataFoundTv: TextView
    private lateinit var searchEditText: EditText
    private lateinit var itemRecyclerview: RecyclerView
    private lateinit var searchLayout: RelativeLayout
    private lateinit var mainBGLayout: View
    private var asyncTask: getAllIngredients? = null

    companion object {
        var isLiquorSelect = true
        var isGarnishSelect = -1
        var isIceSelect = -1
        var isFromMyBar = false
    }

    // isGarnishSelect= 0 -> Additional Ingredients  isGarnishSelect = 1 -> Garnish
    // isIceSelect= 0 -> Glass , isIceSelect = 1 -> Ice

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_liquor_mixer)
        init()
        setData("")
    }

    private class getAllIngredients(
        private val search: String,
        private val context: Context,
        private val itemRecyclerview: RecyclerView,
        private val isLiquorSelect: Boolean,
        private val isGarnishSelect: Int,
        private val isIceSelect: Int,
        private val noDataFound: TextView,
        private val searchLayout: RelativeLayout
    ) :
        AsyncTask<Void, Void, ArrayList<LiquorAndMixerItemModel>>() {

        private var myProgressDialog: MyProgressDialog? = null
        private var search1 = ""

        init {
            if (!search.equals("", ignoreCase = true)) {
                this.search1 = "%$search%"
            }
        }

        override fun onPreExecute() {
            super.onPreExecute()

            if (search.equals("", ignoreCase = true)) {
                myProgressDialog = MyProgressDialog.show(context, "", "")
            }
        }

        override fun doInBackground(vararg voids: Void): ArrayList<LiquorAndMixerItemModel>? {
            var ingredientsModels: ArrayList<IngredientsTable> = ArrayList()
            var mixersModels: ArrayList<MixersTable> = ArrayList()
            var iceModels: List<IceModel> = ArrayList()
            var glassModels: List<GlassModel> = ArrayList()
            var filterItemList: ArrayList<LiquorAndMixerItemModel> = ArrayList()

            if (isGarnishSelect == -1) {
                if (isIceSelect == -1) {
                    if (isLiquorSelect) {
                        if (search1.equals("", ignoreCase = true)) {
                            ingredientsModels.clear()
                            if (!isFromMyBar) {
                                val ingredientsList =
                                    AppDatabase.getDatabase(context)!!.ingredientsDao()!!.allBranded
                                ingredientsModels.addAll(ingredientsList)
                                val topListLiquors: List<IngredientsTable> =
                                    getFinalLiquors(context)
                                val generic = AppDatabase.getDatabase(context)!!
                                    .ingredientsDao()!!.allGeneric
                                ingredientsModels.addAll(0, generic)
                                ingredientsModels.addAll(0, topListLiquors)
                            } else {
                                val buParentIngredientsBase =
                                    AppDatabase.getDatabase(context)?.buParentIngredientDao()
                                        ?.getAllByCategoryId(1)
                                for (parentIngredient in buParentIngredientsBase!!) {
                                    ingredientsModels.add(
                                        IngredientsTable(
                                            0,
                                            parentIngredient.name,
                                            null,
                                            null,
                                            0,
                                            0,
                                            null,
                                            null,
                                            null,
                                            0,
                                            parentIngredient.id,
                                            null,
                                            0,
                                            0
                                        )
                                    )
                                }
                            }
                        } else {
                            ingredientsModels.clear()
                            if (!isFromMyBar) {
                                val b = AppDatabase.getDatabase(context)!!.ingredientsDao()
                                    ?.getAllLimit(search1)!!
                                ingredientsModels.addAll(b)
                            } else {
                                val searchData =
                                    AppDatabase.getDatabase(context)!!.buParentIngredientDao()
                                        .getAllLimit(search1, 1)!!
                                for (search in searchData) {
                                    ingredientsModels.add(
                                        IngredientsTable(
                                            0,
                                            search.name,
                                            null,
                                            null,
                                            0,
                                            0,
                                            null,
                                            null,
                                            null,
                                            0,
                                            search.id,
                                            null,
                                            0,
                                            0
                                        )
                                    )
                                }
                            }
                        }

                        if (!isFromMyBar) {
                            for (lq in ingredientsModels) {
//                                val brandName =
//                                    AppDatabase.getDatabase(context)?.ingredientsBrandDao()
//                                        ?.getBrandName(lq.brand)
                                val finalItem = LiquorAndMixerItemModel(
                                    lq.name,
                                    "Liquor",
                                    false,
                                    "",
                                    0.0,
                                    lq.id,
                                    lq.brand,
                                    lq.isCustom
                                )
                                filterItemList.add(
                                    finalItem
                                )
                            }
                        } else {
                            for (lq in ingredientsModels) {
                                val finalItem = LiquorAndMixerItemModel(
                                    lq.name,
                                    "Liquor",
                                    false,
                                    "",
                                    0.0,
                                    lq.parent_ingredient_id,
                                    0,
                                    0
                                )

                                filterItemList.add(
                                    finalItem
                                )
                            }
                        }
                    } else {
                        if (search1.equals("", ignoreCase = true)) {
                            mixersModels.clear()
                            if (!isFromMyBar) {
                                val m = AppDatabase.getDatabase(context)!!.mixersDao()!!.allExcept
                                mixersModels.addAll(m)
                            } else {
                                val buParentIngredientsMixer =
                                    AppDatabase.getDatabase(context)?.buParentIngredientDao()
                                        ?.getAllByCategoryId(2)
                                for (parentIngredient in buParentIngredientsMixer!!) {
                                    mixersModels.add(
                                        MixersTable(
                                            0,
                                            parentIngredient.name,
                                            null,
                                            null,
                                            0,
                                            parentIngredient.id,
                                            0,
                                            null,
                                            null,
                                            null,
                                            0
                                        )
                                    )
                                }
                            }
                        } else {
                            mixersModels.clear()
                            if (!isFromMyBar) {
                                val m = AppDatabase.getDatabase(context)!!.mixersDao()!!
                                    .getIngredientsByNames(search1)
                                mixersModels.addAll(m)
                            } else {
                                val searchData =
                                    AppDatabase.getDatabase(context)!!.buParentIngredientDao()
                                        .getAllLimit(search1, 2)!!
                                for (search in searchData) {
                                    mixersModels.add(
                                        MixersTable(
                                            0,
                                            search.name,
                                            null,
                                            null,
                                            0,
                                            search.id,
                                            0,
                                            null,
                                            null,
                                            null,
                                            0
                                        )
                                    )
                                }
                            }
                        }
                        if (!isFromMyBar) {
                            if (search.equals("", ignoreCase = true)) {
                                val topMixersLiquors: List<MixersTable> = getFinalMixers(context)
                                mixersModels.addAll(0, topMixersLiquors)
                            }
                            for (lq in mixersModels!!) {

                                val finalItem = LiquorAndMixerItemModel(
                                    lq.name,
                                    "Mixer",
                                    false,
                                    "",
                                    0.0,
                                    lq.id,
                                    0,
                                    lq.isCustom
                                )
                                filterItemList.add(
                                    finalItem
                                )
                            }
                        } else {
                            for (lq in mixersModels) {
                                val finalItem = LiquorAndMixerItemModel(
                                    lq.name,
                                    "Mixer",
                                    false,
                                    "",
                                    0.0,
                                    lq.parent_ingredient_id,
                                    0,
                                    0
                                )
                                filterItemList.add(
                                    finalItem
                                )
                            }
                        }
                    }
                } else {
                    if (isIceSelect == 1) {
                        iceModels = AppDatabase.getDatabase(context)!!.iceDao()!!.getAll()
                        for (lq in iceModels!!) {
                            val finalItem =
                                LiquorAndMixerItemModel(lq.iceName, "", false, "", 0.0, lq.id, 0)

                            if (!search.isEmpty()) {
                                if (lq.iceName.contains(search, true)) {
                                    filterItemList.add(finalItem)
                                }
                            } else {
                                filterItemList.add(
                                    finalItem
                                )
                            }
                        }
                    } else {
                        glassModels = AppDatabase.getDatabase(context)!!.glassDao()!!.getAll()
                        for (lq in glassModels!!) {
                            val finalItem =
                                LiquorAndMixerItemModel(lq.name, "", false, "", 0.0, lq.id, 0)

                            if (!search.isEmpty()) {
                                if (lq.name.contains(search, true)) {
                                    filterItemList.add(finalItem)
                                }
                            } else {
                                filterItemList.add(
                                    finalItem
                                )
                            }
                        }
                    }
                }


            } else {
                if (Companion.isGarnishSelect == 1 || Companion.isGarnishSelect == 0) {

                    val garnish = AppDatabase.getDatabase(context)?.garnishDao()?.all

                    for (lq in garnish!!) {
                        val finalItem =
                            LiquorAndMixerItemModel(lq.name, "", false, "", 0.0, lq.id, 0)

                        if (!search.isEmpty()) {
                            if (lq.name.contains(search, true)) {
                                filterItemList.add(finalItem)
                            }
                        } else {
                            filterItemList.add(
                                finalItem
                            )
                        }
                    }
                }
            }


            return filterItemList
        }

        override fun onPostExecute(filterItemList: ArrayList<LiquorAndMixerItemModel>?) {
            super.onPostExecute(filterItemList)

            if (myProgressDialog != null && myProgressDialog!!.isShowing()) {
                myProgressDialog!!.dismiss()
            }
            if (search.isEmpty()) {
                filterItemList!!.sortBy { it.title }
            } else {
                filterItemList!!.sortBy {
                    when {
                        it.title!!.startsWith(
                            search,
                            ignoreCase = true
                        ) -> -1 // Search term appears at the beginning
                        it.title!!.contains(
                            search,
                            ignoreCase = true
                        ) -> 0 // Search term appears anywhere
                        else -> 1 // Search term doesn't appear
                    }
                }
                */
/*filterItemList!!.sortWith(
                    compareBy(
                        { !it.title.equals(search, ignoreCase = true) },
                        { it.title })
                )*//*

            }
            var currentHeaderChar = '0'

            for (model in filterItemList!!) {
                val titleFirstChar = model.title!!.firstOrNull()?.uppercaseChar()

                if (titleFirstChar != null */
/*&& titleFirstChar.isLetter()*//*
) {
                    if (titleFirstChar != currentHeaderChar) {
                        model.showHeader = true
                        model.firstChar = titleFirstChar.toString()
                        currentHeaderChar = titleFirstChar
                    }
                } */
/*else if (titleFirstChar != null && titleFirstChar.isDigit()) {
                    model.showHeader = true
                    model.firstChar = titleFirstChar.toString()
                }*//*

            }
            if (isFromMyBar) {
                if (filterItemList.isNullOrEmpty()) {
                    noDataFound.visibility = View.VISIBLE
                    noDataFound.text = "We’re currently unable to display the content you are looking for at the moment. Please try again shortly."
                } else {
                    noDataFound.visibility = View.GONE
                }
                val readyAdapter =
                    AddLiquorMixerInventoryAdapter(filterItemList, context, isLiquorSelect)
                val layoutManager =
                    LinearLayoutManager(context, LinearLayoutManager.VERTICAL, false)
                readyAdapter.adapterCallback = (context as AddLiquorAndMixerActivity)
                itemRecyclerview.layoutManager = layoutManager
                itemRecyclerview.adapter = readyAdapter
                itemRecyclerview.onFlingListener = null
            } else {
                if (filterItemList.isNullOrEmpty()) {
                    noDataFound.visibility = View.VISIBLE
                } else {
                    noDataFound.visibility = View.GONE
                }
                val readyAdapter =
                    AddLiquorMixerAdapter(
                        filterItemList,
                        context,
                        false,
                        isGarnishSelect,
                        isIceSelect
                    )
                val layoutManager =
                    LinearLayoutManager(context, LinearLayoutManager.VERTICAL, false)
                itemRecyclerview.layoutManager = layoutManager
                itemRecyclerview.adapter = readyAdapter
                itemRecyclerview.onFlingListener = null
            }

            */
/* if (isGarnishSelect == -1) {
                 if (isIceSelect == -1) {
                     if (isLiquorSelect) {
                         AnalyticsEvent().setIngredientCountFromVerticalRecyclerView(
                             itemRecyclerview, context, filterItemList,
                             null, null,
                             itemRecyclerview.layoutManager as LinearLayoutManager
                         )
                     } else {
                         AnalyticsEvent().setIngredientCountFromVerticalRecyclerView(
                             itemRecyclerview, context, null,
                             filterItemList, null,
                             itemRecyclerview.layoutManager as LinearLayoutManager
                         )
                     }
                 }

             } else {
                 if (Companion.isGarnishSelect == 1 || Companion.isGarnishSelect == 0) {
                     AnalyticsEvent().setIngredientCountFromVerticalRecyclerView(
                         itemRecyclerview, context, null,
                         null, filterItemList,
                         itemRecyclerview.layoutManager as LinearLayoutManager
                     )
                 }
             }*//*



        }
    }


    private fun setData(searchTerm: String) {
        asyncTask?.let {
            if (!it.isCancelled) {
                it.cancel(true)
            }
        }

        asyncTask = getAllIngredients(
            searchTerm,
            this,
            itemRecyclerview,
            isLiquorSelect,
            isGarnishSelect,
            isIceSelect,
            noDataFoundTv,
            searchLayout
        )
        asyncTask?.execute()
    }

    private fun init() {
        backImg = findViewById(R.id.back_img)
        searchEditText = findViewById(R.id.searchEditText)
        itemRecyclerview = findViewById(R.id.item_recyclerview)
        searchIcon = findViewById(R.id.searchIcon)
        moreIv = findViewById(R.id.moreIv)
        searchLayout = findViewById(R.id.searchLayout)
        noDataFoundTv = findViewById(R.id.noDataFoundTv)
        mainBGLayout = findViewById(R.id.mainBGLayout)
        isLiquorSelect = intent.getBooleanExtra("isLiquorSelect", true)
        isFromMyBar = intent.getBooleanExtra("isFromMyBar", false)
        isGarnishSelect = intent.getIntExtra("isGarnishSelect", -1)
        isIceSelect = intent.getIntExtra("isIceSelect", -1)

        backImg.setOnClickListener {
            finish()
        }
        moreIv.setOnClickListener {
            val customDialog = MoreOptionCustomDialog(this, moreIv)
            customDialog.show()
        }

        if (BarsysApplication.whichDeviceSelect == Constants.IS_BARSYS_360) {
            mainBGLayout.setBackgroundDrawable(resources.getDrawable(R.drawable.barsys_360_main_bg))
        } else {
            mainBGLayout.setBackgroundDrawable(resources.getDrawable(R.drawable.barsys_coaster_main_bg))
        }

        searchEditText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {

            }

            override fun onTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {
                if (p0.toString().length > 0) {
                    searchIcon.setImageResource(R.drawable.close_img)
                } else {
                    searchIcon.setImageResource(R.drawable.search_icon)
                }
                setData(p0.toString())
            }

            override fun afterTextChanged(p0: Editable?) {
            }

        })
        searchIcon.setOnClickListener {
            if (searchEditText.text.isNotEmpty()) {
                searchEditText.setText("")
            }
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == 111 && resultCode == RESULT_OK) {
            val isTabSelected: Int? = data?.getIntExtra("tab", 0)
            if (isTabSelected != null && isTabSelected != 0) {
                val intent = Intent()
                intent.putExtra("tab", isTabSelected)
                setResult(RESULT_OK, intent)
                finish()
                return
            }
            val item: LiquorAndMixerItemModel =
                data?.getSerializableExtra("item") as LiquorAndMixerItemModel
            val intent = Intent()
            intent.putExtra("item", item)
            intent.putExtra("isLiquorSelect", isLiquorSelect)
            intent.putExtra("isGarnishSelect", isGarnishSelect)
            intent.putExtra("isIceSelect", isIceSelect)
            setResult(RESULT_OK, intent)
            finish()
        }
    }

    override fun onResultSelected(resultCode: Int, data: LiquorAndMixerItemModel?) {
        val resultIntent = Intent()
        resultIntent.putExtra("data", data)
        resultIntent.putExtra("isLiquorSelect", isLiquorSelect)
        setResult(Activity.RESULT_OK, resultIntent)
        finish()
    }

    override fun success(jsonElement: JsonElement?, tag: String?) {
        if (tag == Constants.AddUserInventoryBaseGetApiCall ||
            tag == Constants.AddUserInventoryMixerGetApiCall
        ) {
            if (!isLiquorSelect) {
                val inventoryMixerModel: UserInventoryMixerModel =
                    UserInventoryMixerModel.getMixerInventory(jsonElement)
                val count = AppDatabase.getDatabase(this)!!.userInventoryMixerDao()
                    .getCount(inventoryMixerModel.id)
                if (count > 0) {
                    showToast(resources.getString(R.string.str_mixer_already_in_list))
                    AppDatabase.getDatabase(this)!!.userInventoryMixerDao()
                        .update(inventoryMixerModel)
                } else {
                    showToast(resources.getString(R.string.str_mixer_ingredient_added))
                    AppDatabase.getDatabase(this)!!.userInventoryMixerDao()
                        .insert(inventoryMixerModel)
                }
            } else {
                val userInventoryBaseModel: UserInventoryBaseModel =
                    UserInventoryBaseModel.getBaseInventory(jsonElement)
                val count = AppDatabase.getDatabase(this)!!.userInventoryBaseDao()
                    .getCount(userInventoryBaseModel.id)
                if (count > 0) {
                    showToast(resources.getString(R.string.str_liquor_already_in_list))
                    AppDatabase.getDatabase(this)!!.userInventoryBaseDao()
                        .update(userInventoryBaseModel)
                } else {
                    showToast(resources.getString(R.string.str_liquor_ingredient_added))
                    AppDatabase.getDatabase(this)!!.userInventoryBaseDao()
                        .insert(userInventoryBaseModel)
                }
            }
            val intent = Intent()
            setResult(RESULT_OK, intent)
            finish()
        }
    }
}*/
