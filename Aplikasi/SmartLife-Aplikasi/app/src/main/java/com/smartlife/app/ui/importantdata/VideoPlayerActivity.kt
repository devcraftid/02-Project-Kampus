package com.smartlife.app.ui.importantdata

import android.os.Bundle
import android.widget.ImageButton
import android.widget.MediaController
import android.widget.VideoView
import androidx.appcompat.app.AppCompatActivity
import com.smartlife.app.R
import com.smartlife.app.util.VaultFileHelper

class VideoPlayerActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_video_player)

        val videoView = findViewById<VideoView>(R.id.video_view)
        val btnClose = findViewById<ImageButton>(R.id.btn_close)

        btnClose.setOnClickListener {
            finish()
        }

        val fileName = intent.getStringExtra("FILE_NAME")
        if (fileName != null) {
            val file = VaultFileHelper.getVaultFile(this, fileName)
            if (file.exists()) {
                val mediaController = MediaController(this)
                mediaController.setAnchorView(videoView)
                videoView.setMediaController(mediaController)
                videoView.setVideoPath(file.absolutePath)
                videoView.requestFocus()
                videoView.start()
            }
        }
    }
}
