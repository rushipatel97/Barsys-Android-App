package com.app.barsys.utils

import android.content.Context
import android.graphics.Rect
import android.util.Log
import android.view.View
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.baseclass.BaseActivity.Companion.isCountIngredientApiCall
import com.app.barsys.baseclass.BaseActivity.Companion.isCountPostApiCall
import com.app.barsys.baseclass.BaseActivity.Companion.isCountRecipeApiCall
import com.app.barsys.database.AppDatabase
import com.app.barsys.database.AppDatabase.Companion.getDatabase
import com.app.barsys.database.GarnishTable
import com.app.barsys.database.IngredientsTable
import com.app.barsys.database.MixersTable
import com.app.barsys.database.PlayListsTable
import com.app.barsys.database.UserPlayListsTable
import com.app.barsys.models.BlogsModel
import com.app.barsys.models.IngredientCountModel
import com.app.barsys.models.IngredientViewListModel
import com.app.barsys.models.LiquorAndMixerItemModel
import com.app.barsys.models.PostCountListModel
import com.app.barsys.models.PostCountModel
import com.app.barsys.models.RecipeCountModel
import com.app.barsys.models.RecipeModel
import com.app.barsys.models.UserRecipeModel
import com.app.barsys.models.ViewListModel
import com.app.barsys.utils.Config.Companion.getPrefInt
import com.app.barsys.utils.Constants.IngredientViewList
import com.app.barsys.utils.Constants.PostViewList
import com.app.barsys.utils.Constants.ViewListForRecipe
import com.app.barsys.utils.Constants.maxCountIngredient
import com.app.barsys.utils.Constants.maxCountPost
import com.app.barsys.utils.Constants.maxCountRecipe
import com.app.barsys.utils.Constants.userId

class AnalyticsEvent {
    var isLayout1Show = false
    var isLayout2Show = false
    var isLayout3Show = false
    var isLayout4Show = false
    var isLayoutOneShow = false
    var isLayoutTwoShow = false
    var isLayoutFiveShow = false
    var isPopularBlogShow = false
    var isBlogPostShow = false
    var isFeatureBlogShow = false
    var isPopularCocktailsShow = false
    var isCrowdFavoriteCocktailsShow = false
    var isStrongCocktailsShow = false
    var isFeaturedAlternativeShow = false
    var isViewOneShow = false
    var isViewOneShowLiqour = false
    var isViewTwoShow = false
    var isViewTwoShowLiqour = false
    var isViewThreeShow = false
    var isViewThreeShowLiqour = false
    var isViewFourShow = false
    var isViewFourShowLiqour = false
    var isViewFiveShow = false
    var isViewFiveShowLiqour = false

    fun setRecipeCountFromRecyclerView(
        recyclerView: RecyclerView,
        context: Context,
        recipeModels: List<RecipeModel>,
        layoutManager: LinearLayoutManager
    ) {
        if (Config.getPrefString(Constants.authToken).isNullOrEmpty()) {
            return
        }

        var lastDisplayedItemPosition = RecyclerView.NO_POSITION
        val displayItemList = mutableListOf<Int>()
        var lastDx = 0

        recyclerView.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)
                val firstVisibleItemPosition = layoutManager.findFirstVisibleItemPosition()
                val lastVisibleItemPosition = layoutManager.findLastVisibleItemPosition()

