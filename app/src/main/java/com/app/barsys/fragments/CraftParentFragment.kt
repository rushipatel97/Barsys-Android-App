package com.app.barsys.fragments

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.FragmentPagerAdapter
import androidx.fragment.app.FragmentTransaction
import androidx.viewpager.widget.ViewPager
import com.app.barsys.R
import com.app.barsys.activities.AllMixListActivity
import com.app.barsys.activities.HomeActivity
import com.app.barsys.activities.MyFavoritesActivity
import com.app.barsys.application.BarsysApplication.Companion.whichDeviceSelect
import com.app.barsys.services.BluetoothService
import com.app.barsys.services.BluetoothService.Companion.mBindedService
import com.app.barsys.utils.Commons
import com.app.barsys.utils.Config
import com.app.barsys.utils.Constants
import com.app.barsys.utils.MoreOptionCustomDialog
import com.app.barsys.utils.MoreOptionForCraftDialog
import com.urbanairship.UAirship

class CraftParentFragment : Fragment() {
    private lateinit var myBarOrStationTv: TextView
    private lateinit var readyToPourTv: TextView
    private lateinit var moreIv: ImageView
    private lateinit var swipeLayout: LinearLayout
    private lateinit var craftViewPager: ViewPager
    private lateinit var fragmentAdapter: ViewPagerAdapter
    private lateinit var likeImg: ImageView
    private lateinit var userImg: ImageView
    private lateinit var bluetoothImg: ImageView
    private lateinit var barsys_img: ImageView
    private lateinit var fragmentTransaction: FragmentTransaction

