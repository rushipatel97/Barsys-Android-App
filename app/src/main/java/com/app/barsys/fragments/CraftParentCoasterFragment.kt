package com.app.barsys.fragments

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.FragmentPagerAdapter
import androidx.viewpager.widget.ViewPager
import com.app.barsys.R
import com.app.barsys.activities.HomeActivity
import com.app.barsys.activities.MyFavoritesActivity
import com.app.barsys.activities.ShowMultipleMixListActivity
import com.app.barsys.application.BarsysApplication.Companion.whichDeviceSelect
import com.app.barsys.database.AppDatabase
import com.app.barsys.database.PlayListsTable
import com.app.barsys.database.UserInventoryBaseModel
import com.app.barsys.database.UserInventoryMixerModel
import com.app.barsys.databinding.FragmentCraftParentCoasterBinding
import com.app.barsys.models.BarsModel
import com.app.barsys.models.RecipeModel
import com.app.barsys.services.BluetoothService.Companion.mBindedService
import com.app.barsys.utils.Commons
import com.app.barsys.utils.Config
import com.app.barsys.utils.Constants
import com.app.barsys.utils.Constants.BARLIST
import com.app.barsys.utils.Constants.MULTIPLE_MIX_LIST_ID
import com.app.barsys.utils.Constants.isCraftScreenRedirection
import com.app.barsys.utils.Constants.isDeviceConnectRedirection
import com.app.barsys.utils.Constants.isIngredients
import com.app.barsys.utils.Constants.isMultipleMixlist
import com.app.barsys.utils.MoreOptionForCraftDialog
import com.urbanairship.UAirship

class CraftParentCoasterFragment : Fragment() {
    lateinit var fragmentAdapter: ViewPagerAdapter
    private lateinit var binding: FragmentCraftParentCoasterBinding
    private var totalMixlistCount: Int = 0

    companion object {
        var isCraftScreenVisible = false
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentCraftParentCoasterBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        init()
    }

    private fun init() {
        UAirship.shared().analytics.trackScreen(this.javaClass.simpleName)
        setViewPager(binding.craftViewPager)
        binding.craftViewPager.setCurrentItem(0, false)
        buttonClickListener()
    }

    private fun buttonClickListener() {

        binding.likeImg.setOnClickListener {
            if (Commons.isHostModeEnable()) {
                Config.openExitHostModeConfirmationDialog(requireContext())
                return@setOnClickListener
            }

            val intent = Intent(requireActivity(), MyFavoritesActivity::class.java)
            requireActivity().startActivityForResult(intent, Constants.MoreOptionRequestCode)
        }
        binding.userImg.setOnClickListener {
            if (Commons.isHostModeEnable()) {
                Config.openExitHostModeConfirmationDialog(requireContext())
                return@setOnClickListener
            }

            if (activity is HomeActivity) {
                (activity as HomeActivity).callDrawerMethod()
            }
        }
        binding.bluetoothImg.setOnClickListener {
            if (activity is HomeActivity) {
                (activity as HomeActivity).clickOnBluetooth()
            }
        }
        binding.moreIv.setOnClickListener {
            val customDialog = MoreOptionForCraftDialog(requireActivity(), binding.moreIv)
            customDialog.show()
        }
        binding.barsysImg.setOnClickListener {
            (activity as HomeActivity).setTab(3)
        }

        val buttons = listOf(binding.readyToPourTv, binding.myBarOrStationTv)
        buttons.forEachIndexed { index, button ->
            button.setOnClickListener {
                println("buttonList $index ${button.text}")

                val isConnected = mBindedService?.btConnect == true
                val isBarsys360 = whichDeviceSelect == Constants.IS_BARSYS_360
                val isReadyToPour = binding.readyToPourTv.text == "Ready to Pour"
                val isMixList = binding.myBarOrStationTv.text == "MixList"
                isCraftScreenRedirection = ""
                when (index) {
                    0 -> handleFirstButtonClick(isConnected, isBarsys360, isReadyToPour)
                    else -> handleSecondButtonClick(isConnected, isBarsys360, isMixList)
                }
            }
        }
    }

