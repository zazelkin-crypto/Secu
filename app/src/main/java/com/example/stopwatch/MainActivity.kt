package com.example.stopwatch

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var timeText: TextView
    private lateinit var startButton: Button
    private lateinit var lapButton: Button
    private lateinit var lapsContainer: LinearLayout
    private lateinit var lapsScroll: ScrollView

    private val handler = Handler(Looper.getMainLooper())

    private var running = false
    private var startedAt = 0L      // elapsedRealtime момента последнего старта
    private var accumulated = 0L    // накопленное время до паузы
    private var lastLapTotal = 0L
    private var lapCount = 0

    private val ticker = object : Runnable {
        override fun run() {
            updateTime()
            if (running) handler.postDelayed(this, 16)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        timeText = findViewById(R.id.timeText)
        startButton = findViewById(R.id.startButton)
        lapButton = findViewById(R.id.lapButton)
        lapsContainer = findViewById(R.id.lapsContainer)
        lapsScroll = findViewById(R.id.lapsScroll)

        startButton.setOnClickListener { if (running) pause() else start() }
        lapButton.setOnClickListener { if (running) addLap() else reset() }

        updateButtons()
        updateTime()
    }

    override fun onDestroy() {
        handler.removeCallbacks(ticker)
        super.onDestroy()
    }

    private fun elapsed(): Long =
        if (running) accumulated + (SystemClock.elapsedRealtime() - startedAt) else accumulated

    private fun start() {
        startedAt = SystemClock.elapsedRealtime()
        running = true
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        handler.post(ticker)
        updateButtons()
    }

    private fun pause() {
        accumulated = elapsed()
        running = false
        window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        handler.removeCallbacks(ticker)
        updateTime()
        updateButtons()
    }

    private fun reset() {
        accumulated = 0L
        lastLapTotal = 0L
        lapCount = 0
        lapsContainer.removeAllViews()
        updateTime()
        updateButtons()
    }

    private fun addLap() {
        val total = elapsed()
        val lapTime = total - lastLapTotal
        lastLapTotal = total
        lapCount++

        val row = TextView(this).apply {
            text = getString(R.string.lap_row, lapCount, format(lapTime), format(total))
            textSize = 18f
            setPadding(0, 16, 0, 16)
            setTextColor(getColor(R.color.text_primary))
        }
        lapsContainer.addView(row, 0)
        lapsScroll.post { lapsScroll.fullScroll(View.FOCUS_UP) }
    }

    private fun updateTime() {
        timeText.text = format(elapsed())
    }

    private fun updateButtons() {
        startButton.text = getString(if (running) R.string.pause else R.string.start)
        lapButton.text = getString(if (running) R.string.lap else R.string.reset)
        lapButton.isEnabled = running || accumulated > 0L
    }

    private fun format(ms: Long): String {
        val minutes = ms / 60000
        val seconds = (ms / 1000) % 60
        val hundredths = (ms / 10) % 100
        return if (minutes >= 60) {
            String.format("%d:%02d:%02d.%02d", minutes / 60, minutes % 60, seconds, hundredths)
        } else {
            String.format("%02d:%02d.%02d", minutes, seconds, hundredths)
        }
    }
}
