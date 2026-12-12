package com.chhotu.pets
import android.content.Context
import android.graphics.*
import android.os.SystemClock
import android.view.View
import kotlin.math.sin

class PetView(c: Context) : View(c) {
    var kind = "bear"; var emo = "happy"; var petPx = 250f
    var effects = true; var fps = 30; var sleeping = false
    var bubblesOn = true; var bubbleMs = 3000L
    private var say: String? = null; private var sayUntil = 0L; private var spinUntil = 0L; private var emoUntil = 0L
    private class Pt(var x: Float, var y: Float, val ch: String, var life: Int)
    private val pts = ArrayList<Pt>()
    private val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { strokeCap = Paint.Cap.ROUND; textAlign = Paint.Align.CENTER }
    private val ink = 0xFF2A2147.toInt()

    companion object {
        val IDLE = listOf("Main yahin ghoom raha hoon", "Koi mujhe touch karo!", "Bore ho raha hoon...", "Mujhe pakdo aur ghumao!", "Hello dost 👋")
        val EMO = mapOf(
            "happy" to ("✨" to listOf("Yaay! 😄", "Mast hai!", "Hehe, aur touch karo!")),
            "love" to ("❤️" to listOf("Awww, pyaar ❤️", "Tum best ho!", "Gale lagao!")),
            "angry" to ("💢" to listOf("Ouch! Gussa aa gaya 😠", "Mat chhedo!", "Hmph!")),
            "shock" to ("❗" to listOf("Arre! Kya hua?!", "Hain?! Ye kya tha!")),
            "laugh" to ("😂" to listOf("Hahaha gudgudi!", "Hihihi, ruk ja!")),
            "dizzy" to ("💫" to listOf("Chakkar aa gaye 😵", "Sab ghoom raha hai...")),
            "star" to ("🌟" to listOf("Wooow! Kamaal!", "Tum star ho ⭐")),
            "sleepy" to ("💤" to listOf("Zzz... neend aa rahi", "Thoda sone do..."))
        )
    }

    private val tick = object : Runnable { override fun run() { invalidate(); postDelayed(this, (1000 / fps).toLong()) } }
    override fun onAttachedToWindow() { super.onAttachedToWindow(); post(tick) }
    override fun onDetachedFromWindow() { removeCallbacks(tick); super.onDetachedFromWindow() }

    fun talk(t: String, e: String) {
        emo = e; if (bubblesOn) { say = t; sayUntil = SystemClock.uptimeMillis() + bubbleMs }
        fx(EMO[e]!!.first); if (e != "sleepy") emoUntil = SystemClock.uptimeMillis() + 5000
    }
    fun react() {
        sleeping = false
        val e = EMO.keys.filter { it != emo && it != "sleepy" }.random()
        talk(EMO[e]!!.second.random(), e); fx(EMO[e]!!.first)
        spinUntil = SystemClock.uptimeMillis() + 0
    }
    fun spin() { spinUntil = SystemClock.uptimeMillis() + 600; talk("Wheee! 🌀", "dizzy") }
    private fun fx(ch: String) { if (effects) repeat(3) { pts.add(Pt(width / 2f + (it - 1) * petPx * .25f, height - petPx, ch, 40)) } }

    private fun fill(c: Int) { p.style = Paint.Style.FILL; p.color = c }
    private fun line(c: Int, w: Float) { p.style = Paint.Style.STROKE; p.color = c; p.strokeWidth = w }
    private fun o(cv: Canvas, l: Float, t: Float, r: Float, b: Float, c: Int, e: Int = 0xFFCFD6E8.toInt()) {
        fill(c); cv.drawOval(l, t, r, b, p); line(e, 2f); cv.drawOval(l, t, r, b, p)
    }
    private fun poly(cv: Canvas, c: Int, vararg f: Float) {
        val path = Path().apply { moveTo(f[0], f[1]); var i = 2; while (i < f.size) { lineTo(f[i], f[i + 1]); i += 2 }; close() }
        fill(c); cv.drawPath(path, p)
    }

