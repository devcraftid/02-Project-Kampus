package com.smartlife.app.ui.importantdata

import android.os.Bundle
import android.widget.ImageButton
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.smartlife.app.R
import com.smartlife.app.util.VaultFileHelper
import com.smartlife.app.util.ZoomableImageView

class ImageViewerActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_image_viewer)

        val ivFullscreen = findViewById<ZoomableImageView>(R.id.iv_fullscreen)
        val btnClose = findViewById<ImageButton>(R.id.btn_close)

        btnClose.setOnClickListener {
            finish()
        }

        val fileName = intent.getStringExtra("FILE_NAME")
        if (fileName != null) {
            val file = VaultFileHelper.getVaultFile(this, fileName)
            if (file.exists()) {
                Glide.with(this).load(file).into(ivFullscreen)
            }
        }
    }
}
