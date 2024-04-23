package com.app.barsys.activities

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.adapter.MixListDetailsAdapter
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.database.AppDatabase
import com.app.barsys.database.UserPlayListsTable
import com.app.barsys.fragments.MyMixListFragment
import com.app.barsys.models.RecipeModel
import com.app.barsys.utils.Config
import com.app.barsys.utils.Constants
import com.app.barsys.utils.MoreOptionCustomDialog

class MixListDetailsActivity : BaseActivity() {

    private lateinit var backImg: ImageView
    private lateinit var editIv: ImageView
    private lateinit var moreIv: ImageView
    private lateinit var titleTv: TextView
    private lateinit var mixListDetailsRv: RecyclerView
    var playListId = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_mix_list_details)
        init()
        setData()
    }

    private fun setData() {
        playListId = intent.getIntExtra("playListId", 0)
        val isFromMyMixList = intent.getBooleanExtra("isFromMyMixList", false)
        val recipeModels: ArrayList<RecipeModel> = ArrayList()
        if (isFromMyMixList) {
            editIv.visibility = View.VISIBLE
            val recipeIds = AppDatabase.getDatabase(this)?.userPlaylistRecipeDao()?.getAllIds(
                playListId, Config.getPrefInt(
                    Constants.userId
                )
            )
            titleTv.text = AppDatabase.getDatabase(this)?.userPlaylistDao()?.getName(playListId)
            if (recipeIds != null) {
                for (rIds in recipeIds) {
                    AppDatabase.getDatabase(this)?.recipeDao()?.getFromId(rIds)?.let {
                        recipeModels.add(
                            it
                        )
                    }
                }
            }
        } else {
            editIv.visibility = View.GONE
            val recipeIds = AppDatabase.getDatabase(this)?.playListRecipeDao()?.getAll(playListId)

            titleTv.text = AppDatabase.getDatabase(this)?.playlistDao()?.getName(playListId)


            if (recipeIds != null) {
                for (rIds in recipeIds) {
                    AppDatabase.getDatabase(this)?.recipeDao()?.getFromId(rIds.fkRecipeDisp)?.let {
                        recipeModels.add(
                            it
                        )
                    }
                }
            }
        }


        val readyAdapter = MixListDetailsAdapter(Config.getRecipes(this, recipeModels), this)
        val layoutManager = LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)
        mixListDetailsRv.layoutManager = layoutManager
        mixListDetailsRv.adapter = readyAdapter
        mixListDetailsRv.onFlingListener = null
    }

    private fun init() {
        backImg = findViewById(R.id.back_img)
        titleTv = findViewById(R.id.titleTv)
        mixListDetailsRv = findViewById(R.id.mixListDetailsRv)
        editIv = findViewById(R.id.editIv)
        moreIv = findViewById(R.id.moreIv)

        backImg.setOnClickListener {
            finish()
        }
        editIv.setOnClickListener {
            val userPlayList = AppDatabase.getDatabase(this)?.userPlaylistDao()?.getAllRecipe(
                Config.getPrefInt(
                    Constants.userId
                )
            )

            var categoryPlayListsTable = UserPlayListsTable()
            for (userPlayListsTable in userPlayList!!) {
                if (userPlayListsTable.playListId == playListId) {
                    categoryPlayListsTable = userPlayListsTable
                    break
                }
            }

            val intent = Intent(this, CreateEditMixListActivity::class.java)
            intent.putExtra("isFromEdit", true)
            intent.putExtra("mixListName", titleTv.text.toString())
            intent.putExtra("categoryPlayListsTable", categoryPlayListsTable)
            startActivityForResult(intent, 222)
        }
        moreIv.setOnClickListener {
            val customDialog = MoreOptionCustomDialog(this, moreIv)
            customDialog.setCraftClickListener {
                val intent = Intent()
                intent.putExtra("tab", 1)
                setResult(RESULT_OK, intent)
                finish()
            }
            customDialog.setCreateClickListener {
                val intent = Intent()
                intent.putExtra("tab", 2)
                setResult(RESULT_OK, intent)
                finish()
            }
            customDialog.setExploreClickListener {
                val intent = Intent()
                intent.putExtra("tab", 3)
                setResult(RESULT_OK, intent)
                finish()
            }
            customDialog.setMyBarClickListener {
                val intent = Intent()
                intent.putExtra("tab", 4)
                setResult(RESULT_OK, intent)
                finish()
            }
            customDialog.setSearchClickListener {
                val intent = Intent()
                intent.putExtra("tab", 5)
                setResult(RESULT_OK, intent)
                finish()
            }

            customDialog.show()
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 222 && resultCode == Activity.RESULT_OK) {
            setData()
            setResult(RESULT_OK)
        }
    }
}