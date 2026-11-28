package com.foldtime.app

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.inputmethod.InputMethodManager
import android.content.Context
import android.widget.*

class MainActivity : Activity() {
    private val blue = Color.rgb(22, 119, 232)
    private lateinit var input: EditText
    private lateinit var status: TextView
    private lateinit var recent: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildUi()
        handleIncoming(intent)
        renderRecent()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIncoming(intent)
    }

    private fun handleIncoming(i: Intent?) {
        if (i?.action == Intent.ACTION_SEND && i.type == "text/plain") {
            val shared = i.getStringExtra(Intent.EXTRA_TEXT)
            if (!shared.isNullOrBlank() && ::input.isInitialized) input.setText(shared.trim())
        }
    }

    private fun buildUi() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(24), dp(22), dp(24), dp(24))
            setBackgroundColor(Color.rgb(247, 249, 252))
        }
        val scroll = ScrollView(this)
        val content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        scroll.addView(content)

        val header = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        val mark = TextView(this).apply {
            text = "▣"; textSize = 25f; gravity = Gravity.CENTER; setTextColor(Color.WHITE)
            background = rounded(blue, 16); layoutParams = LinearLayout.LayoutParams(dp(48), dp(48))
        }
        header.addView(mark)
        val brand = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(12), 0, 0, 0) }
        brand.addView(text("FoldTime", 19f, Color.rgb(25, 35, 50), true))
        brand.addView(text("VIDEO CALLING", 10f, Color.GRAY, true))
        header.addView(brand)
        content.addView(header)

        val title = text("FaceTime", 32f, Color.rgb(22, 31, 46), true)
        val titleParams = LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(38) }
        content.addView(title, titleParams)
        content.addView(text("Join a call with an Apple user", 14f, Color.rgb(105, 116, 132), false))

        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; setPadding(dp(16), dp(16), dp(16), dp(16))
            background = rounded(Color.WHITE, 18)
        }
        val panelParams = LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(26) }
        content.addView(panel, panelParams)
        panel.addView(text("PHONE NUMBER OR FACETIME LINK", 11f, Color.rgb(100, 112, 130), true))
        input = EditText(this).apply {
            hint = "+1 (___) ___-____ or paste link"
            textSize = 15f; setSingleLine(false); minLines = 1; maxLines = 3
            setTextColor(Color.rgb(25, 35, 50)); setHintTextColor(Color.rgb(155, 164, 177))
            setPadding(0, dp(13), 0, dp(10)); background = null
            inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_URI
        }
        panel.addView(input, LinearLayout.LayoutParams(-1, -2))

        val join = Button(this).apply {
            text = "Join FaceTime"; isAllCaps = false; textSize = 16f
            setTextColor(Color.WHITE); background = rounded(blue, 14)
            setOnClickListener { joinCall() }
        }
        val joinParams = LinearLayout.LayoutParams(-1, dp(54)).apply { topMargin = dp(18) }
        content.addView(join, joinParams)

        status = text("Paste an invitation link to join. A phone number alone cannot start an Apple FaceTime call.", 12f, Color.rgb(105, 116, 132), false)
        val statusParams = LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(12) }
        content.addView(status, statusParams)

        val recentTitle = text("Recent links", 19f, Color.rgb(25, 35, 50), true)
        val recentParams = LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(34) }
        content.addView(recentTitle, recentParams)
        recent = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        content.addView(recent)

        val foot = text("FoldTime is an independent launcher and is not affiliated with Apple. Calls are handled by Apple's FaceTime website.", 11f, Color.GRAY, false)
        val footParams = LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(30) }
        content.addView(foot, footParams)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        setContentView(root)
    }

    private fun joinCall() {
        val value = input.text.toString().trim()
        hideKeyboard()
        if (value.isEmpty()) { status.text = "Enter a FaceTime invitation link first."; return }
        val url = extractFaceTimeUrl(value)
        if (url != null) {
            saveRecent(url)
            try {
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).addCategory(Intent.CATEGORY_BROWSABLE)
                intent.setPackage("com.android.chrome")
                startActivity(intent)
                status.text = "Opening FaceTime in Chrome…"
                renderRecent()
            } catch (_: Exception) {
                try { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
                catch (_: Exception) { status.text = "No compatible browser was found. Install or update Chrome." }
            }
            return
        }
        val digits = value.filter { it.isDigit() }
        if (digits.length >= 7) {
            AlertDialog.Builder(this)
                .setTitle("FaceTime invitation required")
                .setMessage("Apple FaceTime cannot call a phone number directly from Android. Ask the iPhone user to open FaceTime, choose Create Link, and send you the invitation link. You can then paste it here.")
                .setPositiveButton("OK", null)
                .show()
        } else {
            status.text = "That doesn't look like a FaceTime link. Paste the full invitation URL."
        }
    }

    private fun extractFaceTimeUrl(raw: String): String? {
        val candidate = Regex("https?://\\S+", RegexOption.IGNORE_CASE).find(raw)?.value
            ?.trimEnd('.', ',', ')', ']', '}', '>', '"', '\'') ?: return null
        return try {
            val uri = Uri.parse(candidate)
            val host = uri.host?.lowercase() ?: return null
            if (uri.scheme in listOf("https", "http") &&
                (host == "facetime.apple.com" || host.endsWith(".facetime.apple.com"))) candidate
            else null
        } catch (_: Exception) { null }
    }

    private fun saveRecent(url: String) {
        val prefs = getSharedPreferences("foldtime", MODE_PRIVATE)
        val list = (prefs.getString("recent", "") ?: "").split("\n").filter { it.isNotBlank() && it != url }
        prefs.edit().putString("recent", (listOf(url) + list).take(5).joinToString("\n")).apply()
    }

    private fun renderRecent() {
        if (!::recent.isInitialized) return
        recent.removeAllViews()
        val list = (getSharedPreferences("foldtime", MODE_PRIVATE).getString("recent", "") ?: "").split("\n").filter { it.isNotBlank() }
        if (list.isEmpty()) {
            recent.addView(text("Your recently used invitation links will appear here.", 13f, Color.GRAY, false))
            return
        }
        list.forEach { link ->
            val row = TextView(this).apply {
                text = "↗  " + link; textSize = 13f; setTextColor(blue); setPadding(dp(12), dp(14), dp(12), dp(14))
                background = rounded(Color.WHITE, 12)
                setOnClickListener { input.setText(link); joinCall() }
            }
            val lp = LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(8) }
            recent.addView(row, lp)
        }
    }

    private fun hideKeyboard() {
        try { (getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager).hideSoftInputFromWindow(input.windowToken, 0) } catch (_: Exception) {}
    }
    private fun text(s: String, size: Float, color: Int, bold: Boolean) = TextView(this).apply {
        text = s; textSize = size; setTextColor(color); if (bold) setTypeface(null, Typeface.BOLD)
    }
    private fun rounded(color: Int, radius: Int) = GradientDrawable().apply { setColor(color); cornerRadius = dp(radius).toFloat() }
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
}
