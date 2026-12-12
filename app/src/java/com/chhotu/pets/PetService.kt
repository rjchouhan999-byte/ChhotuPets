package com.chhotu.pets
import android.animation.ValueAnimator
import android.app.*
import android.content.*
import android.content.pm.ServiceInfo
import android.graphics.PixelFormat
import android.os.*
import android.view.*
import kotlin.math.abs
import kotlin.random.Random

class PetService : Service() {
    private lateinit var wm: WindowManager
    private lateinit var lp: WindowManager.LayoutParams
    private var v: PetView? = null
    private val h = Handler(Looper.getMainLooper())
    private var last = SystemClock.uptimeMillis()
    private var drag = false
    private val sp by lazy { Prefs.sp(this) }
    private val lis = SharedPreferences.OnSharedPreferenceChangeListener { _, _ -> applyPrefs() }
    override fun onBind(i: Intent?): IBinder? = null

    override fun onStartCommand(i: Intent?, f: Int, id: Int): Int {
        getSystemService(NotificationManager::class.java).createNotificationChannel(NotificationChannel("pet", "Pet", NotificationManager.IMPORTANCE_MIN))
        val pi = PendingIntent.getActivity(this, 0, Intent(this, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE)
        val n = Notification.Builder(this, "pet").setSmallIcon(android.R.drawable.btn_star_big_on)
            .setContentTitle("Chhotu Pet screen par hai").setContentText("Band karne ke liye app kholo").setContentIntent(pi).setOngoing(true).build()
        if (Build.VERSION.SDK_INT >= 34) startForeground(1, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE) else startForeground(1, n)
        if (v == null) setup()
        return START_STICKY
    }

    private fun setup() {
        wm = getSystemService(WindowManager::class.java)
        val view = PetView(this); v = view
        lp = WindowManager.LayoutParams(400, 300, WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS, PixelFormat.TRANSLUCENT)
            .apply { gravity = Gravity.TOP or Gravity.START; x = 100; y = 500 }
        wm.addView(view, lp)
        var sx = 0f; var sy = 0f; var ox = 0; var oy = 0; var mv = false; var lt = 0L
        view.setOnTouchListener { _, e ->
            when (e.action) {
                MotionEvent.ACTION_DOWN -> { sx = e.rawX; sy = e.rawY; ox = lp.x; oy = lp.y; mv = false; drag = true; last = SystemClock.uptimeMillis(); view.sleeping = false }
                MotionEvent.ACTION_MOVE -> {
                    val dx = e.rawX - sx; val dy = e.rawY - sy
                    if (abs(dx) + abs(dy) > 20) mv = true
                    if (mv) { lp.x = (ox + dx).toInt(); lp.y = (oy + dy).toInt(); wm.updateViewLayout(view, lp) }
                }
                MotionEvent.ACTION_UP -> {
                    drag = false; val t = SystemClock.uptimeMillis()
                    if (mv) view.talk("Wheee! 🎈", "shock") else { if (t - lt < 300) view.spin() else view.react(); buzz() }
                    lt = t
                }
            }; true
        }
        sp.registerOnSharedPreferenceChangeListener(lis)
        applyPrefs(); h.post(loop)
    }

    private fun applyPrefs() {
        val view = v ?: return
        val px = sp.getInt("size", 90) * resources.displayMetrics.density
        view.petPx = px; view.kind = sp.getString("kind", "bear")!!
        view.alpha = sp.getInt("opacity", 100) / 100f
        view.effects = sp.getBoolean("effects", true); view.fps = if (sp.getBoolean("saver", false)) 15 else 30
        view.bubblesOn = sp.getBoolean("bubbles", true); view.bubbleMs = sp.getInt("bubbleSec", 3) * 1000L
        lp.width = (px * 2.2f).toInt(); lp.height = (px * 1.6f).toInt()
        try { wm.updateViewLayout(view, lp) } catch (_: Exception) {}
    }

    private fun buzz() {
        if (sp.getBoolean("vibrate", true)) getSystemService(Vibrator::class.java).vibrate(VibrationEffect.createOneShot(20, 128))
    }

    private val loop = object : Runnable {
        override fun run() {
            val view = v ?: return
            val idle = SystemClock.uptimeMillis() - last
            if (!view.sleeping && idle > sp.getInt("sleep", 120) * 1000L) { view.sleeping = true; view.talk("Zzz...", "sleepy") }
            else if (!view.sleeping && !drag) {
                if (sp.getBoolean("wander", true) && Random.nextInt(100) < 60) wander(view)
                else if (Random.nextInt(100) < 25) view.talk(PetView.IDLE.random(), "happy")
            }
            h.postDelayed(this, 4000)
        }
    }

    private fun wander(view: PetView) {
        val dm = resources.displayMetrics
        val tx = Random.nextInt(0, (dm.widthPixels - lp.width).coerceAtLeast(1)); val ty = Random.nextInt(150, (dm.heightPixels - lp.height - 250).coerceAtLeast(151))
        val x0 = lp.x; val y0 = lp.y
        ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 1800
            addUpdateListener { if (drag) cancel() else { val f = it.animatedValue as Float; lp.x = (x0 + (tx - x0) * f).toInt(); lp.y = (y0 + (ty - y0) * f).toInt(); try { wm.updateViewLayout(view, lp) } catch (_: Exception) {} } }
            start()
        }
    }

    override fun onDestroy() {
        h.removeCallbacksAndMessages(null)
        sp.unregisterOnSharedPreferenceChangeListener(lis)
        v?.let { try { wm.removeView(it) } catch (_: Exception) {} }; v = null
        super.onDestroy()
    }
}
