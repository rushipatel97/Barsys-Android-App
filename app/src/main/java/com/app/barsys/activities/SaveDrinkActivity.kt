package com.app.barsys.activities

import android.app.Activity
import android.app.AlertDialog
import android.app.Dialog
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.text.Editable
import android.text.Html
import android.text.TextWatcher
import android.util.Log
import android.view.LayoutInflater
import android.view.Window
import android.widget.ArrayAdapter
import android.widget.CheckBox
import android.widget.EditText
import android.widget.ImageView
import android.widget.ListView
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.appcompat.widget.AppCompatEditText
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.adapter.AddIngredientsDialogAdapter
import com.app.barsys.adapter.SelectedIngredientsMixerAndGarnishAdapter
import com.app.barsys.application.BarsysApplication
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.database.AppDatabase
import com.app.barsys.database.GlassModel
import com.app.barsys.database.IceModel
import com.app.barsys.dialogs.ErrorDialog
import com.app.barsys.interfaces.ResponseInterface
import com.app.barsys.models.CuratedIngredientsGarnishModel
import com.app.barsys.models.LiquorAndMixerItemModel
import com.app.barsys.models.PostRecipeModel
import com.app.barsys.models.RecipeModel
import com.app.barsys.models.UserCuratedIngredientsBaseModel
import com.app.barsys.models.UserCuratedIngredientsGarnishModel
import com.app.barsys.models.UserCuratedMixersBaseModel
import com.app.barsys.models.UserGarnish
import com.app.barsys.models.UserIngredients
import com.app.barsys.models.UserMixerModel
import com.app.barsys.models.UserRecipeModel
import com.app.barsys.utils.Commons
import com.app.barsys.utils.Config
import com.app.barsys.utils.Config.Companion.getPrefInt
import com.app.barsys.utils.Constants
import com.app.barsys.utils.Constants.STORAGE_PERMISSION_CODE
import com.app.barsys.utils.Constants.UploadImage
import com.app.barsys.utils.Constants.UserRecipePostApiCall
import com.app.barsys.utils.Constants.UserRecipePutApiCall
import com.app.barsys.utils.Constants.checkAdditionalIngredientQuantities
import com.app.barsys.utils.Constants.checkQuantities
import com.app.barsys.utils.Constants.isCustomRecipeAdded
import com.app.barsys.utils.Constants.userId
import com.app.barsys.utils.DrinkSavedDialog
import com.app.barsys.utils.IngredientsDeleteDialog
import com.app.barsys.utils.MoreOptionCustomDialog
import com.bumptech.glide.Glide
import com.google.gson.Gson
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.urbanairship.UAirship
import okhttp3.MultipartBody
import java.text.DecimalFormat
import kotlin.math.round

