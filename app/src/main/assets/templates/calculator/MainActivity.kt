package com.generated.app

import android.app.Activity
import android.os.Bundle
import android.widget.*

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(40, 80, 40, 40); fitsSystemWindows = true }
        val a = EditText(this).apply { hint = "العدد الأول"; inputType = 12290 }
        val b = EditText(this).apply { hint = "العدد الثاني"; inputType = 12290 }
        val result = TextView(this).apply { textSize = 30f }
        box.addView(a); box.addView(b)
        for (op in listOf("+", "-", "×", "÷")) box.addView(Button(this).apply {
            text = op
            setOnClickListener {
                val x = a.text.toString().toDoubleOrNull()
                val y = b.text.toString().toDoubleOrNull()
                result.text = if (x == null || y == null) "أدخل عددين"
                else if (op == "÷" && y == 0.0) "لا يمكن القسمة على صفر"
                else when (op) { "+" -> x + y; "-" -> x - y; "×" -> x * y; else -> x / y }.toString()
            }
        })
        box.addView(result)
        setContentView(ScrollView(this).apply { addView(box) })
    }
}
