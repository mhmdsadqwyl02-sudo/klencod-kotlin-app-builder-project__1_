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
        label("قائمة الطعام", 28f)
        var total = 0
        lateinit var sum: TextView
        for ((name, price) in listOf("برجر" to 25, "بيتزا" to 35, "سلطة" to 15, "عصير" to 10)) {
            button("$name - $price") { total += price; sum.text = "المجموع: $total" }
        }
        sum = label("المجموع: 0", 24f)
        button("تفريغ الطلب") { total = 0; sum.text = "المجموع: 0" }
        setContentView(ScrollView(this).apply { addView(box) })
    }
}