    private fun body(cv: Canvas) {
        val W = Color.WHITE
        when (kind) {
            "bear" -> { o(cv, 12f, 16f, 36f, 40f, W); o(cv, 64f, 16f, 88f, 40f, W); o(cv, 18f, 22f, 30f, 34f, 0xFFFFC9D6.toInt(), 0); o(cv, 70f, 22f, 82f, 34f, 0xFFFFC9D6.toInt(), 0)
                o(cv, 12f, 24f, 88f, 90f, W); fill(0xFFE04A4A.toInt()); cv.drawRoundRect(22f, 80f, 78f, 91f, 5f, 5f, p); fill(W); cv.drawRect(34f, 80f, 41f, 91f, p); cv.drawRect(58f, 80f, 65f, 91f, p) }
            "cat" -> { poly(cv, W, 14f, 40f, 18f, 10f, 42f, 26f); poly(cv, W, 86f, 40f, 82f, 10f, 58f, 26f); o(cv, 10f, 26f, 90f, 90f, W)
                line(0xFFB9C0D6.toInt(), 2f); cv.drawLine(6f, 56f, 20f, 56f, p); cv.drawLine(6f, 64f, 20f, 64f, p); cv.drawLine(80f, 56f, 94f, 56f, p); cv.drawLine(80f, 64f, 94f, 64f, p)
                fill(0xFFE04A4A.toInt()); cv.drawRoundRect(34f, 82f, 66f, 88f, 3f, 3f, p); fill(0xFFFFC933.toInt()); cv.drawCircle(50f, 90f, 4f, p) }
            "robot" -> { line(0xFF9AA6C0.toInt(), 3f); cv.drawLine(50f, 8f, 50f, 22f, p); fill(0xFFFF5C6C.toInt()); cv.drawCircle(50f, 8f, 5f, p)
                fill(0xFFE3E9F5.toInt()); cv.drawRoundRect(10f, 22f, 90f, 88f, 22f, 22f, p); fill(0xFF1D2440.toInt()); cv.drawRoundRect(18f, 32f, 82f, 78f, 14f, 14f, p) }
            "ghost" -> { val g = Path().apply { moveTo(12f, 90f); lineTo(12f, 48f); cubicTo(12f, 20f, 30f, 12f, 50f, 12f); cubicTo(70f, 12f, 88f, 20f, 88f, 48f); lineTo(88f, 90f)
                lineTo(75f, 82f); lineTo(62f, 90f); lineTo(50f, 82f); lineTo(37f, 90f); lineTo(25f, 82f); close() }; fill(0xFFF1F1FF.toInt()); cv.drawPath(g, p); line(0xFFC9C9EC.toInt(), 2f); cv.drawPath(g, p) }
            "axo" -> { line(0xFFFF6F9C.toInt(), 6f); for (y in listOf(30f, 42f, 54f)) { cv.drawLine(20f, y, 4f, y - (42f - y) / 2 - 6f, p); cv.drawLine(80f, y, 96f, y - (42f - y) / 2 - 6f, p) }
                o(cv, 12f, 26f, 88f, 90f, 0xFFFFB3CC.toInt(), 0xFFFF8FB3.toInt()); o(cv, 24f, 64f, 76f, 88f, 0xFFFFE0EA.toInt(), 0) }
            else -> { poly(cv, 0xFFFFA24D.toInt(), 12f, 52f, 4f, 22f, 36f, 36f); poly(cv, 0xFFFFA24D.toInt(), 88f, 52f, 96f, 22f, 64f, 36f)
                poly(cv, 0xFFFF7A3D.toInt(), 32f, 24f, 36f, 8f, 46f, 22f); poly(cv, 0xFFFF7A3D.toInt(), 68f, 24f, 64f, 8f, 54f, 22f)
                o(cv, 14f, 26f, 86f, 90f, 0xFFFF7A3D.toInt(), 0xFFE25A22.toInt()); o(cv, 30f, 64f, 70f, 88f, 0xFFFFD9A6.toInt(), 0) }
        }
    }

