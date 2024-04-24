package com.app.barsys.activities

import android.net.Uri
import android.os.Bundle
import android.widget.ImageView
import android.widget.MediaController
import android.widget.VideoView
import com.app.barsys.R
import com.app.barsys.baseclass.BaseActivity

class VideoViewActivity : BaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_video_view)
        val backImg = findViewById<ImageView>(R.id.backImg)
        backImg.setOnClickListener { finish() }
        val videoView: VideoView = findViewById(R.id.videoView)
        val url = intent.getStringExtra("url")
        val video = Uri.parse(url)
        videoView.setMediaController(MediaController(this))
        videoView.setVideoURI(video)
        videoView.requestFocus()
        videoView.start()
    }
}