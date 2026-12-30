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
        val questions = listOf("5 + 7 = ؟" to "12", "عاصمة فرنسا؟" to "باريس", "عدد أيام الأسبوع؟" to "7")
        var index = 0
        var score = 0
        val question = label(questions[0].first, 26f)
        val answer = field("إجابتك")
        val result = label("")
        button("تأكيد") {
            if (index < questions.size) {
                if (answer.text.toString().trim() == questions[index].second) score++
                index++
                answer.setText("")
                if (index < questions.size) question.text = questions[index].first
                else result.text = "نتيجتك: $score من ${questions.size}"
            }
        }
        setContentView(ScrollView(this).apply { addView(box) })
    }
}
