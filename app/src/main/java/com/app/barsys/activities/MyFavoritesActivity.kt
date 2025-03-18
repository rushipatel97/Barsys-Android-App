package com.app.barsys.activities

import android.app.Activity
import android.app.Dialog
import android.bluetooth.BluetoothAdapter
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.Bundle
import android.os.CountDownTimer
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.View
import android.view.ViewGroup
import android.view.ViewOutlineProvider
import android.view.Window
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.annotation.RequiresApi
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.adapter.FavoritesAdapter
import com.app.barsys.application.BarsysApplication
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.bluetooth.AvailableMachineAdapter
import com.app.barsys.bluetooth.BLEdevice
import com.app.barsys.database.AppDatabase
import com.app.barsys.database.IngredientsTable
import com.app.barsys.database.MixersTable
import com.app.barsys.database.UserFavoritesModel
import com.app.barsys.interfaces.ResponseInterface
import com.app.barsys.models.CuratedIngredientsBaseModel
import com.app.barsys.models.CuratedIngredientsGarnishModel
import com.app.barsys.models.CuratedMixersBaseModel
import com.app.barsys.models.RecipeModel
import com.app.barsys.models.StationModel
import com.app.barsys.models.UserCuratedIngredientsBaseModel
import com.app.barsys.models.UserCuratedIngredientsGarnishModel
import com.app.barsys.models.UserCuratedMixersBaseModel
import com.app.barsys.models.UserRecipeModel
import com.app.barsys.otamodule.app.ConnectionListener
import com.app.barsys.otamodule.app.ConnectionReceiver
import com.app.barsys.otamodule.app.ProgressListener
import com.app.barsys.otamodule.app.ProgressReceiver
import com.app.barsys.services.BluetoothService
import com.app.barsys.utils.AnalyticsEvent
import com.app.barsys.utils.Commons
import com.app.barsys.utils.Config
import com.app.barsys.utils.Constants
import com.app.barsys.utils.LoginFlowDialogs
import com.app.barsys.utils.MyProgressDialog
import com.app.barsys.utils.PerishableIngredientsAvailableDialog
import com.google.gson.Gson
import com.google.gson.JsonElement
import eightbitlab.com.blurview.BlurView
import eightbitlab.com.blurview.RenderScriptBlur

