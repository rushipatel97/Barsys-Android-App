package com.app.barsys.fragments

import android.app.Dialog
import android.content.Context
import android.content.Intent
import android.content.res.ColorStateList
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.Gravity
import android.view.KeyEvent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RelativeLayout
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.activities.AllMixListActivity
import com.app.barsys.activities.HomeActivity
import com.app.barsys.activities.MyFavoritesActivity
import com.app.barsys.adapter.ReadyToPourAdapter
import com.app.barsys.adapter.ReadyToPourCustomRecipesAdapter
import com.app.barsys.application.BarsysApplication
import com.app.barsys.database.AppDatabase
import com.app.barsys.database.IngredientsTable
import com.app.barsys.database.MixersTable
import com.app.barsys.database.UserInventoryBaseModel
import com.app.barsys.database.UserInventoryMixerModel
import com.app.barsys.fragments.CraftParentCoasterFragment.Companion.isCraftScreenVisible
import com.app.barsys.models.CuratedIngredientsGarnishModel
import com.app.barsys.models.RecipeModel
import com.app.barsys.models.UserRecipeModel
import com.app.barsys.services.BluetoothService.Companion.mBindedService
import com.app.barsys.utils.AnalyticsEvent
import com.app.barsys.utils.Commons
import com.app.barsys.utils.Config
import com.app.barsys.utils.Constants
import com.app.barsys.utils.Constants.isCustomRecipeAdded
import com.app.barsys.utils.EditTextBackEvent
import com.app.barsys.utils.MyProgressDialog
import com.google.gson.Gson
import com.urbanairship.UAirship
import com.urbanairship.UAirship.getApplicationContext
import com.urbanairship.analytics.CustomEvent
import kotlin.concurrent.thread


class CraftFragment : Fragment() {

    private var isLike = false
    private lateinit var likeImg: ImageView
    private lateinit var userImg: ImageView
    private lateinit var searchIcon: ImageView
    private lateinit var lockIv: ImageView
    private lateinit var readyToPourInfoIv: ImageView
    private lateinit var barsysImg: ImageView
    private lateinit var mainLayout: RelativeLayout
    private lateinit var lockLayout: RelativeLayout
    private lateinit var readyToPourRv: RecyclerView
    private lateinit var readyToPourCustomRv: RecyclerView
    private lateinit var placeHolderLayout: LinearLayout
    private lateinit var placeHolderCoasterLayout: LinearLayout
    private lateinit var placeHolderTextView: TextView
    private lateinit var placeHolderTextView3: TextView
    private lateinit var searchLayout: RelativeLayout
    private lateinit var starterKitTv: TextView
    private lateinit var searchEditText: EditText
    private var agedBlendedIntegers = java.util.ArrayList<Int>()
    private var cranberryIntegers = java.util.ArrayList<Int>()
    private var grapeFruitIntegers = java.util.ArrayList<Int>()
    private var lemonadeIntegers = java.util.ArrayList<Int>()
    private var limeIntegers = java.util.ArrayList<Int>()
    private var orangeIntegers = java.util.ArrayList<Int>()
    private var finalIntergersForResume: List<Int> = java.util.ArrayList()
    private var finalCustomIntergersForResume: List<Int> = java.util.ArrayList()
    private var whichStyle = 0
    private var tempBaseIds: ArrayList<UserInventoryBaseModel>? = arrayListOf()
    private var tempMixerIds: ArrayList<UserInventoryMixerModel>? = arrayListOf()
    private var myProgressDialog: MyProgressDialog? = null

    private lateinit var bluetoothImg: ImageView
    var recipeModels: ArrayList<RecipeModel> = ArrayList()
    var userRecipesModel: ArrayList<UserRecipeModel> = ArrayList()

    interface LogicCallback {
        fun onLogicCompleted()
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_craft, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        init(view)
    }