    private fun handleFirstButtonClick(
        isConnected: Boolean,
        isBarsys360: Boolean,
        isReadyToPour: Boolean
    ) {
        if (!isConnected) {
            updateViewPagerFragment(CraftFragment(), 0)
            updateTabNames("Ready to Pour", "My Bar")
            return
        }

        if (isBarsys360) {
            if (totalMixlistCount != 0) {
                if (isReadyToPour) {
                    updateViewPagerFragment(CraftFragment(), 0)
                    updateTabNames("Station", "MixList")
                } else {
                    updateViewPagerFragment(StationFragment(), 1)
                    updateTabNames("Ready to Pour", "MixList")
                }
            } else {
                if (isReadyToPour) {
                    updateViewPagerFragment(CraftFragment(), 0)
                    updateTabNames("Station", "Explore")
                } else {
                    updateViewPagerFragment(StationFragment(), 1)
                    updateTabNames("Ready to Pour", "Explore")
                }
            }
        } else {
            binding.viewLine.visibility = View.VISIBLE
            if (totalMixlistCount != 0) {
                if (isReadyToPour) {
                    updateViewPagerFragment(CraftFragment(), 0)
                    updateTabNames("My Bar", "MixList")
                } else {
                    updateViewPagerFragment(MyBarFragment(), 1)
                    updateTabNames("Ready to Pour", "MixList")
                }
            } else {
                if (isReadyToPour) {
                    updateViewPagerFragment(CraftFragment(), 0)
                    updateTabNames("My Bar", "Explore")
                } else {
                    updateViewPagerFragment(MyBarFragment(), 1)
                    updateTabNames("Ready to Pour", "Explore")
                }
            }
        }
    }

    private fun handleSecondButtonClick(
        isConnected: Boolean,
        isBarsys360: Boolean,
        isMixList: Boolean
    ) {
        if (!isConnected) {
            updateViewPagerFragment(MyBarFragment(), 1)
            updateTabNames("Ready to Pour", "My Bar")
            return
        }

        if (isBarsys360) {
            if (totalMixlistCount != 0) {
                if (isMixList) {
                    if (totalMixlistCount > 1) {
                        val intent = Intent(activity, ShowMultipleMixListActivity::class.java)
                        requireActivity().startActivity(intent)

                    } else {
                        updateViewPagerFragment(MultiMixListFragment(), 1)
                        updateTabNames("Ready to Pour", "Station")
                    }
                } else {
                    updateViewPagerFragment(StationFragment(), 1)
                    updateTabNames("Ready to Pour", "MixList")
                }
            } else {
                (activity as? HomeActivity)?.navigateToExplore()
                updateTabNames("Ready to Pour", "Station")
            }
        } else {
            binding.viewLine.visibility = View.VISIBLE
            if (totalMixlistCount != 0) {
                if (isMixList) {
                    if (totalMixlistCount > 1) {

                        val intent = Intent(activity, ShowMultipleMixListActivity::class.java)
                        requireActivity().startActivity(intent)
                    } else {
                        updateViewPagerFragment(MultiMixListFragment(), 1)
                        updateTabNames("Ready to Pour", "My Bar")

                    }
                } else {
                    updateViewPagerFragment(MyBarFragment(), 1)
                    updateTabNames("Ready to Pour", "MixList")
                }
            } else {
                (activity as? HomeActivity)?.navigateToExplore()
                updateTabNames("Ready to Pour", "My Bar")
            }
        }
    }

    fun setBluetoothIcon() {
        if (mBindedService != null && mBindedService!!.btConnect && whichDeviceSelect != -1) {
            binding.bluetoothImg.setImageDrawable(
                ContextCompat.getDrawable(
                    requireContext(), R.drawable.bluetooth_enable
                )
            )
        } else {
            binding.bluetoothImg.setImageDrawable(
                ContextCompat.getDrawable(
                    requireContext(), R.drawable.bluetooth_disable
                )
            )
        }
    }

    private fun setViewPager(viewPager: ViewPager) {
        fragmentAdapter = ViewPagerAdapter(childFragmentManager)
        fragmentAdapter.addFragment(CraftFragment())
        fragmentAdapter.addFragment(MyBarFragment())
        viewPager.offscreenPageLimit = 2
        viewPager.adapter = fragmentAdapter
        isCraftScreenVisible = true

        binding.craftViewPager.addOnPageChangeListener(object : ViewPager.OnPageChangeListener {
            override fun onPageScrolled(
                position: Int, positionOffset: Float, positionOffsetPixels: Int
            ) {
            }

            override fun onPageSelected(position: Int) {
                // updateButtonBackgrounds(position, buttons)
                isCraftScreenVisible = true
                Config.hideKeyboard(requireActivity())
            }

            override fun onPageScrollStateChanged(state: Int) {
            }
        })
    }

