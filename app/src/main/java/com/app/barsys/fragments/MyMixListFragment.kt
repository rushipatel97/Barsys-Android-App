package com.app.barsys.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.adapter.MyMixListAdapter
import com.app.barsys.database.AppDatabase
import com.app.barsys.database.UserPlayListsTable
import com.app.barsys.utils.Config.Companion.getPrefInt
import com.app.barsys.utils.Constants.userId

class MyMixListFragment : Fragment() {

    private lateinit var myMixListRv: RecyclerView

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
        val userPlayListsTables = AppDatabase.getDatabase(requireActivity())?.userPlaylistDao()?.getAllRecipe(getPrefInt(userId)) as ArrayList<UserPlayListsTable>

        val readyAdapter = MyMixListAdapter(userPlayListsTables, requireContext())
        val layoutManager = LinearLayoutManager(context, LinearLayoutManager.VERTICAL, false)
        myMixListRv.layoutManager = layoutManager
        myMixListRv.adapter = readyAdapter
        myMixListRv.onFlingListener = null
    }

    private fun init(view: View) {
        myMixListRv = view.findViewById(R.id.myMixListRv)
    }
}