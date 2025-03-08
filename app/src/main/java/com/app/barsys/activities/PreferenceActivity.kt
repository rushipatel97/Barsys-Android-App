package com.app.barsys.activities

import android.content.DialogInterface
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.app.barsys.R
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.utils.Config
import com.app.barsys.utils.Constants
import com.app.barsys.utils.MoreOptionCustomDialog

class PreferenceActivity : BaseActivity() {

    private lateinit var backImg: ImageView
    private lateinit var moreIv: ImageView
    private lateinit var mlTv: TextView
    private lateinit var ozTv: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_preference)

        registerScreenName(javaClass.simpleName)

        backImg = findViewById(R.id.back_img)
        mlTv = findViewById(R.id.mlTv)
        ozTv = findViewById(R.id.ozTv)
        moreIv = findViewById(R.id.moreIv)

        val isMlSelect = Config.getPrefBooleanDefTrue(Constants.isMlSelect)

        if (isMlSelect) {
            setMlSelectionUI()
        } else {
            serOZSelectionUi()
        }

        backImg.setOnClickListener { finish() }

        mlTv.setOnClickListener {
            if (Config.getPrefBooleanDefTrue(Constants.isMlSelect)){
                return@setOnClickListener
            }

            val builder = AlertDialog.Builder(this, R.style.CustomAlertDialogStyle)
            builder.setMessage("Are you sure you want to change preferences from OZ to ML?")
                .setCancelable(false)
                .setPositiveButton("Yes") { dialog: DialogInterface, _: Int ->
                    dialog.cancel()

                    setMlSelectionUI()
                    Config.setPrefBoolean(Constants.isMlSelect, true)
                }
                .setNegativeButton("Not Now") { dialog: DialogInterface, _: Int -> dialog.cancel() }
            val alert = builder.create()
            alert.show()
        }

        ozTv.setOnClickListener {
            if (!Config.getPrefBooleanDefTrue(Constants.isMlSelect)){
                return@setOnClickListener
            }

            val builder = AlertDialog.Builder(this, R.style.CustomAlertDialogStyle)
            builder.setMessage("Are you sure you want to change preferences from ML to OZ?")
                .setCancelable(false)
                .setPositiveButton("Yes") { dialog: DialogInterface, _: Int ->
                    dialog.cancel()

                    serOZSelectionUi()
                    Config.setPrefBoolean(Constants.isMlSelect, false)
                }
                .setNegativeButton("Not Now") { dialog: DialogInterface, _: Int -> dialog.cancel() }
            val alert = builder.create()
            alert.show()
        }
        moreIv.setOnClickListener {
            val customDialog = MoreOptionCustomDialog(this, moreIv)
            customDialog.show()
        }
    }

    private fun serOZSelectionUi() {
        ozTv.setBackgroundDrawable(resources.getDrawable(R.drawable.capsule_shape_red_fill_round_corner_8))
        ozTv.setTextColor(resources.getColor(R.color.black))
        val layoutParams = mlTv.layoutParams
        layoutParams.width = convertIntoDP(32)
        mlTv.layoutParams = layoutParams

        val layoutParams2 = ozTv.layoutParams
        layoutParams2.width = convertIntoDP(40)
        ozTv.layoutParams = layoutParams2

        mlTv.setBackgroundColor(resources.getColor(R.color.transparant))
        mlTv.setTextColor(resources.getColor(R.color.white))

    }

    private fun setMlSelectionUI() {
        mlTv.setBackgroundDrawable(resources.getDrawable(R.drawable.capsule_shape_red_fill_round_corner_8))
        mlTv.setTextColor(resources.getColor(R.color.black))

        val layoutParams = mlTv.layoutParams
        layoutParams.width = convertIntoDP(40)
        mlTv.layoutParams = layoutParams

        val layoutParams2 = ozTv.layoutParams
        layoutParams2.width = convertIntoDP(32)
        ozTv.layoutParams = layoutParams2

        ozTv.setBackgroundColor(resources.getColor(R.color.transparant))
        ozTv.setTextColor(resources.getColor(R.color.white))
    }

    private fun convertIntoDP(desiredWidth: Int): Int {
        val density = resources.displayMetrics.density
        return (desiredWidth * density).toInt()
    }
}