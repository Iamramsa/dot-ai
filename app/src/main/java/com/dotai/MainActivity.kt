package com.dotai
import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.text.InputType
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
class MainActivity : Activity() {
 private lateinit var urlInput: EditText
 private lateinit var endpointInput: EditText
 override fun onCreate(savedInstanceState: Bundle?) {
  super.onCreate(savedInstanceState)
  val prefs=getSharedPreferences("dotai",MODE_PRIVATE)
  val layout=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL;setPadding(40,48,40,32) }
  layout.addView(TextView(this).apply { text="Dot AI";textSize=28f })
  layout.addView(TextView(this).apply { text="Share an article or webpage link to get a quick AI brief.";textSize=15f;setPadding(0,12,0,18) })
  urlInput=EditText(this).apply { hint="Paste a webpage URL or share a link";setSingleLine(true) };layout.addView(urlInput)
  endpointInput=EditText(this).apply { hint="AI service URL";setSingleLine(true);inputType=InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_URI;setText(prefs.getString("endpoint","")) };layout.addView(endpointInput)
  layout.addView(Button(this).apply { text="Save AI service URL";setOnClickListener { val e=endpointInput.text.toString().trim();if(e.startsWith("https://")){prefs.edit().putString("endpoint",e).apply();endpointInput.error=null}else endpointInput.error="Enter a secure https:// service URL" } })
  layout.addView(Button(this).apply { text="Brief this link";setOnClickListener { openBrief(urlInput.text.toString().trim()) } })
  layout.addView(TextView(this).apply { text="\nHow to use: tap Share in your browser and choose Dot AI, or paste a link above.\n\nPrivacy: only the link you share and its readable webpage text are sent to your configured AI service. Your AI key stays on the server, not on your phone.";textSize=13f;setPadding(0,20,0,0) })
  setContentView(layout);urlInput.setText(sharedText(intent))
 }
 private fun sharedText(source:Intent?):String { if(source==null)return "";return when(source.action){Intent.ACTION_SEND->source.getStringExtra(Intent.EXTRA_TEXT).orEmpty();Intent.ACTION_VIEW->source.dataString.orEmpty();else->source.getStringExtra(Intent.EXTRA_TEXT).orEmpty()} }
 private fun openBrief(raw:String) {
  val url=Regex("https?://[^\\s<>\\\"']+").find(raw)?.value?.trimEnd('.',',',')',']','!')
  if(url.isNullOrBlank()){urlInput.error="Enter or share a valid webpage URL";return}
  val endpoint=endpointInput.text.toString().trim()
  if(!endpoint.startsWith("https://")){endpointInput.error="Set up the AI service URL first";return}
  getSharedPreferences("dotai",MODE_PRIVATE).edit().putString("endpoint",endpoint).apply()
  startActivity(Intent(this,BriefActivity::class.java).putExtra("url",url).putExtra("endpoint",endpoint))
 }
}