class SaveDrinkActivity : BaseActivity(), ResponseInterface,
    SelectedIngredientsMixerAndGarnishAdapter.UpdateQuantity,
    SelectedIngredientsMixerAndGarnishAdapter.IngredientsDialog,
    AddIngredientsDialogAdapter.AdapterCallback,
    IngredientsDeleteDialog.CustomTabIngredientDeleteInterface {

    private lateinit var ingredientsItemTextTv: TextView
    private lateinit var ingredientsItemCountTv: TextView
    private lateinit var garnishItemTextTv: TextView
    private lateinit var garnishItemCountTv: TextView
    private lateinit var additionalItemCountTv: TextView
    private lateinit var saveTv: TextView
    private lateinit var iceTextTv: TextView
    private lateinit var glassTextTv: TextView
    private lateinit var mixerItemTextTv: TextView
    private lateinit var mixerItemCountTv: TextView
    private lateinit var additionalIngredientItemTextTv: TextView
    private lateinit var ingredientsRv: RecyclerView
    private lateinit var additionalGarnishRv: RecyclerView
    private lateinit var mixerRv: RecyclerView
    private lateinit var garnishRv: RecyclerView
    private lateinit var backImg: ImageView
    private lateinit var addMixerLayout: RelativeLayout
    private lateinit var addIngredientLayout: RelativeLayout
    private lateinit var addGarnishLayout: RelativeLayout
    private lateinit var glassLayout: RelativeLayout
    private lateinit var iceLayout: RelativeLayout
    private lateinit var addAdditionalIngredientLayout: RelativeLayout
    private lateinit var drinkNameEt: AppCompatEditText
    private lateinit var extraEt: EditText
    private lateinit var aboutEt: EditText
    private lateinit var drinkImageView: ImageView
    private lateinit var moreIv: ImageView
    private lateinit var addImageTv: TextView
    private lateinit var cbZeroProof: CheckBox
    private lateinit var cb360Recipe: CheckBox
    private lateinit var descriptionEt: AppCompatEditText
    private var str_zero_proof = ""
    private lateinit var errorDialog: ErrorDialog
    private lateinit var drinkSavedDialog: DrinkSavedDialog
    private var mixerItemList = ArrayList<LiquorAndMixerItemModel>()
    private var liquorItemList = ArrayList<LiquorAndMixerItemModel>()
    private var garnishItemList = ArrayList<LiquorAndMixerItemModel>()
    private var additionalIngredientsItemList = ArrayList<LiquorAndMixerItemModel>()
    private lateinit var ingredientsDeleteDialog: IngredientsDeleteDialog
    private val ingredient = 0
    private val mixer = 1
    private val garnish = 2
    private val additionalIngredients = 3
    private var iceId = 0
    private var glassId = 0
    private var imageUrl: Uri? = null
    private var drinkImageString = "none"
    private var additionalInstruction = ""
    private var description = ""
    var isMlSelect = true
    var isCustom = false
    private var ingredientSelectionDialog: Dialog? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_save_drink)

        UAirship.shared().analytics.trackScreen(this.javaClass.simpleName)

        init()
        setIngredientsData()
        setMixerData()
        setGarnishData(true)
        setAdditionalIngredientData(true)
        //  setIceSpinner()
        //  setGlassSpinner()
    }

    private fun setGarnishData(isFirst: Boolean) {
        if (isFirst) {
            val garnishes: ArrayList<LiquorAndMixerItemModel> = ArrayList()

            for (gar in garnishItemList) {
                if (gar.isCustom == 0) {
                    garnishes.add(gar)
                }
            }
            garnishItemList.clear()
            garnishItemList.addAll(garnishes)
        }

        val totalQty = garnishItemList.sumOf { it.qty }
        garnishItemTextTv.text = totalQty.toString()

        val readyAdapter =
            SelectedIngredientsMixerAndGarnishAdapter(garnishItemList, this, garnish, this)
        val layoutManager = LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)
        garnishItemCountTv.text = "(" + garnishItemList.size + ")"
        garnishRv.layoutManager = layoutManager
        garnishRv.adapter = readyAdapter
        garnishRv.onFlingListener = null
        if (str_zero_proof == "1") readyAdapter.setZeroProofIdentification(str_zero_proof)

        /*  AnalyticsEvent().setIngredientCountFromVerticalRecyclerView(
              garnishRv, this, null,
              null, garnishItemList,
              garnishRv.layoutManager as LinearLayoutManager
          )*/
    }


    private fun setAdditionalIngredientData(isFirst: Boolean) {

        if (isFirst) {
            val garnishes: ArrayList<LiquorAndMixerItemModel> = ArrayList()
            for (gar in garnishItemList) {
                if (gar.isCustom == 1) {
                    garnishes.add(gar)
                }
            }
            additionalIngredientsItemList.addAll(garnishes)
        }
        val totalQty = additionalIngredientsItemList.sumOf { it.qty }
        additionalIngredientItemTextTv.text = totalQty.toString()

        val readyAdapter = SelectedIngredientsMixerAndGarnishAdapter(
            additionalIngredientsItemList, this, additionalIngredients, this
        )
        val layoutManager = LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)
        additionalItemCountTv.text = "(" + additionalIngredientsItemList.size + ")"
        additionalGarnishRv.layoutManager = layoutManager
        additionalGarnishRv.adapter = readyAdapter
        additionalGarnishRv.onFlingListener = null
        if (str_zero_proof == "1") readyAdapter.setZeroProofIdentification(str_zero_proof)

        /* AnalyticsEvent().setIngredientCountFromVerticalRecyclerView(
             additionalGarnishRv, this, null,
             null, additionalIngredientsItemList,
             additionalGarnishRv.layoutManager as LinearLayoutManager
         )*/
    }

    private fun setGlassSpinner() {
        val glassModels: List<GlassModel> = AppDatabase.getDatabase(this)!!.glassDao()!!.all
        val glassStrings = java.util.ArrayList<String>()
        val glassids = java.util.ArrayList<Int>()
        for (i in glassModels.indices) {
            glassStrings.add(glassModels[i].name)
            glassids.add(glassModels[i].id)
        }
        glassLayout.setOnClickListener {
            showSpinnerDialog(glassStrings, false, glassids)
        }
    }

    private fun setIceSpinner() {
        val iceModels: List<IceModel> = AppDatabase.getDatabase(this)!!.iceDao()!!.all

        val iceStrings = java.util.ArrayList<String>()
        val iceIds = java.util.ArrayList<Int>()
        for (i in iceModels.indices) {
            iceStrings.add(iceModels[i].iceName)
            iceIds.add(iceModels[i].id)
        }
        iceLayout.setOnClickListener {
            showSpinnerDialog(iceStrings, true, iceIds)
        }

    }

    private fun showSpinnerDialog(
        items: ArrayList<String>, isIceSelected: Boolean, ids: ArrayList<Int>
    ) {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_spinner, null)
        val listView = dialogView.findViewById<ListView>(R.id.listView)
        val adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, items)
        listView.adapter = adapter

        val dialog =
            AlertDialog.Builder(this, R.style.CustomAlertDialogStyle).setTitle("Select an item")
                .setView(dialogView).setNegativeButton("Cancel") { dialog, _ ->
                    dialog.dismiss()
                }.show()

        listView.setOnItemClickListener { _, _, position, _ ->
            val selectedItem = items[position]
            if (isIceSelected) {
                iceTextTv.text = selectedItem
                iceId = ids[position]
            } else {
                glassTextTv.text = selectedItem
                glassId = ids[position]
            }

            dialog.dismiss()
        }
    }

    private fun init() {
        ingredientsItemTextTv = findViewById(R.id.ingredientsItemTextTv)
        ingredientsItemCountTv = findViewById(R.id.ingredientsItemCountTv)
        mixerItemTextTv = findViewById(R.id.mixerItemTextTv)
        ingredientsRv = findViewById(R.id.ingredientsRv)
        mixerItemCountTv = findViewById(R.id.mixerItemCountTv)
        addMixerLayout = findViewById(R.id.addMixerLayout)
        addIngredientLayout = findViewById(R.id.addIngredientLayout)
        mixerRv = findViewById(R.id.mixerRv)
        backImg = findViewById(R.id.back_img)
        saveTv = findViewById(R.id.saveTv)
        glassLayout = findViewById(R.id.glassLayout)
        iceLayout = findViewById(R.id.iceLayout)
        iceTextTv = findViewById(R.id.iceTextTv)
        glassTextTv = findViewById(R.id.glassTextTv)
        addGarnishLayout = findViewById(R.id.addGarnishLayout)
        garnishRv = findViewById(R.id.garnishRv)
        garnishItemTextTv = findViewById(R.id.garnishItemTextTv)
        garnishItemCountTv = findViewById(R.id.garnishItemCountTv)
        drinkNameEt = findViewById(R.id.drinkNameEt)
        extraEt = findViewById(R.id.extraEt)
        aboutEt = findViewById(R.id.aboutEt)
        descriptionEt = findViewById(R.id.descriptionEt)
        additionalIngredientItemTextTv = findViewById(R.id.additionalIngredientItemTextTv)
        additionalItemCountTv = findViewById(R.id.additionalItemCountTv)
        additionalGarnishRv = findViewById(R.id.additionalGarnishRv)
        addAdditionalIngredientLayout = findViewById(R.id.addAdditionalIngredientLayout)
        drinkImageView = findViewById(R.id.drinkImageView)
        addImageTv = findViewById(R.id.addImageTv)
        moreIv = findViewById(R.id.moreIv)
        cbZeroProof = findViewById(R.id.zeroproof)
        cb360Recipe = findViewById(R.id.chkbox360)
        errorDialog = ErrorDialog(this)
        ingredientsDeleteDialog = IngredientsDeleteDialog(this, this)
        drinkSavedDialog = DrinkSavedDialog(this)

        backImg.setOnClickListener { finish() }

        iceId = AppDatabase.getDatabase(this)?.iceDao()?.getIdByName("Cubes")!!
        glassId = AppDatabase.getDatabase(this)?.glassDao()?.getGlassIdByName("Beer Goblet")!!
        isMlSelect = Config.getPrefBooleanDefTrue(Constants.isMlSelect)
        val fromRecipeDetails = intent.getBooleanExtra("fromRecipeDetails", false)
        isCustom = intent.getBooleanExtra("isCustom", false)

        if (fromRecipeDetails) {
            val recipeId = intent.getIntExtra("recipeId", 0)

            if (isCustom) {
                val recipeModel = RecipeModel()
                val userRecipeModel =
                    AppDatabase.getDatabase(this)?.userRecipeDao()?.getById(recipeId)!!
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
                recipeModel.additionalInstrucutions = userRecipeModel.additionalInstrucutions

                if (userRecipeModel.image.isNotEmpty()) {
                    drinkImageString = userRecipeModel.image
                }

                /* val mixers: ArrayList<CuratedMixersBaseModel> = ArrayList()

                 val userCuratedMixersBaseModels =
                     AppDatabase.getDatabase(this)?.userCuratedMixerBaseDao()?.getAll(recipeId)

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
                 recipeModel.curatedMixersBaseModels = mixers*/

                /*val bases: ArrayList<CuratedIngredientsBaseModel> = ArrayList()

                val userCuratedIngredientsBaseModel =
                    AppDatabase.getDatabase(this)?.userCuratedIngredientsBaseDao()?.getAll(recipeId)

                for (mixer in userCuratedIngredientsBaseModel!!) {
                    val curatedMixer = CuratedIngredientsBaseModel()
                    curatedMixer.id = mixer.id
                    curatedMixer.baseQuantValue = mixer.baseQuantValue!!.toDouble()
                    curatedMixer.fkIngredientBase = mixer.fkIngredientBase!!
                    curatedMixer.fkNewIngredientBase = mixer.fkNewIngredientBase!!
                    curatedMixer.name = mixer.name
                    bases.add(curatedMixer)
                }
                recipeModel.curatedIngredientsBaseModels = bases*/

                val garnishes: ArrayList<CuratedIngredientsGarnishModel> = ArrayList()

                val userCuratedIngredientsGarnishModels =
                    AppDatabase.getDatabase(this)?.userCuratedIngredientsGarnishDao()
                        ?.getAllById(recipeId)

                for (mixer in userCuratedIngredientsGarnishModels!!) {
                    val curatedMixer = CuratedIngredientsGarnishModel()
                    curatedMixer.name = AppDatabase.getDatabase(this)?.garnishDao()
                        ?.getNameById(mixer.fkIngredientGarnish)
                    curatedMixer.fkIngredientGarnish = mixer.fkIngredientGarnish
                    curatedMixer.garnishQuantValue = mixer.garnishQuantValue!!.toDouble()
                    if (mixer.garnishQuantMetric!!.isNullOrEmpty()) {
                        curatedMixer.garnishQuantMetric = 0
                    } else {
                        curatedMixer.garnishQuantMetric = mixer.garnishQuantMetric!!.toInt()
                    }
                    curatedMixer.requiredExtra = mixer.requiredExtra
                    garnishes.add(curatedMixer)
                }
                recipeModel.curatedIngredientsGarnishModels = garnishes

                str_zero_proof = userRecipeModel.zero_proof
                cbZeroProof.isChecked = str_zero_proof == "1"
                cb360Recipe.isChecked = userRecipeModel.barsys_360_recipe == "1"

                setRecipeModelData(recipeModel)
            } else {
                var recipeModel = AppDatabase.getDatabase(this)?.recipeDao()?.getFromId(recipeId)
                if (recipeModel != null) {
                    recipeModel = Config.getRecipe(this, recipeModel)
                    recipeModel.curatedIngredientsGarnishModels =
                        AppDatabase.getDatabase(this)?.curatedIngredientsGarnishDao()
                            ?.getAll(recipeId) as ArrayList<CuratedIngredientsGarnishModel>

                    if (recipeModel.image.isNotEmpty()) {
                        drinkImageString = recipeModel.image
                    }
                    additionalInstruction = recipeModel.additionalInstrucutions
                    setRecipeModelData(recipeModel)
                }
            }
        } else {
            mixerItemList =
                (intent.getSerializableExtra("mixerItemList") as? ArrayList<LiquorAndMixerItemModel>)!!
            liquorItemList =
                (intent.getSerializableExtra("liquorItemList") as? ArrayList<LiquorAndMixerItemModel>)!!
            if (iceId != 0) {
                val ice = AppDatabase.getDatabase(this)?.iceDao()?.getById(iceId)
                iceTextTv.text = ice
            }

            if (BarsysApplication.whichDeviceSelect == Constants.IS_BARSYS_360) {
                for (liquor in liquorItemList) {
                    Log.e("checkItemId", ": liquor " + liquor.id)
                    /*liquor.parentId = liquor.id
                    liquor.parentTitle = liquor.title
                    liquor.id = 0
                    liquor.title = "Select Liquor"*/
                    var parent_zero_proof = "0"
                    liquor.parentId = liquor.id
                    liquor.parentTitle = liquor.title
                    liquor.id = 0
                    liquor.title = "Select Liquor"
                    val liqueur_zero_proof = AppDatabase.getDatabase(this)?.ingredientsDao()
                        ?.getIngredientsByParentId(liquor.parentId)
                    if (!liqueur_zero_proof.isNullOrEmpty()) {
                        for (item in liqueur_zero_proof) {
                            if (item?.zero_proof!! == "1") {
                                parent_zero_proof = item.zero_proof!!
                                break
                            }
                        }
                    }
                    liquor.zeroProof = parent_zero_proof
                }
                for (mixer in mixerItemList) {
                    Log.e("checkItemId", ": mixer " + mixer.id)
                    /*mixer.parentId = mixer.id
                    mixer.parentTitle = mixer.title
                    mixer.id = 0
                    mixer.title = "Select Mixer"*/
                    var parent_zero_proof = "1"
                    mixer.parentId = mixer.id
                    mixer.parentTitle = mixer.title
                    mixer.id = 0
                    mixer.title = "Select Mixer"
                    val mixer_zero_proof = AppDatabase.getDatabase(this)?.mixersDao()
                        ?.getIngredientsByParentId(mixer.parentId)
                    if (!mixer_zero_proof.isNullOrEmpty()) {
                        for (item in mixer_zero_proof) {
                            if (item?.zero_proof!! == "1") {
                                parent_zero_proof = item.zero_proof!!
                                break
                            }
                        }
                    }
                    mixer.zeroProof = parent_zero_proof
                }
            }
            //isMlSelect = true
        }


        addIngredientLayout.setOnClickListener {
            if (!craftValidation()) {
                return@setOnClickListener
            }
            val intent = Intent(this, AddLiquorAndMixerActivity::class.java)
            intent.putExtra("isLiquorSelect", true)
            intent.putExtra(Constants.isZeroProof, str_zero_proof)
            startActivityForResult(intent, 111)
        }
        addMixerLayout.setOnClickListener {
            if (!craftValidation()) {
                return@setOnClickListener
            }
            val intent = Intent(this, AddLiquorAndMixerActivity::class.java)
            intent.putExtra("isLiquorSelect", false)
            intent.putExtra(Constants.isZeroProof, str_zero_proof)
            startActivityForResult(intent, 111)
        }
        addGarnishLayout.setOnClickListener {
            val intent = Intent(this, AddLiquorAndMixerActivity::class.java)
            intent.putExtra("isGarnishSelect", 1)
            intent.putExtra(Constants.isZeroProof, str_zero_proof)
            startActivityForResult(intent, 111)
        }
        addAdditionalIngredientLayout.setOnClickListener {
            val intent = Intent(this, AddLiquorAndMixerActivity::class.java)
            intent.putExtra("isGarnishSelect", 0)
            intent.putExtra(Constants.isZeroProof, str_zero_proof)
            startActivityForResult(intent, 111)
        }
        iceLayout.setOnClickListener {
            val intent = Intent(this, AddLiquorAndMixerActivity::class.java)
            intent.putExtra("isIceSelect", 1)
            startActivityForResult(intent, 111)
        }
        glassLayout.setOnClickListener {
            val intent = Intent(this, AddLiquorAndMixerActivity::class.java)
            intent.putExtra("isIceSelect", 0)
            startActivityForResult(intent, 111)
        }
        addImageTv.setOnClickListener {
            if (Constants.isStoragePermissionGranted(this)) {
                singleImagePicker.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
            } else {
                Constants.requestStoragePermission(this)
            }
        }
        saveTv.setOnClickListener {
            if (cb360Recipe.isChecked && (liquorItemList.size + mixerItemList.size > 6)) {
                Config.set360RecipeAlert(
                    this, cb360Recipe, getString(R.string.only_6_ingredients_allowed)
                )
                return@setOnClickListener
            }

            if (cbZeroProof.isChecked && (zeroLiqueurValidation() || zeroMixerValidation())) {
                errorDialog.showerror(getString(R.string.only_zero_proof_ingredients))
                setIngredientsData()
                setMixerData()
                setAdditionalIngredientData(false)
                setGarnishData(false)
                return@setOnClickListener
            }

            val drinkName: String = drinkNameEt.text.toString().trim()

            if (drinkName.equals("", ignoreCase = true)) {
                showToast(resources.getString(R.string.str_please_enter_drink_name))
                return@setOnClickListener
            }

            if (liquorItemList.isEmpty() && mixerItemList.isEmpty()) {
                showToast(resources.getString(R.string.str_please_select_liquor_or_mixer))
                return@setOnClickListener
            }

            if (BarsysApplication.whichDeviceSelect == Constants.IS_BARSYS_360) {
                if (liquorItemList.isNotEmpty()) {
                    val isLiquorisEmpty = liquorItemList.any { it.id == 0 }

                    if (isLiquorisEmpty) {
                        showToast("Please Select Liquor from dropdown menu")
                        return@setOnClickListener
                    }

                }
                if (mixerItemList.isNotEmpty()) {
                    val isLiquorisEmpty = mixerItemList.any { it.id == 0 }

                    if (isLiquorisEmpty) {
                        showToast("Please Select Mixer from dropdown menu")
                        return@setOnClickListener
                    }
                }
            }


            if (liquorItemList.isNotEmpty() && checkQuantities(liquorItemList)) {
                var isMlSelect = Config.getPrefBooleanDefTrue(Constants.isMlSelect)
                if (isMlSelect) {
                    showToast(resources.getString(R.string.str_enter_liquor_quantity_5ml_or_above))
                } else {
                    showToast(resources.getString(R.string.str_enter_liquor_quantity_0_2_oz_or_above))
                }
                return@setOnClickListener
            }

            if (mixerItemList.isNotEmpty() && checkQuantities(mixerItemList)) {
                var isMlSelect = Config.getPrefBooleanDefTrue(Constants.isMlSelect)
                if (isMlSelect) {
                    showToast(resources.getString(R.string.str_enter_mixer_quantity_5ml_or_above))
                } else {
                    showToast(resources.getString(R.string.str_enter_mixer_quantity_0_2_oz_or_above))
                }
                return@setOnClickListener
            }

            if (additionalIngredientsItemList.isNotEmpty()) {
                if (!checkAdditionalIngredientQuantities(additionalIngredientsItemList)) {
                    showToast(resources.getString(R.string.str_enter_additional_ingredient_quantity))
                    return@setOnClickListener
                }

            }

            if (imageUrl != null) {
                val part: MultipartBody.Part = getMultipartFromUri(this, imageUrl!!)!!
                uploadMedia(this, UploadImage, part)
            } else {
                uploadRecipeData()
            }
        }
        moreIv.setOnClickListener {
            val customDialog = MoreOptionCustomDialog(this, moreIv)
            customDialog.show()
        }

        cb360Recipe.setOnClickListener {
            if (cb360Recipe.isChecked) {
                Log.d("TAG", "init: ${liquorItemList.size}, ${mixerItemList.size}")
                if (liquorItemList.size + mixerItemList.size > 6) {
                    Config.set360RecipeAlert(
                        this, cb360Recipe, getString(R.string.only_6_ingredients_allowed)
                    )
                }
            }
        }
        cbZeroProof.setOnClickListener {
            str_zero_proof = if (cbZeroProof.isChecked) {
                "1"
            } else {
                "0"
            }
            if (cbZeroProof.isChecked && (zeroLiqueurValidation() || zeroMixerValidation())) {
                errorDialog.showerror(getString(R.string.only_zero_proof_ingredients))
            }
            setIngredientsData()
            setMixerData()
            setAdditionalIngredientData(false)
            setGarnishData(false)
        }
    }

    private fun craftValidation(): Boolean {
        val totalSize = liquorItemList.size + mixerItemList.size

        if (cb360Recipe.isChecked) {
            if (totalSize >= 6) {
                Config.set360RecipeAlert(
                    this, cb360Recipe, getString(R.string.only_6_ingredients_allowed)
                )
                return false
            }
        }

        return true
    }

    private fun zeroLiqueurValidation(): Boolean {
        var isAlcoholic: Boolean = false
        for (liqueur in liquorItemList) {
            if (liqueur.zeroProof == "0") {
                isAlcoholic = true
                break
            }
        }
        return isAlcoholic
    }

    private fun zeroMixerValidation(): Boolean {
        var isAlcoholic: Boolean = false
        for (mixer in mixerItemList) {
            if (mixer.zeroProof == "0") {
                isAlcoholic = true
                break
            }
        }
        return isAlcoholic
    }

    private fun setRecipeModelData(recipeModel: RecipeModel) {
        mixerItemList =
            (intent.getSerializableExtra("mixerItemList") as? ArrayList<LiquorAndMixerItemModel>)!!
        liquorItemList =
            (intent.getSerializableExtra("liquorItemList") as? ArrayList<LiquorAndMixerItemModel>)!!
        val isFromEdit = intent.getBooleanExtra("isFromEdit", false)

        if (BarsysApplication.whichDeviceSelect == Constants.IS_BARSYS_360) {
            if (isFromEdit) {
                for (liquor in liquorItemList) {
                    val parentId = AppDatabase.getDatabase(this)!!.ingredientsDao()!!
                        .getParentIngredientId(liquor.id)
                    val parentName =
                        AppDatabase.getDatabase(this)!!.buParentIngredientDao().getName(parentId)
                    liquor.parentId = parentId
                    liquor.parentTitle = parentName

                    val liqueur_zero_proof = AppDatabase.getDatabase(this)?.ingredientsDao()
                        ?.getIngredientById(liquor.id)
                    liquor.zeroProof = liqueur_zero_proof?.zero_proof!!
                }
                for (mixer in mixerItemList) {
                    val parentId = AppDatabase.getDatabase(this)!!.mixersDao()!!
                        .getParentIngredientId(mixer.id)
                    val parentName =
                        AppDatabase.getDatabase(this)!!.buParentIngredientDao().getName(parentId)

                    mixer.parentId = parentId
                    mixer.parentTitle = parentName

                    val mixer_zero_proof =
                        AppDatabase.getDatabase(this)?.mixersDao()?.getIngredientsById(mixer.id)
                    mixer.zeroProof = mixer_zero_proof?.zero_proof!!
                }
            } else {
                for (liquor in liquorItemList) {
                    Log.e("checkItemId", "setRecipeModelData: liquor " + liquor.id)
                    var parent_zero_proof = "0"
                    liquor.parentId = liquor.id
                    liquor.parentTitle = liquor.title
                    liquor.id = 0
                    liquor.title = "Select Liquor"
                    val liqueur_zero_proof = AppDatabase.getDatabase(this)?.ingredientsDao()
                        ?.getIngredientsByParentId(liquor.parentId)
                    if (!liqueur_zero_proof.isNullOrEmpty()) {
                        for (item in liqueur_zero_proof) {
                            if (item?.zero_proof!! == "1") {
                                parent_zero_proof = item.zero_proof!!
                                break
                            }
                        }
                    }
                    liquor.zeroProof = parent_zero_proof
                }
                for (mixer in mixerItemList) {
                    Log.e("checkItemId", "setRecipeModelData: mixer " + mixer.id)
                    var parent_zero_proof = "1"
                    mixer.parentId = mixer.id
                    mixer.parentTitle = mixer.title
                    mixer.id = 0
                    mixer.title = "Select Mixer"
                    val mixer_zero_proof = AppDatabase.getDatabase(this)?.mixersDao()
                        ?.getIngredientsByParentId(mixer.parentId)
                    if (!mixer_zero_proof.isNullOrEmpty()) {
                        for (item in mixer_zero_proof) {
                            if (item?.zero_proof!! == "0") {
                                parent_zero_proof = item.zero_proof!!
                                break
                            }
                        }
                    }
                    mixer.zeroProof = parent_zero_proof
                }
            }
        } else {
            for (liquor in liquorItemList) {
                val liqueur_zero_proof =
                    AppDatabase.getDatabase(this)?.ingredientsDao()?.getIngredientById(liquor.id)
                liquor.zeroProof = liqueur_zero_proof?.zero_proof!!
            }
            for (mixer in mixerItemList) {
                val mixer_zero_proof =
                    AppDatabase.getDatabase(this)?.mixersDao()?.getIngredientsById(mixer.id)
                mixer.zeroProof = mixer_zero_proof?.zero_proof!!
            }
        }

        /*for (rM in recipeModel.curatedIngredientsBaseModels) {
            liquorItemList.add(
                LiquorAndMixerItemModel(
                    rM.name,
                    "",
                    false,
                    "",
                    rM.baseQuantValue,
                    rM.fkIngredientBase,
                    0,
                    0,
                    zeroProof = str_zero_proof
                )
            )
        }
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
                    0,
                    zeroProof = str_zero_proof
                )
            )
        }*/
        for (rM in recipeModel.curatedIngredientsGarnishModels) {
            val garnish =
                AppDatabase.getDatabase(this)?.garnishDao()?.getGarnishById(rM.fkIngredientGarnish)
            val garnishData = LiquorAndMixerItemModel(
                garnish?.name!!,
                "",
                false,
                "",
                rM.garnishQuantValue,
                rM.fkIngredientGarnish,
                0,
                rM.requiredExtra,
                zeroProof = garnish.zero_proof,
                garnishQuantMetric = rM.garnishQuantMetric.toString(),
            )
            if (rM.requiredExtra == 1) {
                additionalIngredientsItemList.add(garnishData)
            } else {
                garnishItemList.add(garnishData)
            }
        }

        glassId = recipeModel.fkIngredientGlass
        iceId = recipeModel.fkIngredientIce

        if (glassId != 0) {
            val glass = AppDatabase.getDatabase(this)?.glassDao()?.getById(glassId)
            glassTextTv.text = glass
        }
        if (iceId != 0) {
            val ice = AppDatabase.getDatabase(this)?.iceDao()?.getById(iceId)
            iceTextTv.text = ice
        }

        //extraEt.setText(recipeModel.additionalInstrucutions)
        /*if (recipeModel.about.isNotEmpty()) {
            aboutEt.setText(Html.fromHtml(recipeModel.about).trim())
        } else {
            aboutEt.setText(Html.fromHtml(recipeModel.description).trim())
        }*/

        if (recipeModel.description.isNotEmpty()) {
            descriptionEt.setText(Html.fromHtml(recipeModel.description).trim())
        }
        if (recipeModel.additionalInstrucutions.isNotEmpty()) {
            aboutEt.setText(Html.fromHtml(recipeModel.additionalInstrucutions).trim())
        }

        drinkNameEt.setText(recipeModel.name)
        Glide.with(this).load(recipeModel.image)
            .placeholder(resources.getDrawable(R.drawable.adddrinkimage)).into(drinkImageView)
    }

    private fun uploadRecipeData() {
        val drinkName: String = drinkNameEt.text.toString().trim()
        val extra: String = extraEt.text.toString().trim()
        val about: String = aboutEt.text.toString().trim()
        val craftInstructions: String = aboutEt.text.toString().trim()
        val description: String = descriptionEt.text.toString().trim()
        val author: String = ""
        val fkUserId: Int = getPrefInt(userId)
        additionalInstruction = craftInstructions.ifEmpty { "" }
        this.description = description.ifEmpty { "" }

        val userCuratedIngredientsBaseModels = ArrayList<UserCuratedIngredientsBaseModel>()
        for (i in liquorItemList.indices) {
            var fkNewIngredientBase = 0
            var ingredientBase: Int = liquorItemList.get(i).id
            val brandid = AppDatabase.getDatabase(this)!!.searchMappingDao()!!
                .getBrandId(liquorItemList.get(i).id, liquorItemList.get(i).title)
            var brandidNew = 0
            if (liquorItemList[i].isCustom == 1) {

                fkNewIngredientBase = liquorItemList.get(i).id
                ingredientBase = 0
            }
            val userIngredients = UserIngredients(
                ingredientBase, liquorItemList.get(i).title, brandid, 0, fkUserId, ingredientBase
            )
            val userCuratedIngredientsBaseModel = UserCuratedIngredientsBaseModel(
                ingredientBase,
                liquorItemList.get(i).title,
                0,
                ingredientBase,
                fkNewIngredientBase,
                if (Config.getPrefBooleanDefTrue(Constants.isMlSelect)) liquorItemList.get(i).qty.toString() else Constants.getMLFromOz(
                    liquorItemList.get(i).qty
                ).toString(),
                fkUserId,
                "0",
                brandid,
                brandidNew,
                userIngredients
            )
            userCuratedIngredientsBaseModels.add(userCuratedIngredientsBaseModel)
        }

        val userCuratedIngredientsGarnishModels: ArrayList<UserCuratedIngredientsGarnishModel> =
            ArrayList()
        for (i in garnishItemList.indices) {
            val userGarnish = UserGarnish(
                garnishItemList.get(i).id, garnishItemList.get(i).title, "none", "none", fkUserId
            )
            if (garnishItemList.get(i).garnishQuantMetric.isNullOrEmpty()) {
                garnishItemList.get(i).garnishQuantMetric = "1"
            }
            val userCuratedIngredientsBaseModel = UserCuratedIngredientsGarnishModel(
                garnishItemList.get(i).id,
                0,
                garnishItemList.get(i).id,
                0,
                garnishItemList.get(i).qty.toString(),
                garnishItemList.get(i).garnishQuantMetric,
                fkUserId,
                userGarnish,
                0
            )
            userCuratedIngredientsGarnishModels.add(userCuratedIngredientsBaseModel)
        }

        for (i in additionalIngredientsItemList.indices) {
            val userGarnish = UserGarnish(
                additionalIngredientsItemList[i].id,
                additionalIngredientsItemList[i].title,
                "none",
                "none",
                fkUserId
            )
            if (additionalIngredientsItemList.get(i).garnishQuantMetric.isNullOrEmpty()) {
                additionalIngredientsItemList.get(i).garnishQuantMetric = "1"
            }
            val userCuratedIngredientsBaseModel = UserCuratedIngredientsGarnishModel(
                0,
                0,
                additionalIngredientsItemList.get(i).id,
                0,
                additionalIngredientsItemList.get(i).qty.toString(),
                additionalIngredientsItemList.get(i).garnishQuantMetric,
                fkUserId,
                userGarnish,
                1
            )
            userCuratedIngredientsGarnishModels.add(userCuratedIngredientsBaseModel)
        }

        val userCuratedMixersBaseModels: ArrayList<UserCuratedMixersBaseModel> =
            ArrayList<UserCuratedMixersBaseModel>()
        for (i in mixerItemList.indices) {
            var fkNewIngredientBase = 0
            var ingredientBase: Int = mixerItemList.get(i).id
            val brandid = AppDatabase.getDatabase(this)!!.searchMappingDao()!!
                .getBrandId(mixerItemList.get(i).id, mixerItemList.get(i).title)
            var brandidNew = 0
            if (mixerItemList.get(i).isCustom == 1) {

                fkNewIngredientBase = mixerItemList.get(i).id
                ingredientBase = 0
            }
            val userMixer = UserMixerModel(
                ingredientBase,
                mixerItemList.get(i).title,
                brandid,
                0,
                fkUserId,
                ingredientBase,
                "",
                "",
                ""
            )
            val userCuratedMixersBaseModel = UserCuratedMixersBaseModel(
                0,
                mixerItemList.get(i).title,
                0,
                ingredientBase,
                fkNewIngredientBase,
                if (Config.getPrefBooleanDefTrue(Constants.isMlSelect)) mixerItemList.get(i).qty else Constants.getMLFromOz(
                    mixerItemList.get(i).qty
                ),
                fkUserId,
                "0",
                brandid,
                brandidNew,
                userMixer
            )
            userCuratedMixersBaseModels.add(userCuratedMixersBaseModel)
        }

        val postRecipeModel = PostRecipeModel(
            0,
            drinkName,
            this.description,
            drinkImageString,
            glassId,
            iceId,
            0,
            additionalInstruction,
            0,
            "none",
            0,
            "0",
            1,
            fkUserId,
            0,
            1,
            0,
            0,
            userCuratedIngredientsBaseModels,
            userCuratedIngredientsGarnishModels,
            userCuratedMixersBaseModels,
            author,
            if (cbZeroProof.isChecked) "1" else "0",
            if (cb360Recipe.isChecked) "1" else "0"
        )
        val isFromEdit = intent.getBooleanExtra("isFromEdit", false)
        if (isFromEdit) {
            val recipeId = intent.getIntExtra("recipeId", 0)
            postRecipeModel.id = recipeId
            updateUserCustomRecipeApicall(
                this, postRecipeModel, UserRecipePutApiCall
            )
        } else {
            val gson = Gson()
            val jsonString = gson.toJson(postRecipeModel)
            addUserCustomRecipeApicall(
                this, postRecipeModel, UserRecipePostApiCall
            )
        }
    }

    private fun setIngredientsData(isFromDialogSelection: Boolean = false) {
        var totalQty: Double = 0.0
        if (!isMlSelect && !isFromDialogSelection) {/*totalQty =
                liquorItemList.sumOf { Constants.getOZToML(it.qty.toString()).toDouble() }
            liquorItemList.map { it.qty = Constants.getOZToML(it.qty.toString()).toDouble() }*/
            totalQty = liquorItemList.sumOf { Constants.ozConverter(it.qty) }
            liquorItemList.map { it.qty = Constants.ozConverter(it.qty) }
        } else {
            totalQty = liquorItemList.sumOf { it.qty }
        }
        val decimalFormat = DecimalFormat("#.##")

        var formattedQty = decimalFormat.format(totalQty)

        if (Config.getPrefBooleanDefTrue(Constants.isMlSelect)) {
            ingredientsItemTextTv.text = round(formattedQty.toDouble()).toString() + " ml"
        } else {
            ingredientsItemTextTv.text = formattedQty + " oz"
        }


        var readyAdapter: SelectedIngredientsMixerAndGarnishAdapter? = null
        val layoutManager = LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)
        if (BarsysApplication.whichDeviceSelect == Constants.IS_BARSYS_360) {
            readyAdapter = SelectedIngredientsMixerAndGarnishAdapter(
                liquorItemList, this, ingredient, this, this
            )
        } else {
            readyAdapter =
                SelectedIngredientsMixerAndGarnishAdapter(liquorItemList, this, ingredient, this)
        }

        ingredientsItemCountTv.text = "(" + liquorItemList.size + ")"
        ingredientsRv.layoutManager = layoutManager
        ingredientsRv.adapter = readyAdapter
        ingredientsRv.onFlingListener = null
        if (str_zero_proof == "1") readyAdapter.setZeroProofIdentification(str_zero_proof)

        /*AnalyticsEvent().setIngredientCountFromVerticalRecyclerView(
            ingredientsRv, this, liquorItemList,
            null, null,
            ingredientsRv.layoutManager as LinearLayoutManager
        )*/

    }

    private fun setMixerData(isFromDialogSelection: Boolean = false) {
        var totalQty = 0.0
        if (!isMlSelect && !isFromDialogSelection) {/*totalQty = mixerItemList.sumOf { Constants.getOZToML(it.qty.toString()).toDouble() }
            mixerItemList.map { it.qty = Constants.getOZToML(it.qty.toString()).toDouble() }*/
            totalQty = mixerItemList.sumOf { Constants.ozConverter(it.qty) }
            mixerItemList.map { it.qty = Constants.ozConverter(it.qty) }
        } else {
            totalQty = mixerItemList.sumOf { it.qty }
        }
        val decimalFormat = DecimalFormat("#.##")

        var formattedQty = decimalFormat.format(totalQty)

        /*mixerItemTextTv.text =
            formattedQty.toString() + (if (Config.getPrefBooleanDefTrue(Constants.isMlSelect)) " ml" else " oz")*/

        if (Config.getPrefBooleanDefTrue(Constants.isMlSelect)) {
            mixerItemTextTv.text = round(formattedQty.toDouble()).toString() + " ml"
        } else {
            mixerItemTextTv.text = formattedQty + " oz"
        }


        var readyAdapter: SelectedIngredientsMixerAndGarnishAdapter? = null
        val layoutManager = LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)

        if (BarsysApplication.whichDeviceSelect == Constants.IS_BARSYS_360) {
            readyAdapter = SelectedIngredientsMixerAndGarnishAdapter(
                mixerItemList, this, mixer, this, this
            )
        } else {
            readyAdapter =
                SelectedIngredientsMixerAndGarnishAdapter(mixerItemList, this, mixer, this)
        }
        mixerItemCountTv.text = "(" + mixerItemList.size + ")"
        mixerRv.layoutManager = layoutManager
        mixerRv.adapter = readyAdapter
        mixerRv.onFlingListener = null
        if (str_zero_proof == "1") readyAdapter.setZeroProofIdentification(str_zero_proof)

        /*AnalyticsEvent().setIngredientCountFromVerticalRecyclerView(
            mixerRv, this, null,
            mixerItemList, null,
            mixerRv.layoutManager as LinearLayoutManager
        )*/
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 111 && resultCode == Activity.RESULT_OK) {
            val isTabSelected: Int? = data?.getIntExtra("tab", 0)
            if (isTabSelected != null && isTabSelected != 0) {
                val intent = Intent()
                intent.putExtra("tab", isTabSelected)
                setResult(RESULT_OK, intent)
                finish()
                return
            }
            val isLiquorSelect: Boolean = data?.getSerializableExtra("isLiquorSelect") as Boolean
            val isGarnishSelect: Int = data.getSerializableExtra("isGarnishSelect") as Int
            val isIceSelect: Int = data.getSerializableExtra("isIceSelect") as Int
            val item: LiquorAndMixerItemModel =
                data.getSerializableExtra("item") as LiquorAndMixerItemModel
            val isMlSelected = Config.getPrefBooleanDefTrue(Constants.isMlSelect)
            if (isGarnishSelect == -1) {
                if (isIceSelect == -1) {
                    isMlSelect = true
                    if (isLiquorSelect) {
                        val isLiquorExist =
                            Constants.isLiquorOrMixerItemInList(liquorItemList, item)
                        if (isLiquorExist) {
                            Commons.showMessage(
                                this, resources.getString(R.string.str_liquor_already_in_list)
                            )
                            return
                        }
                        if (BarsysApplication.whichDeviceSelect == Constants.IS_BARSYS_360) {
                            val parentId = AppDatabase.getDatabase(this)!!.ingredientsDao()!!
                                .getParentIngredientId(item.id)
                            val parentName =
                                AppDatabase.getDatabase(this)!!.buParentIngredientDao()
                                    .getName(parentId)

                            liquorItemList.add(
                                LiquorAndMixerItemModel(
                                    item.title,
                                    "",
                                    false,
                                    "",
                                    if (isMlSelected) item.qty else Constants.getOZToML(item.qty.toString())
                                        .toDouble(),
                                    item.id,
                                    item.brandId,
                                    item.isCustom,
                                    "",
                                    parentName,
                                    parentId,
                                    zeroProof = item.zeroProof
                                )
                            )
                        } else {
                            liquorItemList.add(
                                LiquorAndMixerItemModel(
                                    item.title,
                                    "",
                                    false,
                                    "",
                                    if (isMlSelected) item.qty else Constants.getOZToML(item.qty.toString())
                                        .toDouble(),
                                    item.id,
                                    item.brandId,
                                    item.isCustom,
                                    zeroProof = item.zeroProof
                                )
                            )
                        }

                        setIngredientsData()
                    } else {
                        val isMixerExist = Constants.isLiquorOrMixerItemInList(mixerItemList, item)
                        if (isMixerExist) {
                            Commons.showMessage(
                                this, resources.getString(R.string.str_mixer_already_in_list)
                            )
                            return
                        }
                        if (BarsysApplication.whichDeviceSelect == Constants.IS_BARSYS_360) {
                            val parentId = AppDatabase.getDatabase(this)!!.mixersDao()!!
                                .getParentIngredientId(item.id)
                            val parentName =
                                AppDatabase.getDatabase(this)!!.buParentIngredientDao()
                                    .getName(parentId)

                            mixerItemList.add(
                                LiquorAndMixerItemModel(
                                    item.title,
                                    "",
                                    false,
                                    "",
                                    if (isMlSelected) item.qty else Constants.getOZToML(item.qty.toString())
                                        .toDouble(),
                                    item.id,
                                    item.brandId,
                                    item.isCustom,
                                    "",
                                    parentName,
                                    parentId,
                                    zeroProof = item.zeroProof
                                )
                            )
                        } else {
                            mixerItemList.add(
                                LiquorAndMixerItemModel(
                                    item.title,
                                    "",
                                    false,
                                    "",
                                    if (isMlSelected) item.qty else Constants.getOZToML(item.qty.toString())
                                        .toDouble(),
                                    item.id,
                                    item.brandId,
                                    item.isCustom,
                                    zeroProof = item.zeroProof
                                )
                            )
                        }

                        setMixerData()
                    }
                } else {
                    if (isIceSelect == 1) {
                        iceTextTv.text = item.title
                        iceId = item.id
                    } else {
                        glassTextTv.text = item.title
                        glassId = item.id
                    }
                }

            } else {
                isMlSelect = true
                if (isGarnishSelect == 1) {
                    val isGarnishExist = Constants.isLiquorOrMixerItemInList(garnishItemList, item)
                    if (isGarnishExist) {
                        Commons.showMessage(
                            this, resources.getString(R.string.str_garnish_already_in_list)
                        )
                        return
                    }
                    garnishItemList.add(
                        LiquorAndMixerItemModel(
                            item.title,
                            "",
                            false,
                            "",
                            item.qty,
                            item.id,
                            item.brandId,
                            item.isCustom,
                            item.garnishQuantMetric,
                            zeroProof = item.zeroProof
                        )
                    )
                    setGarnishData(false)
                } else if (isGarnishSelect == 0) {
                    val isGarnishExist =
                        Constants.isLiquorOrMixerItemInList(additionalIngredientsItemList, item)
                    if (isGarnishExist) {
                        Commons.showMessage(
                            this,
                            resources.getString(R.string.str_additional_ingredient_already_in_list)
                        )
                        return
                    }
                    additionalIngredientsItemList.add(
                        LiquorAndMixerItemModel(
                            item.title,
                            "",
                            false,
                            "",
                            item.qty,
                            item.id,
                            item.brandId,
                            item.isCustom,
                            item.garnishQuantMetric,
                            zeroProof = item.zeroProof
                        )
                    )
                    setAdditionalIngredientData(false)
                }

            }

        }
    }


    override fun setQuantity(position: Int, qty: Double, selectedType: Int, isRemoved: Boolean) {
        if (!isRemoved) {
            when (selectedType) {
                ingredient -> {
                    liquorItemList[position].qty = qty
                }

                mixer -> {
                    mixerItemList[position].qty = qty
                }

                garnish -> {
                    garnishItemList[position].qty = qty
                }

                additionalIngredients -> {
                    additionalIngredientsItemList[position].qty = qty
                }
            }
        } else {
            when (selectedType) {
                ingredient -> {
                    if (liquorItemList.size > position) {
                        ingredientsDeleteDialog.showMessage(
                            liquorItemList[position].title.toString(), selectedType, position
                        )
                    }
                }

                mixer -> {
                    if (mixerItemList.size > position) {
                        ingredientsDeleteDialog.showMessage(
                            mixerItemList[position].title.toString(), selectedType, position
                        )
                    }
                }

                garnish -> {
                    if (garnishItemList.size > position) {
                        ingredientsDeleteDialog.showMessage(
                            garnishItemList[position].title.toString(), selectedType, position
                        )
                    }
                }

                additionalIngredients -> {
                    if (additionalIngredientsItemList.size > position) {
                        ingredientsDeleteDialog.showMessage(
                            additionalIngredientsItemList[position].title.toString(),
                            selectedType,
                            position
                        )
                    }
                }
            }
        }
        resetLiquorData()
        resetMixerData()
        resetGarnishData()
        resetAdditionalIngredientsData()
    }

    private fun resetGarnishData() {
        val totalQty = garnishItemList.sumOf { it.qty }
        garnishItemTextTv.text = totalQty.toString()
        garnishItemCountTv.text = "(" + garnishItemList.size + ")"
    }

    private fun resetAdditionalIngredientsData() {
        val totalQty = additionalIngredientsItemList.sumOf { it.qty }
        additionalIngredientItemTextTv.text = totalQty.toString()
        additionalItemCountTv.text = "(" + additionalIngredientsItemList.size + ")"
    }

    private fun resetMixerData() {
        val totalQty = mixerItemList.sumOf { it.qty }
        val decimalFormat = DecimalFormat("#.##")

        var formattedQty = decimalFormat.format(totalQty)
        mixerItemTextTv.text =
            formattedQty.toString() + (if (Config.getPrefBooleanDefTrue(Constants.isMlSelect)) " ml" else " oz")

        mixerItemCountTv.text = "(" + mixerItemList.size + ")"
    }

    private fun resetLiquorData() {
        val totalQty = liquorItemList.sumOf { it.qty }
        val decimalFormat = DecimalFormat("#.##")

        var formattedQty = decimalFormat.format(totalQty)
        ingredientsItemTextTv.text =
            formattedQty.toString() + (if (Config.getPrefBooleanDefTrue(Constants.isMlSelect)) " ml" else " oz")
        ingredientsItemCountTv.text = "(" + liquorItemList.size + ")"
    }

    private val singleImagePicker =
        registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
            uri?.let {
                imageUrl = uri
                val stringPath = imageUrl!!.path
                Glide.with(this).load(uri)
                    .placeholder(resources.getDrawable(R.drawable.adddrinkimage))
                    .into(drinkImageView)
            }
        }

    override fun success(jsonElement: JsonElement?, tag: String?) {
        if (tag.equals(UploadImage, ignoreCase = true)) {
            if (jsonElement is JsonObject) {
                drinkImageString = Config.getJsonString(jsonElement.getAsJsonObject(), "ImageUrl")
                uploadRecipeData()
            }
        } else if (tag.equals(UserRecipePostApiCall, ignoreCase = true)) {
            /*showToast(resources.getString(R.string.str_recipe_saved_successfully))*/
            getUserCustomRecipeApicall(this, Constants.UserRecipeGetApiCall2)
        } else if (tag.equals(UserRecipePutApiCall, ignoreCase = true)) {
            val recipeId = intent.getIntExtra("recipeId", 0)
            var userRecipeModel = UserRecipeModel().getUserRecipe(jsonElement!!)

            AppDatabase.getDatabase(this)!!.userCuratedIngredientsBaseDao()
                .deleteAllForRecipe(recipeId)
            AppDatabase.getDatabase(this)!!.userCuratedIngredientsGarnishDao()
                .deleteAllForRecipe(recipeId)
            AppDatabase.getDatabase(this)!!.userCuratedMixerBaseDao().deleteAllForRecipe(recipeId)

            AppDatabase.getDatabase(this)!!.userRecipeDao().update(userRecipeModel)

            for (k in 0 until userRecipeModel!!.userCuratedIngredientsBaseModels.size) {
                userRecipeModel.userCuratedIngredientsBaseModels[k].name =
                    AppDatabase.getDatabase(this)!!.ingredientsDao()!!
                        .getName(userRecipeModel.userCuratedIngredientsBaseModels[k].fkIngredientBase)
            }
            AppDatabase.getDatabase(this)!!.userCuratedIngredientsBaseDao()
                .insertAll(userRecipeModel.userCuratedIngredientsBaseModels)

            for (k in 0 until userRecipeModel.userCuratedMixersBaseModels.size) {
                userRecipeModel.userCuratedMixersBaseModels[k].name =
                    AppDatabase.getDatabase(this)!!.mixersDao()!!
                        .getName(userRecipeModel.userCuratedMixersBaseModels[k].fkIngredientMixer)
            }
            AppDatabase.getDatabase(this)!!.userCuratedMixerBaseDao()
                .insertAll(userRecipeModel.userCuratedMixersBaseModels)

            AppDatabase.getDatabase(this)!!.userCuratedIngredientsGarnishDao()
                .insertAll(userRecipeModel.userCuratedIngredientsGarnishModels)

            showToast(resources.getString(R.string.str_recipe_updated_successfully))
            isCustomRecipeAdded = true
            val isFromEdit = intent.getBooleanExtra("isFromEdit", false)
            if (isFromEdit) {
                setResult(RESULT_OK)
                finish()
            } else {
                val intent = Intent()
                intent.putExtra("isFromSavedRecipe", true)
                intent.putExtra("tab", 2)
                setResult(RESULT_OK, intent)
                finish()
            }

        } else if (tag.equals(Constants.UserRecipeGetApiCall2, ignoreCase = true)) {
            var recipeModels: java.util.ArrayList<UserRecipeModel> =
                UserRecipeModel().getAllUserRecipe(jsonElement!!)
            if (recipeModels.isNotEmpty()) {
                AppDatabase.getDatabase(this)?.userRecipeDao()?.deleteAll()
                AppDatabase.getDatabase(this)?.userCuratedIngredientsBaseDao()?.deleteAll()
                AppDatabase.getDatabase(this)?.userCuratedMixerBaseDao()?.deleteAll()
                AppDatabase.getDatabase(this)?.userCuratedIngredientsGarnishDao()?.deleteAll()
                AppDatabase.getDatabase(this)?.userRecipeDao()?.insertAll(recipeModels)
                val ingre: java.util.ArrayList<UserCuratedIngredientsBaseModel> =
                    java.util.ArrayList<UserCuratedIngredientsBaseModel>()
                for (i in recipeModels.indices) {
                    for (k in 0 until recipeModels[i].userCuratedIngredientsBaseModels.size) {
                        recipeModels[i].userCuratedIngredientsBaseModels.get(k).name =
                            AppDatabase.getDatabase(this)?.ingredientsDao()?.getName(
                                recipeModels[i].userCuratedIngredientsBaseModels.get(k).fkIngredientBase
                            )
                    }
                    ingre.addAll(recipeModels[i].userCuratedIngredientsBaseModels)
                }
                AppDatabase.getDatabase(this)?.userCuratedIngredientsBaseDao()?.insertAll(ingre)
                val mixers: java.util.ArrayList<UserCuratedMixersBaseModel> =
                    java.util.ArrayList<UserCuratedMixersBaseModel>()
                for (i in recipeModels.indices) {
                    for (k in 0 until recipeModels[i].userCuratedMixersBaseModels.size) {
                        recipeModels[i].userCuratedMixersBaseModels.get(k).name =
                            AppDatabase.getDatabase(this)?.mixersDao()?.getName(
                                recipeModels[i].userCuratedMixersBaseModels.get(k).fkIngredientMixer
                            )
                    }
                    mixers.addAll(recipeModels[i].userCuratedMixersBaseModels)
                }
                AppDatabase.getDatabase(this)?.userCuratedMixerBaseDao()?.insertAll(mixers)
                val garni: java.util.ArrayList<UserCuratedIngredientsGarnishModel> =
                    java.util.ArrayList<UserCuratedIngredientsGarnishModel>()
                for (i in recipeModels.indices) {
                    garni.addAll(recipeModels[i].userCuratedIngredientsGarnishModels)
                }
                AppDatabase.getDatabase(this)?.userCuratedIngredientsGarnishDao()?.insertAll(garni)
                val userId: Int = getPrefInt(Constants.userId)
                val recipeModelss: List<UserRecipeModel> = Config.getUserRecipes(
                    this, AppDatabase.getDatabase(this)?.userRecipeDao()?.getAll(userId)!!
                )
                AppDatabase.getDatabase(this)?.userRecipeDao()?.update(recipeModelss)

            }
            isCustomRecipeAdded = true
            //this is important code
            /*val intent = Intent()
            intent.putExtra("isFromSavedRecipe", true)
            intent.putExtra("tab", 2)
            setResult(RESULT_OK, intent)
            finish()*/

            drinkSavedDialog.showError(getString(R.string.drink_saved_message))
        }
    }

    @RequiresApi(Build.VERSION_CODES.M)
    override fun onRequestPermissionsResult(
        requestCode: Int, permissions: Array<String>, grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == STORAGE_PERMISSION_CODE) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                singleImagePicker.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
            } else {
                Constants.showSettingsAlertDialog(this, packageName)
            }
        }
    }

    override fun openIngredientsDialog(
        position: Int, selectedType: Int, item: LiquorAndMixerItemModel
    ) {
        Log.e("checkDialogData", "position: " + position)
        Log.e("checkDialogData", "selectedType: " + selectedType)
        Log.e("checkDialogData", "name: " + item.parentTitle)
        var filterLiquorItemList = ArrayList<LiquorAndMixerItemModel>()
        var filterMixerItemList = ArrayList<LiquorAndMixerItemModel>()

        if (selectedType == ingredient) {

            val children = AppDatabase.getDatabase(this)?.ingredientsDao()
                ?.getIngredientsByParentId(item.parentId)
            if (!children.isNullOrEmpty()) {/* for (liquor in liquorItemList) {
                     children.removeIf { it.id == liquor.id }
                 }*/

                for (childrenItem in children) {
                    filterLiquorItemList.add(
                        LiquorAndMixerItemModel(
                            childrenItem.name,
                            "Liquor",
                            false,
                            "",
                            0.0,
                            childrenItem.id,
                            childrenItem.brand,
                            childrenItem.isCustom
                        )
                    )
                }
                filterLiquorItemList.sortBy { it.title }
                var currentHeaderChar = '0'

                for (model in filterLiquorItemList) {
                    val titleFirstChar = model.title!!.firstOrNull()?.uppercaseChar()

                    if (titleFirstChar != null) {
                        if (titleFirstChar != currentHeaderChar) {
                            model.showHeader = true
                            model.firstChar = titleFirstChar.toString()
                            currentHeaderChar = titleFirstChar
                        }
                    }
                }
                openDialogForSelection(selectedType, filterLiquorItemList, position)

            }


        } else if (selectedType == mixer) {
            val children =
                AppDatabase.getDatabase(this)?.mixersDao()?.getIngredientsByParentId(item.parentId)
            if (!children.isNullOrEmpty()) {/*for (liquor in mixerItemList) {
                    children.removeIf { it.id == liquor.id }
                }*/

                for (childrenItem in children) {
                    filterMixerItemList.add(
                        LiquorAndMixerItemModel(
                            childrenItem.name,
                            "Mixer",
                            false,
                            "",
                            0.0,
                            childrenItem.id,
                            0,
                            childrenItem.isCustom
                        )
                    )
                }
                filterMixerItemList.sortBy { it.title }
                var currentHeaderChar = '0'

                for (model in filterMixerItemList) {
                    val titleFirstChar = model.title!!.firstOrNull()?.uppercaseChar()

                    if (titleFirstChar != null) {
                        if (titleFirstChar != currentHeaderChar) {
                            model.showHeader = true
                            model.firstChar = titleFirstChar.toString()
                            currentHeaderChar = titleFirstChar
                        }
                    }
                }
                openDialogForSelection(selectedType, filterMixerItemList, position)
            }
        }
    }

    private fun openDialogForSelection(
        selectedType: Int, filterLiquorItemList: ArrayList<LiquorAndMixerItemModel>, position: Int
    ) {
        ingredientSelectionDialog = Dialog(this, R.style.CustomDialogStyle)
        ingredientSelectionDialog!!.requestWindowFeature(Window.FEATURE_NO_TITLE)
        ingredientSelectionDialog!!.setCancelable(true)
        ingredientSelectionDialog!!.setContentView(R.layout.dialog_select_ingredients)

        val searchEditText = ingredientSelectionDialog!!.findViewById<EditText>(R.id.searchEditText)
        val searchIcon = ingredientSelectionDialog!!.findViewById<ImageView>(R.id.searchIcon)
        val itemRecyclerview =
            ingredientSelectionDialog!!.findViewById<RecyclerView>(R.id.itemRecyclerview)
        val radius = 20f

        val readyAdapter =
            AddIngredientsDialogAdapter(filterLiquorItemList, this, selectedType, position)
        val layoutManager = LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)
        readyAdapter.adapterCallback = this
        itemRecyclerview.layoutManager = layoutManager
        itemRecyclerview.adapter = readyAdapter
        itemRecyclerview.onFlingListener = null

        searchEditText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {

            }

            override fun onTextChanged(search: CharSequence?, p1: Int, p2: Int, p3: Int) {
                if (search.toString().length > 0) {
                    searchIcon.setImageResource(R.drawable.close_img)
                } else {
                    searchIcon.setImageResource(R.drawable.search_icon)
                }
                var filterItemList: ArrayList<LiquorAndMixerItemModel> = ArrayList()
                filterItemList.clear()

                for (lq in filterLiquorItemList) {
                    if (!search!!.isEmpty()) {
                        if (lq.title!!.contains(search.trim(), true)) {
                            filterItemList.add(lq)
                        }
                    } else {
                        filterItemList.add(
                            lq
                        )
                    }
                }
                if (search.isNullOrEmpty()) {
                    filterItemList.sortBy { it.title }
                } else {
                    filterItemList.sortBy {
                        when {
                            it.title!!.startsWith(
                                search, ignoreCase = true
                            ) -> -1 // Search term appears at the beginning
                            it.title!!.contains(
                                search, ignoreCase = true
                            ) -> 0 // Search term appears anywhere
                            else -> 1 // Search term doesn't appear
                        }
                    }
                }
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
                readyAdapter.updateData(filterItemList)


            }

            override fun afterTextChanged(p0: Editable?) {
            }

        })
        searchIcon.setOnClickListener {
            if (searchEditText.text.isNotEmpty()) {
                searchEditText.setText("")
            }
        }


        ingredientSelectionDialog!!.show()
    }

    override fun onResultSelected(data: LiquorAndMixerItemModel, selectType: Int, position: Int) {
        if (ingredientSelectionDialog != null && ingredientSelectionDialog!!.isShowing) {
            ingredientSelectionDialog!!.dismiss()
        }

        if (selectType == ingredient) {
            if (liquorItemList[position].id != data.id) {
                val isLiquorExist = Constants.isLiquorOrMixerItemInList(liquorItemList, data)
                if (isLiquorExist) {
                    Commons.showMessage(
                        this, resources.getString(R.string.str_liquor_already_in_list)
                    )
                    return
                }
                liquorItemList[position].id = data.id
                liquorItemList[position].title = data.title
                setIngredientsData(true)
            }

        } else if (selectType == mixer) {
            if (mixerItemList[position].id != data.id) {
                val isMixerExist = Constants.isLiquorOrMixerItemInList(mixerItemList, data)
                if (isMixerExist) {
                    Commons.showMessage(
                        this, resources.getString(R.string.str_mixer_already_in_list)
                    )
                    return
                }

                mixerItemList[position].id = data.id
                mixerItemList[position].title = data.title
                setMixerData(true)
            }

        }
        Log.e("checkDialogData", "onResultSelected: title " + data.title)
        Log.e("checkDialogData", "onResultSelected: selectType " + selectType)
        Log.e("checkDialogData", "onResultSelected: position " + position)
    }

    override fun onDelete(selectedType: Int, position: Int) {
        when (selectedType) {
            ingredient -> {
                if (liquorItemList.size > position) {
                    liquorItemList.removeAt(position)
                    ingredientsDeleteDialog.hideMessage()
                    setIngredientsData()
                }
            }

            mixer -> {
                if (mixerItemList.size > position) {
                    mixerItemList.removeAt(position)
                    ingredientsDeleteDialog.hideMessage()
                    setMixerData()
                }
            }

            garnish -> {
                if (garnishItemList.size > position) {
                    garnishItemList.removeAt(position)
                    ingredientsDeleteDialog.hideMessage()
                    setGarnishData(false)
                }
            }

            additionalIngredients -> {
                if (additionalIngredientsItemList.size > position) {
                    additionalIngredientsItemList.removeAt(position)
                    ingredientsDeleteDialog.hideMessage()
                    setAdditionalIngredientData(false)
                }
            }
        }
    }
}