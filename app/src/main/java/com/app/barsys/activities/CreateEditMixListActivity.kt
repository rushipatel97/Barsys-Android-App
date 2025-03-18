package com.app.barsys.activities

import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.adapter.EditMixListRecipeAdapter
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.database.AppDatabase
import com.app.barsys.database.UserPlayListRecipes
import com.app.barsys.database.UserPlayListsTable
import com.app.barsys.interfaces.ResponseInterface
import com.app.barsys.models.CuratedIngredientsBaseModel
import com.app.barsys.models.CuratedIngredientsGarnishModel
import com.app.barsys.models.CuratedMixersBaseModel
import com.app.barsys.models.RecipeModel
import com.app.barsys.utils.AnalyticsEvent
import com.app.barsys.utils.Config
import com.app.barsys.utils.Config.Companion.getPrefInt
import com.app.barsys.utils.Constants
import com.app.barsys.utils.Constants.DeletePlaylistRecipe
import com.app.barsys.utils.Constants.PostPlaylistRecipes
import com.app.barsys.utils.Constants.PostUserPlaylist
import com.app.barsys.utils.Constants.UpdateUserPlaylist
import com.app.barsys.utils.Constants.requestStoragePermission
import com.app.barsys.utils.Constants.userId
import com.bumptech.glide.Glide
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import okhttp3.MultipartBody

