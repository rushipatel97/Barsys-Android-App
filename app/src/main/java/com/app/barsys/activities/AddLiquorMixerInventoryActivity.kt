package com.app.barsys.activities

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.EditText
import android.widget.ImageView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.adapter.AddLiquorMixerInventoryAdapter
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.database.AppDatabase
import com.app.barsys.database.UserInventoryBaseModel
import com.app.barsys.database.UserInventoryMixerModel
import com.app.barsys.database.UserPlayListsTable
import com.app.barsys.interfaces.ResponseInterface
import com.app.barsys.models.LiquorAndMixerItemModel
import com.app.barsys.utils.Config
import com.app.barsys.utils.Constants
import com.app.barsys.utils.MoreOptionCustomDialog
import com.app.barsys.utils.MoreOptionMixListCustomDialog
import com.google.gson.JsonElement

class AddLiquorMixerInventoryActivity : BaseActivity(),
    AddLiquorMixerInventoryAdapter.AdapterCallback, ResponseInterface {

    private lateinit var backImg: ImageView
    private lateinit var moreIv: ImageView
    private lateinit var searchEdt: EditText
    private lateinit var itemRecyclerview: RecyclerView
    private var isLiquorInventorySelect = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_liquor_mixer_inventory)
        init()

        setData(false, "")
    }

    private fun setData(isFilter: Boolean, searchTerm: String) {
        val itemList = ArrayList<LiquorAndMixerItemModel>()
        if (isLiquorInventorySelect) {
            val liquorList = AppDatabase.getDatabase(this)?.ingredientsDao()?.getAllLimit(
                50,
                "%$searchTerm%"
            )

            for (lq in liquorList!!) {
                val brandName =
                    AppDatabase.getDatabase(this)?.ingredientsBrandDao()?.getBrandName(lq.brand)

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
                itemList.add(
                    finalItem
                )
            }
        } else {
            val mixerList = AppDatabase.getDatabase(this)?.mixersDao()?.getAllLimit(
                50,
                "%$searchTerm%"
            )

            for (lq in mixerList!!) {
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
                itemList.add(
                    finalItem
                )

            }
        }

        itemList.sortBy { it.title }

        var currentHeaderChar = '0'
        for (model in itemList) {
            val titleFirstChar = model.title!!.firstOrNull()?.uppercaseChar()

            if (titleFirstChar != null && titleFirstChar.isLetter()) {
                if (titleFirstChar != currentHeaderChar) {
                    model.showHeader = true
                    model.firstChar = titleFirstChar.toString()
                    currentHeaderChar = titleFirstChar
                }
            } else if (titleFirstChar != null && titleFirstChar.isDigit()) {
                model.showHeader = true
                model.firstChar = "#"
            }
        }
        val readyAdapter = AddLiquorMixerInventoryAdapter(itemList, this, isLiquorInventorySelect)
        val layoutManager = LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)
        readyAdapter.adapterCallback = this
        itemRecyclerview.layoutManager = layoutManager
        itemRecyclerview.adapter = readyAdapter
        itemRecyclerview.onFlingListener = null
    }

    private fun init() {
        backImg = findViewById(R.id.back_img)
        searchEdt = findViewById(R.id.searchEdt)
        moreIv = findViewById(R.id.moreIv)
        itemRecyclerview = findViewById(R.id.item_recyclerview)
        isLiquorInventorySelect = intent.getBooleanExtra("isLiquorSelect", true)

        backImg.setOnClickListener {
            finish()
        }
        moreIv.setOnClickListener {
            val customDialog = MoreOptionCustomDialog(this, moreIv)
            customDialog.setCraftClickListener {
                val intent = Intent()
                intent.putExtra("tab", 1)
                setResult(RESULT_OK, intent)
                finish()
            }
            customDialog.setCreateClickListener {
                val intent = Intent()
                intent.putExtra("tab", 2)
                setResult(RESULT_OK, intent)
                finish()
            }
            customDialog.setExploreClickListener {
                val intent = Intent()
                intent.putExtra("tab", 3)
                setResult(RESULT_OK, intent)
                finish()
            }
            customDialog.setMyBarClickListener {
                val intent = Intent()
                intent.putExtra("tab", 4)
                setResult(RESULT_OK, intent)
                finish()
            }
            customDialog.setSearchClickListener {
                val intent = Intent()
                intent.putExtra("tab", 5)
                setResult(RESULT_OK, intent)
                finish()
            }

            customDialog.show()
        }

        searchEdt.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {

            }

            override fun onTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {
                setData(true, p0.toString())
            }

            override fun afterTextChanged(p0: Editable?) {
            }

        })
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
            val intent=Intent()
            setResult(RESULT_OK,intent)
            finish()
        }
    }
}