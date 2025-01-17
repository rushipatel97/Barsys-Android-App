package com.app.barsys.fragments

import android.os.Bundle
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
import com.app.barsys.adapter.AddLiquorMixerAdapter
import com.app.barsys.adapter.AllMixListAdapter
import com.app.barsys.adapter.RecipeAdapter
import com.app.barsys.application.BarsysApplication
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.database.AppDatabase
import com.app.barsys.database.PlayListsTable
import com.app.barsys.models.LiquorAndMixerItemModel
import com.app.barsys.models.RecipeModel
import com.app.barsys.utils.AnalyticsEvent
import com.app.barsys.utils.Config
import com.app.barsys.utils.Constants

class SearchFragment : Fragment() {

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
            override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {

            }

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
                Log.e("TAG", "onTextChanged: "+which )
                searchFilter(which, p0.toString(), 0)
            }

            override fun afterTextChanged(p0: Editable?) {
            }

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

                val layoutManager = recyclerView.layoutManager as LinearLayoutManager
                val lastVisibleItemPosition = layoutManager.findLastVisibleItemPosition()
                val totalItemCount = layoutManager.itemCount

                noDataFoundTv.visibility = View.GONE

                // Check if the last visible item is the last item in the list
                if (lastVisibleItemPosition == totalItemCount - 1) {

                    totalItems = totalItemCount
                    loading = false

                    offset += 50

                    searchFilter(which, searchEditText.text.toString().trim(), offset)

                }
            }
        })

    }

    private fun resetData() {
        totalItems = 0
        offset = 0
        loading = false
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
                textView1.setTextColor(resources.getColor(R.color.like_color))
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
                searchEditText.setText("")
                view2.visibility = View.VISIBLE
                textView2.setTextColor(resources.getColor(R.color.like_color))

                playListCategoryModels =
                    (AppDatabase.getDatabase(requireActivity())
                        ?.playlistDao()?.all as ArrayList<PlayListsTable>?)!!

                filterPlayListCategoryModels.addAll(playListCategoryModels)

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
        if (BarsysApplication.whichDeviceSelect == Constants.IS_BARSYS_360) {
            mainBGLayout.setBackgroundDrawable(requireContext().resources.getDrawable(R.drawable.barsys_360_main_bg))
        } else {
            mainBGLayout.setBackgroundDrawable(requireContext().resources.getDrawable(R.drawable.barsys_coaster_main_bg))
        }
    }

    fun searchFilter(which: Int, searchTerm: String, offset: Int) {
        Log.e("TAG", "searchFilter: which="+which )
        if (which == 1) {
            if (searchTerm.isEmpty()) {
                recipes = AppDatabase.getDatabase(requireActivity())?.recipeDao()
                    ?.getAllSearchWithIngredient("", offset) as ArrayList<RecipeModel>
            } else {
                recipes = AppDatabase.getDatabase(requireActivity())?.recipeDao()
                    ?.getAllSearchWithIngredient("%$searchTerm%", offset) as ArrayList<RecipeModel>
            }

            filterRecipes.addAll(recipes)
            if (filterRecipes.isEmpty()) {
                Log.e("TAG", "called2" )
                noDataFoundTv.visibility = View.VISIBLE
            } else {
                noDataFoundTv.visibility = View.GONE
            }
            if (this::readyAdapter.isInitialized) {
                readyAdapter.notifyDataSetChanged()
            }
        } else if (which == 2) {
            filterPlayListCategoryModels.clear()
            for (lm in playListCategoryModels) {
                if (lm.name?.contains(searchTerm, true) == true) {
                    filterPlayListCategoryModels.add(lm)
                }
            }
            Log.e("TAG", "called 3="+filterPlayListCategoryModels.size)
            if (filterPlayListCategoryModels.isEmpty()) {
                noDataFoundTv.visibility = View.VISIBLE
            } else {
                noDataFoundTv.visibility = View.GONE
            }
            Log.e("TAG", "searchFilter: "+filterPlayListCategoryModels.size )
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
                if (searchTerm.isEmpty()) {
                    recipes = AppDatabase.getDatabase(requireActivity())?.recipeDao()
                        ?.getAllSearchWithIngredient("", 0) as ArrayList<RecipeModel>
                } else {
                    recipes = AppDatabase.getDatabase(requireActivity())?.recipeDao()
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
}