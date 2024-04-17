package com.app.barsys.activities

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.adapter.MixListDetailsAdapter
import com.app.barsys.database.AppDatabase
import com.app.barsys.models.RecipeModel
import com.app.barsys.utils.Config

class MixListDetailsActivity : AppCompatActivity() {

    private lateinit var backImg: ImageView
    private lateinit var editIv: ImageView
    private lateinit var titleTv: TextView
    private lateinit var mixListDetailsRv: RecyclerView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_mix_list_details)
        init()
        setData()
    }

    private fun setData() {
        val playListId = intent.getIntExtra("playListId", 0)
        val recipeIds = AppDatabase.getDatabase(this)?.playListRecipeDao()?.getAll(playListId)

        titleTv.text = AppDatabase.getDatabase(this)?.playlistDao()?.getName(playListId)

        val recipeModels: ArrayList<RecipeModel> = ArrayList()
        if (recipeIds != null) {
            for (rIds in recipeIds) {
                AppDatabase.getDatabase(this)?.recipeDao()?.getFromId(rIds.fkRecipeDisp)?.let {
                    recipeModels.add(
                        it
                    )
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

        backImg.setOnClickListener {
            finish()
        }
        editIv.setOnClickListener {
            val intent = Intent(this, CreateEditMixListActivity::class.java)
            intent.putExtra("isFromCreateMixList", false)
            intent.putExtra("mixListName", titleTv.text.toString())
            startActivity(intent)
        }
    }
}