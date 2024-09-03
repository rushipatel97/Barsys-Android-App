package com.app.barsys.activities


import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.View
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

class WelcomeActivity : BaseActivity(), ResponseInterface {

    lateinit var progressBar: ProgressBar
    private val handler = Handler(Looper.getMainLooper())
    private val delayMillis: Long = 100
    private lateinit var createNewAccountTv: TextView
    private lateinit var migrateAccountTv: TextView
    private lateinit var downloadingTv: TextView
    private lateinit var nextTv: TextView
    private lateinit var migrationOptionLayout: LinearLayout
    private lateinit var migrationOptionMainLayout: RelativeLayout
    private var apiCount = 0
    private var versionCount = 0
    var contentType = ""
    var contentId = ""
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
        downloadingTv = findViewById(R.id.downloadingTv)
        migrationOptionMainLayout = findViewById(R.id.migrationOptionMainLayout)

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
        if (apiCount == versionCount) {
            val intent = Intent(this@WelcomeActivity, HomeActivity::class.java)
            intent.putExtra("contentType", contentType)
            intent.putExtra("contentId", contentId)
            startActivity(intent)
            finish()
        }
    }
}