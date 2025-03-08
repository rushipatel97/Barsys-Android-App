package com.app.barsys.activities

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.FragmentPagerAdapter
import androidx.viewpager.widget.ViewPager
import com.app.barsys.R
import com.app.barsys.adapter.MyMixListAdapter
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.database.AppDatabase
import com.app.barsys.fragments.BarsysMixlistFragment
import com.app.barsys.fragments.MyMixListFragment
import com.app.barsys.interfaces.ResponseInterface
import com.app.barsys.models.PreferenceQuestionsModel
import com.app.barsys.models.UserModel
import com.app.barsys.models.UserModelUpdate
import com.app.barsys.utils.Commons
import com.app.barsys.utils.Config
import com.app.barsys.utils.Constants
import com.app.barsys.utils.LoginFlowDialogs
import com.app.barsys.utils.MoreOptionCustomDialog
import com.google.gson.Gson
import com.google.gson.JsonElement
import com.google.gson.JsonObject

class AllMixListActivity : BaseActivity(), ResponseInterface, MyMixListAdapter.DeleteItem {

    private lateinit var backImg: ImageView
    private lateinit var createIv: ImageView
    private lateinit var moreIv: ImageView
    private lateinit var titleTv: TextView
    private lateinit var barsysMixListTv: TextView
    private lateinit var myMixListTv: TextView
    private lateinit var swipeLayout: LinearLayout
    private lateinit var mixlistViewPager: ViewPager
    private var playListId: Int = 0
    private lateinit var fragmentAdapter: ViewPagerAdapter
    private var isFromStarterKit: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_all_mix_list)
        init()
    }

    private fun init() {
        registerScreenName(javaClass.simpleName)

        backImg = findViewById(R.id.back_img)
        titleTv = findViewById(R.id.titleTv)
        createIv = findViewById(R.id.createIv)
        moreIv = findViewById(R.id.moreIv)
        mixlistViewPager = findViewById(R.id.mixlistViewPager)
        barsysMixListTv = findViewById(R.id.barsysMixListTv)
        myMixListTv = findViewById(R.id.myMixListTv)
        swipeLayout = findViewById(R.id.swipeLayout)

        isFromStarterKit = intent.getBooleanExtra(Constants.isFromStarterKit, false)
        if (isFromStarterKit) {
            swipeLayout.visibility = View.GONE
        }

        val buttons = listOf(barsysMixListTv, myMixListTv)
        setViewPager(mixlistViewPager, buttons)

        backImg.setOnClickListener {
            finish()
        }
        createIv.setOnClickListener {
            val intent = Intent(this, CreateEditMixListActivity::class.java)
            intent.putExtra("isFromEdit", false)
            startActivityForResult(intent, 222)
        }
        moreIv.setOnClickListener {
            val customDialog = MoreOptionCustomDialog(this, moreIv)
            customDialog.show()
        }

        buttons.forEachIndexed { index, button ->
            button.setOnClickListener {
                if (index == 1) {
                    if (!Commons.isSuccessLogin(this@AllMixListActivity)) {
                        Commons.showLoginAskingDialog(this@AllMixListActivity)
                        return@setOnClickListener
                    } else {
                        if (!LoginFlowDialogs.checkAllDataUpdatedForNavigation(this@AllMixListActivity)) {
                            return@setOnClickListener
                        }
                    }
                }
                mixlistViewPager.currentItem = index
                updateButtonBackgrounds(index, buttons)
            }
        }

        updateButtonBackgrounds(0, buttons)
        val position = intent.getIntExtra("position", 0)
        mixlistViewPager.setCurrentItem(position, false)
    }

    private fun setViewPager(viewPager: ViewPager, buttons: List<TextView>) {
        fragmentAdapter = ViewPagerAdapter(supportFragmentManager)
        fragmentAdapter.addFragment(BarsysMixlistFragment(isFromStarterKit))
        fragmentAdapter.addFragment(MyMixListFragment())
        viewPager.adapter = fragmentAdapter
        viewPager.offscreenPageLimit = 2
        mixlistViewPager.addOnPageChangeListener(object : ViewPager.OnPageChangeListener {

            override fun onPageScrolled(
                position: Int,
                positionOffset: Float,
                positionOffsetPixels: Int
            ) {
            }

            override fun onPageSelected(position: Int) {
                if (position == 1) {
                    if (!Commons.isSuccessLogin(this@AllMixListActivity)) {
                        Commons.showLoginAskingDialog(this@AllMixListActivity)
                        viewPager.setCurrentItem(0, true)
                        return
                    } else {
                        if (!LoginFlowDialogs.checkAllDataUpdatedForNavigation(this@AllMixListActivity)) {
                            viewPager.setCurrentItem(0, true)
                            return
                        }
                    }
                }

                updateButtonBackgrounds(position, buttons)
            }

            override fun onPageScrollStateChanged(state: Int) {
            }
        })
    }

    private fun updateButtonBackgrounds(selectedIndex: Int, buttons: List<TextView>) {
        buttons.forEachIndexed { index, button ->
            val isSelected = index == selectedIndex
            val backgroundResource =
                if (isSelected) R.drawable.capsule_shape_fill_round_corner else R.color.transparant
            val textColor =
                if (isSelected) resources.getColor(R.color.black) else resources.getColor(R.color.white)
            button.setBackgroundResource(backgroundResource)
            button.setTextColor(textColor)
            if (isSelected) {
                titleTv.text =
                    if (!isFromStarterKit) button.text else this.getString(R.string.cocktailsStarterKit)
            }
            if (selectedIndex == 1) {
                createIv.visibility = View.VISIBLE
            } else {
                createIv.visibility = View.GONE
            }
        }
    }

    private class ViewPagerAdapter constructor(manager: FragmentManager) :
        FragmentPagerAdapter(manager, BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT) {
        private val mFragmentList: MutableList<Fragment> = ArrayList()
        override fun getItem(position: Int): Fragment {
            return mFragmentList[position]
        }

        override fun getCount(): Int {
            return mFragmentList.size
        }

        fun addFragment(fragment: Fragment) {
            mFragmentList.add(fragment)
        }

    }

    override fun getDeleteItemPosition(position: Int, playListId: Int) {
        this.playListId = playListId
        deletePlaylist(
            this,
            playListId,
            Constants.DeleteUserPlaylist
        )
    }

    override fun success(jsonElement: JsonElement?, tag: String?) {
        if (tag.equals(Constants.DeleteUserPlaylist, true)) {
            AppDatabase.getDatabase(this)!!.userPlaylistDao().delete(playListId)
            (fragmentAdapter.getItem(1) as MyMixListFragment).updateAdapter()
        }else if (tag.equals("loginV1", ignoreCase = true)) {
            if (LoginFlowDialogs.isFromLogin) {
                parseLoginSignup(
                    jsonElement,
                    LoginFlowDialogs.isFromLogin,
                    LoginFlowDialogs.phoneString
                )
            } else {
                Toast.makeText(
                    this,
                    resources.getString(R.string.error_msg_number_registerd),
                    Toast.LENGTH_LONG
                ).show()
            }

        } else if (tag.equals("verifyPhone", ignoreCase = true)) {
            if (jsonElement!!.asBoolean) {
                LoginFlowDialogs.confirmCodeDialog(
                    this,
                    LoginFlowDialogs.isFromLogin,
                    LoginFlowDialogs.phoneString
                )
            }
        } else if (tag.equals("verifyPhoneAcc", ignoreCase = true)) {
            if (jsonElement is JsonObject) {
                LoginFlowDialogs.confirmCodeDialog(
                    this,
                    LoginFlowDialogs.isFromLogin,
                    LoginFlowDialogs.phoneString
                )
            }
        } else if (tag.equals("signupOtp", ignoreCase = true)) {
            if (jsonElement!!.asBoolean) {
                Config.setPrefBoolean(Constants.codeVerified, true)
                LoginFlowDialogs.cancelCountDownTimer()

                if (LoginFlowDialogs.isFromLogin) {
                    if (LoginFlowDialogs.checkAllDataUpdated(this)) {
                        val intent = Intent(this, HomeActivity::class.java)
                        intent.putExtra("fromLoginFlow", true)
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                        startActivity(intent)
                        finishAffinity()
                    }
                } else {
                    val userModel = UserModel("", "", "", 0, 0)
                    userModel.phone_number = LoginFlowDialogs.phoneString
                    val jsonString = Gson().toJson(userModel)
                    signUpCallv1(this, userModel, "signupApiCall")
                }
            } else {
                showToast(resources.getString(R.string.str_please_enter_valid_otp));
            }
        } else if (tag.equals("signupApiCall", ignoreCase = true)) {
            parseLoginSignup(jsonElement, false, "")
            showToast(resources.getString(R.string.str_mobile_number_is_registered))
        } else if (tag.equals("updateUser", ignoreCase = true)) {
            val userModelUpdate = UserModelUpdate.getUser(jsonElement!!)
            Config.setPrefLong(Constants.userDob, userModelUpdate!!.dateOfBirth)
            showToast(resources.getString(R.string.str_dob_is_registered))
            LoginFlowDialogs.enterNameDialog(this)
        } else if (tag.equals("updateUserForName", ignoreCase = true)) {
            val userModelUpdate = UserModelUpdate.getUser(jsonElement!!)
            Config.setPrefString(Constants.userName, userModelUpdate!!.username)
            showToast(resources.getString(R.string.str_user_name_is_registered))

            val preferenceOne = Config.getPrefBoolean(Constants.preferenceOne)
            if (!preferenceOne) {
                getPreferenceQuestions(this, "0", Constants.GetPreferenceQuestion)
            } else {
                val intent = Intent(this, HomeActivity::class.java)
                intent.putExtra("fromLoginFlow", true)
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                startActivity(intent)
                finishAffinity()
            }
        } else if (tag.equals(Constants.GetPreferenceQuestion, ignoreCase = true)) {
            val preferenceQuestionList =
                PreferenceQuestionsModel.getPreferenceQuestionList(jsonElement!!)
            if (preferenceQuestionList.isNotEmpty()) {
                LoginFlowDialogs.enterPreferenceOneDialog(this, preferenceQuestionList)
            } else {
                // showToast("No Data Found")
                Handler().postDelayed(kotlinx.coroutines.Runnable {
                    getPreferenceQuestions(
                        this,
                        "1",
                        Constants.GetLastPreferenceQuestion
                    )
                }, 50)
            }
        } else if (tag.equals(Constants.AddPreferenceQuestion, true)) {
            Config.setPrefBoolean(Constants.preferenceOne, true)
            Handler().postDelayed(kotlinx.coroutines.Runnable {
                if (LoginFlowDialogs.preferenceDialog != null && !LoginFlowDialogs.preferenceDialog!!.isShowing) {
                    getPreferenceQuestions(
                        this,
                        "1",
                        Constants.GetLastPreferenceQuestion
                    )
                }
            }, 50)

        } else if (tag.equals(Constants.GetLastPreferenceQuestion, true)) {
            val preferenceQuestionList =
                PreferenceQuestionsModel.getPreferenceQuestionList(jsonElement!!)
            if (preferenceQuestionList.isNotEmpty()) {
                LoginFlowDialogs.enterPreferenceTwoDialog(this, preferenceQuestionList)
            } else {
                showToast("No Data Found")
            }
        } else if (tag.equals(Constants.AddLastPreferenceQuestion, true)) {
            Config.setPrefBoolean(Constants.preferenceOne, true)
            Config.setPrefBoolean(Constants.preferenceTwo, true)
            Handler().postDelayed(kotlinx.coroutines.Runnable {
                if (LoginFlowDialogs.preferenceTwoDialog != null && !LoginFlowDialogs.preferenceTwoDialog!!.isShowing) {
                    showToast(resources.getString(R.string.str_preferences_are_registered))

                    val intent = Intent(this, HomeActivity::class.java)
                    intent.putExtra("fromLoginFlow", true)
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                    startActivity(intent)
                    finishAffinity()
                }
            }, 50)
        }
    }
    override fun error(error: String?, tag: String?) {
        if (tag.equals("loginV1", ignoreCase = true)) {
            if (LoginFlowDialogs.isFromLogin) {
                Commons.showMessage(
                    this, error
                )
            } else {
                verifyphonenumberv1(this, LoginFlowDialogs.phoneString, "verifyPhone")
            }
        }

    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 222 && resultCode == Activity.RESULT_OK) {
            val isTabSelected: Int? = data?.getIntExtra("tab", 0)
            if (isTabSelected != null && isTabSelected != 0) {
                val intent = Intent()
                intent.putExtra("tab", isTabSelected)
                if (isTabSelected == 2) {
                    val fromRecipeDetails: Boolean? =
                        data?.getBooleanExtra("fromRecipeDetails", false)

                    if (fromRecipeDetails == true) {
                        val isFromParentChildCheck: Boolean? =
                            data?.getBooleanExtra("isFromParentChildCheck", false)
                        if (isFromParentChildCheck == true) {
                            val parentChildMapJson = data?.getStringExtra("parentChildMapJson")
                            intent.putExtra("parentChildMapJson", parentChildMapJson)
                            intent.putExtra("isFromParentChildCheck", true)
                        }

                        val recipeId: Int? = data?.getIntExtra("recipeId", 0)
                        val isCustom: Boolean? =
                            data?.getBooleanExtra("isCustom", false)
                        intent.putExtra("recipeId", recipeId)
                        intent.putExtra("fromRecipeDetails", true)
                        intent.putExtra("isCustom", isCustom)
                    }
                }
                setResult(RESULT_OK, intent)
                finish()
                return
            }
            (fragmentAdapter.getItem(1) as MyMixListFragment).updateAdapter()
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
}