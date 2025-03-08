package com.app.barsys.activities

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import com.app.barsys.R
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.interfaces.ResponseInterface
import com.app.barsys.models.UserModelUpdate
import com.app.barsys.utils.Commons
import com.app.barsys.utils.Config
import com.app.barsys.utils.Constants
import com.app.barsys.utils.EditTextBackEvent
import com.google.gson.JsonElement

class EnterNameActivity : BaseActivity(), ResponseInterface {

    private lateinit var backBtn: ImageView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_enter_name)

        registerScreenName(javaClass.simpleName)

        val firstNameEt: EditTextBackEvent = findViewById(R.id.firstNameEt)
        val nextTv: TextView = findViewById(R.id.next_tv)
        backBtn = findViewById(R.id.back_btn)

        backBtn.setOnClickListener { finish() }
        val dateOfBirth = intent.getLongExtra("dateOfBirth", 0)

        nextTv.setOnClickListener {
            val fullName = firstNameEt.text.toString()
            if (fullName.isNotEmpty()) {
                val userUpdateModel = UserModelUpdate(fullName, dateOfBirth, "1", "")
                updateUser(this, userUpdateModel, "updateUser")
            } else {
                Commons.showMessage(this, resources.getString(R.string.str_please_enter_name))
            }
        }
    }

    override fun success(jsonElement: JsonElement?, tag: String?) {
        if (tag.equals("updateUser")) {
            val userModelUpdate = UserModelUpdate.getUser(jsonElement!!)
            Config.setPrefString(Constants.userName, userModelUpdate!!.username)
            showToast(resources.getString(R.string.str_user_name_is_registered))

            val preferenceOne = Config.getPrefBoolean(Constants.preferenceOne)
            if (!preferenceOne) {
                val intent = Intent(this, QuestionOneActivity::class.java)
                startActivity(intent)
            } else {
                val intent = Intent(this, HomeActivity::class.java)
                startActivity(intent)
                finishAffinity()
            }
        }
    }
}