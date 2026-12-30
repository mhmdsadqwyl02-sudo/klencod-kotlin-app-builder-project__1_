package com.generated.app

import android.app.Activity
import android.os.Bundle
import android.widget.*

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(40, 80, 40, 40); fitsSystemWindows = true }
        val store = getPreferences(MODE_PRIVATE)
        val items = store.getString("items", "")!!.split("\n").filter { it.isNotEmpty() }.toMutableList()
        val input = EditText(this).apply { hint = "مهمة أو ملاحظة جديدة" }
        val list = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        fun draw() {
            store.edit().putString("items", items.joinToString("\n")).apply()
            list.removeAllViews()
            items.forEachIndexed { i, item ->
                list.addView(Button(this).apply { text = item; setOnLongClickListener { items.removeAt(i); draw(); true } })
            }
        }
        box.addView(input)
        box.addView(Button(this).apply {
            text = "إضافة (اضغط مطولاً على العنصر لحذفه)"
            setOnClickListener {
                val s = input.text.toString().trim()
                if (s.isNotEmpty()) { items.add(s); input.setText(""); draw() }
            }
        })
        box.addView(list)
        draw()
        setContentView(ScrollView(this).apply { addView(box) })
    }
}
