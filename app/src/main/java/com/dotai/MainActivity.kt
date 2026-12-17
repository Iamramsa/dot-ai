package com.dotai

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    private lateinit var urlInput: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 48, 40, 32)
        }
        layout.addView(TextView(this).apply { text = "Dot AI"; textSize = 28f })
        layout.addView(TextView(this).apply {
            text = "A small AI companion for whatever you're reading. Share a link here, or enable the floating dot."
            textSize = 15f
            setPadding(0, 12, 0, 24)
        })
        urlInput = EditText(this).apply {
            hint = "Paste or share a webpage URL"
            setText(intent?.getStringExtra(Intent.EXTRA_TEXT) ?: "")
            setSingleLine(true)
        }
        layout.addView(urlInput)
        layout.addView(Button(this).apply {
            text = "Brief this link"
            setOnClickListener { openBrief(urlInput.text.toString().trim()) }
        })
        layout.addView(Button(this).apply {
            text = "Allow floating dot"
            setOnClickListener {
                startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
            }
        })
        layout.addView(Button(this).apply {
            text = "Enable screen-context access"
            setOnClickListener { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
        })
        layout.addView(Button(this).apply {
            text = "Show floating dot"
            setOnClickListener {
                if (Settings.canDrawOverlays(this@MainActivity)) startService(Intent(this@MainActivity, FloatingDotService::class.java))
                else urlInput.error = "Allow floating-window permission first"
            }
        })
        layout.addView(TextView(this).apply {
            text = "\nPrivacy: screen-context access is optional. Dot AI checks visible text only after you tap the bubble; it does not continuously capture screenshots."
            textSize = 12f
        })
        setContentView(layout)
    }

    private fun openBrief(url: String) {
        if (!url.startsWith("https://") && !url.startsWith("http://")) {
            urlInput.error = "Enter a valid http(s) URL"
            return
        }
        startActivity(Intent(this, BriefActivity::class.java).putExtra("url", url))
    }
}
