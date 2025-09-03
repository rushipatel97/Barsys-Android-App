package com.app.barsys.activities

import android.app.Dialog
import android.content.ContentValues
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.provider.MediaStore
import android.util.Log
import android.view.View
import android.view.Window
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.cardview.widget.CardView
import com.app.barsys.R
import com.app.barsys.application.BarsysApplication
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.interfaces.ResponseInterface
import com.app.barsys.models.UserModelUpdate
import com.app.barsys.services.BluetoothService
import com.app.barsys.utils.Config
import com.app.barsys.utils.Config.Companion.getJsonObject
import com.app.barsys.utils.Constants
import com.app.barsys.utils.Constants.REQUEST_CAMERA_PERMISSION
import com.app.barsys.utils.ImagePickerCustomDialog
import com.bumptech.glide.Glide
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.makeramen.roundedimageview.RoundedImageView
import com.urbanairship.UAirship
import okhttp3.MultipartBody

class YourInfoActivity : BaseActivity(), ResponseInterface {
    lateinit var placerHolderIv: ImageView
    lateinit var profilePictureIv: RoundedImageView
    lateinit var selectImageCardView: CardView
    lateinit var userNameTv: TextView
    lateinit var saveTv: TextView
    lateinit var deleteTv: TextView
    lateinit var firstNameET: EditText
    lateinit var nameET: EditText
    lateinit var phoneNumberET: EditText
    lateinit var emailET: EditText
    private var imageUrl: Uri? = null
    private var cameraImageUri: Uri? = null
    var profileImageString = "none"
    lateinit var imgEditEmail: ImageView
    lateinit var imgEdit: ImageView
    private var isSelectCamera = true
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_your_info)
        init()
        loginApiCallv1(this, Config.getPrefString(Constants.phoneNumber)!!, "loginV1")
        /*setData()*/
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
        nameET.setText(Config.getPrefString(Constants.userName))
        phoneNumberET.isEnabled = false

        saveTv.setOnClickListener {
            if (saveTv.text.equals("Edit")) {
                saveTv.text = "Save"
                selectImageCardView.visibility = View.VISIBLE
                imgEditEmail.visibility = View.VISIBLE
                imgEdit.visibility = View.VISIBLE
                nameET.isEnabled = true
                emailET.isEnabled = true
            } else {
                if (nameET.text.toString().isEmpty()) {
                    showToast(resources.getString(R.string.str_enter_name))
                    return@setOnClickListener
                }
                if (emailET.text.toString().isEmpty()) {
                    showToast(resources.getString(R.string.str_enter_email_address))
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
    }

    private fun uploadUserData() {
        val userName = nameET.text.toString()
        val userModelUpdate =
            UserModelUpdate(
                userName,
                emailET.text.toString(),
                phoneNumberET.text.toString(),
                profileImageString
            )
        val dateOfBirth = Config.getPrefLong(Constants.userDob)
        if (dateOfBirth != 0L) {
            userModelUpdate.is_user_migration_dob_updated = "1"
            userModelUpdate.dateOfBirth = dateOfBirth
        }

        userModelUpdate.is_user_migration_user_name_updated = "1"

        updateuser(this, userModelUpdate, "updateUser")
    }

    private fun init() {
        registerScreenName(javaClass.simpleName)

        val backImg = findViewById<ImageView>(R.id.backImg)
        backImg.setOnClickListener { finish() }
        placerHolderIv = findViewById(R.id.placerHolderIv)
        selectImageCardView = findViewById(R.id.selectImageCardView)
        profilePictureIv = findViewById(R.id.profilePictureIv)
        userNameTv = findViewById(R.id.userNameTv)
        firstNameET = findViewById(R.id.firstNameET)
        nameET = findViewById(R.id.nameET)
        phoneNumberET = findViewById(R.id.phoneNumberET)
        emailET = findViewById(R.id.emailET)
        saveTv = findViewById(R.id.saveTv)
        deleteTv = findViewById(R.id.deleteTv)
        imgEditEmail = findViewById(R.id.imgEditEmail)
        imgEdit = findViewById(R.id.imgEdit)
        nameET.isEnabled = false
        emailET.isEnabled = false
        selectImageCardView.setOnClickListener {
            val customDialog = ImagePickerCustomDialog(this, selectImageCardView)
            customDialog.setCameraClickListener {
                isSelectCamera = true
                if (Constants.isCameraPermissionGranted(this)) {
                    if (Constants.isStoragePermissionGranted(this)) {
                        openCamera()
                    } else {
                        Constants.requestStoragePermission(this)
                    }

                } else {
                    Constants.requestCameraPermission(this)
                }
            }

            customDialog.setGalleryClickListener {
                isSelectCamera = false
                if (Constants.isStoragePermissionGranted(this)) {
                    singleImagePicker.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                } else {
                    Constants.requestStoragePermission(this)
                }
            }
            customDialog.show()


        }
        deleteTv.setOnClickListener {
            openDeleteUserDialog()
        }
    }

    private fun openDeleteUserDialog() {
        val dialog = Dialog(this, R.style.CustomDialogStyle)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(true)
        dialog.setContentView(R.layout.dialog_log_out)

        val logOutTv = dialog.findViewById<TextView>(R.id.logOutTv)
        val noTv = dialog.findViewById<TextView>(R.id.noTv)
        val titleTv = dialog.findViewById<TextView>(R.id.titleTv)
        val subTitleTv = dialog.findViewById<TextView>(R.id.subTitleTv)
        titleTv.visibility = View.VISIBLE
        titleTv.text = "Hey " + Config.getPrefString(Constants.userName) + "!"
        subTitleTv.text = resources.getString(R.string.str_delete_account)
        logOutTv.text = "Delete"


        logOutTv.setOnClickListener {
            dialog.dismiss()
            deleteUser(this, "deleteUser")
        }

        noTv.setOnClickListener {
            dialog.dismiss()
        }

        dialog.show()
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
    private val takePictureLauncher =
        registerForActivityResult(ActivityResultContracts.TakePicture()) { success ->
            if (success) {
                imageUrl = cameraImageUri
                profileImageString = imageUrl!!.path!!
                Glide.with(this).load(imageUrl)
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
                if (isSelectCamera) {
                    openCamera()
                } else {
                    singleImagePicker.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                }

            } else {
                Constants.showSettingsAlertDialog(this, packageName)
            }
        } else if (requestCode == REQUEST_CAMERA_PERMISSION) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                if (Constants.isStoragePermissionGranted(this)) {
                    openCamera()
                } else {
                    Constants.requestStoragePermission(this)
                }
            } else {
                Constants.showSettingsAlertDialog(this, packageName)
            }
        }
    }

    private fun openCamera() {
        val values = ContentValues().apply {
            put(
                MediaStore.Images.Media.DISPLAY_NAME,
                "image_${System.currentTimeMillis()}.jpg"
            )
            put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
        }

        // Insert an empty image into the MediaStore
        contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
            ?.let { uri ->
                cameraImageUri = uri
                takePictureLauncher.launch(uri)
            }
    }


    override fun success(jsonElement: JsonElement?, tag: String?) {
        if (tag.equals("loginV1", ignoreCase = true)) {
            if (!jsonElement?.isJsonNull!!) {
                val user: JsonObject? = getJsonObject(jsonElement.asJsonObject, "user")
                val username: String = Config.getJsonString(user, "username")
                val userImage = Config.getJsonString(user, "userDisplayImage")
                val email: String = Config.getJsonString(user, "email")
                val phone_number = Config.getJsonString(user, "phone_number")
                Config.setPrefString(Constants.userDisplayImage, userImage)
                Config.setPrefString(Constants.phoneNumber, phone_number)
                Config.setPrefString(Constants.userEmail, email)
                Config.setPrefString(Constants.userName, username)
                setData()
            } else {
                showToast("Info not update")
            }
        } else if (tag.equals(Constants.UploadImage, ignoreCase = true)) {
            if (jsonElement is JsonObject) {
                profileImageString =
                    Config.getJsonString(jsonElement.getAsJsonObject(), "ImageUrl")
                uploadUserData()
            }
        } else if (tag.equals("updateUser", ignoreCase = true)) {
            Config.setPrefString(Constants.userDisplayImage, profileImageString)
            Config.setPrefString(Constants.userEmail, emailET.text.toString())
            Config.setPrefString(Constants.userName, nameET.text.toString())
            showToast(resources.getString(R.string.str_update_successfully))

            val airshipNamedUserId = UAirship.shared().contact.namedUserId
            if (!airshipNamedUserId.isNullOrEmpty()) {
                var phoneNumber = Config.getPrefString(Constants.phoneNumber)
                UAirship.shared().contact.editAttributes()
                    .setAttribute("username", nameET.text.toString())
                    .setAttribute("mobile_phone", phoneNumber!!)
                    .setAttribute("email", emailET.text.toString())
                    .apply()
            }
            Log.e("checkNamedUser", "airshipNamedUserId: " + airshipNamedUserId)

        } else if (tag.equals("deleteUser", ignoreCase = true)) {
            BarsysApplication.whichDeviceSelect = -1
            if (BluetoothService.mBindedService != null && BluetoothService.mBindedService!!.btConnect) {
                BluetoothService.mBindedService!!.disconnectble(this)
            }

            Handler().postDelayed(Runnable {
                logout()
            }, 100)
            showToast(resources.getString(R.string.str_delete_successfully))
        }
    }
}