    companion object {
        public var isCraftScreenVisible = false
    }


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_craft_parent, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        init(view)
    }

    private fun init(view: View) {
        UAirship.shared().analytics.trackScreen(this.javaClass.simpleName)

        myBarOrStationTv = view.findViewById(R.id.myBarOrStationTv)
        readyToPourTv = view.findViewById(R.id.readyToPourTv)
        craftViewPager = view.findViewById(R.id.craftViewPager)
        moreIv = view.findViewById(R.id.moreIv)
        likeImg = view.findViewById(R.id.likeImg)
        userImg = view.findViewById(R.id.userImg)
        bluetoothImg = view.findViewById(R.id.bluetoothImg)
        barsys_img = view.findViewById(R.id.barsys_img)
        swipeLayout = view.findViewById(R.id.swipeLayout)

        likeImg.setOnClickListener {
            if (Commons.isHostModeEnable()) {
                Config.openExitHostModeConfirmationDialog(requireContext())
                return@setOnClickListener
            }

            val intent = Intent(requireActivity(), MyFavoritesActivity::class.java)
            requireActivity().startActivityForResult(intent, Constants.MoreOptionRequestCode)
        }
        userImg.setOnClickListener {
            if (Commons.isHostModeEnable()) {
                Config.openExitHostModeConfirmationDialog(requireContext())
                return@setOnClickListener
            }

            if (activity is HomeActivity) {
                (activity as HomeActivity).callDrawerMethod()
            }
        }
        bluetoothImg.setOnClickListener {
            if (activity is HomeActivity) {
                (activity as HomeActivity).clickOnBluetooth()
            }
        }
        moreIv.setOnClickListener {
            val customDialog = MoreOptionForCraftDialog(requireActivity(), moreIv)
            customDialog.show()
        }

        barsys_img.setOnClickListener {
            (activity as HomeActivity).setTab(3)
        }

        val buttons = listOf(readyToPourTv, myBarOrStationTv)
        setViewPager(craftViewPager, buttons)

        buttons.forEachIndexed { index, button ->
            button.setOnClickListener {
                craftViewPager.currentItem = index
                updateButtonBackgrounds(index, buttons)
            }
        }

        updateButtonBackgrounds(0, buttons)

        craftViewPager.setCurrentItem(0, false)
    }

    override fun onResume() {
        super.onResume()
        Handler().postDelayed(Runnable {
            if (mBindedService != null && mBindedService!!.btConnect) {
                if (whichDeviceSelect == Constants.IS_BARSYS_360) {
                    if (myBarOrStationTv.text.toString()
                            .equals(resources.getString(R.string.my_bar))
                    ) {
                        updateFragments()
                    }
                } else {
                    if (myBarOrStationTv.text.toString()
                            .equals(resources.getString(R.string.station))
                    ) {
                        updateFragments()
                    }

                }
            } else {
                if (myBarOrStationTv.text.toString()
                        .equals(resources.getString(R.string.station))
                ) {
//                    whichDeviceSelect = -1
                    Handler().postDelayed(Runnable {
                        updateFragments()
                    }, 500)
                } else {
                    val currentFragment = fragmentAdapter.getItem(0)
                    if (currentFragment is StationFragment) {
//                        whichDeviceSelect = -1
                        Handler().postDelayed(Runnable {
                            updateFragments()
                        }, 500)
                    }
                }

            }
        }, 100)
        setBluetoothIcon()
    }

    private fun setViewPager(viewPager: ViewPager, buttons: List<TextView>) {
        fragmentAdapter = fragmentManager?.let { ViewPagerAdapter(it) }!!
        fragmentAdapter.addFragment(CraftFragment())
        fragmentAdapter.addFragment(MyBarFragment())
        viewPager.offscreenPageLimit = 2
        viewPager.adapter = fragmentAdapter
        isCraftScreenVisible = true

        craftViewPager.addOnPageChangeListener(object : ViewPager.OnPageChangeListener {
            override fun onPageScrolled(
                position: Int,
                positionOffset: Float,
                positionOffsetPixels: Int
            ) {
            }

            override fun onPageSelected(position: Int) {
                updateButtonBackgrounds(position, buttons)
                isCraftScreenVisible = true
                Config.hideKeyboard(requireActivity())
            }

            override fun onPageScrollStateChanged(state: Int) {
            }
        })
    }

    fun updateFragments() {
        isCraftScreenVisible = true

        if (BluetoothService.mBindedService != null && BluetoothService.mBindedService!!.btConnect) {
            if (whichDeviceSelect == Constants.IS_BARSYS_360) {
                myBarOrStationTv.text = resources.getString(R.string.station)
                updateViewPagerFragment(craftViewPager, StationFragment(), 1)
            } else {
                updateViewPagerFragment(craftViewPager, MyBarFragment(), 1)
                myBarOrStationTv.text = resources.getString(R.string.my_bar)
            }
        } else {
            updateViewPagerFragment(craftViewPager, MyBarFragment(), 1)
            myBarOrStationTv.text = resources.getString(R.string.my_bar)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        Config.hideKeyboard(requireActivity())
    }

    fun updateStationScreenData() {
        val currentFragment = fragmentAdapter.getItem(1)
        if (currentFragment is StationFragment) {
            currentFragment.updateStationData()
        }

        isCraftScreenVisible = true
        val currentFragment2 = fragmentAdapter.getItem(0)
        if (currentFragment2 is CraftFragment) {
            currentFragment2.updateAdapter()
        }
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

        fun updateFragment(position: Int, fragment: Fragment) {
            mFragmentList[position] = fragment
        }

        override fun getItemPosition(`object`: Any): Int {
            return POSITION_NONE // Forces recreation of fragments
        }

    }

    fun updateViewPagerFragment(viewPager: ViewPager, newFragment: Fragment, position: Int) {
        try {
            if (::fragmentAdapter.isInitialized) {
                val oldFragment = fragmentAdapter.getItem(1)
                if (!::fragmentTransaction.isInitialized) {
                    fragmentTransaction = requireFragmentManager().beginTransaction()
                }

                requireActivity().runOnUiThread {
                    if (!requireFragmentManager().isStateSaved) {

                        fragmentTransaction.remove(oldFragment)

                        fragmentTransaction.commitNow()

                        fragmentAdapter.updateFragment(position, newFragment)
                        fragmentAdapter.notifyDataSetChanged()
                    }
                }
            }
        } catch (e: Exception) {
        }

    }

    fun setBluetoothIcon() {
        if (BluetoothService.mBindedService != null && BluetoothService.mBindedService!!.btConnect) {
            bluetoothImg.setImageDrawable(requireContext().resources.getDrawable(R.drawable.bluetooth_enable))
        } else {
            bluetoothImg.setImageDrawable(requireContext().resources.getDrawable(R.drawable.bluetooth_disable))
        }
    }

    fun updateCraftScreen(recipeId: Int, isLikeByYou: Int?) {
        val currentFragment = fragmentAdapter.getItem(0)
        if (currentFragment is CraftFragment) {
            if (recipeId != null && isLikeByYou != null) {
                currentFragment.updateList(recipeId!!, isLikeByYou!!)
            } else if (recipeId == -1) {
                currentFragment.updateAdapter()
            }
        }
    }

    fun updateMyBarScreen() {
        val currentFragment = fragmentAdapter.getItem(1)
        if (BluetoothService.mBindedService != null && BluetoothService.mBindedService!!.btConnect) {
            if (whichDeviceSelect != Constants.IS_BARSYS_360) {
                if (currentFragment is MyBarFragment) {
                    currentFragment.updateAdapter()
                }
            }
        } else {
            if (currentFragment is MyBarFragment) {
                currentFragment.updateAdapter()
            }
        }
    }
}