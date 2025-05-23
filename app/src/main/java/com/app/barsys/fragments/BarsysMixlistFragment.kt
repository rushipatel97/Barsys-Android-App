package com.app.barsys.fragments

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.adapter.AllMixListAdapter
import com.app.barsys.database.AppDatabase
import com.app.barsys.database.PlayListsTable
import com.app.barsys.models.RecipeModel
import com.app.barsys.utils.AnalyticsEvent
import com.app.barsys.utils.Config


class BarsysMixlistFragment(val isFromStarterKit: Boolean) : Fragment() {
    lateinit var barsysMixListRv: RecyclerView
    lateinit var noDataFoundTv: TextView
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_barsys_mixlist, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        init(view)
        setData()
    }

    private fun setData() {
        if (isFromStarterKit) {
            val playListCategoryModels: List<PlayListsTable>? =
                AppDatabase.getDatabase(requireActivity())?.playlistDao()?.allStarterKit
            if (!playListCategoryModels.isNullOrEmpty()) {
                showData(playListCategoryModels)
            }
        } else {
            val playListCategoryModels: List<PlayListsTable> =
                AppDatabase.getDatabase(requireActivity())?.playlistDao()?.all!!
            showData(playListCategoryModels)
        }
    }

    private fun showData(playListCategoryModels: List<PlayListsTable>) {
        if (playListCategoryModels.size > 0) {
            noDataFoundTv.visibility = View.GONE
            /*   val readyAdapter = AllMixListAdapter(playListCategoryModels, requireContext())
               val layoutManager = LinearLayoutManager(context, LinearLayoutManager.VERTICAL, false)
               barsysMixListRv.layoutManager = layoutManager
               barsysMixListRv.adapter = readyAdapter
               barsysMixListRv.onFlingListener = null*/
            val readyAdapter = AllMixListAdapter(playListCategoryModels, requireContext())
//            val layoutManager = GridLayoutManager(context, 2, GridLayoutManager.VERTICAL, false)
            val layoutManager = LinearLayoutManager(context, LinearLayoutManager.VERTICAL, false)
            barsysMixListRv.layoutManager = layoutManager
            barsysMixListRv.adapter = readyAdapter
            barsysMixListRv.onFlingListener = null


            AnalyticsEvent().setPostCountFromVerticalRecyclerView(
                barsysMixListRv, requireContext(), null, playListCategoryModels,
                barsysMixListRv.layoutManager as LinearLayoutManager
            )

        } else {
            noDataFoundTv.visibility = View.VISIBLE
        }
    }

    private fun init(view: View) {
        barsysMixListRv = view.findViewById(R.id.barsysMixListRv)
        noDataFoundTv = view.findViewById(R.id.noDataFoundTv)
    }
}