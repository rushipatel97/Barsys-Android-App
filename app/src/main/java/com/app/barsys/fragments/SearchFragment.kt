package com.app.barsys.fragments

import android.app.Dialog
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.os.CountDownTimer
import android.os.Handler
import android.os.Looper
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.activities.AddLiquorAndMixerActivity
import com.app.barsys.activities.HomeActivity
import com.app.barsys.activities.MixDetailsActivity
import com.app.barsys.activities.PouringActivity
import com.app.barsys.adapter.AddLiquorMixerAdapter
import com.app.barsys.adapter.AllMixListAdapter
import com.app.barsys.adapter.RecipeAdapter
import com.app.barsys.application.BarsysApplication
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.database.AppDatabase
import com.app.barsys.database.IngredientsTable
import com.app.barsys.database.MixersTable
import com.app.barsys.database.PlayListsTable
import com.app.barsys.eventmapping.UserNewEventService
import com.app.barsys.models.CuratedIngredientsBaseModel
import com.app.barsys.models.CuratedIngredientsGarnishModel
import com.app.barsys.models.CuratedMixersBaseModel
import com.app.barsys.models.LiquorAndMixerItemModel
import com.app.barsys.models.RecipeModel
import com.app.barsys.models.StationModel
import com.app.barsys.services.BluetoothService
import com.app.barsys.utils.AnalyticsEvent
import com.app.barsys.utils.Config
import com.app.barsys.utils.Constants
import com.app.barsys.utils.MyProgressDialog
import com.app.barsys.utils.PerishableIngredientsAvailableDialog
import com.google.gson.Gson
import com.urbanairship.UAirship
import com.urbanairship.analytics.CustomEvent
import kotlin.concurrent.thread

class SearchFragment : Fragment(), RecipeAdapter.CraftCallBack {

