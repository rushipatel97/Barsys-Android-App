package com.app.barsys.fragments

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.adapter.ReadyToPourAdapter
import com.app.barsys.models.BlogPostModel

class CraftFragment : Fragment() {
    var isLike = false
    lateinit var like_img: ImageView
    lateinit var readyToPourRv: RecyclerView

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_craft, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        init(view)
        setReadyToPourLayout()
    }

    private fun setReadyToPourLayout() {
        val readyToPourList: ArrayList<BlogPostModel> = ArrayList()
        readyToPourList.add(
            BlogPostModel(
                R.drawable.ready_to_pour_img_1,
                "Classic Margarita",
                "Lorem, Ipsum, Vueka, Lorem",
                false,
                "6"
            )
        )
        readyToPourList.add(
            BlogPostModel(
                R.drawable.ready_to_pour_img_2,
                "Classic Margarita",
                "Lorem, Ipsum, Vueka, Lorem",
                false,
                "6"
            )
        )
        readyToPourList.add(
            BlogPostModel(
                R.drawable.ready_to_pour_img_3,
                "Classic Margarita",
                "Lorem, Ipsum, Vueka, Lorem",
                false,
                "6"
            )
        )
        readyToPourList.add(
            BlogPostModel(
                R.drawable.ready_to_pour_img_4,
                "Classic Margarita",
                "Lorem, Ipsum, Vueka, Lorem",
                false,
                "6"
            )
        )

        val layoutManager =
            LinearLayoutManager(requireContext(), LinearLayoutManager.VERTICAL, false)

        val readyAdapter = ReadyToPourAdapter(readyToPourList, requireContext())
        readyToPourRv.setLayoutManager(layoutManager)
        readyToPourRv.setAdapter(readyAdapter)
        readyToPourRv.setOnFlingListener(null)
    }

    private fun init(view: View) {
        like_img = view.findViewById(R.id.like_img)
        readyToPourRv = view.findViewById(R.id.readyToPourRv)
        like_img.setOnClickListener {
            isLike = !isLike
            if (isLike) {
                like_img.setImageResource(R.drawable.heart_create_red)
            } else {
                like_img.setImageResource(R.drawable.heart_create)
            }
        }
    }
}