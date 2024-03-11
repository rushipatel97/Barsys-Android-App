package com.app.barsys.fragments

import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.RelativeLayout
import android.widget.TextView
import com.app.barsys.R
import com.app.barsys.activities.AddLiqourAndMixerActivity

class CreateFragment : Fragment() {
    lateinit var like_img: ImageView
    lateinit var liqourButtonTv: TextView
    lateinit var mixerButtonTv: TextView
    lateinit var addItemLayout: RelativeLayout
    var isLike = false

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_create, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        like_img = view.findViewById(R.id.like_img)
        liqourButtonTv = view.findViewById(R.id.liqourButtonTv)
        mixerButtonTv = view.findViewById(R.id.mixerButtonTv)
        addItemLayout = view.findViewById(R.id.addItemLayout)


        like_img.setOnClickListener {
            isLike = !isLike
            if (isLike) {
                like_img.setImageResource(R.drawable.heart_create_red)
            } else {
                like_img.setImageResource(R.drawable.heart_create)
            }
        }
        liqourButtonTv.setOnClickListener {
            mixerButtonTv.setBackgroundDrawable(resources.getDrawable(R.drawable.capsule_shape_round_corner_16))

            liqourButtonTv.setBackgroundDrawable(resources.getDrawable(R.drawable.capsule_shape_gray_fill_round_corner_16))
        }
        mixerButtonTv.setOnClickListener {
            mixerButtonTv.setBackgroundDrawable(resources.getDrawable(R.drawable.capsule_shape_gray_fill_round_corner_16))

            liqourButtonTv.setBackgroundDrawable(resources.getDrawable(R.drawable.capsule_shape_round_corner_16))

        }
        addItemLayout.setOnClickListener {
            val intent = Intent(context, AddLiqourAndMixerActivity::class.java)
            startActivity(intent)
        }

    }
}