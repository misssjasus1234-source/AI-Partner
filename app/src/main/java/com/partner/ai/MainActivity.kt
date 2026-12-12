package com.partner.ai

import android.content.Context
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.util.Locale

class MainActivity : AppCompatActivity(), TextToSpeech.OnInitListener {

    private lateinit var avatarWebView: WebView
    private lateinit var statusText: TextView
    private var tts: TextToSpeech? = null
    private var isTtsReady = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tts = TextToSpeech(this, this)

        avatarWebView = findViewById(R.id.avatarWebView)
        statusText = findViewById(R.id.statusText)

        avatarWebView.settings.javaScriptEnabled = true
        avatarWebView.webViewClient = WebViewClient()

        val avatarHtml = """
            <!DOCTYPE html>
            <html>
            <body style="margin:0;background:#111827;color:#fff;display:flex;align-items:center;justify-content:center;height:100vh;font-family:sans-serif;">
                <div style="text-align:center;">
                    <div style="font-size:64px;">🤖</div>
                    <h2>AI Partner 3D Avatar</h2>
                    <p>Lifestyle • Routine • Goals • Schemes</p>
                </div>
            </body>
            </html>
        """.trimIndent()
        avatarWebView.loadDataWithBaseURL(null, avatarHtml, "text/html", "UTF-8", null)

        val prefs = getSharedPreferences("ai_partner_prefs", Context.MODE_PRIVATE)

        findViewById<Button>(R.id.btnRoutine).setOnClickListener {
            val count = prefs.getInt("routine_checks", 0) + 1
            prefs.edit().putInt("routine_checks", count).apply()
            val msg = "Routine Check #$count logged"
            statusText.text = msg
            speak(msg)
        }

        findViewById<Button>(R.id.btnGoals).setOnClickListener {
            val savedGoal = prefs.getInt("goal_progress", 10) + 10
            prefs.edit().putInt("goal_progress", savedGoal).apply()
            val msg = "Goal Progress: $savedGoal%"
            statusText.text = msg
            speak(msg)
        }

        findViewById<Button>(R.id.btnSchemes).setOnClickListener {
            val msg = "Gov Schemes: PM Mudra • Sukanya • PMAY"
            statusText.text = msg
            speak(msg)
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            tts?.language = Locale("en", "IN")
            isTtsReady = true
        }
    }

    private fun speak(text: String) {
        if (isTtsReady) {
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "AI_PARTNER_TTS")
        }
    }

    override fun onDestroy() {
        tts?.stop()
        tts?.shutdown()
        super.onDestroy()
    }
}

