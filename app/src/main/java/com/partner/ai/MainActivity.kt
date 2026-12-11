package com.partner.ai

import android.content.Context
import android.os.Bundle
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var avatarWebView: WebView
    private lateinit var statusText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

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
            statusText.text = "Routine Check #$count logged"
        }

        findViewById<Button>(R.id.btnGoals).setOnClickListener {
            val savedGoal = prefs.getInt("goal_progress", 10) + 10
            prefs.edit().putInt("goal_progress", savedGoal).apply()
            statusText.text = "Goal Progress: $savedGoal%"
        }

        findViewById<Button>(R.id.btnSchemes).setOnClickListener {
            statusText.text = "Gov Schemes: PM Mudra • Sukanya • PMAY"
        }
    }
}
