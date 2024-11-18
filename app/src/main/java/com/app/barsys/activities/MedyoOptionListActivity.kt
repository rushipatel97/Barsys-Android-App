package com.app.barsys.activities

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.ImageView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.app.barsys.R
import com.app.barsys.adapter.BarsAdapter
import com.app.barsys.adapter.MedyoOptionAdapter
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.database.AppDatabase
import com.app.barsys.models.BarsModel
import com.app.barsys.models.BlogPostModel
import com.app.barsys.utils.MoreOptionCustomDialog

class MedyoOptionListActivity : BaseActivity() {
    private lateinit var backImg: ImageView
    private lateinit var moreIv: ImageView
    private lateinit var exploreCocktailsListRv: RecyclerView
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_medyo_option_list)
        init()
        setData()
    }

    private fun setData() {
        val productsList: ArrayList<BlogPostModel> = ArrayList()
        productsList.add(
            BlogPostModel(
                R.drawable.medyo_img_1,
                "Cocktails",
                "Lorem, Ipsum, Vueka, Lorem",
                false,
                "3"
            )
        )
        productsList.add(
            BlogPostModel(
                R.drawable.medyo_img_2,
                "Popular Cocktails",
                "Lorem, Ipsum, Vueka, Lorem",
                false,
                "3"
            )
        )
        productsList.add(
            BlogPostModel(
                R.drawable.medyo_img_3,
                "Cocktail Of The Week",
                "Lorem, Ipsum, Vueka, Lorem",
                false,
                "3"
            )
        )
       /* productsList.add(
            BlogPostModel(
                R.drawable.medyo_img_4,
                "Blogs",
                "Lorem, Ipsum, Vueka, Lorem",
                false,
                "3"
            )
        )
        productsList.add(
            BlogPostModel(
                R.drawable.medyo_img_5_new,
                "Popular Blogs",
                "Lorem, Ipsum, Vueka, Lorem",
                false,
                "3"
            )
        )*/

        val layoutManager = LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)

        val readyAdapter = MedyoOptionAdapter(productsList, this)
        exploreCocktailsListRv.layoutManager = layoutManager
        exploreCocktailsListRv.adapter = readyAdapter
        exploreCocktailsListRv.onFlingListener = null
    }

    private fun init() {
        backImg = findViewById(R.id.backImg)
        moreIv = findViewById(R.id.moreIv)
        exploreCocktailsListRv = findViewById(R.id.exploreCocktailsListRv)
        backImg.setOnClickListener { finish() }
        moreIv.setOnClickListener {
            val customDialog = MoreOptionCustomDialog(this, moreIv)
            customDialog.show()
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        val isTabSelected: Int? = data?.getIntExtra("tab", 0)
        if (isTabSelected != null && isTabSelected != 0) {
            val intent = Intent()
            intent.putExtra("tab", isTabSelected)
            setResult(RESULT_OK, intent)
            finish()
            return
        }
    }
}