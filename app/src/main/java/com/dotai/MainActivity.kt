package com.dotai
import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
class MainActivity:Activity(){
 private lateinit var urlInput:EditText
 override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState)
  val layout=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;setPadding(40,48,40,32)}
  layout.addView(TextView(this).apply{text="Dot AI";textSize=28f})
  layout.addView(TextView(this).apply{text="Free article briefs using your existing ChatGPT app. No API key, paid backend or subscription.";textSize=15f;setPadding(0,12,0,20)})
  urlInput=EditText(this).apply{hint="Paste or share an article URL";setSingleLine(true)};layout.addView(urlInput)
  layout.addView(Button(this).apply{text="Prepare free brief";setOnClickListener{openBrief(urlInput.text.toString().trim())}})
  layout.addView(TextView(this).apply{text="\nHow it works: Dot AI extracts the article on your phone, then shares it with ChatGPT. You review the prompt and tap Send. This uses your existing ChatGPT access; no separate API billing.";textSize=13f;setPadding(0,24,0,0)})
  setContentView(layout);urlInput.setText(sharedText(intent))
 }
 private fun sharedText(source:Intent?):String{if(source==null)return "";return when(source.action){Intent.ACTION_SEND->source.getStringExtra(Intent.EXTRA_TEXT).orEmpty();Intent.ACTION_VIEW->source.dataString.orEmpty();else->source.getStringExtra(Intent.EXTRA_TEXT).orEmpty()}}
 private fun openBrief(raw:String){val url=Regex("https?://[^\\s<>\\\"']+").find(raw)?.value?.trimEnd('.',',',')',']','!')
  if(url.isNullOrBlank()){urlInput.error="Share or enter a valid http(s) article URL";return}
  startActivity(Intent(this,BriefActivity::class.java).putExtra("url",url))
 }
}