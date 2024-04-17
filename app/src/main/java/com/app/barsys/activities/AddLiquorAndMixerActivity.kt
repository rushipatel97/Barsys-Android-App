package com.app.barsys.activities

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.EditText
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.adapter.AddLiquorMixerAdapter
import com.app.barsys.database.AppDatabase
import com.app.barsys.models.LiquorAndMixerItemModel

class AddLiquorAndMixerActivity : AppCompatActivity() {

    private lateinit var backImg: ImageView
    private lateinit var searchEditText: EditText
    private lateinit var itemRecyclerview: RecyclerView

    companion object {
        var isLiquorSelect = true
        var isGarnishSelect = -1
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_liquor_mixer)
        init()
        setData(false, "")
    }

    private fun setData(isFilter: Boolean, searchTerm: String) {
        val itemList = ArrayList<LiquorAndMixerItemModel>()
        if (isGarnishSelect == -1) {
            if (isLiquorSelect) {
                val liquors = AppDatabase.getDatabase(this)?.ingredientsDao()?.getAllLimit(50,
                    "%$searchTerm%"
                )
                for (lq in liquors!!) {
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
                val mixers = AppDatabase.getDatabase(this)?.mixersDao()?.getAllLimit(50,
                    "%$searchTerm%"
                )
                for (lq in mixers!!) {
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
        } else {
            if (isGarnishSelect == 1) {
                val garnish = AppDatabase.getDatabase(this)?.garnishDao()?.all
                for (lq in garnish!!) {

                    val finalItem = LiquorAndMixerItemModel(lq.name, "", false, "", 0.0, lq.id, 0)
                    if (isFilter) {
                        if (lq.name.contains(searchTerm, true)) {
                            itemList.add(finalItem)
                        }
                    } else {
                        itemList.add(
                            finalItem
                        )
                    }
                }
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
        val readyAdapter = AddLiquorMixerAdapter(itemList, this)
        val layoutManager = LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)
        itemRecyclerview.layoutManager = layoutManager
        itemRecyclerview.adapter = readyAdapter
        itemRecyclerview.onFlingListener = null
    }

    private fun init() {
        backImg = findViewById(R.id.back_img)
        searchEditText = findViewById(R.id.searchEditText)
        itemRecyclerview = findViewById(R.id.item_recyclerview)
        isLiquorSelect = intent.getBooleanExtra("isLiquorSelect", true)
        isGarnishSelect = intent.getIntExtra("isGarnishSelect", -1)

        backImg.setOnClickListener {
            finish()
        }

        searchEditText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {

            }

            override fun onTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {
                setData(true, p0.toString())
            }

            override fun afterTextChanged(p0: Editable?) {
            }

        })
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == 111 && resultCode == RESULT_OK) {
            val item: LiquorAndMixerItemModel =
                data?.getSerializableExtra("item") as LiquorAndMixerItemModel
            val intent = Intent()
            intent.putExtra("item", item)
            intent.putExtra("isLiquorSelect", isLiquorSelect)
            intent.putExtra("isGarnishSelect", isGarnishSelect)
            setResult(RESULT_OK, intent)
            finish()
        }
    }
}