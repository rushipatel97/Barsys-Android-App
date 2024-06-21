package com.app.barsys.activities

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.ImageView
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.adapter.BlogPostAdapter
import com.app.barsys.adapter.CrowdFavoriteAdapter
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.database.AppDatabase
import com.app.barsys.models.BlogsModel
import com.app.barsys.models.RecipeModel
import com.app.barsys.utils.AnalyticsEvent
import com.app.barsys.utils.Config
import com.app.barsys.utils.MoreOptionCustomDialog

class CrowdFavoritesListActivity : BaseActivity() {
    private lateinit var backImg: ImageView
    private lateinit var moreIv: ImageView
    private lateinit var crowdFavoriteListRv: RecyclerView
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_crowd_favorites_list)
        init()
        setData()
    }

    private fun setData() {
        val crwodFav: List<RecipeModel> = AppDatabase.getDatabase(
            this
        )!!.recipeDao()!!.crowdFav

        val layoutManager = LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)

        val readyAdapter =
            CrowdFavoriteAdapter(Config.getRecipes(this, crwodFav), this, false)
        crowdFavoriteListRv.layoutManager = layoutManager
        crowdFavoriteListRv.adapter = readyAdapter
        crowdFavoriteListRv.onFlingListener = null
        AnalyticsEvent().setRecipeCountFromVerticalRecyclerView(
            crowdFavoriteListRv,
            this,
            Config.getRecipes(this, crwodFav),
            crowdFavoriteListRv.layoutManager as LinearLayoutManager
        )
    }

    private fun init() {
        backImg = findViewById(R.id.backImg)
        moreIv = findViewById(R.id.moreIv)
        crowdFavoriteListRv = findViewById(R.id.crowdFavoriteListRv)
        backImg.setOnClickListener { finish() }
        moreIv.setOnClickListener {
            val customDialog = MoreOptionCustomDialog(this, moreIv)
            customDialog.show()
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        val isTabSelected: Int? = data?.getIntExtra("tab", 0)
        if (isTabSelected != null && isTabSelected != 0) {
            val intent = Intent()
            intent.putExtra("tab", isTabSelected)
            setResult(RESULT_OK, intent)
            finish()
            return
        }
    }
}