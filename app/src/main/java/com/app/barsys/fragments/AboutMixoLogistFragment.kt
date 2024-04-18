package com.app.barsys.fragments

import android.os.Bundle
import android.text.Html
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.app.barsys.R
import com.app.barsys.models.MixologistModel
import com.bumptech.glide.Glide
import com.makeramen.roundedimageview.RoundedImageView

class AboutMixoLogistFragment(private var mixologist: MixologistModel?) : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        val view = inflater.inflate(R.layout.fragment_about_mixologist, container, false)

        val personImg = view.findViewById<RoundedImageView>(R.id.personImg)
        val personNameTv = view.findViewById<TextView>(R.id.personNameTv)
        val descriptionTv = view.findViewById<TextView>(R.id.descriptionTv)

        Glide.with(requireActivity()).load(mixologist?.userDisplayImage).into(personImg)
        personNameTv.text = mixologist?.username
        descriptionTv.text = Html.fromHtml(mixologist?.aboutMe)
        return view
    }
}