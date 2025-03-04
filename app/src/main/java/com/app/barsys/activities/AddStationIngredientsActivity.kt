package com.app.barsys.activities

import android.content.Context
import android.content.Intent
import android.os.AsyncTask
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.widget.EditText
import android.widget.ImageView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.adapter.AddStationIngredientsAdapter
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.database.AppDatabase
import com.app.barsys.database.IngredientsTable
import com.app.barsys.database.MixersTable
import com.app.barsys.models.LiquorAndMixerItemModel
import com.app.barsys.utils.AnalyticsEvent
import com.app.barsys.utils.Constants
import com.app.barsys.utils.MoreOptionCustomDialog
import com.app.barsys.utils.MyProgressDialog

class AddStationIngredientsActivity : BaseActivity() {
    private lateinit var backImg: ImageView
    private lateinit var moreIv: ImageView
    private lateinit var searchIcon: ImageView
    private lateinit var searchEditText: EditText
    private lateinit var itemRecyclerview: RecyclerView
    private var asyncTask: getAllIngredients? = null
    var isSelectedPosition = 0
    var tempAllIngredientsList: ArrayList<LiquorAndMixerItemModel> = ArrayList()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_station_ingredients)
        init()
        setData("")
    }

    private fun init() {
        backImg = findViewById(R.id.back_img)
        searchEditText = findViewById(R.id.searchEditText)
        itemRecyclerview = findViewById(R.id.item_recyclerview)
        searchIcon = findViewById(R.id.searchIcon)
        moreIv = findViewById(R.id.moreIv)
        isSelectedPosition = intent.getIntExtra("isSelectedPosition", 0)

        backImg.setOnClickListener {
            finish()
        }
        moreIv.setOnClickListener {
            val customDialog = MoreOptionCustomDialog(this, moreIv)
            customDialog.show()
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
                setData(p0.toString().trim())
            }

            override fun afterTextChanged(p0: Editable?) {
            }

        })
        searchIcon.setOnClickListener {
            if (searchEditText.text.isNotEmpty()) {
                searchEditText.setText("")
            }
        }
        tempAllIngredientsList.clear()
    }

    private fun setData(searchTerm: String) {
        if (searchTerm.isEmpty() && tempAllIngredientsList.isNotEmpty()) {
            tempAllIngredientsList!!.sortBy { it.title }
            var currentHeaderChar = '0'

            for (model in tempAllIngredientsList!!) {
                val titleFirstChar = model.title!!.firstOrNull()?.uppercaseChar()

                if (titleFirstChar != null) {
                    if (titleFirstChar != currentHeaderChar) {
                        model.showHeader = true
                        model.firstChar = titleFirstChar.toString()
                        currentHeaderChar = titleFirstChar
                    }
                }
            }

            val readyAdapter =
                AddStationIngredientsAdapter(
                    tempAllIngredientsList,
                    this,
                    isSelectedPosition
                )
            val layoutManager =
                LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)
            itemRecyclerview.layoutManager = layoutManager
            itemRecyclerview.adapter = readyAdapter
            itemRecyclerview.onFlingListener = null

            /*AnalyticsEvent().setStationIngredientCountFromVerticalRecyclerView(
                itemRecyclerview, this, tempAllIngredientsList,
                itemRecyclerview.layoutManager as LinearLayoutManager
            )*/
            return
        }
        asyncTask?.let {
            if (!it.isCancelled) {
                it.cancel(true)
            }
        }

        asyncTask = getAllIngredients(
            searchTerm,
            this,
            itemRecyclerview,
            isSelectedPosition,
            tempAllIngredientsList
        )
        asyncTask?.execute()
    }

    private class getAllIngredients(
        private val search: String,
        private val context: Context,
        private val itemRecyclerview: RecyclerView,
        private val isSelectedPosition: Int,
        private val tempAllIngredientsList: ArrayList<LiquorAndMixerItemModel>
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
            val ingredientsModels: ArrayList<IngredientsTable> = ArrayList()
            val mixersModels: ArrayList<MixersTable> = ArrayList()
            val filterItemList: ArrayList<LiquorAndMixerItemModel> = ArrayList()

            //set Liquor Data
            if (search1.equals("", ignoreCase = true)) {
//                ingredientsModels =
//                    AppDatabase.getDatabase(context)!!.ingredientsDao()!!
//                        .getAllBranded()
//
//                val topListLiquors: List<IngredientsTable> =
//                    Constants.getFinalLiquors(context)
//
//                val generic = AppDatabase.getDatabase(context)!!
//                    .ingredientsDao()!!.allGeneric
//
//                ingredientsModels.addAll(0, generic)
//
//                ingredientsModels.addAll(0, topListLiquors)
                ingredientsModels.clear()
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
            } else {
//                ingredientsModels =
//                    AppDatabase.getDatabase(context)!!.ingredientsDao()
//                        ?.getAllLimit(search1)!!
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

//            for (lq in ingredientsModels) {
//
//                val brandName =
//                    AppDatabase.getDatabase(context)?.ingredientsBrandDao()
//                        ?.getBrandName(lq.brand)
//
//                val finalItem = LiquorAndMixerItemModel(
//                    lq.name,
//                    brandName,
//                    false,
//                    "",
//                    0.0,
//                    lq.id,
//                    lq.brand,
//                    lq.isCustom
//                )
//
//                filterItemList.add(
//                    finalItem
//                )
//            }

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


            // Set Mixer Data
            if (search1.equals("", ignoreCase = true)) {
//                mixersModels =
//                    AppDatabase.getDatabase(context)!!.mixersDao()!!.getAllExcept()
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
            } else {
//                mixersModels =
//                    AppDatabase.getDatabase(context)!!.mixersDao()!!
//                        .getIngredientsByNames(search1)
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
//            if (search.equals("", ignoreCase = true)) {
//                val topMixersLiquors: List<MixersTable> = Constants.getFinalMixers(context)
//
//                mixersModels.addAll(0, topMixersLiquors)
//            }
//            for (lq in mixersModels!!) {
//
//                val finalItem = LiquorAndMixerItemModel(
//                    lq.name,
//                    "",
//                    false,
//                    "",
//                    0.0,
//                    lq.id,
//                    0,
//                    lq.isCustom
//                )
//                filterItemList.add(
//                    finalItem
//                )
//            }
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
            return filterItemList
        }

        override fun onPostExecute(filterItemList: ArrayList<LiquorAndMixerItemModel>?) {
            super.onPostExecute(filterItemList)

            if (myProgressDialog != null && myProgressDialog!!.isShowing()) {
                myProgressDialog!!.dismiss()
            }
            if (search.isEmpty()) {
                tempAllIngredientsList.addAll(filterItemList!!)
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
            }
            var currentHeaderChar = '0'

            for (model in filterItemList!!) {
                val titleFirstChar = model.title!!.firstOrNull()?.uppercaseChar()

                if (titleFirstChar != null) {
                    if (titleFirstChar != currentHeaderChar) {
                        model.showHeader = true
                        model.firstChar = titleFirstChar.toString()
                        currentHeaderChar = titleFirstChar
                    }
                }
            }

            val readyAdapter =
                AddStationIngredientsAdapter(
                    filterItemList,
                    context,
                    isSelectedPosition
                )
            val layoutManager =
                LinearLayoutManager(context, LinearLayoutManager.VERTICAL, false)
            itemRecyclerview.layoutManager = layoutManager
            itemRecyclerview.adapter = readyAdapter
            itemRecyclerview.onFlingListener = null

            /*AnalyticsEvent().setStationIngredientCountFromVerticalRecyclerView(
                itemRecyclerview, context, filterItemList,
                itemRecyclerview.layoutManager as LinearLayoutManager
            )*/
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
            val removeStation = data?.getBooleanExtra("removeStation", false)
            val intent = Intent()
            if (removeStation == true) {
                val isSelectedPositionTemp = data?.getIntExtra("isSelectedPosition", 0)
                intent.putExtra("removeStation", removeStation)
                intent.putExtra("isSelectedPosition", isSelectedPositionTemp)
                setResult(RESULT_OK, intent)
                finish()
            } else {
                val isFromChangeItem = data?.getBooleanExtra("isFromChangeItem", false)
                Log.d("TAG", "onActivityResult: add_station_ingredients_activity -- 1 -- $isFromChangeItem")
                if (isFromChangeItem!!) {
                    val isSelectedPositionTemp = data?.getIntExtra("isSelectedPosition", 0)
                    isSelectedPosition = isSelectedPositionTemp!!
                } else {
                    val item: LiquorAndMixerItemModel =
                        data?.getSerializableExtra("item") as LiquorAndMixerItemModel
                    intent.putExtra("item", item)
                    val isSelectedPositionTemp = data?.getIntExtra("isSelectedPosition", 0)
                    intent.putExtra("isSelectedPosition", isSelectedPositionTemp)
                    setResult(RESULT_OK, intent)
                    finish()
                }
            }
        }
    }
}