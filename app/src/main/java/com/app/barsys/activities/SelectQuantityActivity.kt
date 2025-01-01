package com.app.barsys.activities

import DecimalInputFilter
import android.app.AlertDialog
import android.content.DialogInterface
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.InputFilter
import android.text.TextWatcher
import android.util.Log
import android.view.KeyEvent
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import com.app.barsys.R
import com.app.barsys.application.BarsysApplication
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.database.AppDatabase
import com.app.barsys.models.LiquorAndMixerItemModel
import com.app.barsys.services.BluetoothService
import com.app.barsys.utils.Config
import com.app.barsys.utils.Constants
import com.app.barsys.utils.IntegerInputFilter
import com.app.barsys.utils.MoreOptionCustomDialog
import com.shawnlin.numberpicker.NumberPicker
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.round


class SelectQuantityActivity : BaseActivity() {
    private lateinit var backImg: ImageView
    private lateinit var removeQtyIv: ImageView
    private lateinit var moreIv: ImageView
    private lateinit var addQtyIv: ImageView
    private lateinit var mlTv: TextView
    private lateinit var ozTv: TextView
    private lateinit var itemNameTv: TextView
    private lateinit var addTv: TextView
    private lateinit var removeTv: TextView
    private lateinit var changeItemTv: TextView
    private lateinit var enterQtyEdt: EditText
    private lateinit var numberPicker: NumberPicker
    private lateinit var swipeLayout: LinearLayout
    private var isMlSelect = true
    private var isFromStation = false
    private var isSelectedPosition = 0
    private var isGarnishSelect = -1
    private lateinit var mainQtyBg: View
    private lateinit var mainFilterQtyBg: View
    private lateinit var llFor360: LinearLayout
    private var oldMlValue: String? = null
    private var oldOzValue: String? = null
    private var selectML: Boolean? = null

    private var pickerValue = arrayOf(
        "PIECE(S)", "PINCH(S)", "TEASPOONS(S)", "STRIP(S)", "DROP(S)", "DASH(S)", "SPLASH(ES)",
        "BARSPOON(S)"
    )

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
        numberPicker = findViewById(R.id.numberPicker)
        swipeLayout = findViewById(R.id.swipeLayout)
        mainQtyBg = findViewById(R.id.mainQtyBg)
        mainFilterQtyBg = findViewById(R.id.mainFilterQtyBg)
        removeTv = findViewById(R.id.removeTv)
        changeItemTv = findViewById(R.id.changeItemTv)
        llFor360 = findViewById(R.id.llFor360)
        enterQtyEdt.setOnKeyListener(View.OnKeyListener { view, keyCode, keyEvent ->
            if (keyCode == KeyEvent.KEYCODE_DEL) {
                oldOzValue = null
                oldMlValue = null
            }
            false
        })

        val item: LiquorAndMixerItemModel =
            intent.getSerializableExtra("item") as LiquorAndMixerItemModel

        isGarnishSelect = intent.getIntExtra("isGarnishSelect", -1)
        isFromStation = intent.getBooleanExtra("isFromStation", false)

        if (isFromStation) {
            llFor360.visibility = View.VISIBLE
            isSelectedPosition = intent.getIntExtra("isSelectedPosition", 0)
            val stationModel1 =
                AppDatabase.getDatabase(this)!!.stationDao()
                    .getAll(isSelectedPosition.toString())

            if (stationModel1 != null) {
                removeTv.visibility = View.VISIBLE
                changeItemTv.visibility = View.VISIBLE
            }
            if (item.qty != 0.0) {
                isMlSelect = Config.getPrefBooleanDefTrue(Constants.isMlSelect)
                if (!isMlSelect) {
                    val quantity = Constants.getOZToML(item.qty.toString())
                    enterQtyEdt.setText(quantity)
                } else {
                    val quantity = item.qty
                    /*if (quantity >= 100) {
                        quantity = round(quantity)
                    }*/
                    enterQtyEdt.setText(quantity.toInt().toString())
                }
            }
            mainQtyBg.setBackgroundDrawable(resources.getDrawable(R.drawable.barsys_360_main_bg))
            mainFilterQtyBg.visibility = View.VISIBLE
        } else {
            llFor360.visibility = View.GONE
            if (BarsysApplication.whichDeviceSelect == Constants.IS_BARSYS_360) {
                mainQtyBg.setBackgroundDrawable(resources.getDrawable(R.drawable.barsys_360_main_bg))
            } else {
                mainQtyBg.setBackgroundDrawable(resources.getDrawable(R.drawable.barsys_coaster_main_bg))
            }
        }