class MyFavoritesActivity : BaseActivity(), ResponseInterface, FavoritesAdapter.DeleteCount,
    ProgressListener, ConnectionListener, FavoritesAdapter.CraftCallback {

    private lateinit var backImg: ImageView
    private lateinit var mainBGLayout: View
    private lateinit var myFavoritesRv: RecyclerView
    private val recipeModels: ArrayList<RecipeModel> = ArrayList()
    private val userRecipeModels: ArrayList<UserRecipeModel> = ArrayList()
    private val userFavoritesModelList: ArrayList<UserFavoritesModel> = ArrayList()
    private lateinit var noDataFoundTv: TextView
    var isItemAvailable = false
    var mixerallIds: MutableList<Int> = java.util.ArrayList()
    var parentChildMap = HashMap<Int, Int>()

    /*private lateinit var flutterEngine: FlutterEngine
    private lateinit var channel: MethodChannel*/
    private var myProgressDialog: MyProgressDialog? = null
    private lateinit var recipeModel: RecipeModel
    var searchableDeviceDialog: Dialog? = null
    private var countDownTimer: CountDownTimer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_my_favorites)
        init()
        setLocalBroadCast()
    }

    private fun setLocalBroadCast() {
        val intentFilter = IntentFilter("customRecipeBroadcastReceiver")
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(customRecipeBroadcastReceiver, intentFilter, RECEIVER_EXPORTED)
        } else {
            registerReceiver(customRecipeBroadcastReceiver, intentFilter)
        }
    }

    val customRecipeBroadcastReceiver: BroadcastReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            if ("customRecipeBroadcastReceiver" == intent.action) {

                val intent = Intent()
                intent.putExtra("tab", 2)
                intent.putExtra("recipeId", recipeModel.id)
                intent.putExtra("fromRecipeDetails", true)
                if (BarsysApplication.whichDeviceSelect == Constants.IS_BARSYS_360) {
                    intent.putExtra("isFromParentChildCheck", true)
                    intent.putExtra("parentChildMapJson", Gson().toJson(parentChildMap))
                }
                intent.putExtra("isCustom", recipeModel.isCustom != 0)
                setResult(RESULT_OK, intent)
                finish()
            }
        }
    }

    private fun setFavoriteLayout() {
        val userFavoritesModels: List<UserFavoritesModel> =
            AppDatabase.getDatabase(this)?.favRecipeDao()?.all!!
        recipeModels.clear()
        userRecipeModels.clear()
        userFavoritesModelList.clear()
        userFavoritesModelList.addAll(userFavoritesModels)
        if (userFavoritesModelList.size > 0) {
            noDataFoundTv.visibility = View.GONE
            myFavoritesRv.visibility = View.VISIBLE
            for (i in userFavoritesModelList.indices) {
                val recipeModel: RecipeModel? =
                    AppDatabase.getDatabase(this)?.recipeDao()?.getFromId(
                        userFavoritesModels[i].fkCuratedRecipeDisp
                    )
                if (recipeModel != null) {
                    recipeModels.add(recipeModel)
                }
                val userRecipeModel: UserRecipeModel? =
                    AppDatabase.getDatabase(this)?.userRecipeDao()?.getById(
                        userFavoritesModels[i].fkCustomRecipeDisp
                    )
                if (userRecipeModel != null) {
                    userRecipeModels.add(userRecipeModel)
                }
            }

            for (uRV in userRecipeModels) {
                val recipeModel = RecipeModel()
                recipeModel.id = uRV.id
                recipeModel.name = uRV.name
                recipeModel.image = uRV.image
                recipeModel.likecount = 1
                recipeModel.isCustom = 1
                recipeModel.likedByYou = uRV.likedByYou
                recipeModels.add(recipeModel)
            }

            val deleted_recipe =
                userFavoritesModelList.find { it.id == 176767 && it.fkUserId == 72641 }
            userFavoritesModelList.remove(deleted_recipe)

            if (recipeModels.isEmpty()) {
                noDataFoundTv.visibility = View.VISIBLE
                myFavoritesRv.visibility = View.GONE
            }

            val readyAdapter =
                FavoritesAdapter(
                    Config.getRecipes(this, recipeModels) as ArrayList<RecipeModel>,
                    this,
                    this,
                    this
                )
            myFavoritesRv.layoutManager =
                LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)
            myFavoritesRv.adapter = readyAdapter
            myFavoritesRv.onFlingListener = null

            AnalyticsEvent().setRecipeCountFromVerticalRecyclerView(
                myFavoritesRv,
                this,
                Config.getRecipes(this, recipeModels),
                myFavoritesRv.layoutManager as LinearLayoutManager
            )

        } else {
            noDataFoundTv.visibility = View.VISIBLE
            myFavoritesRv.visibility = View.GONE
        }

    }

    private fun init() {
        registerScreenName(javaClass.simpleName)

        backImg = findViewById(R.id.back_img)
        myFavoritesRv = findViewById(R.id.myFavoritesRv)
        noDataFoundTv = findViewById(R.id.noDataFoundTv)
        mainBGLayout = findViewById(R.id.mainBGLayout)
        recipeModel = RecipeModel()

        if (BarsysApplication.whichDeviceSelect == Constants.IS_BARSYS_360) {
            mainBGLayout.setBackgroundDrawable(resources.getDrawable(R.drawable.barsys_360_main_bg))
        } else {
            mainBGLayout.setBackgroundDrawable(resources.getDrawable(R.drawable.barsys_coaster_main_bg))
        }


        backImg.setOnClickListener { finish() }
    }

    @RequiresApi(Build.VERSION_CODES.N)
    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == Constants.MoreOptionRequestCode && resultCode == Activity.RESULT_OK) {
            val isTabSelected: Int? = data?.getIntExtra("tab", 0)
            if (isTabSelected != null && isTabSelected != 0) {
                val intent = Intent()
                intent.putExtra("tab", isTabSelected)

                if (isTabSelected == 2) {
                    val fromRecipeDetails: Boolean =
                        data.getBooleanExtra("fromRecipeDetails", false)
                    if (fromRecipeDetails == true) {
                        val recipeId: Int = data.getIntExtra("recipeId", 0)
                        val isCustom: Boolean =
                            data.getBooleanExtra("isCustom", false)
                        intent.putExtra("recipeId", recipeId)
                        intent.putExtra("fromRecipeDetails", true)
                        intent.putExtra("isCustom", isCustom)

                        val isFromParentChildCheck: Boolean =
                            data.getBooleanExtra("isFromParentChildCheck", false)
                        if (isFromParentChildCheck == true) {
                            val parentChildMapJson = data.getStringExtra("parentChildMapJson")
                            intent.putExtra("parentChildMapJson", parentChildMapJson)
                            intent.putExtra("isFromParentChildCheck", true)
                        }
                    }
                }

                setResult(RESULT_OK, intent)
                finish()
                return
            }
            val id1: Int? = data?.getIntExtra("id", 0)
            if (id1 != 0) {
                recipeModels.removeIf { it.id == id1 }
                myFavoritesRv.adapter?.notifyDataSetChanged()

                val returnIntent = Intent()
                returnIntent.putExtra("isLike", false)
                returnIntent.putExtra("id", id1)
                setResult(Activity.RESULT_OK, returnIntent)
            }
        }
    }

    override fun success(jsonElement: JsonElement?, tag: String?) {
        if (tag == Constants.PostUserFavoritesApiCall || tag == Constants.StatUserEventLike) {
            getUserFavourite(this, Constants.GetUserFavoritesApiCall)
        } else if (tag.equals(Constants.GetUserFavoritesApiCall, ignoreCase = true)) {
            val userFavoritesModels: java.util.ArrayList<UserFavoritesModel> =
                UserFavoritesModel.getUserFavorite(jsonElement)
            AppDatabase.getDatabase(this)!!.favRecipeDao().deleteAll()
            AppDatabase.getDatabase(this)!!.favRecipeDao().insertAll(userFavoritesModels)
            getRecipeApicall(this, Constants.RecipeApiCall)
        } else if (tag.equals(Constants.RecipeApiCall, ignoreCase = true)) {
            Log.d("TAG", "success: I am here 1 -- curated recipes")
            val recipeModels: ArrayList<RecipeModel> = RecipeModel().getAllRecipe(jsonElement!!)
            if (!recipeModels.isNullOrEmpty()) {
                Constants.normalizeRecipeModels(recipeModels)
            }
            AppDatabase.getDatabase(this)!!.recipeDao()!!.deleteAll()
            AppDatabase.getDatabase(this)!!.recipeDao()!!.insertAll(recipeModels)

            AppDatabase.getDatabase(this)!!.curatedIngredientsBaseDao()!!.deleteAll()
            val ingre: ArrayList<CuratedIngredientsBaseModel> =
                ArrayList()
            for (i in recipeModels.indices) {
                ingre.addAll(recipeModels[i].curatedIngredientsBaseModels)
            }
            AppDatabase.getDatabase(this)!!.curatedIngredientsBaseDao()!!.insertAll(ingre)

            AppDatabase.getDatabase(this)!!.curatedIngredientsMixerDao()!!.deleteAll()
            val mixers: ArrayList<CuratedMixersBaseModel> = ArrayList()
            for (i in recipeModels.indices) {
                mixers.addAll(recipeModels[i].curatedMixersBaseModels)
            }
            AppDatabase.getDatabase(this)!!.curatedIngredientsMixerDao()!!.insertAll(mixers)

            AppDatabase.getDatabase(this)!!.curatedIngredientsGarnishDao()!!.deleteAll()
            val garni: ArrayList<CuratedIngredientsGarnishModel> =
                ArrayList<CuratedIngredientsGarnishModel>()
            for (i in recipeModels.indices) {
                garni.addAll(recipeModels[i].curatedIngredientsGarnishModels)
            }
            AppDatabase.getDatabase(this)!!.curatedIngredientsGarnishDao()!!.insertAll(garni)

            val recipeModelss: List<RecipeModel> = Config.getRecipes(
                this, AppDatabase.getDatabase(this)!!.recipeDao()!!.all
            )
            AppDatabase.getDatabase(this)!!.recipeDao()!!.update(recipeModelss)

            getUserCustomRecipeApicall(this, Constants.UserRecipeGetApiCall2)
        } else if (tag.equals(Constants.UserRecipeGetApiCall2, ignoreCase = true)) {
            Log.d("TAG", "success: I am here 2 -- custom recipes")
            val recipeModels: java.util.ArrayList<UserRecipeModel> =
                UserRecipeModel().getAllUserRecipe(jsonElement!!)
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
            val userId: Int = Config.getPrefInt(Constants.userId)
            val recipeModelss: List<UserRecipeModel> = Config.getUserRecipes(
                this,
                AppDatabase.getDatabase(this)?.userRecipeDao()?.getAll(userId)!!
            )
            AppDatabase.getDatabase(this)?.userRecipeDao()?.update(recipeModelss)

            setFavoriteLayout()
        }
    }

    override fun onDeleteCount(position: Int) {
        /*if (userFavoritesModelList.isNotEmpty()) {
            userFavoritesModelList.removeAt(position)
            if (userFavoritesModelList.isEmpty()) {
                noDataFoundTv.visibility = View.VISIBLE
                myFavoritesRv.visibility = View.GONE
            }
        }*/
    }

    private fun checkPerishableIngredientsInStationsDialog(): Boolean {
        val stationsList = AppDatabase.getDatabase(this)?.stationDao()?.all
        if (stationsList!!.isNotEmpty()) {
            var perishableIngredient = false
            for (stationItem in stationsList) {
                val perishable =
                    AppDatabase.getDatabase(this)?.buParentIngredientDao()
                        ?.getPerishableById(stationItem.ingredient)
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
            if (perishableIngredient) {
                PerishableIngredientsAvailableDialog(this, stationsList)
                perishableIngredient = false
                return true
            }
        }
        return false
    }

    override fun onCraftCall(recipeId: Int) {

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

                if (checkPerishableIngredientsInStationsDialog()) {
                    //not-to-do
                } else {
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
                recipeModel.id = recipeId
                val intent = Intent(this, PouringActivity::class.java)
                intent.putExtra("recipeId", recipeModel.id)
                startActivityForResult(intent, Constants.MoreOptionRequestCode)
            }
        } else {
            //showToast(resources.getString(R.string.str_device_not_connected))
            openDeviceConnectPopup()
        }
    }

    private fun openDeviceConnectPopup() {
        val dialog = Dialog(this, R.style.CustomDialogStyle)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(true)
        dialog.setContentView(R.layout.dialog_device_connection_ask)

        val connectTv = dialog.findViewById<TextView>(R.id.connectTv)
        val buyProductTv = dialog.findViewById<TextView>(R.id.buyProductTv)
        val okTv = dialog.findViewById<TextView>(R.id.okTv)
        val blurView = dialog.findViewById<BlurView>(R.id.blurView)

        connectTv.setOnClickListener {
            dialog.dismiss()
            openDialog()
        }

        okTv.setOnClickListener {
            dialog.dismiss()
        }

        buyProductTv.setOnClickListener {
            dialog.dismiss()
            if (Commons.isHostModeEnable()) {
                Config.openExitHostModeConfirmationDialog(this)
                return@setOnClickListener
            }

            val intent = Intent(
                this,
                TermsConditionsScreen::class.java
            )
            intent.putExtra("url", "https://barsys.com/collections")
            intent.putExtra("terms", "Products")
            startActivity(intent)
        }
        val radius = 20f

        val decorView = window.decorView
        // ViewGroup you want to start blur from. Choose root as close to BlurView in hierarchy as possible.
        val rootView = decorView.findViewById<ViewGroup>(android.R.id.content)

        blurView.setupWith(rootView, RenderScriptBlur(this))
            .setBlurRadius(radius)

        blurView.outlineProvider = ViewOutlineProvider.BACKGROUND
        blurView.clipToOutline = true
        blurView.setBlurRadius(20f)

        dialog.show()
    }

    private fun openDialog() {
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
            dialog.dismiss()
        }

        barsysCoasterLayout.setOnClickListener {
            dialog.dismiss()
            /*val isCoasterOnBoardOpen1 = Config.getPrefBoolean(Constants.isCoasterOnBoardOpen)
            if (!isCoasterOnBoardOpen1) {
                flutterEngine = FlutterEngine(this)
                flutterEngine.navigationChannel.setInitialRoute("device_onboarding_only_coaster")
                callBackFromFlutterCode()

                BarsysApplication.whichDeviceSelect = Constants.IS_BARSYS_COSTER
                Config.setPrefBoolean(Constants.isCoasterOnBoardOpen, true)
                Constants.openFlutterCode("device_onboarding_only_coaster", this)
                return@setOnClickListener
            }*/

            activity = this

            ProgressReceiver.bindListener(this)
            ConnectionReceiver.bindListener(this)

            setOnResume()
            bluetoothClick()
            BarsysApplication.isSearchDialogCancel = false
            BarsysApplication.whichDeviceSelect = Constants.IS_BARSYS_COSTER
            //openDialog2(HashMap())
        }
        barsys360Layout.setOnClickListener {
            dialog.dismiss()
            /*val is360OnBoardOpen1 = Config.getPrefBoolean(Constants.is360OnBoardOpen)
            if (!is360OnBoardOpen1) {
                flutterEngine = FlutterEngine(this)
                flutterEngine.navigationChannel.setInitialRoute("device_onboarding_only_360")
                callBackFromFlutterCode()

                BarsysApplication.whichDeviceSelect = Constants.IS_BARSYS_360
                Config.setPrefBoolean(Constants.is360OnBoardOpen, true)
                Constants.openFlutterCode("device_onboarding_only_360", this)
                return@setOnClickListener
            }*/

            activity = this

            ProgressReceiver.bindListener(this)
            ConnectionReceiver.bindListener(this)

            BarsysApplication.whichDeviceSelect = Constants.IS_BARSYS_360

            setOnResume()
            bluetoothClick()
            BarsysApplication.isSearchDialogCancel = false

            //openDialog2(HashMap())
        }

        dialog.show()
    }

    override fun onResume() {
        super.onResume()
        getUserFavourite(this, Constants.GetUserFavoritesApiCall)
    }

    fun openDialog2(hashMap2: HashMap<String, BLEdevice>) {
        if (searchableDeviceDialog == null || !searchableDeviceDialog!!.isShowing) {
            //searchableDeviceDialog!!.dismiss()
            searchableDeviceDialog = Dialog(this, R.style.CustomDialogStyle)
            searchableDeviceDialog!!.requestWindowFeature(Window.FEATURE_NO_TITLE)
            searchableDeviceDialog!!.setCancelable(false)
            searchableDeviceDialog!!.setContentView(R.layout.dialog_device_listing)
            searchableDeviceDialog!!.show()
        }
        val closeImageView = searchableDeviceDialog!!.findViewById<ImageView>(R.id.closeImageView)
        val backImageView = searchableDeviceDialog!!.findViewById<ImageView>(R.id.backImageView)
        val deviceDemoImg = searchableDeviceDialog!!.findViewById<ImageView>(R.id.deviceDemoImg)
        val recyclerView = searchableDeviceDialog!!.findViewById<RecyclerView>(R.id.recyclerView)
        val lookingDeviceTv = searchableDeviceDialog!!.findViewById<TextView>(R.id.lookingDeviceTv)
        val deviceTypeName = searchableDeviceDialog!!.findViewById<TextView>(R.id.deviceTypeName)
        val blurView = searchableDeviceDialog!!.findViewById<BlurView>(R.id.blurView)
        val radius = 20f

        val decorView = window.decorView
        val rootView = decorView.findViewById<ViewGroup>(android.R.id.content)

        blurView.setupWith(rootView, RenderScriptBlur(this))
            .setBlurRadius(radius)

        blurView.outlineProvider = ViewOutlineProvider.BACKGROUND
        blurView.clipToOutline = true
        blurView.setBlurRadius(20f)

        if (BarsysApplication.whichDeviceSelect == Constants.IS_BARSYS_360) {
            deviceTypeName.text = "Barsys 360"
            deviceDemoImg.setImageDrawable(resources.getDrawable(R.drawable.barsys_360_device_img))
        }

        if (hashMap2.isEmpty()) {
            lookingDeviceTv.visibility = View.VISIBLE
            recyclerView.visibility = View.GONE
            backImageView.visibility = View.VISIBLE
        } else {
            lookingDeviceTv.visibility = View.GONE
            recyclerView.visibility = View.VISIBLE
            backImageView.visibility = View.VISIBLE

            val list: java.util.ArrayList<BLEdevice> = java.util.ArrayList<BLEdevice>()
            for (key in hashMap2.keys) {
                list.add(hashMap2[key]!!)
            }
            val adapter =
                AvailableMachineAdapter(list, BluetoothService.mBindedService, activity, null)
            adapter.dialog = searchableDeviceDialog
            recyclerView.layoutManager = LinearLayoutManager(this)
            recyclerView.adapter = adapter

            if (countDownTimer == null) {
                startCountdown()
            }
        }

        searchableDeviceDialog!!.setOnDismissListener {
            if (countDownTimer != null) {
                countDownTimer!!.cancel()
                countDownTimer = null
                BarsysApplication.isSearchDialogCancel = true
            }
        }
        backImageView.setOnClickListener {
            BarsysApplication.isSearchDialogCancel = true
            if (countDownTimer != null) {
                countDownTimer!!.cancel()
                countDownTimer = null
            }
            searchableDeviceDialog!!.dismiss()
            openDialog()
        }

        closeImageView.setOnClickListener {
            BarsysApplication.isSearchDialogCancel = true
            if (countDownTimer != null) {
                countDownTimer!!.cancel()
            }
            searchableDeviceDialog!!.dismiss()
        }
    }

    private fun startCountdown() {
        if (countDownTimer != null) {
            countDownTimer!!.cancel()
        }
        countDownTimer = object : CountDownTimer(60000, 5000) {

            override fun onTick(millisUntilFinished: Long) {
                if (BluetoothService.mBindedService != null && BluetoothService.mBindedService!!.btConnect) {
                    countDownTimer!!.cancel()
                } else {
                    if (BluetoothService.mBindedService != null) {
                        if (!BarsysApplication.isSearchWorking) {
                            Log.e("bluetoothCheck", "onTick: ")
                            val bluetoothAdapter = BluetoothAdapter.getDefaultAdapter()
                            BluetoothService.mBindedService!!.scanLeDeviceNew(
                                true,
                                bluetoothAdapter,
                                activity,
                                100
                            )
                        }
                    }
                }
            }

            override fun onFinish() {
                if (BluetoothService.mBindedService != null && BluetoothService.mBindedService!!.btConnect) {
                    countDownTimer!!.cancel()
                    countDownTimer = null
                } else {
                    startCountdown()
                }
            }
        }.start()
    }

    /*private fun callBackFromFlutterCode() {
        flutterEngine.dartExecutor.executeDartEntrypoint(
            DartExecutor.DartEntrypoint.createDefault()
        )
        FlutterEngineCache.getInstance().put("my_engine_id", flutterEngine)

        channel =
            MethodChannel(
                flutterEngine.dartExecutor.binaryMessenger,
                "com.barsysapp/deviceSetup"
            )
        channel.setMethodCallHandler { call, result ->
            when (call.method) {
                "skipPressed", "finishPressed" -> {
                    completion()
                }

                else -> result.notImplemented()
            }
        }
    }*/

    /*private fun completion() {
        if (BarsysApplication.whichDeviceSelect == Constants.IS_BARSYS_COSTER || BarsysApplication.whichDeviceSelect == Constants.IS_BARSYS_360) {
            activity = this

            ProgressReceiver.bindListener(this)
            ConnectionReceiver.bindListener(this)

            setOnResume()
            bluetoothClick()
            BarsysApplication.isSearchDialogCancel = false
        }

    }*/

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
                val ingredient = AppDatabase.getDatabase(this)?.mixersDao()?.getIngredientsById(id)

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


    override fun onConnectionChanged(state: Boolean) {}

    override fun onProgress(progress: Int, text: String) {}
}