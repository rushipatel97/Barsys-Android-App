package com.app.barsys.fragments

import android.os.Bundle
import android.text.Html
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import com.app.barsys.R
import com.app.barsys.database.AppDatabase
import com.app.barsys.models.RecipeModel
import com.app.barsys.models.UserRecipeModel
import com.app.barsys.utils.Config
import com.bumptech.glide.Glide
import com.makeramen.roundedimageview.RoundedImageView

class AboutRecipeFragment : Fragment {

    lateinit var recipeModel : RecipeModel

    constructor()
    constructor(recipeModel: RecipeModel){
        this.recipeModel = recipeModel
    }
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        val view =  inflater.inflate(R.layout.fragment_about_recipe, container, false)

        val descriptionTv : TextView = view.findViewById(R.id.description_tv)
        val iceTextView : TextView = view.findViewById(R.id.iceTextView)
        val glassTextView : TextView = view.findViewById(R.id.glassTextView)
        val garnishTextView : TextView = view.findViewById(R.id.garnishTextView)
        val extraTextView : TextView = view.findViewById(R.id.extraTextView)
        val person_name_tv : TextView = view.findViewById(R.id.person_name_tv)
        val person_img : RoundedImageView = view.findViewById(R.id.person_img)


        if (recipeModel.fkPublishedBy != 0){
            val brand = AppDatabase.getDatabase(requireActivity())?.ingredientsBrandDao()?.getIngredientById(recipeModel.fkPublishedBy)
            if (brand != null){
                person_name_tv.text = brand.brandName
                Glide.with(requireActivity()).load(brand.brandIcon).into(person_img)
            }
        }

        descriptionTv.text = Html.fromHtml(recipeModel.description).trim()
        iceTextView.text = AppDatabase.getDatabase(requireActivity())?.iceDao()?.getById(recipeModel.fkIngredientIce)
        glassTextView.text = AppDatabase.getDatabase(requireActivity())?.glassDao()?.getById(recipeModel.fkIngredientGlass)
        garnishTextView.text = Config.getNonRequiredGarnish(requireContext(), recipeModel.id, true)!![0]
        extraTextView.text = Html.fromHtml(recipeModel.additionalInstrucutions)

        return view
    }
}