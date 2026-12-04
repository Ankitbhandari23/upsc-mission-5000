package com.mission5000.upsc

import android.app.Activity
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.widget.*
import android.content.Context
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

class MainActivity : Activity() {
    private val prefs by lazy { getSharedPreferences("mission5000", Context.MODE_PRIVATE) }
    private val targetMs = 5_000L * 60L * 60L * 1000L
    private val examDate = java.time.Instant.parse("2028-05-27T18:30:00Z").toEpochMilli()
    private val handler = Handler(Looper.getMainLooper())
    private var accumulated = 0L
    private var startedAt = 0L
    private var running = false
    private lateinit var timerText: TextView
    private lateinit var countdownText: TextView
    private lateinit var statusText: TextView
    private lateinit var doneText: TextView
    private lateinit var remainingText: TextView
    private lateinit var paceText: TextView
    private lateinit var percentText: TextView
    private lateinit var progress: ProgressBar
    private lateinit var startButton: Button
    private lateinit var pauseButton: Button
    private val tick = object : Runnable {
        override fun run() { refresh(); handler.postDelayed(this, 1000) }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        accumulated = prefs.getLong("accumulated", 0L).coerceAtLeast(0L)
        running = prefs.getBoolean("running", false)
        startedAt = prefs.getLong("startedAt", 0L)
        if (running && startedAt <= 0L) running = false
        buildUi()
        refresh()
    }

