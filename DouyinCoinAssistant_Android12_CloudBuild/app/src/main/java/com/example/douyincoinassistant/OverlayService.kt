package com.example.douyincoinassistant

import android.app.Service
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.CountDownTimer
import android.os.IBinder
import android.view.Gravity
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class OverlayService : Service() {
    private lateinit var wm: WindowManager
    private var view: LinearLayout? = null
    private var timer: CountDownTimer? = null
    private lateinit var status: TextView

    override fun onCreate() {
        super.onCreate()
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        status = TextView(this).apply {
            text = "金币助手：等待识别\n请手动切换视频"
            textSize = 14f
            setPadding(18, 12, 18, 12)
        }
        val start = Button(this).apply {
            text = "达标，开始31秒计时"
            setOnClickListener {
                timer?.cancel()
                timer = object : CountDownTimer(31_000, 1_000) {
                    override fun onTick(ms: Long) { status.text = "达标视频：${ms / 1000}秒" }
                    override fun onFinish() { status.text = "31秒到：请手动决定是否切换" }
                }.start()
            }
        }
        val close = Button(this).apply {
            text = "关闭悬浮窗"
            setOnClickListener { stopSelf() }
        }
        view = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(0xEEFFFFFF.toInt())
            addView(status); addView(start); addView(close)
        }
        val type = if (Build.VERSION.SDK_INT >= 26) WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                   else WindowManager.LayoutParams.TYPE_PHONE
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply { gravity = Gravity.TOP or Gravity.END; x = 24; y = 180 }
        wm.addView(view, params)
    }

    override fun onDestroy() {
        timer?.cancel()
        view?.let { wm.removeView(it) }
        view = null
        super.onDestroy()
    }
    override fun onBind(intent: Intent?): IBinder? = null
}