        if (isGarnishSelect != -1) {
            numberPicker.visibility = View.VISIBLE
            swipeLayout.visibility = View.GONE
            numberPicker.wrapSelectorWheel = true
            numberPicker.isScrollerEnabled = true
            numberPicker.displayedValues = pickerValue
            numberPicker.minValue = 1
            numberPicker.maxValue = pickerValue.size
        } else {
            numberPicker.visibility = View.GONE
            swipeLayout.visibility = View.VISIBLE
            isMlSelect = Config.getPrefBooleanDefTrue(Constants.isMlSelect)

            if (isMlSelect) {
                setMlUi()
            } else {
                setOzUi()
            }
        }

        itemNameTv.text = item.title

        backImg.setOnClickListener {
            finish()
        }
        changeItemTv.setOnClickListener {
            val intent = Intent()
            intent.putExtra("isSelectedPosition", isSelectedPosition)
            intent.putExtra("isFromChangeItem", true)
            setResult(RESULT_OK, intent)
            finish()
        }
        removeTv.setOnClickListener {
            val builder = AlertDialog.Builder(this, R.style.CustomAlertDialogStyle)
            builder.setTitle("Alert!")
            builder.setMessage("Are you sure you want to delete?")

            builder.setPositiveButton("Yes") { dialogInterface: DialogInterface, i: Int ->
                val intent = Intent()
                intent.putExtra("removeStation", true)
                if (isFromStation) {
                    intent.putExtra("isSelectedPosition", isSelectedPosition)
                    Log.e("checkItemPosition", "delete: " + isSelectedPosition)
                }
                setResult(RESULT_OK, intent)
                finish()
                dialogInterface.dismiss()
            }

            builder.setNegativeButton("No") { dialogInterface: DialogInterface, i: Int ->
                dialogInterface.dismiss()
            }

            builder.show()

        }
        addQtyIv.setOnClickListener {
            oldMlValue = null
            oldOzValue = null
            if (BluetoothService.mBindedService != null && BluetoothService.mBindedService!!.btConnect &&
                BarsysApplication.whichDeviceSelect == Constants.IS_BARSYS_360
            ) {
                var qty = 0.0
                if (isGarnishSelect != -1) {
                    if (enterQtyEdt.text.toString().trim().isNotEmpty()) {
                        qty = enterQtyEdt.text.toString().toDouble()
                    }
                    qty++
                } else {
                    if (enterQtyEdt.text.toString().trim().isNotEmpty()) {
                        qty = enterQtyEdt.text.toString().toDouble()
                    }
                    if (isFromStation) {
                        if (isMlSelect && qty < 750) {
                            /*qty += 5.0*/
                            qty += 50.0
                        } else if (!isMlSelect && qty < 25.36) {
                            qty += 1.0
                            /*qty += 0.25*/
                        }
                        if (isMlSelect && qty > 750) {
                            qty = 750.0
                        } else if (!isMlSelect && qty > 25.36) {
                            qty = 25.36
                        }
                    } else {
                        if (isMlSelect && qty < 750) {
                            qty += 5.0
                        } else if (!isMlSelect && qty < 25.36) {
                            /*qty += 0.5*/
                            qty += 0.25
                        }
                        if (isMlSelect && qty > 750) {
                            qty = 750.0
                        } else if (!isMlSelect && qty > 25.36) {
                            qty = 25.36
                        }
                    }
                }
                /* if (qty >= 100) {
                     enterQtyEdt.setText(qty.toInt().toString())
                 } else {
                     enterQtyEdt.setText(qty.toString())
                 }*/

                if (isMlSelect) {
                    /*enterQtyEdt.setText(String.format("%.2f", qty.toFloat()))*/
                    enterQtyEdt.setText(qty.toInt().toString())
                } else {
                    enterQtyEdt.setText(String.format("%.2f", qty.toFloat()))
                }

                enterQtyEdt.setSelection(enterQtyEdt.text!!.length)
            } else {
                var qty = 0.0
                if (isGarnishSelect != -1) {
                    if (enterQtyEdt.text.toString().trim().isNotEmpty()) {
                        qty = enterQtyEdt.text.toString().toDouble()
                    }
                    qty++
                } else {
                    if (enterQtyEdt.text.toString().trim().isNotEmpty()) {
                        qty = enterQtyEdt.text.toString().toDouble()
                    }
                    if (isFromStation) {
                        if (isMlSelect && qty < 1500) {
                            qty += 5.0
                        } else if (!isMlSelect && qty < 50.72) {
                            qty += 0.25
                        }
                        if (isMlSelect && qty > 1500) {
                            qty = 1500.0
                        } else if (!isMlSelect && qty > 50.72) {
                            qty = 50.72
                        }
                    } else {
                        if (isMlSelect && qty < 1500) {
                            qty += 5.0
                        } else if (!isMlSelect && qty < 50.72) {
                            /*qty += 0.5*/
                            qty += 0.25
                        }
                        if (isMlSelect && qty > 1500) {
                            qty = 1500.0
                        } else if (!isMlSelect && qty > 50.72) {
                            qty = 50.72
                        }
                    }
                }
                /* if (qty >= 100) {
                     enterQtyEdt.setText(qty.toInt().toString())
                 } else {
                     enterQtyEdt.setText(qty.toString())
                 }*/
                if (isMlSelect) {
                    /*enterQtyEdt.setText(String.format("%.2f", qty.toFloat()))*/
                    enterQtyEdt.setText(qty.toInt().toString())
                } else {
                    enterQtyEdt.setText(String.format("%.2f", qty.toFloat()))
                }
                enterQtyEdt.setSelection(enterQtyEdt.text!!.length)
            }
        }
        removeQtyIv.setOnClickListener {
            oldMlValue = null
            oldOzValue = null
            if (enterQtyEdt.text.toString().trim().isNotEmpty()) {
                var qty = enterQtyEdt.text.toString().toDouble()
                if (qty > 0) {
                    if (isGarnishSelect != -1) {
                        qty--
                    } else {
                        if (isFromStation) {
                            if (isMlSelect) {
                                /*if (qty >= 50.0) {
                                    qty -= 5.0
                                } else {
                                    qty = 0.0
                                }*/
                                if (qty >= 50.0) {
                                    qty -= 50.0
                                } else {
                                    qty = 0.0
                                }
                            } else {
                                if (qty >= 1.0) {
                                    qty -= 1.0
                                } else {
                                    qty = 0.0
                                }
                                /*if (qty >= 0.25) {
                                    qty -= 0.25
                                } else {
                                    qty = 0.0
                                }*/
                            }
                        } else {
                            if (isMlSelect) {
                                if (qty >= 5) {
                                    qty -= 5
                                } else {
                                    qty = 0.0
                                }
                            } else {
                                /*if (qty >= 0.5) {
                                    qty -= 0.5
                                } else {
                                    qty = 0.0
                                }*/
                                if (qty >= 0.25) {
                                    qty -= 0.25
                                } else {
                                    qty = 0.0
                                }
                            }
                        }
                    }
                    /*if (qty >= 100) {
                         enterQtyEdt.setText(qty.toInt().toString())
                     } else {
                         enterQtyEdt.setText(qty.toString())
                     }*/
                    if (qty > 0.0) {
                        if (isMlSelect) {
                            /*enterQtyEdt.setText(String.format("%.2f", qty.toFloat()))*/
                            enterQtyEdt.setText(qty.toInt().toString())
                        } else {
                            enterQtyEdt.setText(String.format("%.2f", qty.toFloat()))
                        }
                    } else {
                        enterQtyEdt.setText("")
                    }

                    enterQtyEdt.setSelection(enterQtyEdt.text!!.length)
                }
            }
        }