    private fun buildUi() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(18), dp(20), dp(22))
            setBackgroundColor(Color.rgb(15, 23, 42))
        }
        val scroll = ScrollView(this).apply { addView(root) }
        setContentView(scroll)
        root.addView(text("UPSC CSE 2028", 13, Color.rgb(147, 197, 253), true).apply { letterSpacing = .12f })
        root.addView(text("MISSION 5000", 30, Color.WHITE, true).apply { setPadding(0, dp(4), 0, dp(4)) })
        root.addView(text("Your preparation. Your discipline. Your target.", 13, Color.rgb(203, 213, 225), false))
        root.addView(space(20))

        val examCard = card()
        examCard.addView(text("PRELIMS COUNTDOWN · PROVISIONAL", 11, Color.rgb(148, 163, 184), true))
        countdownText = text("---", 28, Color.WHITE, true)
        examCard.addView(countdownText.apply { setPadding(0, dp(8), 0, dp(2)) })
        examCard.addView(text("Assumed date: 28 May 2028 · Update when UPSC announces the date", 11, Color.rgb(148, 163, 184), false))
        root.addView(examCard)
        root.addView(space(12))

        val clockCard = card()
        clockCard.addView(text("CUMULATIVE FOCUSED STUDY TIME", 11, Color.rgb(148, 163, 184), true))
        timerText = text("0000:00:00:00", 30, Color.WHITE, true).apply { gravity = Gravity.CENTER; setPadding(0, dp(16), 0, dp(8)); typeface = Typeface.MONOSPACE }
        clockCard.addView(timerText)
        clockCard.addView(text("DAYS : HOURS : MINUTES : SECONDS", 10, Color.rgb(148, 163, 184), false).apply { gravity = Gravity.CENTER })
        statusText = text("READY TO START", 12, Color.rgb(96, 165, 250), true).apply { gravity = Gravity.CENTER; setPadding(0, dp(14), 0, dp(12)) }
        clockCard.addView(statusText)
        val buttons = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER; weightSum = 2f }
        startButton = button("▶  START", true).apply { setOnClickListener { startTimer() } }
        pauseButton = button("Ⅱ  PAUSE", false).apply { setOnClickListener { pauseTimer() } }
        buttons.addView(startButton, LinearLayout.LayoutParams(0, dp(52), 1f).apply { marginEnd = dp(6) })
        buttons.addView(pauseButton, LinearLayout.LayoutParams(0, dp(52), 1f).apply { marginStart = dp(6) })
        clockCard.addView(buttons)
        val reset = button("RESET STUDY CLOCK", false).apply { setOnClickListener { confirmReset() } }
        clockCard.addView(reset, LinearLayout.LayoutParams(-1, dp(46)).apply { topMargin = dp(10) })
        root.addView(clockCard)
        root.addView(space(12))

        val stats = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; weightSum = 2f }
        val leftCard = card(); val rightCard = card()
        leftCard.addView(text("HOURS COMPLETED", 10, Color.rgb(148, 163, 184), true))
        doneText = text("0.00", 24, Color.WHITE, true); leftCard.addView(doneText.apply { setPadding(0, dp(8), 0, 0) })
        rightCard.addView(text("HOURS REMAINING", 10, Color.rgb(148, 163, 184), true))
        remainingText = text("5,000", 24, Color.WHITE, true); rightCard.addView(remainingText.apply { setPadding(0, dp(8), 0, 0) })
        stats.addView(leftCard, LinearLayout.LayoutParams(0, -1, 1f).apply { marginEnd = dp(6) })
        stats.addView(rightCard, LinearLayout.LayoutParams(0, -1, 1f).apply { marginStart = dp(6) })
        root.addView(stats)
        root.addView(space(12))

        val progressCard = card()
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        row.addView(text("MISSION PROGRESS", 11, Color.rgb(148, 163, 184), true), LinearLayout.LayoutParams(0, -2, 1f))
        percentText = text("0.00%", 13, Color.WHITE, true); row.addView(percentText)
        progressCard.addView(row)
        progress = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
            max = 10000; progressTintList = android.content.res.ColorStateList.valueOf(Color.rgb(59, 130, 246))
            progressBackgroundTintList = android.content.res.ColorStateList.valueOf(Color.rgb(51, 65, 85))
        }
        progressCard.addView(progress, LinearLayout.LayoutParams(-1, dp(12)).apply { topMargin = dp(14); bottomMargin = dp(10) })
        paceText = text("Required pace: calculating…", 12, Color.rgb(203, 213, 225), false)
        progressCard.addView(paceText)
        root.addView(progressCard)
        root.addView(space(16))
        root.addView(text("HOW TO USE", 12, Color.rgb(147, 197, 253), true))
        root.addView(text("Start when focused study begins. Pause for breaks. Your accumulated time is saved on this phone and continues counting while the app is closed. Keep your phone date and time set automatically for the most accurate tracking.", 13, Color.rgb(203, 213, 225), false).apply { setPadding(0, dp(8), 0, 0) })
        root.addView(space(18))
        root.addView(text("Offline · Private on this device · Version 1.0", 10, Color.rgb(100, 116, 139), false).apply { gravity = Gravity.CENTER })
    }

    private fun refresh() {
        val now = System.currentTimeMillis()
        val total = currentTotal().coerceAtMost(targetMs)
        if (total >= targetMs && running) { accumulated = targetMs; running = false; startedAt = 0L; save() }
        val remaining = (targetMs - total).coerceAtLeast(0L)
        val daysLeft = ((examDate - now).coerceAtLeast(0L)).toDouble() / 86_400_000.0
        val needed = if (daysLeft > 0) (remaining / 3_600_000.0) / daysLeft else 0.0
        timerText.text = formatDuration(total)
        countdownText.text = formatCountdown((examDate - now).coerceAtLeast(0L))
        doneText.text = String.format(Locale.US, "%.2f", total / 3_600_000.0)
        remainingText.text = String.format(Locale.US, "%,.2f", remaining / 3_600_000.0)
        val pct = total.toDouble() / targetMs.toDouble()
        percentText.text = String.format(Locale.US, "%.2f%%", pct * 100)
        progress.progress = (pct * 10000).toInt()
        paceText.text = if (daysLeft > 0) String.format(Locale.US, "Required average: %.2f focused hours/day · %.0f days remaining", needed, daysLeft) else "Exam countdown date has passed. Update the target date."
        statusText.text = when { total >= targetMs -> "✓ 5,000 HOURS COMPLETED"; running -> "● STUDY SESSION RUNNING"; total > 0 -> "Ⅱ PAUSED · PROGRESS SAVED"; else -> "● READY TO START" }
        startButton.isEnabled = !running && total < targetMs
        pauseButton.isEnabled = running
        startButton.alpha = if (startButton.isEnabled) 1f else .45f
        pauseButton.alpha = if (pauseButton.isEnabled) 1f else .45f
    }

    private fun currentTotal(): Long = accumulated + if (running) (System.currentTimeMillis() - startedAt).coerceAtLeast(0L) else 0L
    private fun startTimer() { if (!running && currentTotal() < targetMs) { startedAt = System.currentTimeMillis(); running = true; save(); refresh() } }
    private fun pauseTimer() { if (running) { accumulated = currentTotal(); running = false; startedAt = 0L; save(); refresh() } }
    private fun save() { prefs.edit().putLong("accumulated", accumulated).putBoolean("running", running).putLong("startedAt", startedAt).apply() }
    private fun confirmReset() { android.app.AlertDialog.Builder(this).setTitle("Reset study clock?").setMessage("This permanently erases your accumulated 5,000-hour progress on this device.").setNegativeButton("Cancel", null).setPositiveButton("Reset") { _, _ -> accumulated = 0L; running = false; startedAt = 0L; save(); refresh() }.show() }
    private fun formatDuration(ms: Long): String { val sec = ms / 1000; val d = sec / 86400; val h = (sec % 86400) / 3600; val m = (sec % 3600) / 60; val s = sec % 60; return String.format(Locale.US, "%04d:%02d:%02d:%02d", d, h, m, s) }
    private fun formatCountdown(ms: Long): String { val sec = ms / 1000; val d = sec / 86400; val h = (sec % 86400) / 3600; val m = (sec % 3600) / 60; val s = sec % 60; return String.format(Locale.US, "%d days  %02d:%02d:%02d", d, h, m, s) }
    private fun text(value: String, size: Int, color: Int, bold: Boolean) = TextView(this).apply { text = value; textSize = size.toFloat(); setTextColor(color); if (bold) setTypeface(typeface, Typeface.BOLD) }
    private fun card() = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(16), dp(16), dp(16), dp(16)); setBackgroundColor(Color.rgb(30, 41, 59)); background = android.graphics.drawable.GradientDrawable().apply { setColor(Color.rgb(30,41,59)); cornerRadius = dp(16).toFloat() }; elevation = dp(1).toFloat() }
    private fun button(label: String, primary: Boolean) = Button(this).apply { text = label; textSize = 12f; isAllCaps = false; setTextColor(Color.WHITE); background = android.graphics.drawable.GradientDrawable().apply { setColor(if (primary) Color.rgb(37,99,235) else Color.rgb(51,65,85)); cornerRadius = dp(12).toFloat() }; stateListAnimator = null }
    private fun space(height: Int) = View(this).apply { layoutParams = LinearLayout.LayoutParams(1, dp(height)) }
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
    override fun onResume() { super.onResume(); handler.removeCallbacks(tick); handler.post(tick) }
    override fun onPause() { handler.removeCallbacks(tick); super.onPause() }
}
