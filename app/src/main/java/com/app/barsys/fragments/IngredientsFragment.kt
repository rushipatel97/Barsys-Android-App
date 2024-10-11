package com.app.barsys.fragments

import android.os.Bundle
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
import com.app.barsys.adapter.RecipeMixerAdditionalIngredientsAdapter
import com.app.barsys.adapter.RecipeMixerIngredientAdapter
import com.app.barsys.database.AppDatabase
import com.app.barsys.models.CuratedIngredientsBaseModel
import com.app.barsys.models.CuratedIngredientsGarnishModel
import com.app.barsys.models.CuratedMixersBaseModel
import com.app.barsys.models.RecipeModel
import com.app.barsys.utils.Config
import com.app.barsys.utils.Constants

class IngredientsFragment(
    private val playListId: Int, private val recipeModels: ArrayList<RecipeModel>
) : Fragment(), View.OnClickListener {
    private val ingredientList by lazy { ArrayList<CuratedIngredientsBaseModel>() }
    private val garnishList by lazy { ArrayList<CuratedIngredientsGarnishModel>() }
    private val grnlst by lazy { ArrayList<CuratedIngredientsGarnishModel>() }
    private val garnishesList by lazy { ArrayList<String>() }
    private lateinit var rvIngredients: RecyclerView
    private lateinit var rvAdditionalIngredients: RecyclerView
    private lateinit var headerPopUp: RelativeLayout
    private lateinit var ivArrowOpenClose: ImageView
    private lateinit var garnishTitleTv: TextView
    private lateinit var garnishInfoTv: TextView
    private lateinit var ingredientsTv: TextView
    private lateinit var additionalIngredientsTv: TextView
    private lateinit var line1: View
    private lateinit var line2: View
    private var isMlSelect = true
    private var qtyMeasurementText = "ml"

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
//        return super.onCreateView(inflater, container, savedInstanceState)
        return inflater.inflate(R.layout.fragment_ingredient_details, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        init(view)
    }

    private fun init(view: View) {
        rvIngredients = view.findViewById(R.id.rvIngredients)
        rvAdditionalIngredients = view.findViewById(R.id.rvAdditionalIngredients)
        headerPopUp = view.findViewById(R.id.header_ingredient)
        ivArrowOpenClose = view.findViewById(R.id.ivArrowOpenClose)
        garnishTitleTv = view.findViewById(R.id.garnishTv)
        garnishInfoTv = view.findViewById(R.id.garnishinfTv)
        ingredientsTv = view.findViewById(R.id.tvIngredients)
        additionalIngredientsTv = view.findViewById(R.id.tvAdditionalIngredients)
        line1 = view.findViewById(R.id.line1)
        line2 = view.findViewById(R.id.line2)
        setClickListeners()
        isMlSelect = Config.getPrefBooleanDefTrue(Constants.isMlSelect)
        qtyMeasurementText = if (isMlSelect) {
            "ml"
        } else {
            "oz"
        }

        for (recipe in recipeModels) {
            recipe.curatedIngredientsBaseModels =
                AppDatabase.getDatabase(requireContext())?.curatedIngredientsBaseDao()
                    ?.getAll(recipe.id) as ArrayList<CuratedIngredientsBaseModel>

            recipe.curatedMixersBaseModels = AppDatabase.getDatabase(requireContext())?.curatedIngredientsMixerDao()
                ?.getAll(recipe.id) as ArrayList<CuratedMixersBaseModel>

            for (mixer in recipe.curatedMixersBaseModels) {
                val curatedBaseModel = CuratedIngredientsBaseModel()
                curatedBaseModel.name = mixer.name
                curatedBaseModel.baseQuantValue = mixer.mixerQuantValue
                curatedBaseModel.id = mixer.id
                recipe.curatedIngredientsBaseModels.add(curatedBaseModel)
            }

            for (ingredient in recipe.curatedIngredientsBaseModels) {
                var isAlreadyInList = false
                for (ing in ingredientList) {
                    if (ing.name == ingredient.name) {
                        ing.baseQuantValue += ingredient.baseQuantValue
                        isAlreadyInList = true
                        break
                    }
                }
                if (!isAlreadyInList) {
                    ingredientList.add(ingredient)
                }
            }

            recipe.curatedIngredientsGarnishModels =
                (AppDatabase.getDatabase(requireContext())?.curatedIngredientsGarnishDao()
                    ?.getAllGarnish(recipe.id) as ArrayList<CuratedIngredientsGarnishModel>?)!!
            for (gr in recipe.curatedIngredientsGarnishModels) {
                if (gr.requiredExtra == 1) {
                    val name: String = AppDatabase.getDatabase(requireContext())!!.garnishDao()!!
                        .getNameById(gr.fkIngredientGarnish)
                    gr.name = name
                    garnishList.add(gr)
                }
            }

            garnishesList.add(Config.getNonRequiredGarnish(requireContext(), recipe.id, true)!![0])
        }

        for (ingredient in garnishList) {
            var isAlreadyInList = false
            for (ing in grnlst) {
                if (ing.name == ingredient.name) {
                    ing.garnishQuantValue += ingredient.garnishQuantValue
                    isAlreadyInList = true
                    break
                }
            }
            if (!isAlreadyInList) {
                grnlst.add(ingredient)
            }
        }

        val ingredientAdapter = RecipeMixerIngredientAdapter(
            requireActivity(), ingredientList, qtyMeasurementText
        )
        val layoutManager = LinearLayoutManager(requireActivity())
        rvIngredients.layoutManager = layoutManager
        rvIngredients.adapter = ingredientAdapter

        val additionalIngredientAdapter =
            RecipeMixerAdditionalIngredientsAdapter(grnlst, requireActivity())
        rvAdditionalIngredients.layoutManager = LinearLayoutManager(requireActivity())
        rvAdditionalIngredients.adapter = additionalIngredientAdapter

        val str = StringBuilder("")
        val garnishDistinct = garnishesList.distinct()
        for (eachStr in garnishDistinct) {
            str.append(eachStr).append(",")
        }
        var commaseparatedlist = str.toString()
        if (commaseparatedlist.isNotEmpty()) {
            commaseparatedlist = commaseparatedlist.substring(0, commaseparatedlist.length - 1)
        }
        garnishInfoTv.text = commaseparatedlist


        if (ingredientList.isEmpty()) {
            ingredientsTv.visibility = View.GONE
            rvIngredients.visibility = View.GONE
            line1.visibility = View.GONE
        }
        if (garnishList.isEmpty()) {
            additionalIngredientsTv.visibility = View.GONE
            rvAdditionalIngredients.visibility = View.GONE
            line1.visibility = View.GONE
        }
        if (garnishInfoTv.text.isEmpty()) {
            garnishInfoTv.text = activity?.getString(R.string.unavailable)
        }

    }

    private fun setClickListeners() {
        headerPopUp.setOnClickListener(this)
    }

    override fun onClick(v: View?) {
        when (v?.id) {
            R.id.header_ingredient -> {
                if (rvIngredients.visibility == View.VISIBLE) {
                    rvIngredients.visibility = View.GONE
                    ivArrowOpenClose.rotation = 0f
                } else {
                    rvIngredients.visibility = View.VISIBLE
                    ivArrowOpenClose.rotation = 180f
                }
            }
        }
    }
}