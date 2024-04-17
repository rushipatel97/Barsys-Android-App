package com.app.barsys.fragments

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.adapter.CocktailMixologistAdapter
import com.app.barsys.adapter.EditMixListRecipeAdapter
import com.app.barsys.models.BlogPostModel

class CocktailsMixoLogistFragment : Fragment() {
    private lateinit var cocktailMixologistRv: RecyclerView
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_cocktails_mixo_logist, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        cocktailMixologistRv = view.findViewById(R.id.cocktailMixologistRv)
        setAdapter()
    }

    private fun setAdapter() {
        var blogPostModelList = ArrayList<BlogPostModel>()
        blogPostModelList.add(
            BlogPostModel(
                R.drawable.ready_to_pour_img_1,
                "Classic Margarita",
                "Lorem, Ipsum, Vueka, Lorem",
                false,
                "6"
            )
        )
        blogPostModelList.add(
            BlogPostModel(
                R.drawable.ready_to_pour_img_1,
                "Classic Margarita",
                "Lorem, Ipsum, Vueka, Lorem",
                false,
                "6"
            )
        )
        blogPostModelList.add(
            BlogPostModel(
                R.drawable.ready_to_pour_img_1,
                "Classic Margarita",
                "Lorem, Ipsum, Vueka, Lorem",
                false,
                "6"
            )
        )
        val readyAdapter = CocktailMixologistAdapter(blogPostModelList, requireContext())
        val layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.VERTICAL, false)
        cocktailMixologistRv.layoutManager = layoutManager
        cocktailMixologistRv.adapter = readyAdapter
        cocktailMixologistRv.onFlingListener = null
    }
}