        addTv.setOnClickListener {
            if (BluetoothService.mBindedService != null && BluetoothService.mBindedService!!.btConnect &&
                BarsysApplication.whichDeviceSelect == Constants.IS_BARSYS_360
            ) {
                if (enterQtyEdt.text.toString().trim() == "") {
                    showToast(resources.getString(R.string.str_please_enter_quantity))
                    return@setOnClickListener
                }

                if (enterQtyEdt.text.toString().trim().contains("0")) {
                    if ((enterQtyEdt.text.toString().trim()).toDouble() == 0.0) {
                        showToast(resources.getString(R.string.str_please_enter_quantity))
                        return@setOnClickListener
                    }
                }

                if (enterQtyEdt.text.toString().trim() == ".") {
                    enterQtyEdt.setText(String.format(""))
                    showToast(resources.getString(R.string.str_please_enter_quantity))
                    return@setOnClickListener
                }

                if (enterQtyEdt.text.toString().trim() == ".") {
                    enterQtyEdt.setText(String.format(""))
                    showToast(resources.getString(R.string.str_please_enter_quantity))
                }

                if (isGarnishSelect == -1 && isMlSelect && (enterQtyEdt.text.toString()
                        .trim()).toDouble() > 750
                ) {
                    enterQtyEdt.setText("750")
                    showToast(resources.getString(R.string.str_please_enter_quantity_750_or_below))
                    return@setOnClickListener
                } else if (isGarnishSelect == -1 && !isMlSelect && (enterQtyEdt.text.toString()
                        .trim()).toDouble() > 25.36
                ) {
                    enterQtyEdt.setText("25.36")
                    showToast(resources.getString(R.string.str_please_enter_quantity_25_36_or_below))
                    return@setOnClickListener
                }

                var quantity = 0.0

                if (!isMlSelect) {
                    /*quantity = Constants.getMLFromRoundUp(
                        Constants.getMLFromOz(
                            (enterQtyEdt.text.toString().trim()).toDouble()
                        )
                    )*/
                    quantity = Constants.getMLFromOz(
                        (enterQtyEdt.text.toString().trim()).toDouble()
                    )
                } else {
                    quantity = (enterQtyEdt.text.toString().trim()).toDouble()
                }

                item.qty = quantity
                item.garnishQuantMetric = (numberPicker.value - 1).toString()

                val intent = Intent()
                intent.putExtra("item", item)
                if (isFromStation) {
                    intent.putExtra("isSelectedPosition", isSelectedPosition)
                    Log.e("checkItemPosition", ": $isSelectedPosition")
                }
                setResult(RESULT_OK, intent)
                finish()
            } else {
                if (enterQtyEdt.text.toString().trim() == "") {
                    showToast(resources.getString(R.string.str_please_enter_quantity))
                    return@setOnClickListener
                }

                if (enterQtyEdt.text.toString().trim().contains("0")) {
                    if ((enterQtyEdt.text.toString().trim()).toDouble() == 0.0) {
                        showToast(resources.getString(R.string.str_please_enter_quantity))
                        return@setOnClickListener
                    }
                }
                if (enterQtyEdt.text.toString().trim() == ".") {
                    enterQtyEdt.setText(String.format(""))
                    showToast(resources.getString(R.string.str_please_enter_quantity))
                    return@setOnClickListener
                }

                if (isGarnishSelect == -1 && isMlSelect && (enterQtyEdt.text.toString()
                        .trim()).toDouble() > 1500
                ) {
                    enterQtyEdt.setText("1500")
                    showToast(resources.getString(R.string.str_please_enter_quantity_1500_or_below))
                    return@setOnClickListener
                } else if (isGarnishSelect == -1 && !isMlSelect && (enterQtyEdt.text.toString()
                        .trim()).toDouble() > 50.72
                ) {
                    enterQtyEdt.setText("50.72")
                    showToast(resources.getString(R.string.str_please_enter_quantity_50_72_or_below))
                    return@setOnClickListener
                }

                var quantity = 0.0

                if (!isMlSelect) {
                    /*quantity = Constants.getMLFromRoundUp(
                        Constants.getMLFromOz(
                            (enterQtyEdt.text.toString().trim()).toDouble()
                        )
                    )*/
                    quantity = Constants.getMLFromOz(
                        (enterQtyEdt.text.toString().trim()).toDouble()
                    )
                    if (quantity in 1499.90..1499.99 ) {
                        quantity = 1500.00
                    }
                } else {
                    quantity = enterQtyEdt.text.toString().trim().toDouble()
                }

                item.qty = quantity
                item.garnishQuantMetric = (numberPicker.value - 1).toString()

                val intent = Intent()
                intent.putExtra("item", item)
                if (isFromStation) {
                    intent.putExtra("isSelectedPosition", isSelectedPosition)
                    Log.e("checkItemPosition", ": $isSelectedPosition")
                }
                setResult(RESULT_OK, intent)
                finish()
            }
        }

