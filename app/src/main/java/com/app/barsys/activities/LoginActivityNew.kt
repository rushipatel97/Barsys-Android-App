package com.app.barsys.activities

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.util.Patterns
import android.widget.ImageView
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.appcompat.widget.AppCompatEditText
import com.app.barsys.R
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.interfaces.ResponseInterface
import com.app.barsys.utils.Commons
import com.app.barsys.utils.Config.Companion.hideKeyboard
import com.app.barsys.utils.Constants
import com.app.barsys.utils.Constants.GoogleApiCall
import com.app.barsys.utils.Constants.LoginApiCall
import com.app.barsys.utils.Constants.clientId
import com.app.barsys.utils.Constants.performListener
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.tasks.Task
import com.google.gson.JsonElement
import okhttp3.Call
import okhttp3.Callback
import okhttp3.FormBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import org.json.JSONObject
import java.io.IOException

class LoginActivityNew : BaseActivity(), ResponseInterface {

    private lateinit var bottomLayout: RelativeLayout
    private lateinit var nextTv: TextView
    private lateinit var emailEditText: AppCompatEditText
    private lateinit var passwordEditText: AppCompatEditText
    private lateinit var backBtn: ImageView
    private lateinit var signupRelativeLayout: RelativeLayout
    private lateinit var googleLoginImageView: ImageView
    private lateinit var mGoogleSignInClient: GoogleSignInClient
    private val RCSIGNIN = 2

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login_new)

        bottomLayout = findViewById(R.id.bottomLayout)
        nextTv = findViewById(R.id.nextTv)
        emailEditText = findViewById(R.id.emailEditText)
        passwordEditText = findViewById(R.id.passwordEditText)
        backBtn = findViewById(R.id.back_btn)
        signupRelativeLayout = findViewById(R.id.signupRelativeLayout)
        googleLoginImageView = findViewById(R.id.googleLoginImageView)

        backBtn.setOnClickListener { finish() }

        signupRelativeLayout.setOnClickListener {
            val intent = Intent(this, ForgotPasswordActivity::class.java)
            startActivity(intent)
        }

        nextTv.setOnClickListener {
            if (performListener()) {
                return@setOnClickListener
            }
            val phoneString = emailEditText.text.toString()
            val passwordEditTextStr = passwordEditText.text.toString()

            if (phoneString.isEmpty()) {
                Commons.showMessage(this, resources.getString(R.string.str_please_enter_email_address))
                return@setOnClickListener
            }

            if (!Patterns.EMAIL_ADDRESS.matcher(phoneString).matches()) {
                Commons.showMessage(this, resources.getString(R.string.str_please_enter_valid_email_address))
                return@setOnClickListener
            }

            if (passwordEditTextStr.isEmpty()) {
                Commons.showMessage(this, resources.getString(R.string.str_please_enter_password))
                return@setOnClickListener
            }

            loginApiCall(this, phoneString, passwordEditTextStr, LoginApiCall)
        }

        googleLoginImageView.setOnClickListener {
            signIn()
        }

        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN).requestEmail()
            .requestIdToken(clientId).requestServerAuthCode(clientId).requestEmail().build()
        mGoogleSignInClient = GoogleSignIn.getClient(this, gso)
    }

    override fun success(jsonElement: JsonElement?, tag: String?) {
        if (tag.equals(LoginApiCall, ignoreCase = true)) {
            parseLoginSignup(jsonElement, true, "", true)
            Log.e("getResposen", "success: " + jsonElement)
        } else if (tag.equals(GoogleApiCall, ignoreCase = true)) {
            parseLoginSignupGoogle(jsonElement)
            Log.e("getResposen", "success: " + jsonElement)
        }
    }

    private fun signIn() {
        hideKeyboard(this)
        val view = currentFocus
        view?.clearFocus()
        val signInIntent: Intent = mGoogleSignInClient.signInIntent
        startActivityForResult(signInIntent, RCSIGNIN)
    }

    private fun handleSignInResult(completedTask: Task<GoogleSignInAccount>) {
        try {
            val account = completedTask.getResult(ApiException::class.java)
            if (account != null) {
                val token = requestAccessToken(account)

                googleCallV1(
                    this,
                    account.email!!,
                    account.givenName!!, token, Constants.GoogleApiCall
                )
            }
        } catch (e: ApiException) {
            showToast(e.message)
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        if (requestCode == RCSIGNIN) {
            val task: Task<GoogleSignInAccount> = GoogleSignIn.getSignedInAccountFromIntent(data)
            handleSignInResult(task)
            return
        }
        super.onActivityResult(requestCode, resultCode, data)
    }
}