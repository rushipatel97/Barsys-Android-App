package com.app.barsys.fragments

import android.os.Bundle
import android.text.Html
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.RelativeLayout
import android.widget.TextView
import com.app.barsys.R
import com.app.barsys.database.AppDatabase
import com.app.barsys.models.RecipeModel
import com.app.barsys.models.UserCuratedIngredientsGarnishModel
import com.app.barsys.utils.Config
import com.bumptech.glide.Glide
import com.google.gson.Gson
import com.makeramen.roundedimageview.RoundedImageView

class AboutRecipeFragment : Fragment {

    private var recipeModel = RecipeModel()

    constructor()
    constructor(recipeModel: RecipeModel) {
        this.recipeModel = recipeModel
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        val view = inflater.inflate(R.layout.fragment_about_recipe, container, false)

        val descriptionTv: TextView = view.findViewById(R.id.descriptionTv)
        val iceTextView: TextView = view.findViewById(R.id.iceTextView)
        val glassTextView: TextView = view.findViewById(R.id.glassTextView)
        val garnishTextView: TextView = view.findViewById(R.id.garnishTextView)
        val extraTextView: TextView = view.findViewById(R.id.extraTextView)
        val person_name_tv: TextView = view.findViewById(R.id.person_name_tv)
        val person_img: RoundedImageView = view.findViewById(R.id.person_img)
        val infoLayout1: LinearLayout = view.findViewById(R.id.infoLayout1)
        val infoLayout2: LinearLayout = view.findViewById(R.id.infoLayout2)
        val infoLayout3: LinearLayout = view.findViewById(R.id.infoLayout3)
        val infoLayout4: LinearLayout = view.findViewById(R.id.infoLayout4)
        val nameLayout: RelativeLayout = view.findViewById(R.id.nameLayout)

        if (recipeModel.fkPublishedBy != 0) {
            val brand = AppDatabase.getDatabase(requireActivity())?.ingredientsBrandDao()
                ?.getIngredientById(recipeModel.fkPublishedBy)
            if (brand != null) {
                nameLayout.visibility = View.VISIBLE

                person_name_tv.text = brand.brandName
                Glide.with(requireActivity()).load(brand.brandIcon)
                    .placeholder(resources.getDrawable(R.drawable.thumbnail)).into(person_img)
            } else {
                nameLayout.visibility = View.GONE
            }
        } else {
            nameLayout.visibility = View.GONE
        }

        if (recipeModel.about.isNotEmpty()) {
            descriptionTv.text = Html.fromHtml(recipeModel.about).trim()
        } else {
            if (recipeModel.description.isNotEmpty()) {
                descriptionTv.text = Html.fromHtml(recipeModel.description).trim()
            } else {
                descriptionTv.visibility = View.GONE
            }

        }


        iceTextView.text = AppDatabase.getDatabase(requireActivity())?.iceDao()
            ?.getById(recipeModel.fkIngredientIce)
        if (iceTextView.text.trim().isEmpty()) {
            infoLayout1.visibility = View.GONE
        }
        glassTextView.text = AppDatabase.getDatabase(requireActivity())?.glassDao()
            ?.getById(recipeModel.fkIngredientGlass)

        if (glassTextView.text.trim().isEmpty()) {
            infoLayout2.visibility = View.GONE
        }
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

            garnishTextView.text = stringBuilder.toString().trim()

        } else {
            garnishTextView.text =
                Config.getNonRequiredGarnish(requireContext(), recipeModel.id, true)!![0]
        }

        if (garnishTextView.text.trim().isEmpty()) {
            infoLayout3.visibility = View.GONE
        }

        extraTextView.text = Html.fromHtml(recipeModel.additionalInstrucutions)

        if (extraTextView.text.trim().isEmpty()) {
            infoLayout4.visibility = View.GONE
        }

        return view
    }
}