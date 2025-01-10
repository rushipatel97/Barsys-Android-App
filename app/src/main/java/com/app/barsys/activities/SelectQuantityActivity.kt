package com.app.barsys.activities

import android.app.AlertDialog
import android.content.DialogInterface
import android.content.Intent
import android.os.Bundle
import android.text.InputFilter
import android.text.SpannableStringBuilder
import android.util.Log
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.res.ResourcesCompat
import com.app.barsys.R
import com.app.barsys.application.BarsysApplication
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.database.AppDatabase
import com.app.barsys.dialogs.ErrorDialog
import com.app.barsys.models.LiquorAndMixerItemModel
import com.app.barsys.services.BluetoothService
import com.app.barsys.utils.Config
import com.app.barsys.utils.Config.Companion.hideKeyboard
import com.app.barsys.utils.Constants
import com.app.barsys.utils.IntegerInputFilter
import com.app.barsys.utils.IntegerInputFilterTwoValues
import com.app.barsys.utils.MoreOptionCustomDialog
import com.shawnlin.numberpicker.NumberPicker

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
    private lateinit var etQuantitySelector: EditText
    private lateinit var etDottedSelector: EditText
    private lateinit var numberPicker: NumberPicker
    private lateinit var quantityPicker: NumberPicker
    private lateinit var dotPicker: NumberPicker
    private lateinit var swipeLayout: LinearLayout
    private lateinit var llPickers: LinearLayout
    private lateinit var tvMaxVolume: TextView
    private var isMlSelect = true
    private var isFromStation = false
    private var isSelectedPosition = 0
    private var isGarnishSelect = -1
    private lateinit var mainQtyBg: View
    private lateinit var mainFilterQtyBg: View
    private lateinit var llFor360: LinearLayout
    private lateinit var ivDot: ImageView
    private var oldMlValue: String? = null
    private var oldOzValue: String? = null
    private val nintyNineValues = Constants.generateTwoDigitValues(minValue = 0, maxValue = 99)
    private val seventyTwoValues = Constants.generateTwoDigitValues(minValue = 0, maxValue = 72)
    private val thirtySixValues = Constants.generateTwoDigitValues(minValue = 0, maxValue = 36)
    private var selectML: Boolean? = null
    private var mlClick: Int = 0
    private var ozClick: Int = 0
    private lateinit var errorDialog: ErrorDialog

    /*private val minValue = 0.0
    private val maxValue = 5.0
    private val step = 0.25*/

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
        etQuantitySelector = findViewById(R.id.etQuantitySelector)
        moreIv = findViewById(R.id.moreIv)
        numberPicker = findViewById(R.id.numberPicker)
        quantityPicker = findViewById(R.id.quantityPicker)
        dotPicker = findViewById(R.id.dotPicker)
        swipeLayout = findViewById(R.id.swipeLayout)
        mainQtyBg = findViewById(R.id.mainQtyBg)
        mainFilterQtyBg = findViewById(R.id.mainFilterQtyBg)
        removeTv = findViewById(R.id.removeTv)
        changeItemTv = findViewById(R.id.changeItemTv)
        llFor360 = findViewById(R.id.llFor360)
        etDottedSelector = findViewById(R.id.etDottedSelector)
        ivDot = findViewById(R.id.ivDot)
        llPickers = findViewById(R.id.llPickers)
        tvMaxVolume = findViewById(R.id.tvMaxVolume)
        /*enterQtyEdt.setOnKeyListener { view, keyCode, keyEvent ->
            if (keyCode == KeyEvent.KEYCODE_DEL) {
                oldOzValue = null
                oldMlValue = null
            }
            false
        }*/
        etQuantitySelector.setOnKeyListener { view, keyCode, keyEvent ->
            if (keyCode == KeyEvent.KEYCODE_DEL) {
                oldOzValue = null
                oldMlValue = null
            }
            false
        }
        etDottedSelector.setOnKeyListener { view, keyCode, keyEvent ->
            if (keyCode == KeyEvent.KEYCODE_DEL) {
                oldOzValue = null
                oldMlValue = null
            }
            false
        }
        errorDialog = ErrorDialog(this)
        isMlSelect = Config.getPrefBoolean(Constants.isMlSelect)
        if (BluetoothService.mBindedService != null &&
            BluetoothService.mBindedService!!.btConnect &&
            BarsysApplication.whichDeviceSelect == Constants.IS_BARSYS_360
        ) {
            if (isMlSelect) {
                tvMaxVolume.text = resources.getString(R.string.max_volume_750_ml)
            } else {
                tvMaxVolume.text = resources.getString(R.string.max_volume_25_26_oz)
            }
        } else {
            if (isMlSelect) {
                tvMaxVolume.text = resources.getString(R.string.max_volume_1500_ml)
            } else {
                tvMaxVolume.text = resources.getString(R.string.max_volume_50_72_oz)
            }
        }

        etQuantitySelector.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                oldMlValue = null
                oldOzValue = null
                mlSelectionDone()
                true
            } else {
                false
            }
        }

        etDottedSelector.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                oldMlValue = null
                oldOzValue = null
                ozSelectionDone()
                true
            } else {
                false
            }
        }

        val item: LiquorAndMixerItemModel =
            intent.getSerializableExtra("item") as LiquorAndMixerItemModel

        isGarnishSelect = intent.getIntExtra("isGarnishSelect", -1)
        isFromStation = intent.getBooleanExtra("isFromStation", false)
        if (isFromStation) {
            llFor360.visibility = View.VISIBLE
            llPickers.visibility = View.VISIBLE
            isSelectedPosition = intent.getIntExtra("isSelectedPosition", 0)
            val stationModel1 =
                AppDatabase.getDatabase(this)!!.stationDao()
                    .getAll(isSelectedPosition.toString())

            if (stationModel1 != null) {
                removeTv.visibility = View.VISIBLE
                changeItemTv.visibility = View.VISIBLE
            }
            /*if (item.qty != 0.0) {
                isMlSelect = Config.getPrefBooleanDefTrue(Constants.isMlSelect)
                if (!isMlSelect) {
                    val quantity = Constants.getOZToML(item.qty.toString())
                    enterQtyEdt.setText(quantity)
                } else {
                    val quantity = item.qty
                    *//*if (quantity >= 100) {
                        quantity = round(quantity)
                    }*//*
                    enterQtyEdt.setText(quantity.toInt().toString())
                }
            }*/
            if (item.qty != 0.0) {
                if (!isMlSelect) {
                    quantityPicker.minValue = 0
                    quantityPicker.maxValue = 25
                    dotPicker.minValue = 0
                    dotPicker.maxValue = 99
                    quantityPicker.value = 0
                    dotPicker.value = 0
                    if (quantityPicker.value == 25) {
                        dotPicker.displayedValues = thirtySixValues
                    } else {
                        dotPicker.displayedValues = nintyNineValues
                    }
                    quantityPicker.setOnValueChangedListener { picker, oldVal, newVal ->
                        if (newVal < 25) {
                            dotPicker.minValue = 0
                            dotPicker.maxValue = 99
                            dotPicker.displayedValues = nintyNineValues
                        } else {
                            dotPicker.minValue = 0
                            dotPicker.maxValue = 36
                            dotPicker.displayedValues = thirtySixValues
                            if (etDottedSelector.text.toString().toInt() > 36) {
                                dotPicker.value = 36
                                etDottedSelector.setText("36")
                            }
                        }
                        etQuantitySelector.setText(newVal.toString())
                    }
                    val quantity = Constants.getOZToML(item.qty.toString())
                    val parts = quantity.split('.')
                    etQuantitySelector.setText(parts[0])
                    etDottedSelector.setText(parts[1])
                    quantityPicker.value = parts[0].toInt()
                    dotPicker.value = parts[1].toInt()
                    dotPicker.setOnValueChangedListener { picker, oldVal, newVal ->
                        val selectedValue = picker.displayedValues[newVal]
                        etDottedSelector.setText(selectedValue)
                    }
                } else {
                    val quantity = item.qty
                    quantityPicker.minValue = 0
                    quantityPicker.maxValue = 750
                    quantityPicker.setOnValueChangedListener { picker, oldVal, newVal ->
                        etQuantitySelector.setText(newVal.toString())
                    }
                    etQuantitySelector.setText(quantity.toInt().toString())
                    quantityPicker.value = quantity.toInt()
                }
            } else {
                if (isMlSelect) {
                    quantityPicker.minValue = 0
                    quantityPicker.maxValue = 750
                    etQuantitySelector.setText(quantityPicker.minValue.toString())
                    quantityPicker.setOnValueChangedListener { picker, oldVal, newVal ->
                        etQuantitySelector.setText(newVal.toString())
                    }
                    quantityPicker.value = 0
                } else {
                    quantityPicker.minValue = 0
                    quantityPicker.maxValue = 25
                    dotPicker.minValue = 0
                    dotPicker.maxValue = 99
                    dotPicker.displayedValues = nintyNineValues
                    etQuantitySelector.setText(quantityPicker.minValue.toString())
                    etDottedSelector.setText(nintyNineValues[0])
                    quantityPicker.setOnValueChangedListener { picker, oldVal, newVal ->
                        if (newVal < 25) {
                            dotPicker.minValue = 0
                            dotPicker.maxValue = 99
                            dotPicker.displayedValues = nintyNineValues
                        } else {
                            dotPicker.minValue = 0
                            dotPicker.maxValue = 36
                            dotPicker.displayedValues = thirtySixValues
                            if (etDottedSelector.text.toString().toInt() > 36) {
                                dotPicker.value = 36
                                etDottedSelector.setText("36")
                            }
                        }
                        etQuantitySelector.setText(newVal.toString())
                    }
                    dotPicker.setOnValueChangedListener { _, _, newVal ->
                        val selectedValue = nintyNineValues[newVal]
                        etDottedSelector.setText(selectedValue)
                    }
                    quantityPicker.value = 0
                    dotPicker.value = 0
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
            if (isMlSelect) {
                quantityPicker.minValue = 0
                quantityPicker.maxValue = 1500
                quantityPicker.value = 0
                etQuantitySelector.setText(quantityPicker.minValue.toString())
                quantityPicker.setOnValueChangedListener { picker, oldVal, newVal ->
                    etQuantitySelector.setText(newVal.toString())
                }
            } else {
                quantityPicker.minValue = 0
                quantityPicker.maxValue = 50
                quantityPicker.value = 0
                etQuantitySelector.setText(quantityPicker.minValue.toString())
                quantityPicker.setOnValueChangedListener { picker, oldVal, newVal ->
                    if (newVal < 50) {
                        dotPicker.minValue = 0
                        dotPicker.maxValue = 99
                        dotPicker.displayedValues = nintyNineValues
                        if (etDottedSelector.text.toString().isNotEmpty()) {
                            dotPicker.value = etDottedSelector.text.toString().toInt()
                        } else {
                            dotPicker.value = 0
                        }
                    } else {
                        dotPicker.minValue = 0
                        dotPicker.maxValue = 72
                        dotPicker.displayedValues = seventyTwoValues
                        if (etDottedSelector.text.toString().isNotEmpty()) {
                            if (etDottedSelector.text.toString().toInt() > 72) {
                                dotPicker.value = 72
                                etDottedSelector.setText("72")
                            } else {
                                dotPicker.value = etDottedSelector.text.toString().toInt()
                            }
                        } else {
                            dotPicker.value = 0
                        }
                    }
                    etQuantitySelector.setText(newVal.toString())
                }
                dotPicker.minValue = 0
                dotPicker.maxValue = 99
                dotPicker.displayedValues = nintyNineValues
                etDottedSelector.setText(nintyNineValues[0])
                dotPicker.setOnValueChangedListener { _, _, newVal ->
                    val selectedValue = nintyNineValues[newVal]
                    etDottedSelector.setText(selectedValue)
                }
                quantityPicker.value = 0
                dotPicker.value = 0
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
        /*addQtyIv.setOnClickListener {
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
                            *//*qty += 5.0*//*
                            qty += 50.0
                        } else if (!isMlSelect && qty < 25.36) {
                            qty += 1.0
                            *//*qty += 0.25*//*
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
                            *//*qty += 0.5*//*
                            qty += 0.25
                        }
                        if (isMlSelect && qty > 750) {
                            qty = 750.0
                        } else if (!isMlSelect && qty > 25.36) {
                            qty = 25.36
                        }
                    }
                }
                *//* if (qty >= 100) {
                     enterQtyEdt.setText(qty.toInt().toString())
                 } else {
                     enterQtyEdt.setText(qty.toString())
                 }*//*
                if (isMlSelect) {
                    *//*enterQtyEdt.setText(String.format("%.2f", qty.toFloat()))*//*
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
//                            qty += 0.5
                            qty += 0.25
                        }
                        if (isMlSelect && qty > 1500) {
                            qty = 1500.0
                        } else if (!isMlSelect && qty > 50.72) {
                            qty = 50.72
                        }
                    }
                }
                *//* if (qty >= 100) {
                     enterQtyEdt.setText(qty.toInt().toString())
                 } else {
                     enterQtyEdt.setText(qty.toString())
                 }*//*
                if (isMlSelect) {
                    *//*enterQtyEdt.setText(String.format("%.2f", qty.toFloat()))*//*
                    *//*enterQtyEdt.setText(qty.toInt().toString())*//*
                    etQuantitySelector.setText(qty.toString())
                } else {
                    *//*enterQtyEdt.setText(String.format("%.2f", qty.toFloat()))*//*
                    etQuantitySelector.setText(String.format("%.2f", qty.toFloat()))
                }
                *//*enterQtyEdt.setSelection(enterQtyEdt.text!!.length)*//*
                etQuantitySelector.setSelection(etQuantitySelector.text!!.length)
            }
        }*/
        /*removeQtyIv.setOnClickListener {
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
                                *//*if (qty >= 50.0) {
                                    qty -= 5.0
                                } else {
                                    qty = 0.0
                                }*//*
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
                                *//*if (qty >= 0.25) {
                                    qty -= 0.25
                                } else {
                                    qty = 0.0
                                }*//*
                            }
                        } else {
                            if (isMlSelect) {
                                if (qty >= 5) {
                                    qty -= 5
                                } else {
                                    qty = 0.0
                                }
                            } else {
                                *//*if (qty >= 0.5) {
                                    qty -= 0.5
                                } else {
                                    qty = 0.0
                                }*//*
                                if (qty >= 0.25) {
                                    qty -= 0.25
                                } else {
                                    qty = 0.0
                                }
                            }
                        }
                    }
                    *//*if (qty >= 100) {
                         enterQtyEdt.setText(qty.toInt().toString())
                     } else {
                         enterQtyEdt.setText(qty.toString())
                     }*//*
                    if (qty > 0.0) {
                        if (isMlSelect) {
                            *//*enterQtyEdt.setText(String.format("%.2f", qty.toFloat()))*//*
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
        }*/

        /*addTv.setOnClickListener {
            if (BluetoothService.mBindedService != null && BluetoothService.mBindedService!!.btConnect &&
                BarsysApplication.whichDeviceSelect == Constants.IS_BARSYS_360
            ) {
                if (enterQtyEdt.text.toString().trim() == "") {
                    errorDialog.showerror(resources.getString(R.string.str_please_enter_quantity))
                    return@setOnClickListener
                }

                if (enterQtyEdt.text.toString().trim().contains("0")) {
                    if ((enterQtyEdt.text.toString().trim()).toDouble() == 0.0) {
                        errorDialog.showerror(resources.getString(R.string.str_please_enter_quantity))
                        return@setOnClickListener
                    }
                }

                if (enterQtyEdt.text.toString().trim() == ".") {
                    enterQtyEdt.setText(String.format(""))
                    errorDialog.showerror(resources.getString(R.string.str_please_enter_quantity))
                    return@setOnClickListener
                }

                if (enterQtyEdt.text.toString().trim() == ".") {
                    enterQtyEdt.setText(String.format(""))
                    errorDialog.showerror(resources.getString(R.string.str_please_enter_quantity))
                }

                if (isGarnishSelect == -1 && isMlSelect && (enterQtyEdt.text.toString()
                        .trim()).toDouble() > 750
                ) {
                    enterQtyEdt.setText("750")
                    errorDialog.showerror(resources.getString(R.string.str_please_enter_quantity_750_or_below))
                    return@setOnClickListener
                } else if (isGarnishSelect == -1 && !isMlSelect && (enterQtyEdt.text.toString()
                        .trim()).toDouble() > 25.36
                ) {
                    enterQtyEdt.setText("25.36")
                    errorDialog.showerror(resources.getString(R.string.str_please_enter_quantity_25_36_or_below))
                    return@setOnClickListener
                }

                var quantity = 0.0

                if (!isMlSelect) {
                    *//*quantity = Constants.getMLFromRoundUp(
                        Constants.getMLFromOz(
                            (enterQtyEdt.text.toString().trim()).toDouble()
                        )
                    )*//*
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
                    errorDialog.showerror(resources.getString(R.string.str_please_enter_quantity))
                    return@setOnClickListener
                }

                if (enterQtyEdt.text.toString().trim().contains("0")) {
                    if ((enterQtyEdt.text.toString().trim()).toDouble() == 0.0) {
                        errorDialog.showerror(resources.getString(R.string.str_please_enter_quantity))
                        return@setOnClickListener
                    }
                }

                if (enterQtyEdt.text.toString().trim() == ".") {
                    enterQtyEdt.setText(String.format(""))
                    errorDialog.showerror(resources.getString(R.string.str_please_enter_quantity))
                    return@setOnClickListener
                }

                if (isGarnishSelect == -1 && isMlSelect && (enterQtyEdt.text.toString()
                        .trim()).toDouble() > 1500
                ) {
                    enterQtyEdt.setText("1500")
                    errorDialog.showerror(resources.getString(R.string.str_please_enter_quantity_1500_or_below))
                    return@setOnClickListener
                } else if (isGarnishSelect == -1 && !isMlSelect && (enterQtyEdt.text.toString()
                        .trim()).toDouble() > 50.72
                ) {
                    enterQtyEdt.setText("50.72")
                    errorDialog.showerror(resources.getString(R.string.str_please_enter_quantity_50_72_or_below))
                    return@setOnClickListener
                }

                var quantity = 0.0

                if (!isMlSelect) {
                    *//*quantity = Constants.getMLFromRoundUp(
                        Constants.getMLFromOz(
                            (enterQtyEdt.text.toString().trim()).toDouble()
                        )
                    )*//*
                    quantity = Constants.getMLFromOz(
                        (enterQtyEdt.text.toString().trim()).toDouble()
                    )
                    if (quantity in 1499.90..1499.99) {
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
        }*/

        addTv.setOnClickListener {
            if (mlSelectionDone() && ozSelectionDone()) {
                if (BluetoothService.mBindedService != null && BluetoothService.mBindedService!!.btConnect &&
                    BarsysApplication.whichDeviceSelect == Constants.IS_BARSYS_360
                ) {
                    /*if (etQuantitySelector.text.toString().trim() == "") {
                        errorDialog.showerror(resources.getString(R.string.str_please_enter_quantity))
                        return@setOnClickListener
                    }

                    if (etDottedSelector.text.toString().trim() == "") {
                        errorDialog.showerror(resources.getString(R.string.str_please_enter_quantity))
                        return@setOnClickListener
                    }

                    if (isMlSelect) {
                        if (etQuantitySelector.text.toString().trim() == "0") {
                            errorDialog.showerror(resources.getString(R.string.str_please_enter_quantity))
                            return@setOnClickListener
                        }

                        if (isGarnishSelect == -1 && isMlSelect && (etQuantitySelector.text.toString()
                                .trim()).toDouble() > 750
                        ) {
                            etQuantitySelector.setText("750")
                            errorDialog.showerror(resources.getString(R.string.str_please_enter_quantity_750_or_below))
                            return@setOnClickListener
                        }
                    } else {
                        if (etQuantitySelector.text.toString().trim() == "0" &&
                            etDottedSelector.text.toString().trim() == "00"
                        ) {
                            errorDialog.showerror(resources.getString(R.string.str_please_enter_quantity))
                            return@setOnClickListener
                        }

                        if (isGarnishSelect == -1 && !isMlSelect && (etQuantitySelector.text.toString()
                                .trim()).toDouble() > 25
                        ) {
                            etQuantitySelector.setText("25")
                            errorDialog.showerror(resources.getString(R.string.str_please_enter_quantity_25_36_or_below))
                            return@setOnClickListener
                        }

                        if (isGarnishSelect == -1 && !isMlSelect && (etDottedSelector.text.toString()
                                .trim()).toDouble() > 36
                        ) {
                            etDottedSelector.setText("36")
                            errorDialog.showerror(resources.getString(R.string.str_please_enter_quantity_25_36_or_below))
                            return@setOnClickListener
                        }
                    }*/

                    if (selectML!!) {
                        if (etQuantitySelector.text.toString().trim().toInt() == 0 ||
                            etQuantitySelector.text.toString().trim().isEmpty()
                        ) {
                            errorDialog.showerror(resources.getString(R.string.str_please_enter_quantity))
                            return@setOnClickListener
                        }
                    } else {
                        if (etQuantitySelector.text.toString().trim().isEmpty() ||
                            etDottedSelector.text.toString().trim().isEmpty()
                        ) {
                            errorDialog.showerror(resources.getString(R.string.str_please_enter_quantity))
                            return@setOnClickListener
                        }

                        if (etQuantitySelector.text.toString().trim().toInt() == 0) {
                            errorDialog.showerror(resources.getString(R.string.str_please_enter_quantity))
                            return@setOnClickListener
                        }
                    }

                    var quantity = 0.0

                    if (!isMlSelect) {
                        /*quantity = Constants.getMLFromRoundUp(
                            Constants.getMLFromOz(
                                (enterQtyEdt.text.toString().trim()).toDouble()
                            )
                        )*/
                        val mainValue = etQuantitySelector.text.toString()
                        val decimalValue = etDottedSelector.text.toString()
                        val finalValue = "$mainValue.$decimalValue"
                        Log.d("TAG", "onCreate: $finalValue")
                        quantity = Constants.getMLFromOz(finalValue.toDouble())
                        if (quantity in 1499.90..1499.99) {
                            quantity = 1500.00
                        }
                    } else {
                        quantity = etQuantitySelector.text.toString().trim().toDouble()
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
                    /*if (etQuantitySelector.text.toString().trim() == "") {
                        errorDialog.showerror(resources.getString(R.string.str_please_enter_quantity))
                        return@setOnClickListener
                    }

                    if (etDottedSelector.text.toString().trim() == "") {
                        errorDialog.showerror(resources.getString(R.string.str_please_enter_quantity))
                        return@setOnClickListener
                    }

                    if (isMlSelect) {
                        if (etQuantitySelector.text.toString().trim() == "0") {
                            errorDialog.showerror(resources.getString(R.string.str_please_enter_quantity))
                            return@setOnClickListener
                        }

                        if (isGarnishSelect == -1 && (etQuantitySelector.text.toString()
                                .trim()).toDouble() > 1500
                        ) {
                            etQuantitySelector.setText("1500")
                            errorDialog.showerror(resources.getString(R.string.str_please_enter_quantity_1500_or_below))
                            return@setOnClickListener
                        }
                    } else {
                        if (etQuantitySelector.text.toString().trim() == "0" &&
                            etDottedSelector.text.toString().trim() == "00"
                        ) {
                            errorDialog.showerror(resources.getString(R.string.str_please_enter_quantity))
                            return@setOnClickListener
                        }

                        if (isGarnishSelect == -1 && (etQuantitySelector.text.toString()
                                .trim()).toDouble() > 50
                        ) {
                            etQuantitySelector.setText("50")
                            errorDialog.showerror(resources.getString(R.string.str_please_enter_quantity_1500_or_below))
                            return@setOnClickListener
                        }

                        if (isGarnishSelect == -1 &&
                            (etDottedSelector.text.toString().trim()).toDouble() > 72 &&
                            etQuantitySelector.text.toString().trim() == "50"
                        ) {
                            etDottedSelector.setText("72")
                            errorDialog.showerror(resources.getString(R.string.str_please_enter_quantity_50_72_or_below))
                            return@setOnClickListener
                        }
                    }*/

                    if (selectML!!) {
                        if (etQuantitySelector.text.toString().trim().toInt() == 0 ||
                            etQuantitySelector.text.toString().trim().isEmpty()
                        ) {
                            errorDialog.showerror(resources.getString(R.string.str_please_enter_quantity))
                            return@setOnClickListener
                        }
                    } else {
                        if (etQuantitySelector.text.toString().trim().isEmpty() ||
                            etDottedSelector.text.toString().trim().isEmpty()
                        ) {
                            errorDialog.showerror(resources.getString(R.string.str_please_enter_quantity))
                            return@setOnClickListener
                        }

                        if (etQuantitySelector.text.toString().trim().toInt() == 0 &&
                            etDottedSelector.text.toString().trim().toInt() == 0) {
                            errorDialog.showerror(resources.getString(R.string.str_please_enter_quantity))
                            return@setOnClickListener
                        }
                    }

                    var quantity = 0.0

                    if (!isMlSelect) {
                        /*quantity = Constants.getMLFromRoundUp(
                            Constants.getMLFromOz(
                                (enterQtyEdt.text.toString().trim()).toDouble()
                            )
                        )*/
                        val mainValue = etQuantitySelector.text.toString()
                        val decimalValue = etDottedSelector.text.toString()
                        val finalValue = "$mainValue.$decimalValue"
                        quantity = Constants.getMLFromOz(finalValue.toDouble())
                        if (quantity in 1499.90..1499.99) {
                            quantity = 1500.00
                        }
                    } else {
                        quantity = etQuantitySelector.text.toString().trim().toDouble()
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
        }

        //New Functionality
        mlTv.setOnClickListener {
            if (mlSelectionDone()) {
                ozClick = 0
                if (mlClick == 0) {
                    if (etDottedSelector.text.isEmpty()) {
                        dotPicker.value = 0
                        etDottedSelector.setText("00")
                    }
                    if (etQuantitySelector.text.isEmpty()) {
                        quantityPicker.value = 0
                        etQuantitySelector.setText("00")
                    }
                    selectML = true
                    etFilters()
                    if (BluetoothService.mBindedService != null
                        && BluetoothService.mBindedService!!.btConnect
                        && BarsysApplication.whichDeviceSelect == Constants.IS_BARSYS_360
                    ) {
                        if (etQuantitySelector.text.toString().toInt() > 750) {
                            quantityPicker.value = 750
                            etQuantitySelector.setText("750")
                            return@setOnClickListener
                        }
                        tvMaxVolume.text = resources.getString(R.string.max_volume_750_ml)
                        quantityPicker.minValue = 0
                        quantityPicker.maxValue = 750
                        quantityPicker.setOnValueChangedListener { picker, oldVal, newVal ->
                            if (etQuantitySelector.text.toString().isNotEmpty() &&
                                newVal != etQuantitySelector.text.toString().toInt()
                            ) {
                                oldMlValue = newVal.toString()
                                oldOzValue = null
                            }
                            etQuantitySelector.setText(newVal.toString())
                        }
                        if (oldOzValue == null) {
                            val mainValue = etQuantitySelector.text.toString()
                            val decimalValue = etDottedSelector.text.toString()
                            val finalValue = "$mainValue.$decimalValue"
                            oldOzValue = finalValue
                            if (oldMlValue == null) {
                                var mlQty = Constants.getMLFromOz(finalValue.toDouble())
                                if (mlQty in 749.95..749.99) {
                                    mlQty = 750.00
                                }
                                oldMlValue = mlQty.toString()
                                quantityPicker.value = mlQty.toInt()
                                etQuantitySelector.text = SpannableStringBuilder("${mlQty.toInt()}")
                            } else {
                                quantityPicker.value = oldMlValue!!.toInt()
                                etQuantitySelector.text = SpannableStringBuilder(oldMlValue!!)
                            }
                        } else {
                            if (oldMlValue == null) {
                                var mlQty = Constants.getMLFromOz(oldOzValue!!.toDouble())
                                if (mlQty in 749.95..749.99) {
                                    mlQty = 750.00
                                }
                                oldMlValue = mlQty.toString()
                                quantityPicker.value = mlQty.toInt()
                                etQuantitySelector.text = SpannableStringBuilder("${mlQty.toInt()}")
                            } else {
                                quantityPicker.value = oldMlValue!!.toInt()
                                etQuantitySelector.text = SpannableStringBuilder(oldMlValue!!)
                            }
                        }
                    } else {
                        if (etQuantitySelector.text.toString().toInt() > 1500) {
                            quantityPicker.value = 1500
                            etQuantitySelector.setText("1500")
                            return@setOnClickListener
                        }
                        tvMaxVolume.text = resources.getString(R.string.max_volume_1500_ml)
                        quantityPicker.minValue = 0
                        quantityPicker.maxValue = 1500
                        quantityPicker.setOnValueChangedListener { picker, oldVal, newVal ->
                            if (etQuantitySelector.text.toString().isNotEmpty() &&
                                newVal != etQuantitySelector.text.toString().toInt()
                            ) {
                                oldMlValue = newVal.toString()
                                oldOzValue = null
                            }
                            etQuantitySelector.setText(newVal.toString())
                        }
                        Log.d("TAG", "$oldOzValue, $oldMlValue")
                        if (oldOzValue == null) {
                            val mainValue = etQuantitySelector.text.toString()
                            var decimalValue = ""
                            for (i in 1..9) {
                                if (etDottedSelector.text.toString().toInt() == i) {
                                    decimalValue = i.toString()+"0"
                                    break
                                }
                            }
                            val finalValue = "$mainValue.$decimalValue"
                            oldOzValue = finalValue
                            if (oldMlValue == null) {
                                var mlQty = Constants.getMLFromOz(finalValue.toDouble())
                                if (mlQty in 1499.95..1499.99) {
                                    mlQty = 1500.00
                                }
                                oldMlValue = mlQty.toString()
                                quantityPicker.value = mlQty.toInt()
                                etQuantitySelector.text = SpannableStringBuilder("${mlQty.toInt()}")
                            } else {
                                quantityPicker.value = oldMlValue!!.toInt()
                                etQuantitySelector.text = SpannableStringBuilder(oldMlValue!!)
                            }
                        } else {
                            if (oldMlValue == null) {
                                var mlQty = Constants.getMLFromOz(oldOzValue!!.toDouble())
                                if (mlQty in 1499.95..1499.99) {
                                    mlQty = 1500.00
                                }
                                oldMlValue = mlQty.toString()
                                quantityPicker.value = mlQty.toInt()
                                etQuantitySelector.text = SpannableStringBuilder("${mlQty.toInt()}")
                            } else {
                                quantityPicker.value = oldMlValue!!.toInt()
                                etQuantitySelector.text = SpannableStringBuilder(oldMlValue!!)
                            }
                        }
                    }
                    setMlUi()
                    mlClick++
                }
            }
        }

        ozTv.setOnClickListener {
            if (ozSelectionDone()) {
                mlClick = 0
                if (ozClick == 0) {
                    if (etQuantitySelector.text.isEmpty()) {
                        quantityPicker.value = 0
                        etQuantitySelector.setText("0")
                    } else {
                        oldMlValue = etQuantitySelector.text.toString()
                    }
                    selectML = false
                    etFilters()
                    if (BluetoothService.mBindedService != null
                        && BluetoothService.mBindedService!!.btConnect
                        && BarsysApplication.whichDeviceSelect == Constants.IS_BARSYS_360
                    ) {
                        tvMaxVolume.text = resources.getString(R.string.max_volume_25_26_oz)
                        quantityPicker.minValue = 0
                        quantityPicker.maxValue = 25
                        if (quantityPicker.value == 25) {
                            dotPicker.minValue = 0
                            dotPicker.maxValue = 36
                            dotPicker.displayedValues = thirtySixValues
                            dotPicker.value = 0
                        } else {
                            dotPicker.minValue = 0
                            dotPicker.maxValue = 99
                            dotPicker.displayedValues = nintyNineValues
                            dotPicker.value = 0
                        }
                        quantityPicker.setOnValueChangedListener { picker, oldVal, newVal ->
                            if (etQuantitySelector.text.toString().isNotEmpty() &&
                                newVal != etQuantitySelector.text.toString().toInt()
                            ) {
                                oldMlValue = null
                                oldOzValue = null
                            }
                            if (newVal < 25) {
                                dotPicker.minValue = 0
                                dotPicker.maxValue = 99
                                dotPicker.displayedValues = nintyNineValues
                                dotPicker.value = etDottedSelector.text.toString().toInt()
                            } else {
                                dotPicker.minValue = 0
                                dotPicker.maxValue = 36
                                dotPicker.displayedValues = seventyTwoValues
                                if (etDottedSelector.text.toString().toInt() > 36) {
                                    dotPicker.value = 36
                                    etDottedSelector.setText("36")
                                } else {
                                    dotPicker.value = etDottedSelector.text.toString().toInt()
                                }
                            }
                            etQuantitySelector.setText(newVal.toString())
                        }
                        val ozQty: String
                        if (oldOzValue == null) {
                            ozQty = if (oldMlValue == null) {
                                Constants.getOZToML(etQuantitySelector.text.toString())
                            } else {
                                Constants.getOZToML(oldMlValue)
                            }
                            oldOzValue = ozTv.toString()
                            val parts = ozQty.split('.')
                            if (parts[1].isEmpty()) {
                                dotPicker.value = 0
                                quantityPicker.value = 0
                                etQuantitySelector.setText("0")
                                etDottedSelector.setText("00")
                            } else {
                                etQuantitySelector.setText(parts[0].toInt().toString())
                                quantityPicker.value = parts[0].toInt()
                                etDottedSelector.setText(parts[1])
                                if (parts[1] == "01") {
                                    dotPicker.value = 1
                                } else if (parts[1] == "02") {
                                    dotPicker.value = 2
                                } else if (parts[1] == "03") {
                                    dotPicker.value = 3
                                } else if (parts[1] == "04") {
                                    dotPicker.value = 4
                                } else if (parts[1] == "05") {
                                    dotPicker.value = 5
                                } else if (parts[1] == "06") {
                                    dotPicker.value = 6
                                } else if (parts[1] == "07") {
                                    dotPicker.value = 7
                                } else if (parts[1] == "08") {
                                    dotPicker.value = 8
                                } else if (parts[1] == "09") {
                                    dotPicker.value = 9
                                } else {
                                    dotPicker.value = parts[1].toInt()
                                }
                            }
                        } else {
                            val parts = oldOzValue!!.split('.')
                            if (parts[1].isEmpty()) {
                                dotPicker.value = 0
                                quantityPicker.value = 0
                                etQuantitySelector.setText("0")
                                etDottedSelector.setText("00")
                            } else {
                                etQuantitySelector.setText(parts[0].toInt().toString())
                                quantityPicker.value = parts[0].toInt()
                                etDottedSelector.setText(parts[1])
                                if (parts[1] == "01") {
                                    dotPicker.value = 1
                                } else if (parts[1] == "02") {
                                    dotPicker.value = 2
                                } else if (parts[1] == "03") {
                                    dotPicker.value = 3
                                } else if (parts[1] == "04") {
                                    dotPicker.value = 4
                                } else if (parts[1] == "05") {
                                    dotPicker.value = 5
                                } else if (parts[1] == "06") {
                                    dotPicker.value = 6
                                } else if (parts[1] == "07") {
                                    dotPicker.value = 7
                                } else if (parts[1] == "08") {
                                    dotPicker.value = 8
                                } else if (parts[1] == "09") {
                                    dotPicker.value = 9
                                } else {
                                    dotPicker.value = parts[1].toInt()
                                }
                            }
                        }
                        dotPicker.setOnValueChangedListener { picker, oldVal, newVal ->
                            if (etDottedSelector.text.toString().isNotEmpty() &&
                                newVal != etDottedSelector.text.toString().toInt()
                            ) {
                                oldMlValue = null
                                oldOzValue = null
                            }
                            etDottedSelector.setText(String.format("%02d", newVal))
                        }
                    } else {
                        tvMaxVolume.text = resources.getString(R.string.max_volume_50_72_oz)
                        quantityPicker.minValue = 0
                        quantityPicker.maxValue = 50
                        if (quantityPicker.value == 50) {
                            dotPicker.minValue = 0
                            dotPicker.maxValue = 72
                            dotPicker.displayedValues = seventyTwoValues
                            dotPicker.value = 0
                        } else {
                            dotPicker.minValue = 0
                            dotPicker.maxValue = 99
                            dotPicker.displayedValues = nintyNineValues
                            dotPicker.value = 0
                        }
                        quantityPicker.setOnValueChangedListener { picker, oldVal, newVal ->
                            if (etQuantitySelector.text.toString().isNotEmpty() &&
                                newVal != etQuantitySelector.text.toString().toInt()
                            ) {
                                oldMlValue = null
                                oldOzValue = null
                            }
                            if (newVal < 50) {
                                dotPicker.minValue = 0
                                dotPicker.maxValue = 99
                                dotPicker.displayedValues = nintyNineValues
                                if (etDottedSelector.text.isNullOrEmpty()) {
                                    dotPicker.value = 0
                                    etDottedSelector.setText("0")
                                } else {
                                    dotPicker.value = etDottedSelector.text.toString().toInt()
                                }
                            } else {
                                dotPicker.minValue = 0
                                dotPicker.maxValue = 72
                                dotPicker.displayedValues = seventyTwoValues
                                if (etDottedSelector.text.toString().isNotEmpty() &&
                                    etDottedSelector.text.toString().toInt() > 72
                                ) {
                                    dotPicker.value = 72
                                    etDottedSelector.setText("72")
                                } else {
                                    dotPicker.value = etDottedSelector.text.toString().toInt()
                                }
                            }
                            etQuantitySelector.setText(newVal.toString())
                        }
                        val ozQty: String
                        Log.d("TAG", "$oldOzValue, $oldMlValue")
                        if (oldOzValue == null) {
                            ozQty = if (oldMlValue == null) {
                                Constants.getOZToML(etQuantitySelector.text.toString())
                            } else {
                                Constants.getOZToML(oldMlValue)
                            }
                            oldOzValue = ozQty
                            val parts = ozQty.split('.')
                            if (parts[1].isEmpty()) {
                                dotPicker.value = 0
                                quantityPicker.value = 0
                                etQuantitySelector.setText("0")
                                etDottedSelector.setText("00")
                            } else {
                                etQuantitySelector.setText(parts[0].toInt().toString())
                                quantityPicker.value = parts[0].toInt()
                                etDottedSelector.setText(parts[1])
                                if (parts[1] == "01") {
                                    dotPicker.value = 1
                                } else if (parts[1] == "02") {
                                    dotPicker.value = 2
                                } else if (parts[1] == "03") {
                                    dotPicker.value = 3
                                } else if (parts[1] == "04") {
                                    dotPicker.value = 4
                                } else if (parts[1] == "05") {
                                    dotPicker.value = 5
                                } else if (parts[1] == "06") {
                                    dotPicker.value = 6
                                } else if (parts[1] == "07") {
                                    dotPicker.value = 7
                                } else if (parts[1] == "08") {
                                    dotPicker.value = 8
                                } else if (parts[1] == "09") {
                                    dotPicker.value = 9
                                } else {
                                    dotPicker.value = parts[1].toInt()
                                }
                            }
                        } else {
                            val parts = oldOzValue!!.split('.')
                            if (parts[1].isEmpty()) {
                                dotPicker.value = 0
                                quantityPicker.value = 0
                                etQuantitySelector.setText("0")
                                etDottedSelector.setText("00")
                            } else {
                                etQuantitySelector.setText(parts[0].toInt().toString())
                                quantityPicker.value = parts[0].toInt()
                                etDottedSelector.setText(parts[1])
                                if (parts[1] == "01") {
                                    dotPicker.value = 1
                                } else if (parts[1] == "02") {
                                    dotPicker.value = 2
                                } else if (parts[1] == "03") {
                                    dotPicker.value = 3
                                } else if (parts[1] == "04") {
                                    dotPicker.value = 4
                                } else if (parts[1] == "05") {
                                    dotPicker.value = 5
                                } else if (parts[1] == "06") {
                                    dotPicker.value = 6
                                } else if (parts[1] == "07") {
                                    dotPicker.value = 7
                                } else if (parts[1] == "08") {
                                    dotPicker.value = 8
                                } else if (parts[1] == "09") {
                                    dotPicker.value = 9
                                } else {
                                    dotPicker.value = parts[1].toInt()
                                }
                            }
                        }
                        dotPicker.setOnValueChangedListener { picker, oldVal, newVal ->
                            if (etDottedSelector.text.toString().isNotEmpty() &&
                                newVal != etDottedSelector.text.toString().toInt()
                            ) {
                                oldMlValue = null
                                oldOzValue = null
                            }
                            etDottedSelector.setText(String.format("%02d", newVal))
                        }
                    }
                    setOzUi()
                    ozClick++
                }
            }
        }


        // OLD Functionality
        /*mlTv.setOnClickListener {
            if (!isMlSelect) {
                if (enterQtyEdt.text.toString().trim().isNotEmpty()) {
                    if (BluetoothService.mBindedService != null
                        && BluetoothService.mBindedService!!.btConnect
                        && BarsysApplication.whichDeviceSelect == Constants.IS_BARSYS_360
                    ) {
                        if (enterQtyEdt.text.toString().toDouble() > 25.36) {
                            errorDialog.showerror(resources.getString(R.string.str_please_enter_quantity_25_36_or_below))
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
                                *//*if (roundUpValue >= 100) {
                                    enterQtyEdt.setText(roundUpValue.toInt().toString())
                                } else {
                                    enterQtyEdt.setText(roundUpValue.toString())
                                }*//*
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
                            errorDialog.showerror(resources.getString(R.string.str_please_enter_quantity_50_72_or_below))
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
                                *//*if (roundUpValue >= 100) {
                                    enterQtyEdt.setText(roundUpValue.toInt().toString())
                                } else {
                                    enterQtyEdt.setText(roundUpValue.toString())
                                }*//*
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
                    errorDialog.showerror(resources.getString(R.string.str_please_enter_quantity))
                }
            }
        }*/

        /*ozTv.setOnClickListener {
            if (isMlSelect) {
                if (enterQtyEdt.text.toString().trim().isNotEmpty()) {
                    if (BluetoothService.mBindedService != null
                        && BluetoothService.mBindedService!!.btConnect
                        && BarsysApplication.whichDeviceSelect == Constants.IS_BARSYS_360
                    ) {
                        if (enterQtyEdt.text.toString().toDouble() > 750) {
                            errorDialog.showerror(resources.getString(R.string.str_please_enter_quantity_750_or_below))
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
                            errorDialog.showerror(resources.getString(R.string.str_please_enter_quantity_1500_or_below))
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
                    errorDialog.showerror(resources.getString(R.string.str_please_enter_quantity))
                }
            }
        }*/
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
        /*if (selectML!!) {
            enterQtyEdt.filters = arrayOf<InputFilter>(IntegerInputFilter())
        } else {
            enterQtyEdt.filters = arrayOf<InputFilter>(DecimalInputFilter())
        }*/

        if (selectML!!) {
            etQuantitySelector.filters = arrayOf<InputFilter>(IntegerInputFilter())
        } else {
            etQuantitySelector.filters = arrayOf<InputFilter>(IntegerInputFilterTwoValues())
            etDottedSelector.filters = arrayOf<InputFilter>(IntegerInputFilterTwoValues())
        }
    }

    private fun setOzUi() {
        ozTv.setBackgroundDrawable(resources.getDrawable(R.drawable.capsule_shape_red_fill_round_corner_8))
        ozTv.setTextColor(resources.getColor(R.color.black))
        mlTv.setBackgroundDrawable(resources.getDrawable(R.drawable.capsule_shape_black_fill_round_corner_12))
        mlTv.setTextColor(resources.getColor(R.color.white))
        isMlSelect = false
        etDottedSelector.visibility = View.VISIBLE
        dotPicker.visibility = View.VISIBLE
        ivDot.visibility = View.VISIBLE
        etQuantitySelector.background =
            ResourcesCompat.getDrawable(resources, R.drawable.bg_et_selection_quantity_left, null)
        etQuantitySelector.gravity = Gravity.END
        etQuantitySelector.setPadding(0, 4, 90, 4)
        etDottedSelector.setPadding(80, 4, 0, 4)
    }

    private fun setMlUi() {
        mlTv.setBackgroundDrawable(resources.getDrawable(R.drawable.capsule_shape_red_fill_round_corner_8))
        mlTv.setTextColor(resources.getColor(R.color.black))
        ozTv.setBackgroundDrawable(resources.getDrawable(R.drawable.capsule_shape_black_fill_round_corner_12))
        ozTv.setTextColor(resources.getColor(R.color.white))
        isMlSelect = true
        etDottedSelector.visibility = View.GONE
        dotPicker.visibility = View.GONE
        ivDot.visibility = View.GONE
        etQuantitySelector.background =
            ResourcesCompat.getDrawable(resources, R.drawable.bg_et_selection_quantity_main, null)
        etQuantitySelector.gravity = Gravity.CENTER
        etQuantitySelector.setPadding(0, 4, 35, 4)
    }

    private fun mlSelectionDone(): Boolean {
        if (etQuantitySelector.text.isNullOrEmpty()) {
            etQuantitySelector.text = SpannableStringBuilder("0")
            quantityPicker.value = 0
        }
        if (etDottedSelector.text.isNullOrEmpty()) {
            etDottedSelector.text = SpannableStringBuilder("00")
            dotPicker.value = 0
        }

        if (BluetoothService.mBindedService != null && BluetoothService.mBindedService!!.btConnect &&
            BarsysApplication.whichDeviceSelect == Constants.IS_BARSYS_360
        ) {
            if (selectML!!) {
                if (isGarnishSelect == -1 && (etQuantitySelector.text.toString()
                        .trim()).toDouble() > 750
                ) {
                    quantityPicker.value = 750
                    etQuantitySelector.setText("750")
                    errorDialog.showerror(resources.getString(R.string.str_please_enter_quantity_750_or_below))
                }
                quantityPicker.value = etQuantitySelector.text.toString().toInt()
                return false
            } else {
                if (isGarnishSelect == -1 && !isMlSelect && (etQuantitySelector.text.toString()
                        .trim()).toDouble() > 25 || (etDottedSelector.text.toString()
                        .trim()).toDouble() > 36
                ) {
                    if (etQuantitySelector.text.toString().trim().toDouble() > 25) {
                        quantityPicker.value = 25
                        etQuantitySelector.setText("25")
                        errorDialog.showerror(resources.getString(R.string.str_please_enter_quantity_25_36_or_below))
                        return false
                    }

                    if (etDottedSelector.text.toString().trim().toDouble() > 36 &&
                        etQuantitySelector.text.toString().trim() == "25"
                    ) {
                        dotPicker.value = 36
                        etDottedSelector.setText("36")
                        errorDialog.showerror(resources.getString(R.string.str_please_enter_quantity_25_36_or_below))
                        return false
                    }
                }
                quantityPicker.value = etQuantitySelector.text.toString().toInt()
                if (quantityPicker.value == 25) {
                    dotPicker.displayedValues = thirtySixValues
                    dotPicker.minValue = 0
                    dotPicker.maxValue = 36
                    dotPicker.value = 36
                    etQuantitySelector.text =
                        SpannableStringBuilder(String.format("%d", quantityPicker.maxValue))
                    etDottedSelector.text =
                        SpannableStringBuilder(String.format("%d", dotPicker.maxValue))
                } else {
                    dotPicker.displayedValues = nintyNineValues
                    dotPicker.minValue = 0
                    dotPicker.maxValue = 99
                    dotPicker.value = etDottedSelector.text.toString().toInt()
                }
            }
        } else {
            if (selectML!!) {
                if (isGarnishSelect == -1 && (etQuantitySelector.text.toString()
                        .trim()).toDouble() > 1500
                ) {
                    quantityPicker.value = 1500
                    etQuantitySelector.setText("1500")
                    errorDialog.showerror(resources.getString(R.string.str_please_enter_quantity_1500_or_below))
                    quantityPicker.value = etQuantitySelector.text.toString().toInt()
                    return false
                } else {
                    errorDialog.showerror(resources.getString(R.string.str_please_enter_quantity))
                }
            } else {
                if (isGarnishSelect == -1 && (etQuantitySelector.text.toString()
                        .trim()).toDouble() > 50 || (etDottedSelector.text.toString()
                        .trim()).toDouble() > 72
                ) {
                    if (etQuantitySelector.text.toString().trim().toDouble() > 50) {
                        quantityPicker.value = 50
                        etQuantitySelector.setText("50")
                        dotPicker.displayedValues = seventyTwoValues
                        dotPicker.minValue = 0
                        dotPicker.maxValue = 72
                        dotPicker.value = 72
                        etDottedSelector.setText("72")
                        errorDialog.showerror(resources.getString(R.string.str_please_enter_quantity_50_72_or_below))
                        return false
                    }

                    if (etDottedSelector.text.toString().trim().toDouble() > 72 &&
                        etQuantitySelector.text.toString().trim() == "50"
                    ) {
                        dotPicker.value = 72
                        etDottedSelector.setText("72")
                        Log.d("TAG", "ozSelectionDone - 3")
                        errorDialog.showerror(resources.getString(R.string.str_please_enter_quantity_50_72_or_below))
                        return false
                    }
                }
                quantityPicker.value = etQuantitySelector.text.toString().toInt()
                if (quantityPicker.value == 50) {
                    dotPicker.displayedValues = seventyTwoValues
                    dotPicker.minValue = 0
                    dotPicker.maxValue = 72
                    dotPicker.value = 72
                    etQuantitySelector.text =
                        SpannableStringBuilder(String.format("%d", quantityPicker.maxValue))
                    etDottedSelector.text =
                        SpannableStringBuilder(String.format("%d", dotPicker.maxValue))
                } else {
                    dotPicker.displayedValues = nintyNineValues
                    dotPicker.minValue = 0
                    dotPicker.maxValue = 99
                    dotPicker.value = etDottedSelector.text.toString().toInt()
                }
            }
        }
        hideKeyboard(this)
        etQuantitySelector.clearFocus()
        return true
    }

    private fun ozSelectionDone(): Boolean {
        if (etQuantitySelector.text.isNullOrEmpty()) {
            etQuantitySelector.text = SpannableStringBuilder("0")
            quantityPicker.value = 0
        }

        if (etDottedSelector.text.isNullOrEmpty()) {
            etDottedSelector.text = SpannableStringBuilder("00")
            dotPicker.value = 0
        }

        if (BluetoothService.mBindedService != null && BluetoothService.mBindedService!!.btConnect &&
            BarsysApplication.whichDeviceSelect == Constants.IS_BARSYS_360
        ) {
            if (selectML!!) {
                if ((etQuantitySelector.text.toString()
                        .trim()).toDouble() > 750
                ) {
                    quantityPicker.value = 750
                    etQuantitySelector.setText("750")
                    errorDialog.showerror(resources.getString(R.string.str_please_enter_quantity_750_or_below))
                }
                quantityPicker.value = etQuantitySelector.text.toString().toInt()
                return false
            } else {
                if (isGarnishSelect == -1 && (etQuantitySelector.text.toString()
                        .trim()).toDouble() > 25 || (etDottedSelector.text.toString()
                        .trim()).toDouble() > 36
                ) {
                    if (etQuantitySelector.text.toString().trim().toDouble() > 25) {
                        quantityPicker.value = 25
                        etQuantitySelector.setText("25")
                        dotPicker.displayedValues = thirtySixValues
                        dotPicker.minValue = 0
                        dotPicker.maxValue = 36
                        dotPicker.value = 36
                        etDottedSelector.setText("36")
                        errorDialog.showerror(resources.getString(R.string.str_please_enter_quantity_25_36_or_below))
                        return false
                    }

                    if (etDottedSelector.text.toString().trim().toDouble() > 36) {
                        dotPicker.displayedValues = thirtySixValues
                        dotPicker.value = 36
                        etDottedSelector.setText("36")
                        errorDialog.showerror(resources.getString(R.string.str_please_enter_quantity_25_36_or_below))
                        return false
                    }
                }
                quantityPicker.value = etQuantitySelector.text.toString().toInt()
                dotPicker.value = etDottedSelector.text.toString().toInt()
            }
        } else {
            if (selectML!!) {
                if (isGarnishSelect == -1 && (etQuantitySelector.text.toString()
                        .trim()).toDouble() > 1500
                ) {
                    quantityPicker.value = 1500
                    etQuantitySelector.setText("1500")
                    errorDialog.showerror(resources.getString(R.string.str_please_enter_quantity_1500_or_below))
                    return false
                }
                quantityPicker.value = etQuantitySelector.text.toString().toInt()
            } else {
                if ((etQuantitySelector.text.toString()
                        .trim()).toDouble() > 50 || (etDottedSelector.text.toString()
                        .trim()).toDouble() > 72
                ) {
                    if (etQuantitySelector.text.toString().trim().toDouble() > 50) {
                        quantityPicker.value = 50
                        etQuantitySelector.setText("50")
                        dotPicker.displayedValues = seventyTwoValues
                        dotPicker.minValue = 0
                        dotPicker.maxValue = 72
                        dotPicker.value = 72
                        etDottedSelector.setText("72")
                        errorDialog.showerror(resources.getString(R.string.str_please_enter_quantity_50_72_or_below))
                        return false
                    }
                    if (etDottedSelector.text.toString().trim().toDouble() > 72 &&
                        etQuantitySelector.text.toString().trim() == "50"
                    ) {
                        dotPicker.displayedValues = seventyTwoValues
                        dotPicker.value = 72
                        etDottedSelector.setText(dotPicker.maxValue.toString())
                        errorDialog.showerror(resources.getString(R.string.str_please_enter_quantity_50_72_or_below))
                        return false
                    }
                }
                if (etDottedSelector.text.toString() == "1") {
                    dotPicker.value = 10
                    etDottedSelector.setText("10")
                } else if (etDottedSelector.text.toString() == "2") {
                    dotPicker.value = 20
                    etDottedSelector.setText("20")
                } else if (etDottedSelector.text.toString() == "3") {
                    dotPicker.value = 30
                    etDottedSelector.setText("30")
                } else if (etDottedSelector.text.toString() == "4") {
                    dotPicker.value = 40
                    etDottedSelector.setText("40")
                } else if (etDottedSelector.text.toString() == "5") {
                    dotPicker.value = 50
                    etDottedSelector.setText("50")
                } else if (etDottedSelector.text.toString() == "6") {
                    dotPicker.value = 60
                    etDottedSelector.setText("60")
                } else if (etDottedSelector.text.toString() == "7") {
                    dotPicker.value = 70
                    etDottedSelector.setText("70")
                } else if (etDottedSelector.text.toString() == "8") {
                    dotPicker.value = 80
                    etDottedSelector.setText("80")
                } else if (etDottedSelector.text.toString() == "9") {
                    dotPicker.value = 90
                    etDottedSelector.setText("90")
                }
            }
        }
        hideKeyboard(this)
        etQuantitySelector.clearFocus()
        return true
    }
}