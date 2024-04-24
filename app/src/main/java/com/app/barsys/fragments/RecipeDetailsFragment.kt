package com.app.barsys.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.adapter.AdditionalGarnishAdapter
import com.app.barsys.adapter.RecipeIngredientAdapter
import com.app.barsys.database.AppDatabase
import com.app.barsys.models.CuratedIngredientsBaseModel
import com.app.barsys.models.RecipeModel
import com.app.barsys.utils.Config
import com.app.barsys.utils.Constants

class RecipeDetailsFragment : Fragment {

    private lateinit var ingredientRv: RecyclerView
    private lateinit var additionalIngredientsRecyclerView: RecyclerView
    private lateinit var ingredientCountTv: TextView
    private lateinit var recipeHeaderTv: TextView
    private lateinit var arrowIngredientIV: ImageView
    private lateinit var headerOptionLayout: RelativeLayout
    private lateinit var view4: View
    private lateinit var recipeModel: RecipeModel
    private var isMlSelect = true
    private var qtyMeasurementText = "ml"

    constructor()

    constructor(recipeModel: RecipeModel) {
        this.recipeModel = recipeModel
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_recipe_details, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        ingredientRv = view.findViewById(R.id.ingredientRv)
        additionalIngredientsRecyclerView =
            view.findViewById(R.id.additionalIngredientsRecyclerView)
        ingredientCountTv = view.findViewById(R.id.ingredientCountTv)
        arrowIngredientIV = view.findViewById(R.id.arrowIngredientIV)
        headerOptionLayout = view.findViewById(R.id.headerOptionLayout)
        recipeHeaderTv = view.findViewById(R.id.recipeHeaderTv)
        view4 = view.findViewById(R.id.view4)

        val garnishInfoTv: TextView = view.findViewById(R.id.garnishInfoTv)
        val glassInfoTv: TextView = view.findViewById(R.id.glassInfoTv)
        val shakTechniqueText: TextView = view.findViewById(R.id.shakTechniqueText)

        glassInfoTv.text = AppDatabase.getDatabase(requireActivity())?.glassDao()
            ?.getById(recipeModel.fkIngredientGlass)
        garnishInfoTv.text =
            Config.getNonRequiredGarnish(requireContext(), recipeModel.id, true)!![0]

        Config.setMixTechnique(recipeModel.mixTechniqueStr, shakTechniqueText)



        isMlSelect = Config.getPrefBooleanDefTrue(Constants.isMlSelect)

        if (isMlSelect) {
            qtyMeasurementText = "ml"
        } else {
            qtyMeasurementText = "oz"
        }

        recipeHeaderTv.text = "Recipe ($qtyMeasurementText)"

        for (mixer in recipeModel.curatedMixersBaseModels) {
            val curatedBaseModel = CuratedIngredientsBaseModel()
            curatedBaseModel.name = mixer.name
            curatedBaseModel.baseQuantValue = mixer.mixerQuantValue
            curatedBaseModel.id = mixer.id
            recipeModel.curatedIngredientsBaseModels.add(curatedBaseModel)
        }

        ingredientCountTv.text = recipeModel.curatedIngredientsBaseModels.size.toString()
        val readyAdapter =
            RecipeIngredientAdapter(recipeModel.curatedIngredientsBaseModels, requireContext(),qtyMeasurementText)
        val layoutManager = LinearLayoutManager(context, LinearLayoutManager.VERTICAL, false)

        ingredientRv.layoutManager = layoutManager
        ingredientRv.adapter = readyAdapter
        ingredientRv.onFlingListener = null

        val garnishAdditional =
            AdditionalGarnishAdapter(recipeModel.curatedIngredientsGarnishModels, requireActivity(),qtyMeasurementText)
        additionalIngredientsRecyclerView.layoutManager = LinearLayoutManager(requireActivity())
        additionalIngredientsRecyclerView.adapter = garnishAdditional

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