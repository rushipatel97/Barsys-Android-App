package com.app.barsys.adapter

import android.content.Context
import android.content.Intent
import android.text.Html
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.activities.ExploreRecipeActivity
import com.app.barsys.activities.HomeActivity
import com.app.barsys.activities.MixListDetailsActivity
import com.app.barsys.database.AppDatabase
import com.app.barsys.database.PlayListsTable
import com.app.barsys.models.RecipeModel
import com.app.barsys.utils.AnalyticsEvent
import com.app.barsys.utils.Config
import com.app.barsys.utils.Constants
import com.bumptech.glide.Glide
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ExploreRecipeListAdapter(
    private val mContext: Context,
    private val exploreRecipeList: ArrayList<PlayListsTable>
) :
    RecyclerView.Adapter<ExploreRecipeListAdapter.MyViewHolder>() {

    class MyViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val layoutTitleText: TextView = view.findViewById(R.id.layoutTitleText)
        val seeAllLayout: RelativeLayout = view.findViewById(R.id.seeAllLayout)
        val recyclerViewOne: RecyclerView = view.findViewById(R.id.recyclerViewOne)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
        val itemView: View = LayoutInflater.from(parent.context)
            .inflate(R.layout.activity_sub_view_two, parent, false)
        return MyViewHolder(itemView)
    }

    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        val exploreRecipeModel: PlayListsTable = exploreRecipeList[holder.absoluteAdapterPosition]
        holder.layoutTitleText.text = exploreRecipeModel.name
        val recipeModels: ArrayList<RecipeModel> = ArrayList()

        GlobalScope.launch(Dispatchers.Main) {
            val data = withContext(Dispatchers.IO) {
                val recipeIds = AppDatabase.getDatabase(mContext)?.playListRecipeDao()
                    ?.getAll(exploreRecipeModel.playListId)
                if (recipeIds != null) {
                    for (rIds in recipeIds) {
                        AppDatabase.getDatabase(mContext)?.recipeDao()?.getFromId(rIds.fkRecipeDisp)
                            ?.let {
                                recipeModels.add(
                                    it
                                )
                            }
                    }
                }
            }
            val readyAdapter =
                MixListDetailsAdapter(Config.getRecipes(mContext, recipeModels), mContext, object: MixListDetailsAdapter.CraftCallBack{
                    override fun onCraftClick(recipeId: Int) {

                    }
                })
            val layoutManager = LinearLayoutManager(mContext, LinearLayoutManager.HORIZONTAL, false)
            holder.recyclerViewOne.layoutManager = layoutManager
            holder.recyclerViewOne.adapter = readyAdapter

            AnalyticsEvent().setRecipeCountFromRecyclerGridView(
                holder.recyclerViewOne,
                mContext,
                Config.getRecipes(mContext, recipeModels),
                holder.recyclerViewOne.layoutManager as LinearLayoutManager
            )
        }

        holder.seeAllLayout.setOnClickListener {
            val intent = Intent(mContext, MixListDetailsActivity::class.java)
            intent.putExtra("playListId", exploreRecipeModel.playListId)
            intent.putExtra("isFromMyMixList", false)
            (mContext as ExploreRecipeActivity).startActivityForResult(
                intent,
                Constants.MoreOptionRequestCode
            )
        }
    }

    override fun getItemCount(): Int {
        return exploreRecipeList.size
    }

    override fun getItemId(position: Int): Long {
        return super.getItemId(position)
    }

    override fun getItemViewType(position: Int): Int {
        return super.getItemViewType(position)
    }
}
