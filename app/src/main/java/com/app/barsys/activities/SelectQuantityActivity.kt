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
import com.app.barsys.utils.Config
import com.app.barsys.utils.Constants
import com.app.barsys.utils.MoreOptionCustomDialog
import com.google.common.reflect.TypeToken
import com.google.gson.Gson
import java.lang.reflect.Type

class SelectQuantityActivity : BaseActivity() {

    private lateinit var backImg: ImageView
    private lateinit var removeQtyIv: ImageView
    private lateinit var moreIv: ImageView
    private lateinit var addQtyIv: ImageView
    private lateinit var mlTv: TextView
    private lateinit var ozTv: TextView
    private lateinit var itemNameTv: TextView
    private lateinit var addTv: TextView
    private lateinit var enterQtyEdt: EditText
    private var isMlSelect = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_select_quantity)

        backImg = findViewById(R.id.backImg)
        removeQtyIv = findViewById(R.id.removeQtyIv)
        addQtyIv = findViewById(R.id.addQtyIv)
        mlTv = findViewById(R.id.mlTv)
        ozTv = findViewById(R.id.ozTv)
        itemNameTv = findViewById(R.id.itemNameTv)
        addTv = findViewById(R.id.addTv)
        enterQtyEdt = findViewById(R.id.enterQtyEdt)
        moreIv = findViewById(R.id.moreIv)

        val item: LiquorAndMixerItemModel =
            intent.getSerializableExtra("item") as LiquorAndMixerItemModel

        isMlSelect = Config.getPrefBooleanDefTrue(Constants.isMlSelect)

        if (isMlSelect) {
            setMlUi()
        } else {
            setOzUi()
        }

        itemNameTv.text = item.title

        backImg.setOnClickListener {
            finish()
        }
        addQtyIv.setOnClickListener {
            var qty = 0
            if (enterQtyEdt.text.toString().trim().isNotEmpty()) {
                qty = enterQtyEdt.text.toString().toInt()
            }

            if (isMlSelect && qty < 270) {
                qty += 1
            } else if (!isMlSelect && qty < 34) {
                qty += 1
            }

            enterQtyEdt.setText(qty.toString())

        }
        removeQtyIv.setOnClickListener {
            if (enterQtyEdt.text.toString().trim().isNotEmpty()) {
                var qty = enterQtyEdt.text.toString().toInt()
                if (qty > 0) {
                    qty--
                    enterQtyEdt.setText(qty.toString())
                }
            }
        }

        addTv.setOnClickListener {

            if (enterQtyEdt.text.toString().trim() == "") {
                showToast("Please enter quantity")
                return@setOnClickListener
            }

            if (enterQtyEdt.text.toString().trim().contains("0")) {
                if (Integer.parseInt(enterQtyEdt.text.toString().trim()) == 0) {
                    showToast("Please enter quantity")
                    return@setOnClickListener
                }
            }

            if (isMlSelect && Integer.parseInt(enterQtyEdt.text.toString().trim()) > 270) {
                showToast("Please enter quantity 270 or below")
                return@setOnClickListener
            } else if (!isMlSelect && Integer.parseInt(enterQtyEdt.text.toString().trim()) > 34) {
                showToast("Please enter quantity 34 or below")
                return@setOnClickListener
            }


            item.qty = Integer.parseInt(enterQtyEdt.text.toString().trim()).toDouble()

            val intent = Intent()
            intent.putExtra("item", item)
            setResult(RESULT_OK, intent)
            finish()
        }

        mlTv.setOnClickListener {
            setMlUi()
        }

        ozTv.setOnClickListener {
            setOzUi()
        }
        moreIv.setOnClickListener {
            val customDialog = MoreOptionCustomDialog(this, moreIv)
            customDialog.show()
        }
    }

    private fun setOzUi() {
        ozTv.setBackgroundDrawable(resources.getDrawable(R.drawable.capsule_shape_red_fill_round_corner))
        ozTv.setTextColor(resources.getColor(R.color.black))

        mlTv.setBackgroundDrawable(resources.getDrawable(R.drawable.capsule_shape_black_fill_round_corner_28))
        mlTv.setTextColor(resources.getColor(R.color.white))
        isMlSelect = false
    }

    private fun setMlUi() {
        mlTv.setBackgroundDrawable(resources.getDrawable(R.drawable.capsule_shape_red_fill_round_corner))
        mlTv.setTextColor(resources.getColor(R.color.black))

        ozTv.setBackgroundDrawable(resources.getDrawable(R.drawable.capsule_shape_black_fill_round_corner_28))
        ozTv.setTextColor(resources.getColor(R.color.white))
        isMlSelect = true
    }
}