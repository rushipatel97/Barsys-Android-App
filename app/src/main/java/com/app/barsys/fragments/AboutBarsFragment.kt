package com.app.barsys.fragments

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.text.Html
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import com.app.barsys.R
import com.app.barsys.models.BarsModel
import com.app.barsys.models.MixologistModel
import com.app.barsys.utils.Constants
import com.bumptech.glide.Glide
import com.makeramen.roundedimageview.RoundedImageView

class AboutBarsFragment(private var mixologist: BarsModel?) : Fragment() {
    private lateinit var personNameTv: TextView
    private lateinit var personImg: ImageView
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_about_bars, container, false)
        personImg = view.findViewById<ImageView>(R.id.personImg)
        personNameTv = view.findViewById<TextView>(R.id.personNameTv)
        val descriptionTv = view.findViewById<TextView>(R.id.descriptionTv)

        personNameTv.visibility = View.GONE
        personImg.visibility = View.GONE

        descriptionTv.text = Html.fromHtml(mixologist?.description!!.trim())
        return view
    }

    fun updateName(name: String) {
        personNameTv.visibility = View.VISIBLE
        personImg.visibility = View.VISIBLE
        personNameTv.text = name
    }

}