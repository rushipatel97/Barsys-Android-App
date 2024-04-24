package com.app.barsys.activities

import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.text.InputType
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.cardview.widget.CardView
import com.app.barsys.R
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.interfaces.ResponseInterface
import com.app.barsys.models.UserModelUpdate
import com.app.barsys.utils.Config
import com.app.barsys.utils.Constants
import com.bumptech.glide.Glide
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.makeramen.roundedimageview.RoundedImageView
import okhttp3.MultipartBody

class YourInfoActivity : BaseActivity(), ResponseInterface {
    lateinit var placerHolderIv: ImageView
    lateinit var profilePictureIv: RoundedImageView
    lateinit var selectImageCardView: CardView
    lateinit var userNameTv: TextView
    lateinit var saveTv: TextView
    lateinit var firstNameET: EditText
    lateinit var phoneNumberET: EditText
    lateinit var lastNameET: EditText
    lateinit var emailET: EditText
    private var imageUrl: Uri? = null
    var profileImageString = "none"
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_your_info)
        init()
        setData()
    }

    private fun setData() {
        userNameTv.text = Config.getPrefString(Constants.userName)
        val imageString = Config.getPrefString(Constants.userDisplayImage)
        var phoneNumber = Config.getPrefString(Constants.phoneNumber)
        val userEmail = Config.getPrefString(Constants.userEmail)

        if (phoneNumber != null) {
            phoneNumber = phoneNumber.replace("%2B", "")
        }

        if (!imageString.isNullOrEmpty()) {
            placerHolderIv.visibility = View.GONE
            profileImageString = imageString
        }
        Glide.with(this).load(imageString)
            .placeholder(getDrawable(R.drawable.profile_round_bg)).into(profilePictureIv)
        phoneNumberET.setText(phoneNumber)
        emailET.setText(userEmail)
        phoneNumberET.isEnabled = false

        saveTv.setOnClickListener {
            if (emailET.text.toString().isEmpty()) {
                showToast("Enter Email Address")
                return@setOnClickListener
            }
            if (imageUrl != null) {
                val part: MultipartBody.Part = getMultipartFromUri(this, imageUrl!!)!!
                uploadMedia(this, Constants.UploadImage, part)
            } else {
                uploadUserData()
            }
        }
    }

    private fun uploadUserData() {
        val userName = Config.getPrefString(Constants.userName)
        val userModelUpdate =
            UserModelUpdate(userName, emailET.text.toString(), phoneNumberET.text.toString(),profileImageString)
        updateuser(this, userModelUpdate, "updateUser")
    }

    private fun init() {
        val backImg = findViewById<ImageView>(R.id.backImg)
        backImg.setOnClickListener { finish() }
        placerHolderIv = findViewById(R.id.placerHolderIv)
        selectImageCardView = findViewById(R.id.selectImageCardView)
        profilePictureIv = findViewById(R.id.profilePictureIv)
        userNameTv = findViewById(R.id.userNameTv)
        firstNameET = findViewById(R.id.firstNameET)
        lastNameET = findViewById(R.id.lastNameET)
        phoneNumberET = findViewById(R.id.phoneNumberET)
        emailET = findViewById(R.id.emailET)
        saveTv = findViewById(R.id.saveTv)

        selectImageCardView.setOnClickListener {
            if (Constants.isStoragePermissionGranted(this)) {
                singleImagePicker.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
            } else {
                Constants.requestStoragePermission(this)
            }
        }
    }

    private val singleImagePicker =
        registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
            uri?.let {
                imageUrl = uri
                profileImageString = imageUrl!!.path!!
                Glide.with(this).load(uri)
                    .placeholder(resources.getDrawable(R.drawable.profile_round_bg))
                    .into(profilePictureIv)
                placerHolderIv.visibility = View.GONE
            }
        }

    @RequiresApi(Build.VERSION_CODES.M)
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == Constants.STORAGE_PERMISSION_CODE) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                singleImagePicker.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
            } else {
                Constants.showSettingsAlertDialog(this, packageName)
            }
        }
    }

    override fun success(jsonElement: JsonElement?, tag: String?) {
        if (tag.equals(Constants.UploadImage, ignoreCase = true)) {
            if (jsonElement is JsonObject) {
                profileImageString =
                    Config.getJsonString(jsonElement.getAsJsonObject(), "ImageUrl")
                uploadUserData()
            }
        } else if (tag.equals("updateUser", ignoreCase = true)) {
            Config.setPrefString(Constants.userDisplayImage,profileImageString)
            Config.setPrefString(Constants.userEmail,emailET.text.toString())
            showToast("Update Successfully!")
        }
    }
}