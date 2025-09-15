package com.app.barsys.activities

import android.app.Activity
import android.app.Dialog
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.Window
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.adapter.MyDrinkDetailsAdapter
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.database.AppDatabase
import com.app.barsys.interfaces.BarsysInterfaces
import com.app.barsys.interfaces.ResponseInterface
import com.app.barsys.models.UserCuratedIngredientsBaseModel
import com.app.barsys.models.UserCuratedIngredientsGarnishModel
import com.app.barsys.models.UserCuratedMixersBaseModel
import com.app.barsys.models.UserRecipeModel
import com.app.barsys.rest.ApiClient
import com.app.barsys.utils.AnalyticsEvent
import com.app.barsys.utils.Config
import com.app.barsys.utils.Config.Companion.getPrefInt
import com.app.barsys.utils.Config.Companion.getPrefString
import com.app.barsys.utils.Constants
import com.app.barsys.utils.Constants.UserRecipeGetApiCall2
import com.app.barsys.utils.Constants.phoneNumber
import com.app.barsys.utils.MoreOptionCustomDialog
import com.google.gson.JsonElement
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class MyDrinksActivity : BaseActivity(), ResponseInterface, MyDrinkDetailsAdapter.DeleteCount {

    private lateinit var myDrinksRv: RecyclerView
    private val filterRecipeModels: ArrayList<UserRecipeModel> = java.util.ArrayList()
    private lateinit var moreIv: ImageView
    private lateinit var noDataFoundTv: TextView
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_my_drinks)

        init()
        getUserCustomRecipeApicall(this, UserRecipeGetApiCall2)
    }

    private fun init() {
        myDrinksRv = findViewById(R.id.myDrinksRv)
        moreIv = findViewById(R.id.moreIv)
        noDataFoundTv = findViewById(R.id.noDataFoundTv)
        val backImg: ImageView = findViewById(R.id.backImg)

        backImg.setOnClickListener {
            finish()
        }
        moreIv.setOnClickListener {
            val customDialog = MoreOptionCustomDialog(this, moreIv)
            customDialog.show()
        }
    }

    override fun success(jsonElement: JsonElement?, tag: String?) {
        if (tag.equals(UserRecipeGetApiCall2, ignoreCase = true)) {
            var recipeModels: java.util.ArrayList<UserRecipeModel> =
                UserRecipeModel().getAllUserRecipe(jsonElement!!)
            if (recipeModels.isNotEmpty()) {
                noDataFoundTv.visibility = View.GONE
                myDrinksRv.visibility = View.VISIBLE
                AppDatabase.getDatabase(this)?.userRecipeDao()?.deleteAll()
                AppDatabase.getDatabase(this)?.userCuratedIngredientsBaseDao()?.deleteAll()
                AppDatabase.getDatabase(this)?.userCuratedMixerBaseDao()?.deleteAll()
                AppDatabase.getDatabase(this)?.userCuratedIngredientsGarnishDao()?.deleteAll()
                AppDatabase.getDatabase(this)?.userRecipeDao()?.insertAll(recipeModels)
                val ingre: java.util.ArrayList<UserCuratedIngredientsBaseModel> =
                    java.util.ArrayList<UserCuratedIngredientsBaseModel>()
                for (i in recipeModels.indices) {
                    for (k in 0 until recipeModels[i].userCuratedIngredientsBaseModels.size) {
                        recipeModels[i].userCuratedIngredientsBaseModels.get(k).name =
                            AppDatabase.getDatabase(this)?.ingredientsDao()?.getName(
                                recipeModels[i].userCuratedIngredientsBaseModels.get(k).fkIngredientBase
                            )
                    }
                    ingre.addAll(recipeModels[i].userCuratedIngredientsBaseModels)
                }
                AppDatabase.getDatabase(this)?.userCuratedIngredientsBaseDao()?.insertAll(ingre)
                val mixers: java.util.ArrayList<UserCuratedMixersBaseModel> =
                    java.util.ArrayList<UserCuratedMixersBaseModel>()
                for (i in recipeModels.indices) {
                    for (k in 0 until recipeModels[i].userCuratedMixersBaseModels.size) {
                        recipeModels[i].userCuratedMixersBaseModels.get(k).name =
                            AppDatabase.getDatabase(this)?.mixersDao()?.getName(
                                recipeModels[i].userCuratedMixersBaseModels.get(k).fkIngredientMixer
                            )
                    }
                    mixers.addAll(recipeModels[i].userCuratedMixersBaseModels)
                }
                AppDatabase.getDatabase(this)?.userCuratedMixerBaseDao()?.insertAll(mixers)
                val garni: java.util.ArrayList<UserCuratedIngredientsGarnishModel> =
                    java.util.ArrayList<UserCuratedIngredientsGarnishModel>()
                for (i in recipeModels.indices) {
                    garni.addAll(recipeModels[i].userCuratedIngredientsGarnishModels)
                }
                AppDatabase.getDatabase(this)?.userCuratedIngredientsGarnishDao()?.insertAll(garni)
                val userId: Int = getPrefInt(Constants.userId)
                val recipeModelss: List<UserRecipeModel> = Config.getUserRecipes(
                    this,
                    AppDatabase.getDatabase(this)?.userRecipeDao()?.getAll(userId)!!
                )
                AppDatabase.getDatabase(this)?.userRecipeDao()?.update(recipeModelss)

                recipeModels = AppDatabase.getDatabase(this)?.userRecipeDao()
                    ?.getAll(userId) as ArrayList<UserRecipeModel>
                filterRecipeModels.clear()
                filterRecipeModels.addAll(recipeModels)
                filterRecipeModels.reverse()

                val readyAdapter = MyDrinkDetailsAdapter(filterRecipeModels, this, this)
                myDrinksRv.layoutManager = LinearLayoutManager(this)
                myDrinksRv.adapter = readyAdapter

                AnalyticsEvent().setCustomRecipeCountFromVerticalRecyclerView(
                    myDrinksRv,
                    this,
                    filterRecipeModels,
                    myDrinksRv.layoutManager as LinearLayoutManager
                )
            } else {
                noDataFoundTv.visibility = View.VISIBLE
                myDrinksRv.visibility = View.GONE
            }

        } else if (tag.equals(Constants.DeleteUserRecipe, ignoreCase = true)) {
            showToast(getString(R.string.recipeDeletedSuccessfully))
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
                    val fromRecipeDetails: Boolean =
                        data.getBooleanExtra("fromRecipeDetails", false)

                    if (fromRecipeDetails == true) {
                        val recipeId: Int = data.getIntExtra("recipeId", 0)
                        val isCustom: Boolean =
                            data.getBooleanExtra("isCustom", false)
                        intent.putExtra("recipeId", recipeId)
                        intent.putExtra("fromRecipeDetails", true)
                        intent.putExtra("isCustom", isCustom)

                        val isFromParentChildCheck: Boolean =
                            data.getBooleanExtra("isFromParentChildCheck", false)
                        if (isFromParentChildCheck == true) {
                            val parentChildMapJson = data.getStringExtra("parentChildMapJson")
                            intent.putExtra("parentChildMapJson", parentChildMapJson)
                            intent.putExtra("isFromParentChildCheck", true)
                        }
                    }
                }

                setResult(RESULT_OK, intent)
                finish()
                return
            }
            val id: Int? = data?.getIntExtra("id", 0)
            if (id != null && id != 0) {
                val isLike: Int = data.getIntExtra("isLike", 0)
                filterRecipeModels.filter { it.id == id }.map { it.likedByYou = isLike }
                val returnIntent = Intent()
                returnIntent.putExtra("id", id)
                returnIntent.putExtra("isLike", isLike)
                setResult(RESULT_OK, returnIntent)
                myDrinksRv.adapter?.notifyDataSetChanged()
                return
            }
            getUserCustomRecipeApicall(this, UserRecipeGetApiCall2)

        }
    }

    override fun onDeleteCount(position: Int) {
        checkUserAccountStatus(position)
    }
    fun checkUserAccountStatus(position: Int) {
        val phoneNumber = getPrefString(phoneNumber)
        if (phoneNumber.isNullOrEmpty()) {
            return
        }

        val apiService: BarsysInterfaces = ApiClient.client?.create(BarsysInterfaces::class.java)!!
        val call: Call<JsonElement> =
            apiService.serviceCall("user/loginv1?phone_number=$phoneNumber")

        call.enqueue(object : Callback<JsonElement> {
            override fun onResponse(call: Call<JsonElement>, response: Response<JsonElement>) {
                Log.e("UserCheck==> ", "${response.body()}")
                if (response.isSuccessful) {
                    try {
                        val json = response.body()?.asJsonObject
                        if (filterRecipeModels.isNotEmpty()) {
                            AppDatabase.getDatabase(this@MyDrinksActivity)?.userRecipeDao()
                                ?.delete(filterRecipeModels[position].id)
                            Constants.isCustomRecipeAdded = true
                            filterRecipeModels.removeAt(position)
                            if (filterRecipeModels.isEmpty()) {
                                noDataFoundTv.visibility = View.VISIBLE
                                myDrinksRv.visibility = View.GONE
                            }

                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }else{
                    showAccountDeletedDialog()
                }
            }

            override fun onFailure(call: Call<JsonElement>, t: Throwable) {
                Log.e("UserCheck", "Failed: ${t.message}")
            }
        })
    }
     fun showAccountDeletedDialog() {
        if (isFinishing || isDestroyed) return

        val dialog = Dialog(this, R.style.CustomDialogStyle)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(false)
        dialog.setContentView(R.layout.dialog_account_deleted)

        val messageText = dialog.findViewById<TextView>(R.id.messageText)
        val logoutBT = dialog.findViewById<TextView>(R.id.logoutBT)
        messageText.text = "Account not found"
        logoutBT.setOnClickListener {
            dialog.dismiss()
            logout()
        }
        dialog.show()
    }
}