    private fun updateViewPagerFragment(newFragment: Fragment, position: Int) {
        try {
            if (!::fragmentAdapter.isInitialized || childFragmentManager.isStateSaved) return
            val oldFragment = fragmentAdapter.getItem(1)
            val ft = childFragmentManager.beginTransaction()
            ft.remove(oldFragment)
            ft.commitNow()

            fragmentAdapter.updateFragment(position, newFragment)
            fragmentAdapter.notifyDataSetChanged()
            binding.craftViewPager.currentItem = position

        } catch (e: Exception) {
            println("Exception ${e.message}")
        }

    }

    class ViewPagerAdapter(manager: FragmentManager) :
        FragmentPagerAdapter(manager, BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT) {
        private val mFragmentList: MutableList<Fragment> = ArrayList()
        override fun getItem(position: Int): Fragment {
            return mFragmentList[position]
        }

        override fun getCount(): Int {
            return mFragmentList.size
        }

        fun addFragment(fragment: Fragment) {
            mFragmentList.add(fragment)
        }

        fun updateFragment(position: Int, fragment: Fragment) {
            mFragmentList[position] = fragment
        }

        override fun getItemPosition(`object`: Any): Int {
            return POSITION_NONE // Forces recreation of fragments
        }

    }

    @SuppressLint("SetTextI18n")
    fun updateFragments() {
        isCraftScreenVisible = true

        if (mBindedService != null && mBindedService!!.btConnect) {
            if (whichDeviceSelect == Constants.IS_BARSYS_360) {
                val db = AppDatabase.getDatabase(requireActivity())
                val stationModelList = db?.stationDao()?.all ?: emptyList()
                stationModelList.size

                updateViewPagerFragment(CraftFragment(), 0)
            } else {
                updateViewPagerFragment(MyBarFragment(), 1)
                binding.myBarOrStationTv.text = resources.getString(R.string.my_bar)
            }
        } else {
            updateViewPagerFragment(MyBarFragment(), 1)
            binding.myBarOrStationTv.text = resources.getString(R.string.my_bar)
            binding.readyToPourTv.text = "Ready to Pour"
        }
    }

    fun updateStationScreenData() {
        val currentFragment = fragmentAdapter.getItem(1)
        if (currentFragment is StationFragment) {
            currentFragment.updateStationData()
        }

        isCraftScreenVisible = true
        val currentFragment2 = fragmentAdapter.getItem(0)
        if (currentFragment2 is CraftFragment) {
            currentFragment2.updateAdapter()
        }
    }

    fun updateCraftScreen(recipeId: Int, isLikeByYou: Int?) {
        val currentFragment = fragmentAdapter.getItem(0)
        if (currentFragment is CraftFragment) {
            if (recipeId != null && isLikeByYou != null) {
                currentFragment.updateList(recipeId, isLikeByYou)
            } else if (recipeId == -1) {
                currentFragment.updateAdapter()
            }
        }
    }

    fun updateMyBarScreen() {
        val currentFragment = fragmentAdapter.getItem(1)
        if (mBindedService != null && mBindedService!!.btConnect) {
            if (whichDeviceSelect != Constants.IS_BARSYS_360) {
                if (currentFragment is MyBarFragment) {
                    currentFragment.updateAdapter()
                }
            }
        } else {
            if (currentFragment is MyBarFragment) {
                currentFragment.updateAdapter()
            }
        }
    }

    private fun updateTabNames(firstTab: String, secondTab: String) {
        binding.readyToPourTv.text = firstTab
        binding.myBarOrStationTv.text = secondTab
    }

