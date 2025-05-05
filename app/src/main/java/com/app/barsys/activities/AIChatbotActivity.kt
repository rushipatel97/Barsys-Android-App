package com.app.barsys.activities

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import android.widget.PopupWindow
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.FileProvider
import androidx.core.graphics.drawable.toDrawable
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.app.barsys.ChatBotMessageModel
import com.app.barsys.MessageType
import com.app.barsys.adapter.AIChatSuggestionAdapter
import com.app.barsys.adapter.AiChatbotAdapter
import com.app.barsys.baseclass.BaseActivity.Companion.activity
import com.app.barsys.databinding.ActivityAichatBinding
import com.app.barsys.databinding.FileUploadPopupBinding
import java.io.File
import java.io.InputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AIChatbotActivity : AppCompatActivity() {
    private lateinit var galleryLauncher: ActivityResultLauncher<Intent>
    private lateinit var cameraLauncher: ActivityResultLauncher<Intent>
    private lateinit var fileLauncher: ActivityResultLauncher<Intent>
    private var photoUri: Uri? = null
    private lateinit var binding: ActivityAichatBinding
    private val suggestionList = ArrayList<ChatBotMessageModel>()

    companion object {
        private const val PERMISSION_CODE = 101
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAichatBinding.inflate(layoutInflater)
        setContentView(binding.root)
        onClickListener()
        setSuggestionAdapter()
    }

    private fun onClickListener() {
        requestPermissions()

        galleryLauncher =
            registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
                if (result.resultCode == Activity.RESULT_OK) {
                    photoUri = result.data?.data
                    setImageFromUri(photoUri)
                }
            }

        cameraLauncher =
            registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
                if (result.resultCode == Activity.RESULT_OK) {
                    setImageFromUri(photoUri)
                }
            }

        fileLauncher =
            registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
                if (result.resultCode == Activity.RESULT_OK) {
                    val fileUri = result.data?.data
                    Toast.makeText(
                        this, "File selected: ${fileUri?.lastPathSegment}", Toast.LENGTH_LONG
                    ).show()
                }
            }

        binding.ivSend.setOnClickListener {
            binding.lblTitle.visibility = View.GONE
            binding.ingredientImage.visibility = View.GONE
            binding.ivClose.visibility = View.GONE
            binding.ivAlbums.visibility = View.VISIBLE
            val msg = binding.messageInput.text.toString()
            binding.messageInput.setText("")
            hideKeyboard()
            setChatAdapter(msg)
        }
        binding.ivAlbums.setOnClickListener {
            showUploadOptions()
        }
        binding.ivMenu.setOnClickListener {
            val action = intent.getStringExtra("action")
            if (action == "open_drawer") {
                (activity as? HomeActivity)?.callDrawerMethod()
            }
        }
        binding.ivBack.setOnClickListener {
            finish()
        }
        binding.ivClose.setOnClickListener {
            binding.ingredientImage.setImageDrawable(null)
            binding.ingredientImage.visibility = View.GONE
            binding.ivClose.visibility = View.GONE
            binding.ivAlbums.visibility = View.VISIBLE
        }
    }

    private fun requestPermissions() {
        val permissions = mutableListOf(
            Manifest.permission.READ_EXTERNAL_STORAGE, Manifest.permission.CAMERA
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissions.add(Manifest.permission.READ_MEDIA_IMAGES)
        }

        ActivityCompat.requestPermissions(
            this, permissions.toTypedArray(), PERMISSION_CODE
        )
    }

    private fun pickImageFromGallery() {
        val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        galleryLauncher.launch(intent)
    }

    private fun capturePhoto() {
        val photoFile = createImageFile()
        photoUri = FileProvider.getUriForFile(this, "$packageName.provider", photoFile)
        val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        intent.putExtra(MediaStore.EXTRA_OUTPUT, photoUri)
        cameraLauncher.launch(intent)
    }

    private fun pickFile() {
        val intent = Intent(Intent.ACTION_GET_CONTENT)
        intent.type = "*/*"
        fileLauncher.launch(Intent.createChooser(intent, "Select File"))
    }

    private fun createImageFile(): File {
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val storageDir = getExternalFilesDir(null)
        return File.createTempFile("IMG_${timeStamp}_", ".jpg", storageDir!!)
    }

    private fun setImageFromUri(uri: Uri?) {
        if (uri == null) return
        try {
            val inputStream: InputStream? = contentResolver.openInputStream(uri)
            val bitmap: Bitmap = BitmapFactory.decodeStream(inputStream)
            binding.ingredientImage.setImageBitmap(bitmap)
            binding.ivAlbums.visibility = View.GONE
            binding.ingredientImage.visibility = View.VISIBLE
            binding.ivClose.visibility = View.VISIBLE
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun showUploadOptions() {
        // Inflate popup layout using ViewBinding
        val popupBinding = FileUploadPopupBinding.inflate(layoutInflater)

        // Create and configure the popup window
        val popupWindow = PopupWindow(
            popupBinding.root,
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT,
            true
        )

        popupWindow.isOutsideTouchable = true
        popupWindow.setBackgroundDrawable(Color.TRANSPARENT.toDrawable())

        // Show at specific location on screen
        popupWindow.showAtLocation(
            binding.aiChateditView, Gravity.BOTTOM or Gravity.START, 100, 300
        )

        // Close button listener
        popupBinding.optionPhotos.setOnClickListener {
            pickImageFromGallery()
            popupWindow.dismiss()
        }
        popupBinding.optionCamera.setOnClickListener {
            capturePhoto()
            popupWindow.dismiss()
        }
        popupBinding.optionFiles.setOnClickListener {
            pickFile()
            popupWindow.dismiss()
        }
    }

    private fun setSuggestionAdapter() {
        val suggestionList = ArrayList<String>()
        suggestionList.add("Connect My \nBarsys")
        suggestionList.add("Craft a Drink")
        suggestionList.add("Get \nIngredients")
        suggestionList.add("Explore Drinks")
        suggestionList.add("Host / Plan \nParty")
        binding.rvSuggestion.layoutManager = GridLayoutManager(this, 3) // 2 columns
        val aiChatSuggestionAdapter = AIChatSuggestionAdapter(suggestionList) { clickedText ->
            // Handle suggestion click here
            binding.lblTitle.visibility = View.GONE
            setChatAdapter(clickedText)
        }
        binding.rvSuggestion.adapter = aiChatSuggestionAdapter
    }

    private fun setChatAdapter(userMessage: String) {
        binding.rvSuggestion.adapter = null
        binding.rvSuggestion.visibility = View.GONE
        if (photoUri != null) {
            suggestionList.add(ChatBotMessageModel(userMessage, true, MessageType.TEXT, photoUri))
            photoUri = null
        } else {
            suggestionList.add(ChatBotMessageModel(userMessage, true, MessageType.TEXT))

        }

        binding.rvChat.layoutManager = LinearLayoutManager(this)
        binding.rvChat.adapter = AiChatbotAdapter(suggestionList)
        binding.rvChat.scrollToPosition(suggestionList.size - 1)

        setBotChatAdapter()
    }

    private fun setBotChatAdapter() {
        binding.rvSuggestion.adapter = null
        suggestionList.add(
            ChatBotMessageModel(
                "Based on the image you provided, here’s a list of identifiable spirits and liqueurs, followed by some cocktails you can make using them.",
                false,
                type = MessageType.TEXT, // <-- enum, not a string
            )
        )

        binding.rvChat.layoutManager = LinearLayoutManager(this)
        binding.rvChat.adapter = AiChatbotAdapter(suggestionList)
        binding.rvChat.scrollToPosition(suggestionList.size - 1)
    }
    fun Activity.hideKeyboard() {
        val inputMethodManager = getSystemService(InputMethodManager::class.java)
        currentFocus?.let { view ->
            inputMethodManager.hideSoftInputFromWindow(view.windowToken, 0)
        }
    }
}