        mlTv.setOnClickListener {
            if (!isMlSelect) {
                if (enterQtyEdt.text.toString().trim().isNotEmpty()) {
                    if (BluetoothService.mBindedService != null
                        && BluetoothService.mBindedService!!.btConnect
                        && BarsysApplication.whichDeviceSelect == Constants.IS_BARSYS_360) {
                        if (enterQtyEdt.text.toString().toDouble() > 25.36) {
                            showToast(resources.getString(R.string.str_please_enter_quantity_25_36_or_below))
                        } else {
                            selectML = true
                            etFilters()
                            if (oldMlValue != null) {
                                enterQtyEdt.setText(oldMlValue!!.toDouble().toInt().toString())
                                enterQtyEdt.setSelection(enterQtyEdt.text!!.length)
                            } else {
                                oldOzValue = enterQtyEdt.text.toString().trim()
                                var quantity =
                                    Constants.getMLFromOz(
                                        (enterQtyEdt.text.toString().trim()).toDouble()
                                    )
//                                var roundUpValue = Constants.getMLFromRoundUp(quantity)
                                /*if (roundUpValue >= 100) {
                                    enterQtyEdt.setText(roundUpValue.toInt().toString())
                                } else {
                                    enterQtyEdt.setText(roundUpValue.toString())
                                }*/
//                                enterQtyEdt.setText(roundUpValue.toInt().toString())
                                if (quantity in 749.94..749.99) {
                                    quantity = "750".toDouble()
                                }
                                enterQtyEdt.setText(quantity.toInt().toString())
                                enterQtyEdt.setSelection(enterQtyEdt.text!!.length)
                            }
                            setMlUi()
                        }
                    } else {
                        if (enterQtyEdt.text.toString().toDouble() > 50.72) {
                            showToast(resources.getString(R.string.str_please_enter_quantity_50_72_or_below))
                        } else {
                            selectML = true
                            etFilters()
                            if (oldMlValue != null) {
                                enterQtyEdt.setText(oldMlValue!!.toDouble().toInt().toString())
                                enterQtyEdt.setSelection(enterQtyEdt.text!!.length)
                            } else {
                                oldOzValue = enterQtyEdt.text.toString().trim()
                                var quantity =
                                    Constants.getMLFromOz(
                                        (enterQtyEdt.text.toString().trim()).toDouble()
                                    )
        //                      var roundUpValue = Constants.getMLFromRoundUp(quantity)
                                /*if (roundUpValue >= 100) {
                                    enterQtyEdt.setText(roundUpValue.toInt().toString())
                                } else {
                                    enterQtyEdt.setText(roundUpValue.toString())
                                }*/
        //                      enterQtyEdt.setText(roundUpValue.toInt().toString())
                                if (quantity == 1499.97) {
                                    quantity = "1500".toDouble()
                                }
                                enterQtyEdt.setText(quantity.toInt().toString())
                                enterQtyEdt.setSelection(enterQtyEdt.text!!.length)
                            }
                            setMlUi()
                        }
                    }
                } else {
                    showToast(resources.getString(R.string.str_please_enter_quantity))
                }
            }
        }

