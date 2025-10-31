package com.app.barsys.activities

import android.Manifest
import android.app.Dialog
import android.bluetooth.BluetoothAdapter
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.ColorStateList
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.KeyEvent
import android.view.View
import android.view.ViewGroup
import android.view.ViewOutlineProvider
import android.view.Window
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.app.ActivityCompat
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.adapter.PartyModeReadytoPourAdapter
import com.app.barsys.application.BarsysApplication
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.bluetooth.Interchange
import com.app.barsys.database.AppDatabase
import com.app.barsys.database.IngredientsTable
import com.app.barsys.database.MixersTable
import com.app.barsys.database.UserInventoryBaseModel
import com.app.barsys.database.UserInventoryMixerModel
import com.app.barsys.eventmapping.UserNewEventService
import com.app.barsys.models.CuratedIngredientsBaseModel
import com.app.barsys.models.CuratedIngredientsGarnishModel
import com.app.barsys.models.CuratedMixersBaseModel
import com.app.barsys.models.RecipeModel
import com.app.barsys.models.StationModel
import com.app.barsys.models.UserRecipeModel
import com.app.barsys.otamodule.app.ConnectionListener
import com.app.barsys.otamodule.app.ConnectionReceiver
import com.app.barsys.otamodule.app.ProgressListener
import com.app.barsys.services.BluetoothService
import com.app.barsys.utils.Act
import com.app.barsys.utils.Commons
import com.app.barsys.utils.Config
import com.app.barsys.utils.Constants
import com.app.barsys.utils.EditTextBackEvent
import com.app.barsys.utils.EventMappingHelper
import com.app.barsys.utils.LoginFlowDialogs
import com.app.barsys.utils.MyProgressDialog
import com.app.barsys.utils.PerishableIngredientsAvailableDialog
import com.google.gson.Gson
import eightbitlab.com.blurview.BlurView
import eightbitlab.com.blurview.RenderScriptBlur


