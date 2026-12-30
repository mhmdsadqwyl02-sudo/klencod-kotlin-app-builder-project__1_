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
        label("تسجيل الدخول", 28f)
        val email = field("البريد الإلكتروني", 33)
        val password = field("كلمة المرور", 129)
        val result = label("")
        button("دخول") {
            result.text = if (!email.text.contains("@")) "بريد غير صحيح"
            else if (password.text.length < 8) "كلمة المرور 8 أحرف على الأقل"
            else "البيانات مكتوبة بشكل صحيح (لا يوجد خادم للتحقق)"
        }
        setContentView(ScrollView(this).apply { addView(box) })
    }
}
