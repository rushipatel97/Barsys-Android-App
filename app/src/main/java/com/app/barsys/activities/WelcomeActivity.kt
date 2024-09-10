package com.app.barsys.activities


import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.RelativeLayout
import android.widget.TextView
import com.app.barsys.R
import com.app.barsys.application.BarsysApplication
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.database.AppDatabase
import com.app.barsys.interfaces.ResponseInterface
import com.app.barsys.models.BlogsModel
import com.app.barsys.models.ExploreVideoModel
import com.app.barsys.models.MixologistModel
import com.app.barsys.services.BluetoothService
import com.app.barsys.utils.Config
import com.app.barsys.utils.Config.Companion.getPrefString
import com.app.barsys.utils.Constants
import com.app.barsys.utils.Constants.authToken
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
                versionCount = 3
                downloadingTv.text = "Gathering cocktail information…Please wait"
                infoLayout.visibility = View.VISIBLE
                startTimer()

                getExploreVideos(this, Constants.GetExploreVideos)
                getBlogs(this, Constants.GetBlogs)
                getMixologists(this, Constants.UserMixlogists)
            } else {
                handler.postDelayed(runnable, delayMillis)
            }
        } else {
            handler.postDelayed(runnable, delayMillis)
        }

    }

    private fun init() {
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

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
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

    private val runnable = object : Runnable {
        override fun run() {
            handler.postDelayed(this, delayMillis)
            var progress = progressBar.progress
            progress += 10
            progressBar.progress = progress
            if (progress == 100) {
                handler.removeCallbacks(this)

                showUserMigrationOption()

                /* val intent = Intent(this@WelcomeActivity, LoginActivity::class.java)
                 intent.putExtra("isFromLogin", true)
                 startActivity(intent)
                 finish()*/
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
            val intent = Intent(
                this,
                TermsConditionsScreen::class.java
            )
            intent.putExtra("url", "https://smart.link/8yxm4ltsvnxbg")
            intent.putExtra("terms", "Migrate my account")
            startActivity(intent)
        }
        createNewAccountTv.setOnClickListener {
            val intent = Intent(this@WelcomeActivity, LoginActivity::class.java)
            intent.putExtra("isFromLogin", false)
            startActivity(intent)
        }

    }

    private fun checkAllDataUpdated(): Boolean {
        val dateOfBirth = Config.getPrefLong(Constants.userDob)
        val userName = Config.getPrefString(Constants.userName)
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
            incrementApiCall()
        } else if (tag.equals(Constants.GetBlogs, ignoreCase = true)) {
            val blogsModels: ArrayList<BlogsModel> = BlogsModel.getBlogs(jsonElement!!)
            AppDatabase.getDatabase(this)!!.blogsDao()!!.deleteAll()
            AppDatabase.getDatabase(this)!!.blogsDao()!!.insertAll(blogsModels)

            incrementApiCall()
        } else if (tag.equals(Constants.UserMixlogists, ignoreCase = true)) {
            val mixologistModels: ArrayList<MixologistModel> =
                MixologistModel.getMixologists(jsonElement!!)
            AppDatabase.getDatabase(this)!!.mixologistsDao()!!.deleteAll()
            AppDatabase.getDatabase(this)!!.mixologistsDao()!!.insertAll(mixologistModels)

            incrementApiCall()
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
}