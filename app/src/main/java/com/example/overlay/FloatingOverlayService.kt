package com.example.overlay

import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import com.example.MainActivity
import com.example.R

/**
 * System-wide floating mini-character overlay backed by SYSTEM_ALERT_WINDOW.
 * Activated only when user explicitly grants overlay permission and enables System Overlay.
 */
class FloatingOverlayService : Service() {

    private var windowManager: WindowManager? = null
    private var overlayView: View? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (!Settings.canDrawOverlays(this)) {
            stopSelf()
            return START_NOT_STICKY
        }

        val round = intent?.getIntExtra(EXTRA_ROUND, 4) ?: 4
        val total = intent?.getStringExtra(EXTRA_TOTAL) ?: "Unlimited"
        val time = intent?.getStringExtra(EXTRA_TIME) ?: "04m 18s"

        if (overlayView == null) {
            createOverlayView(round, total, time)
        } else {
            updateOverlayTexts(round, total, time)
        }
        return START_NOT_STICKY
    }

    private fun createOverlayView(round: Int, total: String, time: String) {
        val wm = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        windowManager = wm

        val density = resources.displayMetrics.density
        val padH = (12 * density).toInt()
        val padV = (8 * density).toInt()

        val container = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(padH, padV, padH, padV)
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#F212121C"))
                cornerRadius = 16 * density
                setStroke((1 * density).toInt(), Color.parseColor("#FF27243D"))
            }
        }

        val avatar = ImageView(this).apply {
            setImageResource(R.drawable.img_chibi_grind)
            scaleType = ImageView.ScaleType.CENTER_CROP
            layoutParams = LinearLayout.LayoutParams(
                (54 * density).toInt(),
                (44 * density).toInt()
            )
        }
        container.addView(avatar)

        val textCol = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                marginStart = (10 * density).toInt()
                marginEnd = (10 * density).toInt()
            }
        }

        val speech = TextView(this).apply {
            text = "Grinding... ♡"
            setTextColor(Color.parseColor("#FFE2E8F0"))
            textSize = 11f
        }
        val status = TextView(this).apply {
            tag = TAG_STATUS
            text = "Round $round / $total  •  $time"
            setTextColor(Color.parseColor("#FF9D8DF1"))
            textSize = 11.5f
        }
        val progress = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
            max = 100
            this.progress = 68
            layoutParams = LinearLayout.LayoutParams(
                (140 * density).toInt(),
                (4 * density).toInt()
            ).apply {
                topMargin = (4 * density).toInt()
            }
        }
        textCol.addView(speech)
        textCol.addView(status)
        textCol.addView(progress)
        container.addView(textCol)

        val closeBtn = TextView(this).apply {
            text = "✕"
            setTextColor(Color.parseColor("#FF94A3B8"))
            textSize = 15f
            setPadding((6 * density).toInt(), (4 * density).toInt(), (4 * density).toInt(), (4 * density).toInt())
            setOnClickListener {
                stopSelf()
            }
        }
        container.addView(closeBtn)

        val layoutType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            layoutType,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = (24 * density).toInt()
            y = (120 * density).toInt()
        }

        var initialX = 0
        var initialY = 0
        var initialTouchX = 0f
        var initialTouchY = 0f
        var moved = false

        container.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    initialX = params.x
                    initialY = params.y
                    initialTouchX = event.rawX
                    initialTouchY = event.rawY
                    moved = false
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    val dx = (event.rawX - initialTouchX).toInt()
                    val dy = (event.rawY - initialTouchY).toInt()
                    if (kotlin.math.abs(dx) > 6 || kotlin.math.abs(dy) > 6) moved = true
                    params.x = initialX + dx
                    params.y = initialY + dy
                    wm.updateViewLayout(container, params)
                    true
                }
                MotionEvent.ACTION_UP -> {
                    if (!moved) {
                        val openApp = Intent(this, MainActivity::class.java).apply {
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                        }
                        startActivity(openApp)
                    }
                    true
                }
                else -> false
            }
        }

        wm.addView(container, params)
        overlayView = container
    }

    private fun updateOverlayTexts(round: Int, total: String, time: String) {
        val statusView = overlayView?.findViewWithTag<TextView>(TAG_STATUS)
        statusView?.text = "Round $round / $total  •  $time"
    }

    override fun onDestroy() {
        super.onDestroy()
        overlayView?.let { view ->
            runCatching { windowManager?.removeView(view) }
        }
        overlayView = null
    }

    companion object {
        const val EXTRA_ROUND = "extra_round"
        const val EXTRA_TOTAL = "extra_total"
        const val EXTRA_TIME = "extra_time"
        private const val TAG_STATUS = "overlay_status_text"
    }
}
