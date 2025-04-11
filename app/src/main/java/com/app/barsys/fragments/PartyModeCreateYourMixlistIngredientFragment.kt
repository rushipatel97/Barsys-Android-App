package com.app.barsys.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.adapter.PartyModeCreateYourMixlistIngredientAdapter
import com.app.barsys.database.AppDatabase

class PartyModeCreateYourMixlistIngredientFragment : Fragment() {
    private lateinit var rvStationsIngredient: RecyclerView
    private lateinit var partyModeCreateYourMixlistIngredientAdapter: PartyModeCreateYourMixlistIngredientAdapter
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        //return super.onCreateView(inflater, container, savedInstanceState)
        return inflater.inflate(
            R.layout.activity_fragment_party_mode_create_your_mixlist_ingredient,
            container,
            false
        )
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        init(view)
    }

    private fun init(view: View) {
        rvStationsIngredient = view.findViewById(R.id.rvStationsIngredient)
        setData()
    }

    private fun setData() {
        val stationList = AppDatabase.getDatabase(requireContext())?.stationDao()?.all
        partyModeCreateYourMixlistIngredientAdapter =
            PartyModeCreateYourMixlistIngredientAdapter(requireContext(), stationList!!)
        rvStationsIngredient.adapter = partyModeCreateYourMixlistIngredientAdapter
        partyModeCreateYourMixlistIngredientAdapter.notifyItemRangeChanged(
            0,
            stationList.size - 1
        )
    }
}