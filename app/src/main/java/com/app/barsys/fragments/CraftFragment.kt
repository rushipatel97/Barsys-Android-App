package com.app.barsys.fragments

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.activities.HomeActivity
import com.app.barsys.activities.MyFavoritesActivity
import com.app.barsys.adapter.ReadyToPourAdapter
import com.app.barsys.application.BarsysApplication
import com.app.barsys.database.AppDatabase
import com.app.barsys.database.IngredientsTable
import com.app.barsys.database.MixersTable
import com.app.barsys.database.UserInventoryBaseModel
import com.app.barsys.database.UserInventoryMixerModel
import com.app.barsys.models.CuratedIngredientsGarnishModel
import com.app.barsys.models.RecipeModel
import com.app.barsys.services.BluetoothService
import com.app.barsys.utils.AnalyticsEvent
import com.app.barsys.utils.Config
import com.app.barsys.utils.Constants
import com.app.barsys.utils.MyProgressDialog

class CraftFragment : Fragment() {

    private var isLike = false
    private lateinit var likeImg: ImageView
    private lateinit var userImg: ImageView
    private lateinit var mainLayout: RelativeLayout
    private lateinit var readyToPourRv: RecyclerView
    private lateinit var placeHolderLayout: LinearLayout
    private lateinit var placeHolderTextView: TextView
    private var agedBlendedIntegers = java.util.ArrayList<Int>()
    private var cranberryIntegers = java.util.ArrayList<Int>()
    private var grapeFruitIntegers = java.util.ArrayList<Int>()
    private var lemonadeIntegers = java.util.ArrayList<Int>()
    private var limeIntegers = java.util.ArrayList<Int>()
    private var orangeIntegers = java.util.ArrayList<Int>()
    private var finalIntergersForResume: List<Int> = java.util.ArrayList()
    private var whichStyle = 0
    private var tempBaseIds: ArrayList<UserInventoryBaseModel>? = arrayListOf()
    private var tempMixerIds: ArrayList<UserInventoryMixerModel>? = arrayListOf()
    private var myProgressDialog: MyProgressDialog? = null
    public var isCraftScreenVisible = false
    private lateinit var bluetoothImg: ImageView
    var recipeModels: List<RecipeModel> = ArrayList()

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
        likeImg = view.findViewById(R.id.likeImg)
        userImg = view.findViewById(R.id.userImg)
        readyToPourRv = view.findViewById(R.id.readyToPourRv)
        placeHolderLayout = view.findViewById(R.id.placeHolderLayout)
        placeHolderTextView = view.findViewById(R.id.placeHolderTextView)
        mainLayout = view.findViewById(R.id.mainLayout)
        bluetoothImg = view.findViewById(R.id.bluetoothImg)
        likeImg.setOnClickListener {
            val intent = Intent(requireActivity(), MyFavoritesActivity::class.java)
            requireActivity().startActivityForResult(intent, Constants.MoreOptionRequestCode)
        }
        userImg.setOnClickListener {
            if (activity is HomeActivity) {
                (activity as HomeActivity).callDrawerMethod()
            }
        }
        bluetoothImg.setOnClickListener {
            if (activity is HomeActivity) {
                (activity as HomeActivity).clickOnBluetooth()
            }
        }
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
        if (BluetoothService.mBindedService != null && BluetoothService.mBindedService!!.btConnect) {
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

            if (BarsysApplication.whichDeviceSelect == Constants.IS_BARSYS_360) {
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
                Log.e("checkMatchData", "match: ")
                if (baseIds.isEmpty() && mixerIds.isEmpty()) {
                    placeHolderLayout.visibility = View.VISIBLE
                    readyToPourRv.visibility = View.GONE
                }
                if (readyToPourRv.adapter != null) {
                    callback.onLogicCompleted()
                    return@postDelayed
                }
            } else {
                Log.e("checkMatchData", "not match: ")
                tempBaseIds!!.clear()
                tempMixerIds!!.clear()

                tempBaseIds!!.addAll(baseIds)
                tempMixerIds!!.addAll(mixerIds)

            }

            val allIds: MutableList<Int> = java.util.ArrayList()
            val mixerallIds: MutableList<Int> =
                java.util.ArrayList()

            for (i in baseIds!!.indices) {
                val integers = java.util.ArrayList<Int>()
                var name: String?
                name = AppDatabase.getDatabase(requireActivity())?.ingredientsDao()
                    ?.getName(baseIds[i].fkIngredientBase)
                if (name == null) {
                    name = ""
                }
                allIds.add(baseIds[i].fkIngredientBase)
                /*if (name.lowercase().contains("Tequila".lowercase())) {
                    val id: Int = AppDatabase.getDatabase(requireActivity())?.ingredientsDao()
                        ?.getIngredientIdByName("Tequila")!!
                    allIds.add(id)
                    getIdsForStyles(integers, id, activity)
                } else if (name.lowercase().contains("Vodka".lowercase())) {
                    val id: Int = AppDatabase.getDatabase(requireActivity())?.ingredientsDao()
                        ?.getIngredientIdByName("Vodka")!!
                    allIds.add(id)
                    getIdsForStyles(integers, id, activity)
                } else if (name.lowercase().contains("Rum".lowercase())) {
                    val id: Int = AppDatabase.getDatabase(requireActivity())?.ingredientsDao()
                        ?.getIngredientIdByName("Rum")!!
                    allIds.add(id)
                    getIdsForStyles(integers, id, activity)
                } else if (name.lowercase().contains("Whiskey".lowercase())) {
                    val id: Int = AppDatabase.getDatabase(requireActivity())?.ingredientsDao()
                        ?.getIngredientIdByName("Whiskey")!!
                    allIds.add(id)
                    getIdsForStyles(integers, id, activity)
                } else if (name.lowercase().contains("Gin".lowercase())) {
                    val id: Int = AppDatabase.getDatabase(requireActivity())?.ingredientsDao()
                        ?.getIngredientIdByName("Gin")!!
                    allIds.add(id)
                    getIdsForStyles(integers, id, activity)
                } else if (name.lowercase().contains("Liqueur".lowercase())) {
                    val id: Int = AppDatabase.getDatabase(requireActivity())?.ingredientsDao()
                        ?.getIngredientIdByName("Fruity Liqueur")!!
                    allIds.add(id)
                    getIdsForStyles(integers, id, activity)
                }*/
            }
            val parentChain: List<IngredientsTable> =
                Constants.getParentChain(requireContext(), allIds)
            val childChain: List<IngredientsTable> =
                Constants.getChildChain(requireContext(), allIds)

            parentChain?.let { allIds.addAll(it.map { item -> item.id }) }
            childChain?.let { allIds.addAll(it.map { item -> item.id }) }

            for (i in mixerIds!!.indices) {
                /*  var text: String?
                  text = AppDatabase.getDatabase(requireActivity())?.mixersDao()
                      ?.getName(mixerIds[i].fkIngredientMixer)
                  if (text == null) {
                      text = ""
                  }*/
                mixerallIds.add(mixerIds[i].fkIngredientMixer)
                /* if (text.lowercase().equals("Cranberry Juice".lowercase(), ignoreCase = true)) {
                     val id: Int = AppDatabase.getDatabase(requireActivity())?.mixersDao()
                         ?.getIngredientIdByName("Cranberry Juice")!!
                     mixerallIds.add(id)
                     addMixers(text)
                 } else if (text.lowercase()
                         .equals("Grapefruit Juice".lowercase(), ignoreCase = true)
                 ) {
                     val id: Int = AppDatabase.getDatabase(requireActivity())?.mixersDao()
                         ?.getIngredientIdByName("Grapefruit Juice")!!
                     mixerallIds.add(id)
                     addMixers(text)
                 } else if (text.lowercase().equals("Lemonade".lowercase(), ignoreCase = true)) {
                     val id: Int = AppDatabase.getDatabase(requireActivity())?.mixersDao()
                         ?.getIngredientIdByName("Lemonade")!!
                     mixerallIds.add(id)
                     addMixers(text)
                 } else if (text.lowercase().equals("Lime Juice".lowercase(), ignoreCase = true)) {
                     val id: Int = AppDatabase.getDatabase(requireActivity())?.mixersDao()
                         ?.getIngredientIdByName("Lime Juice")!!
                     mixerallIds.add(id)
                     addMixers(text)
                 } else if (text.lowercase().equals("Orange Juice".lowercase(), ignoreCase = true)) {
                     val id: Int = AppDatabase.getDatabase(requireActivity())?.mixersDao()
                         ?.getIngredientIdByName("Orange Juice")!!
                     mixerallIds.add(id)
                     addMixers(text)
                 } else if (text.lowercase().equals("Sugar Syrup".lowercase(), ignoreCase = true)) {
                     val id: Int = AppDatabase.getDatabase(requireActivity())?.mixersDao()
                         ?.getIngredientIdByName("Sugar Syrup")!!
                     mixerallIds.add(id)
                     addMixers(text)
                 }*/
            }

            /*  mixerallIds.addAll(cranberryIntegers)
              mixerallIds.addAll(grapeFruitIntegers)
              mixerallIds.addAll(lemonadeIntegers)
              mixerallIds.addAll(limeIntegers)
              mixerallIds.addAll(orangeIntegers)*/

            val parentChainMixer: List<MixersTable> =
                Constants.getParentMixerChain(requireContext(), mixerallIds)
            val childChainMixer: List<MixersTable> =
                Constants.getChildChainMixer(requireContext(), mixerallIds)

            parentChainMixer?.let { mixerallIds.addAll(it.map { item -> item.id }) }
            childChainMixer?.let { mixerallIds.addAll(it.map { item -> item.id }) }

            val hashSet = HashSet(allIds)
            allIds.clear()
            allIds.addAll(hashSet)
            val hashSet2 = HashSet(mixerallIds)
            mixerallIds.clear()
            mixerallIds.addAll(hashSet2)
            /* val recipeIds1: MutableList<Int> =
                 AppDatabase.getDatabase(requireActivity())?.curatedIngredientsBaseDao()
                     ?.getRecipesids(allIds)?.toMutableList()!!*/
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
            callback.onLogicCompleted()
            getRecipes()
        }, 10)
    }

    override fun onResume() {
        super.onResume()
        if (isCraftScreenVisible) {
            myProgressDialog = MyProgressDialog.show(requireContext(), "", "")

            setLogic(object : LogicCallback {
                override fun onLogicCompleted() {
                    // UI thread par ProgressDialog ko dismiss karna
                    Handler(Looper.getMainLooper()).post {
                        if (myProgressDialog != null && myProgressDialog!!.isShowing) {
                            myProgressDialog!!.dismiss()
                        }
                    }
                }
            })
            isCraftScreenVisible = false
        }

        if (BarsysApplication.whichDeviceSelect == Constants.IS_BARSYS_360) {
            mainLayout.setBackgroundDrawable(requireContext().resources.getDrawable(R.drawable.barsys_360_main_bg))
        } else {
            mainLayout.setBackgroundDrawable(requireContext().resources.getDrawable(R.drawable.barsys_coaster_main_bg))
        }

        setBluetoothIcon()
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
            AppDatabase.getDatabase(requireActivity())?.recipeDao()
                ?.getAllById(finalIntergersForResume)!!

        /* if (recipeModels.isEmpty()) {
             var baseIds: ArrayList<UserInventoryBaseModel>? = null
             var mixerIds: ArrayList<UserInventoryMixerModel>? = null

             if (BarsysApplication.whichDeviceSelect == Constants.IS_BARSYS_360) {
                 val stationModelList =
                     AppDatabase.getDatabase(requireContext())!!.stationDao().all
                 if (mixerIds.isNullOrEmpty()) {
                     mixerIds = ArrayList()
                 }
                 if (baseIds.isNullOrEmpty()) {
                     baseIds = ArrayList()
                 }
                 for (itemModel in stationModelList) {
                     var itemName = AppDatabase.getDatabase(requireContext())!!.ingredientsDao()!!
                         .getName(itemModel.ingredient)

                     if (itemName.isNullOrEmpty()) {
                         val userInventoryMixerModel = UserInventoryMixerModel(itemModel.ingredient)
                         mixerIds.add(userInventoryMixerModel)

                     } else {
                         val userInventoryBaseModel = UserInventoryBaseModel(itemModel.ingredient)

                         baseIds.add(userInventoryBaseModel)
                     }
                 }

             } else {
                 baseIds =
                     (AppDatabase.getDatabase(requireActivity())
                         ?.userInventoryBaseDao()?.allCurated as ArrayList<UserInventoryBaseModel>?)!!
                 mixerIds = (AppDatabase.getDatabase(requireActivity())
                     ?.userInventoryMixerDao()?.allCurated as ArrayList<UserInventoryMixerModel>?)!!
             }
             val allIds = java.util.ArrayList<Int>()
             for (i in baseIds.indices) {
                 allIds.add(baseIds[i].fkIngredientBase)
             }
             val mixerallIds = java.util.ArrayList<Int>()
             for (i in mixerIds.indices) {
                 mixerallIds.add(mixerIds[i].fkIngredientMixer)
             }
             val recipeIds1: MutableList<Int> =
                 AppDatabase.getDatabase(requireActivity())?.curatedIngredientsBaseDao()
                     ?.getRecipesids(allIds)!!
                     .toMutableList()
             val recipeIds2: List<Int> =
                 AppDatabase.getDatabase(requireActivity())?.curatedIngredientsMixerDao()
                     ?.getRecipesids(mixerallIds)!!
             recipeIds1.addAll(recipeIds2)
             val hashSet3 = HashSet(recipeIds1)
             recipeIds1.clear()
             recipeIds1.addAll(hashSet3)
             recipeModels =
                 AppDatabase.getDatabase(requireActivity())?.recipeDao()?.getAllById(recipeIds1)!!
         }*/

        recipeModels.forEach { item ->
            val recipeTempModel = Config.getRecipe(requireContext(), item!!)
            item.curatedMixersBaseModels = recipeTempModel.curatedMixersBaseModels
            item.curatedIngredientsBaseModels = recipeTempModel.curatedIngredientsBaseModels
            // item.curatedIngredientsGarnishModels = recipeTempModel.curatedIngredientsGarnishModels
            item.curatedIngredientsGarnishModels =
                (AppDatabase.getDatabase(requireContext())?.curatedIngredientsGarnishDao()
                    ?.getAllRequired(recipeTempModel.id) as ArrayList<CuratedIngredientsGarnishModel>?)!!
        }

        if (recipeModels.isNotEmpty()) {
            placeHolderLayout.visibility = View.GONE
            readyToPourRv.visibility = View.VISIBLE
            val stationReadyAdapter = ReadyToPourAdapter(recipeModels, requireActivity())
            readyToPourRv.setLayoutManager(LinearLayoutManager(activity))
            readyToPourRv.setAdapter(stationReadyAdapter)

            AnalyticsEvent().setRecipeCountFromVerticalRecyclerView(
                readyToPourRv,
                requireContext(),
                Config.getRecipes(requireContext(), recipeModels),
                readyToPourRv.layoutManager as LinearLayoutManager
            )
        } else {
            placeHolderLayout.visibility = View.VISIBLE
            readyToPourRv.visibility = View.GONE

            if (BarsysApplication.whichDeviceSelect == Constants.IS_BARSYS_360) {
                placeHolderTextView.text =
                    "Please add Liquor & Mixer on Station to get recommendations"
            } else {
                placeHolderTextView.text =
                    "Please add Liquor & Mixer on My Bar to get recommendations"
            }
        }
    }

    fun updateList(recipeId: Int, isLikeByYou: Int) {
        if (!recipeModels.isNullOrEmpty()) {
            recipeModels.filter { it!!.id == recipeId }.map { it!!.likedByYou = isLikeByYou }
            readyToPourRv.adapter!!.notifyDataSetChanged()
        }

    }
}