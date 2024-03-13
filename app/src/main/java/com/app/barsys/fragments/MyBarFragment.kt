package com.app.barsys.fragments

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.activities.AddLiquorAndMixerActivity
import com.app.barsys.activities.AddLiquorMixerInventoryActivity
import com.app.barsys.adapter.AddLiquorMixerInventoryAdapter
import com.app.barsys.adapter.SelectedLiquorAndMixerAdapter
import com.app.barsys.adapter.SelectedLiquorAndMixerInventoryAdapter
import com.app.barsys.models.LiquorAndMixerItemModel
import com.google.common.reflect.TypeToken
import com.google.gson.Gson
import java.lang.reflect.Type


class MyBarFragment : Fragment() {
    lateinit var like_img: ImageView
    var isLike = false
    lateinit var addLiquorLayout: RelativeLayout
    lateinit var myMixerLayout: RelativeLayout
    lateinit var myLiquorSelectRv: RecyclerView
    lateinit var myMixerSelectRv: RecyclerView
    lateinit var myLiquorTextTv: TextView
    lateinit var liquorCountTv: TextView
    lateinit var myMixerTextTv: TextView
    lateinit var mixerCountTv: TextView

    companion object {
        var selectedLiquorList = ArrayList<LiquorAndMixerItemModel>()
        var selectedMixerList = ArrayList<LiquorAndMixerItemModel>()
    }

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
        setData()
    }

    private fun setData() {
        setLiquorData()
        setMixerData()
    }

    private fun setMixerData() {
        if (selectedMixerList.size > 0) {
            myMixerSelectRv.visibility = View.VISIBLE
            myMixerTextTv.text = "Add Mixer"
            mixerCountTv.text = "(" + selectedMixerList.size.toString() + ")"

            val readyAdapter =
                SelectedLiquorAndMixerInventoryAdapter(selectedMixerList, requireActivity())
            val layoutManager =
                LinearLayoutManager(requireActivity(), LinearLayoutManager.VERTICAL, false)
            myMixerSelectRv.setLayoutManager(layoutManager)
            myMixerSelectRv.setAdapter(readyAdapter)
            myMixerSelectRv.setOnFlingListener(null)
        } else {
            myMixerTextTv.text = "My Mixer Inventory"
            mixerCountTv.text = "(0)"
            myMixerSelectRv.visibility = View.GONE
        }
    }

    private fun setLiquorData() {
        if (selectedLiquorList.size > 0) {
            myLiquorSelectRv.visibility = View.VISIBLE
            myLiquorTextTv.text = "Add Liquor"
            liquorCountTv.text = "(" + selectedLiquorList.size.toString() + ")"
            val readyAdapter =
                SelectedLiquorAndMixerInventoryAdapter(selectedLiquorList, requireActivity())
            val layoutManager =
                LinearLayoutManager(requireActivity(), LinearLayoutManager.VERTICAL, false)
            myLiquorSelectRv.setLayoutManager(layoutManager)
            myLiquorSelectRv.setAdapter(readyAdapter)
            myLiquorSelectRv.setOnFlingListener(null)
        } else {
            myLiquorSelectRv.visibility = View.GONE
            myLiquorTextTv.text = "My Liquor Inventory"
            liquorCountTv.text = "(0)"
        }
    }

    private fun init(view: View) {
        like_img = view.findViewById(R.id.like_img)
        addLiquorLayout = view.findViewById(R.id.addLiquorLayout)
        myMixerLayout = view.findViewById(R.id.myMixerLayout)
        myLiquorSelectRv = view.findViewById(R.id.myLiquorSelectRv)
        myMixerSelectRv = view.findViewById(R.id.myMixerSelectRv)
        myLiquorTextTv = view.findViewById(R.id.myLiquorTextTv)
        liquorCountTv = view.findViewById(R.id.liquorCountTv)
        myMixerTextTv = view.findViewById(R.id.myMixerTextTv)
        mixerCountTv = view.findViewById(R.id.mixerCountTv)

        addLiquorLayout.setOnClickListener {
            val intent = Intent(context, AddLiquorMixerInventoryActivity::class.java)
            intent.putExtra("isLiquorSelect", true)
            startActivityForResult(intent, 1111)
        }
        myMixerLayout.setOnClickListener {
            val intent = Intent(context, AddLiquorMixerInventoryActivity::class.java)
            intent.putExtra("isLiquorSelect", false)
            startActivityForResult(intent, 1111)
        }
        like_img.setOnClickListener {
            isLike = !isLike
            if (isLike) {
                like_img.setImageResource(R.drawable.heart_create_red)
            } else {
                like_img.setImageResource(R.drawable.heart_create)
            }
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == 1111 && resultCode == Activity.RESULT_OK) {
            val selectedItemJson = data?.getStringExtra("data")
            val isLiquorInventorySelect = data?.getBooleanExtra("isLiquorSelect", true)
            val gson = Gson()
            val type: Type = object : TypeToken<LiquorAndMixerItemModel?>() {}.getType()
            val liqourAndMixerItemModel: LiquorAndMixerItemModel =
                gson.fromJson(selectedItemJson, type)
            if (isLiquorInventorySelect == true) {
                selectedLiquorList.add(liqourAndMixerItemModel)
            } else {
                selectedMixerList.add(liqourAndMixerItemModel)
            }
            setData()
            // Use the receivedData as needed
        }
    }

}