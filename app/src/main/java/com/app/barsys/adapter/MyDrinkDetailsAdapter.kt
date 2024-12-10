package com.app.barsys.adapter

import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.activities.RecipeActivity
import com.app.barsys.activities.SaveDrinkActivity
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.database.AppDatabase
import com.app.barsys.models.LikeUnlikeModel
import com.app.barsys.models.LiquorAndMixerItemModel
import com.app.barsys.models.RecipeModel
import com.app.barsys.models.UserRecipeModel
import com.app.barsys.utils.Config
import com.app.barsys.utils.Constants
import com.app.barsys.utils.MoreOptionMixListCustomDialog
import com.bumptech.glide.Glide
import com.makeramen.roundedimageview.RoundedImageView

class MyDrinkDetailsAdapter(
    private val drinkDetailsList: ArrayList<UserRecipeModel>,
    private val mContext: Context,
    private val deleteCount: DeleteCount
) :
    RecyclerView.Adapter<MyDrinkDetailsAdapter.MyDrinkDetailsViewHolder>() {
    interface DeleteCount {
        fun onDeleteCount(position: Int)
    }

    private var liquorItemList = ArrayList<LiquorAndMixerItemModel>()
    private var mixerItemList = ArrayList<LiquorAndMixerItemModel>()

    inner class MyDrinkDetailsViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val exploreRecipeDetailsIv: RoundedImageView =
            itemView.findViewById(R.id.exploreRecipeDetailsIv)
        val titleTv: TextView = itemView.findViewById(R.id.titleTv)
        val subTitleTv: TextView = itemView.findViewById(R.id.subTitleTv)
        val heartTv: ImageView = itemView.findViewById(R.id.heartTv)
        val moreOptionIv: ImageView = itemView.findViewById(R.id.moreOptionIv)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyDrinkDetailsViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_drink_details_layout, parent, false)
        return MyDrinkDetailsViewHolder(view)
    }

    override fun onBindViewHolder(holder: MyDrinkDetailsViewHolder, position: Int) {
        holder.setIsRecyclable(false)
        val allMixList = drinkDetailsList[position]
        Glide.with(mContext).load(allMixList.image)
            .placeholder(mContext.resources.getDrawable(R.drawable.thumbnail))
            .into(holder.exploreRecipeDetailsIv)
        holder.titleTv.text = allMixList.name
        holder.subTitleTv.text = allMixList.recipesIngredients

        Config.setLikeDislike(allMixList.likedByYou, holder.heartTv)

        holder.heartTv.setOnClickListener {
            val likeUnlikeModel: LikeUnlikeModel
            val returnIntent = Intent()
            if (allMixList.likedByYou == 1) {
                allMixList.likedByYou = 0
                likeUnlikeModel = LikeUnlikeModel(0, allMixList.id, allMixList.likedByYou)
                returnIntent.putExtra("isLike", 0)
            } else {
                allMixList.likedByYou = 1
                likeUnlikeModel = LikeUnlikeModel(0, allMixList.id, allMixList.likedByYou)
                returnIntent.putExtra("isLike", 1)
            }

            returnIntent.putExtra("id", allMixList.id)
            (mContext as BaseActivity).setResult(AppCompatActivity.RESULT_OK,returnIntent)

            (mContext as BaseActivity).likeUnlike(
                mContext,
                likeUnlikeModel,
                Constants.PostUserFavoritesApiCall
            )
            Config.setLikeDislike(allMixList.likedByYou, holder.heartTv)
        }

        holder.itemView.setOnClickListener {
            val intent = Intent(mContext, RecipeActivity::class.java)
            intent.putExtra("recipeId", allMixList.id)
            intent.putExtra("isCustom", true)
            (mContext as BaseActivity).startActivityForResult(
                intent,
                Constants.MoreOptionRequestCode
            )
        }
        holder.moreOptionIv.setOnClickListener {
            val customDialog = MoreOptionMixListCustomDialog(mContext, holder.moreOptionIv, true)
            customDialog.setEditClickListener {
                /* val intent = Intent()
                 intent.putExtra("tab", 2)
                 intent.putExtra("recipeId", allMixList.id)
                 intent.putExtra("fromRecipeDetails", true)
                 intent.putExtra("isCustom", true)
                 intent.putExtra("isFromEdit", true)
                 (mContext as BaseActivity).setResult(AppCompatActivity.RESULT_OK, intent)
                 (mContext as BaseActivity).finish()*/
                setRecipeModelData(allMixList)

                val intent = Intent(mContext, SaveDrinkActivity::class.java)
                intent.putExtra("recipeId", allMixList.id)
                intent.putExtra("isCustom", true)
                intent.putExtra("isFromEdit", true)
                intent.putExtra("fromRecipeDetails", true)
                intent.putExtra("liquorItemList", liquorItemList)
                intent.putExtra("mixerItemList", mixerItemList)
                (mContext as BaseActivity).startActivityForResult(
                    intent,
                    Constants.MoreOptionRequestCode
                )
            }
            customDialog.setDeleteClickListener {
                val builder = AlertDialog.Builder(mContext, R.style.CustomAlertDialogStyle)
                builder.setMessage("Are you sure you want to delete?")
                    .setCancelable(false)
                    .setPositiveButton("Yes") { dialog, id ->
                        dialog.cancel()
                        (mContext as BaseActivity).deleteUserCustomRecipeApicall(
                            mContext,
                            allMixList.id,
                            Constants.DeleteUserRecipe
                        )
                        deleteCount.onDeleteCount(position)
                        drinkDetailsList.remove(allMixList)
                        val returnIntent = Intent()
                        returnIntent.putExtra("id", -1)

                        (mContext as BaseActivity).setResult(AppCompatActivity.RESULT_OK,returnIntent)
                        notifyDataSetChanged()
                    }
                    .setNegativeButton("Cancel") { dialog, id -> dialog.cancel() }
                val alert = builder.create()
                alert.show()
            }
            customDialog.show()

        }
    }

    private fun setRecipeModelData(recipeModel: UserRecipeModel) {

        liquorItemList.clear()
        mixerItemList.clear()

        val userCuratedIngredientsBaseModel =
            AppDatabase.getDatabase(mContext)?.userCuratedIngredientsBaseDao()
                ?.getAll(recipeModel.id)

        if (userCuratedIngredientsBaseModel != null) {
            for (rM in userCuratedIngredientsBaseModel) {
                liquorItemList.add(
                    LiquorAndMixerItemModel(
                        rM.name,
                        "",
                        false,
                        "",
                        rM.baseQuantValue!!.toDouble(),
                        rM.fkIngredientBase,
                        0,
                        0
                    )
                )
            }
        }

        val userCuratedMixersBaseModels =
            AppDatabase.getDatabase(mContext)?.userCuratedMixerBaseDao()?.getAll(recipeModel.id)

        if (userCuratedMixersBaseModels != null) {
            for (rM in userCuratedMixersBaseModels!!) {
                mixerItemList.add(
                    LiquorAndMixerItemModel(
                        rM.name,
                        "",
                        false,
                        "",
                        rM.mixerQuantValue,
                        rM.fkIngredientMixer,
                        0,
                        0
                    )
                )
            }
        }


    }

    override fun getItemCount(): Int {
        return drinkDetailsList.size
    }
}