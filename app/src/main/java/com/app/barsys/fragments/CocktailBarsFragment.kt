package com.app.barsys.fragments

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.adapter.CocktailBarsAdapter
import com.app.barsys.adapter.EditMixListRecipeAdapter
import com.app.barsys.models.BlogPostModel

class CocktailBarsFragment : Fragment() {
    private lateinit var cocktailBarsRv: RecyclerView

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_cocktail_bars, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        cocktailBarsRv = view.findViewById(R.id.cocktailBarsRv)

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

        val readyAdapter = CocktailBarsAdapter(blogPostModelList, requireContext())
        val layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.VERTICAL, false)
        cocktailBarsRv.layoutManager = layoutManager
        cocktailBarsRv.adapter = readyAdapter
        cocktailBarsRv.onFlingListener = null
    }
}