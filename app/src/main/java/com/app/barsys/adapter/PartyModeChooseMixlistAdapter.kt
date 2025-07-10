package com.app.barsys.adapter

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import com.app.barsys.R
import com.app.barsys.activities.PartyModeChooseMixlist
import com.app.barsys.activities.PartyModeMixlistActivity
import com.app.barsys.database.PlayListsTable
import com.app.barsys.models.MixlistTypeModel
import com.app.barsys.utils.Constants

class PartyModeChooseMixlistAdapter(
    val context: Context,
    var lst: List<MixlistTypeModel>,
    val playList: List<PlayListsTable>
) :
    RecyclerView.Adapter<PartyModeChooseMixlistAdapter.ChooserViewHolder>() {
    private lateinit var partyModeChooseMixlistElementAdapter: PartyModeChooseMixlistElementAdapter

    inner class ChooserViewHolder(view: View) : ViewHolder(view) {
        val ll_see_all = view.findViewById<LinearLayout>(R.id.ll_see_all)
        val tvTitleOfMixlist = view.findViewById<TextView>(R.id.tvTitleOfMixlist)
        val rvChooserMixlist = view.findViewById<RecyclerView>(R.id.rvChooserMixlist)
    }

    override fun onBindViewHolder(holder: ChooserViewHolder, position: Int) {
        val obj = lst[position]
        if (obj.mixlistType == 1) {
            val starterKits = playList.filter { it.viewType == 1 }
            if (starterKits.isNotEmpty()) {
                setChooseMixlistBannerElementForViewType(holder, obj, starterKits)
            } else {
                holder.itemView.visibility = View.GONE
            }
        } else {
            val myMixlist = playList.filter { it.viewType == 2 }
            if (myMixlist.isNotEmpty()) {
                setChooseMixlistBannerElementForViewType(holder, obj, myMixlist)
            } else {
                holder.itemView.visibility = View.GONE
            }
        }
    }

    private fun setChooseMixlistBannerElementForViewType(
        holder: ChooserViewHolder,
        obj: MixlistTypeModel,
        playList: List<PlayListsTable>?
    ) {
        holder.tvTitleOfMixlist.text =
            String.format("%s", obj.mixlistName ?: "Mixlist Name not available")
        partyModeChooseMixlistElementAdapter =
            PartyModeChooseMixlistElementAdapter(context, playList!!)
        holder.rvChooserMixlist.adapter = partyModeChooseMixlistElementAdapter
        partyModeChooseMixlistElementAdapter.notifyItemRangeChanged(0, playList.size - 1)
        holder.ll_see_all.setOnClickListener {
            if (obj.mixlistType == 1) {
                openActivityForPartyMode(Constants.isOpenStarterKit)
            } else {
                openActivityForPartyMode(Constants.isOpenMyMixlist)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ChooserViewHolder {
        val vh = ChooserViewHolder(
            LayoutInflater.from(parent.context).inflate(R.layout.rv_choose_mixlist, parent, false)
        )
        return vh
    }

    private fun openActivityForPartyMode(tagKey: String) {
        val intent = Intent(context, PartyModeMixlistActivity::class.java)
        intent.putExtra(tagKey, true)
        (context as PartyModeChooseMixlist).startActivity(intent)
    }

    override fun getItemCount(): Int {
        return lst.size
    }

    fun searchFilteration(filteredList: List<MixlistTypeModel>) {
        this.lst = filteredList
        notifyDataSetChanged()
    }

    fun setData(newList: List<MixlistTypeModel>) {
        this.lst = newList
        notifyDataSetChanged()
    }
}
