package com.app.barsys.activities

import android.content.Intent
import android.os.Bundle
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.app.barsys.R
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.models.LiquorAndMixerItemModel
import com.app.barsys.models.UserModel
import com.google.common.reflect.TypeToken
import com.google.gson.Gson
import java.lang.reflect.Type

class SelectQuantityActivity : BaseActivity() {

    private lateinit var backImg: ImageView
    private lateinit var mlTv: TextView
    private lateinit var ozTv: TextView
    private lateinit var itemNameTv: TextView
    private lateinit var addTv: TextView
    private lateinit var enterQtyEdt: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_select_quantity)

        backImg = findViewById(R.id.back_img)
        mlTv = findViewById(R.id.mlTv)
        ozTv = findViewById(R.id.ozTv)
        itemNameTv = findViewById(R.id.itemNameTv)
        addTv = findViewById(R.id.addTv)
        enterQtyEdt = findViewById(R.id.enterQtyEdt)

        val item : LiquorAndMixerItemModel = intent.getSerializableExtra("item") as LiquorAndMixerItemModel

        itemNameTv.text = item.title

        backImg.setOnClickListener {
            finish()
        }

        addTv.setOnClickListener {

            if (enterQtyEdt.text.toString().trim() == ""){
                showToast("Please enter quantity")
                return@setOnClickListener
            }

            if (enterQtyEdt.text.toString().trim().contains("0")){
                if (Integer.parseInt(enterQtyEdt.text.toString().trim()) == 0){
                    showToast("Please enter quantity")
                    return@setOnClickListener
                }
            }

            item.qty = Integer.parseInt(enterQtyEdt.text.toString().trim()).toDouble()

            val intent = Intent()
            intent.putExtra("item", item)
            setResult(RESULT_OK,intent)
            finish()
        }

        mlTv.setOnClickListener {
            mlTv.setBackgroundDrawable(resources.getDrawable(R.drawable.capsule_shape_red_fill_round_corner))
            mlTv.setTextColor(resources.getColor(R.color.black))

            ozTv.setBackgroundDrawable(resources.getDrawable(R.drawable.capsule_shape_black_fill_round_corner_28))
            ozTv.setTextColor(resources.getColor(R.color.white))

        }

        ozTv.setOnClickListener {
            ozTv.setBackgroundDrawable(resources.getDrawable(R.drawable.capsule_shape_red_fill_round_corner))
            ozTv.setTextColor(resources.getColor(R.color.black))

            mlTv.setBackgroundDrawable(resources.getDrawable(R.drawable.capsule_shape_black_fill_round_corner_28))
            mlTv.setTextColor(resources.getColor(R.color.white))
        }
    }
}