package com.app.barsys.activities

import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.adapter.PartyModeMixlistsAdapter
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.database.AppDatabase
import com.app.barsys.database.PlayListsTable
import com.app.barsys.models.RecipeModel
import com.app.barsys.models.UserRecipeModel
import com.app.barsys.utils.Config
import com.app.barsys.utils.Constants

class PartyModeMixlistActivity : BaseActivity() {
    private lateinit var ivBack: ImageView
    private lateinit var ivInfo: ImageView
    private lateinit var tvAFTitle: TextView
    private lateinit var rvMixlists: RecyclerView
    private var isOpenStarterKit: Boolean? = null
    private var isOpenMyMixlist: Boolean? = null
    private lateinit var mixlistAdapter: PartyModeMixlistsAdapter
    private val playLists = ArrayList<PlayListsTable>()
    private lateinit var tvNoDataAvailable: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_mixlist)
        getIntentInfo()
        init()
    }

    private fun getIntentInfo() {
        if (intent != null) {
            if (intent.hasExtra(Constants.isOpenMyMixlist)) {
                isOpenMyMixlist = intent.getBooleanExtra(Constants.isOpenMyMixlist, false)
            }
            if (intent.hasExtra(Constants.isOpenStarterKit)) {
                isOpenStarterKit = intent.getBooleanExtra(Constants.isOpenStarterKit, false)
            }
        }
    }

    private fun init() {
        ivBack = findViewById<ImageView>(R.id.ivBack)
        tvAFTitle = findViewById<TextView>(R.id.tvAFTitle)
        rvMixlists = findViewById<RecyclerView>(R.id.rvMixlists)
        tvNoDataAvailable = findViewById<TextView>(R.id.tvNoDataAvailable)
        clickListeners()
        setMixlists()
    }

    private fun clickListeners() {
        ivBack.setOnClickListener {
            finish()
        }
    }

    private fun setMixlists() {
        val recipeModels = ArrayList<RecipeModel>()
        val userRecipeModels = ArrayList<UserRecipeModel>()
        val playlistWith6Ingredients = ArrayList<PlayListsTable>()
        val playlistWithGreaterThan6Ingredients = ArrayList<PlayListsTable>()

        if (isOpenStarterKit != null && isOpenStarterKit == true) {
            tvAFTitle.text = String.format("Cocktail Starter Kits")
            val starterKits = AppDatabase.getDatabase(this)?.playlistDao()?.allStarterKit
            if (!starterKits.isNullOrEmpty()) {
                for (item in starterKits) {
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
                    /*Log.d("TAG", "setMixlists:mixlistIngredientSize: $mixlistIngredientSize")*/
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
        } else if (isOpenMyMixlist != null && isOpenMyMixlist == true) {
            tvAFTitle.text = String.format("My Mixlists")
            val myMixlists = AppDatabase.getDatabase(this)?.userPlaylistDao()
                ?.getAllRecipe(Config.getPrefInt(Constants.userId))
            if (!myMixlists.isNullOrEmpty()) {
                for (item in myMixlists) {
                    recipeModels.clear()
                    userRecipeModels.clear()
                    val userPlaylistRecipe =
                        AppDatabase.getDatabase(this)?.userPlaylistRecipeDao()
                            ?.getAllRecipes(item.playListId)
                    if (userPlaylistRecipe != null) {
                        for (u in userPlaylistRecipe) {
                            val userRecipe =
                                AppDatabase.getDatabase(this)?.userRecipeDao()?.getById(u)
                            if (userRecipe != null) {
                                userRecipeModels.add(userRecipe)
                            } else {
                                val recipe =
                                    AppDatabase.getDatabase(this)?.recipeDao()?.getFromId(u)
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
        }

        playLists.addAll(playlistWith6Ingredients)
        playLists.addAll(playlistWithGreaterThan6Ingredients)

        if (playLists.isNotEmpty()) {
            tvNoDataAvailable.visibility = View.GONE
            rvMixlists.visibility = View.VISIBLE
            mixlistAdapter = PartyModeMixlistsAdapter(this, playLists)
            rvMixlists.adapter = mixlistAdapter
            mixlistAdapter.notifyItemRangeChanged(0, playLists.size - 1)
        } else {
            tvNoDataAvailable.visibility = View.VISIBLE
            rvMixlists.visibility = View.GONE
        }
    }

    /*private fun setMixlists() {
        if (isOpenStarterKit != null && isOpenStarterKit == true) {
            tvAFTitle.text = String.format("Cocktail Starter Kits")
            val starterKits = AppDatabase.getDatabase(this)?.playlistDao()?.allStarterKit
            if (!starterKits.isNullOrEmpty()) {
                for (item in starterKits) {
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
                    playLists.add(playListsTable)
                }
            }
        } else if (isOpenMyMixlist != null && isOpenMyMixlist == true) {
            tvAFTitle.text = String.format("My Mixlists")
            val myMixlists = AppDatabase.getDatabase(this)?.userPlaylistDao()
                ?.getAllRecipe(Config.getPrefInt(Constants.userId))
            if (!myMixlists.isNullOrEmpty()) {
                for (item in myMixlists) {
                    val playListsTable = PlayListsTable()
                    playListsTable.id = item.id
                    playListsTable.playListId = item.playListId
                    playListsTable.playListImage = item.playListImage
                    playListsTable.name = item.playListName
                    playListsTable.description = item.description
                    playListsTable.viewType = 2
                    playLists.add(playListsTable)
                }
            }
        }

        if (playLists.isNotEmpty()) {
            tvNoDataAvailable.visibility = View.GONE
            rvMixlists.visibility = View.VISIBLE
            mixlistAdapter = PartyModeMixlistsAdapter(this, playLists)
            rvMixlists.adapter = mixlistAdapter
            mixlistAdapter.notifyItemRangeChanged(0, playLists.size - 1)
        } else {
            tvNoDataAvailable.visibility = View.VISIBLE
            rvMixlists.visibility = View.GONE
        }
    }*/
}