package com.app.barsys.fragments

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.app.barsys.R
import com.app.barsys.models.MixologistModel
import com.app.barsys.utils.Constants.openInstagramProfile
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
        val facebookImageView = view.findViewById<ImageView>(R.id.facebookImageView)
        val instagramImageView = view.findViewById<ImageView>(R.id.instagramImageView)
        val twitterImageView = view.findViewById<ImageView>(R.id.twitterImageView)

        facebookImageView.setOnClickListener {
            if (mixologist == null || mixologist!!.facebook_profile_url == null) {
                return@setOnClickListener
            }
            var url = mixologist?.facebook_profile_url!!
            if (!url.startsWith("http://") && !url.startsWith("https://")) {
                url = "http://$url"
            }
            val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            startActivity(browserIntent)
        }

        instagramImageView.setOnClickListener {
            /*  if (mixologist == null || mixologist!!.instagram_profile_url == null){
                  return@setOnClickListener
              }

              var url = mixologist?.instagram_profile_url!!
              if (!url.startsWith("http://") && !url.startsWith("https://")) {
                  url = "http://$url"
              }
              val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
              startActivity(browserIntent)*/
            openInstagramProfile(mixologist?.username!!.replace("@", ""), requireActivity())
        }

        twitterImageView.setOnClickListener {

            if (mixologist == null || mixologist!!.twitter_profile_url == null) {
                return@setOnClickListener
            }
            var url = mixologist?.twitter_profile_url!!
            if (!url.startsWith("http://") && !url.startsWith("https://")) {
                url = "http://$url"
            }
            val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            startActivity(browserIntent)
        }

        Glide.with(requireActivity()).load(mixologist?.userDisplayImage)
            .placeholder(requireContext().resources.getDrawable(R.drawable.thumbnail))
            .into(personImg)
        personNameTv.text = mixologist?.username
        val plainText = mixologist?.aboutMe?.let { stripHtmlTags(it) }
        descriptionTv.text = plainText
        return view
    }

    fun stripHtmlTags(html: String): String {
        return html.replace(Regex("<[^>]+>"), "").trim()
    }
}