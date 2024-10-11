package com.app.barsys.fragments

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.activities.AllMixListActivity
import com.app.barsys.adapter.AllMixListAdapter
import com.app.barsys.adapter.MyMixListAdapter
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.database.AppDatabase
import com.app.barsys.database.UserPlayListsTable
import com.app.barsys.interfaces.ResponseInterface
import com.app.barsys.utils.AnalyticsEvent
import com.app.barsys.utils.Config.Companion.getPrefInt
import com.app.barsys.utils.Constants
import com.app.barsys.utils.Constants.userId
import com.google.gson.JsonElement

class MyMixListFragment : Fragment() {

    private lateinit var myMixListRv: RecyclerView
    lateinit var noDataFoundTv: TextView

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_my_mix_list, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        init(view)
        setData()
    }

    private fun setData() {
        val userPlayListsTables = AppDatabase.getDatabase(requireContext())?.userPlaylistDao()
            ?.getAllRecipe(getPrefInt(userId)) as ArrayList<UserPlayListsTable>
        if (userPlayListsTables.size > 0) {
            noDataFoundTv.visibility = View.GONE
            myMixListRv.visibility = View.VISIBLE
            val readyAdapter = MyMixListAdapter(
                userPlayListsTables,
                requireContext(),
                (requireActivity() as AllMixListActivity)
            )
//            val layoutManager = GridLayoutManager(context, 2, GridLayoutManager.VERTICAL, false)
            val layoutManager = LinearLayoutManager(context, LinearLayoutManager.VERTICAL, false)
            myMixListRv.layoutManager = layoutManager
            myMixListRv.adapter = readyAdapter
            myMixListRv.onFlingListener = null

            AnalyticsEvent().setCustomPostCountFromVerticalRecyclerView(
                myMixListRv, requireContext(), null, userPlayListsTables,
                myMixListRv.layoutManager as LinearLayoutManager
            )
        } else {
            noDataFoundTv.visibility = View.VISIBLE
            myMixListRv.visibility = View.GONE
        }

    }

    fun updateAdapter() {
        setData()
    }

    private fun init(view: View) {
        myMixListRv = view.findViewById(R.id.myMixListRv)
        noDataFoundTv = view.findViewById(R.id.noDataFoundTv)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
    }


}