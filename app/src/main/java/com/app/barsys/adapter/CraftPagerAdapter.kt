package com.app.barsys.adapter

import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.app.barsys.fragments.CraftFragment
import com.app.barsys.fragments.MultiMixListFragment
import com.app.barsys.fragments.MyBarFragment
import com.app.barsys.fragments.StationFragment

class CraftPagerAdapter(fragment: Fragment,
                        private val includeStation: Boolean
) : FragmentStateAdapter(fragment) {
    private val pages = listOf(
        CraftFragment(),           // Fixed: Ready to Pour
        MyBarFragment(),           // Fixed: My Bar
        if (includeStation) StationFragment() else MultiMixListFragment()  // Optional
    )

    override fun getItemCount() = pages.size

    override fun createFragment(position: Int) = pages[position]

    override fun getItemId(position: Int): Long =
        pages[position]::class.java.hashCode().toLong()

    override fun containsItem(itemId: Long): Boolean =
        pages.any { it::class.java.hashCode().toLong() == itemId }
}