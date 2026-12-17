package com.dotai

import android.app.Activity
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class BriefActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val url = intent.getStringExtra("url")
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(32, 32, 32, 32)
        }
        layout.addView(TextView(this).apply { text = "Quick brief"; textSize = 24f })
        layout.addView(TextView(this).apply {
            text = if (url == null) {
                "I couldn't reliably detect a URL in this app. Use the app's Share button and choose Dot AI, or paste the link."
            } else {
                "Detected link:\n$url\n\nAI briefing is not connected yet. The next build will connect webpage extraction and the AI summary service."
            }
            textSize = 15f
            setPadding(0, 18, 0, 18)
        })
        layout.addView(Button(this).apply { text = "Close"; setOnClickListener { finish() } })
        setContentView(layout)
    }
}
