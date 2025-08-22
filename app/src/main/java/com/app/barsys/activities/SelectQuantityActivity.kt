package com.app.barsys.activities

import android.app.AlertDialog
import android.content.DialogInterface
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.InputFilter
import android.text.SpannableStringBuilder
import android.text.TextWatcher
import android.util.Log
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RelativeLayout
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
import com.app.barsys.utils.Config.Companion.onDone
import com.app.barsys.utils.Constants
import com.app.barsys.utils.Constants.isCraftScreenRedirection
import com.app.barsys.utils.IntegerInputFilter
import com.app.barsys.utils.IntegerInputFilterTwoValues
import com.app.barsys.utils.MoreOptionCustomDialog
import com.shawnlin.numberpicker.NumberPicker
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
    private lateinit var etQuantitySelector: EditText
    private lateinit var etDottedSelector: EditText
    private lateinit var numberPicker: NumberPicker
    private lateinit var quantityPicker: NumberPicker
    private lateinit var dotPicker: NumberPicker
    private lateinit var swipeLayout: LinearLayout
    private lateinit var selectQtyLayout: LinearLayout
    private lateinit var llPickers: LinearLayout
    private lateinit var tvMaxVolume: TextView
    private var isMlSelect = true
    private var checkozMlValidation = true
    private var isFromStation = false
    private var isSelectedPosition = 0
    private var isGarnishSelect = -1
    private lateinit var mainQtyBg: View
    private lateinit var mainFilterQtyBg: View
    private lateinit var llFor360: LinearLayout
    private lateinit var rlPickerLayout: RelativeLayout
    private lateinit var ivDot: ImageView
    private val nintyNineValues = Constants.generateTwoDigitValues(minValue = 0, maxValue = 99)
    private val seventyTwoValues = Constants.generateTwoDigitValues(minValue = 0, maxValue = 72)
    private val thirtySixValues = Constants.generateTwoDigitValues(minValue = 0, maxValue = 36)
    private lateinit var errorDialog: ErrorDialog
    private var mlValueOfConversion = 0.0
    private var ozValueOfConversion = 0.0

    private var pickerValue = arrayOf(
        "PIECE(S)", "PINCH(S)", "TEASPOONS(S)", "STRIP(S)", "DROP(S)", "DASH(S)", "SPLASH(ES)",
        "BARSPOON(S)"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_select_quantity)
        isCraftScreenRedirection = "StationFragment"

        registerScreenName(javaClass.simpleName)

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
        selectQtyLayout = findViewById(R.id.selectQtyLayout)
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
        rlPickerLayout = findViewById(R.id.rlPickerLayout)
        errorDialog = ErrorDialog(this)
        editTextActionDelete()
        editTextActionDone()
        /*editTextTextChange()*/
        editTextKeyPressed()
        val item: LiquorAndMixerItemModel =
            intent.getSerializableExtra("item") as LiquorAndMixerItemModel
        isGarnishSelect = intent.getIntExtra("isGarnishSelect", -1)
        isFromStation = intent.getBooleanExtra("isFromStation", false)
        checkozMlValidation = intent.getBooleanExtra("checkozMlValidation", false)
        isMlSelect = Config.getPrefBooleanDefTrue(Constants.isMlSelect)
        setMaxVolume()
        Log.d("TAG", "onCreate: $isFromStation, $isMlSelect")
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
            mainQtyBg.setBackgroundDrawable(resources.getDrawable(R.drawable.barsys_360_main_bg))
            mainFilterQtyBg.visibility = View.VISIBLE
            if (item.qty != 0.0) {
                if (isMlSelect) {
                    mlTv.isEnabled = false
                    mlValueOfConversion = item.qty
                    ozValueOfConversion = Constants.ozConverter(item.qty)
                    stationedMLQuantity(1)
                } else {
                    ozTv.isEnabled = false
                    ozValueOfConversion = Constants.ozConverter(item.qty)
                    mlValueOfConversion = item.qty
                    stationedOZQuantity(1)
                }
            } else {
                if (isMlSelect) {
                    mlTv.isEnabled = false
                    stationedMLQuantity(0)
                } else {
                    ozTv.isEnabled = false
                    stationedOZQuantity(0)
                }
            }
        } else {
            llFor360.visibility = View.GONE
            if (BarsysApplication.whichDeviceSelect == Constants.IS_BARSYS_360) {
                mainQtyBg.setBackgroundDrawable(resources.getDrawable(R.drawable.barsys_360_main_bg))
            } else {
                mainQtyBg.setBackgroundDrawable(resources.getDrawable(R.drawable.barsys_coaster_main_bg))
            }
            if (isMlSelect) {
                mlTv.isEnabled = false
                nonStationedMLQuantity(0)
            } else {
                ozTv.isEnabled = false
                nonStationedOZQuantity(0)
            }
        }
        if (isGarnishSelect != -1) {
            checkozMlValidation = false
            llPickers.visibility = View.GONE
            rlPickerLayout.visibility = View.GONE
            numberPicker.visibility = View.VISIBLE
            selectQtyLayout.visibility = View.VISIBLE
            swipeLayout.visibility = View.GONE
            numberPicker.wrapSelectorWheel = true
            numberPicker.isScrollerEnabled = true
            numberPicker.displayedValues = pickerValue
            numberPicker.minValue = 1
            numberPicker.maxValue = pickerValue.size
        } else {
            rlPickerLayout.visibility = View.VISIBLE
            numberPicker.visibility = View.GONE
            selectQtyLayout.visibility = View.GONE
            swipeLayout.visibility = View.VISIBLE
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

        enterQtyEdt.onDone {
            val qtyStr = enterQtyEdt.text.toString().trim()
            if (qtyStr.isNotEmpty()) {
                val quantity = qtyStr.toDouble()
                if (quantity > 50) {
                    enterQtyEdt.text = SpannableStringBuilder("50")
                } else if (quantity < 0) {
                    enterQtyEdt.text = SpannableStringBuilder("1")
                }
                enterQtyEdt.setSelection(enterQtyEdt.text.length)
                enterQtyEdt.hideKeyboard()
            }
        }

        /*addQtyIv.setOnClickListener {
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
                    if (isMlSelect && qty < 950) {
                        qty += 50.0
                    } else if (!isMlSelect && qty < 34) {
                        qty += 1.0
                    }
                } else {
                    if (isMlSelect && qty < 950) {
                        qty += 5.0
                    } else if (!isMlSelect && qty < 34) {
                        qty += 0.5
                    }
                }

            }
            *//* if (qty >= 100) {
                 enterQtyEdt.setText(qty.toInt().toString())
             } else {
                 enterQtyEdt.setText(qty.toString())
             }*//*
            if (isMlSelect) {
                enterQtyEdt.setText(qty.toInt().toString())
            } else {
                enterQtyEdt.setText(qty.toString())
            }

            enterQtyEdt.setSelection(enterQtyEdt.text!!.length)

        }
        removeQtyIv.setOnClickListener {
            if (enterQtyEdt.text.toString().trim().isNotEmpty()) {
                var qty = enterQtyEdt.text.toString().toDouble()
                if (qty > 0) {
                    if (isGarnishSelect != -1) {
                        qty--
                    } else {
                        if (isFromStation) {
                            if (isMlSelect) {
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

                            }
                        } else {
                            if (isMlSelect) {
                                if (qty >= 5) {
                                    qty -= 5
                                } else {
                                    qty = 0.0
                                }
                            } else {
                                if (qty >= 0.5) {
                                    qty -= 0.5
                                } else {
                                    qty = 0.0
                                }

                            }
                        }

                    }
                    *//* if (qty >= 100) {
                         enterQtyEdt.setText(qty.toInt().toString())
                     } else {
                         enterQtyEdt.setText(qty.toString())
                     }*//*
                    if (isMlSelect) {
                        enterQtyEdt.setText(qty.toInt().toString())
                    } else {
                        enterQtyEdt.setText(qty.toString())
                    }

                    enterQtyEdt.setSelection(enterQtyEdt.text!!.length)
                }
            }
        }*/

        addQtyIv.setOnClickListener {
            var qty = 0.0

            if (enterQtyEdt.text.toString().trim().isNotEmpty() && isGarnishSelect != -1) {
                qty = enterQtyEdt.text.toString().toDouble()
            }
            qty++
            if (qty > 50) {
                enterQtyEdt.text = SpannableStringBuilder("50")
                qty--
            }

            if (isMlSelect) {
                enterQtyEdt.setText(qty.toInt().toString())
            } else {
                enterQtyEdt.setText(qty.toInt().toString())
            }

            enterQtyEdt.setSelection(enterQtyEdt.text!!.length)

        }
        removeQtyIv.setOnClickListener {
            if (enterQtyEdt.text.toString().trim().isNotEmpty() && isGarnishSelect != -1) {
                var qty = enterQtyEdt.text.toString().toDouble()
                qty--
                if (qty < 1) {
                    enterQtyEdt.text = SpannableStringBuilder("1")
                    qty++
                }

                if (isMlSelect) {
                    enterQtyEdt.setText(qty.toInt().toString())
                } else {
                    enterQtyEdt.setText(qty.toInt().toString())
                }

                enterQtyEdt.setSelection(enterQtyEdt.text!!.length)
            }
        }

        addTv.setOnClickListener {
            Log.e("TAG", "onCreate: isGarnishSelect=" + isGarnishSelect)
            if (isGarnishSelect != -1) {
                if (enterQtyEdt.text.toString().trim() == "") {
                    showToast(resources.getString(R.string.str_please_enter_quantity))
                    return@setOnClickListener
                }

                if (enterQtyEdt.text.toString().trim().contains("0")) {
                    if ((enterQtyEdt.text.toString().trim()).toDouble() == 0.0) {
                        showToast(resources.getString(R.string.str_please_enter_quantity))
                        return@setOnClickListener
                    }
                } else if (enterQtyEdt.text.toString().trim().toDouble() > 50.0) {
                    showToast(resources.getString(R.string.str_enter_quantity_should_be_up_to_50_items))
                    return@setOnClickListener
                } else if (checkMinimumMLOzValidation(enterQtyEdt.text.toString().trim())) {
                    return@setOnClickListener
                }
                item.qty = enterQtyEdt.text.toString().trim().toDouble()
                item.garnishQuantMetric = (numberPicker.value - 1).toString()

                val intent = Intent()
                intent.putExtra("item", item)
                /*if (isFromStation) {
                    intent.putExtra("isSelectedPosition", isSelectedPosition)
                    Log.e("checkItemPosition", ": $isSelectedPosition")
                }*/
                setResult(RESULT_OK, intent)
                finish()
            } else {
                if (isMlSelect) {
                    if (!mlSelectionDone()) return@setOnClickListener
                } else {
                    if (!ozSelectionDone()) return@setOnClickListener
                }
                if (BluetoothService.mBindedService != null && BluetoothService.mBindedService!!.btConnect &&
                    BarsysApplication.whichDeviceSelect == Constants.IS_BARSYS_360
                ) {
                    Log.e("TAG", "Connected with 360")
                    if (isMlSelect) {
                        if (etQuantitySelector.text.toString().trim().toInt() == 0 ||
                            etQuantitySelector.text.toString().trim().isEmpty()
                        ) {
                            errorDialog.showerror(resources.getString(R.string.str_please_enter_quantity))
                            return@setOnClickListener
                        } else if (checkMinimumMLOzValidation(
                                etQuantitySelector.text.toString().trim()
                            )
                        ) {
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
                            etDottedSelector.text.toString().trim().toInt() == 0
                        ) {
                            errorDialog.showerror(resources.getString(R.string.str_please_enter_quantity))
                            return@setOnClickListener
                        } else if (checkMinimumMLOzValidation(etQuantitySelector.text.toString() + "." + etDottedSelector.text.toString())) {
                            return@setOnClickListener
                        }

                        /*if (etQuantitySelector.text.toString().trim().toInt() == 0) {
                            errorDialog.showerror(resources.getString(R.string.str_please_enter_quantity))
                            return@setOnClickListener
                        }*/
                    }

                    var quantity = 0.0

                    if (!isMlSelect) {
                        if (mlValueOfConversion != 0.0) {
                            quantity = mlValueOfConversion
                        } else {
                            val mainValue = etQuantitySelector.text.toString()
                            val decimalValue = etDottedSelector.text.toString()
                            val finalValue = "$mainValue.$decimalValue"
                            Log.d("TAG", "onCreate: $finalValue")
                            quantity = Constants.mlConverter(finalValue.toDouble())
                        }
                    } else {
                        if (mlValueOfConversion != 0.0) {
                            quantity = mlValueOfConversion
                        } else {
                            quantity = etQuantitySelector.text.toString().trim().toDouble()
                        }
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
                    if (isMlSelect) {
                        if (etQuantitySelector.text.toString().trim().toInt() == 0 ||
                            etQuantitySelector.text.toString().trim().isEmpty()
                        ) {
                            errorDialog.showerror(resources.getString(R.string.str_please_enter_quantity))
                            return@setOnClickListener
                        } else if (checkMinimumMLOzValidation(
                                etQuantitySelector.text.toString().trim()
                            )
                        ) {
                            return@setOnClickListener
                        }
                    } else {
                        Log.e(
                            "TAG",
                            "onCreate: without connection" + etQuantitySelector.text.toString()
                                .trim()
                        )
                        if (etQuantitySelector.text.toString().trim().isEmpty() ||
                            etDottedSelector.text.toString().trim().isEmpty()
                        ) {
                            errorDialog.showerror(resources.getString(R.string.str_please_enter_quantity))
                            return@setOnClickListener
                        }

                        if (etQuantitySelector.text.toString().trim().toInt() == 0 &&
                            etDottedSelector.text.toString().trim().toInt() == 0
                        ) {
                            errorDialog.showerror(resources.getString(R.string.str_please_enter_quantity))
                            return@setOnClickListener
                        } else if (checkMinimumMLOzValidation(etQuantitySelector.text.toString() + "." + etDottedSelector.text.toString())) {
                            return@setOnClickListener
                        }
                    }

                    var quantity = 0.0


                    if (!isMlSelect) {
                        if (mlValueOfConversion != 0.0) {
                            quantity = mlValueOfConversion
                        } else {
                            val mainValue = etQuantitySelector.text.toString()
                            val decimalValue = etDottedSelector.text.toString()
                            val finalValue = "$mainValue.$decimalValue"
                            Log.d("TAG", "onCreate: $finalValue")
                            quantity = Constants.mlConverter(finalValue.toDouble())
                        }
                    } else {
                        if (mlValueOfConversion != 0.0) {
                            quantity = mlValueOfConversion
                        } else {
                            quantity = etQuantitySelector.text.toString().trim().toDouble()
                        }
                    }

                    item.qty = quantity
                    item.garnishQuantMetric = (numberPicker.value - 1).toString()

                    val intent = Intent()
                    intent.putExtra("item", item)
                    /*if (isFromStation) {
                        intent.putExtra("isSelectedPosition", isSelectedPosition)
                        Log.e("checkItemPosition", ": $isSelectedPosition")
                    }*/
                    setResult(RESULT_OK, intent)
                    finish()
                }
            }
        }

        mlTv.setOnClickListener {
            if (mlSelectionDone()) {
                ozTv.isEnabled = true
                mlTv.isEnabled = false
                setMlUi()
                setMaxVolume()
                if (BluetoothService.mBindedService != null &&
                    BluetoothService.mBindedService!!.btConnect &&
                    BarsysApplication.whichDeviceSelect == Constants.IS_BARSYS_360
                ) {
                    stationedMLQuantity(1)
                } else {
                    nonStationedMLQuantity(1)
                }
            } else {
                ozTv.isEnabled = false
                mlTv.isEnabled = true
            }
        }

        ozTv.setOnClickListener {
            if (ozSelectionDone()) {
                ozTv.isEnabled = false
                mlTv.isEnabled = true
                setOzUi()
                setMaxVolume()
                if (BluetoothService.mBindedService != null &&
                    BluetoothService.mBindedService!!.btConnect &&
                    BarsysApplication.whichDeviceSelect == Constants.IS_BARSYS_360
                ) {
                    stationedOZQuantity(1)
                } else {
                    nonStationedOZQuantity(1)
                }
            } else {
                ozTv.isEnabled = true
                mlTv.isEnabled = false
            }
        }
        moreIv.setOnClickListener {
            val customDialog = MoreOptionCustomDialog(this, moreIv)
            customDialog.show()
        }
    }

    private fun nonStationedMLQuantity(fromMLtv: Int) {
        quantityPicker.minValue = 0
        quantityPicker.maxValue = 1500
        if (fromMLtv == 0) {
            quantityPicker.value = 0
            etQuantitySelector.setText(quantityPicker.minValue.toString())
        } else {
            if ((mlValueOfConversion == 0.0 && ozValueOfConversion == 0.0)) {
                val ozValue = "${etQuantitySelector.text}.${etDottedSelector.text}"
                ozValueOfConversion = ozValue.toDouble()
                mlValueOfConversion = Constants.mlConverter(ozValue.toDouble())
                Log.e(
                    "TAG",
                    "oz value: $ozValue, --> convert to ml $mlValueOfConversion, $ozValueOfConversion"
                )
            }
            Log.e("TAG", "already converted ml value: $mlValueOfConversion")
            Log.d("TAG", "conversion: ${round(mlValueOfConversion).toInt()}")
            etQuantitySelector.setText(round(mlValueOfConversion).toInt().toString())
            quantityPicker.value = etQuantitySelector.text.toString().toInt()
        }
        quantityPicker.setOnValueChangedListener { picker, oldVal, newVal ->
            mlValueOfConversion = 0.0
            ozValueOfConversion = 0.0
            etQuantitySelector.setText(newVal.toString())
        }
    }

    private fun nonStationedOZQuantity(fromOZtv: Int) {
        quantityPicker.minValue = 0
        quantityPicker.maxValue = 50
        dotPicker.minValue = 0
        dotPicker.maxValue = 99
        if (fromOZtv == 0) {
            etQuantitySelector.setText(quantityPicker.minValue.toString())
            dotPicker.displayedValues = nintyNineValues
            etDottedSelector.setText(nintyNineValues[0])
            quantityPicker.value = 0
            dotPicker.value = 0
            if (etQuantitySelector.text.toString().toInt() < 50) {
                dotPicker.displayedValues = nintyNineValues
                etDottedSelector.setText(nintyNineValues[0])
            } else {
                dotPicker.displayedValues = seventyTwoValues
                etDottedSelector.setText(seventyTwoValues[0])
            }
        } else {
            if ((mlValueOfConversion == 0.0 && ozValueOfConversion == 0.0)) {
                val mlValue = "${etQuantitySelector.text}"
                mlValueOfConversion = mlValue.toDouble()
                ozValueOfConversion = Constants.ozConverter(mlValue.toDouble())
                Log.e("TAG", "ml value: $mlValue, --> convert to oz $ozValueOfConversion")
            }
            Log.e("TAG", "already converted oz value: $ozValueOfConversion")
            /*val roundedValue = String.format("%.2f", ozValueOfConversion).toDouble()*/
            val parts = ozValueOfConversion.toString().split('.')
            Log.d("TAG", "oz value parts: ${parts[0]}, ${parts[1]}")
            etQuantitySelector.setText(parts[0])
            quantityPicker.value = parts[0].toInt()
            etDottedSelector.setText(parts[1].take(2))

            if (parts[0].toInt() < 50) {
                dotPicker.minValue = 0
                dotPicker.maxValue = 99
                dotPicker.displayedValues = nintyNineValues
                dotPicker.value = parts[1].take(2).toInt()
                setDotPickerValues()
            } else {
                dotPicker.minValue = 0
                dotPicker.maxValue = 72
                dotPicker.displayedValues = seventyTwoValues
                dotPicker.value = parts[1].take(2).toInt()
                setDotPickerValues()
            }
        }

        quantityPicker.setOnValueChangedListener { picker, oldVal, newVal ->
            mlValueOfConversion = 0.0
            ozValueOfConversion = 0.0
            if (newVal < 50) {
                dotPicker.minValue = 0
                dotPicker.maxValue = 99
                dotPicker.displayedValues = nintyNineValues
                if (etDottedSelector.text.isNotEmpty()) {
                    dotPicker.value = etDottedSelector.text.toString().toInt()
                }
            } else {
                dotPicker.minValue = 0
                dotPicker.maxValue = 72
                dotPicker.displayedValues = seventyTwoValues
                if (etDottedSelector.text.isNotEmpty() &&
                    etDottedSelector.text.toString().toInt() > 72
                ) {
                    dotPicker.value = dotPicker.maxValue
                    etDottedSelector.setText("72")
                }
            }
            etQuantitySelector.text = SpannableStringBuilder(newVal.toString())
        }
        dotPicker.setOnValueChangedListener { picker, _, newVal ->
            mlValueOfConversion = 0.0
            ozValueOfConversion = 0.0
            etDottedSelector.setText(String.format("%02d", newVal))
        }
    }

    private fun stationedMLQuantity(fromMLtv: Int) {
        quantityPicker.minValue = 0
        quantityPicker.maxValue = 750
        if (fromMLtv == 0) {
            quantityPicker.value = 0
            etQuantitySelector.setText(quantityPicker.minValue.toString())
        } else {
            if (mlValueOfConversion == 0.0 && ozValueOfConversion == 0.0) {
                val ozValue = "${etQuantitySelector.text}.${etDottedSelector.text}"
                ozValueOfConversion = ozValue.toDouble()
                mlValueOfConversion = Constants.mlConverter(ozValue.toDouble())
                Log.e(
                    "TAG",
                    "oz value: $ozValue, --> convert to ml $mlValueOfConversion, $ozValueOfConversion"
                )
            }
            Log.e("TAG", "already converted ml value: $mlValueOfConversion")
            Log.d("TAG", "conversion: ${round(mlValueOfConversion).toInt()}")
            etQuantitySelector.setText(round(mlValueOfConversion).toInt().toString())
            /*quantityPicker.value = round(mlValueOfConversion).toInt()*/
            quantityPicker.value = etQuantitySelector.text.toString().toInt()
        }
        quantityPicker.setOnValueChangedListener { picker, oldVal, newVal ->
            mlValueOfConversion = 0.0
            ozValueOfConversion = 0.0
            etQuantitySelector.setText(newVal.toString())
        }
    }

    private fun stationedOZQuantity(fromOZtv: Int) {
        quantityPicker.minValue = 0
        quantityPicker.maxValue = 25
        dotPicker.minValue = 0
        dotPicker.maxValue = 99
        if (fromOZtv == 0) {
            etQuantitySelector.setText(quantityPicker.minValue.toString())
            dotPicker.displayedValues = nintyNineValues
            etDottedSelector.setText(nintyNineValues[0])
            quantityPicker.value = 0
            dotPicker.value = 0
            if (etQuantitySelector.text.toString().toInt() < 25) {
                dotPicker.displayedValues = nintyNineValues
                etDottedSelector.setText(nintyNineValues[0])
            } else {
                dotPicker.displayedValues = thirtySixValues
                etDottedSelector.setText(thirtySixValues[0])
            }
        } else {
            if (mlValueOfConversion == 0.0 && ozValueOfConversion == 0.0) {
                val mlValue = "${etQuantitySelector.text}"
                mlValueOfConversion = mlValue.toDouble()
                ozValueOfConversion = Constants.ozConverter(mlValue.toDouble())
                Log.e(
                    "TAG",
                    "ml value: $mlValue, --> convert to oz $ozValueOfConversion, $ozValueOfConversion"
                )
            }
            Log.e("TAG", "already converted oz value: $ozValueOfConversion")
            val roundedValue = String.format("%.2f", ozValueOfConversion).toDouble()
            val parts = roundedValue.toString().split('.')
            Log.d("TAG", "oz value parts: ${parts[0]}, ${parts[1]}")
            etQuantitySelector.setText(parts[0])
            quantityPicker.value = parts[0].toInt()
            etDottedSelector.setText(parts[1].take(2))

            if (parts[0].toInt() < 25) {
                dotPicker.minValue = 0
                dotPicker.maxValue = 99
                dotPicker.displayedValues = nintyNineValues
                dotPicker.value = parts[1].take(2).toInt()
                setDotPickerValues()
            } else {
                dotPicker.minValue = 0
                dotPicker.maxValue = 36
                dotPicker.displayedValues = thirtySixValues
                dotPicker.value = parts[1].take(2).toInt()
                setDotPickerValues()
            }
        }

        quantityPicker.setOnValueChangedListener { picker, oldVal, newVal ->
            mlValueOfConversion = 0.0
            ozValueOfConversion = 0.0
            if (newVal < 25) {
                dotPicker.minValue = 0
                dotPicker.maxValue = 99
                dotPicker.displayedValues = nintyNineValues
                if (etDottedSelector.text.isNotEmpty()) {
                    dotPicker.value = etDottedSelector.text.toString().toInt()
                }
            } else {
                dotPicker.minValue = 0
                dotPicker.maxValue = 36
                dotPicker.displayedValues = thirtySixValues
                if (etDottedSelector.text.isNotEmpty() &&
                    etDottedSelector.text.toString().toInt() > 36
                ) {
                    dotPicker.value = dotPicker.maxValue
                    etDottedSelector.setText("36")
                }
            }
            etQuantitySelector.text = SpannableStringBuilder(newVal.toString())
        }
        dotPicker.setOnValueChangedListener { picker, _, newVal ->
            mlValueOfConversion = 0.0
            ozValueOfConversion = 0.0
            etDottedSelector.setText(String.format("%02d", newVal))
        }
    }

    private fun setMaxVolume() {
        if (BluetoothService.mBindedService != null &&
            BluetoothService.mBindedService!!.btConnect &&
            BarsysApplication.whichDeviceSelect == Constants.IS_BARSYS_360
        ) {
            if (isMlSelect) {
                tvMaxVolume.text = resources.getString(R.string.max_volume_750_ml)
            } else {
                tvMaxVolume.text = resources.getString(R.string.max_volume_25_26_o)
            }
        } else {
            if (isMlSelect) {
                tvMaxVolume.text = resources.getString(R.string.max_volume_1500_ml)
            } else {
                tvMaxVolume.text = resources.getString(R.string.max_volume_50_72_oz)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        etFilters()
    }

    private fun etFilters() {
        if (isMlSelect) {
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
        etFilters()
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
        etFilters()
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


        if (!etQuantitySelector.text.isNullOrEmpty()) {
            quantityPicker.value = etQuantitySelector.text.toString().toInt()
        }

        if (!etDottedSelector.text.isNullOrEmpty()) {
            dotPicker.value = etDottedSelector.text.toString().toInt()
        }

        if (BluetoothService.mBindedService != null && BluetoothService.mBindedService!!.btConnect &&
            BarsysApplication.whichDeviceSelect == Constants.IS_BARSYS_360
        ) {
            if (isMlSelect) {
                Log.d("TAG", "3: I am here!!!")
                if (checkMinimumMLOzValidation(etQuantitySelector.text.toString().trim())) {
                    return false
                } else if (isGarnishSelect == -1 && (etQuantitySelector.text.toString()
                        .trim()).toInt() > 750
                ) {
                    quantityPicker.value = 750
                    etQuantitySelector.setText("750")
                    quantityPicker.value = etQuantitySelector.text.toString().toInt()
                    mlValueOfConversion = 0.0
                    ozValueOfConversion = 0.0
                    errorDialog.showerror(resources.getString(R.string.str_please_enter_quantity_750_or_below))
                    return false
                }
                quantityPicker.value = etQuantitySelector.text.toString().toInt()
            } else {
                if (checkMinimumMLOzValidation(
                        etQuantitySelector.text.toString()
                            .trim() + "." + etDottedSelector.text.toString().toString()
                    )
                ) {
                    return false
                } else {
                    if (isGarnishSelect == -1 && (etQuantitySelector.text.toString()
                            .trim()).toInt() > 25 || (etDottedSelector.text.toString()
                            .trim()).toInt() > 36
                    ) {
                        if (etQuantitySelector.text.isNotEmpty() &&
                            etQuantitySelector.text.toString().trim().toInt() > 25
                        ) {
                            quantityPicker.value = 25
                            etQuantitySelector.setText("25")
                            dotPicker.minValue = 0
                            dotPicker.maxValue = 36
                            dotPicker.displayedValues = thirtySixValues
                            dotPicker.value = 36
                            etDottedSelector.setText("36")
                            quantityPicker.value = etQuantitySelector.text.toString().toInt()
                            mlValueOfConversion = 0.0
                            ozValueOfConversion = 0.0
                            errorDialog.showerror(resources.getString(R.string.str_please_enter_quantity_25_36_or_below))
                            return false
                        }

                        if (etDottedSelector.text.isNotEmpty() &&
                            etQuantitySelector.text.toString().trim().toInt() == 25 &&
                            etDottedSelector.text.toString().trim().toInt() > 36
                        ) {
                            dotPicker.minValue = 0
                            dotPicker.maxValue = 36
                            dotPicker.displayedValues = thirtySixValues
                            dotPicker.value = 36
                            etDottedSelector.setText("36")
                            quantityPicker.value = etQuantitySelector.text.toString().toInt()
                            mlValueOfConversion = 0.0
                            ozValueOfConversion = 0.0
                            errorDialog.showerror(resources.getString(R.string.str_please_enter_quantity_25_36_or_below))
                            return false
                        }
                    }
                    if (quantityPicker.value == 25) {
                        dotPicker.minValue = 0
                        dotPicker.maxValue = 36
                        dotPicker.displayedValues = thirtySixValues
                        dotPicker.value = 36
                        if (etDottedSelector.text.isNotEmpty()) {
                            dotPicker.value = etDottedSelector.text.toString().toInt()
                        } else {
                            dotPicker.value = 0
                        }
                    } else {
                        dotPicker.minValue = 0
                        dotPicker.maxValue = 99
                        dotPicker.displayedValues = nintyNineValues
                        if (etDottedSelector.text.isNotEmpty()) {
                            dotPicker.value = etDottedSelector.text.toString().toInt()
                        } else {
                            dotPicker.value = 0
                        }
                    }
                }
            }
        } else {
            Log.e("TAG", "mlSelectionDone: I am Here!!!!")
            if (isMlSelect) {
                if (checkMinimumMLOzValidation(etQuantitySelector.text.toString().trim())) {
                    return false
                } else {
                    if (isGarnishSelect == -1 && (etQuantitySelector.text.toString()
                            .trim()).toInt() > 1500
                    ) {
                        quantityPicker.value = 1500
                        etQuantitySelector.setText("1500")
                        quantityPicker.value = etQuantitySelector.text.toString().toInt()
                        mlValueOfConversion = 0.0
                        ozValueOfConversion = 0.0
                        errorDialog.showerror(resources.getString(R.string.str_please_enter_quantity_1500_or_below))
                        return false
                    }
                }
            } else {
                if (checkMinimumMLOzValidation(
                        etQuantitySelector.text.toString()
                            .trim() + "." + etDottedSelector.text.toString().toString()
                    )
                ) {
                    return false
                } else if (isGarnishSelect == -1 && (etQuantitySelector.text.toString()
                        .trim()).toInt() > 50 || (etDottedSelector.text.toString()
                        .trim()).toInt() > 72
                ) {
                    if (etQuantitySelector.text.toString().trim().toInt() > 50) {
                        quantityPicker.minValue = 0
                        dotPicker.maxValue = 50
                        quantityPicker.value = 50
                        etQuantitySelector.setText("50")
                        dotPicker.displayedValues = seventyTwoValues
                        dotPicker.minValue = 0
                        dotPicker.maxValue = 72
                        dotPicker.value = 72
                        etDottedSelector.setText("72")
                        mlValueOfConversion = 0.0
                        ozValueOfConversion = 0.0
                        errorDialog.showerror(resources.getString(R.string.str_please_enter_quantity_50_72_or_below))
                        return false
                    }

                    if (etDottedSelector.text.toString().trim().toInt() > 72 &&
                        etQuantitySelector.text.toString().trim() == "50"
                    ) {
                        dotPicker.minValue = 0
                        dotPicker.maxValue = 72
                        dotPicker.value = 72
                        etDottedSelector.setText("72")
                        mlValueOfConversion = 0.0
                        ozValueOfConversion = 0.0
                        errorDialog.showerror(resources.getString(R.string.str_please_enter_quantity_50_72_or_below))
                        return false
                    }
                }
                if (quantityPicker.value == 50) {
                    dotPicker.displayedValues = seventyTwoValues
                    dotPicker.minValue = 0
                    dotPicker.maxValue = 72
                    if (etDottedSelector.text.isNotEmpty()) {
                        dotPicker.value = etDottedSelector.text.toString().toInt()
                    } else {
                        dotPicker.value = 0
                    }
                } else {
                    dotPicker.displayedValues = nintyNineValues
                    dotPicker.minValue = 0
                    dotPicker.maxValue = 99
                    if (etDottedSelector.text.isNotEmpty()) {
                        dotPicker.value = etDottedSelector.text.toString().toInt()
                    } else {
                        dotPicker.value = 0
                    }
                }
                setDotPickerValues()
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

        if (!etQuantitySelector.text.isNullOrEmpty()) {
            quantityPicker.value = etQuantitySelector.text.toString().toInt()
        }

        if (!etDottedSelector.text.isNullOrEmpty()) {
            dotPicker.value = etDottedSelector.text.toString().toInt()
        }

        if (BluetoothService.mBindedService != null && BluetoothService.mBindedService!!.btConnect &&
            BarsysApplication.whichDeviceSelect == Constants.IS_BARSYS_360
        ) {
            if (isMlSelect) {
                if (checkMinimumMLOzValidation(etQuantitySelector.text.toString().trim())) {
                    return false
                } else if (isGarnishSelect == -1 && (etQuantitySelector.text.toString()
                        .trim()).toInt() > 750
                ) {
                    quantityPicker.value = 750
                    etQuantitySelector.setText("750")
                    mlValueOfConversion = 0.0
                    ozValueOfConversion = 0.0
                    errorDialog.showerror(resources.getString(R.string.str_please_enter_quantity_750_or_below))
                    return false
                }
                quantityPicker.value = etQuantitySelector.text.toString().toInt()
            } else {
                if (checkMinimumMLOzValidation(
                        etQuantitySelector.text.toString()
                            .trim() + "." + etDottedSelector.text.toString().trim()
                    )
                ) {
                    return false
                } else {
                    if (isGarnishSelect == -1 && (etQuantitySelector.text.toString()
                            .trim()).toInt() > 25 || (etDottedSelector.text.toString()
                            .trim()).toInt() > 36
                    ) {
                        if (etQuantitySelector.text.isNotEmpty() &&
                            etQuantitySelector.text.toString().trim().toInt() > 25
                        ) {
                            quantityPicker.value = 25
                            etQuantitySelector.setText("25")
                            dotPicker.minValue = 0
                            dotPicker.maxValue = 36
                            dotPicker.value = 36
                            dotPicker.displayedValues = thirtySixValues
                            etDottedSelector.setText("36")
                            mlValueOfConversion = 0.0
                            ozValueOfConversion = 0.0
                            errorDialog.showerror(resources.getString(R.string.str_please_enter_quantity_25_36_or_below))
                            return false
                        }

                        if (etDottedSelector.text.isNotEmpty() &&
                            (etQuantitySelector.text.toString().trim()).toInt() == 25 &&
                            etDottedSelector.text.toString().trim().toInt() > 36
                        ) {
                            dotPicker.minValue = 0
                            dotPicker.maxValue = 36
                            dotPicker.displayedValues = thirtySixValues
                            dotPicker.value = 36
                            etDottedSelector.setText("36")
                            mlValueOfConversion = 0.0
                            ozValueOfConversion = 0.0
                            errorDialog.showerror(resources.getString(R.string.str_please_enter_quantity_25_36_or_below))
                            return false
                        }
                    }
                }
            }
        } else {
            if (isMlSelect) {
                if (checkMinimumMLOzValidation(etQuantitySelector.text.toString().trim())) {
                    return false
                } else {
                    if (isGarnishSelect == -1 && (etQuantitySelector.text.toString()
                            .trim()).toInt() > 1500
                    ) {
                        quantityPicker.value = 1500
                        etQuantitySelector.setText("1500")
                        quantityPicker.value = etQuantitySelector.text.toString().toInt()
                        mlValueOfConversion = 0.0
                        ozValueOfConversion = 0.0
                        errorDialog.showerror(resources.getString(R.string.str_please_enter_quantity_1500_or_below))
                        return false
                    }
                }
            } else {
                if (checkMinimumMLOzValidation(
                        etQuantitySelector.text.toString()
                            .trim() + "." + etDottedSelector.text.toString().trim()
                    )
                ) {
                    return false
                } else {
                    if (isGarnishSelect == -1 && (etQuantitySelector.text.toString()
                            .trim()).toInt() > 50 ||
                        (etDottedSelector.text.toString().trim()).toInt() > 72
                    ) {
                        if (etQuantitySelector.text.toString().trim().toInt() > 50) {
                            quantityPicker.value = 50
                            etQuantitySelector.setText("50")
                            dotPicker.minValue = 0
                            dotPicker.maxValue = 72
                            dotPicker.value = 72
                            dotPicker.displayedValues = seventyTwoValues
                            etDottedSelector.setText("72")
                            mlValueOfConversion = 0.0
                            ozValueOfConversion = 0.0
                            errorDialog.showerror(resources.getString(R.string.str_please_enter_quantity_50_72_or_below))
                            return false
                        }
                        if (etDottedSelector.text.toString().trim().toInt() > 72 &&
                            etQuantitySelector.text.toString().trim().toInt() == 50
                        ) {
                            dotPicker.minValue = 0
                            dotPicker.maxValue = 72
                            dotPicker.displayedValues = seventyTwoValues
                            dotPicker.value = 72
                            etDottedSelector.setText(dotPicker.maxValue.toString())
                            mlValueOfConversion = 0.0
                            ozValueOfConversion = 0.0
                            errorDialog.showerror(resources.getString(R.string.str_please_enter_quantity_50_72_or_below))
                            return false
                        }
                        setDotPickerValues()
                    }
                }
            }
        }
        hideKeyboard(this)
        etQuantitySelector.clearFocus()
        return true
    }

    private fun editTextActionDelete() {
        etQuantitySelector.setOnKeyListener { view, keyCode, keyEvent ->
            if (keyCode == KeyEvent.KEYCODE_DEL) {
                ozValueOfConversion = 0.0
                mlValueOfConversion = 0.0
            }
            false
        }
        etDottedSelector.setOnKeyListener { view, keyCode, keyEvent ->
            if (keyCode == KeyEvent.KEYCODE_DEL) {
                ozValueOfConversion = 0.0
                mlValueOfConversion = 0.0
            }
            false
        }
    }

    private fun editTextActionDone() {
        etQuantitySelector.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                mlSelectionDone()
                true
            } else {
                false
            }
        }

        etDottedSelector.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                ozSelectionDone()
                true
            } else {
                false
            }
        }
    }

    private fun setDotPickerValues() {
        if (etDottedSelector.text.isNotEmpty()) {
            if (etDottedSelector.text.toString() == "0") {
                dotPicker.value = 0
                etDottedSelector.setText("00")
            } else if (etDottedSelector.text.toString() == "1") {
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
        } else {
            dotPicker.value = 0
            etDottedSelector.setText("00")
        }
    }

    private fun editTextKeyPressed() {
        etQuantitySelector.setOnKeyListener { v, keyCode, event ->
            ozValueOfConversion = 0.0
            mlValueOfConversion = 0.0
            false
        }
        etDottedSelector.setOnKeyListener { v, keyCode, event ->
            ozValueOfConversion = 0.0
            mlValueOfConversion = 0.0
            false
        }
    }

    private fun editTextTextChange() {
        etQuantitySelector.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {

            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                mlValueOfConversion = 0.0
                ozValueOfConversion = 0.0
            }

            override fun afterTextChanged(s: Editable?) {

            }
        })
        etDottedSelector.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {

            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                mlValueOfConversion = 0.0
                ozValueOfConversion = 0.0
            }

            override fun afterTextChanged(s: Editable?) {

            }
        })
    }

    fun checkMinimumMLOzValidation(qty: String): Boolean {
        Log.e("TAG", "checkMinimumMLOzValidation: " + isGarnishSelect)
        Log.e("TAG", "checkMinimumMLOzValidation: " + isFromStation)
        Log.e("TAG", "checkMinimumMLOzValidation: " + checkozMlValidation)

        if (!isFromStation && qty.toDouble() < 6 && qty.toDouble() > 0 && isMlSelect && isGarnishSelect != 0) {
            errorDialog.showerror(getString(R.string.minimum_quantity_allowed_in_ml))
            return true
        } else if (!isFromStation && qty.toDouble() < 0.20 && qty.toDouble() > 0 && !isMlSelect && isGarnishSelect != 0) {
            errorDialog.showerror(getString(R.string.minimum_quantity_allowed_in_oz))
            return true
        } else if (qty.toDouble() < 6 && qty.toDouble() > 0 && isMlSelect && checkozMlValidation) {
            errorDialog.showerror(getString(R.string.minimum_quantity_allowed_in_ml))
            return true
        } else if (qty.toDouble() < 0.20 && qty.toDouble() > 0 && !isMlSelect && checkozMlValidation) {
            errorDialog.showerror(getString(R.string.minimum_quantity_allowed_in_oz))
            return true
        }
        return false
    }
}