package com.aha7dev.a7voice.overlay

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.Process
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import android.view.WindowManager
import android.widget.Button
import android.widget.FrameLayout
import android.widget.GridLayout
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.core.app.NotificationCompat
import com.aha7dev.a7voice.state.VoiceLabState
import kotlin.math.abs

class FloatingOverlayService : Service() {

    private lateinit var windowManager: WindowManager
    private var iconView: View? = null
    private var menuView: View? = null
    private var iconParams: WindowManager.LayoutParams? = null
    private var menuParams: WindowManager.LayoutParams? = null
    private var menuVisible = false

    private val handler = Handler(Looper.getMainLooper())
    private var lastTapTime = 0L
    private var playTimerSec = 0

    private val ticker = object : Runnable {
        override fun run() {
            val prefs = getSharedPreferences("voice_lab_prefs", Context.MODE_PRIVATE)
            val isPlaying = prefs.getBoolean("is_playing", false)
            if (isPlaying && playTimerSec > 0) {
                playTimerSec--
                updateIconText("$playTimerSec s")
            } else {
                updateIconText("VL")
            }
            handler.postDelayed(this, 1000L)
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        startForegroundServiceNotification()
        showDetachedIcon()
        handler.post(ticker)
    }

    private fun startForegroundServiceNotification() {
        val channelId = "voice_lab_overlay"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Voice Lab Overlay",
                NotificationManager.IMPORTANCE_LOW
            )
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
        val notification: Notification = NotificationCompat.Builder(this, channelId)
            .setContentTitle("Voice Lab Active")
            .setContentText("Floating overlay running")
            .setSmallIcon(android.R.drawable.ic_btn_speak_now)
            .build()
        startForeground(101, notification)
    }

    private fun showDetachedIcon() {
        val prefs = getSharedPreferences("voice_lab_prefs", Context.MODE_PRIVATE)
        val iconX = prefs.getInt("icon_x", 24)
        val iconY = prefs.getInt("icon_y", 220)

        val badge = TextView(this).apply {
            text = "VL"
            setTextColor(Color.WHITE)
            textSize = 14f
            gravity = Gravity.CENTER
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(Color.parseColor("#0D141F"))
                setStroke(5, Color.parseColor("#00E5FF"))
            }
        }

        val params = WindowManager.LayoutParams(
            150,
            150,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = iconX
            y = iconY
        }

        val touchSlop = ViewConfiguration.get(this).scaledTouchSlop
        var startX = 0
        var startY = 0
        var initialX = 0
        var initialY = 0
        var moved = false