    private fun face(cv: Canvas) {
        val c = if (kind == "robot") 0xFF7FF6FF.toInt() else ink
        if (kind != "robot") { fill(0xB3FFB3C7.toInt()); cv.drawOval(19f, 59f, 31f, 67f, p); cv.drawOval(69f, 59f, 81f, 67f, p) }
        val L = RectF(30f, 46f, 42f, 58f); val R = RectF(58f, 46f, 70f, 58f)
        fun txt(s: String, col: Int) { fill(col); p.textSize = 20f; cv.drawText(s, 36f, 59f, p); cv.drawText(s, 64f, 59f, p) }
        fun dots(r: Float) { fill(c); cv.drawCircle(36f, 52f, r, p); cv.drawCircle(64f, 52f, r, p); fill(Color.WHITE); cv.drawCircle(37.6f, 50.4f, 1.7f, p); cv.drawCircle(65.6f, 50.4f, 1.7f, p) }
        when (emo) {
            "happy", "laugh" -> { line(c, 3.5f); cv.drawArc(L, 200f, 140f, false, p); cv.drawArc(R, 200f, 140f, false, p) }
            "sleepy" -> { line(c, 3.5f); cv.drawArc(L, 20f, 140f, false, p); cv.drawArc(R, 20f, 140f, false, p) }
            "love" -> txt("♥", 0xFFFF4D6D.toInt())
            "star" -> txt("★", 0xFFFFC933.toInt())
            "angry" -> { dots(4.5f); line(c, 3.5f); cv.drawLine(28f, 44f, 43f, 49f, p); cv.drawLine(72f, 44f, 57f, 49f, p) }
            "shock" -> { fill(Color.WHITE); cv.drawCircle(36f, 52f, 8f, p); cv.drawCircle(64f, 52f, 8f, p); line(c, 2f); cv.drawCircle(36f, 52f, 8f, p); cv.drawCircle(64f, 52f, 8f, p); fill(c); cv.drawCircle(36f, 52f, 2.6f, p); cv.drawCircle(64f, 52f, 2.6f, p) }
            "dizzy" -> { line(c, 3.5f); cv.drawLine(31f, 47f, 41f, 57f, p); cv.drawLine(41f, 47f, 31f, 57f, p); cv.drawLine(59f, 47f, 69f, 57f, p); cv.drawLine(69f, 47f, 59f, 57f, p) }
            else -> dots(5f)
        }
        when (emo) {
            "laugh", "star" -> { fill(c); cv.drawArc(RectF(39f, 52f, 61f, 76f), 0f, 180f, true, p) }
            "shock", "sleepy" -> { fill(c); cv.drawCircle(50f, 68f, 4f, p) }
            "angry" -> { line(c, 3f); cv.drawArc(RectF(43f, 66f, 57f, 80f), 200f, 140f, false, p) }
            "dizzy" -> { line(c, 3f); val w = Path().apply { moveTo(42f, 67f); quadTo(46f, 62f, 50f, 67f); quadTo(54f, 72f, 58f, 67f) }; cv.drawPath(w, p) }
            else -> { line(c, 3f); cv.drawArc(RectF(43f, 55f, 57f, 71f), 20f, 140f, false, p) }
        }
    }

    override fun onDraw(cv: Canvas) {
        val now = SystemClock.uptimeMillis(); val s = petPx
        if (emo != "happy" && !sleeping && now > emoUntil) emo = "happy"
        val bob = if (sleeping) sin(now / 900.0).toFloat() * 1.5f else sin(now / 400.0).toFloat() * 3f
        cv.save(); cv.translate((width - s) / 2f, height - s - 4f); cv.scale(s / 100f, s / 100f)
        if (now < spinUntil) cv.rotate((1f - (spinUntil - now) / 600f) * 360f, 50f, 55f)
        cv.translate(0f, bob); body(cv); face(cv); cv.restore()
        val sy = say
        if (bubblesOn && sy != null && now < sayUntil) {
            p.style = Paint.Style.FILL; p.textSize = s * 0.16f
            val m = p.measureText(sy); if (m > width - 24f) p.textSize *= (width - 24f) / m
            val w = p.measureText(sy) + 28f; val top = height - s - p.textSize * 2.6f
            fill(Color.WHITE); cv.drawRoundRect(width / 2f - w / 2, top, width / 2f + w / 2, top + p.textSize * 1.9f, 24f, 24f, p)
            fill(ink); cv.drawText(sy, width / 2f, top + p.textSize * 1.3f, p)
        }
        val it = pts.iterator(); p.textSize = s * 0.25f
        while (it.hasNext()) { val t = it.next(); t.y -= 3f; t.life--; if (t.life <= 0) it.remove() else { p.alpha = 255; fill(Color.WHITE); cv.drawText(t.ch, t.x, t.y, p) } }
    }
}
