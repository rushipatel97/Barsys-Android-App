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
import com.app.barsys.utils.EditTextBackEvent
import com.google.gson.JsonElement

class EnterNameActivity : BaseActivity(), ResponseInterface {

    private lateinit var backBtn: ImageView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_enter_name)

        val firstNameEt: EditTextBackEvent = findViewById(R.id.firstNameEt)
        val nextTv: TextView = findViewById(R.id.next_tv)
        backBtn = findViewById(R.id.back_btn)

        backBtn.setOnClickListener { finish() }

        nextTv.setOnClickListener {
            val fullName = firstNameEt.text.toString()
            if (fullName.isNotEmpty()) {
                val userUpdateModel = UserModelUpdate(fullName)
                updateUser(this, userUpdateModel, "updateUser")
            } else {
                Commons.showMessage(this, "Please Enter Name")
            }
        }
    }

    override fun success(jsonElement: JsonElement?, tag: String?) {
        if (tag.equals("updateUser")) {
            val intent = Intent(this, QuestionOneActivity::class.java)
            startActivity(intent)
            finish()
        }
    }
}