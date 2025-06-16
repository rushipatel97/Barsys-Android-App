package com.app.barsys.activities

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.app.barsys.R
import com.app.barsys.adapter.MixListDetailsAdapter
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.database.AppDatabase
import com.app.barsys.databinding.ActivityShowMixlistBinding
import com.app.barsys.models.BarsModel
import com.app.barsys.models.PostCountModel
import com.app.barsys.models.RecipeIDNameModel
import com.app.barsys.models.RecipeModel
import com.app.barsys.utils.AnalyticsEvent
import com.app.barsys.utils.Config
import com.app.barsys.utils.Constants

class ShowMixlistActivity : AppCompatActivity(),MixListDetailsAdapter.CraftCallBack {
    private lateinit var binding : ActivityShowMixlistBinding
    private var playListId = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding =ActivityShowMixlistBinding.inflate(layoutInflater)
        setContentView(binding.root)
        init()
    }
    private fun init(){

        binding.backImg.setOnClickListener {
            finish()
        }
        if (intent.hasExtra("barBrands")) {
            val barsBrands = intent.getStringExtra("barBrands")
            val recipeList = intent.getParcelableArrayListExtra<RecipeIDNameModel>("recipeList")
            binding.titleTv.text = barsBrands
            val tempRecipeList = ArrayList<RecipeModel>()
            for (recipe in recipeList!!) {
                val recipeTemp =
                    AppDatabase.getDatabase(this)?.recipeDao()?.getFromId(recipe.id!!)
                if (recipeTemp != null) {
                    tempRecipeList.add(recipeTemp)
                }
            }
            val readyAdapter = MixListDetailsAdapter(
                tempRecipeList,
                this,
                this@ShowMixlistActivity
            )
            binding.mixListRv.adapter = readyAdapter
        }
        if (intent.hasExtra("playListId")){
            playListId = intent.getIntExtra("playListId", 0)
            println("playListId $playListId")
            val mixListRecipes = AppDatabase.getDatabase(this)!!.playListRecipeDao()?.getAll(playListId) ?: emptyList()
            val matchedRecipes = mixListRecipes.mapNotNull { link ->
                AppDatabase.getDatabase(this)!!.recipeDao()?.getFromId(link.fkRecipeDisp)
            }

            binding.titleTv.text = AppDatabase.getDatabase(this)?.playlistDao()?.getName(playListId)
            println("Matched MixList: ${matchedRecipes.map { it.name }}")
            val readyAdapter = MixListDetailsAdapter(
                matchedRecipes,
                this,
                this@ShowMixlistActivity
            )
            binding.mixListRv.adapter = readyAdapter
        }


    }
    override fun onCraftClick(recipeId: Int) {}
}