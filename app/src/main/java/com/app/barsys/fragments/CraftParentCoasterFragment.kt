package com.app.barsys.fragments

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
import com.app.barsys.application.BarsysApplication.Companion.whichDeviceSelect
import com.app.barsys.database.AppDatabase
import com.app.barsys.database.PlayListsTable
import com.app.barsys.databinding.FragmentCraftParentCoasterBinding
import com.app.barsys.models.BarsModel
import com.app.barsys.models.RecipeIDNameModel
import com.app.barsys.models.RecipeModel
import com.app.barsys.services.BluetoothService.Companion.mBindedService
import com.app.barsys.utils.Commons
import com.app.barsys.utils.Config
import com.app.barsys.utils.Constants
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
        setViewPager(binding.craftViewPager)

        buttons.forEachIndexed { index, button ->
            button.setOnClickListener {
                println("buttonList $index ${button.text}")
                //   binding.craftViewPager.currentItem = index
                //  updateButtonBackgrounds(index, buttons)
                if (index == 0) {
                    if (mBindedService != null && mBindedService!!.btConnect) {
                        if (whichDeviceSelect == Constants.IS_BARSYS_360) {
                            updateViewPagerFragment(CraftFragment(), 0)
                        } else {
                            binding.viewLine.visibility = View.VISIBLE
                            if (totalMixlistCount != 0) {
                                if (binding.readyToPourTv.text == "Ready to Pour") {
                                    updateViewPagerFragment(CraftFragment(), 0)
                                    updateTabNames("My Bar", "MixList")
                                } else {
                                    updateViewPagerFragment(MyBarFragment(), 1)
                                    updateTabNames("Ready to Pour", "MixList")
                                }
                            } else {
                                if (binding.readyToPourTv.text == "Ready to Pour") {
                                    updateViewPagerFragment(CraftFragment(), 0)
                                    updateTabNames("My Bar", "Explore")
                                } else {
                                    updateViewPagerFragment(MyBarFragment(), 1)
                                    updateTabNames("Ready to Pour", "Explore")
                                }
                            }
                        }
                    } else {
                        updateViewPagerFragment(CraftFragment(), 0)
                        updateTabNames("Ready to Pour", "My Bar")
                    }

                } else {
                    if (mBindedService != null && mBindedService!!.btConnect) {
                        if (whichDeviceSelect == Constants.IS_BARSYS_360) {
                            updateViewPagerFragment(StationFragment(), 1)
                        } else {
                            binding.viewLine.visibility = View.VISIBLE
                            if (totalMixlistCount != 0) {
                                if (binding.myBarOrStationTv.text == "MixList") {
                                    updateViewPagerFragment(MultiMixListFragment(), 1)
                                    updateTabNames("Ready to Pour", "My Bar")
                                } else {
                                    updateViewPagerFragment(MyBarFragment(), 1)
                                    updateTabNames("Ready to Pour", "MixList")
                                }
                            } else {
                                (activity as? HomeActivity)?.navigateToExplore()
                                updateTabNames("Ready to Pour", "My Bar")

                            }
                        }
                    } else {
                        updateViewPagerFragment(MyBarFragment(), 1)
                        updateTabNames("Ready to Pour", "My Bar")
                    }

                }
            }
        }
        binding.craftViewPager.setCurrentItem(0, false)
    }

    private fun updateTabNames(firstTab: String, secondTab: String) {
        binding.readyToPourTv.text = firstTab
        binding.myBarOrStationTv.text = secondTab
    }

    private fun getMatchedMixListsFromInventory1() {
        var matchedBarsBrandRecipes: List<RecipeIDNameModel>
        val matchedBarsModel = mutableListOf<BarsModel>()
        //MixList and Starter kit
        val starterKitMixlists = mutableMapOf<String, List<RecipeModel>>()
        val normalMixlists = mutableMapOf<String, List<RecipeModel>>()

        val starterKitPlayListCategoryModels = mutableListOf<PlayListsTable>()
        val normalPlayListCategoryModels = mutableListOf<PlayListsTable>()

        // Step 1: Get curated inventory (base + mixer)
        val baseIds = AppDatabase.getDatabase(requireActivity())!!
            .userInventoryBaseDao().allCurated.map { it.fkIngredientBase }.toMutableList()
        val mixerIds = AppDatabase.getDatabase(requireActivity())!!
            .userInventoryMixerDao().allCurated.map { it.fkIngredientMixer }.toMutableList()

        // Step 2: Include children
        val baseChildIds = Constants.getChildChain(requireContext(), baseIds).map { it.id }
        val mixerChildIds = Constants.getChildChainMixer(requireContext(), mixerIds).map { it.id }

        baseIds.addAll(baseChildIds)
        mixerIds.addAll(mixerChildIds)

        val uniqueBaseIds = baseIds.toSet().toList()
        val uniqueMixerIds = mixerIds.toSet().toList()

        // Step 3: Get candidate recipe IDs
        val chunkSize = 100
        val recipeIds = uniqueBaseIds.chunked(chunkSize).flatMap { chunk ->
            AppDatabase.getDatabase(requireActivity())!!.curatedIngredientsBaseDao()
                ?.getRecipesids(chunk) ?: emptyList()
        }.toMutableSet()

        recipeIds.addAll(
            AppDatabase.getDatabase(requireActivity())!!.curatedIngredientsMixerDao()
                ?.getRecipesids(uniqueMixerIds) ?: emptyList()
        )

        // Step 4: Filter only valid recipes (all ingredients present)
        val validRecipeIds = recipeIds.filter { recipeId ->
            val baseIngredients =
                AppDatabase.getDatabase(requireActivity())!!.curatedIngredientsBaseDao()
                    ?.getAllids(recipeId)
            val mixerIngredients =
                AppDatabase.getDatabase(requireActivity())!!.curatedIngredientsMixerDao()
                    ?.getAllids(recipeId)
            baseIngredients?.all { it in uniqueBaseIds } == true && mixerIngredients?.all { it in uniqueMixerIds } == true
        }

        val recipeModels =
            AppDatabase.getDatabase(requireActivity())!!.recipeDao()?.getAllById(validRecipeIds)
                ?: emptyList()
        val recipeModelIds = recipeModels.map { it.id }.toSet()

        println("Total Matched Recipes from Inventory: ${recipeModels.size}")

        val barsBrandModel: List<BarsModel> =
            AppDatabase.getDatabase(requireActivity())!!.barsDao()!!.all

        println("getBarsBrands-> ${barsBrandModel.size}")

        barsBrandModel.forEach { bar ->
            if (bar.recipes.isNotEmpty()) {
                matchedBarsBrandRecipes = bar.recipes.filter { recipeId ->
                    recipeModelIds.contains(recipeId.id)
                }

                if (matchedBarsBrandRecipes.isNotEmpty()) {
                    matchedBarsModel.add(bar)
                    println("Matched Mixologist: ${matchedBarsModel.size} ${matchedBarsBrandRecipes.size} ${bar.name} -> ${matchedBarsBrandRecipes.map { it.name }}")
                }
            }
        }

        val mixListArray =
            AppDatabase.getDatabase(requireActivity())!!.playlistDao()?.all ?: emptyList()
        mixListArray.forEach { playlist ->
            val mixListRecipes = AppDatabase.getDatabase(requireActivity())!!.playListRecipeDao()
                ?.getAll(playlist.playListId) ?: emptyList()

            val allMatch = mixListRecipes.all { link ->
                recipeModelIds.contains(link.fkRecipeDisp)
            }

            if (allMatch && mixListRecipes.isNotEmpty()) {
                val matchedRecipes = mixListRecipes.mapNotNull { link ->
                    AppDatabase.getDatabase(requireActivity())!!.recipeDao()
                        ?.getFromId(link.fkRecipeDisp)
                }

                println("Matched MixList: ${playlist.name} -> ${matchedRecipes.map { it.name }}")

                if (playlist.starterKit == 1) {
                    starterKitMixlists[playlist.name!!] = matchedRecipes
                    starterKitPlayListCategoryModels.addAll(listOf(playlist))
                } else {
                    normalMixlists[playlist.name!!] = matchedRecipes
                    normalPlayListCategoryModels.addAll(listOf(playlist))
                }
            }
        }

        totalMixlistCount = starterKitMixlists.size + normalMixlists.size + matchedBarsModel.size
        if (mBindedService != null && mBindedService!!.btConnect) {
            if (whichDeviceSelect == Constants.IS_BARSYS_COSTER) {
                if (totalMixlistCount == 0) {
                    if (binding.readyToPourTv.text == "Ready to Pour") {
                        updateTabNames("My Bar", "Explore")
                    } else {
                        updateTabNames("Ready to Pour", "Explore")
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        getMatchedMixListsFromInventory1()
        Handler(Looper.getMainLooper()).postDelayed({
            if (mBindedService != null && mBindedService!!.btConnect) {
                if (whichDeviceSelect == Constants.IS_BARSYS_360) {
                    if (binding.myBarOrStationTv.text.toString() == resources.getString(R.string.my_bar)) {
                        updateFragments()
                    }
                } else if (whichDeviceSelect == Constants.IS_BARSYS_COSTER) {
                    if (totalMixlistCount != 0) {
                        println("connected Coaster")
                        updateViewPagerFragment(CraftFragment(), 0)
                        updateTabNames("My Bar", "MixList")
                    } else {
                        updateViewPagerFragment(CraftFragment(), 0)
                        updateTabNames("My Bar", "Explore")
                    }
                } else {
                    if (binding.myBarOrStationTv.text.toString() == resources.getString(R.string.station)) {
                        updateFragments()
                    }

                }
            } else {
                if (binding.myBarOrStationTv.text.toString() == resources.getString(R.string.station)) {
                    Handler(Looper.getMainLooper()).postDelayed({
                        updateFragments()
                    }, 500)
                } else {
                    val currentFragment = fragmentAdapter.getItem(0)
                    if (currentFragment is StationFragment) {
                        Handler(Looper.getMainLooper()).postDelayed({
                            updateFragments()
                        }, 500)
                    }
                }

            }
        }, 100)
        setBluetoothIcon()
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

    fun updateFragments() {
        isCraftScreenVisible = true

        if (mBindedService != null && mBindedService!!.btConnect) {
            if (whichDeviceSelect == Constants.IS_BARSYS_360) {
                binding.myBarOrStationTv.text = resources.getString(R.string.station)
                updateViewPagerFragment(StationFragment(), 1)
            } else {
                updateViewPagerFragment(MyBarFragment(), 1)
                binding.myBarOrStationTv.text = resources.getString(R.string.my_bar)
            }
        } else {
            updateViewPagerFragment(MyBarFragment(), 1)
            binding.myBarOrStationTv.text = resources.getString(R.string.my_bar)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        Config.hideKeyboard(requireActivity())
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

    fun updateFragment() {
        getMatchedMixListsFromInventory1()
    }
}


/*
class CraftParentCoasterFragment : Fragment() {

    private lateinit var binding: FragmentCraftParentCoasterBinding
    var totalMixlistCount: Int = 0
    private val readyToPourFragment : Fragment get ()= CraftFragment()
    private val myBarFragment: Fragment get () = MyBarFragment()
    private val stationFragment: Fragment get () = StationFragment()
    private val mixListFragment: Fragment get () = MultiMixListFragment()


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
        showFragment(readyToPourFragment, "Ready to Pour")
        init()
      }
    private fun init() {
        UAirship.shared().analytics.trackScreen(this.javaClass.simpleName)
        binding.readyToPourTv.setOnClickListener {
            if (mBindedService != null && mBindedService!!.btConnect){
                if (whichDeviceSelect == Constants.IS_BARSYS_360) {
                    showFragment(readyToPourFragment, "Ready to Pour")
                } else {
                    binding.viewLine.visibility = View.VISIBLE
                    if (totalMixlistCount != 0) {
                        if (binding.readyToPourTv.text == "Ready to Pour") {
                            showFragment(readyToPourFragment, "Ready to Pour")
                            updateTabNames("My Bar", "MixList")
                        } else {
                            showFragment(myBarFragment, "MyBar")
                            updateTabNames("Ready to Pour", "MixList")
                        }
                    } else {
                        if (binding.readyToPourTv.text == "Ready to Pour") {
                            showFragment(readyToPourFragment, "Ready to Pour")
                            updateTabNames("My Bar", "Explore")
                        } else {
                            showFragment(myBarFragment, "MyBar")
                            updateTabNames("Ready to Pour", "Explore")
                        }
                    }
                }
            }else{
                showFragment(readyToPourFragment, "Ready to Pour")
                updateTabNames("Ready to Pour", "My Bar")
            }
        }
        binding.myBarOrStationTv.setOnClickListener {
            if (mBindedService != null && mBindedService!!.btConnect){
                if (whichDeviceSelect == Constants.IS_BARSYS_360) {
                    showFragment(stationFragment, "Station")
                } else {
                    binding.viewLine.visibility = View.VISIBLE
                    if (totalMixlistCount != 0) {
                    if (binding.myBarOrStationTv.text == "MixList") {
                        showFragment(mixListFragment, "MixList")
                        updateTabNames("Ready to Pour", "My Bar")
                    } else {
                        showFragment(myBarFragment, "MyBar")
                        updateTabNames("Ready to Pour", "MixList")
                    }
                }else{
                    (activity as? HomeActivity)?.navigateToExplore()
                    updateTabNames("Ready to Pour", "My Bar")

                }
                }
            }else{
                showFragment(myBarFragment, "MyBar")
                updateTabNames("Ready to Pour", "My Bar")
            }

        }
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

    }
    private fun showFragment(fragment: Fragment, tag: String) {
        val ft = childFragmentManager.beginTransaction()
        childFragmentManager.fragments.forEach { if (it.isAdded && it.tag != tag) ft.hide(it) }
        if (!fragment.isAdded) ft.add(R.id.fragment_container, fragment, tag)
        else ft.show(fragment)
        ft.setReorderingAllowed(true).commit()
    }
    private fun updateTabNames(firstTab: String, secondTab: String) {
        binding.readyToPourTv.text = firstTab
        binding.myBarOrStationTv.text = secondTab
    }
    override fun onDestroyView() {
        super.onDestroyView()
        Config.hideKeyboard(requireActivity())
    }
    override fun onResume() {
        super.onResume()

        getMatchedMixListsFromInventory1()
        Handler(Looper.getMainLooper()).postDelayed({
            if (mBindedService != null && mBindedService!!.btConnect) {
                if (whichDeviceSelect == Constants.IS_BARSYS_360) {
                    if (binding.myBarOrStationTv.text.toString() == resources.getString(R.string.my_bar)
                    ) {
                        updateFragments()
                    }
                }
                else if (whichDeviceSelect == Constants.IS_BARSYS_COSTER){
                    if (totalMixlistCount!=0){
                        println("connected Coaster")
                        showFragment(readyToPourFragment, "Ready to Pour")
                        updateTabNames("My Bar", "MixList")
                    }else{
                        showFragment(readyToPourFragment, "Ready to Pour")
                        updateTabNames("My Bar", "Explore")
                    }
                }else {
                    if (binding.myBarOrStationTv.text.toString() == resources.getString(R.string.station)
                    ) {
                        updateFragments()
                    }

                }
            } else {
                if (binding.myBarOrStationTv.text.toString() == resources.getString(R.string.station)
                ) {
                    Handler(Looper.getMainLooper()).postDelayed({
                        updateFragments()
                    }, 500)
                } else {
                    val currentFragment = childFragmentManager.findFragmentById(R.id.fragment_container)
                    if (currentFragment is StationFragment) {
                        Handler(Looper.getMainLooper()).postDelayed({
                            updateFragments()
                        }, 500)
                    }
                }

            }
        }, 100)
        setBluetoothIcon()
        init() }
    fun updateFragments() {
        isCraftScreenVisible = true

        if (mBindedService != null && mBindedService!!.btConnect) {
            if (whichDeviceSelect == Constants.IS_BARSYS_360) {
                binding.myBarOrStationTv.text = resources.getString(R.string.station)
                showFragment(stationFragment, "Station")
            } else {
                showFragment(myBarFragment, "My Bar")
                binding.myBarOrStationTv.text = resources.getString(R.string.my_bar)
            }
        } else {
            showFragment(myBarFragment, "My Bar")
            binding.myBarOrStationTv.text = resources.getString(R.string.my_bar)
        }
    }
    fun updateStationScreenData() {
        val currentFragment = childFragmentManager.findFragmentById(R.id.fragment_container)
        if (currentFragment is StationFragment) {
            currentFragment.updateStationData()
        }

        isCraftScreenVisible = true
        val currentFragment2 = childFragmentManager.findFragmentById(R.id.fragment_container)
        if (currentFragment2 is CraftFragment) {
            currentFragment2.updateAdapter()
        }
    }
    fun setBluetoothIcon() {
        if (mBindedService != null && mBindedService!!.btConnect && whichDeviceSelect != -1) {
            binding.bluetoothImg.setImageDrawable(ContextCompat.getDrawable(requireContext(),R.drawable.bluetooth_enable))
        } else {
            binding.bluetoothImg.setImageDrawable(ContextCompat.getDrawable(requireContext(), R.drawable.bluetooth_disable))
        }
    }
    fun updateCraftScreen(recipeId: Int, isLikeByYou: Int?) {
        val currentFragment =childFragmentManager.findFragmentById(R.id.fragment_container)
        if (currentFragment is CraftFragment) {
            if (isLikeByYou != null) {
                currentFragment.updateList(recipeId, isLikeByYou)
            } else if (recipeId == -1) {
                currentFragment.updateAdapter()
            }
        }
    }
    fun updateMyBarScreen() {
        val currentFragment = childFragmentManager.findFragmentById(R.id.fragment_container)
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

    private fun getMatchedMixListsFromInventory1() {
        var matchedBarsBrandRecipes: List<RecipeIDNameModel> = listOf()
        val matchedBarsModel=mutableListOf<BarsModel>()
        //MixList and Starter kit
        val starterKitMixlists = mutableMapOf<String, List<RecipeModel>>()
        val normalMixlists = mutableMapOf<String, List<RecipeModel>>()

        val starterKitPlayListCategoryModels = mutableListOf<PlayListsTable>()
        val normalPlayListCategoryModels = mutableListOf<PlayListsTable>()

        val mixListDetailsList = mutableListOf<RecipeModel>()
        val multipleMixlist = mutableListOf<PlayListsTable>()


        // Step 1: Get curated inventory (base + mixer)
        val baseIds = AppDatabase.getDatabase(requireActivity())!!.userInventoryBaseDao().allCurated.map { it.fkIngredientBase }.toMutableList()
        val mixerIds = AppDatabase.getDatabase(requireActivity())!!.userInventoryMixerDao().allCurated.map { it.fkIngredientMixer }.toMutableList()

        // Step 2: Include children
        val baseChildIds = Constants.getChildChain(requireContext(), baseIds).map { it.id }
        val mixerChildIds = Constants.getChildChainMixer(requireContext(), mixerIds).map { it.id }

        baseIds.addAll(baseChildIds)
        mixerIds.addAll(mixerChildIds)

        val uniqueBaseIds = baseIds.toSet().toList()
        val uniqueMixerIds = mixerIds.toSet().toList()

        // Step 3: Get candidate recipe IDs
        val chunkSize = 100
        val recipeIds = uniqueBaseIds.chunked(chunkSize).flatMap { chunk ->
            AppDatabase.getDatabase(requireActivity())!!.curatedIngredientsBaseDao()?.getRecipesids(chunk) ?: emptyList()
        }.toMutableSet()

        recipeIds.addAll(
            AppDatabase.getDatabase(requireActivity())!!.curatedIngredientsMixerDao()?.getRecipesids(uniqueMixerIds) ?: emptyList()
        )

        // Step 4: Filter only valid recipes (all ingredients present)
        val validRecipeIds = recipeIds.filter { recipeId ->
            val baseIngredients = AppDatabase.getDatabase(requireActivity())!!.curatedIngredientsBaseDao()?.getAllids(recipeId)
            val mixerIngredients = AppDatabase.getDatabase(requireActivity())!!.curatedIngredientsMixerDao()?.getAllids(recipeId)
            baseIngredients?.all { it in uniqueBaseIds } == true && mixerIngredients?.all { it in uniqueMixerIds } == true
        }

        val recipeModels = AppDatabase.getDatabase(requireActivity())!!.recipeDao()?.getAllById(validRecipeIds) ?: emptyList()
        val recipeModelIds = recipeModels.map { it.id }.toSet()

        println("Total Matched Recipes from Inventory: ${recipeModels.size}")

        val barsBrandModel: List<BarsModel> = AppDatabase.getDatabase(requireActivity())!!.barsDao()!!.all

        println("getBarsBrands-> ${barsBrandModel.size}")

        barsBrandModel.forEach { bar ->
            if (bar.recipes.isNotEmpty()) {
                matchedBarsBrandRecipes = bar.recipes.filter { recipeId ->
                    recipeModelIds.contains(recipeId.id)
                }

                if (matchedBarsBrandRecipes.isNotEmpty()) {
                    matchedBarsModel.add(bar)
                    println("Matched Mixologist: ${matchedBarsModel.size} ${matchedBarsBrandRecipes.size} ${bar.name} -> ${matchedBarsBrandRecipes.map { it.name }}")
                }
            }
        }

        val mixListArray = AppDatabase.getDatabase(requireActivity())!!.playlistDao()?.all ?: emptyList()
        mixListArray.forEach { playlist ->
            val mixListRecipes = AppDatabase.getDatabase(requireActivity())!!.playListRecipeDao()?.getAll(playlist.playListId) ?: emptyList()

            val allMatch = mixListRecipes.all { link ->
                recipeModelIds.contains(link.fkRecipeDisp)
            }

            if (allMatch && mixListRecipes.isNotEmpty()) {
                val matchedRecipes = mixListRecipes.mapNotNull { link ->
                    AppDatabase.getDatabase(requireActivity())!!.recipeDao()?.getFromId(link.fkRecipeDisp)
                }

                println("Matched MixList: ${playlist.name} -> ${matchedRecipes.map { it.name }}")

                if (playlist.starterKit == 1) {
                    starterKitMixlists[playlist.name!!] = matchedRecipes
                    starterKitPlayListCategoryModels.addAll(listOf(playlist))
                } else {
                    normalMixlists[playlist.name!!] = matchedRecipes
                    normalPlayListCategoryModels.addAll(listOf(playlist))
                }
            }
        }

         totalMixlistCount = starterKitMixlists.size + normalMixlists.size + matchedBarsModel.size

        starterKitMixlists.values.forEach { mixListDetailsList.addAll(it) }
        normalMixlists.values.forEach { mixListDetailsList.addAll(it) }

        multipleMixlist.addAll(starterKitPlayListCategoryModels)
        multipleMixlist.addAll(normalPlayListCategoryModels)
    }
}*/