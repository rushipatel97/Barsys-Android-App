package com.app.barsys.activities

import android.content.Context
import android.content.Intent
import android.os.AsyncTask
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.adapter.AddLiquorMixerAdapter
import com.app.barsys.adapter.ExploreRecipeAdapter
import com.app.barsys.adapter.ExploreRecipeDetailsAdapter
import com.app.barsys.adapter.ExploreRecipeListAdapter
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.database.AppDatabase
import com.app.barsys.database.IngredientsTable
import com.app.barsys.database.MixersTable
import com.app.barsys.database.PlayListsTable
import com.app.barsys.models.BlogPostModel
import com.app.barsys.models.LiquorAndMixerItemModel
import com.app.barsys.models.UserRecipeModel
import com.app.barsys.utils.Constants
import com.app.barsys.utils.MyProgressDialog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ExploreRecipeActivity : BaseActivity() {

    private lateinit var back_img: ImageView
    private lateinit var likeImg: ImageView
    private lateinit var recipeListRv: RecyclerView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_explore_recipe)
        init()
        setData()
    }

    private fun setData() {
        var playListCategoryModels: List<PlayListsTable> = arrayListOf()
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
        }


    }

    private fun init() {
        back_img = findViewById(R.id.back_img)
        likeImg = findViewById(R.id.like_img)
        recipeListRv = findViewById(R.id.recipeListRv)

        back_img.setOnClickListener { finish() }

        likeImg.setOnClickListener {
            val intent = Intent(this, MyFavoritesActivity::class.java)
            startActivity(intent)
        }
    }
}