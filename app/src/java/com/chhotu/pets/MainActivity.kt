package com.chhotu.pets
import android.app.Activity
import android.content.*
import android.graphics.Typeface
import android.net.Uri
import android.os.*
import android.provider.Settings
import android.widget.*

object Prefs { fun sp(c: Context): SharedPreferences = c.getSharedPreferences("pet", 0) }

class MainActivity : Activity() {
    private lateinit var sp: SharedPreferences
    override fun onCreate(b: Bundle?) {
        super.onCreate(b); sp = Prefs.sp(this)
        val col = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(48, 120, 48, 80) }
        fun head(t: String) = col.addView(TextView(this).apply { text = t; textSize = 18f; setPadding(0, 48, 0, 8); setTypeface(null, Typeface.BOLD) })
        fun sw(t: String, k: String, d: Boolean) = col.addView(Switch(this).apply {
            text = t; isChecked = sp.getBoolean(k, d); setPadding(0, 16, 0, 16)
            setOnCheckedChangeListener { _, c -> sp.edit().putBoolean(k, c).apply() } })
        fun sk(t: String, k: String, lo: Int, hi: Int, d: Int, u: String) {
            val l = TextView(this).apply { text = "$t: ${sp.getInt(k, d)}$u" }
            val s = SeekBar(this).apply { max = hi - lo; progress = sp.getInt(k, d) - lo }
            s.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(sb: SeekBar?, p: Int, u2: Boolean) { sp.edit().putInt(k, p + lo).apply(); l.text = "$t: ${p + lo}$u" }
                override fun onStartTrackingTouch(sb: SeekBar?) {}
                override fun onStopTrackingTouch(sb: SeekBar?) {} })
            col.addView(l); col.addView(s)
        }
        val main = Switch(this).apply { text = "Pet screen par rakho"; textSize = 20f; isChecked = sp.getBoolean("on", false) }
        main.setOnCheckedChangeListener { bt, c ->
            if (c) {
                if (!Settings.canDrawOverlays(this)) {
                    bt.isChecked = false
                    startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
                    Toast.makeText(this, "Permission do, phir switch on karo", Toast.LENGTH_LONG).show()
                    return@setOnCheckedChangeListener
                }
                if (Build.VERSION.SDK_INT >= 33) requestPermissions(arrayOf("android.permission.POST_NOTIFICATIONS"), 1)
                sp.edit().putBoolean("on", true).apply()
                startForegroundService(Intent(this, PetService::class.java))
            } else { sp.edit().putBoolean("on", false).apply(); stopService(Intent(this, PetService::class.java)) }
        }
        col.addView(main)
        head("Pet chuno")
        val kinds = listOf("bear" to "🐻 Frost", "cat" to "🐱 Mochi", "robot" to "🤖 Beep", "ghost" to "👻 Mist", "axo" to "🦎 Lotl", "dragon" to "🐲 Cinder")
        val rg = RadioGroup(this)
        kinds.forEachIndexed { i, (k, n) -> rg.addView(RadioButton(this).apply { id = 100 + i; text = n; isChecked = sp.getString("kind", "bear") == k }) }
        rg.setOnCheckedChangeListener { _, id -> sp.edit().putString("kind", kinds[id - 100].first).apply() }
        col.addView(rg)
        head("Size & look")
        sk("Size", "size", 50, 200, 90, " dp"); sk("Opacity", "opacity", 30, 100, 100, "%")
        head("Behaviour")
        sw("Wander around (khud ghoome)", "wander", true)
        sk("Akela chhodo to soye", "sleep", 10, 300, 120, " s")
        sw("Speech bubbles", "bubbles", true); sk("Bubble time", "bubbleSec", 1, 8, 3, " s")
        sw("Effects (hearts, sparkles)", "effects", true); sw("Vibrate on touch", "vibrate", true)
        head("Battery")
        sw("Saver mode (15 fps)", "saver", false)
        col.addView(TextView(this).apply { text = "\nTip: Settings > Battery mein Chhotu Pets ko 'Unrestricted' kar do, taaki pet kabhi band na ho."; textSize = 13f })
        setContentView(ScrollView(this).apply { addView(col) })
    }
}
