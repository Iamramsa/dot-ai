package com.dotai

import android.app.Activity
import android.content.Intent
import android.os.Bundle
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
            text = "Share an article or webpage link to Dot AI for a quick brief."
            textSize = 15f
            setPadding(0, 12, 0, 24)
        })
        urlInput = EditText(this).apply {
            hint = "Paste a webpage URL or share a link"
            setSingleLine(true)
        }
        layout.addView(urlInput)
        layout.addView(Button(this).apply {
            text = "Brief this link"
            setOnClickListener { openBrief(urlInput.text.toString().trim()) }
        })
        layout.addView(TextView(this).apply {
            text = "\nHow to use: In your browser or another app, tap Share and choose Dot AI. You can also paste a link above.\n\nPrivacy: Dot AI only receives the text or link you explicitly share with it. This test build does not request accessibility or floating-window access."
            textSize = 13f
            setPadding(0, 24, 0, 0)
        })
        setContentView(layout)
        urlInput.setText(sharedText(intent))
    }

    private fun sharedText(source: Intent?): String {
        if (source == null) return ""
        return when (source.action) {
            Intent.ACTION_SEND -> source.getStringExtra(Intent.EXTRA_TEXT).orEmpty()
            Intent.ACTION_VIEW -> source.dataString.orEmpty()
            else -> source.getStringExtra(Intent.EXTRA_TEXT).orEmpty()
        }
    }

    private fun openBrief(rawText: String) {
        val url = Regex("https?://[^\\s<>\\\"']+")
            .find(rawText)?.value?.trimEnd('.', ',', ')', ']', '!')
        if (url.isNullOrBlank()) {
            urlInput.error = "Share or enter a valid http(s) webpage link"
            return
        }
        startActivity(Intent(this, BriefActivity::class.java).putExtra("url", url))
    }
}
