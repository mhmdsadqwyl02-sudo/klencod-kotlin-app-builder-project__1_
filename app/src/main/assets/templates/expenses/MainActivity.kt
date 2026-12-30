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
        val store = getPreferences(MODE_PRIVATE)
        var total = store.getFloat("total", 0f)
        val sum = label("مجموع المصروفات: $total", 24f)
        val amount = field("المبلغ", 8194)
        fun update() {
            store.edit().putFloat("total", total).apply()
            sum.text = "مجموع المصروفات: $total"
        }
        button("إضافة") {
            total += amount.text.toString().toFloatOrNull() ?: 0f
            amount.setText("")
            update()
        }
        button("تصفير") { total = 0f; update() }
        setContentView(ScrollView(this).apply { addView(box) })
    }
}