class CreateEditMixListActivity : BaseActivity(), ResponseInterface,
    EditMixListRecipeAdapter.UpdateRecipe {
    private lateinit var backImg: ImageView
    private lateinit var mixListImageView: ImageView
    private lateinit var removeIv: ImageView
    private lateinit var titleTv: TextView
    private lateinit var editImageTv: TextView
    private lateinit var saveTv: TextView
    private lateinit var noDataFoundTv: TextView
    private lateinit var addDrinksTv: TextView
    private lateinit var mixListNameEt: EditText
    private lateinit var mixListRecipeRv: RecyclerView
    private var isFromEdit: Boolean = true
    private var recipeModelsList: ArrayList<RecipeModel> = ArrayList()
    private var imageUrl: Uri? = null
    var mixListImageString = "none"
    private val integers: ArrayList<Int> = ArrayList()
    private val oldIntegers: ArrayList<Int> = ArrayList()
    private val addDeletedIds: ArrayList<Int> = ArrayList()
    private var cnt = 0
    private var mixListId = 0
    private val STORAGE_PERMISSION_CODE = 101

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_create_edit_mix_list)
        init()
        setData()
    }

    private fun setData() {
        if (isFromEdit) {
            titleTv.text = "Edit your Mixlist"
            editImageTv.text = "Edit"
            var mixListName = intent.getStringExtra("mixListName")
            mixListNameEt.setText(mixListName)
            noDataFoundTv.visibility = View.GONE
            mixListRecipeRv.visibility = View.VISIBLE
            setRecipeData()
            setAdapter()
        } else {
            titleTv.text = "Create your Mixlist"
            editImageTv.text = "Add"
            noDataFoundTv.visibility = View.VISIBLE
            mixListRecipeRv.visibility = View.GONE
            val isFromRecipe = intent.getBooleanExtra("isFromRecipe", false)
            val recipeId = intent.getIntExtra("recipeId", 0)

            if (isFromRecipe) {
                noDataFoundTv.visibility = View.GONE
                mixListRecipeRv.visibility = View.VISIBLE
                integers.add(recipeId)
                val isCustom = intent.getBooleanExtra("isCustom", false)
                if (isCustom) {
                    if (setCustomRecipeData(recipeId) != null) {
                        recipeModelsList.add(setCustomRecipeData(recipeId)!!)
                    }
                } else {
                    recipeModelsList = AppDatabase.getDatabase(this)!!.recipeDao()!!
                        .getAllById(recipeId) as ArrayList<RecipeModel>
                }
                setAdapter()
            }
        }
    }

    private fun setCustomRecipeData(recipeId: Int): RecipeModel? {
        Log.d("TAG", "setCustomRecipeData: for mixlist: $recipeId")
        val userRecipeModel =
            AppDatabase.getDatabase(this)?.userRecipeDao()?.getById(recipeId)
        if (userRecipeModel == null) {
            return null
        } else {
            val stringBuilder = java.lang.StringBuilder()

            val recipeModel = RecipeModel()
            recipeModel.name = userRecipeModel.name
            recipeModel.additionalInstrucutions = userRecipeModel.additionalInstrucutions
            recipeModel.isCustom = 1
            recipeModel.id = userRecipeModel.id
            recipeModel.image = userRecipeModel.image
            recipeModel.description = userRecipeModel.description
            recipeModel.fkIngredientGlass = userRecipeModel.fkIngrediendGlass
            recipeModel.fkIngredientIce = userRecipeModel.fkIngredientIce
            recipeModel.iceQuantValue = userRecipeModel.iceQuantValue.toDouble()
            recipeModel.authorName = userRecipeModel.authorName
            recipeModel.likedByYou = userRecipeModel.likedByYou

            val bases: ArrayList<CuratedIngredientsBaseModel> = ArrayList()

            val userCuratedIngredientsBaseModel =
                AppDatabase.getDatabase(this)?.userCuratedIngredientsBaseDao()?.getAll(recipeId)

            for (mixer in userCuratedIngredientsBaseModel!!) {
                val curatedMixer = CuratedIngredientsBaseModel()
                curatedMixer.id = mixer.id
                curatedMixer.baseQuantValue = mixer.baseQuantValue!!.toDouble()
                curatedMixer.name = mixer.name
                bases.add(curatedMixer)
                stringBuilder.append(mixer.name).append(", ")
            }
            recipeModel.curatedIngredientsBaseModels = bases

            val mixers: ArrayList<CuratedMixersBaseModel> = ArrayList()

            val userCuratedMixersBaseModels =
                AppDatabase.getDatabase(this)?.userCuratedMixerBaseDao()?.getAll(recipeId)

            for (mixer in userCuratedMixersBaseModels!!) {
                val curatedMixer = CuratedMixersBaseModel()
                curatedMixer.id = mixer.id
                curatedMixer.mixerQuantValue = mixer.mixerQuantValue
                curatedMixer.mixerQuantMetric = mixer.mixerQuantMetric
                curatedMixer.name = mixer.name
                mixers.add(curatedMixer)
                stringBuilder.append(mixer.name).append(", ")
            }
            recipeModel.curatedMixersBaseModels = mixers

            val garnishes: ArrayList<CuratedIngredientsGarnishModel> = ArrayList()

            val userCuratedIngredientsGarnishModels =
                AppDatabase.getDatabase(this)?.userCuratedIngredientsGarnishDao()
                    ?.getAllById(recipeId)

            for (mixer in userCuratedIngredientsGarnishModels!!) {
                if (mixer.requiredExtra == 1) {
                    val curatedMixer = CuratedIngredientsGarnishModel()
                    curatedMixer.name = AppDatabase.getDatabase(this)?.garnishDao()
                        ?.getNameById(mixer.fkIngredientGarnish)
                    curatedMixer.fkIngredientGarnish = mixer.fkIngredientGarnish
                    curatedMixer.garnishQuantValue = mixer.garnishQuantValue!!.toDouble()
                    curatedMixer.garnishQuantMetric = mixer.garnishQuantMetric!!.toInt()
                    curatedMixer.requiredExtra = mixer.requiredExtra
                    garnishes.add(curatedMixer)
                    stringBuilder.append(curatedMixer.name).append(", ")
                }

            }
            var s = stringBuilder.toString().trim { it <= ' ' }
            if (s.endsWith(",")) {
                s = s.substring(0, s.length - 1)
            }
            s = s.split(",").joinToString(", ") { word ->
                word.trim().lowercase().replaceFirstChar {
                    if (it.isLowerCase()) it.titlecase() else it.toString()
                }
            }

            recipeModel.recipesIngredients = s
            recipeModel.curatedIngredientsGarnishModels = garnishes
            return recipeModel
        }
    }

    private fun setRecipeData() {
        val userPlayListsTable =
            intent.getParcelableExtra<UserPlayListsTable>("categoryPlayListsTable")
        userPlayListsTable?.let {
            mixListId = userPlayListsTable.playListId
            mixListNameEt.setText(userPlayListsTable.playListName)
            mixListImageString = userPlayListsTable.playListImage
            Glide.with(this).load(userPlayListsTable.playListImage)
                .placeholder(resources.getDrawable(R.drawable.adddrinkimage))
                .into(mixListImageView)

            if (userPlayListsTable.playListImage.isNotEmpty() && !userPlayListsTable.playListImage.equals(
                    "none",
                    true
                )
            ) {
                removeIv.visibility = View.VISIBLE
            } else {
                removeIv.visibility = View.GONE
            }

            val oldIntegerss = AppDatabase.getDatabase(this)!!.userPlaylistRecipeDao()
                .getAllIds(userPlayListsTable.playListId, getPrefInt(userId))
            val customOldIntegerss = AppDatabase.getDatabase(this)!!.userPlaylistRecipeDao()
                .getAllCustomIds(userPlayListsTable.playListId, getPrefInt(userId))

            for (i in oldIntegerss.indices) {
                if (oldIntegerss[i] != 0) {
                    oldIntegers.add(oldIntegerss[i])
                }
            }

            var isFromRecipe = intent.getBooleanExtra("isFromRecipe", false)
            if (isFromRecipe) {
                var recipeId = intent.getIntExtra("recipeId", 0)

                if (!oldIntegers.contains(recipeId)) {
                    oldIntegers.add(recipeId)
                    integers.add(recipeId)
                }

            }
            /*for (i in customOldIntegerss.indices) {
                if (customOldIntegerss[i] != 0) {
                    customOldIntegers.add(customOldIntegerss[i])
                }
            }*/

            /*recipeModelsList = AppDatabase.getDatabase(this)!!.recipeDao()!!
                .getAllById(oldIntegers) as ArrayList<RecipeModel>*/

            for (id in oldIntegers) {
                val recipeModel = AppDatabase.getDatabase(this)!!.recipeDao()!!.getFromId(id)

                if (recipeModel != null) {
                    recipeModelsList.add(recipeModel)
                } else {
                    if (setCustomRecipeData(id) != null) {
                        recipeModelsList.add(setCustomRecipeData(id)!!)
                    }
                }

            }
            /* userRecipeModels =
                 AppDatabase.getDatabase(this).userRecipeDao().getAllById(customOldIntegers)*/
        }

    }

    private fun setAdapter() {
        val readyAdapter = EditMixListRecipeAdapter(recipeModelsList, this, this)
        val layoutManager = LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)
        mixListRecipeRv.layoutManager = layoutManager
        mixListRecipeRv.adapter = readyAdapter
        mixListRecipeRv.onFlingListener = null

        AnalyticsEvent().setRecipeCountFromVerticalRecyclerView(
            mixListRecipeRv,
            this,
            recipeModelsList,
            mixListRecipeRv.layoutManager as LinearLayoutManager
        )
    }

    private fun init() {
        registerScreenName(javaClass.simpleName)

        backImg = findViewById(R.id.backImg)
        titleTv = findViewById(R.id.titleTv)
        mixListImageView = findViewById(R.id.mixListImageView)
        removeIv = findViewById(R.id.removeIv)
        mixListNameEt = findViewById(R.id.mixListNameEt)
        editImageTv = findViewById(R.id.editImageTv)
        mixListRecipeRv = findViewById(R.id.mixListRecipeRv)
        noDataFoundTv = findViewById(R.id.noDataFoundTv)
        addDrinksTv = findViewById(R.id.addDrinksTv)
        saveTv = findViewById(R.id.saveTv)
        backImg.setOnClickListener { finish() }
        isFromEdit = intent.getBooleanExtra("isFromEdit", true)
        addDrinksTv.setOnClickListener {
            val intent = Intent(this, RecipeListActivity::class.java)
            startActivityForResult(intent, 112)
        }
        removeIv.setOnClickListener {
            imageUrl = null
            mixListImageString = "none"
            removeIv.visibility = View.GONE
            Glide.with(this).load("")
                .placeholder(resources.getDrawable(R.drawable.adddrinkimage))
                .into(mixListImageView)
        }
        editImageTv.setOnClickListener {
            if (Constants.isStoragePermissionGranted(this)) {
                singleImagePicker.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
            } else {
                requestStoragePermission(this)
            }

        }
        saveTv.setOnClickListener {
            val playListName: String = mixListNameEt.text.toString().trim()

            if (playListName.equals("", ignoreCase = true)) {
                showToast(resources.getString(R.string.str_please_enter_playlist_name))
                return@setOnClickListener
            }
            if (isFromEdit) {
                if (recipeModelsList.isEmpty() && integers.isEmpty()) {
                    showToast(resources.getString(R.string.str_please_add_at_least_one_recipe))
                    return@setOnClickListener
                }
            } else {
                if (integers.isEmpty()) {
                    showToast(resources.getString(R.string.str_please_add_at_least_one_recipe))
                    return@setOnClickListener
                }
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
            this.fkUserId = getPrefInt(userId)
            this.id = mixListId
        }
        if (isFromEdit) {
            updateUserPlaylist(this, categoryPlayListsTable, mixListId, UpdateUserPlaylist)
        } else {
            addUserPlaylist(this, categoryPlayListsTable, PostUserPlaylist)
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 112 && resultCode == Activity.RESULT_OK && data != null) {
            val recipeId = data.getIntExtra("item", 0)
            val id = data.getIntExtra("id", 0)
            val item = AppDatabase.getDatabase(this)?.recipeDao()?.getFromId(recipeId)

            if (item != null) {
                if (integers.contains(item.id)) {
                    showToast(resources.getString(R.string.str_recipe_already_added))
                    return
                }
                if (recipeModelsList != null) {
                    for (i in recipeModelsList.indices) {
                        if (recipeModelsList.get(i).id == item.id) {
                            showToast(resources.getString(R.string.str_recipe_already_added))
                            return
                        }
                    }
                }
                integers.add(item.id)
                mixListRecipeRv.visibility = View.VISIBLE
                noDataFoundTv.visibility = View.GONE
                recipeModelsList.add(item)
                setAdapter()
            } else if (recipeId != 0) {
                val userRecipe =
                    AppDatabase.getDatabase(this)?.userRecipeDao()?.getById(recipeId)!!
                if (integers.contains(userRecipe.id)) {
                    showToast(resources.getString(R.string.str_recipe_already_added))
                    return
                }
                if (recipeModelsList != null) {
                    for (i in recipeModelsList.indices) {
                        if (recipeModelsList.get(i).id == userRecipe.id) {
                            showToast(resources.getString(R.string.str_recipe_already_added))
                            return
                        }
                    }
                }
                integers.add(userRecipe.id)
                mixListRecipeRv.visibility = View.VISIBLE
                noDataFoundTv.visibility = View.GONE

                if (setCustomRecipeData(recipeId) != null) {
                    recipeModelsList.add(setCustomRecipeData(recipeId)!!)
                }
                setAdapter()
            } else if (id != null && id != 0) {
                val isLike = data.getIntExtra("isLike", 0)
                recipeModelsList.find { it.id == id }?.likedByYou = isLike
                mixListRecipeRv.adapter!!.notifyDataSetChanged()
            }
        }
    }

    private val singleImagePicker =
        registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
            uri?.let {
                imageUrl = uri
                removeIv.visibility = View.VISIBLE
                Glide.with(this).load(uri)
                    .placeholder(resources.getDrawable(R.drawable.adddrinkimage))
                    .into(mixListImageView)
            }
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

                val userPlayListsTable = UserPlayListsTable.getPlayList(jsonElement)
                AppDatabase.getDatabase(this)!!.userPlaylistDao().insert(userPlayListsTable)

                if (id != 0) {
                    for (i in integers.indices) {
                        val userPlayListRecipes = UserPlayListRecipes()
                        userPlayListRecipes.fkPlayList = id
                        userPlayListRecipes.fkRecipeDisp = integers[i]
                        userPlayListRecipes.fkCustomRecipeDisp = 0
                        userPlayListRecipes.fkUserId = getPrefInt(userId)
                        userPlayListRecipes.addedByAdminId = getPrefInt(userId)
                        userPlayListRecipes.lastModifiedByAdminId = getPrefInt(userId)

                        addUserPlaylistRecipes(this, userPlayListRecipes, PostPlaylistRecipes)
                    }

                    for (i in addDeletedIds.indices) {
                        val idd = AppDatabase.getDatabase(this)!!.userPlaylistRecipeDao()
                            .getId(addDeletedIds[i], getPrefInt(userId))
                        deleteUserPlaylistRecipes(this, idd, DeletePlaylistRecipe)
                        AppDatabase.getDatabase(this)!!.userPlaylistRecipeDao()
                            .delete(addDeletedIds[i], getPrefInt(userId))
                    }

                    /*for (i in addCustomDeletedIds.indices) {
                        val idd = AppDatabase.getDatabase(this).userPlaylistRecipeDao().getCustomId(addCustomDeletedIds[i], getPrefInt(userId))
                        deleteUserPlaylistRecipes(this, idd, DeletePlaylistRecipe)
                        AppDatabase.getDatabase(this).userPlaylistRecipeDao().deleteCustom(addCustomDeletedIds[i], getPrefInt(userId))
                    }*/
                } else {
                    finish()
                }
            }

        } else if (tag.equals(PostPlaylistRecipes, ignoreCase = true) || tag.equals(
                DeletePlaylistRecipe,
                ignoreCase = true
            )
        ) {
            var isFromRecipe = intent.getBooleanExtra("isFromRecipe", false)
            if (!tag.equals(DeletePlaylistRecipe, ignoreCase = true)) {
                val userPlayListRecipes = UserPlayListRecipes.getRecipe(jsonElement)
                if (userPlayListRecipes != null) {
                    AppDatabase.getDatabase(this)!!.userPlaylistRecipeDao()
                        .insert(userPlayListRecipes)
                }
            }

            cnt++
            if (isFromEdit) {
                if (cnt == integers.size + addDeletedIds.size /*+ addCustomDeletedIds.size*/) {
                    Toast.makeText(
                        this,
                        resources.getString(R.string.str_playlist_updated_successfully),
                        Toast.LENGTH_SHORT
                    ).show()

                    var isFromRecipe = intent.getBooleanExtra("isFromRecipe", false)
                    if (!isFromRecipe) {
                        setResult(RESULT_OK)
                    }

                    finish()
                }
            } else {
                if (cnt == integers.size) {
                    Toast.makeText(
                        this,
                        resources.getString(R.string.str_playlist_added_successfully),
                        Toast.LENGTH_SHORT
                    ).show()

                    if (!isFromRecipe) {
                        setResult(RESULT_OK)
                    }

                    finish()
                }
            }

        } else if (tag.equals(UpdateUserPlaylist, true)) {
            val userPlayListsTable = UserPlayListsTable.getPlayList(jsonElement)
            AppDatabase.getDatabase(this)!!.userPlaylistDao().updatesByPlayListId(
                userPlayListsTable.playListId, userPlayListsTable.playListName,
                userPlayListsTable.playListImage, userPlayListsTable.description
            )

            for (i in integers.indices) {
                val userPlayListRecipes = UserPlayListRecipes()
                userPlayListRecipes.fkPlayList = mixListId
                userPlayListRecipes.fkRecipeDisp = integers[i]
                userPlayListRecipes.fkCustomRecipeDisp = 0
                userPlayListRecipes.fkUserId = getPrefInt(userId)
                userPlayListRecipes.addedByAdminId = getPrefInt(userId)
                userPlayListRecipes.lastModifiedByAdminId = getPrefInt(userId)

                addUserPlaylistRecipes(this, userPlayListRecipes, PostPlaylistRecipes)
            }

            for (i in addDeletedIds.indices) {
                val idd = AppDatabase.getDatabase(this)!!.userPlaylistRecipeDao()
                    .getId(addDeletedIds[i], getPrefInt(userId))
                deleteUserPlaylistRecipes(this, idd, DeletePlaylistRecipe)
                AppDatabase.getDatabase(this)!!.userPlaylistRecipeDao()
                    .delete(addDeletedIds[i], getPrefInt(userId))
            }

            /*  for (i in addCustomDeletedIds.indices) {
                  val idd = AppDatabase.getDatabase(this).userPlaylistRecipeDao().getCustomId(addCustomDeletedIds[i], getPrefInt(userId))
                  deleteUserPlaylistRecipes(this, idd, DeletePlaylistRecipe)
                  AppDatabase.getDatabase(this).userPlaylistRecipeDao().deleteCustom(addCustomDeletedIds[i], getPrefInt(userId))
              }*/

            if (/*addCustomDeletedIds.isEmpty() &&*/ addDeletedIds.isEmpty() && integers.isEmpty()) {
                Toast.makeText(
                    this,
                    resources.getString(R.string.str_playlist_updated_successfully),
                    Toast.LENGTH_SHORT
                ).show()
                var isFromRecipe = intent.getBooleanExtra("isFromRecipe", false)
                if (!isFromRecipe) {
                    setResult(RESULT_OK)
                }
                finish()
            }

        }
    }

    override fun deleteRecipe(recipeId: Int) {
        var isDelete = true
        if (integers.contains(recipeId)) {
            integers.remove(recipeId)
            isDelete = false
        }

        if (isDelete) {
            addDeletedIds.add(recipeId)
        }

        recipeModelsList?.let { models ->
            val iterator = models.iterator()
            while (iterator.hasNext()) {
                val model = iterator.next()
                if (model.id == recipeId) {
                    iterator.remove()
                    break
                }
            }
        }
        if (recipeModelsList.isEmpty()) {
            mixListRecipeRv.visibility = View.GONE
            noDataFoundTv.visibility = View.VISIBLE
        }

    }

    @RequiresApi(Build.VERSION_CODES.M)
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == STORAGE_PERMISSION_CODE) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                singleImagePicker.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
            } else {
                // Permission denied, show an alert dialog to navigate to app settings
                Constants.showSettingsAlertDialog(this, packageName)
            }
        }
    }

}