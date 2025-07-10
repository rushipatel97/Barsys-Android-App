package com.app.barsys.activities

import android.app.AlertDialog
import android.content.DialogInterface
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.KeyEvent
import android.widget.ImageView
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.core.text.isDigitsOnly
import com.app.barsys.R
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.interfaces.ResponseInterface
import com.app.barsys.models.CountryDetailsModel
import com.app.barsys.models.UserModelUpdate
import com.app.barsys.utils.Commons
import com.app.barsys.utils.Config
import com.app.barsys.utils.Config.Companion.hideKeyboard
import com.app.barsys.utils.Constants
import com.app.barsys.utils.EditTextBackEvent
import com.app.barsys.utils.EditTextImeBackListener
import com.google.gson.JsonElement
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class DOBActivity : BaseActivity(), EditTextImeBackListener, ResponseInterface {

    private lateinit var bottomLayout: RelativeLayout
    private var isFromLogin = false
    private var drinking_age = ""
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dobactivity)

        registerScreenName(javaClass.simpleName)

        isFromLogin = intent.getBooleanExtra("isFromLogin", false)

        bottomLayout = findViewById(R.id.bottomLayout)
        val backImageView: ImageView = findViewById(R.id.back_btn)
        val editText1: EditTextBackEvent = findViewById(R.id.editText1)
        val editText2: EditTextBackEvent = findViewById(R.id.editText2)
        val editText3: EditTextBackEvent = findViewById(R.id.editText3)
        val editText4: EditTextBackEvent = findViewById(R.id.editText4)
        val editText5: EditTextBackEvent = findViewById(R.id.editText5)
        val editText6: EditTextBackEvent = findViewById(R.id.editText6)
        val editText7: EditTextBackEvent = findViewById(R.id.editText7)
        val editText8: EditTextBackEvent = findViewById(R.id.editText8)
        val continueTv: TextView = findViewById(R.id.continueTv)

        editText1.isCursorVisible = false
        editText2.isCursorVisible = false
        editText3.isCursorVisible = false
        editText4.isCursorVisible = false
        editText5.isCursorVisible = false
        editText6.isCursorVisible = false
        editText7.isCursorVisible = false
        editText8.isCursorVisible = false


        textWatcher(editText1, editText2, editText1)
        textWatcher(editText2, editText3, editText1)
        textWatcher(editText3, editText4, editText2)
        textWatcher(editText4, editText5, editText3)
        textWatcher(editText5, editText6, editText4)
        textWatcher(editText6, editText7, editText5)
        textWatcher(editText7, editText8, editText6)
        textWatcher(editText8, editText8, editText7)

        editTextBackKeyListener(editText2, editText1)
        editTextBackKeyListener(editText3, editText2)
        editTextBackKeyListener(editText4, editText3)
        editTextBackKeyListener(editText5, editText4)
        editTextBackKeyListener(editText6, editText5)
        editTextBackKeyListener(editText7, editText6)
        editTextBackKeyListener(editText8, editText7)



        backImageView.setOnClickListener { onBackPressed() }

        continueTv.setOnClickListener {
            hideKeyboard(this)

            val view = currentFocus
            view?.clearFocus()

            val editText1Str = editText1.text.toString().trim()
            val editText2Str = editText2.text.toString().trim()
            val editText3Str = editText3.text.toString().trim()
            val editText4Str = editText4.text.toString().trim()
            val editText5Str = editText5.text.toString().trim()
            val editText6Str = editText6.text.toString().trim()
            val editText7Str = editText7.text.toString().trim()
            val editText8Str = editText8.text.toString().trim()

            val finalStr =
                editText1Str + editText2Str + editText3Str + editText4Str + editText5Str + editText6Str + editText7Str + editText8Str

            if (finalStr.length < 8) {
                Commons.showMessage(this, resources.getString(R.string.str_invalid_date))
                return@setOnClickListener
            }

            val dayDate = editText1Str + editText2Str
            val month = editText3Str + editText4Str
            val year = editText5Str + editText6Str + editText7Str + editText8Str
            if (month.toInt() > 12) {
                Commons.showMessage(
                    this,
                    resources.getString(R.string.str_please_enter_valid_month)
                )
                return@setOnClickListener
            }

            val invalid: Boolean = checkForMonth(month, year, dayDate)

            if (invalid) {
                Commons.showMessage(
                    this,
                    resources.getString(R.string.str_please_enter_a_valid_date)
                )
                return@setOnClickListener
            }

            val date =
                "$editText1Str$editText2Str/$editText3Str$editText4Str/$editText5Str$editText6Str$editText7Str$editText8Str"
            if (getAge(date) > 120) {
                Commons.showMessage(
                    this,
                    resources.getString(R.string.str_please_enter_a_valid_year)
                )
                return@setOnClickListener
            }

            if (!isMoreThan25YearsApart(date)) {
                val intent = Intent(this, DobFailActivity::class.java)
                if (!drinking_age.isNullOrEmpty() && drinking_age.isDigitsOnly()) {
                    intent.putExtra("drinking_age", drinking_age)
                } else {
                    intent.putExtra("drinking_age", "25")
                }
                startActivity(intent)
                return@setOnClickListener
            }

            if (!isFromLogin) {
                val phoneNumber = intent.getStringExtra("phoneNumber")
                val dateFormat = SimpleDateFormat("ddMMyyyy", Locale.getDefault())
                val date: Date = dateFormat.parse(finalStr) ?: Date()
                val timeInMillis: Long = date.time
                val userUpdateModel = UserModelUpdate(phoneNumber, timeInMillis, "1")
                updateUser(this, userUpdateModel, "updateUser")
                /* val userModel = UserModel("", "", "", 0, 0)
                 userModel.dateOfBirth = finalStr
                 userModel.phone_number = intent.getStringExtra("phoneNumber")
                 val jsonString = Gson().toJson(userModel)
                 signUpCallv1(this, userModel, "signupApiCall")*/
            }
        }
    }

    private fun editTextBackKeyListener(
        editText: EditTextBackEvent,
        previousEditText: EditTextBackEvent
    ) {
        editText.setOnKeyListener { _, keyCode, event ->
            if (event.action == KeyEvent.ACTION_DOWN && (keyCode == KeyEvent.KEYCODE_DEL || keyCode == KeyEvent.KEYCODE_CLEAR)) {
                if (editText.text!!.isEmpty()) {
                    previousEditText.requestFocus()
                    return@setOnKeyListener true
                }
            }
            false
        }
    }

    private fun getAge(dobString: String): Int {
        var date: Date? = null
        val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        try {
            date = sdf.parse(dobString)
        } catch (e: ParseException) {
            e.printStackTrace()
        }
        if (date == null) return 0
        val dob = Calendar.getInstance()
        val today = Calendar.getInstance()
        dob.time = date
        val year = dob[Calendar.YEAR]
        val month = dob[Calendar.MONTH]
        val day = dob[Calendar.DAY_OF_MONTH]
        dob[year, month + 1] = day
        var age = today[Calendar.YEAR] - dob[Calendar.YEAR]
        if (today[Calendar.DAY_OF_YEAR] < dob[Calendar.DAY_OF_YEAR]) {
            age--
        }
        return age
    }

    fun isMoreThan25YearsApart(dateString: String): Boolean {
        val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        val currentDate = Calendar.getInstance().time
        val parsedDate = dateFormat.parse(dateString)

        if (parsedDate == null) {
            return false
        }

        val calendarCurrent = Calendar.getInstance()
        val calendarParsed = Calendar.getInstance()
        calendarCurrent.time = currentDate
        calendarParsed.time = parsedDate

        val yearDifference = calendarCurrent.get(Calendar.YEAR) - calendarParsed.get(Calendar.YEAR)
        val jsonCountryCodes = Constants.readJsonFromAssets(this, "country_codes.json")
        val countryDetailsList = CountryDetailsModel().getAllCountryDetails(jsonCountryCodes!!)
        val dialUpCode = Config.getPrefString("dialCode")


        if (!dialUpCode.isNullOrEmpty()) {
            drinking_age = countryDetailsList.firstOrNull {
                it.dial_code.lowercase().trim() == dialUpCode.lowercase().trim()
            }?.drinking_age!!

        }
        if (!drinking_age.isNullOrEmpty() && drinking_age.isDigitsOnly()) {
            return if (yearDifference > drinking_age.toInt()) {
                true
            } else if (yearDifference == drinking_age.toInt()) {
                calendarCurrent.add(Calendar.YEAR, -drinking_age.toInt())
                calendarCurrent.timeInMillis > calendarParsed.timeInMillis
            } else {
                false
            }
        } else {
            return if (yearDifference > 25) {
                true
            } else if (yearDifference == 25) {
                calendarCurrent.add(Calendar.YEAR, -25)
                calendarCurrent.timeInMillis > calendarParsed.timeInMillis
            } else {
                false
            }
        }

    }


    private fun textWatcher(
        editText: EditTextBackEvent,
        nextEditText: EditTextBackEvent,
        previousEditText: EditTextBackEvent
    ) {
        editText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence, start: Int, before: Int, count: Int) {
                /* if (count > 0) {
                     nextEditText.requestFocus()
                 } else {
                     previousEditText.requestFocus()
                 }*/
                if (s.isEmpty()) {
                    // If text is empty, move focus to the previous EditText
                    previousEditText.requestFocus()
                    previousEditText.setSelection(previousEditText.text!!.length)
                } else if (s.length > 1) {
                    if (nextEditText.text.toString() != s.toString()) {
                        // Save the new value
                        val newValue = s.subSequence(0, 1)
                        val oldValue = s.get(1)
                        // Remove the new value from the current EditText
                        editText.setText(newValue)
                        // Set the new value in the next EditText
                        nextEditText.setText(oldValue.toString())
                        nextEditText.setSelection(nextEditText.text!!.length)
                        nextEditText.requestFocus()
                        // Move cursor to the end of the text
                    }
                }
            }

            override fun afterTextChanged(s: Editable) {}
        })
    }

    override fun onImeBack(ctrl: EditTextBackEvent?, text: String?) {
        if (text.equals("keyboard", ignoreCase = true)) {
            hideKeyboard(this)
        }

        val view = currentFocus
        view?.clearFocus()
    }

    private fun checkForMonth(month: String, year: String, dayDate: String): Boolean {
        val thirtyOnedays = ArrayList<Int>()
        thirtyOnedays.add(1)
        thirtyOnedays.add(3)
        thirtyOnedays.add(5)
        thirtyOnedays.add(7)
        thirtyOnedays.add(8)
        thirtyOnedays.add(10)
        thirtyOnedays.add(12)
        val thirtyDays = ArrayList<Int>()
        thirtyDays.add(4)
        thirtyDays.add(6)
        thirtyDays.add(9)
        thirtyDays.add(11)
        val mth = month.toInt()
        val yr = year.toInt()
        if (mth == 2 && yr % 4 == 0 && dayDate.toInt() > 29) {
            return true
        } else if (mth == 2 && yr % 4 != 0 && dayDate.toInt() > 28) {
            return true
        } else if (thirtyOnedays.contains(mth) && dayDate.toInt() > 31) {
            return true
        } else if (thirtyDays.contains(mth) && dayDate.toInt() > 30) {
            return true
        }
        return false
    }

    override fun success(jsonElement: JsonElement?, tag: String?) {
        /* if (tag.equals("signupApiCall", ignoreCase = true)) {
             parseLoginSignup(jsonElement, false, "")
         }*/
        if (tag.equals("updateUser", ignoreCase = true)) {
            val userModelUpdate = UserModelUpdate.getUser(jsonElement!!)
            Config.setPrefLong(Constants.userDob, userModelUpdate!!.dateOfBirth)
            showToast(resources.getString(R.string.str_dob_is_registered))

            val intent = Intent(this, EnterNameActivity::class.java)
            intent.putExtra("isFromLogin", false)
            intent.putExtra("dateOfBirth", userModelUpdate.dateOfBirth)
            startActivity(intent)

        }
    }

    override fun onBackPressed() {
        super.onBackPressed()
        val builder = AlertDialog.Builder(this, R.style.CustomAlertDialogStyle)
        builder.setTitle("Alert")
        builder.setMessage("Are you sure you want to Exit?")

        builder.setPositiveButton("Yes") { dialogInterface: DialogInterface, i: Int ->
            dialogInterface.dismiss()
            val intent = Intent(this, LoginActivity::class.java)
            intent.putExtra("isFromLogin", true)
            startActivity(intent)
            finish()
        }

        builder.setNegativeButton("No") { dialogInterface: DialogInterface, i: Int ->
            dialogInterface.dismiss()
        }

        builder.show()
    }
}