                if (firstVisibleItemPosition != RecyclerView.NO_POSITION && lastVisibleItemPosition != RecyclerView.NO_POSITION) {
                    val totalVisibleItems = lastVisibleItemPosition - firstVisibleItemPosition + 1
                    val currentDisplayedItemPosition = if (firstVisibleItemPosition <= 1) {
                        (firstVisibleItemPosition + lastVisibleItemPosition) / 2
                    } else {
                        firstVisibleItemPosition + (totalVisibleItems / 2)
                    }

                    if (currentDisplayedItemPosition != lastDisplayedItemPosition) {
                        lastDisplayedItemPosition = currentDisplayedItemPosition
                        val name = recipeModels[currentDisplayedItemPosition].name
                        val id = recipeModels[currentDisplayedItemPosition].id

                        if (!displayItemList.contains(id)) {
                            displayItemList.add(id)
                            setRecipeCountIntoDataBase(context, id)
                            Log.e("viewCount", "name: $name")
                        }

                        if (dx > 0 && lastDx <= 0) {
                            displayItemList.clear()
                        } else if (dx < 0 && lastDx >= 0) {
                            displayItemList.clear()
                        }

                        lastDx = dx
                    }
                }
            }
        })
    }

    fun setRecipeCountInCurrentPositionHorizontalView(
        recyclerView: RecyclerView, recipeModels: List<RecipeModel>, context: Context
    ) {
        if (Config.getPrefString(Constants.authToken).isNullOrEmpty()) {
            return
        }

        val linearLayoutManager = recyclerView.layoutManager as LinearLayoutManager
        val firstVisibleItemPosition = linearLayoutManager.findFirstVisibleItemPosition()
        val lastVisibleItemPosition = linearLayoutManager.findLastVisibleItemPosition()
        val totalVisibleItems = lastVisibleItemPosition - firstVisibleItemPosition + 1
        val currentDisplayedItemPosition: Int

        if (firstVisibleItemPosition <= 1) {
            currentDisplayedItemPosition = (firstVisibleItemPosition + lastVisibleItemPosition) / 2
        } else {
            currentDisplayedItemPosition = firstVisibleItemPosition + (totalVisibleItems / 2)
        }

        val id = recipeModels[currentDisplayedItemPosition].id
        Log.e("viewCount", "name: " + recipeModels[currentDisplayedItemPosition].name)
        setRecipeCountIntoDataBase(context, id)
    }

    fun setRecipeCountInCurrentPositionGridView(
        context: Context, recipeModels: List<RecipeModel>, layoutManager: LinearLayoutManager
    ) {
        if (Config.getPrefString(Constants.authToken).isNullOrEmpty()) {
            return
        }

        val firstVisibleItemPosition = layoutManager.findFirstVisibleItemPosition()
        val lastVisibleItemPosition = layoutManager.findLastVisibleItemPosition()

        if (firstVisibleItemPosition != RecyclerView.NO_POSITION && lastVisibleItemPosition != RecyclerView.NO_POSITION) {
            for (currentDisplayedItemPosition in firstVisibleItemPosition..lastVisibleItemPosition) {
                val name = recipeModels[currentDisplayedItemPosition].name
                val id = recipeModels[currentDisplayedItemPosition].id
                setRecipeCountIntoDataBase(context, id)
                Log.e("viewCount", "name: $name")
            }
        }
    }

    fun setCountIngredientCurrentPositionGridView(
        context: Context,
        baseList: List<IngredientsTable>?,
        mixersList: List<MixersTable>?,
        garnishList: List<GarnishTable>?,
        layoutManager: LinearLayoutManager
    ) {
        if (Config.getPrefString(Constants.authToken).isNullOrEmpty()) {
            return
        }

        val firstVisibleItemPosition = layoutManager.findFirstVisibleItemPosition()
        val lastVisibleItemPosition = layoutManager.findLastVisibleItemPosition()

        if (firstVisibleItemPosition != RecyclerView.NO_POSITION && lastVisibleItemPosition != RecyclerView.NO_POSITION) {
            for (currentDisplayedItemPosition in firstVisibleItemPosition..lastVisibleItemPosition) {
                var name = ""
                var id = 0
                var whichType = 0
                when {
                    baseList != null && baseList.isNotEmpty() -> {
                        name = baseList[currentDisplayedItemPosition].name
                        id = baseList[currentDisplayedItemPosition].id
                        whichType = 0
                    }

                    mixersList != null && mixersList.isNotEmpty() -> {
                        name = mixersList[currentDisplayedItemPosition].name
                        id = mixersList[currentDisplayedItemPosition].id
                        whichType = 1
                    }

                    garnishList != null && garnishList.isNotEmpty() -> {
                        name = garnishList[currentDisplayedItemPosition].name
                        id = garnishList[currentDisplayedItemPosition].id
                        whichType = 2
                    }
                }
                setIngredientCountIntoDataBase(context, id, whichType)
                Log.e("ingredientCount", "name: $name")
            }
        }
    }

    fun setCountPostCurrentPositionGridView(
        context: Context, blogList: List<BlogsModel>?, playList: List<PlayListsTable>?,
        //categoryPlayList: List<CategoryPlayListsTable>?,
        layoutManager: LinearLayoutManager
    ) {
        if (Config.getPrefString(Constants.authToken).isNullOrEmpty()) {
            return
        }

        val firstVisibleItemPosition = layoutManager.findFirstVisibleItemPosition()
        val lastVisibleItemPosition = layoutManager.findLastVisibleItemPosition()

        if (firstVisibleItemPosition != RecyclerView.NO_POSITION && lastVisibleItemPosition != RecyclerView.NO_POSITION) {
            for (currentDisplayedItemPosition in firstVisibleItemPosition..lastVisibleItemPosition) {
                var name = ""
                var id = 0
                var whichType = 0

                when {
                    blogList != null && blogList.isNotEmpty() -> {
                        name = blogList[currentDisplayedItemPosition].title!!
                        id = blogList[currentDisplayedItemPosition].id
                        whichType = 0
                    }

                    playList != null && playList.isNotEmpty() -> {
                        name = playList[currentDisplayedItemPosition].name!!
                        id = playList[currentDisplayedItemPosition].playListId
                        whichType = 1
                    }/*categoryPlayList != null && categoryPlayList.isNotEmpty() -> {
                        name = categoryPlayList[currentDisplayedItemPosition].playListName
                        id = categoryPlayList[currentDisplayedItemPosition].playListId
                        whichType = 1
                    }*/
                }

                setNewsPlayListCountIntoDataBase(context, id, whichType)
                Log.e("newsCount", "name: $name")
            }
        }
    }

    fun setRecipeCountFromVerticalRecyclerView(
        recyclerView: RecyclerView,
        context: Context,
        recipeModels: List<RecipeModel>,
        layoutManager: LinearLayoutManager
    ) {
        if (Config.getPrefString(Constants.authToken).isNullOrEmpty()) {
            return
        }

        val lastDisplayedItemPosition =
            intArrayOf(RecyclerView.NO_POSITION, RecyclerView.NO_POSITION)
        val displayItemList = ArrayList<Int>()
        val lastDy = intArrayOf(0)

        recyclerView.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)
                val firstVisibleItemPosition = layoutManager.findFirstVisibleItemPosition()
                val lastVisibleItemPosition = layoutManager.findLastVisibleItemPosition()

                if (firstVisibleItemPosition != RecyclerView.NO_POSITION && lastVisibleItemPosition != RecyclerView.NO_POSITION) {
                    for (currentDisplayedItemPosition in firstVisibleItemPosition..lastVisibleItemPosition) {
                        if (currentDisplayedItemPosition != lastDisplayedItemPosition[0]) {
                            var name = ""
                            lastDisplayedItemPosition[0] = currentDisplayedItemPosition
                            name = recipeModels[currentDisplayedItemPosition].name
                            val id = recipeModels[currentDisplayedItemPosition].id

                            if (!displayItemList.contains(id)) {
                                displayItemList.add(id)
                                setRecipeCountIntoDataBase(context, id)
                                Log.e("viewCount", "name: $name")
                            }
                            if (dy > 0 && lastDy[0] <= 0) {
                                displayItemList.clear()
                            } else if (dy < 0 && lastDy[0] >= 0) {
                                displayItemList.clear()
                            }

                            lastDy[0] = dy
                        }
                    }
                }
            }
        })
    }

    fun setCustomRecipeCountFromVerticalRecyclerView(
        recyclerView: RecyclerView,
        context: Context,
        recipeModels: List<UserRecipeModel>,
        layoutManager: LinearLayoutManager
    ) {
        if (Config.getPrefString(Constants.authToken).isNullOrEmpty()) {
            return
        }

        val lastDisplayedItemPosition =
            intArrayOf(RecyclerView.NO_POSITION, RecyclerView.NO_POSITION)
        val displayItemList = ArrayList<Int>()
        val lastDy = intArrayOf(0)

        recyclerView.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)
                val firstVisibleItemPosition = layoutManager.findFirstVisibleItemPosition()
                val lastVisibleItemPosition = layoutManager.findLastVisibleItemPosition()

                if (firstVisibleItemPosition != RecyclerView.NO_POSITION && lastVisibleItemPosition != RecyclerView.NO_POSITION) {
                    for (currentDisplayedItemPosition in firstVisibleItemPosition..lastVisibleItemPosition) {
                        if (currentDisplayedItemPosition != lastDisplayedItemPosition[0]) {
                            var name = ""
                            lastDisplayedItemPosition[0] = currentDisplayedItemPosition
                            name = recipeModels[currentDisplayedItemPosition].name
                            val id = recipeModels[currentDisplayedItemPosition].id

                            if (!displayItemList.contains(id)) {
                                displayItemList.add(id)
                                setRecipeCountIntoDataBase(context, id, true)
                                Log.e("viewCount", "name: $name")
                            }
                            if (dy > 0 && lastDy[0] <= 0) {
                                displayItemList.clear()
                            } else if (dy < 0 && lastDy[0] >= 0) {
                                displayItemList.clear()
                            }

                            lastDy[0] = dy
                        }
                    }
                }
            }
        })
    }

    fun setIngredientCountFromVerticalRecyclerView(
        recyclerView: RecyclerView,
        context: Context,
        baseList: List<LiquorAndMixerItemModel>?,
        mixersList: List<LiquorAndMixerItemModel>?,
        garnishList: List<LiquorAndMixerItemModel>?,
        layoutManager: LinearLayoutManager
    ) {
        if (Config.getPrefString(Constants.authToken).isNullOrEmpty()) {
            return
        }

        var lastDisplayedItemPosition = RecyclerView.NO_POSITION
        val displayItemList = mutableListOf<Int>()
        var lastDy = 0

        recyclerView.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)

                val firstVisibleItemPosition = layoutManager.findFirstVisibleItemPosition()
                val lastVisibleItemPosition = layoutManager.findLastVisibleItemPosition()

                if (firstVisibleItemPosition != RecyclerView.NO_POSITION && lastVisibleItemPosition != RecyclerView.NO_POSITION) {
                    for (currentDisplayedItemPosition in firstVisibleItemPosition..lastVisibleItemPosition) {
                        if (currentDisplayedItemPosition != lastDisplayedItemPosition) {
                            var name = ""
                            lastDisplayedItemPosition = currentDisplayedItemPosition
                            var id = 0
                            var whichType = 0

                            when {
                                baseList != null && baseList.isNotEmpty() -> {
                                    name = baseList[currentDisplayedItemPosition].title!!
                                    id = baseList[currentDisplayedItemPosition].id
                                    whichType = 0
                                }

                                mixersList != null && mixersList.isNotEmpty() -> {
                                    name = mixersList[currentDisplayedItemPosition].title!!
                                    id = mixersList[currentDisplayedItemPosition].id
                                    whichType = 1
                                }

                                garnishList != null && garnishList.isNotEmpty() -> {
                                    name = garnishList[currentDisplayedItemPosition].title!!
                                    id = garnishList[currentDisplayedItemPosition].id
                                    whichType = 2
                                }
                            }

                            if (!displayItemList.contains(id)) {
                                displayItemList.add(id)
                                setIngredientCountIntoDataBase(context, id, whichType)
                                Log.e("ingredientCount", "name: $name")
                            }

                            if (dy > 0 && lastDy <= 0) {
                                displayItemList.clear()
                            } else if (dy < 0 && lastDy >= 0) {
                                displayItemList.clear()
                            }

                            lastDy = dy
                        }
                    }
                }
            }
        })
    }

    fun setStationIngredientCountFromVerticalRecyclerView(
        recyclerView: RecyclerView,
        context: Context,
        baseList: List<LiquorAndMixerItemModel>?,
        layoutManager: LinearLayoutManager
    ) {
        if (Config.getPrefString(Constants.authToken).isNullOrEmpty()) {
            return
        }

        var lastDisplayedItemPosition = RecyclerView.NO_POSITION
        val displayItemList = mutableListOf<Int>()
        var lastDy = 0

        recyclerView.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)

                val firstVisibleItemPosition = layoutManager.findFirstVisibleItemPosition()
                val lastVisibleItemPosition = layoutManager.findLastVisibleItemPosition()

                if (firstVisibleItemPosition != RecyclerView.NO_POSITION && lastVisibleItemPosition != RecyclerView.NO_POSITION) {
                    for (currentDisplayedItemPosition in firstVisibleItemPosition..lastVisibleItemPosition) {
                        if (currentDisplayedItemPosition != lastDisplayedItemPosition) {
                            var name = ""
                            lastDisplayedItemPosition = currentDisplayedItemPosition
                            var id = 0
                            var whichType = 0

                            when {
                                baseList != null && baseList.isNotEmpty() -> {

                                    name = baseList[currentDisplayedItemPosition].title!!
                                    id = baseList[currentDisplayedItemPosition].id

                                    var itemName =
                                        AppDatabase.getDatabase(context)!!.ingredientsDao()!!
                                            .getName(id)
                                    if (itemName.isNullOrEmpty() || !itemName.equals(name, true)) {
                                        whichType = 1
                                    } else {
                                        whichType = 0
                                    }

                                }
                            }

                            if (!displayItemList.contains(id)) {
                                displayItemList.add(id)
                                setIngredientCountIntoDataBase(context, id, whichType)
                                Log.e("ingredientCount", "name: $name")
                            }

                            if (dy > 0 && lastDy <= 0) {
                                displayItemList.clear()
                            } else if (dy < 0 && lastDy >= 0) {
                                displayItemList.clear()
                            }

                            lastDy = dy
                        }
                    }
                }
            }
        })
    }

    fun setRecipeCountFromRecyclerGridView(
        recyclerView: RecyclerView,
        context: Context,
        recipeModels: List<RecipeModel>,
        layoutManager: LinearLayoutManager
    ) {
        if (Config.getPrefString(Constants.authToken).isNullOrEmpty()) {
            return
        }

        var lastDisplayedItemPosition = arrayOf(RecyclerView.NO_POSITION, RecyclerView.NO_POSITION)
        val displayItemList = mutableListOf<Int>()
        var lastDx = 0

        recyclerView.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)

                val firstVisibleItemPosition = layoutManager.findFirstVisibleItemPosition()
                val lastVisibleItemPosition = layoutManager.findLastVisibleItemPosition()

                if (firstVisibleItemPosition != RecyclerView.NO_POSITION && lastVisibleItemPosition != RecyclerView.NO_POSITION) {
                    for (currentDisplayedItemPosition in firstVisibleItemPosition..lastVisibleItemPosition) {
                        if (currentDisplayedItemPosition != lastDisplayedItemPosition[0]) {
                            lastDisplayedItemPosition[0] = currentDisplayedItemPosition
                            val name = recipeModels[currentDisplayedItemPosition].name
                            val id = recipeModels[currentDisplayedItemPosition].id

                            if (!displayItemList.contains(id)) {
                                displayItemList.add(id)
                                setRecipeCountIntoDataBase(context, id)
                                Log.e("viewCount", "name: $name")
                            }

                            if (dx > 0 && lastDx < 0 || dx < 0 && lastDx > 0) {
                                displayItemList.clear()
                            }

                            lastDx = dx
                        }
                    }
                }
            }
        })
    }

    fun setIngredientCountFromRecyclerGridView(
        recyclerView: RecyclerView,
        context: Context,
        baseList: List<IngredientsTable>?,
        mixersList: List<MixersTable>?,
        garnishList: List<GarnishTable>?,
        layoutManager: LinearLayoutManager
    ) {
        if (Config.getPrefString(Constants.authToken).isNullOrEmpty()) {
            return
        }

        var lastDisplayedItemPosition = arrayOf(RecyclerView.NO_POSITION, RecyclerView.NO_POSITION)
        val displayItemList = arrayListOf<Int>()
        var lastDx = 0

        recyclerView.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)
                val firstVisibleItemPosition = layoutManager.findFirstVisibleItemPosition()
                val lastVisibleItemPosition = layoutManager.findLastVisibleItemPosition()

                if (firstVisibleItemPosition != RecyclerView.NO_POSITION && lastVisibleItemPosition != RecyclerView.NO_POSITION) {
                    for (currentDisplayedItemPosition in firstVisibleItemPosition..lastVisibleItemPosition) {
                        if (currentDisplayedItemPosition != lastDisplayedItemPosition[0]) {
                            var name = ""
                            lastDisplayedItemPosition[0] = currentDisplayedItemPosition
                            var id = 0
                            var whichType = 0
                            when {
                                baseList != null && baseList.isNotEmpty() -> {
                                    name = baseList[currentDisplayedItemPosition].name
                                    id = baseList[currentDisplayedItemPosition].id
                                    whichType = 0
                                }

                                mixersList != null && mixersList.isNotEmpty() -> {
                                    name = mixersList[currentDisplayedItemPosition].name
                                    id = mixersList[currentDisplayedItemPosition].id
                                    whichType = 1
                                }

                                garnishList != null && garnishList.isNotEmpty() -> {
                                    name = garnishList[currentDisplayedItemPosition].name
                                    id = garnishList[currentDisplayedItemPosition].id
                                    whichType = 2
                                }
                            }
                            if (!displayItemList.contains(id)) {
                                displayItemList.add(id)
                                setIngredientCountIntoDataBase(context, id, whichType)
                                Log.e("ingredientCount", "name: $name")
                            }
                            if (dx > 0 && lastDx < 0) {
                                displayItemList.clear()
                                Log.e("ScrollChange", "down: ")
                            } else if (dx < 0 && lastDx > 0) {
                                displayItemList.clear()
                                Log.e("ScrollChange", "up: ")
                            }

                            lastDx = dx
                        }
                    }
                }
            }
        })
    }

    fun setPostCountFromVerticalRecyclerView(
        recyclerView: RecyclerView,
        context: Context,
        blogList: List<BlogsModel>?,
        playList: List<PlayListsTable>?,
        // categoryPlayList: List<CategoryPlayListsTable>?,
        layoutManager: LinearLayoutManager
    ) {
        if (Config.getPrefString(Constants.authToken).isNullOrEmpty()) {
            return
        }

        var lastDisplayedItemPosition = arrayOf(RecyclerView.NO_POSITION, RecyclerView.NO_POSITION)
        val displayItemList = mutableListOf<Int>()
        var lastDy = 0

        recyclerView.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)

                val firstVisibleItemPosition = layoutManager.findFirstVisibleItemPosition()
                val lastVisibleItemPosition = layoutManager.findLastVisibleItemPosition()

                if (firstVisibleItemPosition != RecyclerView.NO_POSITION && lastVisibleItemPosition != RecyclerView.NO_POSITION) {
                    for (currentDisplayedItemPosition in firstVisibleItemPosition..lastVisibleItemPosition) {
                        if (currentDisplayedItemPosition != lastDisplayedItemPosition[0]) {
                            var name = ""
                            lastDisplayedItemPosition[0] = currentDisplayedItemPosition
                            var id = 0
                            var whichType = 0

                            when {
                                blogList != null && blogList.isNotEmpty() -> {
                                    name = blogList[currentDisplayedItemPosition].title!!
                                    id = blogList[currentDisplayedItemPosition].id
                                    whichType = 0
                                }

                                playList != null && playList.isNotEmpty() -> {
                                    name = playList[currentDisplayedItemPosition].name!!
                                    id = playList[currentDisplayedItemPosition].playListId
                                    whichType = 1
                                }/*categoryPlayList != null && categoryPlayList.isNotEmpty() -> {
                                    name = categoryPlayList[currentDisplayedItemPosition].playListName
                                    id = categoryPlayList[currentDisplayedItemPosition].playListId
                                    whichType = 1
                                }*/
                            }

                            if (!displayItemList.contains(id)) {
                                displayItemList.add(id)
                                setNewsPlayListCountIntoDataBase(context, id, whichType)
                                Log.e("newsCount", "name: $name")
                            }

                            if (dy > 0 && lastDy <= 0) {
                                displayItemList.clear()
                            } else if (dy < 0 && lastDy >= 0) {
                                displayItemList.clear()
                            }

                            lastDy = dy
                        }
                    }
                }
            }
        })
    }

    fun setCustomPostCountFromVerticalRecyclerView(
        recyclerView: RecyclerView,
        context: Context,
        blogList: List<BlogsModel>?,
        playList: List<UserPlayListsTable>?,
        // categoryPlayList: List<CategoryPlayListsTable>?,
        layoutManager: LinearLayoutManager
    ) {
        if (Config.getPrefString(Constants.authToken).isNullOrEmpty()) {
            return
        }

        var lastDisplayedItemPosition = arrayOf(RecyclerView.NO_POSITION, RecyclerView.NO_POSITION)
        val displayItemList = mutableListOf<Int>()
        var lastDy = 0

        recyclerView.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)

                val firstVisibleItemPosition = layoutManager.findFirstVisibleItemPosition()
                val lastVisibleItemPosition = layoutManager.findLastVisibleItemPosition()

                if (firstVisibleItemPosition != RecyclerView.NO_POSITION && lastVisibleItemPosition != RecyclerView.NO_POSITION) {
                    for (currentDisplayedItemPosition in firstVisibleItemPosition..lastVisibleItemPosition) {
                        if (currentDisplayedItemPosition != lastDisplayedItemPosition[0]) {
                            var name = ""
                            lastDisplayedItemPosition[0] = currentDisplayedItemPosition
                            var id = 0
                            var whichType = 0

                            when {
                                blogList != null && blogList.isNotEmpty() -> {
                                    name = blogList[currentDisplayedItemPosition].title!!
                                    id = blogList[currentDisplayedItemPosition].id
                                    whichType = 0
                                }

                                playList != null && playList.isNotEmpty() -> {
                                    name = playList[currentDisplayedItemPosition].playListName!!
                                    id = playList[currentDisplayedItemPosition].playListId
                                    whichType = 1
                                }/*categoryPlayList != null && categoryPlayList.isNotEmpty() -> {
                                    name = categoryPlayList[currentDisplayedItemPosition].playListName
                                    id = categoryPlayList[currentDisplayedItemPosition].playListId
                                    whichType = 1
                                }*/
                            }

                            if (!displayItemList.contains(id)) {
                                displayItemList.add(id)
                                setNewsPlayListCountIntoDataBase(context, id, whichType)
                                Log.e("newsCount", "name: $name")
                            }

                            if (dy > 0 && lastDy <= 0) {
                                displayItemList.clear()
                            } else if (dy < 0 && lastDy >= 0) {
                                displayItemList.clear()
                            }

                            lastDy = dy
                        }
                    }
                }
            }
        })
    }

    fun setPostCountFromRecyclerGridView(
        recyclerView: RecyclerView,
        context: Context,
        blogList: List<BlogsModel>?,
        playList: List<PlayListsTable>?,
        //categoryPlayList: List<CategoryPlayListsTable>?,
        layoutManager: LinearLayoutManager
    ) {
        if (Config.getPrefString(Constants.authToken).isNullOrEmpty()) {
            return
        }

        var lastDisplayedItemPosition = arrayOf(RecyclerView.NO_POSITION, RecyclerView.NO_POSITION)
        val displayItemList = mutableListOf<Int>()
        var lastDx = 0

        recyclerView.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)

                val firstVisibleItemPosition = layoutManager.findFirstVisibleItemPosition()
                val lastVisibleItemPosition = layoutManager.findLastVisibleItemPosition()

                if (firstVisibleItemPosition != RecyclerView.NO_POSITION && lastVisibleItemPosition != RecyclerView.NO_POSITION) {
                    for (currentDisplayedItemPosition in firstVisibleItemPosition..lastVisibleItemPosition) {
                        if (currentDisplayedItemPosition != lastDisplayedItemPosition[0]) {
                            var name = ""
                            lastDisplayedItemPosition[0] = currentDisplayedItemPosition
                            var id = 0
                            var whichType = 0

                            when {
                                blogList != null && blogList.isNotEmpty() -> {
                                    name = blogList[currentDisplayedItemPosition].title!!
                                    id = blogList[currentDisplayedItemPosition].id
                                    whichType = 0
                                }

                                playList != null && playList.isNotEmpty() -> {
                                    name = playList[currentDisplayedItemPosition].name!!
                                    id = playList[currentDisplayedItemPosition].playListId
                                    whichType = 1
                                }/* categoryPlayList != null && categoryPlayList.isNotEmpty() -> {
                                     name = categoryPlayList[currentDisplayedItemPosition].playListName
                                     id = categoryPlayList[currentDisplayedItemPosition].playListId
                                     whichType = 1
                                 }*/
                            }

                            if (!displayItemList.contains(id)) {
                                displayItemList.add(id)
                                setNewsPlayListCountIntoDataBase(context, id, whichType)
                                Log.e("newsCount", "name: $name")
                            }

                            if (dx > 0 && lastDx < 0) {
                                displayItemList.clear()
                            } else if (dx < 0 && lastDx > 0) {
                                displayItemList.clear()
                            }

                            lastDx = dx
                        }
                    }
                }
            }
        })
    }

    fun setRecipeCountIntoDataBase(context: Context, id: Int, isCustom: Boolean = false) {
        if (Config.getPrefString(Constants.authToken).isNullOrEmpty()) {
            return
        }

        var recipeCountModel: RecipeCountModel

        if (isCustom) {
            recipeCountModel = AppDatabase.getDatabase(context)!!.recipeCountDao()!!.getCustom(id)
        } else {
            recipeCountModel = AppDatabase.getDatabase(context)!!.recipeCountDao()!!.get(id)
        }

        if (recipeCountModel != null) {
            recipeCountModel.count = recipeCountModel.count + 1
            Log.e("viewCount", "update: ${recipeCountModel.count}")
            AppDatabase.getDatabase(context)!!.recipeCountDao()!!.update(recipeCountModel)
        } else {
            val fkUserId = getPrefInt(userId)  // Assuming getPrefInt is a function to get userId
            if (isCustom) {
                recipeCountModel = RecipeCountModel(0, fkUserId, 1, id)
            } else {
                recipeCountModel = RecipeCountModel(id, fkUserId, 1)
            }

            Log.e("viewCount", "insert: 1")
            AppDatabase.getDatabase(context)!!.recipeCountDao()!!.insert(recipeCountModel)
        }
        val recipeCountModelList = AppDatabase.getDatabase(context)!!.recipeCountDao()!!.getAll()
        if (recipeCountModelList.size >= maxCountRecipe && isCountRecipeApiCall) {
            val viewListModel = ViewListModel(recipeCountModelList)
            isCountRecipeApiCall = false
            BaseActivity().viewListForRecipe(context, viewListModel, ViewListForRecipe)
        }
        Log.e("viewCount", "TotalSize ${recipeCountModelList.size}")
    }

    fun setIngredientCountIntoDataBase(context: Context, id: Int, whichType: Int) {
        if (Config.getPrefString(Constants.authToken).isNullOrEmpty()) {
            return
        }

        // whichType 0-> Base, 1-> Mixer, 2-> Garnish.

        var ingredientCountModel: IngredientCountModel? = null

        ingredientCountModel = when (whichType) {
            0 -> AppDatabase.getDatabase(context)!!.ingredientCountDao()!!.getBase(id)
            1 -> AppDatabase.getDatabase(context)!!.ingredientCountDao()!!.getMixer(id)
            2 -> AppDatabase.getDatabase(context)!!.ingredientCountDao()!!.getGarnish(id)
            else -> null
        }

        if (ingredientCountModel != null) {
            ingredientCountModel.count = ingredientCountModel.count + 1
            Log.e("ingredientCount", "update: ${ingredientCountModel.count}")
            AppDatabase.getDatabase(context)!!.ingredientCountDao()!!.update(ingredientCountModel)
        } else {
            val fkUserId = getPrefInt(userId)
            ingredientCountModel = when (whichType) {
                0 -> IngredientCountModel(id, 0, 0, fkUserId, 1)
                1 -> IngredientCountModel(0, id, 0, fkUserId, 1)
                2 -> IngredientCountModel(0, 0, id, fkUserId, 1)
                else -> null
            }

            Log.e("ingredientCount", "insert: 1")
            if (ingredientCountModel != null) {
                AppDatabase.getDatabase(context)!!.ingredientCountDao()!!
                    .insert(ingredientCountModel)
            }
        }

        val ingredientCountModelList =
            AppDatabase.getDatabase(context)!!.ingredientCountDao()!!.getAll()
        if (ingredientCountModelList.size >= maxCountIngredient && isCountIngredientApiCall) {
            isCountIngredientApiCall = false
            val ingredientViewListModel = IngredientViewListModel(ingredientCountModelList)
            BaseActivity().ingredientViewList(context, ingredientViewListModel, IngredientViewList)
        }
        Log.e("ingredientCount", "TotalSize ${ingredientCountModelList.size}")
    }

    fun setNewsPlayListCountIntoDataBase(context: Context, id: Int, whichType: Int) {
        if (Config.getPrefString(Constants.authToken).isNullOrEmpty()) {
            return
        }

        // whichType 0-> Blog, 1-> MixList/PlayList.

        var postCountModel =
            AppDatabase.getDatabase(context)!!.postCountDao()!!.getPost(id, whichType)

        if (postCountModel != null) {
            postCountModel.count = postCountModel.count + 1
            Log.e("newsCount", "update: ${postCountModel.count}")
            AppDatabase.getDatabase(context)!!.postCountDao()!!.update(postCountModel)
        } else {
            val fkUserId = getPrefInt(userId)
            postCountModel = PostCountModel(fkUserId, id, "$whichType", 1)
            Log.e("newsCount", "insert: 1")
            AppDatabase.getDatabase(context)!!.postCountDao()!!.insert(postCountModel)
        }

        val postCountModelList = AppDatabase.getDatabase(context)!!.postCountDao()!!.getAll()
        if (postCountModelList.size >= maxCountPost && isCountPostApiCall) {
            isCountPostApiCall = false
            val postCountListModel = PostCountListModel(postCountModelList)
            BaseActivity().postViewList(context, postCountListModel, PostViewList)
        }
        Log.e("newsCount", "TotalSize ${postCountModelList.size}")
    }

    fun setCountFromHomeScroll(
        context: Context,
        layout1: View,
        layout2: View,
        layout3: View,
        layout4: View,
        layoutOne: View,
        layoutTwo: View,
        layoutFive: View,
        scrollBounds: Rect,
        stiffDrinksRecyclerView: RecyclerView,
        easyGoingRecyclerView: RecyclerView,
        seasonalRecyclerView: RecyclerView,
        seasonalRecyclerView2: RecyclerView,
        liquorsRecyclerView: RecyclerView,
        mixersRecyclerView: RecyclerView,
        libraryRecyclerView: RecyclerView,
        finalLiquorList: List<IngredientsTable>,
        finalmixersList: List<MixersTable>
    ) {
        if (Config.getPrefString(Constants.authToken).isNullOrEmpty()) {
            return
        }

        val layout1ViewBounds = Rect()
        layout1.getHitRect(layout1ViewBounds)

        val layout2ViewBounds = Rect()
        layout2.getHitRect(layout2ViewBounds)

        val layout3ViewBounds = Rect()
        layout3.getHitRect(layout3ViewBounds)

        val layout4ViewBounds = Rect()
        layout4.getHitRect(layout4ViewBounds)

        val layoutOneViewBounds = Rect()
        layoutOne.getHitRect(layoutOneViewBounds)

        val layoutTwoViewBounds = Rect()
        layoutTwo.getHitRect(layoutTwoViewBounds)

        val layoutFiveViewBounds = Rect()
        layoutFive.getHitRect(layoutFiveViewBounds)

        if (Rect.intersects(scrollBounds, layout1ViewBounds)) {
            if (!isLayout1Show) {
                isLayout1Show = true
                val recipeModels = (context as BaseActivity).getRecipeModels(context, 4, 5)
                stiffDrinksRecyclerView.clearOnScrollListeners()
                setRecipeCountFromRecyclerView(
                    stiffDrinksRecyclerView,
                    context,
                    recipeModels,
                    stiffDrinksRecyclerView.layoutManager as LinearLayoutManager
                )
                setRecipeCountInCurrentPositionHorizontalView(
                    stiffDrinksRecyclerView, recipeModels, context
                )
            }
        } else {
            isLayout1Show = false
        }

        if (Rect.intersects(scrollBounds, layout2ViewBounds)) {
            if (!isLayout2Show) {
                isLayout2Show = true
                val recipeModels = (context as BaseActivity).getRecipeModels(context, 5, 5)
                easyGoingRecyclerView.clearOnScrollListeners()
                setRecipeCountFromRecyclerView(
                    easyGoingRecyclerView,
                    context,
                    recipeModels,
                    easyGoingRecyclerView.layoutManager as LinearLayoutManager
                )
                setRecipeCountInCurrentPositionHorizontalView(
                    easyGoingRecyclerView, recipeModels, context
                )
            }
        } else {
            isLayout2Show = false
        }

        if (Rect.intersects(scrollBounds, layout3ViewBounds)) {
            if (!isLayout3Show) {
                isLayout3Show = true
                val recipeModels = (context as BaseActivity).getRecipeModels(context, 6, 5)
                seasonalRecyclerView.clearOnScrollListeners()
                setRecipeCountFromRecyclerView(
                    seasonalRecyclerView,
                    context,
                    recipeModels,
                    seasonalRecyclerView.layoutManager as LinearLayoutManager
                )
                setRecipeCountInCurrentPositionHorizontalView(
                    seasonalRecyclerView, recipeModels, context
                )
            }
        } else {
            isLayout3Show = false
        }

        if (Rect.intersects(scrollBounds, layout4ViewBounds)) {
            if (!isLayout4Show) {
                isLayout4Show = true
                val recipeModels = (context as BaseActivity).getRecipeModels(context, 7, 5)
                seasonalRecyclerView2.clearOnScrollListeners()
                setRecipeCountFromRecyclerView(
                    seasonalRecyclerView2,
                    context,
                    recipeModels,
                    seasonalRecyclerView2.layoutManager as LinearLayoutManager
                )
                setRecipeCountInCurrentPositionHorizontalView(
                    seasonalRecyclerView2, recipeModels, context
                )
            }
        } else {
            isLayout4Show = false
        }

        if (Rect.intersects(scrollBounds, layoutOneViewBounds)) {
            if (!isLayoutOneShow) {
                isLayoutOneShow = true
                liquorsRecyclerView.clearOnScrollListeners()
                setIngredientCountFromRecyclerGridView(
                    liquorsRecyclerView,
                    context,
                    finalLiquorList,
                    null,
                    null,
                    liquorsRecyclerView.layoutManager as LinearLayoutManager
                )
                setCountIngredientCurrentPositionGridView(
                    context,
                    finalLiquorList,
                    null,
                    null,
                    liquorsRecyclerView.layoutManager as LinearLayoutManager
                )
            }
        } else {
            isLayoutOneShow = false
        }

        if (Rect.intersects(scrollBounds, layoutTwoViewBounds)) {
            if (!isLayoutTwoShow) {
                isLayoutTwoShow = true
                mixersRecyclerView.clearOnScrollListeners()
                setIngredientCountFromRecyclerGridView(
                    mixersRecyclerView,
                    context,
                    null,
                    finalmixersList,
                    null,
                    mixersRecyclerView.layoutManager as LinearLayoutManager
                )
                setCountIngredientCurrentPositionGridView(
                    context,
                    null,
                    finalmixersList,
                    null,
                    mixersRecyclerView.layoutManager as LinearLayoutManager
                )
            }
        } else {
            isLayoutTwoShow = false
        }

        if (Rect.intersects(scrollBounds, layoutFiveViewBounds)) {
            if (!isLayoutFiveShow) {
                isLayoutFiveShow = true
                val playListsTables = getDatabase(context)!!.playlistDao()!!.allLimit5
                libraryRecyclerView.clearOnScrollListeners()
                setPostCountFromRecyclerGridView(
                    libraryRecyclerView, context, null, playListsTables,
                    //null,
                    libraryRecyclerView.layoutManager as LinearLayoutManager
                )
                setCountPostCurrentPositionGridView(
                    context, null, playListsTables, /*null, */
                    libraryRecyclerView.layoutManager as LinearLayoutManager
                )
            }
        } else {
            isLayoutFiveShow = false
        }
    }

    fun setCountFromDrinkNoteScroll(
        context: Context,
        scrollBounds: Rect,
        recyclerView: RecyclerView,
        recipeModels: List<RecipeModel>
    ) {
        if (Config.getPrefString(Constants.authToken).isNullOrEmpty()) {
            return
        }

        val featuredAlternativeBounds = Rect()
        recyclerView.getHitRect(featuredAlternativeBounds)
        if (Rect.intersects(scrollBounds, featuredAlternativeBounds)) {
            if (!isFeaturedAlternativeShow) {
                isFeaturedAlternativeShow = true
                recyclerView.clearOnScrollListeners()
                setRecipeCountFromRecyclerGridView(
                    recyclerView,
                    context,
                    recipeModels,
                    recyclerView.layoutManager as LinearLayoutManager
                )
                setRecipeCountInCurrentPositionGridView(
                    context, recipeModels, recyclerView.layoutManager as LinearLayoutManager
                )
            }
        } else {
            isFeaturedAlternativeShow = false
        }
    }

    fun setCountFromMixListScroll(
        context: Context,
        viewOne: View,
        viewTwo: View,
        viewThree: View,
        viewFour: View,
        viewFive: View,
        scrollBounds: Rect,
        recyclerView1: RecyclerView,
        recyclerView2: RecyclerView,
        recyclerView3: RecyclerView,
        recyclerView4: RecyclerView,
        recyclerView5: RecyclerView,
        drinksList: ArrayList<List<RecipeModel>>
    ) {
        if (Config.getPrefString(Constants.authToken).isNullOrEmpty()) {
            return
        }

        val viewOneBounds = Rect()
        viewOne.getHitRect(viewOneBounds)

        val viewTwoBounds = Rect()
        viewTwo.getHitRect(viewTwoBounds)

        val viewThreeBounds = Rect()
        viewThree.getHitRect(viewThreeBounds)

        val viewFourBounds = Rect()
        viewFour.getHitRect(viewFourBounds)

        val viewFiveBounds = Rect()
        viewFive.getHitRect(viewFiveBounds)

        fun setRecipeCount(recyclerView: RecyclerView, list: List<RecipeModel>) {
            recyclerView.clearOnScrollListeners()
            setRecipeCountFromRecyclerGridView(
                recyclerView, context, list, recyclerView.layoutManager as LinearLayoutManager
            )
            setRecipeCountInCurrentPositionGridView(
                context, list, recyclerView.layoutManager as LinearLayoutManager
            )
        }

        fun checkAndSetVisibility(
            rect: Rect, isShown: Boolean, recyclerView: RecyclerView, index: Int
        ) {
            var isShowTemp = isShown
            if (Rect.intersects(scrollBounds, rect)) {
                if (!isShowTemp) {
                    when {
                        drinksList.size > index -> {
                            isShowTemp = true
                            setRecipeCount(recyclerView, drinksList[index])
                        }
                    }
                }
            } else {
                isShowTemp = false
            }
        }


        checkAndSetVisibility(viewOneBounds, isViewOneShow, recyclerView1, 0)
        checkAndSetVisibility(viewTwoBounds, isViewTwoShow, recyclerView2, 1)
        checkAndSetVisibility(viewThreeBounds, isViewThreeShow, recyclerView3, 2)
        checkAndSetVisibility(viewFourBounds, isViewFourShow, recyclerView4, 3)
        checkAndSetVisibility(viewFiveBounds, isViewFiveShow, recyclerView5, 4)
    }

    fun setCountFromLiqourListScroll(
        context: Context,
        viewOne: View,
        viewTwo: View,
        viewThree: View,
        viewFour: View,
        viewFive: View,
        scrollBounds: Rect,
        recyclerView1: RecyclerView,
        recyclerView2: RecyclerView,
        recyclerView3: RecyclerView,
        recyclerView4: RecyclerView,
        recyclerView5: RecyclerView,
        drinksList: ArrayList<List<RecipeModel>>
    ) {
        if (Config.getPrefString(Constants.authToken).isNullOrEmpty()) {
            return
        }

        val viewOneBounds = Rect()
        viewOne.getHitRect(viewOneBounds)

        val viewTwoBounds = Rect()
        viewTwo.getHitRect(viewTwoBounds)

        val viewThreeBounds = Rect()
        viewThree.getHitRect(viewThreeBounds)

        val viewFourBounds = Rect()
        viewFour.getHitRect(viewFourBounds)

        val viewFiveBounds = Rect()
        viewFive.getHitRect(viewFiveBounds)

        if (Rect.intersects(scrollBounds, viewOneBounds)) {
            if (!isViewOneShowLiqour) {
                isViewOneShowLiqour = true
                if (drinksList.size >= 1) {
                    recyclerView1.clearOnScrollListeners()
                    setRecipeCountFromRecyclerGridView(
                        recyclerView1,
                        context,
                        drinksList[0],
                        recyclerView1.layoutManager as LinearLayoutManager
                    )
                    setRecipeCountInCurrentPositionGridView(
                        context, drinksList[0], recyclerView1.layoutManager as LinearLayoutManager
                    )
                }
            }
        } else {
            isViewOneShowLiqour = false
        }

        if (Rect.intersects(scrollBounds, viewTwoBounds)) {
            if (!isViewTwoShowLiqour) {
                isViewTwoShowLiqour = true
                if (drinksList.size >= 2) {
                    recyclerView2.clearOnScrollListeners()
                    setRecipeCountFromRecyclerGridView(
                        recyclerView2,
                        context,
                        drinksList[1],
                        recyclerView2.layoutManager as LinearLayoutManager
                    )
                    setRecipeCountInCurrentPositionGridView(
                        context, drinksList[1], recyclerView2.layoutManager as LinearLayoutManager
                    )
                }
            }
        } else {
            isViewTwoShowLiqour = false
        }

        if (Rect.intersects(scrollBounds, viewThreeBounds)) {
            if (!isViewThreeShowLiqour) {
                isViewThreeShowLiqour = true
                if (drinksList.size >= 3) {
                    recyclerView3.clearOnScrollListeners()
                    setRecipeCountFromRecyclerGridView(
                        recyclerView3,
                        context,
                        drinksList[2],
                        recyclerView3.layoutManager as LinearLayoutManager
                    )
                    setRecipeCountInCurrentPositionGridView(
                        context, drinksList[2], recyclerView3.layoutManager as LinearLayoutManager
                    )
                }
            }
        } else {
            isViewThreeShowLiqour = false
        }

        if (Rect.intersects(scrollBounds, viewFourBounds)) {
            if (!isViewFourShowLiqour) {
                isViewFourShowLiqour = true
                if (drinksList.size >= 4) {
                    recyclerView4.clearOnScrollListeners()
                    setRecipeCountFromRecyclerGridView(
                        recyclerView4,
                        context,
                        drinksList[3],
                        recyclerView4.layoutManager as LinearLayoutManager
                    )
                    setRecipeCountInCurrentPositionGridView(
                        context, drinksList[3], recyclerView4.layoutManager as LinearLayoutManager
                    )
                }
            }
        } else {
            isViewFourShowLiqour = false
        }

        if (Rect.intersects(scrollBounds, viewFiveBounds)) {
            if (!isViewFiveShowLiqour) {
                isViewFiveShowLiqour = true
                if (drinksList.size >= 5) {
                    recyclerView5.clearOnScrollListeners()
                    setRecipeCountFromRecyclerGridView(
                        recyclerView5,
                        context,
                        drinksList[4],
                        recyclerView5.layoutManager as LinearLayoutManager
                    )
                    setRecipeCountInCurrentPositionGridView(
                        context, drinksList[4], recyclerView5.layoutManager as LinearLayoutManager
                    )
                }
            }
        } else {
            isViewFiveShowLiqour = false
        }
    }


}