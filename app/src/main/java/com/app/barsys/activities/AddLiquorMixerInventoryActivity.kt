package com.app.barsys.activities

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.AsyncTask
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.EditText
import android.widget.ImageView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.adapter.AddLiquorMixerAdapter
import com.app.barsys.adapter.AddLiquorMixerInventoryAdapter
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.database.AppDatabase
import com.app.barsys.database.IngredientsTable
import com.app.barsys.database.MixersTable
import com.app.barsys.database.UserInventoryBaseModel
import com.app.barsys.database.UserInventoryMixerModel
import com.app.barsys.interfaces.ResponseInterface
import com.app.barsys.models.LiquorAndMixerItemModel
import com.app.barsys.utils.Constants
import com.app.barsys.utils.MoreOptionCustomDialog
import com.app.barsys.utils.MyProgressDialog
import com.google.gson.JsonElement

class AddLiquorMixerInventoryActivity : BaseActivity(),
    AddLiquorMixerInventoryAdapter.AdapterCallback, ResponseInterface {

    private lateinit var backImg: ImageView
    private lateinit var moreIv: ImageView
    private lateinit var searchIcon: ImageView
    private lateinit var searchEdt: EditText
    private lateinit var itemRecyclerview: RecyclerView
    private var isLiquorInventorySelect = true
    private var asyncTask: getAllIngredients? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_liquor_mixer_inventory)
        init()

        setData(false, "")
    }

    private fun setData(isFilter: Boolean, searchTerm: String) {
        asyncTask?.let {
            if (!it.isCancelled) {
                it.cancel(true)
            }
        }

        asyncTask = getAllIngredients(
            searchTerm,
            this,
            itemRecyclerview,
            isLiquorInventorySelect,
        )
        asyncTask?.execute()
    }

    private class getAllIngredients(
        private val search: String,
        private val context: Context,
        private val itemRecyclerview: RecyclerView,
        private val isLiquorInventorySelect: Boolean,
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
            var ingredientsModels: List<IngredientsTable> = ArrayList()
            var mixersModels: List<MixersTable> = ArrayList()
            var filterItemList: ArrayList<LiquorAndMixerItemModel> = ArrayList()

            if (isLiquorInventorySelect) {
                if (search1.equals("", ignoreCase = true)) {
                    ingredientsModels =
                        AppDatabase.getDatabase(context)!!.ingredientsDao()!!
                            .getAllBranded()

                    val topListLiquors: List<IngredientsTable> =
                        Constants.getFinalLiquors(context)

                    val generic = AppDatabase.getDatabase(context)!!
                        .ingredientsDao()!!.allGeneric

                    ingredientsModels.addAll(0, generic)

                    ingredientsModels.addAll(0, topListLiquors)
                } else {
                    ingredientsModels =
                        AppDatabase.getDatabase(context)!!.ingredientsDao()
                            ?.getAllLimit(search1)!!
                }

                for (lq in ingredientsModels!!) {

                    val brandName =
                        AppDatabase.getDatabase(context)?.ingredientsBrandDao()
                            ?.getBrandName(lq.brand)

                    val finalItem = LiquorAndMixerItemModel(
                        lq.name,
                        brandName,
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
                if (search1.equals("", ignoreCase = true)) {

                    mixersModels =
                        AppDatabase.getDatabase(context)!!.mixersDao()!!.getAllExcept()

                } else {

                    mixersModels =
                        AppDatabase.getDatabase(context)!!.mixersDao()!!
                            .getIngredientsByNames(search1)
                }
                if (search.equals("", ignoreCase = true)) {
                    val topMixersLiquors: List<MixersTable> =
                        Constants.getFinalMixers(context)

                    mixersModels.addAll(0, topMixersLiquors)
                }
                for (lq in mixersModels!!) {

                    val finalItem = LiquorAndMixerItemModel(
                        lq.name,
                        "",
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
            }
            return filterItemList
        }

        override fun onPostExecute(filterItemList: ArrayList<LiquorAndMixerItemModel>?) {
            super.onPostExecute(filterItemList)

            if (myProgressDialog != null && myProgressDialog!!.isShowing()) {
                myProgressDialog!!.dismiss()
            }
            filterItemList!!.sortBy { it.title }

            var currentHeaderChar = '0'

            for (model in filterItemList) {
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
                AddLiquorMixerInventoryAdapter(filterItemList, context, isLiquorInventorySelect)
            val layoutManager = LinearLayoutManager(context, LinearLayoutManager.VERTICAL, false)
            readyAdapter.adapterCallback = (context as AddLiquorMixerInventoryActivity)
            itemRecyclerview.layoutManager = layoutManager
            itemRecyclerview.adapter = readyAdapter
            itemRecyclerview.onFlingListener = null

        }
    }

    private fun init() {
        backImg = findViewById(R.id.back_img)
        searchEdt = findViewById(R.id.searchEdt)
        moreIv = findViewById(R.id.moreIv)
        searchIcon = findViewById(R.id.searchIcon)
        itemRecyclerview = findViewById(R.id.item_recyclerview)
        isLiquorInventorySelect = intent.getBooleanExtra("isLiquorSelect", true)

        backImg.setOnClickListener {
            finish()
        }
        moreIv.setOnClickListener {
            val customDialog = MoreOptionCustomDialog(this, moreIv)
            customDialog.show()
        }

        searchEdt.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {

            }

            override fun onTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {
                if (p0.toString().length > 0) {
                    searchIcon.setImageResource(R.drawable.close_img)
                } else {
                    searchIcon.setImageResource(R.drawable.search_icon)
                }
                setData(true, p0.toString())
            }

            override fun afterTextChanged(p0: Editable?) {
            }

        })
        searchIcon.setOnClickListener {
            if (searchEdt.text.isNotEmpty()) {
                searchEdt.setText("")
            }
        }
    }

    override fun onResultSelected(resultCode: Int, data: LiquorAndMixerItemModel?) {
        val resultIntent = Intent()
        resultIntent.putExtra("data", data)
        resultIntent.putExtra("isLiquorSelect", isLiquorInventorySelect)
        setResult(Activity.RESULT_OK, resultIntent)
        finish()
    }

    override fun success(jsonElement: JsonElement?, tag: String?) {
        if (tag == Constants.AddUserInventoryBaseGetApiCall ||
            tag == Constants.AddUserInventoryMixerGetApiCall
        ) {
            if (!isLiquorInventorySelect) {
                val inventoryMixerModel: UserInventoryMixerModel =
                    UserInventoryMixerModel.getMixerInventory(jsonElement)
                val count = AppDatabase.getDatabase(this)!!.userInventoryMixerDao()
                    .getCount(inventoryMixerModel.id)
                if (count > 0) {
                    showToast("Mixer Already In List")
                    AppDatabase.getDatabase(this)!!.userInventoryMixerDao()
                        .update(inventoryMixerModel)
                } else {
                    showToast("Mixer Ingredient Added")
                    AppDatabase.getDatabase(this)!!.userInventoryMixerDao()
                        .insert(inventoryMixerModel)
                }
            } else {
                val userInventoryBaseModel: UserInventoryBaseModel =
                    UserInventoryBaseModel.getBaseInventory(jsonElement)
                val count = AppDatabase.getDatabase(this)!!.userInventoryBaseDao()
                    .getCount(userInventoryBaseModel.id)
                if (count > 0) {
                    showToast("Liquor Already In List")
                    AppDatabase.getDatabase(this)!!.userInventoryBaseDao()
                        .update(userInventoryBaseModel)
                } else {
                    showToast("Liquor Ingredient Added")
                    AppDatabase.getDatabase(this)!!.userInventoryBaseDao()
                        .insert(userInventoryBaseModel)
                }
            }
            val intent = Intent()
            setResult(RESULT_OK, intent)
            finish()
        }
    }
}