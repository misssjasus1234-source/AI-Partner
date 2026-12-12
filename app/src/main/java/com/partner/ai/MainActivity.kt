package com.partner.ai

import android.content.Context
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.webkit.JavascriptInterface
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
    private var currentVoice = "Deep Voice"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tts = TextToSpeech(this, this)

        avatarWebView = findViewById(R.id.avatarWebView)
        statusText = findViewById(R.id.statusText)

        avatarWebView.settings.javaScriptEnabled = true
        avatarWebView.webViewClient = WebViewClient()
        avatarWebView.addJavascriptInterface(AndroidBridge(), "AndroidBridge")

        val avatarHtml = """
            <!DOCTYPE html>
            <html>
            <head>
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <style>
                    body {
                        margin: 0;
                        background: linear-gradient(180deg, #070b19 0%, #111833 100%);
                        color: #ffffff;
                        font-family: sans-serif;
                        display: flex;
                        flex-direction: column;
                        align-items: center;
                        justify-content: center;
                        height: 100vh;
                        text-align: center;
                    }
                    .avatar {
                        font-size: 56px;
                        margin-bottom: 6px;
                    }
                    .title {
                        font-size: 18px;
                        font-weight: bold;
                        letter-spacing: 1px;
                        color: #93c5fd;
                    }
                    .voice-label {
                        font-size: 12px;
                        color: #c4b5fd;
                        margin: 8px 0;
                    }
                    .btn-row {
                        display: flex;
                        gap: 10px;
                        margin-top: 6px;
                    }
                    button {
                        border: 1px solid #6366f1;
                        background: #1e293b;
                        color: #ffffff;
                        padding: 8px 14px;
                        border-radius: 999px;
                        font-size: 12px;
                        font-weight: bold;
                    }
                    button.active-deep {
                        background: #2563eb;
                        border-color: #60a5fa;
                    }
                    button.active-cute {
                        background: #9333ea;
                        border-color: #d8b4fe;
                    }
                </style>
            </head>
            <body>
                <div id="avatarIcon" class="avatar">🕶️</div>
                <div class="title">AI PARTNER</div>
                <div id="voiceStatus" class="voice-label">Voice: Deep Voice</div>
                <div class="btn-row">
                    <button id="btnDeep" class="active-deep" onclick="chooseVoice('Deep Voice')">Deep Voice</button>
                    <button id="btnCute" onclick="chooseVoice('Cute Voice')">Cute Voice</button>
                </div>
                <script>
                    function chooseVoice(mode) {
                        document.getElementById('voiceStatus').innerText = 'Voice: ' + mode;
                        const deepBtn = document.getElementById('btnDeep');
                        const cuteBtn = document.getElementById('btnCute');
                        const avatar = document.getElementById('avatarIcon');

                        deepBtn.className = '';
                        cuteBtn.className = '';

                        if (mode === 'Cute Voice') {
                            cuteBtn.className = 'active-cute';
                            avatar.innerText = '✨';
                        } else {
                            deepBtn.className = 'active-deep';
                            avatar.innerText = '🕶️';
                        }

                        if (window.AndroidBridge) {
                            AndroidBridge.onVoiceSelected(mode);
                        }
                    }
                </script>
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

    inner class AndroidBridge {
        @JavascriptInterface
        fun onVoiceSelected(mode: String) {
            runOnUiThread {
                currentVoice = mode
                applyVoiceSettings()
                statusText.text = "$mode active"
                speak("$mode active")
            }
        }
    }

    private fun applyVoiceSettings() {
        if (currentVoice == "Cute Voice") {
            tts?.setPitch(1.30f)
            tts?.setSpeechRate(1.10f)
        } else {
            tts?.setPitch(0.78f)
            tts?.setSpeechRate(0.92f)
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            tts?.language = Locale("en", "IN")
            applyVoiceSettings()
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
