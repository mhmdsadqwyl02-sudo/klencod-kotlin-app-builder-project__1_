package com.generated.app

import android.app.Activity
import android.os.Bundle
import android.widget.*

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(40, 80, 40, 40); fitsSystemWindows = true }
        var total = 0
        val sum = TextView(this).apply { text = "المجموع: 0"; textSize = 24f }
        for ((name, price) in listOf("قهوة" to 10, "شاي" to 5, "كعك" to 8)) box.addView(Button(this).apply {
            text = "$name - $price"
            setOnClickListener { total += price; sum.text = "المجموع: $total" }
        })
        box.addView(sum)
        setContentView(ScrollView(this).apply { addView(box) })
    }
}