    private fun init(view: View) {
        UAirship.shared().analytics.trackScreen(this.javaClass.simpleName)

        likeImg = view.findViewById(R.id.likeImg)
        userImg = view.findViewById(R.id.userImg)
        searchIcon = view.findViewById(R.id.searchIcon)
        lockIv = view.findViewById(R.id.lockIv)
        barsysImg = view.findViewById(R.id.barsys_img)
        searchEditText = view.findViewById(R.id.searchEditText)
        starterKitTv = view.findViewById(R.id.starterKitTv)
        readyToPourRv = view.findViewById(R.id.readyToPourRv)
        readyToPourCustomRv = view.findViewById(R.id.readyToPourCustomRv)
        placeHolderLayout = view.findViewById(R.id.placeHolderLayout)
        placeHolderCoasterLayout = view.findViewById(R.id.placeHolderCoasterLayout)
        placeHolderTextView = view.findViewById(R.id.placeHolderTextView)
        mainLayout = view.findViewById(R.id.mainLayout)
        bluetoothImg = view.findViewById(R.id.bluetoothImg)
        lockLayout = view.findViewById(R.id.lockLayout)
        placeHolderTextView3 = view.findViewById(R.id.placeHolderTextView3)
        readyToPourInfoIv = view.findViewById(R.id.readyToPourInfoIv)
        searchLayout = view.findViewById(R.id.searchLayout)
        likeImg.setOnClickListener {
            if (Commons.isHostModeEnable()) {
                Config.openExitHostModeConfirmationDialog(requireContext())
                return@setOnClickListener
            }

            val intent = Intent(requireActivity(), MyFavoritesActivity::class.java)
            requireActivity().startActivityForResult(intent, Constants.MoreOptionRequestCode)
        }
        userImg.setOnClickListener {
            if (Commons.isHostModeEnable()) {
                Config.openExitHostModeConfirmationDialog(requireContext())
                return@setOnClickListener
            }

            if (activity is HomeActivity) {
                (activity as HomeActivity).callDrawerMethod()
            }
        }
        bluetoothImg.setOnClickListener {
            if (activity is HomeActivity) {
                (activity as HomeActivity).clickOnBluetooth()
            }
        }
        lockLayout.setOnClickListener {
            if (Commons.isHostModeEnable()) {
                Config.openExitHostModeConfirmationDialog(requireContext())
            } else {
                openPassCodeDialog()
            }

        }
        barsysImg.setOnClickListener {
            if (Commons.isHostModeEnable()) {
                Config.openExitHostModeConfirmationDialog(requireContext())
            }
        }
        starterKitTv.setOnClickListener {
            val intent = Intent(context, AllMixListActivity::class.java)
            intent.putExtra(Constants.isFromStarterKit, true)
            requireActivity().startActivityForResult(intent, Constants.MoreOptionRequestCode)
        }
        readyToPourInfoIv.setOnClickListener {
            Config.showCustomDialogForScreenInfo(readyToPourInfoIv, requireContext(), 0)
        }
        searchEditText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {

            }

            override fun onTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {
                if (p0.toString().length > 0) {
                    searchIcon.setImageResource(R.drawable.close_img)
                } else {
                    searchIcon.setImageResource(R.drawable.search_icon)
                }
                Log.e("TAG", "onTextChanged: ")
                if (p0.toString().trim().length >= 3) {
                    airshipRecipeSearch(searchEditText.text.toString())
                }
                setData(p0.toString())
            }

            override fun afterTextChanged(p0: Editable?) {
            }

        })
        searchIcon.setOnClickListener {
            if (searchEditText.text.isNotEmpty()) {
                searchEditText.setText("")
            }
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

    private fun setData(search: String) {
        if (search.trim().isNotEmpty()) {
            if (recipeModels.isNotEmpty() || userRecipesModel.isNotEmpty()) {
                if (recipeModels.isNotEmpty()) {
                    val filteredRecipeModels = recipeModels.filter { recipe ->
                        recipe.name.lowercase().contains(search.lowercase().trim())
                    }
                    if (filteredRecipeModels.isNotEmpty()) {
                        placeHolderCoasterLayout.visibility = View.GONE
                        placeHolderLayout.visibility = View.GONE
                        readyToPourRv.visibility = View.VISIBLE
                        val stationReadyAdapter =
                            ReadyToPourAdapter(
                                filteredRecipeModels,
                                requireActivity(),
                                requireActivity() as HomeActivity
                            ).also {
                                it.craftScreenRedirection = "CraftFragment"
                            }
                        readyToPourRv.setLayoutManager(LinearLayoutManager(activity))
                        readyToPourRv.setAdapter(stationReadyAdapter)

                        AnalyticsEvent().setRecipeCountFromVerticalRecyclerView(
                            readyToPourRv,
                            requireContext(),
                            filteredRecipeModels,
                            readyToPourRv.layoutManager as LinearLayoutManager
                        )
                    } else {
                        readyToPourRv.visibility = View.GONE
                    }
                }
                if (userRecipesModel.isNotEmpty()) {
                    val filteredUserRecipesModels = userRecipesModel.filter { userRecipe ->
                        userRecipe.name.lowercase().contains(search.lowercase().trim())
                    }
                    if (!filteredUserRecipesModels.isNullOrEmpty()) {
                        placeHolderCoasterLayout.visibility = View.GONE
                        placeHolderLayout.visibility = View.GONE
                        readyToPourCustomRv.visibility = View.VISIBLE

                        val stationReadyAdapter =
                            ReadyToPourCustomRecipesAdapter(
                                filteredUserRecipesModels,
                                requireActivity(),
                                requireActivity() as HomeActivity
                            ).also {
                                it.craftScreenRedirection = "CraftFragment"
                            }
                        readyToPourCustomRv.setLayoutManager(LinearLayoutManager(activity))
                        readyToPourCustomRv.setAdapter(stationReadyAdapter)

                        AnalyticsEvent().setCustomRecipeCountFromVerticalRecyclerView(
                            readyToPourCustomRv,
                            requireContext(),
                            filteredUserRecipesModels,
                            readyToPourCustomRv.layoutManager as LinearLayoutManager
                        )

                    } else {
                        readyToPourCustomRv.visibility = View.GONE
                    }
                }

                if (readyToPourRv.visibility == View.GONE && readyToPourCustomRv.visibility == View.GONE) {
                    placeHolderTextView3.visibility = View.VISIBLE
                } else {
                    placeHolderTextView3.visibility = View.GONE
                }
            }
        } else {
            Log.e("TAG", "setData: 1=" + Gson().toJson(recipeModels))
            Log.e("TAG", "setData: 2=" + Gson().toJson(userRecipesModel))

            if (recipeModels.isNotEmpty()) {
                placeHolderCoasterLayout.visibility = View.GONE
                placeHolderLayout.visibility = View.GONE
                readyToPourRv.visibility = View.VISIBLE
                val stationReadyAdapter = ReadyToPourAdapter(
                    recipeModels,
                    requireActivity(),
                    requireActivity() as HomeActivity
                ).also {
                    it.craftScreenRedirection = "CraftFragment"
                }
                readyToPourRv.setLayoutManager(LinearLayoutManager(activity))
                readyToPourRv.setAdapter(stationReadyAdapter)

                AnalyticsEvent().setRecipeCountFromVerticalRecyclerView(
                    readyToPourRv,
                    requireContext(),
                    recipeModels,
                    readyToPourRv.layoutManager as LinearLayoutManager
                )
            }

            if (userRecipesModel.isNotEmpty()) {
                val userRecipeTempModel =
                    Config.getUserRecipes(requireContext(), userRecipesModel)

                if (!userRecipeTempModel.isNullOrEmpty()) {
                    placeHolderCoasterLayout.visibility = View.GONE
                    placeHolderLayout.visibility = View.GONE
                    readyToPourCustomRv.visibility = View.VISIBLE

                    val stationReadyAdapter =
                        ReadyToPourCustomRecipesAdapter(
                            userRecipeTempModel,
                            requireActivity(),
                            requireActivity() as HomeActivity
                        ).also {
                            it.craftScreenRedirection = "CraftFragment"
                        }
                    readyToPourCustomRv.setLayoutManager(LinearLayoutManager(activity))
                    readyToPourCustomRv.setAdapter(stationReadyAdapter)

                    AnalyticsEvent().setCustomRecipeCountFromVerticalRecyclerView(
                        readyToPourCustomRv,
                        requireContext(),
                        userRecipeTempModel,
                        readyToPourCustomRv.layoutManager as LinearLayoutManager
                    )

                }
            }
            placeHolderTextView3.visibility = View.GONE
        }

    }

    private fun showCustomAlert() {
        val context = getApplicationContext()
        val inflater = layoutInflater
        val toastView: View = inflater.inflate(R.layout.show_toast, null)
        val toast = Toast(context)
        toast.view = toastView

        toast.setGravity(
            Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL,
            0, 150
        )
        toast.duration = Toast.LENGTH_LONG
        toast.show()
    }

    private fun getIdsForStyles(
        integers: java.util.ArrayList<Int>?,
        baseId: Int,
        context: Context?
    ) {
        val id: List<Int> =
            AppDatabase.getDatabase(requireActivity())?.interCuratedBaseDao()?.getAll(baseId)!!
        agedBlendedIntegers.addAll(id)
        val id2: MutableList<Int> = java.util.ArrayList()
        val id3: MutableList<Int> = java.util.ArrayList()
        for (i in id.indices) {
            id2.addAll(
                AppDatabase.getDatabase(requireActivity())?.interCuratedBaseDao()?.getAll(id[i])!!
            )
        }
        agedBlendedIntegers.addAll(id2)
        for (i in id2.indices) {
            id3.addAll(
                AppDatabase.getDatabase(requireActivity())?.interCuratedBaseDao()?.getAll(id2[i])!!
            )
        }
        agedBlendedIntegers.addAll(id3)
    }

    private fun addMixers(text: String) {
        val finalIntegers: List<Int> =
            AppDatabase.getDatabase(requireActivity())?.mixersDao()?.getMixersIds("%$text")!!
        if (text.equals("Cranberry Juice", ignoreCase = true)) {
            cranberryIntegers.addAll(finalIntegers)
        } else if (text.equals("Grapefruit Juice", ignoreCase = true)) {
            grapeFruitIntegers.addAll(finalIntegers)
        } else if (text.equals("Lemonade", ignoreCase = true)) {
            lemonadeIntegers.addAll(finalIntegers)
        } else if (text.equals("Lime Juice", ignoreCase = true)) {
            limeIntegers.addAll(finalIntegers)
        } else if (text.equals("Orange Juice", ignoreCase = true)) {
            orangeIntegers.addAll(finalIntegers)
        } else if (text.equals("Sugar Syrup", ignoreCase = true)) {
            orangeIntegers.addAll(finalIntegers)
        }
    }

    fun setBluetoothIcon() {
        if (mBindedService != null && mBindedService!!.btConnect) {
            bluetoothImg.setImageDrawable(requireContext().resources.getDrawable(R.drawable.bluetooth_enable))
        } else {
            bluetoothImg.setImageDrawable(requireContext().resources.getDrawable(R.drawable.bluetooth_disable))
        }
    }

    private fun setLogic(callback: LogicCallback) {
        Handler(Looper.getMainLooper()).postDelayed({
            whichStyle = 0
            agedBlendedIntegers = java.util.ArrayList<Int>()
            cranberryIntegers = java.util.ArrayList<Int>()
            grapeFruitIntegers = java.util.ArrayList<Int>()
            lemonadeIntegers = java.util.ArrayList<Int>()
            limeIntegers = java.util.ArrayList<Int>()
            orangeIntegers = java.util.ArrayList<Int>()
            var baseIds: ArrayList<UserInventoryBaseModel>? = null
            var mixerIds: ArrayList<UserInventoryMixerModel>? = null
            Log.e("TAG", "setLogic: 1")
            if (BarsysApplication.whichDeviceSelect == Constants.IS_BARSYS_360) {
                Log.e("TAG", "setLogic: 2")
                val stationModelList =
                    AppDatabase.getDatabase(requireContext())!!.stationDao().all
                if (mixerIds.isNullOrEmpty()) {
                    mixerIds = ArrayList()
                }
                if (baseIds.isNullOrEmpty()) {
                    baseIds = ArrayList()
                }
                for (itemModel in stationModelList) {
                    if (itemModel.type.equals("1")) {
                        val userInventoryMixerModel = UserInventoryMixerModel(itemModel.ingredient)
                        mixerIds.add(userInventoryMixerModel)
                    } else {
                        val userInventoryBaseModel = UserInventoryBaseModel(itemModel.ingredient)
                        baseIds.add(userInventoryBaseModel)
                    }
                }

            } else {
                Log.e("TAG", "setLogic: 3")
                baseIds =
                    (AppDatabase.getDatabase(requireActivity())
                        ?.userInventoryBaseDao()?.allCurated as ArrayList<UserInventoryBaseModel>?)!!
                mixerIds = (AppDatabase.getDatabase(requireActivity())
                    ?.userInventoryMixerDao()?.allCurated as ArrayList<UserInventoryMixerModel>?)!!
            }

            if (areIngredientIdsMatching(
                    baseIds,
                    tempBaseIds!!
                ) && areMixerIdsMatching(
                    mixerIds,
                    tempMixerIds!!
                )
            ) {
                Log.e("TAG", "setLogic: 4")
                Log.e("checkMatchData", "match: ")
                if (baseIds.isEmpty() && mixerIds.isEmpty()) {
                    if (mBindedService != null && mBindedService!!.btConnect) {
                        if (BarsysApplication.whichDeviceSelect == Constants.IS_BARSYS_COSTER) {
                            placeHolderLayout.visibility = View.GONE
                            placeHolderCoasterLayout.visibility = View.VISIBLE
                        } else {
                            placeHolderCoasterLayout.visibility = View.GONE
                            placeHolderLayout.visibility = View.VISIBLE
                        }
                    } else {
                        placeHolderCoasterLayout.visibility = View.GONE
                        placeHolderLayout.visibility = View.VISIBLE
                    }
                    readyToPourRv.visibility = View.GONE
                    readyToPourCustomRv.visibility = View.GONE
                    isCustomRecipeAdded = false

                    if (readyToPourRv.adapter != null) {
                        callback.onLogicCompleted()
                        return@postDelayed
                    }
                    if (readyToPourCustomRv.adapter != null) {
                        callback.onLogicCompleted()
                        return@postDelayed
                    }
                }
                if (isCustomRecipeAdded) {
                    isCustomRecipeAdded = false
                } else {
                    if (readyToPourRv.adapter != null) {
                        callback.onLogicCompleted()
                        return@postDelayed
                    }
                    if (readyToPourCustomRv.adapter != null) {
                        callback.onLogicCompleted()
                        return@postDelayed
                    }
                }

            } else {
                Log.e("TAG", "setLogic: 5")
                Log.e("checkMatchData", "not match: ")
                tempBaseIds!!.clear()
                tempMixerIds!!.clear()

                tempBaseIds!!.addAll(baseIds)
                tempMixerIds!!.addAll(mixerIds)

            }
            isCustomRecipeAdded = false

            val allIds: MutableList<Int> = java.util.ArrayList()
            val mixerallIds: MutableList<Int> =
                java.util.ArrayList()

            for (i in baseIds.indices) {
                val integers = java.util.ArrayList<Int>()
                var name: String?
                name = AppDatabase.getDatabase(requireActivity())?.ingredientsDao()
                    ?.getName(baseIds[i].fkIngredientBase)
                if (name == null) {
                    name = ""
                }
                allIds.add(baseIds[i].fkIngredientBase)
            }
            /* val parentChain: List<IngredientsTable> =
                 Constants.getParentChain(requireContext(), allIds)*/
            val childChain: List<IngredientsTable> =
                Constants.getChildChain(requireContext(), allIds)

            // parentChain?.let { allIds.addAll(it.map { item -> item.id }) }
            childChain.let { allIds.addAll(it.map { item -> item.id }) }

            for (i in mixerIds.indices) {
                mixerallIds.add(mixerIds[i].fkIngredientMixer)
            }

            /* val parentChainMixer: List<MixersTable> =
                 Constants.getParentMixerChain(requireContext(), mixerallIds)*/
            val childChainMixer: List<MixersTable> =
                Constants.getChildChainMixer(requireContext(), mixerallIds)

            // parentChainMixer?.let { mixerallIds.addAll(it.map { item -> item.id }) }
            childChainMixer.let { mixerallIds.addAll(it.map { item -> item.id }) }

            val hashSet = HashSet(allIds)
            allIds.clear()
            allIds.addAll(hashSet)
            val hashSet2 = HashSet(mixerallIds)
            mixerallIds.clear()
            mixerallIds.addAll(hashSet2)
            val chunkSize = 100 // Define your chunk size here
            val recipeIds1: MutableList<Int> = mutableListOf()

            val chunks = allIds.chunked(chunkSize)

            for (chunk in chunks) {
                val recipeIdsChunk =
                    AppDatabase.getDatabase(requireActivity())?.curatedIngredientsBaseDao()
                        ?.getRecipesids(chunk)?.toMutableList() ?: mutableListOf()
                recipeIds1.addAll(recipeIdsChunk)
            }

            val recipeIds2: List<Int> =
                AppDatabase.getDatabase(requireActivity())?.curatedIngredientsMixerDao()
                    ?.getRecipesids(mixerallIds)!!
            recipeIds1.addAll(recipeIds2)
            val hashSet3 = HashSet(recipeIds1)
            recipeIds1.clear()
            recipeIds1.addAll(hashSet3)
            val integers: MutableList<Int> = java.util.ArrayList()
            Log.e("TAG", "setLogic: 7")
            for (i in recipeIds1.indices) {
                val curatedIngredientsBaseModels: List<Int> =
                    AppDatabase.getDatabase(requireActivity())?.curatedIngredientsBaseDao()
                        ?.getAllids(recipeIds1[i])!!
                val curatedIngredientsBaseModels1: List<Int> =
                    AppDatabase.getDatabase(requireActivity())?.curatedIngredientsMixerDao()
                        ?.getAllids(recipeIds1[i])!!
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
            this.finalIntergersForResume = integers
            this.finalCustomIntergersForResume = ArrayList()
            checkCustomRecipes(allIds, mixerallIds)
            callback.onLogicCompleted()
            getRecipes()
            Log.e("TAG", "setLogic: 8")
        }, 10)
    }

    private fun checkCustomRecipes(allIds: MutableList<Int>, mixerallIds: MutableList<Int>) {
        val chunkSize = 100
        val recipeIds1: MutableList<Int> = mutableListOf()

        val chunks = allIds.chunked(chunkSize)

        for (chunk in chunks) {
            val recipeIdsChunk =
                AppDatabase.getDatabase(requireActivity())?.userCuratedIngredientsBaseDao()
                    ?.getRecipesids(chunk)?.toMutableList() ?: mutableListOf()
            recipeIds1.addAll(recipeIdsChunk)
        }

        val recipeIds2: List<Int> =
            AppDatabase.getDatabase(requireActivity())?.userCuratedMixerBaseDao()
                ?.getRecipesids(mixerallIds)!!
        recipeIds1.addAll(recipeIds2)
        val hashSet3 = HashSet(recipeIds1)
        recipeIds1.clear()
        recipeIds1.addAll(hashSet3)
        val integers: MutableList<Int> = java.util.ArrayList()
        for (i in recipeIds1.indices) {
            val curatedIngredientsBaseModels: List<Int> =
                AppDatabase.getDatabase(requireActivity())?.userCuratedIngredientsBaseDao()
                    ?.getAllIds(recipeIds1[i])!!
            val curatedIngredientsBaseModels1: List<Int> =
                AppDatabase.getDatabase(requireActivity())?.userCuratedMixerBaseDao()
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
        this.finalCustomIntergersForResume = integers
    }

    override fun onPause() {
        super.onPause()
        searchEditText.setText("")
    }

    override fun onResume() {
        super.onResume()
        if (isCraftScreenVisible || isCustomRecipeAdded) {
            myProgressDialog = MyProgressDialog.show(requireContext(), "", "")
            setLogic(object : LogicCallback {
                override fun onLogicCompleted() {
                    // UI thread par ProgressDialog ko dismiss karna
                    Handler(Looper.getMainLooper()).post {
                        try {
                            if (myProgressDialog != null && myProgressDialog!!.isShowing && !requireActivity().isDestroyed) {
                                myProgressDialog?.dismiss()
                            }
                        } catch (e: IllegalArgumentException) {
                            // Dialog not attached to window, safely ignore or log it
                            println("CraftScreen IllegalArgumentException ${e.message}")
                            e.printStackTrace()
                        } catch (e: Exception) {
                            // Any other unexpected exception
                            println("CraftScreen Exception ${e.message}")
                            e.printStackTrace()
                        }
                    }
                }
            })
            isCraftScreenVisible = false
            /*  val isCraftScreenOpenFirstTime =
                  Config.getPrefBooleanDefTrue("isCraftScreenOpenFirstTime")
              if (isCraftScreenOpenFirstTime) {
                  Config.setPrefBoolean("isCraftScreenOpenFirstTime", false)
                  openOnBoardingDialogsForCraft()
              }*/
        } else {
            getRecipes()
        }

        /*if (BarsysApplication.whichDeviceSelect == Constants.IS_BARSYS_360) {
            mainLayout.setBackgroundDrawable(requireContext().resources.getDrawable(R.drawable.barsys_360_main_bg))
        } else {
            mainLayout.setBackgroundDrawable(requireContext().resources.getDrawable(R.drawable.barsys_coaster_main_bg))
        }*/
        setBluetoothIcon()
        checkLockIcon()

        //updateLikeOfRecipe()
    }

    private fun openOnBoardingDialogsForCraft() {
        val dialog = Dialog(requireContext(), R.style.CustomDialogStyle)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(false)
        dialog.setContentView(R.layout.dialog_craft_onboard_one)

        val letsGoTv = dialog.findViewById<TextView>(R.id.letsGoTv)
        val cancelTv = dialog.findViewById<TextView>(R.id.cancelTv)
        val titleTv = dialog.findViewById<TextView>(R.id.titleTv)
        val subTitleTv = dialog.findViewById<TextView>(R.id.subTitleTv)
        var isFirstTimeTapOnLetsGoButton = false

        cancelTv.setOnClickListener {
            dialog.dismiss()
        }
        letsGoTv.setOnClickListener {
            if (!isFirstTimeTapOnLetsGoButton) {
                isFirstTimeTapOnLetsGoButton = true
                cancelTv.visibility = View.GONE
                titleTv.text = "Set Up Your PIN Code"
                letsGoTv.text = "Create My PIN"
                subTitleTv.text =
                    "To use Locked Craft Screen, you’ll need to create a 4-digit PIN code.\n" +
                            "\n" +
                            "Your PIN will keep your crafting mode secure.\n" +
                            "\n" +
                            "You’ll need it to exit Locked Craft Screen if you decide to unlock it.\n" +
                            "\n" +
                            "Let’s get started!"
            } else {
                dialog.dismiss()
                openPassCodeDialog()
            }


        }

        dialog.show()
    }

    private fun openPassCodeDialog() {
        val dialog = Dialog(requireContext(), R.style.CustomDialogStyle)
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

        textWatcher(editText1, editText2, editText1, requireContext())
        textWatcher(editText2, editText3, editText1, requireContext())
        textWatcher(editText3, editText4, editText2, requireContext())
        textWatcher(editText4, editText4, editText3, requireContext())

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
                    requireContext(),
                    requireContext().resources.getString(R.string.enter_valid_passcode)
                )
            }
        }
        backBtn.setOnClickListener {
            dialog.dismiss()
        }

        dialog.show()
    }

    fun checkLockIcon() {
        // comment fo lock
        /*if (Commons.isHostModeEnable()) {
            lockIv.setImageDrawable(requireContext().resources.getDrawable(R.drawable.lock_ic))
        } else {
            lockIv.setImageDrawable(requireContext().resources.getDrawable(R.drawable.unlock_ic))
        }*/
    }

    private fun openPassCodeSavedDialog() {
        val dialog = Dialog(requireContext(), R.style.CustomDialogStyle)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(false)
        dialog.setContentView(R.layout.dialog_saved_passcode)

        val startCraftingTv = dialog.findViewById<TextView>(R.id.startCraftingTv)

        startCraftingTv.setOnClickListener {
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

    private fun areIngredientIdsMatching(
        list1: ArrayList<UserInventoryBaseModel>,
        list2: ArrayList<UserInventoryBaseModel>
    ): Boolean {
        if (list1.size != list2.size) return false

        for (i in list1.indices) {
            if (list1[i].fkIngredientBase != list2[i].fkIngredientBase) {
                return false
            }
        }
        return true
    }

    private fun areMixerIdsMatching(
        list1: ArrayList<UserInventoryMixerModel>,
        list2: ArrayList<UserInventoryMixerModel>
    ): Boolean {
        if (list1.size != list2.size) return false

        for (i in list1.indices) {
            if (list1[i].fkIngredientMixer != list2[i].fkIngredientMixer) {
                return false
            }
        }
        return true
    }

    private fun getRecipes() {
        recipeModels =
            (AppDatabase.getDatabase(requireActivity())?.recipeDao()
                ?.getAllById(finalIntergersForResume) as ArrayList<RecipeModel>?)!!


        userRecipesModel.clear()

        recipeModels.forEach { item ->
            val recipeTempModel = Config.getRecipe(requireContext(), item)
            item.curatedMixersBaseModels = recipeTempModel.curatedMixersBaseModels
            item.curatedIngredientsBaseModels = recipeTempModel.curatedIngredientsBaseModels
            // item.curatedIngredientsGarnishModels = recipeTempModel.curatedIngredientsGarnishModels
            item.curatedIngredientsGarnishModels =
                (AppDatabase.getDatabase(requireContext())?.curatedIngredientsGarnishDao()
                    ?.getAllRequired(item.id) as ArrayList<CuratedIngredientsGarnishModel>?)!!
        }

        Log.e("checkData", ": " + finalCustomIntergersForResume.size)

        if (!finalCustomIntergersForResume.isNullOrEmpty()) {
            userRecipesModel = (AppDatabase.getDatabase(requireActivity())?.userRecipeDao()
                ?.getAllById(finalCustomIntergersForResume) as ArrayList<UserRecipeModel>?)!!

            val userRecipeTempModel = Config.getUserRecipes(requireContext(), userRecipesModel)

            if (!userRecipeTempModel.isNullOrEmpty()) {
                placeHolderCoasterLayout.visibility = View.GONE
                placeHolderLayout.visibility = View.GONE
                readyToPourCustomRv.visibility = View.VISIBLE

                val stationReadyAdapter =
                    ReadyToPourCustomRecipesAdapter(
                        userRecipeTempModel,
                        requireActivity(),
                        requireActivity() as HomeActivity
                    ).also {
                        it.craftScreenRedirection = "CraftFragment"
                    }
                readyToPourCustomRv.setLayoutManager(LinearLayoutManager(activity))
                readyToPourCustomRv.setAdapter(stationReadyAdapter)

                AnalyticsEvent().setCustomRecipeCountFromVerticalRecyclerView(
                    readyToPourCustomRv,
                    requireContext(),
                    userRecipeTempModel,
                    readyToPourCustomRv.layoutManager as LinearLayoutManager
                )

            } else {
                readyToPourCustomRv.visibility = View.GONE
            }
        } else {
            readyToPourCustomRv.visibility = View.GONE
        }

        if (recipeModels.isNotEmpty()) {
            searchLayout.visibility = View.VISIBLE
            placeHolderCoasterLayout.visibility = View.GONE
            placeHolderLayout.visibility = View.GONE
            readyToPourRv.visibility = View.VISIBLE
            val stationReadyAdapter = ReadyToPourAdapter(
                recipeModels,
                requireActivity(),
                requireActivity() as HomeActivity
            ).also {
                it.craftScreenRedirection = "CraftFragment"
            }
            readyToPourRv.setLayoutManager(LinearLayoutManager(activity))
            readyToPourRv.setAdapter(stationReadyAdapter)

            AnalyticsEvent().setRecipeCountFromVerticalRecyclerView(
                readyToPourRv,
                requireContext(),
                recipeModels,
                readyToPourRv.layoutManager as LinearLayoutManager
            )
        } else {
            if (recipeModels.isEmpty() && userRecipesModel.isEmpty()) {
                if (mBindedService != null && mBindedService!!.btConnect) {
                    if (BarsysApplication.whichDeviceSelect == Constants.IS_BARSYS_COSTER) {
                        placeHolderLayout.visibility = View.GONE
                        placeHolderCoasterLayout.visibility = View.VISIBLE
                    } else {
                        placeHolderCoasterLayout.visibility = View.GONE
                        placeHolderLayout.visibility = View.VISIBLE
                    }
                } else {
                    placeHolderCoasterLayout.visibility = View.GONE
                    placeHolderLayout.visibility = View.VISIBLE
                }
                searchLayout.visibility = View.GONE
            }
            readyToPourRv.visibility = View.GONE

            if (BarsysApplication.whichDeviceSelect == Constants.IS_BARSYS_360) {
//                placeHolderTextView.text =
//                    "Please add Liquor & Mixer on Station to get recommendations"
                placeHolderTextView.text = getString(R.string.station_ingredients_not_added)
            } else {
//                placeHolderTextView.text =
//                    "Please add Liquor & Mixer on My Bar to get recommendations"
                placeHolderTextView.text = getString(R.string.mybar_ingredients_not_added)
            }
        }
    }

    fun updateList(recipeId: Int, isLikeByYou: Int) {
        if (!recipeModels.isNullOrEmpty()) {
            recipeModels.filter { it.id == recipeId }.map { it.likedByYou = isLikeByYou }
            readyToPourRv.adapter!!.notifyDataSetChanged()
        }
        if (!userRecipesModel.isNullOrEmpty()) {
            userRecipesModel.filter { it.id == recipeId }.map { it.likedByYou = isLikeByYou }
            readyToPourCustomRv.adapter!!.notifyDataSetChanged()
        }

    }

    fun updateLikeOfRecipe() {
        if (!recipeModels.isNullOrEmpty()) {
            for (recipe in recipeModels) {
                recipe.likedByYou =
                    AppDatabase.getDatabase(requireContext())!!.recipeDao()!!.getLikeById(recipe.id)
            }
            readyToPourRv.adapter!!.notifyDataSetChanged()
        }
        if (!userRecipesModel.isNullOrEmpty()) {
            for (recipe in userRecipesModel) {
                recipe.likedByYou =
                    AppDatabase.getDatabase(requireContext())!!.userRecipeDao()
                        .getLikeById(recipe.id)
            }
            readyToPourCustomRv.adapter!!.notifyDataSetChanged()
        }

    }

    fun updateAdapter() {
        onResume()
    }
}