        badge.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    startX = event.rawX.toInt()
                    startY = event.rawY.toInt()
                    initialX = params.x
                    initialY = params.y
                    moved = false
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    val dx = event.rawX.toInt() - startX
                    val dy = event.rawY.toInt() - startY
                    if (abs(dx) > touchSlop || abs(dy) > touchSlop) moved = true
                    if (moved) {
                        params.x = (initialX + dx).coerceAtLeast(0)
                        params.y = (initialY + dy).coerceAtLeast(0)
                        windowManager.updateViewLayout(badge, params)
                    }
                    true
                }
                MotionEvent.ACTION_UP -> {
                    prefs.edit().putInt("icon_x", params.x).putInt("icon_y", params.y).apply()
                    if (!moved) {
                        val now = System.currentTimeMillis()
                        if (now - lastTapTime < 320L) {
                            stopVoicePlayback()
                        } else {
                            toggleFloatingMenu()
                        }
                        lastTapTime = now
                    }
                    true
                }
                else -> false
            }
        }

        iconView = badge
        iconParams = params
        windowManager.addView(badge, params)
    }

    private fun toggleFloatingMenu() {
        if (menuVisible) {
            removeMenuView()
        } else {
            showFloatingMenu()
        }
    }

    private fun showFloatingMenu() {
        if (menuView != null) return
        val prefs = getSharedPreferences("voice_lab_prefs", Context.MODE_PRIVATE)
        val savedX = prefs.getInt("menu_x", 320)
        val savedY = prefs.getInt("menu_y", 80)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(16, 16, 16, 16)
            background = GradientDrawable().apply {
                cornerRadius = 24f
                setColor(Color.parseColor("#E60D141F"))
                setStroke(3, Color.parseColor("#00E5FF"))
            }
        }

        val controls = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        controls.addView(makeBtn("ENABLE") {
            prefs.edit().putBoolean("injected", true).apply()
        })
        controls.addView(makeBtn("CLOSE") {
            killAppAndOverlay()
        })
        controls.addView(makeBtn("ENABLE MIC") {
            val next = !prefs.getBoolean("mic", false)
            prefs.edit().putBoolean("mic", next).apply()
        })
        controls.addView(makeBtn("STOP") {
            stopVoicePlayback()
        })
        root.addView(controls)

        val folderScroll = HorizontalScrollView(this)
        val folderRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        listOf("ALL", "PIN", "GAMING", "MEMES", "ANIME").forEach { folder ->
            folderRow.addView(makeBtn(folder) {})
        }
        folderScroll.addView(folderRow)
        root.addView(folderScroll)

        val gridScroll = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 360)
        }
        val grid = GridLayout(this).apply { columnCount = 4 }
        VoiceLabState.voices.forEach { voice ->
            val cell = Button(this).apply {
                text = voice.name
                textSize = 10f
                setOnClickListener {
                    playTimerSec = voice.durationSec
                    prefs.edit().putBoolean("is_playing", true).apply()
                    updateIconText("${playTimerSec}s")
                }
            }
            grid.addView(cell, GridLayout.LayoutParams().apply {
                width = 180
                height = 105
                setMargins(6, 6, 6, 6)
            })
        }
        gridScroll.addView(grid)
        root.addView(gridScroll)

        val params = WindowManager.LayoutParams(
            820,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = savedX
            y = savedY
        }

        var dragStartX = 0
        var dragStartY = 0
        var origX = 0
        var origY = 0
        root.setOnTouchListener { _, ev ->
            when (ev.action) {
                MotionEvent.ACTION_DOWN -> {
                    dragStartX = ev.rawX.toInt()
                    dragStartY = ev.rawY.toInt()
                    origX = params.x
                    origY = params.y
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    params.x = (origX + (ev.rawX.toInt() - dragStartX)).coerceAtLeast(0)
                    params.y = (origY + (ev.rawY.toInt() - dragStartY)).coerceAtLeast(0)
                    windowManager.updateViewLayout(root, params)
                    true
                }
                MotionEvent.ACTION_UP -> {
                    prefs.edit().putInt("menu_x", params.x).putInt("menu_y", params.y).apply()
                    true
                }
                else -> false
            }
        }

        menuView = root
        menuParams = params
        menuVisible = true
        windowManager.addView(root, params)
    }

    private fun makeBtn(label: String, onClick: () -> Unit): Button {
        return Button(this).apply {
            text = label
            textSize = 10f
            setOnClickListener { onClick() }
        }
    }

    private fun stopVoicePlayback() {
        playTimerSec = 0
        getSharedPreferences("voice_lab_prefs", Context.MODE_PRIVATE)
            .edit().putBoolean("is_playing", false).apply()
        updateIconText("VL")
    }

    private fun updateIconText(value: String) {
        (iconView as? TextView)?.text = value
    }

    private fun removeMenuView() {
        menuView?.let {
            runCatching { windowManager.removeView(it) }
        }
        menuView = null
        menuVisible = false
    }

    private fun killAppAndOverlay() {
        stopVoicePlayback()
        removeMenuView()
        iconView?.let { runCatching { windowManager.removeView(it) } }
        iconView = null
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
        Process.killProcess(Process.myPid())
    }

    override fun onDestroy() {
        handler.removeCallbacks(ticker)
        removeMenuView()
        iconView?.let { runCatching { windowManager.removeView(it) } }
        super.onDestroy()
    }
}
