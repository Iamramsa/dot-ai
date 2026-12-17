package com.dotai
import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.ScrollView
import android.widget.TextView
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.Executors
class BriefActivity:Activity(){
 private val executor=Executors.newSingleThreadExecutor()
 private lateinit var content:TextView
 private lateinit var shareButton:Button
 private var shareText:String?=null
 override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);val url=intent.getStringExtra("url").orEmpty()
  val layout=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;setPadding(28,32,28,24)}
  layout.addView(TextView(this).apply{text="Prepare your brief";textSize=25f})
  layout.addView(TextView(this).apply{text=url;textSize=11f;setPadding(0,10,0,14)})
  val scroll=ScrollView(this);content=TextView(this).apply{textSize=16f;text="Fetching article on your phone…";setPadding(0,8,0,24)};scroll.addView(content)
  layout.addView(scroll,LinearLayout.LayoutParams(-1,0,1f))
  shareButton=Button(this).apply{text="Share with ChatGPT";isEnabled=false;setOnClickListener{shareWithChatGPT()}};layout.addView(shareButton)
  layout.addView(Button(this).apply{text="Close";setOnClickListener{finish()}});setContentView(layout)
  if(url.isBlank())content.text="No webpage URL was received." else fetchArticle(url)
 }
 private fun fetchArticle(rawUrl:String){executor.execute{var connection:HttpURLConnection?=null;try{
  val parsed=URL(rawUrl);if(parsed.protocol!="https"&&parsed.protocol!="http")throw IllegalArgumentException("Only public http(s) links are supported.")
  connection=parsed.openConnection() as HttpURLConnection;connection.instanceFollowRedirects=true;connection.connectTimeout=12000;connection.readTimeout=20000
  connection.setRequestProperty("User-Agent","Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 Chrome/120 Mobile Safari/537.36");connection.setRequestProperty("Accept","text/html,application/xhtml+xml")
  val code=connection.responseCode;if(code !in 200..299)throw IllegalStateException("The website returned HTTP $code.")
  val type=connection.contentType.orEmpty();if(!type.contains("html"))throw IllegalStateException("This link did not return an HTML article page.")
  val html=connection.inputStream.bufferedReader().use{it.readText().take(1500000)}
  val title=Regex("(?is)<title[^>]*>(.*?)</title>").find(html)?.groupValues?.get(1)?.replace(Regex("<[^>]+>")," ")?.trim().orEmpty()
  val article=Regex("(?is)<(article|main)\\b[^>]*>(.*?)</\\1>").find(html)?.groupValues?.get(2)?:html
  val text=article.replace(Regex("(?is)<(script|style|noscript|svg|nav|footer|header|form)[^>]*>.*?</\\1>")," ")
   .replace(Regex("(?i)<br\\s*/?>|</p>|</div>|</h[1-6]>"),"\n")
   .replace(Regex("<[^>]+>")," ").replace("&nbsp;"," ").replace("&amp;","&").replace("&quot;","\"").replace("&#39;","'").replace("&lt;","<").replace("&gt;",">")
   .replace(Regex("[ \\t\\r]+")," ").replace(Regex("\\n\\s*"),"\n").replace(Regex("\\n{3,}"),"\n\n").trim()
  if(text.length<400)throw IllegalStateException("Not enough readable article text. This site may require login or block article extraction.")
  val clipped=text.take(14000)
  val prompt="Please create a concise, useful brief of this article.\n\nIN ONE LINE: the main thesis.\nTHE BRIEF: 3-5 key points.\nWHY IT MATTERS: implications and context.\nCAVEAT: uncertainty or missing context.\n\nDo not invent facts; distinguish the article's claims from verified facts.\n\nARTICLE TITLE: "+title+"\nSOURCE: "+rawUrl+"\n\nARTICLE TEXT:\n"+clipped
  shareText=prompt
  runOnUiThread{content.text="Article extracted successfully.\n\n"+(if(title.isBlank())"Ready to send to ChatGPT." else title)+"\n\n"+text.take(650)+"…\n\nTap below, choose ChatGPT in the share sheet, then tap Send.";shareButton.isEnabled=true}
 }catch(e:Exception){runOnUiThread{content.text="Couldn't extract this article.\n\n"+(e.message?:"Please try another public article link.")+"\n\nSome sites block automatic reading or require a login."}}finally{connection?.disconnect()}}}
 private fun shareWithChatGPT(){val payload=shareText?:return;val send=Intent(Intent.ACTION_SEND).apply{type="text/plain";putExtra(Intent.EXTRA_TEXT,payload)};startActivity(Intent.createChooser(send,"Send article to ChatGPT"))}
 override fun onDestroy(){executor.shutdownNow();super.onDestroy()}
}