package com.app.barsys.fragments

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.StaggeredGridLayoutManager
import com.app.barsys.R
import com.app.barsys.adapter.AllMixListAdapter
import com.app.barsys.adapter.ExploreMoreAdapter
import com.app.barsys.models.BlogPostModel


class BarsysMixlistFragment : Fragment() {
    lateinit var barsysMixListRv: RecyclerView
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_barsys_mixlist, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        init(view)
        setData()
    }

    private fun setData() {
        var allMixList: ArrayList<BlogPostModel> = ArrayList()
        allMixList.add(
            BlogPostModel(
                R.drawable.blog_post_img,
                "Lorem ipsum dolor",
                "Lorem ipsum dolor sit amet, consectetur adipiscing elit, sed do eiusmod",
                false,
                "3"
            )
        )
        allMixList.add(
            BlogPostModel(
                R.drawable.mixlist_img_1,
                "Lorem ipsum dolor",
                "Lorem ipsum dolor sit amet, consectetur adipiscing elit, sed do eiusmod",
                false,
                "3"
            )
        )
        allMixList.add(
            BlogPostModel(
                R.drawable.mixlist_img_2,
                "Lorem ipsum dolor",
                "Lorem ipsum dolor sit amet, consectetur adipiscing elit, sed do eiusmod",
                false,
                "3"
            )
        )
        allMixList.add(
            BlogPostModel(
                R.drawable.mixlist_img_3,
                "Lorem ipsum dolor",
                "Lorem ipsum dolor sit amet, consectetur adipiscing elit, sed do eiusmod",
                false,
                "3"
            )
        )
        allMixList.add(
            BlogPostModel(
                R.drawable.mixlist_img_4,
                "Lorem ipsum dolor",
                "Lorem ipsum dolor sit amet, consectetur adipiscing elit, sed do eiusmod",
                false,
                "3"
            )
        )

        val readyAdapter = AllMixListAdapter(allMixList, requireContext())
        val layoutManager = LinearLayoutManager(context, LinearLayoutManager.VERTICAL, false)
        barsysMixListRv.setLayoutManager(layoutManager)

        barsysMixListRv.setAdapter(readyAdapter)
        barsysMixListRv.setOnFlingListener(null)
    }

    private fun init(view: View) {
        barsysMixListRv = view.findViewById(R.id.barsysMixListRv)
    }

}