class PartyModeReadyToPour : BaseActivity(), ConnectionListener, ProgressListener,
    PartyModeReadytoPourAdapter.CraftCallBack {
    private lateinit var ivBack: ImageView
    private lateinit var ivBluetooth: ImageView
    private lateinit var ivPartyModeLock: ImageView
    private lateinit var tvAFTitle: TextView
    private lateinit var ivInfo: ImageView
    private lateinit var rvPartyModeReadyToPour: RecyclerView
    private lateinit var partyModeReadytoPourAdapter: PartyModeReadytoPourAdapter
    private var curatedinRecipeIntegers: List<Int> = ArrayList()
    private var customRecipeIntegers: List<Int> = ArrayList()
    private val recipesList = ArrayList<RecipeModel>()
    var isItemAvailable = false
    var mixerallIds: MutableList<Int> = java.util.ArrayList()
    var parentChildMap = HashMap<Int, Int>()
    private var myProgressDialog: MyProgressDialog? = null
    private lateinit var recipeModel: RecipeModel
    var searchableDeviceDialog: Dialog? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_party_mode_ready_to_pour)
        init()
    }

    private fun init() {
        ivBack = findViewById(R.id.ivBack)
        ivBluetooth = findViewById(R.id.ivBluetooth)
        ivPartyModeLock = findViewById(R.id.ivPartyModeLock)
        tvAFTitle = findViewById(R.id.tvAFTitle)
        ivInfo = findViewById(R.id.ivInfo)
        rvPartyModeReadyToPour = findViewById(R.id.rvPartyModeReadyToPour)
        tvAFTitle.text = String.format("Ready to Pour")
        ivPartyModeLock.visibility = View.VISIBLE
        ivBluetooth.visibility = View.VISIBLE
        ivInfo.visibility = View.VISIBLE
        clickListeners()
        setData()
    }

    override fun onResume() {
        super.onResume()
        if (BarsysApplication.whichDeviceSelect == -1) {
            Config.bluetoothOff(this, HomeActivity::class.java)
        } else {
            ConnectionReceiver.bindListener(this)
        }
        setBluetoothIcon()
    }

    fun setBluetoothIcon() {
        if (BluetoothService.mBindedService != null && BluetoothService.mBindedService!!.btConnect && BarsysApplication.whichDeviceSelect != -1) {
            ivBluetooth.setImageDrawable(resources.getDrawable(R.drawable.bluetooth_enable))
        } else {
            ivBluetooth.setImageDrawable(resources.getDrawable(R.drawable.bluetooth_disable))
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        Config.setPrefString(Constants.hostModePassCode, "")
    }

    private fun clickListeners() {
        ivBack.setOnClickListener {
            val intent = Intent()
            intent.putExtra("ABC", true)
            setResult(Constants.RESULT_CLOSE_ALL, intent)
            finish()
        }
        ivPartyModeLock.setOnClickListener {
            if (Commons.isHostModeEnable()) {
                ivPartyModeLock.setImageDrawable(resources.getDrawable(R.drawable.icon_lock))
                Config.openExitHostModeConfirmationDialog(this)
            } else {
                openPassCodeDialog()
            }
        }
        ivBluetooth.setOnClickListener {
            clickOnBluetooth()
        }
        ivInfo.setOnClickListener {
            Config.showCustomDialogForScreenInfo(ivInfo, this, 0)
        }
    }

    private fun setData() {
        val baseIds: ArrayList<UserInventoryBaseModel> = ArrayList()
        val mixerIds: ArrayList<UserInventoryMixerModel> = ArrayList()
        val stationsList = AppDatabase.getDatabase(this)?.stationDao()?.all
        if (!stationsList.isNullOrEmpty()) {
            for (itemModel in stationsList) {
                if (itemModel.type.equals("1")) {
                    val userInventoryMixerModel = UserInventoryMixerModel(itemModel.ingredient)
                    mixerIds.add(userInventoryMixerModel)
                } else {
                    val userInventoryBaseModel = UserInventoryBaseModel(itemModel.ingredient)
                    baseIds.add(userInventoryBaseModel)
                }
            }
        }

        val baseAllIds: MutableList<Int> = ArrayList()
        val mixerAllIds: MutableList<Int> = ArrayList()
        for (i in baseIds.indices) {
            baseAllIds.add(baseIds[i].fkIngredientBase)
        }
        val baseChildChain: List<IngredientsTable> =
            Constants.getChildChain(this, baseAllIds)
        baseChildChain.let { baseAllIds.addAll(it.map { item -> item.id }) }


        for (i in mixerIds.indices) {
            mixerAllIds.add(mixerIds[i].fkIngredientMixer)
        }
        val mixerChildChain: List<MixersTable> =
            Constants.getChildChainMixer(this, mixerAllIds)
        mixerChildChain.let { mixerAllIds.addAll(it.map { item -> item.id }) }


        val hashSet = HashSet(baseAllIds)
        baseAllIds.clear()
        baseAllIds.addAll(hashSet)
        val hashSet2 = HashSet(mixerAllIds)
        mixerAllIds.clear()
        mixerAllIds.addAll(hashSet2)
        val chunkSize = 100 // Define your chunk size here
        val recipeIds1: MutableList<Int> = mutableListOf()

        val chunks = baseAllIds.chunked(chunkSize)

        for (chunk in chunks) {
            val recipeIdsChunk =
                AppDatabase.getDatabase(this)?.curatedIngredientsBaseDao()
                    ?.getRecipesids(chunk)?.toMutableList() ?: mutableListOf()
            recipeIds1.addAll(recipeIdsChunk)
        }

        val recipeIds2: List<Int> =
            AppDatabase.getDatabase(this)?.curatedIngredientsMixerDao()
                ?.getRecipesids(mixerAllIds)!!
        recipeIds1.addAll(recipeIds2)
        val hashSet3 = HashSet(recipeIds1)
        recipeIds1.clear()
        recipeIds1.addAll(hashSet3)
        val integers: MutableList<Int> = java.util.ArrayList()
        for (i in recipeIds1.indices) {
            val curatedIngredientsBaseModels: List<Int> =
                AppDatabase.getDatabase(this)?.curatedIngredientsBaseDao()
                    ?.getAllids(recipeIds1[i])!!
            val curatedIngredientsBaseModels1: List<Int> =
                AppDatabase.getDatabase(this)?.curatedIngredientsMixerDao()
                    ?.getAllids(recipeIds1[i])!!
            var doesContain = true
            for (j in curatedIngredientsBaseModels.indices) {
                if (!baseAllIds.contains(curatedIngredientsBaseModels[j])) {
                    doesContain = false
                    break
                }
            }
            for (j in curatedIngredientsBaseModels1.indices) {
                if (!mixerAllIds.contains(curatedIngredientsBaseModels1[j])) {
                    doesContain = false
                    break
                }
            }
            if (doesContain) {
                integers.add(recipeIds1[i])
            }
        }

        curatedinRecipeIntegers = integers
        checkCustomRecipes(baseAllIds, mixerAllIds)
    }

    private fun checkCustomRecipes(allIds: MutableList<Int>, mixerallIds: MutableList<Int>) {
        val chunkSize = 100
        val recipeIds1: MutableList<Int> = mutableListOf()
        val chunks = allIds.chunked(chunkSize)
        for (chunk in chunks) {
            val recipeIdsChunk =
                AppDatabase.getDatabase(this)?.userCuratedIngredientsBaseDao()
                    ?.getRecipesids(chunk)?.toMutableList() ?: mutableListOf()
            recipeIds1.addAll(recipeIdsChunk)
        }

        val recipeIds2: List<Int> =
            AppDatabase.getDatabase(this)?.userCuratedMixerBaseDao()
                ?.getRecipesids(mixerallIds)!!
        recipeIds1.addAll(recipeIds2)
        val hashSet3 = HashSet(recipeIds1)
        recipeIds1.clear()
        recipeIds1.addAll(hashSet3)
        val integers: MutableList<Int> = java.util.ArrayList()
        for (i in recipeIds1.indices) {
            val curatedIngredientsBaseModels: List<Int> =
                AppDatabase.getDatabase(this)?.userCuratedIngredientsBaseDao()
                    ?.getAllIds(recipeIds1[i])!!
            val curatedIngredientsBaseModels1: List<Int> =
                AppDatabase.getDatabase(this)?.userCuratedMixerBaseDao()
                    ?.getAllIds(recipeIds1[i])!!
            var doesContain = true
            for (j in curatedIngredientsBaseModels.indices) {
                if (!allIds.contains(curatedIngredientsBaseModels[j])) {
                    doesContain = false
                    break
                }
            }
            for (j in curatedIngredientsBaseModels1.indices) {
                if (!mixerallIds.contains(curatedIngredientsBaseModels1[j])) {
                    doesContain = false
                    break
                }
            }
            if (doesContain) {
                integers.add(recipeIds1[i])
            }
        }
        customRecipeIntegers = integers

        val userRecipeModels =
            (AppDatabase.getDatabase(this)?.userRecipeDao()
                ?.getAllById(customRecipeIntegers) as ArrayList<UserRecipeModel>?)

        if (!userRecipeModels.isNullOrEmpty()) {
            for (userRecipe in userRecipeModels) {
                val rm = RecipeModel()
                rm.id = userRecipe.id
                rm.name = userRecipe.name
                rm.recipesIngredients = userRecipe.recipesIngredients
                rm.isCustom = 1
                rm.image = rm.image
                rm.mixTechnique = userRecipe.mixTechnique
                recipesList.add(rm)
            }
        }

        val recipeModels =
            (AppDatabase.getDatabase(this)?.recipeDao()
                ?.getAllById(curatedinRecipeIntegers) as ArrayList<RecipeModel>?)

        if (!recipeModels.isNullOrEmpty()) {
            recipesList.addAll(recipeModels)
        }

        partyModeReadytoPourAdapter = PartyModeReadytoPourAdapter(this, recipesList, this)
        rvPartyModeReadyToPour.adapter = partyModeReadytoPourAdapter
        partyModeReadytoPourAdapter.notifyItemRangeChanged(0, recipesList.size - 1)
    }

    private fun openPassCodeDialog() {
        val dialog = Dialog(this, R.style.CustomDialogStyle)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(false)
        dialog.setContentView(R.layout.dialog_enter_passcode)
        val nextTv = dialog.findViewById<TextView>(R.id.nextTv)
        val titleTextView = dialog.findViewById<TextView>(R.id.titleTextView)
        val subTitleTv = dialog.findViewById<TextView>(R.id.subTitleTv)
        val errorTv = dialog.findViewById<TextView>(R.id.errorTv)
        val backBtn = dialog.findViewById<ImageView>(R.id.backBtn)
        val editText1 = dialog.findViewById<EditTextBackEvent>(R.id.editText1)
        val editText2 = dialog.findViewById<EditTextBackEvent>(R.id.editText2)
        val editText3 = dialog.findViewById<EditTextBackEvent>(R.id.editText3)
        val editText4 = dialog.findViewById<EditTextBackEvent>(R.id.editText4)

        editText1.isCursorVisible = false
        editText2.isCursorVisible = false
        editText3.isCursorVisible = false
        editText4.isCursorVisible = false

        textWatcher(editText1, editText2, editText1, this)
        textWatcher(editText2, editText3, editText1, this)
        textWatcher(editText3, editText4, editText2, this)
        textWatcher(editText4, editText4, editText3, this)

        editTextBackKeyListener(editText2, editText1)
        editTextBackKeyListener(editText3, editText2)
        editTextBackKeyListener(editText4, editText3)

        var passcodeString = ""
        var isFirstTimeTapNextButton = false

        nextTv.setOnClickListener {
            val editText1Str = editText1.text.toString().trim()
            val editText2Str = editText2.text.toString().trim()
            val editText3Str = editText3.text.toString().trim()
            val editText4Str = editText4.text.toString().trim()
            val finalStr = editText1Str + editText2Str + editText3Str + editText4Str

            editText1.backgroundTintList =
                ColorStateList.valueOf(resources.getColor(R.color.white))
            editText1.setTextColor(resources.getColor(R.color.white))

            editText2.backgroundTintList =
                ColorStateList.valueOf(resources.getColor(R.color.white))
            editText2.setTextColor(resources.getColor(R.color.white))

            editText3.backgroundTintList =
                ColorStateList.valueOf(resources.getColor(R.color.white))
            editText3.setTextColor(resources.getColor(R.color.white))

            editText4.backgroundTintList =
                ColorStateList.valueOf(resources.getColor(R.color.white))
            editText4.setTextColor(resources.getColor(R.color.white))
            errorTv.visibility = View.INVISIBLE

            if (finalStr.length >= 4) {
                if (!isFirstTimeTapNextButton) {
                    isFirstTimeTapNextButton = true
                    passcodeString = finalStr
                    titleTextView.text = "Confirm Passcode"
                    subTitleTv.text =
                        "Re-enter your passcode to confirm and complete the setup."
                    nextTv.text = "Set Passcode"
                    editText1.setText("")
                    editText2.setText("")
                    editText3.setText("")
                    editText4.setText("")
                    editText1.requestFocus()
                } else {
                    if (finalStr.equals(passcodeString)) {
                        Config.setPrefString(Constants.hostModePassCode, finalStr)
                        openPassCodeSavedDialog()
                        checkLockIcon()
                        dialog.dismiss()
                    } else {
                        errorTv.visibility = View.VISIBLE
                        editText1.backgroundTintList =
                            ColorStateList.valueOf(resources.getColor(R.color.dark_red))
                        editText1.setTextColor(resources.getColor(R.color.dark_red))

                        editText2.backgroundTintList =
                            ColorStateList.valueOf(resources.getColor(R.color.dark_red))
                        editText2.setTextColor(resources.getColor(R.color.dark_red))

                        editText3.backgroundTintList =
                            ColorStateList.valueOf(resources.getColor(R.color.dark_red))
                        editText3.setTextColor(resources.getColor(R.color.dark_red))

                        editText4.backgroundTintList =
                            ColorStateList.valueOf(resources.getColor(R.color.dark_red))
                        editText4.setTextColor(resources.getColor(R.color.dark_red))
                    }
                }


            } else {
                Commons.showMessage(
                    this,
                    resources.getString(R.string.enter_valid_passcode)
                )
            }
        }
        backBtn.setOnClickListener {
            dialog.dismiss()
        }

        dialog.show()
    }

    private fun textWatcher(
        editText: EditTextBackEvent,
        nextEditText: EditTextBackEvent,
        previousEditText: EditTextBackEvent,
        context: Context
    ) {
        editText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(
                s: CharSequence,
                start: Int,
                count: Int,
                after: Int
            ) {
            }

            override fun onTextChanged(s: CharSequence, start: Int, before: Int, count: Int) {
                if (s.isEmpty()) {
                    // If text is empty, move focus to the previous EditText
                    previousEditText.requestFocus()
                    previousEditText.setSelection(previousEditText.text!!.length)
                } else if (s.length > 1) {
                    if (nextEditText.text.toString() != s.toString()) {
                        // Save the new value
                        val newValue = s.subSequence(0, 1)
                        val oldValue = s.get(1)
                        // Remove the new value from the current EditText
                        editText.setText(newValue)
                        // Set the new value in the next EditText
                        nextEditText.setText(oldValue.toString())
                        nextEditText.setSelection(nextEditText.text!!.length)
                        nextEditText.requestFocus()
                        // Move cursor to the end of the text
                    }
                }
            }

            override fun afterTextChanged(s: Editable) {
            }
        })
    }

    private fun editTextBackKeyListener(
        editText: EditTextBackEvent,
        previousEditText: EditTextBackEvent
    ) {
        editText.setOnKeyListener { _, keyCode, event ->
            if (event.action == KeyEvent.ACTION_DOWN && (keyCode == KeyEvent.KEYCODE_DEL || keyCode == KeyEvent.KEYCODE_CLEAR)) {
                if (editText.text!!.isEmpty()) {
                    previousEditText.requestFocus()
                    return@setOnKeyListener true
                }
            }
            false
        }
    }

    private fun openPassCodeSavedDialog() {
        val dialog = Dialog(this, R.style.CustomDialogStyle)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(false)
        dialog.setContentView(R.layout.dialog_saved_passcode)

        val startCraftingTv = dialog.findViewById<TextView>(R.id.startCraftingTv)

        startCraftingTv.setOnClickListener {
            dialog.dismiss()
        }

        dialog.show()
    }

    fun checkLockIcon() {
        // comment for lock
        if (Commons.isHostModeEnable()) {
            ivBack.isEnabled = false
            ivBack.alpha = 0.5f
            ivPartyModeLock.setImageDrawable(resources.getDrawable(R.drawable.icon_lock))
        } else {
            ivBack.isEnabled = true
            ivBack.alpha = 1f
            ivPartyModeLock.setImageDrawable(resources.getDrawable(R.drawable.icon_unlock))
        }
    }

    fun checkPerishableIngredientsInStationsDialog(): Boolean {
        val stationsList = AppDatabase.getDatabase(this)?.stationDao()?.all
        if (stationsList!!.isNotEmpty()) {
            var perishableIngredient = false
            for (stationItem in stationsList) {
                val perishable =
                    AppDatabase.getDatabase(this)?.buParentIngredientDao()
                        ?.getPerishableById(stationItem.ingredient)
                if (perishable != null) {
                    stationItem.perishable = perishable
                    if (stationItem.perishable!!) {
                        val timeStamp = stationItem.updated
                        val millisUpdated = Config.getMillisFromTimeStamp(timeStamp)
                        val currentTimeMillis = Config.getCurrentMillisForUTC()
                        if (millisUpdated < currentTimeMillis) {
                            perishableIngredient = true
                        }
                        break
                    }
                }
            }
            if (perishableIngredient) {
                PerishableIngredientsAvailableDialog(this, stationsList)
                perishableIngredient = false
                return true
            }
        }
        return false
    }

    override fun onCraftClick(recipeId: Int) {
        if (!Commons.isSuccessLogin(this)) {
            Commons.showLoginAskingDialog(this)
            return
        } else {
            if (!LoginFlowDialogs.checkAllDataUpdatedForNavigation(this)) {
                return
            }
        }

        if (BluetoothService.mBindedService != null && BluetoothService.mBindedService!!.btConnect) {
            if (BarsysApplication.whichDeviceSelect == Constants.IS_BARSYS_360) {
                if (!checkPerishableIngredientsInStationsDialog()) {
                    val stationModelList =
                        AppDatabase.getDatabase(this)!!.stationDao().all
                    var isIngredientsQtyAvailable = false
                    var isMixerQtyAvailable = false
                    var isCheckParentChild = false
                    isItemAvailable = false
                    val allIds: MutableList<Int> = java.util.ArrayList()
                    mixerallIds.clear()
                    mixerallIds = java.util.ArrayList()
                    parentChildMap.clear()

                    val curatedRecipe =
                        AppDatabase.getDatabase(this)?.recipeDao()?.getFromId(recipeId)
                    if (curatedRecipe != null) {
                        recipeModel = curatedRecipe
                        recipeModel.curatedIngredientsGarnishModels =
                            (AppDatabase.getDatabase(this)?.curatedIngredientsGarnishDao()
                                ?.getAllRequired(recipeModel.id) as ArrayList<CuratedIngredientsGarnishModel>?)!!
                        recipeModel = Config.getRecipe(this, recipeModel)
                        recipeModel.isCustom = 0
                    } else {
                        val userCuratedRecipe =
                            AppDatabase.getDatabase(this)?.userRecipeDao()?.getById(recipeId)!!
                        val customRecipeModel = RecipeModel()
                        customRecipeModel.id = userCuratedRecipe.id
                        customRecipeModel.name = userCuratedRecipe.name
                        customRecipeModel.image = userCuratedRecipe.image
                        customRecipeModel.description = userCuratedRecipe.description
                        customRecipeModel.fkIngredientGlass = userCuratedRecipe.fkIngrediendGlass
                        customRecipeModel.mixTechnique = userCuratedRecipe.mixTechnique
                        customRecipeModel.likedByYou = userCuratedRecipe.likedByYou
                        customRecipeModel.isCustom = 1

                        val userCuratedBase =
                            AppDatabase.getDatabase(this)?.userCuratedIngredientsBaseDao()
                                ?.getAll(userCuratedRecipe.id)!!
                        for (userBase in userCuratedBase) {
                            val curatedIngredientBaseModel = CuratedIngredientsBaseModel()
                            curatedIngredientBaseModel.id = userBase.id
                            curatedIngredientBaseModel.name = userBase.name
                            curatedIngredientBaseModel.fkIngredientBase = userBase.fkIngredientBase
                            curatedIngredientBaseModel.baseQuantValue =
                                userBase.baseQuantValue!!.toDouble()
                            curatedIngredientBaseModel.fkNewIngredientBase =
                                userBase.fkNewIngredientBase
                            customRecipeModel.curatedIngredientsBaseModels.add(
                                curatedIngredientBaseModel
                            )
                        }

                        val userCuratedMixer =
                            AppDatabase.getDatabase(this)?.userCuratedMixerBaseDao()
                                ?.getAll(userCuratedRecipe.id)!!
                        for (userMixer in userCuratedMixer) {
                            val curatedIngredientMixerModel = CuratedMixersBaseModel()
                            curatedIngredientMixerModel.id = userMixer.id
                            curatedIngredientMixerModel.name = userMixer.name
                            curatedIngredientMixerModel.fkIngredientMixer =
                                userMixer.fkIngredientMixer
                            curatedIngredientMixerModel.mixerQuantValue = userMixer.mixerQuantValue
                            curatedIngredientMixerModel.fkNewIngredientMixer =
                                userMixer.fkNewIngredientMixer
                            customRecipeModel.curatedMixersBaseModels.add(
                                curatedIngredientMixerModel
                            )
                        }

                        val userCuratedGarnish =
                            AppDatabase.getDatabase(this)?.userCuratedIngredientsGarnishDao()
                                ?.getAllById(userCuratedRecipe.id)!!
                        for (userGarnish in userCuratedGarnish) {
                            val curatedIngredientGarnishModel = CuratedIngredientsGarnishModel()
                            curatedIngredientGarnishModel.id = userGarnish.id
                            curatedIngredientGarnishModel.fkIngredientGarnish =
                                userGarnish.fkIngredientGarnish
                            curatedIngredientGarnishModel.garnishQuantMetric =
                                userGarnish.garnishQuantMetric?.toInt()!!
                            curatedIngredientGarnishModel.garnishQuantValue =
                                userGarnish.garnishQuantValue?.toDouble()!!
                            curatedIngredientGarnishModel.fkNewIngredientGarnish =
                                userGarnish.fkNewIngredientGarnish
                            customRecipeModel.curatedIngredientsGarnishModels.add(
                                curatedIngredientGarnishModel
                            )
                        }
                        recipeModel = customRecipeModel
                    }

                    if (stationModelList.isNotEmpty()) {
                        val filteredIngredients = recipeModel.curatedIngredientsBaseModels.filter {
                            it.fkIngredientBase != 0
                        }

                        if (filteredIngredients.isNotEmpty()) {
                            for (liquor in filteredIngredients) {
                                allIds.add(liquor.fkIngredientBase)
                            }
                            /* for (liquor in filteredIngredients) {
                                 isItemAvailable = Constants.isStationInIngredientsList(
                                     stationModelList as ArrayList<StationModel>,
                                     liquor
                                 )
                                 if (!isItemAvailable) {
                                     break
                                 }
                             }*/
                        }
                        mixerallIds.clear()

                        if (isItemAvailable && recipeModel.curatedMixersBaseModels.isNotEmpty()) {
                            for (mixer in recipeModel.curatedMixersBaseModels) {
                                mixerallIds.add(mixer.fkIngredientMixer)
                            }

                            for (mixer in recipeModel.curatedMixersBaseModels) {
                                isItemAvailable = Constants.isStationInMixerList(
                                    stationModelList as ArrayList<StationModel>,
                                    mixer
                                )
                                if (!isItemAvailable) {
                                    break
                                }
                            }
                        } else {
                            for (mixer in recipeModel.curatedMixersBaseModels) {
                                mixerallIds.add(mixer.fkIngredientMixer)
                            }
                        }

                        if (!isItemAvailable) {
                            isCheckParentChild = true
                            myProgressDialog = MyProgressDialog.show(this, "", "")
                            setLogic(object : MixDetailsActivity.LogicCallback {
                                override fun onLogicCompleted() {
                                    // UI thread par ProgressDialog ko dismiss karna

                                    Handler(Looper.getMainLooper()).post {
                                        isCheckParentChild = false
                                        if (allIds.isNotEmpty() && parentChildMap.isNotEmpty()) {
                                            outer@ for ((originalId, stationId) in parentChildMap) {
                                                for (itemIngredients in filteredIngredients) {
                                                    if (itemIngredients.fkIngredientBase == originalId) {
                                                        isIngredientsQtyAvailable =
                                                            Constants.isQtyInParentChildList(
                                                                stationModelList as ArrayList<StationModel>,
                                                                stationId,
                                                                itemIngredients.baseQuantValue
                                                            )
                                                        if (!isIngredientsQtyAvailable) {
                                                            break@outer
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                        if (mixerallIds.isNotEmpty() && parentChildMap.isNotEmpty()) {
                                            outer@ for ((originalId, stationId) in parentChildMap) {
                                                for (mixer in recipeModel.curatedMixersBaseModels) {
                                                    if (mixer.fkIngredientMixer == originalId) {
                                                        isMixerQtyAvailable =
                                                            Constants.isQtyInParentChildList(
                                                                stationModelList as ArrayList<StationModel>,
                                                                stationId,
                                                                mixer.mixerQuantValue
                                                            )
                                                        if (!isMixerQtyAvailable) {
                                                            break@outer
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                        Log.d(
                                            "TAG",
                                            "onCraftClick: $isItemAvailable, $isMixerQtyAvailable, $isIngredientsQtyAvailable"
                                        )
                                        if (isItemAvailable && isMixerQtyAvailable && isIngredientsQtyAvailable) {
                                            val gson = Gson()
                                            val parentChildMapJson = gson.toJson(parentChildMap)
                                            Log.d("TAG", "onLogicCompleted: hello - 1")
                                            val intent = Intent(
                                                applicationContext,
                                                PouringActivity::class.java
                                            )
                                            intent.putExtra("recipeId", recipeModel.id)
                                            intent.putExtra("isFromParentChildCheck", true)
                                            intent.putExtra(
                                                "parentChildMapJson",
                                                parentChildMapJson
                                            )
                                            startActivityForResult(
                                                intent,
                                                Constants.MoreOptionRequestCode
                                            )
                                        } else {
                                            Log.d("TAG", "onLogicCompleted: hello - 1 - err")
                                            if (!isItemAvailable) {
                                                showToast(resources.getString(R.string.str_ingredients_not_available_into_station))
                                            } else {
                                                showToast(resources.getString(R.string.str_ingredients_quantity_not_much_available_into_station))
                                            }

                                        }

                                        if (myProgressDialog != null && myProgressDialog!!.isShowing) {
                                            myProgressDialog!!.dismiss()
                                        }
                                    }
                                }
                            }, allIds, stationModelList)

                        }

                        if (filteredIngredients.isNotEmpty()) {
                            for (liquor in filteredIngredients) {
                                isIngredientsQtyAvailable = Constants.isQtyInIngredientsList(
                                    stationModelList as ArrayList<StationModel>,
                                    liquor,
                                    isIngredientsQtyAvailable
                                )
                                if (!isIngredientsQtyAvailable) {
                                    break
                                }
                            }
                        } else {
                            isIngredientsQtyAvailable = true
                        }

                        if (recipeModel.curatedMixersBaseModels.isNotEmpty()) {
                            for (mixer in recipeModel.curatedMixersBaseModels) {
                                isMixerQtyAvailable = Constants.isQtyInMixerList(
                                    stationModelList as ArrayList<StationModel>,
                                    mixer,
                                    isMixerQtyAvailable
                                )
                                if (!isMixerQtyAvailable) {
                                    break
                                }
                            }
                        } else {
                            isMixerQtyAvailable = true
                        }

                        UserNewEventService.craftBeginAnalyticsEvent(context = this, recipe = recipeModel, legacyId = "Nil")
                        if (!isCheckParentChild) {
                            Log.d("TAG", "onLogicCompleted: hello - 2")
                            if (isItemAvailable && isMixerQtyAvailable && isIngredientsQtyAvailable) {
                                val intent = Intent(this, PouringActivity::class.java)
                                intent.putExtra("recipeId", recipeModel.id)
                                startActivityForResult(intent, Constants.MoreOptionRequestCode)
                            } else {
                                Log.d("TAG", "onLogicCompleted: hello - 2 - err")
                                if (!isItemAvailable) {
                                    showToast(resources.getString(R.string.str_ingredients_not_available_into_station))
                                } else {
                                    showToast(resources.getString(R.string.str_ingredients_quantity_not_much_available_into_station))
                                }
                            }
                        }
                    } else {
                        showToast(resources.getString(R.string.str_please_add_ingredients_into_station))
                    }
                }
            } else {
                UserNewEventService.craftBeginAnalyticsEvent(context = this, recipe = recipeModel, legacyId = "Nil")
                val intent = Intent(this, PouringActivity::class.java)
                intent.putExtra("recipeId", recipeId)
                startActivityForResult(intent, Constants.MoreOptionRequestCode)
            }

        }
    }

    private fun setLogic(
        callback: MixDetailsActivity.LogicCallback,
        allIds: MutableList<Int>,
        stationModelList: List<StationModel>
    ) {
        Handler(Looper.getMainLooper()).postDelayed({
            val parentChain: List<IngredientsTable> =
                Constants.getParentChain(this, allIds)
            /* val childChain: List<IngredientsTable> =
                 Constants.getChildChain(this, allIds)*/
            if (parentChain.isNotEmpty()) {
                for (id in allIds) {
                    val ingredient =
                        AppDatabase.getDatabase(this)?.ingredientsDao()?.getIngredientById(id)
                    //outer@ while (true) {
                    if (ingredient != null) {
                        if (ingredient.parent_ingredient_id != 0) {
                            outer@ for (stationItem in stationModelList) {
                                if (id == stationItem.ingredient || ingredient.parent_ingredient_id == stationItem.ingredient) {
                                    parentChildMap[id] = stationItem.ingredient
                                    break@outer
                                }
                            }
                            /*ingredient =
                                AppDatabase.getDatabase(this)?.ingredientsDao()
                                    ?.getIngredientById(ingredient.parent_ingredient_id)*/
                        }
                    }
                    //   }
                }
            }
            /*if (childChain.isNotEmpty()) {
                for (id in allIds) {
                    val children =
                        AppDatabase.getDatabase(this)?.ingredientsDao()
                            ?.getIngredientsByParentId(id)
                    if (children != null) {
                        outer@ for (child in children) {
                            if (!child.name.contains("flavored", true) && !child.name.contains(
                                    "infused",
                                    true
                                )
                            ) {
                                for (stationItem in stationModelList) {
                                    if (id == stationItem.ingredient || child.id == stationItem.ingredient) {
                                        parentChildMap[id] = stationItem.ingredient
                                        break@outer
                                    }
                                }
                            }
                        }
                    }
                }
            }*/


            /*  parentChain?.let { allIds.addAll(it.map { item -> item.id }) }
              childChain?.let { allIds.addAll(it.map { item -> item.id }) }

              isItemAvailable = isStationInParentIngredientsList(
                  allIds,
                  stationModelList as ArrayList<StationModel>
              )*/
            var isMatchOriginalId = false
            var isMatchStationId = false
            outer@ for (id in allIds) {
                isMatchOriginalId = false
                for ((originalId, stationId) in parentChildMap) {
                    if (id == originalId) {
                        isMatchOriginalId = true
                        for (station in stationModelList) {
                            isMatchStationId = false
                            if (station.ingredient == stationId) {
                                isMatchStationId = true
                                isItemAvailable = true
                                break
                            }
                        }
                        if (!isMatchStationId) {
                            isItemAvailable = false
                            break@outer
                        }
                    }
                }

                if (!isMatchOriginalId) {
                    isItemAvailable = false
                    break@outer
                }
            }

            if (allIds.isEmpty() && !isItemAvailable) {
                isItemAvailable = true
            }

            if (isItemAvailable && recipeModel.curatedMixersBaseModels.isNotEmpty()) {
                //mixerallIds.clear()
                //mixerallIds.addAll(getParentChildMixListData(mixerallIds, stationModelList))
                mixerallIds = getParentChildMixListData(mixerallIds, stationModelList)
                if (mixerallIds.isNotEmpty()) {
                    Log.d("TAG", "setLogic: mixer_all_ids_not_empty")
                    val mixerallIdsTemp: MutableList<Int> = java.util.ArrayList()
                    for (id in mixerallIds) {
                        if (parentChildMap.containsKey(id)) {
                            // If the id is found in parentChildMap, add the corresponding StationId to mixerallIdsTemp
                            mixerallIdsTemp.add(parentChildMap[id]!!)
                        } else {
                            // If the id is not found in parentChildMap, add the OriginalId itself to mixerallIdsTemp
                            mixerallIdsTemp.add(id)
                        }
                    }
                    if (mixerallIdsTemp.isEmpty()) {
                        mixerallIdsTemp.addAll(mixerallIds)
                    }
                    isItemAvailable = Constants.isStationInParentIngredientsList2(
                        mixerallIdsTemp,
                        stationModelList as ArrayList<StationModel>
                    )
                }

            }
            callback.onLogicCompleted()
        }, 10)

    }

    private fun getParentChildMixListData(
        mixerallIds: MutableList<Int>,
        stationModelList: List<StationModel>
    ): MutableList<Int> {
        val parentChainMixer: List<MixersTable> =
            Constants.getParentMixerChain(this, mixerallIds)
        /* val childChainMixer: List<MixersTable> =
             Constants.getChildChainMixer(this, mixerallIds)*/
        var mixerallIdsToAdd: MutableList<Int> = java.util.ArrayList()

        if (parentChainMixer.isNotEmpty()) {
            /* for (id in mixerallIds) {
                 var ingredient =
                     AppDatabase.getDatabase(this)?.mixersDao()?.getIngredientsById(id)
                 outer@ while (true) {
                     if (ingredient != null) {
                         if (ingredient.parent_ingredient_id != 0 && !ingredient.name.contains(
                                 "flavored",
                                 true
                             ) && !ingredient.name.contains(
                                 "infused", true
                             )
                         ) {
                             for (stationItem in stationModelList) {
                                 if (id == stationItem.ingredient || ingredient.parent_ingredient_id == stationItem.ingredient) {
                                     parentChildMap[id] = stationItem.ingredient

                                     if (!mixerallIds.contains(stationItem.ingredient)) {
                                         mixerallIds.add(stationItem.ingredient)
                                     }
                                     break@outer
                                     Log.e("justCheck", "getParentChildMixListData: ")
                                 }
                             }
                             ingredient =
                                 AppDatabase.getDatabase(this)?.mixersDao()
                                     ?.getIngredientsById(ingredient.parent_ingredient_id)
                         } else {
                             break@outer
                         }
                     }
                 }
             }*/
            val iterator = mixerallIds.iterator()
            while (iterator.hasNext()) {
                val id = iterator.next()
                var ingredient = AppDatabase.getDatabase(this)?.mixersDao()?.getIngredientsById(id)

                //   outer@ while (true) {
                if (ingredient != null) {
                    if (ingredient.parent_ingredient_id != 0) {
                        outer@ for (stationItem in stationModelList) {
                            if ((id == stationItem.ingredient && stationItem.type.equals("1")) || (ingredient.parent_ingredient_id == stationItem.ingredient && stationItem.type.equals(
                                    "1"
                                ))
                            ) {
                                parentChildMap[id] = stationItem.ingredient

                                if (!mixerallIds.contains(stationItem.ingredient)) {
                                    // Instead of modifying the list directly, collect the items to add
                                    mixerallIdsToAdd.add(stationItem.ingredient)
                                }
                                break@outer
                            }
                        }
                        /*ingredient = AppDatabase.getDatabase(this)?.mixersDao()
                            ?.getIngredientsById(ingredient.parent_ingredient_id)*/
                    }
                }
                //}
            }

            mixerallIds.addAll(mixerallIdsToAdd)

        }

        /* if (childChainMixer.isNotEmpty()) {
             for (id in mixerallIds) {
                 val children =
                     AppDatabase.getDatabase(this)?.mixersDao()?.getIngredientsByParentId(id)
                 if (children != null) {
                     outer@ for (child in children) {
                         if (!child.name.contains("flavored", true) && !child.name.contains(
                                 "infused",
                                 true
                             )
                         ) {
                             for (stationItem in stationModelList) {
                                 if (id == stationItem.ingredient || child.id == stationItem.ingredient) {
                                     parentChildMap[id] = stationItem.ingredient
                                     if (!mixerallIds.contains(stationItem.ingredient)) {
                                         mixerallIds.add(stationItem.ingredient)
                                     }
                                     break@outer
                                 }
                             }
                         } else {
                             break@outer
                         }
                     }
                 }
             }
         }*/
        /* if (childChainMixer.isNotEmpty()) {
             val iterator = mixerallIds.iterator()
             val mixerallIdsToAdd2 = mutableListOf<Int>() // Collect items to add later

             while (iterator.hasNext()) {
                 val id = iterator.next()
                 val children =
                     AppDatabase.getDatabase(this)?.mixersDao()?.getIngredientsByParentId(id)
                 if (children != null) {
                     outer@ for (child in children) {
                         if (!child.name.contains("flavored", true) && !child.name.contains(
                                 "infused",
                                 true
                             )
                         ) {
                             for (stationItem in stationModelList) {
                                 if ((id == stationItem.ingredient && stationItem.type.equals("1")) || child.id == stationItem.ingredient) {
                                     parentChildMap[id] = stationItem.ingredient
                                     if (!mixerallIds.contains(stationItem.ingredient)) {
                                         mixerallIdsToAdd2.add(stationItem.ingredient) // Collect the item to add later
                                     }
                                     break@outer
                                 }
                             }
                         } else {
                             break@outer
                         }
                     }
                 }
             }

             mixerallIds.addAll(mixerallIdsToAdd2)
         }*/

        return mixerallIds
    }

    override fun onConnectionChanged(state: Boolean) {
        if (!state) {
            BarsysApplication.bleManager = null
            BluetoothService.mBindedService = null
            BarsysApplication.whichDeviceSelect = -1
            Config.setPrefString(Constants.hostModePassCode, "")
            Config.callAddActivity(
                this@PartyModeReadyToPour,
                Act.disconnect360.value,
                Config.getPrefString(Constants.deviceName360)
            )
            Config.bluetoothOff(this, HomeActivity::class.java)
        }
    }

    override fun onProgress(progress: Int, text: String) {

    }

    private val BLUETOOTH_PERMISSIONS_S1 = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        arrayOf(Manifest.permission.BLUETOOTH_CONNECT)
    } else {
        arrayOf()
    }

    fun clickOnBluetooth() {
        if (BluetoothService.mBindedService != null && BluetoothService.mBindedService!!.btConnect) {
            openDeviceConnectedDialog()
        } else {
            val bluetoothAdapter = BluetoothAdapter.getDefaultAdapter()
            if (!bluetoothAdapter.isEnabled) {
                openBluetoothOnPermissionDialog()
            } else {
                openDialog()
            }
        }
    }

    fun openDialog() {
        val dialog = Dialog(this, R.style.CustomDialogStyle)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(true)
        dialog.setContentView(R.layout.dialog_choose_device)

        val closeImageView = dialog.findViewById<ImageView>(R.id.closeImageView)
        val barsysCoasterLayout = dialog.findViewById<LinearLayout>(R.id.barsys_coaster_layout)
        val barsys360Layout = dialog.findViewById<LinearLayout>(R.id.barsys360Layout)
        val blurView = dialog.findViewById<BlurView>(R.id.blurView)
        val radius = 20f

        val decorView = window.decorView
        val rootView = decorView.findViewById<ViewGroup>(android.R.id.content)

        blurView.setupWith(rootView, RenderScriptBlur(this))
            .setBlurRadius(radius)

        blurView.outlineProvider = ViewOutlineProvider.BACKGROUND
        blurView.clipToOutline = true
        blurView.setBlurRadius(20f)

        closeImageView.setOnClickListener {
            BarsysApplication.whichDeviceSelect = -1
            dialog.dismiss()
        }

        barsysCoasterLayout.setOnClickListener {
            dialog.dismiss()
            /*val isCoasterOnBoardOpen1 = getPrefBoolean(Constants.isCoasterOnBoardOpen)
             if (!isCoasterOnBoardOpen1) {
                flutterEngine = FlutterEngine(this)
                flutterEngine.navigationChannel.setInitialRoute("device_onboarding_only_coaster")
                callBackFromFlutterCode()

                whichDeviceSelect = Constants.IS_BARSYS_COSTER
                setPrefBoolean(Constants.isCoasterOnBoardOpen, true)
                openFlutterCode("device_onboarding_only_coaster", this)
                return@setOnClickListener
            }*/

            activity = this

            ConnectionReceiver.bindListener(this)

            setOnResume()
            bluetoothClick()
            BarsysApplication.isSearchDialogCancel = false
            BarsysApplication.whichDeviceSelect = Constants.IS_BARSYS_COSTER
            //openDialog2(HashMap())
        }
        barsys360Layout.setOnClickListener {
            dialog.dismiss()
            /*val is360OnBoardOpen1 = getPrefBoolean(Constants.is360OnBoardOpen)
            if (!is360OnBoardOpen1) {
                flutterEngine = FlutterEngine(this)
                flutterEngine.navigationChannel.setInitialRoute("device_onboarding_only_360")
                callBackFromFlutterCode()

                whichDeviceSelect = Constants.IS_BARSYS_360
                setPrefBoolean(Constants.is360OnBoardOpen, true)
                openFlutterCode("device_onboarding_only_360", this)
                return@setOnClickListener
            }*/

            activity = this

            ConnectionReceiver.bindListener(this)

            BarsysApplication.whichDeviceSelect = Constants.IS_BARSYS_360

            setOnResume()
            bluetoothClick()
            BarsysApplication.isSearchDialogCancel = false
            //openDialog2(HashMap())
        }
        dialog.show()
    }

    private fun openBluetoothOnPermissionDialog() {
        val dialog = Dialog(this, R.style.CustomDialogStyle)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(true)
        dialog.setContentView(R.layout.dialog_bluetooth_permission)

        val enableTv = dialog.findViewById<TextView>(R.id.enableTv)

        enableTv.setOnClickListener {
            dialog.dismiss()
            activity = this
            val enableBtIntent = Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (ActivityCompat.checkSelfPermission(
                        activity!!, Manifest.permission.BLUETOOTH_CONNECT
                    ) != PackageManager.PERMISSION_GRANTED
                ) {
                    ActivityCompat.requestPermissions(
                        activity!!, BLUETOOTH_PERMISSIONS_S1, 24
                    )
                    return@setOnClickListener
                }
            }
            startActivityForResult(enableBtIntent, 1)
        }

        dialog.show()
    }

    private fun openDeviceConnectedDialog() {
        val dialog = Dialog(this, R.style.CustomDialogStyle)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(true)
        dialog.setContentView(R.layout.dialog_device_connected)

        val closeImageView = dialog.findViewById<ImageView>(R.id.closeImageView)
        val deviceImg = dialog.findViewById<ImageView>(R.id.deviceImg)
        val deviceTitle = dialog.findViewById<TextView>(R.id.deviceTitle)
        val deviceName = dialog.findViewById<TextView>(R.id.deviceName)
        val disconnectTv = dialog.findViewById<TextView>(R.id.disconnectTv)
        val blurView = dialog.findViewById<BlurView>(R.id.blurView)
        val radius = 20f

        val decorView = window.decorView
        val rootView = decorView.findViewById<ViewGroup>(android.R.id.content)

        blurView.setupWith(rootView, RenderScriptBlur(this))
            .setBlurRadius(radius)

        blurView.outlineProvider = ViewOutlineProvider.BACKGROUND
        blurView.clipToOutline = true
        blurView.setBlurRadius(20f)

        closeImageView.setOnClickListener {
            dialog.dismiss()
        }
        disconnectTv.setOnClickListener {
            dialog.dismiss()
            if (BluetoothService.mBindedService != null && BluetoothService.mBindedService!!.btConnect) {
                if (BarsysApplication.whichDeviceSelect == Constants.IS_BARSYS_360) {
                    if (!this.isDestroyed && activity is HomeActivity) {
                        (activity as HomeActivity).updateViewPagerForControlCenter()
                        (activity as HomeActivity).updateViewPagerForMyBar()
                    }
                }
                BluetoothService.mBindedService!!.disconnectble(this)
                 UserNewEventService.deviceDisconnectedAnalyticsEvent(
                    context = this
                )}
        }

        if (BarsysApplication.whichDeviceSelect == Constants.IS_BARSYS_360) {
            deviceImg.setImageDrawable(resources.getDrawable(R.drawable.barsys_360_device_img))
            deviceTitle.text = "Barsys360"
        }

        deviceName.text = Interchange.name

        dialog.show()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        when (requestCode) {
            Constants.RESULT_CLOSE_ALL -> {
                val abc = data?.getBooleanExtra("ABC", false)
                if (abc != null) {
                    if (abc) {
                        setResult(Constants.RESULT_CLOSE_ALL, data)
                        finish()
                    }
                }
            }
        }
    }
}