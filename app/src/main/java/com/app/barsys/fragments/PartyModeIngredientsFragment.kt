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
import com.app.barsys.adapter.PartyModeIngredientsAdapter
import com.app.barsys.adapter.RecipeMixerAdditionalIngredientsAdapter
import com.app.barsys.database.AppDatabase
import com.app.barsys.models.CuratedIngredientsBaseModel
import com.app.barsys.models.CuratedIngredientsGarnishModel
import com.app.barsys.models.CuratedMixersBaseModel
import com.app.barsys.models.RecipeModel
import com.app.barsys.models.UserCuratedIngredientsGarnishModel
import com.app.barsys.models.UserRecipeModel
import com.app.barsys.utils.Config
import com.app.barsys.utils.Constants
import kotlin.math.roundToInt

class PartyModeIngredientsFragment(
    private val playListId: Int,
    private val recipeModels: ArrayList<RecipeModel>
) : Fragment(), View.OnClickListener {
    val ingredientList by lazy { ArrayList<CuratedIngredientsBaseModel>() }
    private val additionalIngredientList by lazy { ArrayList<CuratedIngredientsGarnishModel>() }
    private val garnishList by lazy { ArrayList<String>() }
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

        recipeModels.forEach { item ->
            if (item.isCustom == 0) {
                val recipeTempModel = Config.getRecipe(requireContext(), item)
                item.curatedMixersBaseModels = recipeTempModel.curatedMixersBaseModels
                item.curatedIngredientsBaseModels = recipeTempModel.curatedIngredientsBaseModels
                item.curatedIngredientsGarnishModels =
                    (AppDatabase.getDatabase(requireContext())?.curatedIngredientsGarnishDao()
                        ?.getAllGarnish(item.id) as ArrayList<CuratedIngredientsGarnishModel>?)!!
            } else {
                val userRecipeModel = UserRecipeModel()
                userRecipeModel.id = item.id
                userRecipeModel.name = item.name
                userRecipeModel.recipesIngredients = item.recipesIngredients
                userRecipeModel.likedByYou = item.likedByYou
                userRecipeModel.image = item.image
                userRecipeModel.fkIngrediendGlass = item.fkIngredientGlass
                userRecipeModel.fkIngredientIce = item.fkIngredientIce
                userRecipeModel.description = item.description
                userRecipeModel.iceQuantValue = item.iceQuantValue.roundToInt()
                userRecipeModel.additionalInstrucutions = item.additionalInstrucutions
                val recipeTempModel = Config.getUserRecipe(requireContext(), userRecipeModel)
                for (rtm in recipeTempModel.userCuratedMixersBaseModels) {
                    val curatedMixersBaseModel = CuratedMixersBaseModel()
                    curatedMixersBaseModel.id = rtm.id
                    curatedMixersBaseModel.name = rtm.name
                    curatedMixersBaseModel.fkIngredientMixer = rtm.fkIngredientMixer
                    curatedMixersBaseModel.fkRecipeDisp = rtm.fkCustomRecipeDisp
                    curatedMixersBaseModel.mixerQuantValue = rtm.mixerQuantValue
                    item.curatedMixersBaseModels.add(curatedMixersBaseModel)
                }
                for (rtm in recipeTempModel.userCuratedIngredientsBaseModels) {
                    val curatedIngredientsBaseModel = CuratedIngredientsBaseModel()
                    curatedIngredientsBaseModel.id = rtm.id
                    curatedIngredientsBaseModel.name = rtm.name
                    curatedIngredientsBaseModel.fkIngredientBase = rtm.fkIngredientBase
                    curatedIngredientsBaseModel.fkRecipeDisp = rtm.fkCustomRecipeDisp
                    curatedIngredientsBaseModel.fkIngredientBase = rtm.fkIngredientBase
                    item.curatedIngredientsBaseModels.add(curatedIngredientsBaseModel)
                }
                userRecipeModel.userCuratedIngredientsGarnishModels =
                    (AppDatabase.getDatabase(requireContext())?.userCuratedIngredientsGarnishDao()
                        ?.getAllById(item.id) as ArrayList<UserCuratedIngredientsGarnishModel>?)!!
                for (rtm in userRecipeModel.userCuratedIngredientsGarnishModels) {
                    val curatedGarnishModel = CuratedIngredientsGarnishModel()
                    curatedGarnishModel.id = rtm.id
                    val garnishName =
                        AppDatabase.getDatabase(requireContext())?.garnishDao()?.getNameById(rtm.id)
                    curatedGarnishModel.name = garnishName
                    curatedGarnishModel.fkIngredientGarnish = rtm.fkIngredientGarnish
                    curatedGarnishModel.fkRecipeDisp = rtm.fkCustomRecipeDisp
                    curatedGarnishModel.garnishQuantMetric = rtm.garnishQuantMetric!!.toInt()
                    curatedGarnishModel.requiredExtra = rtm.requiredExtra
                    curatedGarnishModel.garnishQuantValue = rtm.garnishQuantValue!!.toDouble()
                    item.curatedIngredientsGarnishModels.add(curatedGarnishModel)
                }
            }
        }

        for (recipe in recipeModels) {
            for (base in recipe.curatedIngredientsBaseModels) {
                base.recipeName.add(recipe.name)
            }

            for (mixer in recipe.curatedMixersBaseModels) {
                val curatedBaseModel = CuratedIngredientsBaseModel()
                curatedBaseModel.name = mixer.name
                curatedBaseModel.baseQuantValue = mixer.mixerQuantValue
                curatedBaseModel.id = mixer.id
                curatedBaseModel.brand = mixer.brand
                curatedBaseModel.brandIcon = mixer.brandIcon
                curatedBaseModel.recipeName.add(recipe.name)
                curatedBaseModel.fkIngredientBase = mixer.fkIngredientMixer
                recipe.curatedIngredientsBaseModels.add(curatedBaseModel)
            }

            for (ingredient in recipe.curatedIngredientsBaseModels) {
                var isAlreadyInList = false
                for (ing in ingredientList) {
                    if (ing.name == ingredient.name) {
                        ing.baseQuantValue += ingredient.baseQuantValue
                        ing.recipeName.addAll(ingredient.recipeName)
                        isAlreadyInList = true
                        break
                    }
                }
                if (!isAlreadyInList) {
                    ingredientList.add(ingredient)
                }
            }

            for (gr in recipe.curatedIngredientsGarnishModels) {
                if (gr.requiredExtra == 1) {
                    val name: String = AppDatabase.getDatabase(requireContext())!!.garnishDao()!!
                        .getNameById(gr.fkIngredientGarnish)
                    gr.name = name
                    var isAlreadyInList = false
                    for (ing in additionalIngredientList) {
                        if (ing.name == gr.name) {
                            ing.garnishQuantValue += gr.garnishQuantValue
                            isAlreadyInList = true
                            break
                        }
                    }
                    if (!isAlreadyInList) {
                        additionalIngredientList.add(gr)
                    }
                }
            }

            for (gr in recipe.curatedIngredientsGarnishModels) {
                if (gr.requiredExtra == 0) {
                    val name: String = AppDatabase.getDatabase(requireContext())!!.garnishDao()!!
                        .getNameById(gr.fkIngredientGarnish)
                    gr.name = name
                    var isAlreadyInList = false
                    for (ing in garnishList) {
                        if (ing == gr.name) {
                            isAlreadyInList = true
                            break
                        }
                    }
                    if (!isAlreadyInList) {
                        garnishList.add(gr.name!!)
                    }
                }
            }
        }

        ingredientList.sortBy { it.name }
        additionalIngredientList.sortBy { it.name }
        garnishList.sortBy { it }

        val ingredientAdapter = PartyModeIngredientsAdapter(
            requireActivity(), ingredientList, qtyMeasurementText
        )
        val layoutManager = LinearLayoutManager(requireActivity())
        rvIngredients.layoutManager = layoutManager
        rvIngredients.adapter = ingredientAdapter

        val additionalIngredientAdapter =
            RecipeMixerAdditionalIngredientsAdapter(additionalIngredientList, requireActivity())
        rvAdditionalIngredients.layoutManager = LinearLayoutManager(requireActivity())
        rvAdditionalIngredients.adapter = additionalIngredientAdapter

        val str = StringBuilder("")
        val garnishDistinct = ArrayList<String>()
        for (garnish in garnishList) {
            if (!garnishDistinct.contains(garnish)) {
                garnishDistinct.add(garnish)
            } else {
                continue
            }
        }
        for (eachStr in garnishDistinct) {
            str.append(eachStr).append(", ").trim()
        }
        var s = str.toString().trim { it <= ' ' }
        if (s.endsWith(",")) {
            s = s.substring(0, s.length - 1)
        }
        var commaseparatedlist = s.toString()
        if (commaseparatedlist.isNotEmpty()) {
            commaseparatedlist =
                commaseparatedlist.substring(0, commaseparatedlist.length - 1).trim()
        }
        garnishInfoTv.text = commaseparatedlist

        if (ingredientList.isEmpty()) {
            ingredientsTv.visibility = View.GONE
            rvIngredients.visibility = View.GONE
            line1.visibility = View.GONE
        }
        if (additionalIngredientList.isEmpty()) {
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
                    ivArrowOpenClose.scaleY = 1f
                } else {
                    rvIngredients.visibility = View.VISIBLE
                    ivArrowOpenClose.scaleY = -1f
                }
            }
        }
    }
}