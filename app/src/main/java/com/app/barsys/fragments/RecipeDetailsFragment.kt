package com.app.barsys.fragments

import android.os.Bundle
import android.text.Html
import android.util.Log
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
import com.app.barsys.models.LiquorAndMixerItemModel
import com.app.barsys.models.RecipeModel
import com.app.barsys.models.UserCuratedIngredientsGarnishModel
import com.app.barsys.utils.AnalyticsEvent
import com.app.barsys.utils.Config
import com.app.barsys.utils.Constants
import com.app.barsys.utils.Constants.addNewLinesIfMissing
import com.app.barsys.utils.Constants.addNumericPrefixIfMissing

class RecipeDetailsFragment : Fragment {

    private lateinit var ingredientRv: RecyclerView
    private lateinit var additionalIngredientsRecyclerView: RecyclerView
    private lateinit var ingredientCountTv: TextView
    private lateinit var additionalIngredientTitleTv: TextView
    private lateinit var recipeHeaderTv: TextView
    private lateinit var glassInfoTv: TextView
    private lateinit var glassTitleTv: TextView
    private lateinit var garnishTitleTv: TextView
    private lateinit var garnishInfoTv: TextView
    private lateinit var craftInstructionTitleTv: TextView
    private lateinit var craftInstructionTv: TextView
    private lateinit var shakTechniqueText: TextView
    private lateinit var recipeDetailsTitleTv: TextView
    private lateinit var arrowIngredientIV: ImageView
    private lateinit var headerOptionLayout: RelativeLayout
    private lateinit var view4: View
    private lateinit var view1: View
    private lateinit var view2: View
    private lateinit var view5: View
    private lateinit var view3: View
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
        additionalIngredientTitleTv = view.findViewById(R.id.additionalIngredientTitleTv)
        additionalIngredientsRecyclerView =
            view.findViewById(R.id.additionalIngredientsRecyclerView)
        ingredientCountTv = view.findViewById(R.id.ingredientCountTv)
        arrowIngredientIV = view.findViewById(R.id.arrowIngredientIV)
        headerOptionLayout = view.findViewById(R.id.headerOptionLayout)
        recipeHeaderTv = view.findViewById(R.id.recipeHeaderTv)
        craftInstructionTv = view.findViewById(R.id.craftInstructionTv)
        view4 = view.findViewById(R.id.view4)
        view1 = view.findViewById(R.id.view1)
        view2 = view.findViewById(R.id.view2)
        view3 = view.findViewById(R.id.view3)
        view5 = view.findViewById(R.id.view5)
        glassTitleTv = view.findViewById(R.id.glassTitleTv)
        garnishTitleTv = view.findViewById(R.id.garnishTitleTv)
        recipeDetailsTitleTv = view.findViewById(R.id.recipeDetailsTitleTv)
        craftInstructionTitleTv = view.findViewById(R.id.craftInstructionTitleTv)

        garnishInfoTv = view.findViewById(R.id.garnishInfoTv)
        glassInfoTv = view.findViewById(R.id.glassInfoTv)
        shakTechniqueText = view.findViewById(R.id.shakTechniqueText)

