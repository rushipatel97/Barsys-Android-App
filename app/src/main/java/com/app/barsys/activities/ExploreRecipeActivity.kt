package com.app.barsys.activities

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.adapter.ExploreRecipeListAdapter
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.database.AppDatabase
import com.app.barsys.database.PlayListsTable
import com.app.barsys.utils.AnalyticsEvent
import com.app.barsys.utils.Constants
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ExploreRecipeActivity : BaseActivity() {

    private lateinit var back_img: ImageView
    private lateinit var likeImg: ImageView
    private lateinit var recipeListRv: RecyclerView
    var playListCategoryModels: List<PlayListsTable> = arrayListOf()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_explore_recipe)
        init()
        setData()
    }

    private fun setData() {

        GlobalScope.launch(Dispatchers.Main) {
            val data = withContext(Dispatchers.IO) {
                playListCategoryModels =
                    AppDatabase.getDatabase(this@ExploreRecipeActivity)!!.playlistDao()!!.all
            }

            val layoutManager =
                LinearLayoutManager(this@ExploreRecipeActivity, LinearLayoutManager.VERTICAL, false)

            val readyAdapter = ExploreRecipeListAdapter(
                this@ExploreRecipeActivity,
                playListCategoryModels as ArrayList<PlayListsTable>
            )
            recipeListRv.layoutManager = layoutManager
            recipeListRv.adapter = readyAdapter

            AnalyticsEvent().setPostCountFromVerticalRecyclerView(
                recipeListRv, this@ExploreRecipeActivity, null, playListCategoryModels,
                recipeListRv.layoutManager as LinearLayoutManager
            )
        }


    }

    private fun init() {
        back_img = findViewById(R.id.back_img)
        likeImg = findViewById(R.id.like_img)
        recipeListRv = findViewById(R.id.recipeListRv)

        back_img.setOnClickListener { finish() }

        likeImg.setOnClickListener {
            val intent = Intent(this, MyFavoritesActivity::class.java)
            startActivityForResult(intent,Constants.MoreOptionRequestCode)
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == Constants.MoreOptionRequestCode && resultCode == Activity.RESULT_OK) {
            val isTabSelected: Int? = data?.getIntExtra("tab", 0)
            if (isTabSelected != null && isTabSelected != 0) {
                val intent = Intent()
                intent.putExtra("tab", isTabSelected)

                if (isTabSelected == 2) {
                    val fromRecipeDetails: Boolean? =
                        data?.getBooleanExtra("fromRecipeDetails", false)

                    if (fromRecipeDetails == true) {
                        val recipeId: Int? = data?.getIntExtra("recipeId", 0)
                        val isCustom: Boolean? =
                            data?.getBooleanExtra("isCustom", false)
                        intent.putExtra("recipeId", recipeId)
                        intent.putExtra("fromRecipeDetails", true)
                        intent.putExtra("isCustom", isCustom)

                        val isFromParentChildCheck: Boolean? =
                            data?.getBooleanExtra("isFromParentChildCheck", false)
                        if (isFromParentChildCheck == true) {
                            val parentChildMapJson = data?.getStringExtra("parentChildMapJson")
                            intent.putExtra("parentChildMapJson", parentChildMapJson)
                            intent.putExtra("isFromParentChildCheck", true)
                        }
                    }
                }

                setResult(RESULT_OK, intent)
                finish()
                return
            }

            setData()

        }

    }
}