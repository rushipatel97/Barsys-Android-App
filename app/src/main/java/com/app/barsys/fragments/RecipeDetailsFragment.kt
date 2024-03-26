package com.app.barsys.fragments

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.StaggeredGridLayoutManager
import com.app.barsys.R
import com.app.barsys.adapter.ExploreMoreAdapter
import com.app.barsys.adapter.RecipeIngredientAdapter
import com.app.barsys.models.BlogPostModel

class RecipeDetailsFragment : Fragment() {
    lateinit var ingredientRv: RecyclerView
    lateinit var ingredientCountTv: TextView
    lateinit var arrowIngredientIV: ImageView
    lateinit var headerOptionLayout: RelativeLayout
    lateinit var view4: View
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_recipe_details, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        ingredientRv = view.findViewById(R.id.ingredientRv)
        ingredientCountTv = view.findViewById(R.id.ingredientCountTv)
        arrowIngredientIV = view.findViewById(R.id.arrowIngredientIV)
        headerOptionLayout = view.findViewById(R.id.headerOptionLayout)
        view4 = view.findViewById(R.id.view4)
        var exploreMoreList: ArrayList<BlogPostModel> = ArrayList()
        exploreMoreList.add(
            BlogPostModel(
                R.drawable.exp_more_item_1,
                "Patron XO Cafe Liqueur",
                "0.75",
                false,
                "3"
            )
        )
        exploreMoreList.add(
            BlogPostModel(
                R.drawable.exp_more_item_2,
                "Patrol Silver Tequila",
                "0.75",
                false,
                "10"
            )
        )
        exploreMoreList.add(
            BlogPostModel(
                R.drawable.exp_more_item_4,
                "Espresso",
                "0.75",
                false,
                "4"
            )
        )
        ingredientCountTv.text = exploreMoreList.size.toString()
        val readyAdapter = RecipeIngredientAdapter(exploreMoreList, requireContext())
        val layoutManager = LinearLayoutManager(context, LinearLayoutManager.VERTICAL, false)

        ingredientRv.setLayoutManager(layoutManager)

        ingredientRv.setAdapter(readyAdapter)
        ingredientRv.setOnFlingListener(null)
        headerOptionLayout.setOnClickListener {

            if (ingredientRv.visibility == View.VISIBLE) {
                ingredientRv.visibility = View.GONE
                view4.visibility = View.GONE
                arrowIngredientIV.rotation = 0f
            } else {
                ingredientRv.visibility = View.VISIBLE
                view4.visibility = View.VISIBLE
                arrowIngredientIV.rotation = 180f
            }
        }

    }
}