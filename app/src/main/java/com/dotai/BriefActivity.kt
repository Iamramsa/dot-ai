package com.dotai
import android.app.Activity
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.nio.charset.StandardCharsets
import java.util.concurrent.Executors
class BriefActivity:Activity(){
 private val executor=Executors.newSingleThreadExecutor()
 private lateinit var content:TextView
 override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);val url=intent.getStringExtra("url").orEmpty();val endpoint=intent.getStringExtra("endpoint").orEmpty()
  val layout=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;setPadding(28,32,28,24)}
  layout.addView(TextView(this).apply{text="Dot AI brief";textSize=25f})
  layout.addView(TextView(this).apply{text=url;textSize=11f;setPadding(0,10,0,14)})
  val scroll=ScrollView(this);content=TextView(this).apply{textSize=16f;setTextIsSelectable(true);text="Reading the page and preparing your brief…";setPadding(0,8,0,24)};scroll.addView(content)
  layout.addView(scroll,LinearLayout.LayoutParams(-1,0,1f));layout.addView(Button(this).apply{text="Close";setOnClickListener{finish()}});setContentView(layout)
  if(url.isBlank()||endpoint.isBlank())content.text="Missing webpage link or AI service URL. Configure the service URL in Dot AI." else requestBrief(endpoint,url)
 }
 private fun requestBrief(endpoint:String,articleUrl:String){executor.execute{var c:HttpURLConnection?=null;try{
  c=URL(endpoint).openConnection() as HttpURLConnection;c.requestMethod="POST";c.connectTimeout=15000;c.readTimeout=90000;c.doOutput=true;c.setRequestProperty("Content-Type","application/json; charset=utf-8");c.setRequestProperty("Accept","application/json")
  c.outputStream.use{it.write(JSONObject().put("url",articleUrl).toString().toByteArray(StandardCharsets.UTF_8))}
  val code=c.responseCode;val stream=if(code in 200..299)c.inputStream else c.errorStream;val raw=stream?.bufferedReader()?.use{it.readText()}.orEmpty();val json=JSONObject(raw)
  if(code !in 200..299)throw IllegalStateException(json.optString("error","AI service error ($code)"))
  val summary=json.optString("summary");if(summary.isBlank())throw IllegalStateException("AI returned an empty brief.")
  runOnUiThread{content.text=json.optString("title","Quick brief")+"\n\n"+summary}
 }catch(e:Exception){runOnUiThread{content.text="Couldn't create the brief.\n\n"+(e.message?: "Please try again.")+"\n\nCheck your connection and AI service URL."}}finally{c?.disconnect()}}}
 override fun onDestroy(){executor.shutdownNow();super.onDestroy()}
}