package com.generated.app

import android.app.Activity
import android.os.Bundle
import android.widget.*

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val withSum = __SUM__
        val withCheck = __CHECK__
        val store = getPreferences(MODE_PRIVATE)
        val items = store.getString("items", "")!!.split("\n").filter { it.isNotEmpty() }.toMutableList()
        val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(40, 80, 40, 40); fitsSystemWindows = true }
        val title = TextView(this).apply { text = "__TITLE__"; textSize = 26f }
        val first = EditText(this).apply { hint = "__FIRST__" }
        val second = EditText(this).apply { hint = "__SECOND__" }
        val search = EditText(this).apply { hint = "بحث" }
        val total = TextView(this)
        val list = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        fun draw() {
            store.edit().putString("items", items.joinToString("\n")).apply()
            list.removeAllViews()
            var sum = 0.0
            for (i in items.indices) {
                val parts = items[i].split("\t")
                if (withSum) sum += parts[2].toDoubleOrNull() ?: 0.0
                if (!parts[1].contains(search.text.toString(), true) && !parts[2].contains(search.text.toString(), true)) continue
                val mark = if (withCheck && parts[0] == "1") "✓ " else ""
                list.addView(Button(this).apply {
                    text = "$mark${parts[1]}  |  ${parts[2]}"
                    isAllCaps = false
                    setOnClickListener {
                        if (withCheck) {
                            items[i] = listOf(if (parts[0] == "1") "0" else "1", parts[1], parts[2]).joinToString("\t")
                            draw()
                        }
                    }
                    setOnLongClickListener { items.removeAt(i); draw(); true }
                })
            }
            total.text = if (withSum) "المجموع: $sum" else "العدد: ${items.size}"
        }
        for (v in listOf(title, first, second)) box.addView(v)
        box.addView(Button(this).apply {
            text = "إضافة (للحذف اضغط مطولاً)"
            setOnClickListener {
                val a = first.text.toString().replace("\t", " ").replace("\n", " ").trim()
                val b = second.text.toString().replace("\t", " ").replace("\n", " ").trim()
                if (a.isNotEmpty()) {
                    items.add("0\t$a\t$b")
                    first.setText("")
                    second.setText("")
                    draw()
                }
            }
        })
        box.addView(search)
        box.addView(Button(this).apply { text = "ابحث"; setOnClickListener { draw() } })
        box.addView(total)
        box.addView(list)
        draw()
        setContentView(ScrollView(this).apply { addView(box) })
    }
}
