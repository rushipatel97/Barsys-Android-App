package com.app.barsys.fragments

import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import com.app.barsys.R
import com.app.barsys.activities.AddStationIngredientsActivity
import com.app.barsys.activities.HomeActivity
import com.app.barsys.activities.MyFavoritesActivity
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.utils.Constants

class StationFragment : Fragment() {
    private lateinit var likeImg: ImageView
    private lateinit var profileImg: ImageView
    private lateinit var layoutOneStation: LinearLayout
    private lateinit var layoutTwoStation: LinearLayout
    private lateinit var layoutThreeStation: LinearLayout
    private lateinit var layoutFourStation: LinearLayout
    private lateinit var layoutFiveStation: LinearLayout
    private lateinit var layoutSixStation: LinearLayout
    private var isSelectedPosition = -1
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_station, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        init(view)
    }

    private fun init(view: View) {
        likeImg = view.findViewById(R.id.likeImg)
        profileImg = view.findViewById(R.id.profileImg)
        layoutOneStation = view.findViewById(R.id.layoutOneStation)
        layoutTwoStation = view.findViewById(R.id.layoutTwoStation)
        layoutThreeStation = view.findViewById(R.id.layoutThreeStation)
        layoutFourStation = view.findViewById(R.id.layoutFourStation)
        layoutFiveStation = view.findViewById(R.id.layoutFiveStation)
        layoutSixStation = view.findViewById(R.id.layoutSixStation)

        likeImg.setOnClickListener {
            val intent = Intent(requireActivity(), MyFavoritesActivity::class.java)
            (requireContext() as BaseActivity).startActivityForResult(
                intent,
                Constants.MoreOptionRequestCode
            )
        }

        profileImg.setOnClickListener {
            if (activity is HomeActivity) {
                (activity as HomeActivity).callDrawerMethod()
            }
        }
        layoutOneStation.setOnClickListener {
            setIntent(1)
        }
        layoutTwoStation.setOnClickListener {
            setIntent(2)
        }
        layoutThreeStation.setOnClickListener {
            setIntent(3)
        }
        layoutFourStation.setOnClickListener {
            setIntent(4)
        }
        layoutFiveStation.setOnClickListener {
            setIntent(5)
        }
        layoutSixStation.setOnClickListener {
            setIntent(6)
        }
    }

    private fun setIntent(position: Int) {
        isSelectedPosition = position
        val intent = Intent(requireActivity(), AddStationIngredientsActivity::class.java)
        startActivityForResult(intent, 111)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        val tabPosition = data?.getIntExtra("tab", 0)
        if (tabPosition != 0) {
            if (activity is HomeActivity) {
                (activity as HomeActivity).setTab(tabPosition!!)
            }
        } else {

        }
    }
}