    private lateinit var recyclerView: RecyclerView
    private lateinit var textView1: TextView
    private lateinit var textView2: TextView
    private lateinit var textView3: TextView
    private lateinit var view1: View
    private lateinit var view2: View
    private lateinit var view3: View
    private lateinit var mainBGLayout: View
    private lateinit var searchEditText: EditText
    private lateinit var searchIcon: ImageView
    private lateinit var noDataFoundTv: TextView
    private var which = 1
    private lateinit var readyAdapter: RecipeAdapter
    private var recipes: ArrayList<RecipeModel> = ArrayList()
    private var filterRecipes: ArrayList<RecipeModel> = ArrayList()
    private lateinit var liquorMixerAdapter: AddLiquorMixerAdapter
    private var itemList: ArrayList<LiquorAndMixerItemModel> = ArrayList()
    private var filterItemList: ArrayList<LiquorAndMixerItemModel> = ArrayList()
    private lateinit var mixlistAdapter: AllMixListAdapter
    private var playListCategoryModels: ArrayList<PlayListsTable> = ArrayList()
    private var filterPlayListCategoryModels: ArrayList<PlayListsTable> = ArrayList()
    private var pastVisiblesItems = 0
    private var visibleItemCount = 0
    private var totalItemCount = 0
    private var offset = 0
    private var loading = true
    private var totalItems = 0
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_search, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        init(view)
    }

    private fun init(view: View) {
        UAirship.shared().analytics.trackScreen(this.javaClass.simpleName)

        recyclerView = view.findViewById(R.id.recyclerView)
        textView1 = view.findViewById(R.id.textView1)
        textView2 = view.findViewById(R.id.textView2)
        textView3 = view.findViewById(R.id.textView3)
        view1 = view.findViewById(R.id.view1)
        view2 = view.findViewById(R.id.view2)
        view3 = view.findViewById(R.id.view3)
        mainBGLayout = view.findViewById(R.id.mainBGLayout)
        searchEditText = view.findViewById(R.id.searchEditText)
        searchIcon = view.findViewById(R.id.searchIcon)
        noDataFoundTv = view.findViewById(R.id.noDataFoundTv)
        searchIcon.setOnClickListener {
            if (searchEditText.text.isNotEmpty()) {
                searchEditText.setText("")
                resetData()
            }
        }

        searchEditText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {}
            override fun onTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {
                if (p0.toString().length > 0) {
                    searchIcon.setImageResource(R.drawable.close_img)
                } else {
                    searchIcon.setImageResource(R.drawable.search_icon)
                }
                filterRecipes.clear()
                recipes.clear()
                if (p0.toString().trim().isNotEmpty()) {
                    (requireActivity() as BaseActivity).addSearchEvent(p0.toString().trim())
                }
                resetData()
                Log.e("TAG", "onTextChanged: " + which)
                searchFilter(which, p0.toString(), 0)
            }

            override fun afterTextChanged(p0: Editable?) {}
        })

        textView1.setOnClickListener {
            resetData()
            setViews(1)
        }

        textView2.setOnClickListener {
            resetData()
            setViews(2)
        }

        textView3.setOnClickListener {
            setViews(3)
        }

        textView1.performClick()

        recyclerView.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)
                noDataFoundTv.visibility = View.GONE
                if (BarsysApplication.whichDeviceSelect != Constants.IS_BARSYS_360) {
                    val layoutManager = recyclerView.layoutManager as LinearLayoutManager
                    val lastVisibleItemPosition = layoutManager.findLastVisibleItemPosition()
                    val totalItemCount = layoutManager.itemCount
                    if (lastVisibleItemPosition == totalItemCount - 1) {
                        totalItems = totalItemCount
                        loading = false
                        offset += 50
                    }
                }
                searchFilter(which, searchEditText.text.toString().trim(), offset)
            }
        })

    }

    private fun resetData() {
        totalItems = 0
        offset = 0
        loading = false
        /*playListCategoryModels.clear()
        filterPlayListCategoryModels.clear()*/
    }

    private fun setViews(whichActionType: Int) {
        view1.visibility = View.INVISIBLE
        view2.visibility = View.INVISIBLE
        view3.visibility = View.INVISIBLE

        textView1.setTextColor(resources.getColor(R.color.white))
        textView2.setTextColor(resources.getColor(R.color.white))
        textView3.setTextColor(resources.getColor(R.color.white))
        which = whichActionType

        when (which) {
            1 -> {
                searchEditText.setText("")
                view1.visibility = View.VISIBLE
                /*textView1.setTextColor(resources.getColor(R.color.like_color))*/
                textView1.setBackgroundDrawable(resources.getDrawable(R.drawable.capsule_shape_fill_round_corner))
                textView1.setTextColor(resources.getColor(R.color.black))
                textView2.setBackgroundColor(Color.TRANSPARENT)
                textView2.setTextColor(Color.WHITE)
                recipes.clear()
                filterRecipes.clear()

                recipes = AppDatabase.getDatabase(requireActivity())?.recipeDao()
                    ?.getAllSearchWithIngredient("", 0) as ArrayList<RecipeModel>
                recipes = Config.getRecipes(requireActivity(), recipes) as ArrayList<RecipeModel>
                filterRecipes.addAll(recipes)

                readyAdapter = RecipeAdapter(
                    filterRecipes,
                    requireActivity(),
                    requireActivity() as HomeActivity
                )
                recyclerView.layoutManager = LinearLayoutManager(requireActivity())
                recyclerView.adapter = readyAdapter
                recyclerView.onFlingListener = null

                AnalyticsEvent().setRecipeCountFromVerticalRecyclerView(
                    recyclerView,
                    requireContext(),
                    filterRecipes,
                    recyclerView.layoutManager as LinearLayoutManager
                )
            }

            2 -> {
                filterPlayListCategoryModels.clear()
                playListCategoryModels.clear()
                searchEditText.setText("")
                view2.visibility = View.VISIBLE
                /*textView2.setTextColor(resources.getColor(R.color.like_color))*/
                textView2.setBackgroundDrawable(resources.getDrawable(R.drawable.capsule_shape_fill_round_corner))
                textView2.setTextColor(resources.getColor(R.color.black))
                textView1.setBackgroundColor(Color.TRANSPARENT)
                textView1.setTextColor(Color.WHITE)

                if (BarsysApplication.whichDeviceSelect == Constants.IS_BARSYS_360) {
                    val starterKits =
                        AppDatabase.getDatabase(requireContext())?.playlistDao()?.allStarterKit
                    if (!starterKits.isNullOrEmpty()) {
                        /*val filteredMixlistsFor360 = Config.get360FilteredMixlist(requireContext(), starterKits)*/
                        playListCategoryModels.addAll(starterKits)
                        filterPlayListCategoryModels.addAll(playListCategoryModels)
                    }
                } else {
                    val mixlists = AppDatabase.getDatabase(requireActivity())?.playlistDao()?.all
                    if (!mixlists.isNullOrEmpty()) {
                        playListCategoryModels.addAll(mixlists)
                        filterPlayListCategoryModels.addAll(playListCategoryModels)
                    }
                }

                mixlistAdapter = AllMixListAdapter(filterPlayListCategoryModels, requireContext())
                recyclerView.layoutManager =
                    LinearLayoutManager(context, LinearLayoutManager.VERTICAL, false)
                recyclerView.adapter = mixlistAdapter
                recyclerView.onFlingListener = null

                AnalyticsEvent().setPostCountFromVerticalRecyclerView(
                    recyclerView, requireContext(), null, filterPlayListCategoryModels,
                    recyclerView.layoutManager as LinearLayoutManager
                )
            }

            else -> {
                view3.visibility = View.VISIBLE
                textView3.setTextColor(resources.getColor(R.color.like_color))

                itemList = ArrayList()
                if (AddLiquorAndMixerActivity.isLiquorSelect) {
                    val liquors = AppDatabase.getDatabase(requireActivity())?.ingredientsDao()
                        ?.getAllLimitNoSearch(100)
                    for (lq in liquors!!) {
                        val brandName =
                            AppDatabase.getDatabase(requireActivity())?.ingredientsBrandDao()
                                ?.getBrandName(lq.brand)
                        itemList.add(
                            LiquorAndMixerItemModel(
                                lq.name,
                                brandName,
                                false,
                                "",
                                0.0,
                                lq.id,
                                lq.brand,
                                lq.isCustom
                            )
                        )
                    }
                }

                filterItemList.addAll(itemList)
                liquorMixerAdapter = AddLiquorMixerAdapter(filterItemList, requireActivity(), true)
                val layoutManager =
                    LinearLayoutManager(requireActivity(), LinearLayoutManager.VERTICAL, false)
                recyclerView.layoutManager = layoutManager
                recyclerView.adapter = liquorMixerAdapter
                recyclerView.onFlingListener = null
            }
        }
    }

    override fun onResume() {
        super.onResume()
        setViews(1)
        if (BarsysApplication.whichDeviceSelect == Constants.IS_BARSYS_360) {
            mainBGLayout.setBackgroundDrawable(requireContext().resources.getDrawable(R.drawable.barsys_360_main_bg))
        } else {
            mainBGLayout.setBackgroundDrawable(requireContext().resources.getDrawable(R.drawable.barsys_coaster_main_bg))
        }
    }

    fun searchFilter(which: Int, searchTerm: String, offset: Int) {
        if (which == 1) {
            recipes = if (searchTerm.isEmpty()) {
                AppDatabase.getDatabase(requireActivity())?.recipeDao()
                    ?.getAllSearchWithIngredient("", offset) as ArrayList<RecipeModel>
            } else {
                AppDatabase.getDatabase(requireActivity())?.recipeDao()
                    ?.getAllSearchWithIngredient("%$searchTerm%", offset) as ArrayList<RecipeModel>
            }
            if (searchTerm.trim().length >= 3) {
                airshipRecipeSearch(searchEditText.text.toString())
            }
            filterRecipes.addAll(recipes)
            if (filterRecipes.isEmpty()) {
                noDataFoundTv.visibility = View.VISIBLE
            } else {
                noDataFoundTv.visibility = View.GONE
            }
            if (this::readyAdapter.isInitialized) {
                readyAdapter.notifyDataSetChanged()
            }
        } else if (which == 2) {
            if (searchTerm.trim().length >= 3) {
                airshipMixListSearch(searchEditText.text.toString())
            }
            filterPlayListCategoryModels.clear()
            for (lm in playListCategoryModels) {
                if (lm.name?.contains(searchTerm, true) == true) {
                    filterPlayListCategoryModels.add(lm)
                }
            }
            if (filterPlayListCategoryModels.isEmpty()) {
                noDataFoundTv.visibility = View.VISIBLE
            } else {
                noDataFoundTv.visibility = View.GONE
            }
            if (this::mixlistAdapter.isInitialized) {
                mixlistAdapter.notifyDataSetChanged()
            }

        } else {
            filterItemList.clear()
            for (lm in itemList) {
                if (lm.title?.contains(searchTerm, true) == true) {
                    filterItemList.add(lm)
                }
            }

            if (this::liquorMixerAdapter.isInitialized) {
                liquorMixerAdapter.notifyDataSetChanged()
            }
        }
    }

    fun updateSearchList() {
        if (view1 != null) {
            if (view1.visibility == View.VISIBLE) {
                recipes.clear()
                filterRecipes.clear()
                resetData()
                val searchTerm = searchEditText.text.toString().trim()
                recipes = if (searchTerm.isEmpty()) {
                    AppDatabase.getDatabase(requireActivity())?.recipeDao()
                        ?.getAllSearchWithIngredient("", 0) as ArrayList<RecipeModel>
                } else {
                    AppDatabase.getDatabase(requireActivity())?.recipeDao()
                        ?.getAllSearchWithIngredient("%$searchTerm%", 0) as ArrayList<RecipeModel>
                }
                filterRecipes.addAll(recipes)
                readyAdapter = RecipeAdapter(
                    filterRecipes,
                    requireActivity(),
                    requireActivity() as HomeActivity
                )
                recyclerView.layoutManager = LinearLayoutManager(requireActivity())
                recyclerView.adapter = readyAdapter
                recyclerView.onFlingListener = null
            }
        }
    }

    private fun airshipMixListSearch(mixlistName: String) {
        thread(start = true) {
            //custom event track
            val builder =
                CustomEvent.newBuilder("searched_mixlist_by_user") //"device_connection_seen"
            builder.addProperty("recipeName", mixlistName)
            val customEvent = builder.build()
            customEvent.track()
        }
    }

    private fun airshipRecipeSearch(recipeName: String) {
        thread(start = true) {
            //custom event track
            val builder =
                CustomEvent.newBuilder("searched_recipe_by_user") //"device_connection_seen"
            builder.addProperty("recipeName", recipeName)
            val customEvent = builder.build()
            customEvent.track()
        }
    }


    private fun checkPerishableIngredientsInStationsDialog(): Boolean {
        val stationsList = AppDatabase.getDatabase(requireActivity())?.stationDao()?.all
        if (stationsList!!.isNotEmpty()) {
            var perishableIngredient = false
            for (stationItem in stationsList) {
                val perishable =
                    AppDatabase.getDatabase(requireActivity())?.buParentIngredientDao()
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
                PerishableIngredientsAvailableDialog(requireActivity(), stationsList)
                perishableIngredient = false
                return true
            }
        }
        return false
    }


    var isItemAvailable = false
    var mixerallIds: MutableList<Int> = java.util.ArrayList()
    var parentChildMap = HashMap<Int, Int>()

    /*private lateinit var flutterEngine: FlutterEngine
    private lateinit var channel: MethodChannel*/
    private var myProgressDialog: MyProgressDialog? = null
    private lateinit var recipeModel: RecipeModel
    var searchableDeviceDialog: Dialog? = null
    private var countDownTimer: CountDownTimer? = null
    override fun onCraftClick(recipeId: Int) {

        if (BluetoothService.mBindedService != null && BluetoothService.mBindedService!!.btConnect) {
            if (BarsysApplication.whichDeviceSelect == Constants.IS_BARSYS_360) {

                if (checkPerishableIngredientsInStationsDialog()) {
                    //not-to-do
                } else {
                    val stationModelList =
                        AppDatabase.getDatabase(requireActivity())!!.stationDao().all
                    var isIngredientsQtyAvailable = false
                    var isMixerQtyAvailable = false
                    var isCheckParentChild = false
                    isItemAvailable = false
                    val allIds: MutableList<Int> = java.util.ArrayList()
                    mixerallIds.clear()
                    mixerallIds = java.util.ArrayList()
                    parentChildMap.clear()

                    val curatedRecipe =
                        AppDatabase.getDatabase(requireActivity())?.recipeDao()?.getFromId(recipeId)
                    val userCuratedRecipe =
                        AppDatabase.getDatabase(requireActivity())?.userRecipeDao()
                            ?.getById(recipeId)
                    if (curatedRecipe != null) {
                        recipeModel = curatedRecipe
                        recipeModel.curatedIngredientsGarnishModels =
                            (AppDatabase.getDatabase(requireActivity())
                                ?.curatedIngredientsGarnishDao()
                                ?.getAllRequired(recipeModel.id) as ArrayList<CuratedIngredientsGarnishModel>?)!!

                        recipeModel = Config.getRecipe(requireActivity(), recipeModel)
                    } else if (userCuratedRecipe != null) {
                        val customRecipeModel = RecipeModel()
                        customRecipeModel.id = userCuratedRecipe.id
                        customRecipeModel.name = userCuratedRecipe.name
                        customRecipeModel.image = userCuratedRecipe.image
                        customRecipeModel.description = userCuratedRecipe.description
                        customRecipeModel.fkIngredientGlass = userCuratedRecipe.fkIngrediendGlass
                        customRecipeModel.mixTechnique = userCuratedRecipe.mixTechnique
                        customRecipeModel.likedByYou = userCuratedRecipe.likedByYou
                        val userCuratedBase = AppDatabase.getDatabase(requireActivity())
                            ?.userCuratedIngredientsBaseDao()?.getAll(userCuratedRecipe.id)!!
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
                            AppDatabase.getDatabase(requireActivity())?.userCuratedMixerBaseDao()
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

                        val userCuratedGarnish = AppDatabase.getDatabase(requireActivity())
                            ?.userCuratedIngredientsGarnishDao()?.getAllById(userCuratedRecipe.id)!!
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
                            myProgressDialog = MyProgressDialog.show(requireContext(), "", "")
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
                                                requireContext(),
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
                                                (context as HomeActivity).showToast(
                                                    resources.getString(
                                                        R.string.str_ingredients_not_available_into_station
                                                    )
                                                )
                                            } else {
                                                (context as HomeActivity).showToast(
                                                    resources.getString(
                                                        R.string.str_ingredients_quantity_not_much_available_into_station
                                                    )
                                                )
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
                        UserNewEventService.craftBeginAnalyticsEvent(context = requireActivity(), recipe = recipeModel, legacyId = "Nil")

                        if (!isCheckParentChild) {
                            Log.d("TAG", "onLogicCompleted: hello - 2")
                            if (isItemAvailable && isMixerQtyAvailable && isIngredientsQtyAvailable) {
                                val intent = Intent(requireContext(), PouringActivity::class.java)
                                intent.putExtra("recipeId", recipeModel.id)
                                startActivityForResult(intent, Constants.MoreOptionRequestCode)
                            } else {
                                Log.d("TAG", "onLogicCompleted: hello - 2 - err")
                                if (!isItemAvailable) {
                                    (context as HomeActivity).showToast(resources.getString(R.string.str_ingredients_not_available_into_station))
                                } else {
                                    (context as HomeActivity).showToast(resources.getString(R.string.str_ingredients_quantity_not_much_available_into_station))
                                }

                            }
                        }
                    } else {
                        (context as HomeActivity).showToast(resources.getString(R.string.str_please_add_ingredients_into_station))
                    }
                }
            } else {
                UserNewEventService.craftBeginAnalyticsEvent(context = requireActivity(), recipe = recipeModel, legacyId = "Nil")
                val intent = Intent(requireContext(), PouringActivity::class.java)
                //  intent.putExtra("recipeId", recipeModel.id)
                intent.putExtra("recipeId", recipeId)
                startActivityForResult(intent, Constants.MoreOptionRequestCode)
            }

        } else {
            //showToast(resources.getString(R.string.str_device_not_connected))
            (context as HomeActivity).openDeviceConnectPopup()
        }
    }

    private fun setLogic(
        callback: MixDetailsActivity.LogicCallback,
        allIds: MutableList<Int>,
        stationModelList: List<StationModel>
    ) {
        Handler(Looper.getMainLooper()).postDelayed({
            val parentChain: List<IngredientsTable> =
                Constants.getParentChain(requireContext(), allIds)
            /* val childChain: List<IngredientsTable> =
                 Constants.getChildChain(this, allIds)*/
            if (parentChain.isNotEmpty()) {
                for (id in allIds) {
                    val ingredient =
                        AppDatabase.getDatabase(requireContext())?.ingredientsDao()
                            ?.getIngredientById(id)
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
            Constants.getParentMixerChain(requireContext(), mixerallIds)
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
                var ingredient =
                    AppDatabase.getDatabase(requireContext())?.mixersDao()?.getIngredientsById(id)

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
}