    @SuppressLint("SetTextI18n")
    fun loadMatchedMixLists() {
        val db = AppDatabase.getDatabase(requireActivity()) ?: return
        val mixListDetailsList = mutableListOf<RecipeModel>()
        val multipleMixlist = mutableListOf<PlayListsTable>()
        val starterKitMixlists = mutableMapOf<String, List<RecipeModel>>()
        val normalMixlists = mutableMapOf<String, List<RecipeModel>>()
        val starterKitPlayListCategoryModels = mutableListOf<PlayListsTable>()
        val normalPlayListCategoryModels = mutableListOf<PlayListsTable>()

        // Step 1: Fetch inventory
        val baseIds = mutableListOf<Int>()
        val mixerIds = mutableListOf<Int>()
        if (mBindedService != null && mBindedService!!.btConnect) {
            if (whichDeviceSelect == Constants.IS_BARSYS_COSTER) {
                baseIds += db.userInventoryBaseDao().allCurated.map { it.fkIngredientBase }
                mixerIds += db.userInventoryMixerDao().allCurated.map { it.fkIngredientMixer }
            } else {
                val stationModelList = db.stationDao().all
                for (item in stationModelList) {
                    if (item.type == "1") {
                        mixerIds.add(UserInventoryMixerModel(item.ingredient).fkIngredientMixer)
                    } else {
                        baseIds.add(UserInventoryBaseModel(item.ingredient).fkIngredientBase)
                    }
                }
            }
        }


        // Step 2: Add child ingredients
        baseIds += Constants.getChildChain(requireContext(), baseIds).map { it.id }
        mixerIds += Constants.getChildChainMixer(requireContext(), mixerIds).map { it.id }

        val uniqueBaseIds = baseIds.toSet().toList()
        val uniqueMixerIds = mixerIds.toSet().toList()

        // Step 3: Get candidate recipe IDs
        val chunkSize = 100
        val recipeIds = uniqueBaseIds.chunked(chunkSize).flatMap { chunk ->
            db.curatedIngredientsBaseDao()?.getRecipesids(chunk) ?: emptyList()
        }.toMutableSet()

        recipeIds += db.curatedIngredientsMixerDao()?.getRecipesids(uniqueMixerIds) ?: emptySet()

        // Step 4: Filter valid recipes
        val validRecipeIds = recipeIds.filter { recipeId ->
            val baseIngredients = db.curatedIngredientsBaseDao()?.getAllids(recipeId)
            val mixerIngredients = db.curatedIngredientsMixerDao()?.getAllids(recipeId)
            baseIngredients?.all { it in uniqueBaseIds } == true && mixerIngredients?.all { it in uniqueMixerIds } == true
        }

        val recipeModels = db.recipeDao()?.getAllById(validRecipeIds) ?: emptyList()
        val recipeModelIds = recipeModels.map { it.id }.toSet()

        println("Total Matched Recipes from Inventory: ${recipeModels.size}")

        // Step 5: Match playlists (MixLists)
        val mixListArray = db.playlistDao()?.all ?: emptyList()
        mixListArray.forEach { playlist ->
            val mixListRecipes = db.playListRecipeDao()?.getAll(playlist.playListId) ?: emptyList()

            val allMatch = mixListRecipes.all { link ->
                recipeModelIds.contains(link.fkRecipeDisp)
            }

            if (allMatch && mixListRecipes.isNotEmpty()) {
                val matchedRecipes = mixListRecipes.mapNotNull { link ->
                    db.recipeDao()?.getFromId(link.fkRecipeDisp)
                }

                println("Matched MixList: ${playlist.name} -> ${matchedRecipes.map { it.name }}")

                if (playlist.starterKit == 1) {
                    starterKitMixlists[playlist.name!!] = matchedRecipes
                    starterKitPlayListCategoryModels += playlist
                } else {
                    normalMixlists[playlist.name!!] = matchedRecipes
                    normalPlayListCategoryModels += playlist
                }
            }
        }


        val barsBrandModel = db.barsDao()?.all ?: emptyList()
        val matchedBarsModel = mutableListOf<BarsModel>()

        println("getBarsBrands-> ${barsBrandModel.size}")

        barsBrandModel.forEach { bar ->
            val matchedRecipes = bar.recipes.filter { recipeModelIds.contains(it.id) }
            if (matchedRecipes.isNotEmpty()) {
                matchedBarsModel += bar
                println("Matched Mixologist: ${bar.name} -> ${matchedRecipes.map { it.name }}")
            }
        }

        starterKitMixlists.values.forEach { mixListDetailsList += it }
        normalMixlists.values.forEach { mixListDetailsList += it }

        multipleMixlist += starterKitPlayListCategoryModels
        multipleMixlist += normalPlayListCategoryModels


        if (mBindedService != null && mBindedService!!.btConnect) {
            if (whichDeviceSelect == Constants.IS_BARSYS_COSTER) {
                totalMixlistCount = 0
                totalMixlistCount =
                    starterKitMixlists.size + normalMixlists.size + matchedBarsModel.size
                if (isIngredients == "ingredients") {
                    isIngredients = ""
                    isMultipleMixlist = if (totalMixlistCount > 1) {
                        "1"
                    } else {
                        "0"
                    }
                }
                if (totalMixlistCount == 0) {
                    if (binding.readyToPourTv.text == "Ready to Pour") {
                        updateViewPagerFragment(CraftFragment(), 0)
                        updateTabNames("My Bar", "Explore")
                    } else {
                        updateViewPagerFragment(MyBarFragment(), 1)
                        updateTabNames("Ready to Pour", "Explore")
                    }
                }
            } else {
                val db = AppDatabase.getDatabase(requireActivity())
                val stationModelList = db?.stationDao()?.all ?: emptyList()
                totalMixlistCount = 0
                totalMixlistCount = starterKitMixlists.size + normalMixlists.size
                if (stationModelList.isNotEmpty() && totalMixlistCount != 0) {
                    stationModelList.size
                    binding.readyToPourTv.text = "Ready to Pour"
                    binding.myBarOrStationTv.text = resources.getString(R.string.station)
                    updateViewPagerFragment(MultiMixListFragment(), 1)
                    return
                }
                if (binding.readyToPourTv.text == "Ready to Pour") {
                    binding.readyToPourTv.text = resources.getString(R.string.station)
                    binding.myBarOrStationTv.text = resources.getString(R.string.explore)
                    updateViewPagerFragment(CraftFragment(), 0)
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        loadMatchedMixLists()
        Handler(Looper.getMainLooper()).postDelayed({
            val isStation = binding.myBarOrStationTv.text.toString() == getString(R.string.station)
            val isMyBar = binding.myBarOrStationTv.text.toString() == getString(R.string.my_bar)

            if (mBindedService?.btConnect == true) {
                when (whichDeviceSelect) {
                    Constants.IS_BARSYS_360 -> {
                        if (totalMixlistCount != 0) {
                            if (MULTIPLE_MIX_LIST_ID != 0 || BARLIST.isNotEmpty()) {
                                updateViewPagerFragment(MultiMixListFragment(), 1)
                                updateTabNames("Ready to Pour", "Station")
                            } else {
                                when (isCraftScreenRedirection) {
                                    "CraftFragment" -> {
                                        updateViewPagerFragment(CraftFragment(), 0)
                                        updateTabNames("Station", "MixList")
                                    }

                                    "StationFragment" -> {
                                        updateViewPagerFragment(StationFragment(), 1)
                                        updateTabNames("Ready to Pour", "MixList")
                                    }

                                    "MultiMixListFragment" -> {
                                        updateViewPagerFragment(MultiMixListFragment(), 1)
                                        updateTabNames("Ready to Pour", "Station")
                                    }

                                    else -> {
                                        if (totalMixlistCount > 1) {
                                            if (isMultipleMixlist == "1") {
                                                isMultipleMixlist = ""
                                                val intent = Intent(
                                                    activity,
                                                    ShowMultipleMixListActivity::class.java
                                                )
                                                requireActivity().startActivity(intent)
                                                updateViewPagerFragment(CraftFragment(), 0)
                                                updateTabNames(
                                                    "Station", "MixList"
                                                )
                                                return@postDelayed
                                            } else {
                                                updateViewPagerFragment(CraftFragment(), 0)
                                                updateTabNames(
                                                    "Station", "MixList"
                                                )
                                                return@postDelayed
                                            }
                                        } else {

                                            if (isDeviceConnectRedirection == "1"){
                                                isDeviceConnectRedirection = "0"
                                                updateViewPagerFragment(CraftFragment(), 0)
                                                updateTabNames(
                                                    "Station", "MixList"
                                                )
                                                return@postDelayed
                                            }else{
                                                updateViewPagerFragment(MultiMixListFragment(), 1)
                                                updateTabNames(
                                                    "Ready to Pour",
                                                    "Station"
                                                )
                                                return@postDelayed
                                            }
                                        }

                                        updateViewPagerFragment(CraftFragment(), 0)
                                        updateTabNames(
                                            "Station", "MixList"
                                        )
                                    }
                                }
                            }
                        } else {
                            when (isCraftScreenRedirection) {
                                "CraftFragment" -> {
                                    updateViewPagerFragment(CraftFragment(), 0)
                                    updateTabNames("Station", "Explore")
                                }

                                "StationFragment" -> {
                                    updateViewPagerFragment(StationFragment(), 1)
                                    updateTabNames("Ready to Pour", "Explore")
                                }

                                else -> {
                                    updateTabNames("Station", "Explore")
                                    updateViewPagerFragment(CraftFragment(), 0)
                                }
                            }
                        }
                    }

                    Constants.IS_BARSYS_COSTER -> {
                        if (totalMixlistCount != 0) {
                            if (MULTIPLE_MIX_LIST_ID != 0 || BARLIST.isNotEmpty()) {
                                updateViewPagerFragment(MultiMixListFragment(), 1)
                                updateTabNames("Ready to Pour", getString(R.string.my_bar))
                            } else {
                                when (isCraftScreenRedirection) {
                                    "CraftFragment" -> {
                                        updateViewPagerFragment(CraftFragment(), 0)
                                        updateTabNames(getString(R.string.my_bar), "MixList")
                                    }

                                    "MyBarFragment" -> {
                                        updateViewPagerFragment(MyBarFragment(), 1)
                                        updateTabNames("Ready to Pour", "MixList")
                                    }

                                    "MultiMixListFragment" -> {
                                        updateViewPagerFragment(MultiMixListFragment(), 1)
                                        updateTabNames("Ready to Pour", getString(R.string.my_bar))
                                    }

                                    else -> {
                                        if (totalMixlistCount > 1) {
                                            if (isMultipleMixlist == "1") {
                                                isMultipleMixlist = ""
                                                val intent = Intent(
                                                    activity,
                                                    ShowMultipleMixListActivity::class.java
                                                )
                                                requireActivity().startActivity(intent)
                                                updateViewPagerFragment(CraftFragment(), 0)
                                                updateTabNames(
                                                    getString(R.string.my_bar), "MixList"
                                                )
                                                return@postDelayed
                                            } else {
                                                updateViewPagerFragment(CraftFragment(), 0)
                                                updateTabNames(
                                                    getString(R.string.my_bar), "MixList"
                                                )
                                                return@postDelayed
                                            }
                                        } else {
                                            if (isDeviceConnectRedirection == "1"){
                                                isDeviceConnectRedirection = "0"
                                                updateViewPagerFragment(CraftFragment(), 0)
                                                updateTabNames(
                                                    getString(R.string.my_bar), "MixList"
                                                )
                                                return@postDelayed
                                            }else{
                                                updateViewPagerFragment(MultiMixListFragment(), 1)
                                                updateTabNames(
                                                    "Ready to Pour",
                                                    getString(R.string.my_bar)
                                                )
                                                return@postDelayed
                                            }

                                        }

                                        updateViewPagerFragment(CraftFragment(), 0)
                                        updateTabNames(
                                            getString(R.string.my_bar), "MixList"
                                        )
                                    }
                                }
                            }
                        } else {
                            when (isCraftScreenRedirection) {
                                "CraftFragment" -> {
                                    updateViewPagerFragment(CraftFragment(), 0)
                                    updateTabNames("My Bar", "Explore")
                                }

                                "MyBarFragment" -> {
                                    updateViewPagerFragment(MyBarFragment(), 1)
                                    updateTabNames("Ready to Pour", "Explore")
                                }

                                else -> {
                                    updateViewPagerFragment(CraftFragment(), 0)
                                    updateTabNames("My Bar", "Explore")
                                }
                            }
                        }
                    }

                    else -> {
                        if (isStation) updateFragments()
                    }
                }
            } else {
                val delayedUpdate = {
                    updateFragments()
                }

                if (isStation) {
                    Handler(Looper.getMainLooper()).postDelayed(delayedUpdate, 500)
                } else {
                    val currentFragment = fragmentAdapter.getItem(0)
                    if (currentFragment is StationFragment) {
                        Handler(Looper.getMainLooper()).postDelayed(delayedUpdate, 500)
                    }
                }
            }
        }, 100)
        setBluetoothIcon()

    }

    override fun onDestroy() {
        super.onDestroy()
        Config.hideKeyboard(requireActivity())
    }
}