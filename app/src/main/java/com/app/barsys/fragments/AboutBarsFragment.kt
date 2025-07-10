package com.app.barsys.fragments

import android.os.Bundle
import android.text.Html
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.app.barsys.R
import com.app.barsys.models.BarsModel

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