package com.app.barsys.activities


import android.app.Dialog
import android.content.Intent
import android.graphics.drawable.InsetDrawable
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.util.Log
import android.view.Gravity
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.core.content.res.ResourcesCompat
import com.app.barsys.R
import com.app.barsys.application.BarsysApplication
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.database.AppDatabase
import com.app.barsys.database.BuParentIngredientsModel
import com.app.barsys.database.GarnishTable
import com.app.barsys.database.GlassModel
import com.app.barsys.database.IceModel
import com.app.barsys.database.IngredientsTable
import com.app.barsys.database.MixersTable
import com.app.barsys.database.PlayListsTable
import com.app.barsys.databinding.ErrordialogLayoutBinding
import com.app.barsys.interfaces.ResponseInterface
import com.app.barsys.models.BarsModel
import com.app.barsys.models.BlogsModel
import com.app.barsys.models.CuratedIngredientsBaseModel
import com.app.barsys.models.CuratedIngredientsGarnishModel
import com.app.barsys.models.CuratedMixersBaseModel
import com.app.barsys.models.ExploreVideoModel
import com.app.barsys.models.IngredientsBrand
import com.app.barsys.models.MixologistModel
import com.app.barsys.models.PlayListCategoryModel
import com.app.barsys.models.RecipeModel
import com.app.barsys.models.VersionModel
import com.app.barsys.services.BluetoothService
import com.app.barsys.utils.Config
import com.app.barsys.utils.Config.Companion.getPrefString
import com.app.barsys.utils.Constants
import com.app.barsys.utils.Constants.authToken
import com.app.barsys.utils.Constants.barsVersion
import com.app.barsys.utils.Constants.blogsVersion
import com.app.barsys.utils.Constants.curatedRecipeVersion
import com.app.barsys.utils.Constants.garnishVersion
import com.app.barsys.utils.Constants.glassVersion
import com.app.barsys.utils.Constants.iceVersion
import com.app.barsys.utils.Constants.ingredientBaseVersion
import com.app.barsys.utils.Constants.ingredientBrandVersion
import com.app.barsys.utils.Constants.ingredientMixerVersion
import com.app.barsys.utils.Constants.isInternetAvailable
import com.app.barsys.utils.Constants.mixlistVersion
import com.app.barsys.utils.Constants.mixologistVersion
import com.app.barsys.utils.Constants.openUrlInBrowser
import com.app.barsys.utils.Constants.parentIngredientVersion
import com.app.barsys.utils.Constants.videosVersion
import com.google.gson.JsonElement
import java.util.concurrent.Executors
import java.util.concurrent.ScheduledExecutorService
import java.util.concurrent.TimeUnit

class WelcomeActivity : BaseActivity(), ResponseInterface {

    lateinit var progressBar: ProgressBar
    private val handler = Handler(Looper.getMainLooper())
    private val delayMillis: Long = 100
    private lateinit var createNewAccountTv: TextView
    private lateinit var migrateAccountTv: TextView
    private lateinit var downloadingTv: TextView
    private lateinit var nextTv: TextView
    private lateinit var titleTv: TextView
    private lateinit var subTitleTv: TextView
    private lateinit var iconIv: ImageView
    private lateinit var migrationOptionLayout: LinearLayout
    private lateinit var migrationOptionMainLayout: RelativeLayout
    private lateinit var infoLayout: RelativeLayout
    private var apiCount = 0
    private var versionCount = 0
    var contentType = ""
    var contentId = ""
    private var currentIndex = 0

    private var updateIngredientsBase = false
    private var updateIngredientsBrands = false
    private var updateGarnish = false
    private var updateGlass = false
    private var updateCuratedRecipe = false
    private var updateMixer = false
    private var updatePlayList = false
    private var updateBlogs = false
    private var updateBars = false
    private var updateMixologist = false
    private var updateIce = false
    private var updateParentIngredient = false
    private var updateVideos = false

    private var ingredientBaseVersionName = ""
    private var ingredientMixerVersionName = ""
    private var brandVersionName = ""
    private var garnishVersionName = ""
    private var glassVersionName = ""
    private var curatedRecipeVersionName = ""
    private var mixlistVersionName = ""
    private var blogsVersionName = ""
    private var barsVersionName = ""
    private var mixologistVersionName = ""
    private var iceVersionName = ""
    private var parentIngredientVersionName = ""
    private var videosVersionName = ""

