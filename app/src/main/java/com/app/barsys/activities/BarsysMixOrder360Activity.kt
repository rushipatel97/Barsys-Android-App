package com.app.barsys.activities

import android.os.Bundle
import android.util.Log
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton
import com.app.barsys.R
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.baseclass.BaseActivity.Companion.activity
import com.app.barsys.interfaces.ResponseInterface
import com.app.barsys.models.ShippingInfoModel
import com.app.barsys.utils.Commons
import com.app.barsys.utils.Config
import com.app.barsys.utils.Config.Companion.getJsonString
import com.app.barsys.utils.Constants
import com.app.barsys.utils.EditTextBackEvent
import com.google.gson.JsonElement


class BarsysMixOrder360Activity : BaseActivity(), ResponseInterface {
    private lateinit var closeBtn: ImageView
    private lateinit var submitBtn: AppCompatButton
    private lateinit var machineIdTv: TextView
    private lateinit var phoneET: EditTextBackEvent
    private lateinit var contactNameET: EditTextBackEvent
    private lateinit var address_line_1ET: EditTextBackEvent
    private lateinit var address_line_2ET: EditTextBackEvent
    private lateinit var cityET: EditTextBackEvent
    private lateinit var stateET: EditTextBackEvent
    private lateinit var countryET: EditTextBackEvent
    private lateinit var zipCodeET: EditTextBackEvent
    private lateinit var emailET: EditTextBackEvent

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.fragment_shipping_information)
        init()
    }

    private fun init() {
        registerScreenName(javaClass.simpleName)

        closeBtn = findViewById(R.id.closeImg)
        machineIdTv = findViewById(R.id.machineIdTv)
        contactNameET = findViewById(R.id.contactPersonNameET)
        address_line_1ET = findViewById(R.id.addressLine1ET)
        address_line_2ET = findViewById(R.id.addressLine2ET)
        cityET = findViewById(R.id.cityLineET)
        stateET = findViewById(R.id.stateLineET)
        countryET = findViewById(R.id.countryLineET)
        zipCodeET = findViewById(R.id.zipCodeLineET)
        emailET = findViewById(R.id.emailLineET)
        phoneET = findViewById(R.id.phoneET)
        submitBtn = findViewById(R.id.submitBtn)

        machineIdTv.text = Config.getPrefString(Constants.deviceName360)
        phoneET.setText(Config.getPrefString(Constants.phoneNumber))
        closeBtn.setOnClickListener {
            finish()
        }
        submitBtn.setOnClickListener {
            if (Constants.performListener()) {
                return@setOnClickListener
            }
            submitClaimMixerInfoFor360()
        }
    }

    private fun submitClaimMixerInfoFor360() {
        val contactName = contactNameET.text.toString().trim()
        val address_line_1 = address_line_1ET.text.toString().trim()
        val address_line_2 = address_line_2ET.text.toString().trim()
        val city = cityET.text.toString().trim()
        val state = stateET.text.toString().trim()
        val country = countryET.text.toString().trim()
        val zip_code = zipCodeET.text.toString().trim()
        val email = emailET.text.toString().trim()
        val phone = phoneET.text.toString().trim()
        if (contactName.isEmpty()) {
            Commons.showMessage(this, getString(R.string.error_contact_name))
        } else if (address_line_1.isEmpty()) {
            Commons.showMessage(this, getString(R.string.error_address))
        } else if (city.isEmpty()) {
            Commons.showMessage(this, getString(R.string.error_city))
        } else if (state.isEmpty()) {
            Commons.showMessage(this, getString(R.string.error_state))
        } else if (country.isEmpty()) {
            Commons.showMessage(this, getString(R.string.error_country))
        } else if (zip_code.isEmpty()) {
            Commons.showMessage(this, getString(R.string.error_zip_code))
        } else if (!Commons.checkZipCode(zip_code)) {
            Commons.showMessage(this, getString(R.string.error_valid_zip_code))
        } else if (email.isEmpty()) {
            Commons.showMessage(this, getString(R.string.error_email))
        } else if (!Commons.isEmail(email)) {
            Commons.showMessage(this, getString(R.string.error_valid_email))
        } else if (phone.isEmpty()) {
            Commons.showMessage(this, getString(R.string.error_phone))
        } else {
            val shippingInfoModel = ShippingInfoModel(
                Config.getPrefString(Constants.deviceName360),
                contactName,
                address_line_1,
                address_line_2.ifEmpty { "" },
                city,
                state,
                zip_code,
                email,
                phone,
                email
            )
            (activity as BaseActivity?)?.submitShippingInformation(
                this,
                shippingInfoModel,
                Constants.ShippingInfoCall
            )
        }
    }

    override fun success(jsonElement: JsonElement?, tag: String?) {
        if (tag.equals(Constants.ShippingInfoCall, ignoreCase = true)) {
            val jsonObject = jsonElement?.asJsonObject
            val message: String = getJsonString(jsonObject, "msg")
//            Commons.showMessage(this, message)
            finishAfterTransition()
        }
    }
}