        setData()
    }

    fun setData() {
        glassInfoTv.text = AppDatabase.getDatabase(requireActivity())?.glassDao()?.getById(recipeModel.fkIngredientGlass) ?: "Wine/ Old Fashioned Glass"
        if (recipeModel.isCustom == 1) {
            val garnishModels: List<UserCuratedIngredientsGarnishModel> =
                AppDatabase.getDatabase(requireActivity())!!.userCuratedIngredientsGarnishDao()
                    .getAllNotRequired(recipeModel.id)
            val stringBuilder = StringBuilder()
            for (i in garnishModels.indices) {
                val name = AppDatabase.getDatabase(requireActivity())!!.garnishDao()!!
                    .getNameById(garnishModels[i].fkIngredientGarnish)
                if (i + 1 == garnishModels.size) {
                    stringBuilder.append(name)
                } else {
                    stringBuilder.append(name).append("\n")
                }
            }
            garnishInfoTv.text = stringBuilder.toString().trim()

        } else {
            garnishInfoTv.text =
                Config.getNonRequiredGarnish(requireContext(), recipeModel.id, true)!![0]
        }


        Config.setMixTechnique(recipeModel.mixTechniqueStr, shakTechniqueText)

        isMlSelect = Config.getPrefBooleanDefTrue(Constants.isMlSelect)

        qtyMeasurementText = if (isMlSelect) {
            "ml"
        } else {
            "oz"
        }

        recipeHeaderTv.text = "Recipe"

        for (mixer in recipeModel.curatedMixersBaseModels) {
            var isAlreadyContains = false
            val curatedBaseModel = CuratedIngredientsBaseModel()
            curatedBaseModel.name = mixer.name
            curatedBaseModel.baseQuantValue = mixer.mixerQuantValue
            curatedBaseModel.id = mixer.id
            for (item in recipeModel.curatedIngredientsBaseModels) {
                if(item.name == mixer.name) {
                    isAlreadyContains = true
                    break
                }
            }
            if (!isAlreadyContains) {
                recipeModel.curatedIngredientsBaseModels.add(curatedBaseModel)
            }
        }

        ingredientCountTv.text =
            "(" + recipeModel.curatedIngredientsBaseModels.size.toString() + ")"

        val readyAdapter =
            RecipeIngredientAdapter(
                recipeModel.curatedIngredientsBaseModels,
                requireContext(),
                qtyMeasurementText
            )
        val layoutManager = LinearLayoutManager(context, LinearLayoutManager.VERTICAL, false)

        ingredientRv.layoutManager = layoutManager
        ingredientRv.adapter = readyAdapter
        ingredientRv.onFlingListener = null

        /*var liquorAndMixerItemModel: ArrayList<LiquorAndMixerItemModel>? = ArrayList()
        for (item in recipeModel.curatedIngredientsBaseModels) {
            liquorAndMixerItemModel!!.add(
                LiquorAndMixerItemModel(
                    item.name,
                    0.0,
                    item.fkIngredientBase
                )
            )
        }

        AnalyticsEvent().setStationIngredientCountFromVerticalRecyclerView(
            ingredientRv, requireContext(), liquorAndMixerItemModel,
            ingredientRv.layoutManager as LinearLayoutManager
        )*/

        val garnishAdditional =
            AdditionalGarnishAdapter(recipeModel.curatedIngredientsGarnishModels, requireActivity())
        additionalIngredientsRecyclerView.layoutManager = LinearLayoutManager(requireActivity())
        additionalIngredientsRecyclerView.adapter = garnishAdditional

       /* var liquorAndMixerItemModel1: ArrayList<LiquorAndMixerItemModel>? = ArrayList()
        for (item in recipeModel.curatedIngredientsGarnishModels) {
            liquorAndMixerItemModel1!!.add(
                LiquorAndMixerItemModel(
                    "",
                    0.0,
                    item.fkIngredientGarnish
                )
            )
        }

        if (liquorAndMixerItemModel1!!.isNotEmpty()) {
            AnalyticsEvent().setIngredientCountFromVerticalRecyclerView(
                additionalIngredientsRecyclerView, requireContext(), null,
                null, liquorAndMixerItemModel1,
                additionalIngredientsRecyclerView.layoutManager as LinearLayoutManager
            )
        }*/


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
        var stringValue = Html.fromHtml(recipeModel.additionalInstrucutions.trim())
        var numericCounter = 1
        val numericString = stringValue.replace(Regex("\\•"), "${numericCounter++}.")
        var addedNumberPrefix = addNumericPrefixIfMissing(numericString, 0)
        val updatedText = addedNumberPrefix.replace(Regex("1\\.\\d+\\."), "1.")

        craftInstructionTv.text = addNewLinesIfMissing(updatedText)
        setVisibility()
    }

    private fun setVisibility() {
        if (recipeModel.curatedIngredientsBaseModels.isEmpty()) {
            headerOptionLayout.visibility = View.GONE
            ingredientRv.visibility = View.GONE
            view4.visibility = View.GONE
        }
        if (recipeModel.curatedIngredientsGarnishModels.isEmpty()) {
            additionalIngredientTitleTv.visibility = View.GONE
            additionalIngredientsRecyclerView.visibility = View.GONE
            view1.visibility = View.GONE
        }
        if (glassInfoTv.text.isEmpty()) {
            glassInfoTv.visibility = View.GONE
            glassTitleTv.visibility = View.GONE
            view3.visibility = View.GONE
        }
        if (garnishInfoTv.text.isEmpty()) {
            garnishInfoTv.visibility = View.GONE
            garnishTitleTv.visibility = View.GONE
            view2.visibility = View.GONE
        }
        if (shakTechniqueText.visibility == View.GONE) {
            recipeDetailsTitleTv.visibility = View.GONE
            view5.visibility = View.GONE
        }
        if (craftInstructionTv.text.trim().isEmpty()) {
            craftInstructionTitleTv.visibility = View.GONE
            view5.visibility = View.GONE
        }
    }


}