        ozTv.setOnClickListener {
            if (isMlSelect) {
                if (enterQtyEdt.text.toString().trim().isNotEmpty()) {
                    if (BluetoothService.mBindedService != null
                        && BluetoothService.mBindedService!!.btConnect
                        && BarsysApplication.whichDeviceSelect == Constants.IS_BARSYS_360) {
                        if (enterQtyEdt.text.toString().toDouble() > 750) {
                            showToast(resources.getString(R.string.str_please_enter_quantity_750_or_below))
                        } else {
                            selectML = false
                            etFilters()
                            if (oldOzValue != null) {
                                enterQtyEdt.setText(oldOzValue.toString())
                                enterQtyEdt.setSelection(enterQtyEdt.text!!.length)
                            } else {
                                oldMlValue = enterQtyEdt.text.toString().trim()
                                val quantity =
                                    Constants.getOZToML(enterQtyEdt.text.toString().trim())
                                enterQtyEdt.setText(quantity)
                                enterQtyEdt.setSelection(enterQtyEdt.text!!.length)
                            }
                            setOzUi()
                        }
                    } else {
                        if (enterQtyEdt.text.toString().toDouble() > 1500) {
                            showToast(resources.getString(R.string.str_please_enter_quantity_1500_or_below))
                        } else {
                            selectML = false
                            etFilters()
                            if (oldOzValue != null) {
                                enterQtyEdt.setText(oldOzValue.toString())
                                enterQtyEdt.setSelection(enterQtyEdt.text!!.length)
                            } else {
                                oldMlValue = enterQtyEdt.text.toString().trim()
                                val quantity =
                                    Constants.getOZToML(enterQtyEdt.text.toString().trim())
                                enterQtyEdt.setText(quantity)
                                enterQtyEdt.setSelection(enterQtyEdt.text!!.length)
                            }
                            setOzUi()
                        }
                    }
                } else {
                    showToast(resources.getString(R.string.str_please_enter_quantity))
                }
            }
        }
        moreIv.setOnClickListener {
            val customDialog = MoreOptionCustomDialog(this, moreIv)
            customDialog.show()
        }
    }

    override fun onResume() {
        super.onResume()
        selectML = isMlSelect
        etFilters()
    }

    private fun etFilters() {
        if (selectML!!) {
            enterQtyEdt.filters = arrayOf<InputFilter>(IntegerInputFilter())
        } else {
            enterQtyEdt.filters = arrayOf<InputFilter>(DecimalInputFilter())
        }
    }

    private fun setOzUi() {
        ozTv.setBackgroundDrawable(resources.getDrawable(R.drawable.capsule_shape_red_fill_round_corner_8))
        ozTv.setTextColor(resources.getColor(R.color.black))

        mlTv.setBackgroundDrawable(resources.getDrawable(R.drawable.capsule_shape_black_fill_round_corner_12))
        mlTv.setTextColor(resources.getColor(R.color.white))
        isMlSelect = false
    }

    private fun setMlUi() {
        mlTv.setBackgroundDrawable(resources.getDrawable(R.drawable.capsule_shape_red_fill_round_corner_8))
        mlTv.setTextColor(resources.getColor(R.color.black))

        ozTv.setBackgroundDrawable(resources.getDrawable(R.drawable.capsule_shape_black_fill_round_corner_12))
        ozTv.setTextColor(resources.getColor(R.color.white))
        isMlSelect = true
    }
}