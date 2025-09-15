package com.app.barsys.fragments

import android.app.Activity
import android.app.Dialog
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.activities.AddLiquorAndMixerActivity
import com.app.barsys.activities.HomeActivity
import com.app.barsys.activities.MyBarActivity
import com.app.barsys.activities.MyFavoritesActivity
import com.app.barsys.adapter.SelectedLiquorInventoryAdapter
import com.app.barsys.adapter.SelectedMixerInventoryAdapter
import com.app.barsys.application.BarsysApplication
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.database.AppDatabase
import com.app.barsys.database.UserInventoryBaseModel
import com.app.barsys.database.UserInventoryMixerModel
import com.app.barsys.interfaces.BarsysInterfaces
import com.app.barsys.models.LiquorAndMixerItemModel
import com.app.barsys.rest.ApiClient
import com.app.barsys.services.BluetoothService
import com.app.barsys.utils.AppPreferences
import com.app.barsys.utils.Config
import com.app.barsys.utils.Config.Companion.getPrefString
import com.app.barsys.utils.Config.Companion.setPrefBoolean
import com.app.barsys.utils.Constants
import com.app.barsys.utils.Constants.introScreens
import com.app.barsys.utils.Constants.phoneNumber
import com.app.barsys.utils.LoginFlowDialogs
import com.google.gson.JsonElement
import com.urbanairship.UAirship
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class MyBarFragment : Fragment(), SelectedLiquorInventoryAdapter.DeleteItem,
    SelectedMixerInventoryAdapter.DeleteItem {
    private lateinit var likeImg: ImageView
    private lateinit var backImg: ImageView
    private lateinit var userImg: ImageView
    private lateinit var barsysImg: ImageView
    private lateinit var bluetoothImg: ImageView

    //    private lateinit var myBarInfoIv: ImageView
    private var isLike = false
    private lateinit var addLiquorLayout: RelativeLayout
    private lateinit var myBarMainLayout: RelativeLayout
    private lateinit var topLayout: RelativeLayout
    private lateinit var myMixerLayout: RelativeLayout
    private lateinit var myLiquorSelectRv: RecyclerView
    private lateinit var myMixerSelectRv: RecyclerView
    private lateinit var myLiquorTextTv: TextView
    private lateinit var liquorCountTv: TextView
    private lateinit var myMixerTextTv: TextView
    private lateinit var mixerCountTv: TextView
    private lateinit var llHeadline: LinearLayout
    private lateinit var headerIconLayout: LinearLayout
    private lateinit var ivBack: ImageView
    private lateinit var ivInfo: ImageView
    private lateinit var tvMenuInfo: TextView
    private lateinit var backgroundView: View

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_my_bar, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        init(view)

        setAdapters()
    }

    private fun init(view: View) {
        likeImg = view.findViewById(R.id.likeImg)
        backImg = view.findViewById(R.id.backImg)
        userImg = view.findViewById(R.id.userImg)
        barsysImg = view.findViewById(R.id.barsysImg)
//        myBarInfoIv = view.findViewById(R.id.myBarInfoIv)
        backgroundView = view.findViewById(R.id.backgroundView)
        myBarMainLayout = view.findViewById(R.id.myBarMainLayout)
        topLayout = view.findViewById(R.id.topLayout)
        bluetoothImg = view.findViewById(R.id.bluetoothImg)
        addLiquorLayout = view.findViewById(R.id.addLiquorLayout)
        myMixerLayout = view.findViewById(R.id.myMixerLayout)
        myLiquorSelectRv = view.findViewById(R.id.myLiquorSelectRv)
        myMixerSelectRv = view.findViewById(R.id.myMixerSelectRv)
        myLiquorTextTv = view.findViewById(R.id.myLiquorTextTv)
        liquorCountTv = view.findViewById(R.id.liquorCountTv)
        myMixerTextTv = view.findViewById(R.id.myMixerTextTv)
        mixerCountTv = view.findViewById(R.id.mixerCountTv)
        llHeadline = view.findViewById(R.id.llHeadline)
        ivBack = view.findViewById(R.id.ivBack)
        ivInfo = view.findViewById(R.id.ivInfo)
        tvMenuInfo = view.findViewById(R.id.tvMenuInfo)
        headerIconLayout = view.findViewById(R.id.headerIconLayout)

        val arg = arguments
        if (arg != null && arg.containsKey(Constants.isFromControlCenter)) {
            val isFromControlCenter = arg.getBoolean(Constants.isFromControlCenter)
            if (isFromControlCenter) {
                barsysImg.visibility = View.GONE
                ivBack.visibility = View.VISIBLE
                userImg.visibility = View.GONE
            }
            ivBack.setOnClickListener {
                (activity as MyBarActivity).finishMyBarActivity()
            }
        }

        addLiquorLayout.setOnClickListener {
            checkUserAccountStatus(true)

        }

        myMixerLayout.setOnClickListener {
            checkUserAccountStatus(false)

        }

        likeImg.setOnClickListener {
            val intent = Intent(requireActivity(), MyFavoritesActivity::class.java)
            startActivity(intent)
        }
        ivInfo.setOnClickListener {
            Config.showCustomDialogForScreenInfo(ivInfo, requireContext(), 1)
        }

        bluetoothImg.setOnClickListener {
            if (activity is HomeActivity) {
                (activity as HomeActivity).clickOnBluetooth()
            } else if (activity is MyBarActivity) {
                (activity as MyBarActivity).callFunctionAtHomeActivity()
                (activity as MyBarActivity).finish()
            }
        }
        if (activity is HomeActivity) {
            myBarMainLayout.setBackgroundColor(resources.getColor(R.color.transparant))
            backgroundView.visibility = View.GONE
            headerIconLayout.visibility = View.GONE
            topLayout.setBackgroundColor(resources.getColor(R.color.transparant))
        } else {
            headerIconLayout.visibility = View.VISIBLE
        }

        backImg.setOnClickListener {
            requireActivity().finish()
        }
        if (BarsysApplication.whichDeviceSelect == Constants.IS_BARSYS_360) {
            backImg.visibility = View.GONE
            barsysImg.visibility = View.GONE
            userImg.visibility = View.GONE
        } else {
            backImg.visibility = View.GONE
            barsysImg.visibility = View.GONE
//            userImg.visibility = View.VISIBLE
            userImg.visibility = View.GONE
        }

        userImg.setOnClickListener {
            if (activity is HomeActivity) {
                (activity as HomeActivity).callDrawerMethod()
            }
        }
    }

    fun setBluetoothIcon() {
        if (BluetoothService.mBindedService != null && BluetoothService.mBindedService!!.btConnect) {
            bluetoothImg.setImageDrawable(requireContext().resources.getDrawable(R.drawable.bluetooth_enable))
        } else {
            bluetoothImg.setImageDrawable(requireContext().resources.getDrawable(R.drawable.bluetooth_disable))
        }
    }

    override fun onResume() {
        super.onResume()
        (requireActivity() as? BaseActivity)?.checkUserStatus(requireContext())
        setBluetoothIcon()
        setAdapters()
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 111 && resultCode == Activity.RESULT_OK) {
            setAdapters()
            if (activity is MyBarActivity) {
                val intent = Intent()
                intent.putExtra("isNeedToRefreshMyBar", true)
                (activity as MyBarActivity).setResult(AppCompatActivity.RESULT_OK, intent)
            }
        } else if (requestCode == 1111 && resultCode == Activity.RESULT_OK) {
            val tabPosition = data?.getIntExtra("tab", 0)
            if (tabPosition == 0) {
                setAdapters()
                if (activity is MyBarActivity) {
                    val intent = Intent()
                    intent.putExtra("isNeedToRefreshMyBar", true)
                    (activity as MyBarActivity).setResult(AppCompatActivity.RESULT_OK, intent)
                }
            } else {
                if (activity is HomeActivity) {
                    (activity as HomeActivity).setTab(tabPosition!!)
                } else if (activity is MyBarActivity) {
                    (activity as MyBarActivity).updateTabScreen(tabPosition!!)
                }
            }

        }
    }

    private fun setAdapters() {
        var userInventoryBaseModels: MutableList<UserInventoryBaseModel> = AppDatabase.getDatabase(
            requireActivity()
        )?.userInventoryBaseDao()?.allCurated!!
        val userInventoryMixerModels: MutableList<UserInventoryMixerModel> =
            AppDatabase.getDatabase(
                requireActivity()
            )?.userInventoryMixerDao()?.allCurated!!
        val userInventoryBaseModels1: List<UserInventoryBaseModel> = AppDatabase.getDatabase(
            requireActivity()
        )?.userInventoryBaseDao()?.allUser!!
        val userInventoryMixerModels1: List<UserInventoryMixerModel> = AppDatabase.getDatabase(
            requireActivity()
        )?.userInventoryMixerDao()?.allUser!!
        for (i in userInventoryBaseModels.indices) {
            userInventoryBaseModels[i].name =
                AppDatabase.getDatabase(requireActivity())?.buParentIngredientDao()
                    ?.getName(userInventoryBaseModels[i].fkIngredientBase)
        }
        for (i in userInventoryMixerModels.indices) {
//            userInventoryMixerModels[i].name =
//                AppDatabase.getDatabase(requireActivity())?.mixersDao()?.getName(
//                    userInventoryMixerModels[i].fkIngredientMixer
//                )
            userInventoryMixerModels[i].name =
                AppDatabase.getDatabase(requireActivity())?.buParentIngredientDao()?.getName(
                    userInventoryMixerModels[i].fkIngredientMixer
                )
        }
        for (i in userInventoryBaseModels1.indices) {
            userInventoryBaseModels1[i].name =
                AppDatabase.getDatabase(requireActivity())?.userBaseDao()
                    ?.getBaseName(userInventoryBaseModels1[i].fkNewIngredientBase)
        }
        for (i in userInventoryMixerModels1.indices) {
            userInventoryMixerModels1[i].name =
                AppDatabase.getDatabase(requireActivity())?.mixersDao()?.getName(
                    userInventoryMixerModels1[i].fkNewIngredientMixer
                )
        }
        userInventoryBaseModels.addAll(userInventoryBaseModels1)
        userInventoryMixerModels.addAll(userInventoryMixerModels1)
        val inventoryAdapter =
            SelectedLiquorInventoryAdapter(userInventoryBaseModels, requireActivity(), this)
        myLiquorSelectRv.layoutManager = LinearLayoutManager(activity)
        myLiquorSelectRv.adapter = inventoryAdapter

        val inventoryMixerAdapter =
            SelectedMixerInventoryAdapter(userInventoryMixerModels, requireActivity(), this)
        myMixerSelectRv.layoutManager = LinearLayoutManager(activity)
        myMixerSelectRv.adapter = inventoryMixerAdapter

        /*if (userInventoryBaseModels.size == 0 && userInventoryMixerModels.size == 0) {
            readyToPourButton.setVisibility(View.GONE)
        } else {
            readyToPourButton.setVisibility(View.VISIBLE)
        }*/

        if (userInventoryBaseModels.size > 0) {
            myLiquorSelectRv.visibility = View.VISIBLE
            myLiquorTextTv.text = "Add Base Spirit"
            liquorCountTv.text = "(" + userInventoryBaseModels.size.toString() + ")"

            var liquorAndMixerItemModel: ArrayList<LiquorAndMixerItemModel>? = ArrayList()
            for (item in userInventoryBaseModels) {
                liquorAndMixerItemModel!!.add(
                    LiquorAndMixerItemModel(
                        item.name,
                        0.0,
                        item.fkIngredientBase
                    )
                )
            }

            /*  AnalyticsEvent().setIngredientCountFromVerticalRecyclerView(
                  myLiquorSelectRv, requireContext(), liquorAndMixerItemModel,
                  null, null,
                  myLiquorSelectRv.layoutManager as LinearLayoutManager
              )*/

        } else {
            myLiquorSelectRv.visibility = View.GONE
            myLiquorTextTv.text = "Add Base Spirit"
            liquorCountTv.text = "(0)"
        }

        if (userInventoryMixerModels.size > 0) {
            myMixerSelectRv.visibility = View.VISIBLE
            myMixerTextTv.text = "Add Mixer"
            mixerCountTv.text = "(" + userInventoryMixerModels.size.toString() + ")"

            var liquorAndMixerItemModel: ArrayList<LiquorAndMixerItemModel>? = ArrayList()
            for (item in userInventoryMixerModels) {
                liquorAndMixerItemModel!!.add(
                    LiquorAndMixerItemModel(
                        item.name,
                        0.0,
                        item.fkIngredientMixer
                    )
                )
            }

            /*AnalyticsEvent().setIngredientCountFromVerticalRecyclerView(
                myMixerSelectRv, requireContext(), null,
                liquorAndMixerItemModel, null,
                myMixerSelectRv.layoutManager as LinearLayoutManager
            )*/
        } else {
            myMixerTextTv.text = "Add Mixer"
            mixerCountTv.text = "(0)"
            myMixerSelectRv.visibility = View.GONE
        }

        if (userInventoryMixerModels.size == 0 && userInventoryBaseModels.size == 0) {
            (parentFragment as? CraftParentCoasterFragment)?.loadMatchedMixLists()

        }
    }

    override fun getDeleteItemPosition(position: Int, playListId: Int) {
        setAdapters()
        if (activity is MyBarActivity) {
            val intent = Intent()
            intent.putExtra("isNeedToRefreshMyBar", true)
            (activity as MyBarActivity).setResult(AppCompatActivity.RESULT_OK, intent)
        }
    }

    fun updateAdapter() {
        setAdapters()
    }
    fun checkUserAccountStatus(bool: Boolean) {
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
                        val intent = Intent(context, AddLiquorAndMixerActivity::class.java)
                        intent.putExtra("isLiquorSelect",bool )
                        intent.putExtra("isFromMyBar", true)
                        startActivityForResult(intent, 1111)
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

        val dialog = Dialog(requireActivity(), R.style.CustomDialogStyle)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(false)
        dialog.setContentView(R.layout.dialog_account_deleted)

        val messageText = dialog.findViewById<TextView>(R.id.messageText)
        val logoutBT = dialog.findViewById<TextView>(R.id.logoutBT)
        messageText.text = "Account not found"
        logoutBT.setOnClickListener {
            dialog.dismiss()
           runCatching{
                AppPreferences.instance.editor!!.clear().apply()
                setPrefBoolean(introScreens, true)
                AppDatabase.getDatabase(requireActivity())!!.clearAllTables()
                UAirship.shared().contact.reset()
                LoginFlowDialogs.confirmCodeDialog = null
                val intent = Intent(requireActivity(), HomeActivity::class.java)
                // intent.putExtra("isFromLogin", true)
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                startActivity(intent)
                requireActivity().finishAffinity()
            }
        }
        dialog.show()
    }
}