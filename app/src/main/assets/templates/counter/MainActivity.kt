package com.generated.app

import android.app.Activity
import android.os.Bundle
import android.widget.*

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(40, 80, 40, 40); fitsSystemWindows = true }
        var count = 0
        val view = TextView(this).apply { text = "0"; textSize = 80f; gravity = 17 }
        box.addView(view)
        box.addView(Button(this).apply { text = "+1"; setOnClickListener { view.text = (++count).toString() } })
        box.addView(Button(this).apply { text = "تصفير"; setOnClickListener { count = 0; view.text = "0" } })
        setContentView(ScrollView(this).apply { addView(box) })
    }
}
