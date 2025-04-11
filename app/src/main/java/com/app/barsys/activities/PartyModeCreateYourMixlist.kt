package com.app.barsys.activities

import android.app.Activity
import android.content.DialogInterface
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.viewpager.widget.ViewPager
import com.app.barsys.R
import com.app.barsys.adapter.PartyModeCreateYourMixlistAdapter
import com.app.barsys.adapter.ViewPagerAdapter
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.database.AppDatabase
import com.app.barsys.database.UserPlayListRecipes
import com.app.barsys.database.UserPlayListsTable
import com.app.barsys.dialogs.ErrorDialog
import com.app.barsys.fragments.PartyModeCreateYourMixlistCocktailsFragment
import com.app.barsys.fragments.PartyModeCreateYourMixlistIngredientFragment
import com.app.barsys.interfaces.ResponseInterface
import com.app.barsys.models.RecipeModel
import com.app.barsys.utils.Config
import com.app.barsys.utils.Constants
import com.bumptech.glide.Glide
import com.google.gson.Gson
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import okhttp3.MultipartBody

class PartyModeCreateYourMixlist : BaseActivity(), ResponseInterface,
    PartyModeCreateYourMixlistAdapter.PartyModeRecipeDelete {
    private lateinit var backImg: ImageView
    private lateinit var mixListImageView: ImageView
    private lateinit var removeIv: ImageView
    private lateinit var editImageTv: TextView
    private lateinit var saveTv: TextView
    private lateinit var recipeTv: TextView
    private lateinit var mixDetailsViewPager: ViewPager
    private lateinit var mixListNameEt: EditText
    private lateinit var swipeLayout: LinearLayout
    private lateinit var tvCocktails: TextView
    private lateinit var tvIngredients: TextView
    private var imageUrl: Uri? = null
    private var mixListImageString = "none"
    private val singleImagePicker =
        registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
            uri?.let {
                imageUrl = uri
                removeIv.visibility = View.VISIBLE
                Glide.with(this).load(uri)
                    .placeholder(R.drawable.adddrinkimage)
                    .into(mixListImageView)
            }
        }
    private var mixListId = 0
    private val recipeList = ArrayList<RecipeModel>()
    private val partyModeCreateYourMixlistCocktailFragment =
        PartyModeCreateYourMixlistCocktailsFragment()
    private val partyModeCreateYourMixlistIngredientFragment =
        PartyModeCreateYourMixlistIngredientFragment()
    private lateinit var errorDialog: ErrorDialog
    private var count = 0


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_party_mode_create_your_mixlist)
        init()
    }

    private fun init() {
        backImg = findViewById(R.id.backImg)
        removeIv = findViewById(R.id.removeIv)
        saveTv = findViewById(R.id.saveTv)
        mixListNameEt = findViewById(R.id.mixListNameEt)
        recipeTv = findViewById(R.id.recipeTv)
        editImageTv = findViewById(R.id.editImageTv)
        mixListImageView = findViewById(R.id.mixListImageView)
        swipeLayout = findViewById(R.id.swipeLayout)
        tvCocktails = findViewById(R.id.tvCocktails)
        tvIngredients = findViewById(R.id.tvIngredients)
        mixDetailsViewPager = findViewById(R.id.recipeViewPager)
        errorDialog = ErrorDialog(this)
        clickListeners()
        setViewPagerButtons()
    }

    private fun setViewPagerButtons() {
        val buttons = listOf(tvCocktails, tvIngredients)
        setViewPager(mixDetailsViewPager, buttons)
        buttons.forEachIndexed { index, button ->
            button.setOnClickListener {
                // Change ViewPager page on button click
                mixDetailsViewPager.currentItem = index

                // Update button backgrounds
                updateButtonBackgrounds(index, buttons)
            }
        }
        updateButtonBackgrounds(0, buttons)
    }

    private fun setViewPager(viewPager: ViewPager, buttons: List<TextView>) {
        val fragmentAdapter = ViewPagerAdapter(supportFragmentManager)
        fragmentAdapter.addFragment(partyModeCreateYourMixlistCocktailFragment)
        fragmentAdapter.addFragment(partyModeCreateYourMixlistIngredientFragment)
        viewPager.adapter = fragmentAdapter
        viewPager.offscreenPageLimit = 2
        mixDetailsViewPager.addOnPageChangeListener(object : ViewPager.OnPageChangeListener {
            override fun onPageScrolled(
                position: Int,
                positionOffset: Float,
                positionOffsetPixels: Int
            ) {
            }

            override fun onPageSelected(position: Int) {
                updateButtonBackgrounds(position, buttons)
            }

            override fun onPageScrollStateChanged(state: Int) {}
        })
    }

    private fun updateButtonBackgrounds(selectedIndex: Int, buttons: List<TextView>) {
        buttons.forEachIndexed { index, button ->
            val isSelected = index == selectedIndex
            val backgroundResource =
                if (isSelected) R.drawable.capsule_shape_fill_round_corner else R.drawable.capsule_shape_gray_fill_round_corner_28
            val textColor =
                if (isSelected) resources.getColor(R.color.black) else resources.getColor(R.color.white)
            button.setBackgroundResource(backgroundResource)
            button.setTextColor(textColor)
        }
    }

    private fun clickListeners() {
        backImg.setOnClickListener {
            finish()
        }
        removeIv.setOnClickListener {
            imageUrl = null
            mixListImageString = "none"
            removeIv.visibility = View.GONE
            Glide.with(this).load("")
                .placeholder(R.drawable.adddrinkimage)
                .into(mixListImageView)
        }
        editImageTv.setOnClickListener {
            if (Constants.isStoragePermissionGranted(this)) {
                singleImagePicker.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
            } else {
                Constants.requestStoragePermission(this)
            }

        }
        saveTv.setOnClickListener {
            val playListName: String = mixListNameEt.text.toString().trim()

            if (playListName.equals("", ignoreCase = true)) {
                showToast(resources.getString(R.string.str_please_enter_playlist_name))
                return@setOnClickListener
            }

            if (recipeList.isEmpty()) {
                errorDialog.showerror(getString(R.string.str_please_add_at_least_one_recipe))
                return@setOnClickListener
            }

            if (imageUrl != null) {
                val part: MultipartBody.Part = getMultipartFromUri(this, imageUrl!!)!!
                uploadMedia(this, Constants.UploadImage, part)
            } else {
                uploadPlayList()
            }
        }
    }

    private fun uploadPlayList() {
        val playListName: String = mixListNameEt.text.toString().trim()
        val categoryPlayListsTable = UserPlayListsTable().apply {
            this.playListName = playListName
            this.playListImage = mixListImageString
            this.fkUserId = Config.getPrefInt(Constants.userId)
            this.id = mixListId
        }
        addUserPlaylist(this, categoryPlayListsTable, Constants.PostUserPlaylist)
    }

    override fun success(jsonElement: JsonElement?, tag: String?) {
        if (tag.equals(Constants.UploadImage, ignoreCase = true)) {
            if (jsonElement is JsonObject) {
                mixListImageString =
                    Config.getJsonString(jsonElement.getAsJsonObject(), "ImageUrl")
                uploadPlayList()
            }
        } else if (tag.equals(Constants.PostUserPlaylist, ignoreCase = true)) {
            if (jsonElement is JsonObject) {
                val id = Config.getJsonInt(jsonElement.asJsonObject, "id")
                val userPlayList = UserPlayListsTable.getPlayList(jsonElement)
                AppDatabase.getDatabase(this)?.userPlaylistDao()?.insert(userPlayList)

                if (id != 0) {
                    for (i in recipeList.indices) {
                        val userPlayListRecipes = UserPlayListRecipes()
                        userPlayListRecipes.fkPlayList = id
                        userPlayListRecipes.fkRecipeDisp = recipeList[i].id
                        userPlayListRecipes.fkCustomRecipeDisp = 0
                        userPlayListRecipes.fkUserId = Config.getPrefInt(Constants.userId)
                        userPlayListRecipes.addedByAdminId = Config.getPrefInt(Constants.userId)
                        userPlayListRecipes.lastModifiedByAdminId =
                            Config.getPrefInt(Constants.userId)

                        addUserPlaylistRecipes(
                            this,
                            userPlayListRecipes,
                            Constants.PostPlaylistRecipes
                        )
                    }
                }
            }
        } else if (tag.equals(Constants.PostPlaylistRecipes, ignoreCase = true)) {
            val userPlayListRecipes = UserPlayListRecipes.getRecipe(jsonElement)
            if (userPlayListRecipes != null) {
                AppDatabase.getDatabase(this)!!.userPlaylistRecipeDao()
                    .insert(userPlayListRecipes)
            }
            count++
            if (count == recipeList.size) {
                showToast(getString(R.string.str_playlist_added_successfully))
                finish()
            }
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == Constants.requestCodeForActivityResult && resultCode == Activity.RESULT_OK) {
            var recipe: RecipeModel?
            if (data != null) {
                val id = data.getIntExtra(Constants.recipeID, 0)
                if (id != 0) {
                    recipe = AppDatabase.getDatabase(this)?.recipeDao()?.getFromId(id)
                    if (recipe == null) {
                        val userRecipe = AppDatabase.getDatabase(this)?.userRecipeDao()?.getById(id)
                        if (userRecipe != null) {
                            val recipeModel = RecipeModel()
                            recipeModel.id = userRecipe.id
                            recipeModel.name = userRecipe.name
                            recipeModel.image = userRecipe.image
                            recipeModel.recipesIngredients = userRecipe.recipesIngredients
                            recipe = recipeModel
                        }
                    }

                    val recipeToAdd = recipe
                    if (recipeToAdd != null) {
                        val alreadyAdded = recipeList.any { it.id == recipeToAdd.id }
                        if (!alreadyAdded) {
                            recipeList.add(recipeToAdd)
                        } else {
                            errorDialog.showerror(getString(R.string.str_recipe_already_added))
                        }
                    }
                    setDefaultViews()
                }
            }
        }
    }

    private fun setDefaultViews() {
        if (recipeList.isEmpty()) {
            swipeLayout.visibility = View.GONE
            recipeTv.visibility = View.VISIBLE
        } else {
            swipeLayout.visibility = View.VISIBLE
            recipeTv.visibility = View.GONE
            partyModeCreateYourMixlistCocktailFragment.setRecipes(recipeList)
        }
    }

    override fun onActionDelete(id: Int) {
        deleteRecipe(id)
    }

    private fun deleteRecipe(id: Int) {
        AlertDialog.Builder(this, R.style.CustomAlertDialogStyle).apply {
            setCancelable(false)
            setMessage("Do you really want to Delete Recipe?")
            setPositiveButton("Ok") { dialog, which ->
                val recipe = recipeList.find { it.id == id }
                recipeList.remove(recipe)
                partyModeCreateYourMixlistCocktailFragment.setRecipes(recipeList)
                setDefaultViews()
                dialog.dismiss()
            }

            setNegativeButton("Cancel") { dialog, which ->
                dialog.dismiss()
            }
            show()
        }
    }

}