package com.partner.ai

import android.content.Context
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.webkit.JavascriptInterface
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : AppCompatActivity(), TextToSpeech.OnInitListener {

    private lateinit var avatarWebView: WebView
    private lateinit var statusText: TextView
    private var tts: TextToSpeech? = null
    private var isTtsReady = false
    private var currentVoice = "Deep Voice"
    private var activePartner = "3D BOY"
    private var hourlyAlarmEnabled = true

    private val alarmHandler = Handler(Looper.getMainLooper())
    private var lastAnnouncedHour = ""

    private val hourlyCheckRunnable = object : Runnable {
        override fun run() {
            if (hourlyAlarmEnabled) {
                val currentHour = SimpleDateFormat("HH", Locale.getDefault()).format(Date())
                val formattedTime = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date())
                if (currentHour != lastAnnouncedHour) {
                    lastAnnouncedHour = currentHour
                    val alarmMsg = "Hourly Alarm: $formattedTime — Focus on your work and goals."
                    statusText.text = alarmMsg
                    speak(alarmMsg)
                }
            }
            alarmHandler.postDelayed(this, 60_000L)
        }
    }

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
                        padding: 10px;
                        background: linear-gradient(180deg, #070b19 0%, #111833 100%);
                        color: #ffffff;
                        font-family: sans-serif;
                        box-sizing: border-box;
                    }
                    .header {
                        text-align: center;
                        font-size: 16px;
                        font-weight: bold;
                        letter-spacing: 1px;
                        margin-bottom: 8px;
                        color: #e0e7ff;
                    }
                    .partners {
                        display: flex;
                        gap: 8px;
                        margin-bottom: 8px;
                    }
                    .partner-card {
                        flex: 1;
                        background: #141c3b;
                        border: 1px solid #334155;
                        border-radius: 10px;
                        padding: 8px;
                        text-align: center;
                    }
                    .partner-card.active-boy {
                        border-color: #38bdf8;
                        box-shadow: 0 0 8px rgba(56, 189, 248, 0.35);
                    }
                    .partner-card.active-girl {
                        border-color: #c084fc;
                        box-shadow: 0 0 8px rgba(192, 132, 252, 0.35);
                    }
                    .badge {
                        display: inline-block;
                        font-size: 10px;
                        font-weight: bold;
                        padding: 2px 8px;
                        border-radius: 999px;
                        margin-bottom: 4px;
                    }
                    .boy-badge { background: #0284c7; color: #fff; }
                    .girl-badge { background: #7e22ce; color: #fff; }
                    .sub {
                        font-size: 10px;
                        color: #cbd5e1;
                        line-height: 1.3;
                    }
                    .voice-box {
                        background: #131a36;
                        border: 1px solid #4f46e5;
                        border-radius: 10px;
                        padding: 8px;
                        margin-bottom: 8px;
                        text-align: center;
                    }
                    .voice-title {
                        font-size: 11px;
                        color: #c7d2fe;
                        margin-bottom: 6px;
                    }
                    .row {
                        display: flex;
                        gap: 6px;
                        justify-content: center;
                        flex-wrap: wrap;
                        margin-bottom: 8px;
                    }
                    button {
                        border: 1px solid #6366f1;
                        background: #1e293b;
                        color: #ffffff;
                        padding: 6px 10px;
                        border-radius: 8px;
                        font-size: 11px;
                        font-weight: bold;
                    }
                    button.active-deep {
                        background: #2563eb;
                        border-color: #60a5fa;
                    }
                    button.active-cute {
                        background: #9333ea;
                        border-color: #e9d5ff;
                    }
                    .alarm-box, .workspace-box {
                        background: #191a3b;
                        border: 1px solid #818cf8;
                        border-radius: 10px;
                        padding: 8px;
                        margin-bottom: 8px;
                    }
                    .alarm-head, .ws-title {
                        display: flex;
                        justify-content: space-between;
                        align-items: center;
                        font-size: 11px;
                        font-weight: bold;
                        color: #ddd6fe;
                        margin-bottom: 4px;
                    }
                    .order-text, .ws-saved, .reply-text {
                        font-size: 10px;
                        color: #f8fafc;
                        line-height: 1.35;
                        margin-bottom: 6px;
                    }
                    input {
                        width: 100%;
                        box-sizing: border-box;
                        padding: 6px 8px;
                        border-radius: 8px;
                        border: 1px solid #475569;
                        background: #0f172a;
                        color: #ffffff;
                        font-size: 11px;
                        margin-bottom: 6px;
                    }
                </style>
            </head>
            <body>
                <div class="header">AI PARTNER</div>

                <div class="partners">
                    <div id="cardBoy" class="partner-card active-boy" onclick="selectPartner('3D BOY')">
                        <div style="font-size:24px;">🧑🏽‍🦱</div>
                        <div><span class="badge boy-badge">3D BOY</span></div>
                        <div class="sub">Order: Ready for work!<br>Focus 100%</div>
                    </div>
                    <div id="cardGirl" class="partner-card" onclick="selectPartner('3D GIRL')">
                        <div style="font-size:24px;">👩🏽‍💼</div>
                        <div><span class="badge girl-badge">3D GIRL</span></div>
                        <div class="sub">Status: Partner Sync<br>Active</div>
                    </div>
                </div>

                <div class="voice-box">
                    <div id="voiceLabel" class="voice-title">Voice: Status Indicator (Deep Voice)</div>
                    <div class="row" style="margin-bottom:0;">
                        <button id="btnDeep" class="active-deep" onclick="chooseVoice('Deep Voice')">Deep Voice</button>
                        <button id="btnCute" onclick="chooseVoice('Cute Voice')">Cute Voice</button>
                    </div>
                </div>

                <div class="alarm-box">
                    <div class="alarm-head">
                        <span>Hourly Alarm & Orders</span>
                        <button id="btnAlarm" onclick="toggleAlarm()">Alarm: ON</button>
                    </div>
                    <div class="order-text">CURRENT ORDER: 10:00 AM - WORK TIME! Focus 100% on inventions & progress.</div>
                </div>

                <div class="row">
                    <button onclick="openModule('Inventions & Ideas')">Inventions & Ideas</button>
                    <button onclick="openModule('Goal Investor & Savings')">Goal Investor</button>
                    <button onclick="openModule('Style & Skincare')">Style & Skincare</button>
                    <button onclick="openModule('Govt Schemes Guide')">Schemes Guide</button>
                    <button onclick="openModule('Trip & Pro Mode')">Trip & Pro</button>
                </div>

                <div class="workspace-box">
                    <div id="wsTitle" class="ws-title">Module: Inventions & Ideas</div>
                    <div id="wsSaved" class="ws-saved">Saved Note: None yet</div>
                    <input id="wsInput" type="text" placeholder="Write note or ask AI Partner..." />
                    <div class="row" style="justify-content:flex-start; margin-bottom:6px;">
                        <button onclick="saveModuleNote()">Save Note</button>
                        <button onclick="askPartner()">Ask Partner</button>
                        <button onclick="readSummary()">Briefing</button>
                        <button onclick="resetAllData()">Reset</button>
                    </div>
                    <div id="partnerReply" class="reply-text">Partner Ready: Select a module, save a note, or ask for a focus check.</div>
                </div>

                <script>
                    let currentModule = 'Inventions & Ideas';

                    function selectPartner(name) {
                        document.getElementById('cardBoy').className = 'partner-card';
                        document.getElementById('cardGirl').className = 'partner-card';
                        if (name === '3D BOY') {
                            document.getElementById('cardBoy').className = 'partner-card active-boy';
                        } else {
                            document.getElementById('cardGirl').className = 'partner-card active-girl';
                        }
                        if (window.AndroidBridge) {
                            AndroidBridge.onPartnerChanged(name);
                        }
                    }

                    function chooseVoice(mode) {
                        document.getElementById('voiceLabel').innerText = 'Voice: Status Indicator (' + mode + ')';
                        document.getElementById('btnDeep').className = '';
                        document.getElementById('btnCute').className = '';
                        if (mode === 'Cute Voice') {
                            document.getElementById('btnCute').className = 'active-cute';
                        } else {
                            document.getElementById('btnDeep').className = 'active-deep';
                        }
                        if (window.AndroidBridge) {
                            AndroidBridge.onVoiceSelected(mode);
                        }
                    }

                    function toggleAlarm() {
                        if (window.AndroidBridge) {
                            AndroidBridge.onToggleHourlyAlarm();
                        }
                    }

                    function updateAlarmButton(isOn) {
                        document.getElementById('btnAlarm').innerText = isOn ? 'Alarm: ON' : 'Alarm: OFF';
                    }

                    function openModule(moduleName) {
                        currentModule = moduleName;
                        document.getElementById('wsTitle').innerText = 'Module: ' + moduleName;
                        if (window.AndroidBridge) {
                            AndroidBridge.onModuleOpened(moduleName);
                        }
                    }

                    function setSavedNoteDisplay(noteText) {
                        document.getElementById('wsSaved').innerText = 'Saved Note: ' + (noteText && noteText.length > 0 ? noteText : 'None yet');
                    }

                    function setPartnerReply(replyText) {
                        document.getElementById('partnerReply').innerText = replyText;
                    }

                    function saveModuleNote() {
                        const val = document.getElementById('wsInput').value;
                        if (window.AndroidBridge) {
                            AndroidBridge.onSaveModuleNote(currentModule, val);
                        }
                    }

                    function askPartner() {
                        const val = document.getElementById('wsInput').value;
                        if (window.AndroidBridge) {
                            AndroidBridge.onAskPartner(currentModule, val);
                        }
                    }

                    function readSummary() {
                        if (window.AndroidBridge) {
                            AndroidBridge.onReadSummary();
                        }
                    }

                    function resetAllData() {
                        if (window.AndroidBridge) {
                            AndroidBridge.onResetAllData();
                        }
                    }
                </script>
            </body>
            </html>
        """.trimIndent()

        avatarWebView.loadDataWithBaseURL(null, avatarHtml, "text/html", "UTF-8", null)

        val prefs = getSharedPreferences("ai_partner_prefs", Context.MODE_PRIVATE)
        hourlyAlarmEnabled = prefs.getBoolean("hourly_alarm_enabled", true)
        avatarWebView.postDelayed({
            avatarWebView.evaluateJavascript("updateAlarmButton($hourlyAlarmEnabled)", null)
        }, 400L)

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

        alarmHandler.post(hourlyCheckRunnable)
    }

    private fun escapeJs(raw: String): String {
        return raw.replace("\\", "\\\\").replace("'", "\\'").replace("\n", " ")
    }

    private fun buildPartnerResponse(moduleName: String, promptText: String): String {
        val cleanPrompt = promptText.trim().lowercase(Locale.getDefault())
        val prefix = if (activePartner == "3D GIRL") "Partner Sync:" else "Focus Order:"
        return when {
            cleanPrompt.isEmpty() -> "$prefix Stay locked on $moduleName. One clear step at a time."
            cleanPrompt.contains("goal") || cleanPrompt.contains("save") || cleanPrompt.contains("money") ->
                "$prefix Track your target in $moduleName and keep consistent weekly progress."
            cleanPrompt.contains("style") || cleanPrompt.contains("skin") || cleanPrompt.contains("hair") ->
                "$prefix Clean grooming, neat outfit fit, and steady daily care build sharp confidence."
            cleanPrompt.contains("scheme") || cleanPrompt.contains("form") || cleanPrompt.contains("gov") ->
                "$prefix Keep ID documents, bank details, and eligibility checks ready before filling $moduleName."
            cleanPrompt.contains("trip") || cleanPrompt.contains("travel") || cleanPrompt.contains("pro") ->
                "$prefix Plan checkpoints early, pack essentials light, and keep pro mode distraction-free."
            else -> "$prefix For $moduleName regarding '${promptText.trim()}', break it into action step one and execute now."
        }
    }

    inner class AndroidBridge {
        @JavascriptInterface
        fun onPartnerChanged(partner: String) {
            runOnUiThread {
                activePartner = partner
                val msg = "$partner active. Ready for work!"
                statusText.text = msg
                avatarWebView.evaluateJavascript("setPartnerReply('${escapeJs(msg)}')", null)
                speak(msg)
            }
        }

        @JavascriptInterface
        fun onVoiceSelected(mode: String) {
            runOnUiThread {
                currentVoice = mode
                applyVoiceSettings()
                val msg = "$mode active"
                statusText.text = msg
                avatarWebView.evaluateJavascript("setPartnerReply('${escapeJs(msg)}')", null)
                speak(msg)
            }
        }

        @JavascriptInterface
        fun onToggleHourlyAlarm() {
            runOnUiThread {
                val prefs = getSharedPreferences("ai_partner_prefs", Context.MODE_PRIVATE)
                hourlyAlarmEnabled = !hourlyAlarmEnabled
                prefs.edit().putBoolean("hourly_alarm_enabled", hourlyAlarmEnabled).apply()
                avatarWebView.evaluateJavascript("updateAlarmButton($hourlyAlarmEnabled)", null)
                val msg = if (hourlyAlarmEnabled) "Hourly alarm enabled" else "Hourly alarm paused"
                statusText.text = msg
                speak(msg)
            }
        }

        @JavascriptInterface
        fun onModuleOpened(moduleName: String) {
            runOnUiThread {
                val prefs = getSharedPreferences("ai_partner_prefs", Context.MODE_PRIVATE)
                val savedNote = prefs.getString("note_$moduleName", "") ?: ""
                val safeNote = escapeJs(savedNote)
                avatarWebView.evaluateJavascript("setSavedNoteDisplay('$safeNote')", null)
                val msg = if (savedNote.isNotEmpty()) {
                    "$moduleName opened. Saved: $savedNote"
                } else {
                    "$moduleName opened"
                }
                statusText.text = msg
                speak(msg)
            }
        }

        @JavascriptInterface
        fun onSaveModuleNote(moduleName: String, note: String) {
            runOnUiThread {
                val cleaned = note.trim()
                val prefs = getSharedPreferences("ai_partner_prefs", Context.MODE_PRIVATE)
                prefs.edit().putString("note_$moduleName", cleaned).apply()
                val safeNote = escapeJs(cleaned)
                avatarWebView.evaluateJavascript("setSavedNoteDisplay('$safeNote')", null)
                val msg = if (cleaned.isNotEmpty()) {
                    "Saved in $moduleName: $cleaned"
                } else {
                    "Cleared note in $moduleName"
                }
                statusText.text = msg
                avatarWebView.evaluateJavascript("setPartnerReply('${escapeJs(msg)}')", null)
                speak(msg)
            }
        }

        @JavascriptInterface
        fun onAskPartner(moduleName: String, prompt: String) {
            runOnUiThread {
                val reply = buildPartnerResponse(moduleName, prompt)
                statusText.text = reply
                avatarWebView.evaluateJavascript("setPartnerReply('${escapeJs(reply)}')", null)
                speak(reply)
            }
        }

        @JavascriptInterface
        fun onReadSummary() {
            runOnUiThread {
                val prefs = getSharedPreferences("ai_partner_prefs", Context.MODE_PRIVATE)
                val routines = prefs.getInt("routine_checks", 0)
                val goal = prefs.getInt("goal_progress", 10)
                val alarmState = if (hourlyAlarmEnabled) "ON" else "OFF"
                val summary = "Partner $activePartner, $currentVoice, Alarm $alarmState, Routines $routines, Goal $goal percent."
                statusText.text = summary
                avatarWebView.evaluateJavascript("setPartnerReply('${escapeJs(summary)}')", null)
                speak(summary)
            }
        }

        @JavascriptInterface
        fun onResetAllData() {
            runOnUiThread {
                val prefs = getSharedPreferences("ai_partner_prefs", Context.MODE_PRIVATE)
                prefs.edit().clear().apply()
                hourlyAlarmEnabled = true
                avatarWebView.evaluateJavascript("updateAlarmButton(true)", null)
                avatarWebView.evaluateJavascript("setSavedNoteDisplay('')", null)
                val msg = "All saved app data reset."
                statusText.text = msg
                avatarWebView.evaluateJavascript("setPartnerReply('${escapeJs(msg)}')", null)
                speak(msg)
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
        alarmHandler.removeCallbacks(hourlyCheckRunnable)
        tts?.stop()
        tts?.shutdown()
        super.onDestroy()
    }
}
