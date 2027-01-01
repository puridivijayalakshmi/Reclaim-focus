package com.reclaim.focus

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.os.CountDownTimer
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private var timer: CountDownTimer? = null
    private var running = false
    private var remainingMs = 25 * 60 * 1000L

    private lateinit var timerText: TextView
    private lateinit var startBtn: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val prefs = getSharedPreferences(FocusAccessibilityService.PREFS_NAME, Context.MODE_PRIVATE)

        val scroll = ScrollView(this).apply {
            setBackgroundColor(Color.parseColor("#0B0F19"))
        }

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 72, 48, 72)
        }

        val title = TextView(this).apply {
            text = "Reclaim Focus"
            textSize = 26f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }
        root.addView(title)

        val subtitle = TextView(this).apply {
            text = "Native Study Timer & Shorts/Reels Blocker"
            textSize = 13f
            setTextColor(Color.parseColor("#94A3B8"))
            gravity = Gravity.CENTER
            setPadding(0, 8, 0, 40)
        }
        root.addView(subtitle)

        timerText = TextView(this).apply {
            text = formatMs(remainingMs)
            textSize = 54f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor("#22D3EE"))
            gravity = Gravity.CENTER
            setPadding(0, 32, 0, 32)
        }
        root.addView(timerText)

        startBtn = Button(this).apply {
            text = "Start 25m Focus"
            setBackgroundColor(Color.parseColor("#6366F1"))
            setTextColor(Color.WHITE)
            setOnClickListener {
                if (running) pauseTimer() else startTimer()
            }
        }
        root.addView(startBtn)

        val resetBtn = Button(this).apply {
            text = "Reset Timer"
            setTextColor(Color.parseColor("#CBD5E1"))
            setBackgroundColor(Color.parseColor("#131A2B"))
            setOnClickListener { resetTimer() }
        }
        val resetParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { topMargin = 16 }
        root.addView(resetBtn, resetParams)

        val sectionTitle = TextView(this).apply {
            text = "Blocker Shields"
            textSize = 17f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.WHITE)
            setPadding(0, 56, 0, 20)
        }
        root.addView(sectionTitle)

        val shortsSwitch = Switch(this).apply {
            text = "Block YouTube Shorts"
            setTextColor(Color.WHITE)
            textSize = 15f
            isChecked = prefs.getBoolean(FocusAccessibilityService.KEY_BLOCK_SHORTS, true)
            setPadding(0, 16, 0, 16)
            setOnCheckedChangeListener { _, isChecked ->
                prefs.edit().putBoolean(FocusAccessibilityService.KEY_BLOCK_SHORTS, isChecked).apply()
            }
        }
        root.addView(shortsSwitch)

        val reelsSwitch = Switch(this).apply {
            text = "Block Instagram Reels"
            setTextColor(Color.WHITE)
            textSize = 15f
            isChecked = prefs.getBoolean(FocusAccessibilityService.KEY_BLOCK_REELS, true)
            setPadding(0, 16, 0, 16)
            setOnCheckedChangeListener { _, isChecked ->
                prefs.edit().putBoolean(FocusAccessibilityService.KEY_BLOCK_REELS, isChecked).apply()
            }
        }
        root.addView(reelsSwitch)

        val studyModeSwitch = Switch(this).apply {
            text = "YouTube Study Mode (allowlist only)"
            setTextColor(Color.WHITE)
            textSize = 15f
            isChecked = prefs.getBoolean(FocusAccessibilityService.KEY_YT_STUDY_MODE, false)
            setPadding(0, 16, 0, 16)
            setOnCheckedChangeListener { _, isChecked ->
                prefs.edit().putBoolean(FocusAccessibilityService.KEY_YT_STUDY_MODE, isChecked).apply()
            }
        }
        root.addView(studyModeSwitch)

        val channelsLabel = TextView(this).apply {
            text = "Allowed YouTube channels (comma-separated):"
            textSize = 13f
            setTextColor(Color.parseColor("#94A3B8"))
            setPadding(0, 28, 0, 8)
        }
        root.addView(channelsLabel)

        val channelsInput = EditText(this).apply {
            setText(prefs.getString(FocusAccessibilityService.KEY_ALLOWED_CHANNELS, FocusAccessibilityService.DEFAULT_CHANNELS))
            setTextColor(Color.WHITE)
            setHintTextColor(Color.parseColor("#64748B"))
            setBackgroundColor(Color.parseColor("#131A2B"))
            setPadding(24, 24, 24, 24)
        }
        root.addView(channelsInput)

        val saveChannelsBtn = Button(this).apply {
            text = "Save Study Channels"
            setBackgroundColor(Color.parseColor("#10B981"))
            setTextColor(Color.WHITE)
            setOnClickListener {
                prefs.edit().putString(
                    FocusAccessibilityService.KEY_ALLOWED_CHANNELS,
                    channelsInput.text.toString()
                ).apply()
                Toast.makeText(this@MainActivity, "Study channels saved!", Toast.LENGTH_SHORT).show()
            }
        }
        val saveParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { topMargin = 16 }
        root.addView(saveChannelsBtn, saveParams)

        val accessibilityBtn = Button(this).apply {
            text = "Enable Accessibility Blocker"
            setBackgroundColor(Color.parseColor("#F43F5E"))
            setTextColor(Color.WHITE)
            setOnClickListener {
                startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            }
        }
        val accParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { topMargin = 40 }
        root.addView(accessibilityBtn, accParams)

        val tipText = TextView(this).apply {
            text = "Android 13+ tip: If Accessibility is greyed out, go to Settings > Apps > Reclaim Focus > menu (⋮) > Allow restricted settings."
            textSize = 12f
            setTextColor(Color.parseColor("#94A3B8"))
            setPadding(0, 24, 0, 0)
        }
        root.addView(tipText)

        scroll.addView(root)
        setContentView(scroll)
    }

    private fun startTimer() {
        timer?.cancel()
        running = true
        startBtn.text = "Pause Focus"
        timer = object : CountDownTimer(remainingMs, 1000L) {
            override fun onTick(millisUntilFinished: Long) {
                remainingMs = millisUntilFinished
                timerText.text = formatMs(remainingMs)
            }

            override fun onFinish() {
                running = false
                remainingMs = 25 * 60 * 1000L
                timerText.text = formatMs(remainingMs)
                startBtn.text = "Start 25m Focus"
                Toast.makeText(this@MainActivity, "Focus session complete!", Toast.LENGTH_LONG).show()
            }
        }.start()
    }

    private fun pauseTimer() {
        timer?.cancel()
        running = false
        startBtn.text = "Resume Focus"
    }

    private fun resetTimer() {
        timer?.cancel()
        running = false
        remainingMs = 25 * 60 * 1000L
        timerText.text = formatMs(remainingMs)
        startBtn.text = "Start 25m Focus"
    }

    private fun formatMs(ms: Long): String {
        val totalSec = (ms / 1000L).coerceAtLeast(0L)
        val mins = totalSec / 60L
        val secs = totalSec % 60L
        return String.format("%02d:%02d", mins, secs)
    }

    override fun onDestroy() {
        timer?.cancel()
        super.onDestroy()
    }
}
