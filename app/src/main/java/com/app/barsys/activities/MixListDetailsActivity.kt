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
import com.app.barsys.models.CuratedIngredientsBaseModel
import com.app.barsys.models.CuratedIngredientsGarnishModel
import com.app.barsys.models.CuratedMixersBaseModel
import com.app.barsys.models.PostCountModel
import com.app.barsys.models.RecipeModel
import com.app.barsys.utils.AnalyticsEvent
import com.app.barsys.utils.Config
import com.app.barsys.utils.Constants
import com.app.barsys.utils.MoreOptionCustomDialog

class MixListDetailsActivity : BaseActivity(), MixListDetailsAdapter.CraftCallBack {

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
                    /* AppDatabase.getDatabase(this)?.recipeDao()?.getFromId(rIds)?.let {
                         recipeModels.add(
                             it
                         )
                     }*/
                    val recipeModel = AppDatabase.getDatabase(this)?.recipeDao()?.getFromId(rIds)
                    if (recipeModel != null) {
                        recipeModels.add(recipeModel)
                    } else {
                        recipeModels.add(setCustomRecipeData(rIds))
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

        val readyAdapter = MixListDetailsAdapter(Config.getRecipes(this, recipeModels), this, this)
        val layoutManager = LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)
        mixListDetailsRv.layoutManager = layoutManager
        mixListDetailsRv.adapter = readyAdapter
        mixListDetailsRv.onFlingListener = null

        AnalyticsEvent().setRecipeCountFromVerticalRecyclerView(
            mixListDetailsRv,
            this,
            Config.getRecipes(this, recipeModels),
            mixListDetailsRv.layoutManager as LinearLayoutManager
        )

        val fkUserId = Config.getPrefInt(Constants.userId)
        val postCountModel = PostCountModel(fkUserId, playListId, "1", 1)
        postCount(this, postCountModel, Constants.PostCountApiCall)
    }

    private fun setCustomRecipeData(recipeId: Int): RecipeModel {
        val userRecipeModel =
            AppDatabase.getDatabase(this)?.userRecipeDao()?.getById(recipeId)!!

        var recipeModel = RecipeModel()
        recipeModel.name = userRecipeModel.name
        recipeModel.additionalInstrucutions = userRecipeModel.additionalInstrucutions
        recipeModel.isCustom = 1
        recipeModel.id = userRecipeModel.id
        recipeModel.image = userRecipeModel.image
        recipeModel.description = userRecipeModel.description
        recipeModel.fkIngredientGlass = userRecipeModel.fkIngrediendGlass
        recipeModel.fkIngredientIce = userRecipeModel.fkIngredientIce
        recipeModel.iceQuantValue = userRecipeModel.iceQuantValue.toDouble()
        recipeModel.authorName = userRecipeModel.authorName
        recipeModel.likedByYou = userRecipeModel.likedByYou

        val mixers: ArrayList<CuratedMixersBaseModel> = ArrayList()

        val userCuratedMixersBaseModels =
            AppDatabase.getDatabase(this)?.userCuratedMixerBaseDao()?.getAll(recipeId)

        for (mixer in userCuratedMixersBaseModels!!) {
            val curatedMixer = CuratedMixersBaseModel()
            curatedMixer.id = mixer.id
            curatedMixer.mixerQuantValue = mixer.mixerQuantValue
            curatedMixer.mixerQuantMetric = mixer.mixerQuantMetric
            curatedMixer.name = mixer.name
            mixers.add(curatedMixer)
        }
        recipeModel.curatedMixersBaseModels = mixers

        val bases: ArrayList<CuratedIngredientsBaseModel> = ArrayList()

        val userCuratedIngredientsBaseModel =
            AppDatabase.getDatabase(this)?.userCuratedIngredientsBaseDao()?.getAll(recipeId)

        for (mixer in userCuratedIngredientsBaseModel!!) {
            val curatedMixer = CuratedIngredientsBaseModel()
            curatedMixer.id = mixer.id
            curatedMixer.baseQuantValue = mixer.baseQuantValue!!.toDouble()
            curatedMixer.name = mixer.name
            bases.add(curatedMixer)
        }
        recipeModel.curatedIngredientsBaseModels = bases

        val garnishes: ArrayList<CuratedIngredientsGarnishModel> = ArrayList()

        val userCuratedIngredientsGarnishModels =
            AppDatabase.getDatabase(this)?.userCuratedIngredientsGarnishDao()
                ?.getAllById(recipeId)

        for (mixer in userCuratedIngredientsGarnishModels!!) {
            if (mixer.requiredExtra == 1) {
                val curatedMixer = CuratedIngredientsGarnishModel()
                curatedMixer.name = AppDatabase.getDatabase(this)?.garnishDao()
                    ?.getNameById(mixer.fkIngredientGarnish)
                curatedMixer.fkIngredientGarnish = mixer.fkIngredientGarnish
                curatedMixer.garnishQuantValue = mixer.garnishQuantValue!!.toDouble()
                curatedMixer.garnishQuantMetric = mixer.garnishQuantMetric!!.toInt()
                curatedMixer.requiredExtra = mixer.requiredExtra
                garnishes.add(curatedMixer)
            }

        }
        recipeModel.curatedIngredientsGarnishModels = garnishes
        return recipeModel
    }

    private fun init() {
        registerScreenName(javaClass.simpleName)

        backImg = findViewById(R.id.back_img)
        titleTv = findViewById(R.id.titleTv)
        mixListDetailsRv = findViewById(R.id.mixListDetailsRv)
        editIv = findViewById(R.id.editIv)
       // moreIv = findViewById(R.id.moreIv)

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

       /* moreIv.setOnClickListener {
            val customDialog = MoreOptionCustomDialog(this, moreIv)
            customDialog.show()
        }*/
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 222 && resultCode == Activity.RESULT_OK) {
            setData()
            setResult(RESULT_OK)
        } else if (requestCode == Constants.MoreOptionRequestCode && resultCode == Activity.RESULT_OK) {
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
            }
        }
    }

    override fun onCraftClick(recipeId: Int) {
        TODO("Not yet implemented")
    }
}