package com.generated.app

import android.app.Activity
import android.os.Bundle
import android.os.SystemClock
import android.widget.*

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(40, 80, 40, 40); fitsSystemWindows = true }
        fun label(s: String, size: Float = 20f) = TextView(this).apply { text = s; textSize = size }.also { box.addView(it) }
        fun button(s: String, action: () -> Unit) = Button(this).apply { text = s; setOnClickListener { action() } }.also { box.addView(it) }
        fun field(h: String, type: Int = 1) = EditText(this).apply { hint = h; inputType = type }.also { box.addView(it) }
        val clock = Chronometer(this).apply { textSize = 60f }
        box.addView(clock)
        var saved = 0L
        var running = false
        button("ابدأ / أوقف") {
            if (running) { saved = SystemClock.elapsedRealtime() - clock.base; clock.stop() }
            else { clock.base = SystemClock.elapsedRealtime() - saved; clock.start() }
            running = !running
        }
        button("تصفير") { saved = 0L; clock.base = SystemClock.elapsedRealtime() }
        setContentView(ScrollView(this).apply { addView(box) })
    }
}
