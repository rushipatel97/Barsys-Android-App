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

        val person_img = view.findViewById<RoundedImageView>(R.id.person_img)
        val person_name_tv = view.findViewById<TextView>(R.id.person_name_tv)
        val description_tv = view.findViewById<TextView>(R.id.description_tv)

        Glide.with(requireActivity()).load(mixologist?.userDisplayImage).into(person_img)
        person_name_tv.text = mixologist?.username
        description_tv.text = Html.fromHtml(mixologist?.aboutMe)
        return view
    }
}