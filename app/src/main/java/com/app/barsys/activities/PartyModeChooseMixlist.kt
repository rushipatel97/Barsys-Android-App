package com.app.barsys.activities

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.widget.AppCompatButton
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.adapter.PartyModeChooseMixlistAdapter
import com.app.barsys.application.BarsysApplication
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.database.AppDatabase
import com.app.barsys.database.PlayListsTable
import com.app.barsys.models.MixlistTypeModel
import com.app.barsys.models.RecipeModel
import com.app.barsys.models.UserRecipeModel
import com.app.barsys.otamodule.app.ConnectionListener
import com.app.barsys.otamodule.app.ConnectionReceiver
import com.app.barsys.services.BluetoothService
import com.app.barsys.utils.Config
import com.app.barsys.utils.Constants

class PartyModeChooseMixlist : BaseActivity(), ConnectionListener {
    private lateinit var ivBack: ImageView
    private lateinit var ivInfo: ImageView
    private lateinit var rvChooseMixlist: RecyclerView
    private lateinit var btnCreateNewMixlist: AppCompatButton
    private val playLists = ArrayList<PlayListsTable>()
    private lateinit var partyModeChooseMixlistAdapter: PartyModeChooseMixlistAdapter
    private lateinit var etSearchMixlist: EditText
    private lateinit var tvNoDataAvailable: TextView
    private lateinit var ivSearch: ImageView
    private var searchTxt: String? = null
    private val mixlistTypes = arrayListOf(
        MixlistTypeModel(1, "Cocktail starter kits"),
        MixlistTypeModel(2, "My Mixlists")
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_choose_mixlist)
        init()
        ConnectionReceiver.bindListener(this)
    }

    private fun init() {
        ivBack = findViewById<ImageView>(R.id.ivBack)
        ivInfo = findViewById<ImageView>(R.id.ivInfo)
        ivInfo.visibility = View.VISIBLE
        rvChooseMixlist = findViewById<RecyclerView>(R.id.rvChooseMixlist)
        btnCreateNewMixlist = findViewById<AppCompatButton>(R.id.btnCreateNewMixlist)
        etSearchMixlist = findViewById<EditText>(R.id.etSearchMixlist)
        tvNoDataAvailable = findViewById<TextView>(R.id.tvNoDataAvailable)
        ivSearch = findViewById<ImageView>(R.id.ivSearch)
        clickListeners()
        setMixlists()
        searchMixlists()
    }

    override fun onResume() {
        super.onResume()
        if (BarsysApplication.whichDeviceSelect == -1) {
            Config.bluetoothOff(this, HomeActivity::class.java)
        } else {
            ConnectionReceiver.bindListener(this)
        }
    }

    private fun clickListeners() {
        ivBack.setOnClickListener {
            HomeActivity.isFromPartyMode = false
            finish()
        }
        ivInfo.setOnClickListener {
            Config.showCustomDialogForScreenInfo(ivInfo, this, 5)
        }
        btnCreateNewMixlist.setOnClickListener {
            Config.startNewActivity(this, PartyModeCreateYourMixlist::class.java, null)
        }
        ivSearch.setOnClickListener {
            searchTxt = null
            etSearchMixlist.setText("".trim())
            ivSearch.setImageDrawable(resources.getDrawable(R.drawable.search_icon, null))
            setMixlists()
        }
    }

    private fun setMixlists() {
        playLists.clear()
        val userPlayLists = AppDatabase.getDatabase(this)?.userPlaylistDao()
            ?.getLimitedPlaylists(Config.getPrefInt(Constants.userId))
        val curatedStarterKitPlayLists =
            AppDatabase.getDatabase(this)?.playlistDao()?.allStarterKitLimited

        val recipeModels = ArrayList<RecipeModel>()
        val userRecipeModels = ArrayList<UserRecipeModel>()
        val playlistWith6Ingredients = ArrayList<PlayListsTable>()
        val playlistWithGreaterThan6Ingredients = ArrayList<PlayListsTable>()

        if (!curatedStarterKitPlayLists.isNullOrEmpty()) {
            for (item in curatedStarterKitPlayLists) {
                recipeModels.clear()
                val playlistRecipes =
                    AppDatabase.getDatabase(this)?.playListRecipeDao()
                        ?.getAllRecipes(item.playListId)
                if (playlistRecipes != null) {
                    for (r in playlistRecipes) {
                        val recipe = AppDatabase.getDatabase(this)?.recipeDao()?.getFromId(r)
                        if (recipe != null) {
                            recipeModels.add(recipe)
                        }
                    }
                }
                val mixlistIngredientSize =
                    Config.getMixlistIngredientsSize(this, null, recipeModels)
                val playListsTable = PlayListsTable()
                playListsTable.id = item.id
                playListsTable.playListId = item.playListId
                playListsTable.playListImage = item.playListImage
                playListsTable.name = item.name
                playListsTable.description = item.description
                playListsTable.likedByYou = item.likedByYou
                playListsTable.recipes = item.recipes
                playListsTable.starterKit = item.starterKit
                playListsTable.viewType = 1

                if (mixlistIngredientSize in 1..6) {
                    playListsTable.totalIngredients = mixlistIngredientSize
                    playlistWith6Ingredients.add(playListsTable)
                } else {
                    playListsTable.totalIngredients = mixlistIngredientSize
                    playlistWithGreaterThan6Ingredients.add(playListsTable)
                }
            }
        }

        if (!userPlayLists.isNullOrEmpty()) {
            for (item in userPlayLists) {
                recipeModels.clear()
                userRecipeModels.clear()
                val userPlaylistRecipe =
                    AppDatabase.getDatabase(this)?.userPlaylistRecipeDao()
                        ?.getAllRecipes(item.playListId)
                if (userPlaylistRecipe != null) {
                    for (u in userPlaylistRecipe) {
                        val userRecipe = AppDatabase.getDatabase(this)?.userRecipeDao()?.getById(u)
                        if (userRecipe != null) {
                            userRecipeModels.add(userRecipe)
                        } else {
                            val recipe = AppDatabase.getDatabase(this)?.recipeDao()?.getFromId(u)
                            if (recipe != null) {
                                val userRecipeModel = UserRecipeModel()
                                userRecipeModel.id = recipe.id
                                userRecipeModel.name = recipe.name
                                userRecipeModels.add(userRecipeModel)
                            }
                        }
                    }
                }
                val mixlistIngredientSize =
                    Config.getMixlistIngredientsSize(this, userRecipeModels, null)
                val playListsTable = PlayListsTable()
                playListsTable.id = item.id
                playListsTable.playListId = item.playListId
                playListsTable.playListImage = item.playListImage
                playListsTable.name = item.playListName
                playListsTable.description = item.description
                playListsTable.viewType = 2
                if (mixlistIngredientSize in 1..6) {
                    playListsTable.totalIngredients = mixlistIngredientSize
                    playlistWith6Ingredients.add(playListsTable)
                } else {
                    playListsTable.totalIngredients = mixlistIngredientSize
                    playlistWithGreaterThan6Ingredients.add(playListsTable)
                }
            }
        }

        playLists.addAll(playlistWith6Ingredients)
        playLists.addAll(playlistWithGreaterThan6Ingredients)

        if (playLists.isEmpty()) {
            tvNoDataAvailable.visibility = View.VISIBLE
            rvChooseMixlist.visibility = View.GONE
        } else {
            tvNoDataAvailable.visibility = View.GONE
            rvChooseMixlist.visibility = View.VISIBLE
            partyModeChooseMixlistAdapter =
                PartyModeChooseMixlistAdapter(this, mixlistTypes, playLists)
            rvChooseMixlist.adapter = partyModeChooseMixlistAdapter
            partyModeChooseMixlistAdapter.notifyItemRangeChanged(0, mixlistTypes.size - 1)
        }
    }

    private fun searchMixlists() {
        etSearchMixlist.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {

            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                if (!s.isNullOrEmpty()) {
                    doSearchFilteration(s.toString().trim())
                } else {
                    doSearchFilteration("".trim())
                }
            }

            override fun afterTextChanged(s: Editable?) {

            }
        })
    }

    private fun doSearchFilteration(search: String?) {
        searchTxt = search
        if (searchTxt.isNullOrEmpty()) {
            rvChooseMixlist.visibility = View.VISIBLE
            tvNoDataAvailable.visibility = View.GONE
            setMixlists()
            setSearchIcon(true)
        } else {
            val filteredList = mixlistTypes.filter {
                it.mixlistName!!.lowercase().trim().contains(searchTxt!!.lowercase().trim())
            }

            if (filteredList.isNotEmpty()) {
                partyModeChooseMixlistAdapter.searchFilteration(filteredList)
                rvChooseMixlist.visibility = View.VISIBLE
                tvNoDataAvailable.visibility = View.GONE
            } else {
                rvChooseMixlist.visibility = View.GONE
                tvNoDataAvailable.visibility = View.VISIBLE
                partyModeChooseMixlistAdapter.notifyDataSetChanged()
            }
            setSearchIcon(false)
        }
    }

    private fun setSearchIcon(isSearchEmpty: Boolean) {
        if (isSearchEmpty) {
            ivSearch.setImageDrawable(resources.getDrawable(R.drawable.search_icon, null))
        } else {
            ivSearch.setImageDrawable(resources.getDrawable(R.drawable.close_img, null))
        }
    }

    override fun onConnectionChanged(state: Boolean) {
        if (!state) {
            BarsysApplication.bleManager = null
            BluetoothService.mBindedService = null
            BarsysApplication.whichDeviceSelect = -1
            Config.bluetoothOff(this, HomeActivity::class.java)
        }
    }

}