    private val icons = listOf(
        R.drawable.my_bar_img,
        R.drawable.home_img,
        R.drawable.create_img,
        R.drawable.barsys_icon_explore,
        R.drawable.search_icon
    )
    private val titleList = listOf("My Bar", "Craft", "Create", "Explore", "Search Recipes")
    private val subTitleList = listOf(
        "Your personal bar! List all your ingredients here, from liquors to mixers, and let the app suggest what you can craft.",
        "Get inspired! Based on what’s in your bar, discover thousands of cocktails you can create right now.",
        "Unleash your creativity! Design your own unique cocktails or edit existing ones. Save them for later or craft them instantly.",
        "Discover something new! Explore fresh cocktails, themed mixlists, and exclusive content from brands and mixologists.",
        "Find what you need! Search for any cocktail, ingredient, mixlist, and more with our intuitive search function."
    )

    private var scheduledExecutor: ScheduledExecutorService? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.welcome_screen_layout)
        init()
        progressBar = findViewById(R.id.progressBar)
        progressBar.progress = 0
        BarsysApplication.whichDeviceSelect = -1

        if (BluetoothService.mBindedService != null && BluetoothService.mBindedService!!.btConnect) {
            BluetoothService.mBindedService!!.disconnectble(this)
        }
        val codeVerified = Config.getPrefBoolean(Constants.codeVerified)
        Log.e("deviceToken", "onCreate: " + getPrefString(authToken))

        if (getPrefString(authToken) != "" && codeVerified) {
            if (checkAllDataUpdated()) {
                downloadingTv.text = "Gathering cocktail information… Please wait"
                infoLayout.visibility = View.VISIBLE
                startTimer()
                getVersion(this, Constants.GetVersion)
            } else {
                handler.postDelayed(runnable, delayMillis)
            }
        } else {
            handler.postDelayed(runnable, delayMillis)
        }

    }

    private fun init() {
        registerScreenName(javaClass.simpleName)

        createNewAccountTv = findViewById(R.id.createNewAccountTv)
        migrateAccountTv = findViewById(R.id.migrateAccountTv)
        migrationOptionLayout = findViewById(R.id.migrationOptionLayout)
        nextTv = findViewById(R.id.nextButtonTv)
        titleTv = findViewById(R.id.titleTv)
        subTitleTv = findViewById(R.id.subTitleTv)
        downloadingTv = findViewById(R.id.downloadingTv)
        migrationOptionMainLayout = findViewById(R.id.migrationOptionMainLayout)
        infoLayout = findViewById(R.id.infoLayout)
        iconIv = findViewById(R.id.iconIv)

        val data: Uri? = intent?.data

        if (data != null) {
            val pathSegments = data.pathSegments

            if (pathSegments.size >= 2) {
                contentType = pathSegments[0]
                contentId = pathSegments[1]
            } else if (pathSegments.size == 1) {
                contentType = pathSegments[0]
            }
        }
        Log.e("deeplinkValue", "contentId: " + contentId)
        Log.e("deeplinkValue", "contentType: " + contentType)
    }

    private fun startTimer() {
        scheduledExecutor = Executors.newSingleThreadScheduledExecutor()
        scheduledExecutor?.scheduleAtFixedRate({
            // Run this on the background thread and update UI on the main thread
            runOnUiThread {
                // Update the UI
                iconIv.setImageResource(icons[currentIndex])
                titleTv.text = titleList[currentIndex]
                subTitleTv.text = subTitleList[currentIndex]

                // Move to the next index and loop back to the start if necessary
                currentIndex = (currentIndex + 1) % icons.size
            }
        }, 0, 5, TimeUnit.SECONDS)
    }

    private fun stopTimer() {
        if (scheduledExecutor != null) {
            scheduledExecutor?.shutdownNow()
        }

    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        val data: Uri? = intent.data

        if (data != null) {
            val pathSegments = data.pathSegments

            if (pathSegments.size >= 2) {
                contentType = pathSegments[0]
                contentId = pathSegments[1]
            } else if (pathSegments.size == 1) {
                contentType = pathSegments[0]
            }
        }
        Log.e("deeplinkValue", "contentId: " + contentId)
        Log.e("deeplinkValue", "contentType: " + contentType)
    }

    private val runnable = object : Runnable {
        override fun run() {
            handler.postDelayed(this, delayMillis)
            var progress = progressBar.progress
            progress += 10
            progressBar.progress = progress
            if (progress == 100) {
                handler.removeCallbacks(this)

                // showUserMigrationOption()
                if (isInternetAvailable(this@WelcomeActivity)) {
                    val intent = Intent(this@WelcomeActivity, HomeActivity::class.java)
                    intent.putExtra("contentType", contentType)
                    intent.putExtra("contentId", contentId)
                    startActivity(intent)
                    finish()
                }
            }
        }
    }

    private fun showUserMigrationOption() {
        migrationOptionMainLayout.visibility = View.VISIBLE
        migrationOptionLayout.visibility = View.VISIBLE
        nextTv.visibility = View.VISIBLE
        downloadingTv.visibility = View.GONE
        progressBar.visibility = View.GONE

        nextTv.setOnClickListener {
            val intent = Intent(this@WelcomeActivity, LoginActivity::class.java)
            intent.putExtra("isFromLogin", true)
            startActivity(intent)
        }
        migrateAccountTv.setOnClickListener {
            openUrlInBrowser("https://migration.thebarsys.com/Login.html", this)
        }
        createNewAccountTv.setOnClickListener {
            val intent = Intent(this@WelcomeActivity, LoginActivity::class.java)
            intent.putExtra("isFromLogin", false)
            startActivity(intent)
        }

    }

    private fun checkAllDataUpdated(): Boolean {
        val dateOfBirth = Config.getPrefLong(Constants.userDob)
        val userName = getPrefString(Constants.userName)
        val preferenceOne = Config.getPrefBoolean(Constants.preferenceOne)
        val preferenceTwo = Config.getPrefBoolean(Constants.preferenceTwo)

        if (dateOfBirth == 0L) {
            return false
        } else if (userName!!.isEmpty()) {
            return false
        } else if (!preferenceOne) {
            return false
        } else if (!preferenceTwo) {
            return false
        }
        return true
    }

    override fun onDestroy() {
        super.onDestroy()
        if (handler != null && runnable != null) {
            handler.removeCallbacks(runnable)
        }

    }

    override fun success(jsonElement: JsonElement?, tag: String?) {
        if (tag.equals(Constants.GetExploreVideos, ignoreCase = true)) {
            val exploreVideoModels: ArrayList<ExploreVideoModel> =
                ExploreVideoModel.getAllExploreVideos(jsonElement!!)
            AppDatabase.getDatabase(this)!!.exploreVideosDao()!!.deleteAll()
            AppDatabase.getDatabase(this)!!.exploreVideosDao()!!.insertAll(exploreVideoModels)

            if (videosVersionName.isNotEmpty()) {
                Config.setPrefString(videosVersion, videosVersionName)
            }

            incrementApiCall()
        } else if (tag.equals(Constants.GetBlogs, ignoreCase = true)) {
            val blogsModels: ArrayList<BlogsModel> = BlogsModel.getBlogs(jsonElement!!)
            AppDatabase.getDatabase(this)!!.blogsDao()!!.deleteAll()
            AppDatabase.getDatabase(this)!!.blogsDao()!!.insertAll(blogsModels)

            if (blogsVersionName.isNotEmpty()) {
                Config.setPrefString(blogsVersion, blogsVersionName)
            }

            incrementApiCall()
        } else if (tag.equals(Constants.UserMixlogists, ignoreCase = true)) {
            val mixologistModels: ArrayList<MixologistModel> =
                MixologistModel.getMixologists(jsonElement!!)
            AppDatabase.getDatabase(this)!!.mixologistsDao()!!.deleteAll()
            AppDatabase.getDatabase(this)!!.mixologistsDao()!!.insertAll(mixologistModels)

            if (mixologistVersionName.isNotEmpty()) {
                Config.setPrefString(
                    mixologistVersion,
                    mixologistVersionName
                )
            }

            incrementApiCall()
        } else if (tag.equals(Constants.GetBuParentIngredients, ignoreCase = true)) {
            val buParentsIngredientList: ArrayList<BuParentIngredientsModel> =
                BuParentIngredientsModel.getAllBuParentIngredients(jsonElement!!)
            AppDatabase.getDatabase(this)!!.buParentIngredientDao().deleteAll()
            AppDatabase.getDatabase(this)!!.buParentIngredientDao()
                .insertAll(buParentsIngredientList)

            if (parentIngredientVersionName.isNotEmpty()) {
                Config.setPrefString(
                    parentIngredientVersion,
                    parentIngredientVersionName
                )
            }

            incrementApiCall()
        } else if (tag.equals(Constants.GetVersion, ignoreCase = true)) {
            val versionList = VersionModel().getVersionList(jsonElement!!)
            checkForVersions(versionList)
        } else if (tag.equals(Constants.RecipeApiCall, ignoreCase = true)) {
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
            val mixers: ArrayList<CuratedMixersBaseModel> = ArrayList<CuratedMixersBaseModel>()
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

            if (curatedRecipeVersionName.isNotEmpty()) {
                Config.setPrefString(
                    curatedRecipeVersion,
                    curatedRecipeVersionName
                )
            }

            incrementApiCall()
        } else if (tag.equals(Constants.GlassApiCall, ignoreCase = true)) {
            val ingredients: java.util.ArrayList<GlassModel> = GlassModel.getAllGlass(jsonElement)
            AppDatabase.getDatabase(this)?.glassDao()?.deleteAll()
            AppDatabase.getDatabase(this)?.glassDao()?.insertAll(ingredients)

            if (glassVersionName.isNotEmpty()) {
                Config.setPrefString(glassVersion, glassVersionName)
            }

            incrementApiCall()
        } else if (tag.equals(Constants.GarnishApiCall, ignoreCase = true)) {
            val ingredients: java.util.ArrayList<GarnishTable> =
                GarnishTable.getAllGarnish(jsonElement)
            AppDatabase.getDatabase(this)!!.garnishDao()!!.deleteAll()
            AppDatabase.getDatabase(this)!!.garnishDao()!!.insertAll(ingredients)

            if (garnishVersionName.isNotEmpty()) {
                Config.setPrefString(garnishVersion, garnishVersionName)
            }

            incrementApiCall()
        } else if (tag.equals(Constants.IngredientsBrandCall, ignoreCase = true)) {
            val ingredients: ArrayList<IngredientsBrand> =
                IngredientsBrand.getIngredientsBrand(jsonElement!!)
            AppDatabase.getDatabase(this)!!.ingredientsBrandDao()!!.deleteAll()
            AppDatabase.getDatabase(this)!!.ingredientsBrandDao()!!.insertAll(ingredients)

            if (brandVersionName.isNotEmpty()) {
                Config.setPrefString(
                    ingredientBrandVersion,
                    brandVersionName
                )
            }

            incrementApiCall()
        } else if (tag.equals(Constants.IngredientsApiCall, ignoreCase = true)) {
            val ingredients: java.util.ArrayList<IngredientsTable> =
                IngredientsTable.getIngredients(jsonElement)
            AppDatabase.getDatabase(this)?.ingredientsDao()?.deleteAll()
            AppDatabase.getDatabase(this)?.ingredientsDao()?.insertAll(ingredients)

            if (ingredientBaseVersionName.isNotEmpty()) {
                Config.setPrefString(
                    ingredientBaseVersion,
                    ingredientBaseVersionName
                )
            }

            incrementApiCall()
        } else if (tag.equals(Constants.IngredientMixerApiCall, ignoreCase = true)) {
            val mixers: java.util.ArrayList<MixersTable> = MixersTable.getMixers(jsonElement)
            AppDatabase.getDatabase(this)?.mixersDao()?.deleteAll()
            AppDatabase.getDatabase(this)?.mixersDao()?.insertAll(mixers)

            if (ingredientMixerVersionName.isNotEmpty()) {
                Config.setPrefString(
                    ingredientMixerVersion,
                    ingredientMixerVersionName
                )
            }

            incrementApiCall()
        } else if (tag.equals(Constants.PlayListApiCall, ignoreCase = true)) {
            val playLists: ArrayList<PlayListsTable> = PlayListsTable.getPlayLists(jsonElement!!)
            AppDatabase.getDatabase(this)!!.playlistDao()!!.deleteAll()
            AppDatabase.getDatabase(this)!!.playlistDao()!!.insertAll(playLists)

            AppDatabase.getDatabase(this)!!.playListRecipeDao()!!.deleteAll()

            for (i in playLists.indices) {
                val ingredients: ArrayList<PlayListCategoryModel> =
                    ArrayList<PlayListCategoryModel>()
                for (k in 0 until playLists[i].recipes.size) {
                    val playListCategoryModel = PlayListCategoryModel()
                    playListCategoryModel.fkPlayList = playLists[i].playListId
                    playListCategoryModel.fkRecipeDisp = playLists[i].recipes[k]
                    ingredients.add(playListCategoryModel)
                }
                AppDatabase.getDatabase(this)!!.playListRecipeDao()!!.insertAll(ingredients)
            }

            if (mixlistVersionName.isNotEmpty()) {
                Config.setPrefString(mixlistVersion, mixlistVersionName)
            }

            incrementApiCall()
        } else if (tag.equals(Constants.getBarsData, ignoreCase = true)) {
            val barsList: ArrayList<BarsModel> =
                BarsModel.getBarsList(jsonElement!!)
            AppDatabase.getDatabase(this)!!.barsDao()!!.deleteAll()
            AppDatabase.getDatabase(this)!!.barsDao()!!.insertAll(barsList)

            if (barsVersionName.isNotEmpty()) {
                Config.setPrefString(barsVersion, barsVersionName)
            }

            incrementApiCall()
        } else if (tag.equals(Constants.IceApiCall, ignoreCase = true)) {
            val iceModels: java.util.ArrayList<IceModel> = IceModel.getAllIce(jsonElement)
            AppDatabase.getDatabase(this)?.iceDao()?.deleteAll()
            AppDatabase.getDatabase(this)?.iceDao()?.insertAll(iceModels)

            if (iceVersionName.isNotEmpty()) {
                Config.setPrefString(iceVersion, iceVersionName)
            }

            incrementApiCall()
        }
    }

    private fun checkForVersions(versionModels: ArrayList<VersionModel>) {
        var ingredientBaseV = getPrefString(ingredientBaseVersion)
        var ingredientBrandV = getPrefString(ingredientBrandVersion)
        var garnishV = getPrefString(garnishVersion)
        var glassV = getPrefString(glassVersion)
        var curatedRecipeV = getPrefString(curatedRecipeVersion)
        var ingredientMixerV = getPrefString(ingredientMixerVersion)
        var playListV = getPrefString(mixlistVersion)
        var barsV = getPrefString(barsVersion)
        var mixologistV = getPrefString(mixologistVersion)
        var blogsV = getPrefString(blogsVersion)
        var iceV = getPrefString(iceVersion)
        var parentIngredientV = getPrefString(parentIngredientVersion)
        var videosV = getPrefString(videosVersion)

        apiCount = 0
        updateIngredientsBase = false
        updateIngredientsBrands = false
        updateGarnish = false
        updateGlass = false
        updateCuratedRecipe = false
        updateMixer = false
        updatePlayList = false
        updateBlogs = false
        updateBars = false
        updateMixologist = false
        updateIce = false
        updateParentIngredient = false
        updateVideos = false

        for (versionModel in versionModels) {
            when {
                versionModel.settingKey.equals(Constants.ingredientBase, ignoreCase = true) -> {
                    if (!versionModel.settingVersion.equals(ingredientBaseV, ignoreCase = true)) {
                        ingredientBaseVersionName = versionModel.settingVersion!!
                        updateIngredientsBase = true
                        apiCount++
                    }
                }

                versionModel.settingKey.equals(Constants.ingredientBrand, ignoreCase = true) -> {
                    if (!versionModel.settingVersion.equals(ingredientBrandV, ignoreCase = true)) {
                        brandVersionName = versionModel.settingVersion!!
                        updateIngredientsBrands = true
                        apiCount++
                    }
                }

                versionModel.settingKey.equals(Constants.garnish, ignoreCase = true) -> {
                    if (!versionModel.settingVersion.equals(garnishV, ignoreCase = true)) {
                        garnishVersionName = versionModel.settingVersion!!
                        updateGarnish = true
                        apiCount++
                    }
                }

                versionModel.settingKey.equals(Constants.glass, ignoreCase = true) -> {
                    if (!versionModel.settingVersion.equals(glassV, ignoreCase = true)) {
                        glassVersionName = versionModel.settingVersion!!
                        updateGlass = true
                        apiCount++
                    }
                }

                versionModel.settingKey.equals(Constants.curatedRecipe, ignoreCase = true) -> {
                    if (!versionModel.settingVersion.equals(curatedRecipeV, ignoreCase = true)) {
                        curatedRecipeVersionName = versionModel.settingVersion!!
                        updateCuratedRecipe = true
                        apiCount++
                    }
                }

                versionModel.settingKey.equals(Constants.ingredientsMixer, ignoreCase = true) -> {
                    if (!versionModel.settingVersion.equals(ingredientMixerV, ignoreCase = true)) {
                        ingredientMixerVersionName = versionModel.settingVersion!!
                        updateMixer = true
                        apiCount++
                    }
                }

                versionModel.settingKey.equals(Constants.playlist, ignoreCase = true) -> {
                    if (!versionModel.settingVersion.equals(playListV, ignoreCase = true)) {
                        mixlistVersionName = versionModel.settingVersion!!
                        updatePlayList = true
                        apiCount++
                    }
                }

                versionModel.settingKey.equals(Constants.bars, ignoreCase = true) -> {
                    if (!versionModel.settingVersion.equals(barsV, ignoreCase = true)) {
                        barsVersionName = versionModel.settingVersion!!
                        updateBars = true
                        apiCount++
                    }
                }

                versionModel.settingKey.equals(Constants.ice, ignoreCase = true) -> {
                    if (!versionModel.settingVersion.equals(iceV, ignoreCase = true)) {
                        iceVersionName = versionModel.settingVersion!!
                        updateIce = true
                        apiCount++
                    }
                }

                versionModel.settingKey.equals(Constants.mixologist, ignoreCase = true) -> {
                    if (!versionModel.settingVersion.equals(mixologistV, ignoreCase = true)) {
                        mixologistVersionName = versionModel.settingVersion!!
                        updateMixologist = true
                        apiCount++
                    }
                }

                versionModel.settingKey.equals(Constants.blogs, ignoreCase = true) -> {
                    if (!versionModel.settingVersion.equals(blogsV, ignoreCase = true)) {
                        blogsVersionName = versionModel.settingVersion!!
                        updateBlogs = true
                        apiCount++
                    }
                }

                versionModel.settingKey.equals(Constants.parentIngredient, ignoreCase = true) -> {
                    if (!versionModel.settingVersion.equals(parentIngredientV, ignoreCase = true)) {
                        parentIngredientVersionName = versionModel.settingVersion!!
                        updateParentIngredient = true
                        apiCount++
                    }
                }

                versionModel.settingKey.equals(Constants.videos, ignoreCase = true) -> {
                    if (!versionModel.settingVersion.equals(videosV, ignoreCase = true)) {
                        videosVersionName = versionModel.settingVersion!!
                        updateVideos = true
                        apiCount++
                    }
                }

            }
        }

        Log.e("checkVersionCode", "apiCount: " + apiCount)

        versionCount = apiCount
        apiCount = 0

        Log.e("checkVersionCode", "versionCount: " + versionCount)


        if (apiCount == versionCount) {
            Handler(Looper.getMainLooper()).post {
                progressBar.progress = 100
            }
            setTextBasedOnProgress(100)
            stopTimer()

            val intent = Intent(this@WelcomeActivity, HomeActivity::class.java)
            intent.putExtra("contentType", contentType)
            intent.putExtra("contentId", contentId)
            startActivity(intent)
            finish()
            return
        }


        if (updateVideos) {
            getExploreVideos(this, Constants.GetExploreVideos)
        }

        if (updateBlogs) {
            getBlogs(this, Constants.GetBlogs)
        }

        if (updateMixologist) {
            getMixologists(this, Constants.UserMixlogists)
        }

        if (updateParentIngredient) {
            getBuParentIngredients(this, Constants.GetBuParentIngredients)
        }
        if (updateBars) {
            getBars(this, Constants.getBarsData)
        }
        if (updateIce) {
            iceApicall(this, Constants.IceApiCall)
        }

        if (updateCuratedRecipe) {
            getRecipeApicall(this, Constants.RecipeApiCall)
        }

        if (updateGlass) {
            glassApicall(this, Constants.GlassApiCall)
        }

        if (updateGarnish) {
            garnishApicall(this, Constants.GarnishApiCall)
        }

        if (updateIngredientsBrands) {
            brandApicall(this, Constants.IngredientsBrandCall)
        }

        if (updateIngredientsBase) {
            getIngredientsApicall(this, Constants.IngredientsApiCall)
        }

        if (updateMixer) {
            getIngredientMixerApicall(this, Constants.IngredientMixerApiCall)
        }

        if (updatePlayList) {
            getAllplaylist(this, Constants.PlayListApiCall)
        }


    }

    private fun incrementApiCall() {
        apiCount += 1
        val progress = (apiCount.toDouble() / versionCount.toDouble() * 100).toInt()

        Handler(Looper.getMainLooper()).post {
            progressBar.progress = progress
        }
        setTextBasedOnProgress(progress)

        if (apiCount == versionCount) {
            stopTimer()

            val intent = Intent(this@WelcomeActivity, HomeActivity::class.java)
            intent.putExtra("contentType", contentType)
            intent.putExtra("contentId", contentId)
            startActivity(intent)
            finish()
        }
    }

    private fun setTextBasedOnProgress(progress: Int) {
        downloadingTv.text = when (progress) {
            in 0..9 -> "Gathering cocktail information…"
            in 10..19 -> "Mixing up the magic…"
            in 20..29 -> "Preparing your perfect pour…"
            in 30..39 -> "Shaking things up…"
            in 40..49 -> "Adding the final touches…"
            in 50..59 -> "Sourcing the finest ingredients…"
            in 60..69 -> "Almost ready to serve…"
            in 70..84 -> "Finalizing your experience…"
            else -> "Just a few more drops…"
        }
    }

    override fun error(jsonError: String?, tag: String?) {
        super.error(jsonError, tag)
        println("WelcomeScreen Error ==> $tag ==> $jsonError")
        if (jsonError != null) {
            showErrorCustomDialog()
        }
    }

    override fun showNetworkRestored() {
        val codeVerified = Config.getPrefBoolean(Constants.codeVerified)
        Log.e("deviceToken", "onCreate: " + getPrefString(authToken))
        progressBar.progress = 0
        if (getPrefString(authToken) != "" && codeVerified) {
            if (checkAllDataUpdated()) {
                downloadingTv.text = "Gathering cocktail information… Please wait"
                infoLayout.visibility = View.VISIBLE
                startTimer()
                getVersion(this, Constants.GetVersion)
            } else {
                handler.postDelayed(runnable, delayMillis)
            }
        } else {
            handler.postDelayed(runnable, delayMillis)
        }

    }

    override fun showNetworkLost() {
        showNetworkCustomDialog(getString(R.string.no_internet_offline_message))
    }

    private fun showNetworkCustomDialog(
        message: String
    ) {
        val dialog = Dialog(this)
        dialog.requestWindowFeature(android.view.Window.FEATURE_NO_TITLE)
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        val inset =
            InsetDrawable(ResourcesCompat.getDrawable(resources, R.drawable.dialogbg, null), 60)
        dialog.window!!.setBackgroundDrawable(inset)
        dialog.window?.setGravity(Gravity.CENTER)
        dialog.setCanceledOnTouchOutside(false)
        dialog.setCancelable(true)

        // Inflate using ViewBinding
        val binding = ErrordialogLayoutBinding.inflate(layoutInflater)
        dialog.setContentView(binding.root)

        // Set data and listeners
        binding.message.text = message
        binding.okaybtn.text = "Retry"
        binding.okaybtn.setOnClickListener {
            if (isInternetAvailable(this)) {
                dialog.dismiss()
            } else {
                val intent = Intent(Settings.Panel.ACTION_INTERNET_CONNECTIVITY)
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                startActivity(intent)
                dialog.dismiss()
            }
        }

        dialog.show()
    }

    private fun showErrorCustomDialog() {
        val dialog = Dialog(this)
        dialog.requestWindowFeature(android.view.Window.FEATURE_NO_TITLE)
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        val inset =
            InsetDrawable(ResourcesCompat.getDrawable(resources, R.drawable.dialogbg, null), 60)
        dialog.window!!.setBackgroundDrawable(inset)
        dialog.window?.setGravity(Gravity.CENTER)
        dialog.setCanceledOnTouchOutside(false)
        dialog.setCancelable(true)

        // Inflate using ViewBinding
        val binding = ErrordialogLayoutBinding.inflate(layoutInflater)
        dialog.setContentView(binding.root)

        // Set data and listeners
        binding.message.text = "An unexpected error occurred!"
        binding.okaybtn.text = "Restart"
        binding.okaybtn.setOnClickListener {
            dialog.dismiss()
        }
        dialog.show()
    }

}