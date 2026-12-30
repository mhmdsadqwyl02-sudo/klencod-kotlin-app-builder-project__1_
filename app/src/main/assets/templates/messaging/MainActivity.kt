package com.generated.app

import android.app.Activity
import android.app.AlertDialog
import android.content.ClipData
import android.content.ClipboardManager
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.Editable
import android.text.InputType
import android.text.TextWatcher
import android.util.Base64
import android.view.Gravity
import android.view.HapticFeedbackConstants
import android.view.View
import android.widget.*
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest
import java.security.SecureRandom
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : Activity() {
    private val db by lazy { getSharedPreferences("glassy", MODE_PRIVATE) }
    private val dark get() = db.getBoolean("dark", true)
    private val ar get() = db.getBoolean("ar", true)
    private val fg get() = if (dark) Color.WHITE else Color.parseColor("#151A3A")
    private var chats = JSONArray()
    private var back: (() -> Unit)? = null
    private lateinit var footer: LinearLayout
    private lateinit var scroll: ScrollView

    private fun t(a: String, e: String) = if (ar) a else e
    private fun dp(n: Int) = (n * resources.displayMetrics.density).toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        chats = JSONArray(db.getString("chats", "[]"))
        splash()
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        val action = back
        if (action != null) action() else finish()
    }

    // ---------- نظام التصميم ----------
    private fun glass(alpha: Int = 40, radius: Int = 22) = GradientDrawable().apply {
        setColor(Color.argb(if (dark) alpha else alpha + 110, 255, 255, 255))
        cornerRadius = dp(radius).toFloat()
        setStroke(dp(1), Color.argb(80, 255, 255, 255))
    }

    private fun page(onBack: (() -> Unit)? = null): LinearLayout {
        back = onBack
        val colors = if (dark) intArrayOf(0xFF0B1033.toInt(), 0xFF1B2A6B.toInt(), 0xFF4B1D7A.toInt())
        else intArrayOf(0xFFE8EDFF.toInt(), 0xFFCFD9FF.toInt(), 0xFFE9D5FF.toInt())
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutDirection = if (ar) View.LAYOUT_DIRECTION_RTL else View.LAYOUT_DIRECTION_LTR
            background = GradientDrawable(GradientDrawable.Orientation.TL_BR, colors)
            fitsSystemWindows = true
        }
        val body = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(24), dp(18), dp(18))
        }
        scroll = ScrollView(this).apply { addView(body) }
        footer = LinearLayout(this).apply { setPadding(dp(10), dp(6), dp(10), dp(10)) }
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        root.addView(footer, LinearLayout.LayoutParams(-1, -2))
        setContentView(root)
        body.alpha = 0f
        body.animate().alpha(1f).setDuration(250).start()
        return body
    }

    private fun put(parent: LinearLayout, view: View, width: Int = -1, weight: Float = 0f) {
        val params = LinearLayout.LayoutParams(width, -2, weight)
        params.setMargins(dp(4), dp(6), dp(4), dp(6))
        parent.addView(view, params)
    }

    private fun label(s: String, size: Float = 16f) = TextView(this).apply {
        text = s
        textSize = size
        setTextColor(fg)
        gravity = Gravity.CENTER_HORIZONTAL
    }

    private fun card(s: String, action: () -> Unit) = TextView(this).apply {
        text = s
        textSize = 16f
        setTextColor(fg)
        gravity = Gravity.CENTER
        background = glass()
        setPadding(dp(16), dp(14), dp(16), dp(14))
        setOnClickListener {
            performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
            animate().scaleX(0.96f).scaleY(0.96f).setDuration(70).withEndAction {
                scaleX = 1f
                scaleY = 1f
                action()
            }.start()
        }
    }

    private fun field(hintText: String, type: Int = InputType.TYPE_CLASS_TEXT) = EditText(this).apply {
        hint = hintText
        inputType = type
        setTextColor(fg)
        setHintTextColor(Color.GRAY)
        background = glass(30, 16)
        setPadding(dp(16), dp(12), dp(16), dp(12))
    }

    private fun confirm(question: String, action: () -> Unit) {
        AlertDialog.Builder(this).setMessage(question)
            .setPositiveButton(t("نعم", "Yes")) { _, _ -> action() }
            .setNegativeButton(t("إلغاء", "Cancel"), null).show()
    }

    private fun toast(s: String) = Toast.makeText(this, s, Toast.LENGTH_SHORT).show()

    // ---------- البداية والتعريف ----------
    private fun splash() {
        val box = page()
        put(box, label("\n\n💬", 80f))
        put(box, label("GLASSY", 44f))
        put(box, label("Connect Beyond Limits"))
        put(box, ProgressBar(this))
        Handler(Looper.getMainLooper()).postDelayed({
            if (isFinishing) return@postDelayed
            when {
                db.getBoolean("logged", false) -> home()
                db.contains("hash") -> auth(false)
                else -> intro(0)
            }
        }, 1500)
    }

    private fun intro(i: Int) {
        val box = page(if (i > 0) ({ intro(i - 1) }) else null)
        val icons = listOf("💬", "🔒", "👥")
        val texts = listOf(
            t("دوّن محادثاتك في واجهة زجاجية", "Your chats in a glass interface"),
            t("بياناتك تبقى على جهازك", "Your data stays on your device"),
            t("المكالمات والمجموعات تحتاج إلى خادم، وليست في هذه النسخة", "Calls and groups need a server")
        )
        put(box, label("\n" + icons[i], 90f))
        put(box, label(texts[i], 22f))
        put(box, card(if (i < 2) t("التالي", "Next") else t("ابدأ الآن", "Start")) {
            if (i < 2) intro(i + 1) else auth(true)
        })
        if (i < 2) put(box, card(t("تخطي", "Skip")) { auth(true) })
    }

    // ---------- الحساب (محلي على الجهاز) ----------
    private fun hash(password: String, salt: String): String {
        var bytes = (salt + password).toByteArray()
        repeat(10000) { bytes = MessageDigest.getInstance("SHA-256").digest(bytes) }
        return Base64.encodeToString(bytes, Base64.NO_WRAP)
    }

    private fun auth(register: Boolean) {
        val box = page()
        put(box, label("GLASSY", 34f))
        put(box, label(if (register) t("إنشاء حساب", "Sign up") else t("تسجيل الدخول", "Log in"), 20f))
        val name = field(t("الاسم الكامل", "Full name"))
        val phone = field(t("رقم الهاتف مع مفتاح الدولة", "Phone with country code"), InputType.TYPE_CLASS_PHONE)
        val hidden = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
        val password = field(t("كلمة المرور", "Password"), hidden)
        if (register) put(box, name)
        put(box, phone)
        put(box, password)
        put(box, CheckBox(this).apply {
            text = t("إظهار كلمة المرور", "Show password")
            setTextColor(fg)
            setOnCheckedChangeListener { _, on ->
                password.inputType = if (on) InputType.TYPE_CLASS_TEXT else hidden
            }
        })
        put(box, card(t("متابعة", "Continue")) {
            val n = name.text.toString().trim()
            val p = phone.text.toString().replace(" ", "")
            val w = password.text.toString()
            if (register) {
                if (n.length < 2) name.error = t("اكتب اسمك", "Enter your name")
                else if (!p.matches(Regex("\\+?[0-9]{8,15}"))) phone.error = t("رقم غير صحيح", "Invalid number")
                else if (w.length < 8) password.error = t("8 أحرف على الأقل", "At least 8 characters")
                else {
                    val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
                    val s = Base64.encodeToString(salt, Base64.NO_WRAP)
                    db.edit().putString("name", n).putString("phone", p).putString("salt", s)
                        .putString("hash", hash(w, s)).putBoolean("logged", true).apply()
                    home()
                }
            } else if (p == db.getString("phone", "") &&
                hash(w, db.getString("salt", "")!!) == db.getString("hash", "")) {
                db.edit().putBoolean("logged", true).apply()
                home()
            } else toast(t("بيانات غير صحيحة", "Wrong details"))
        })
    }

    // ---------- المحادثات ----------
    private fun save() = db.edit().putString("chats", chats.toString()).apply()

    private fun home() {
        val box = page()
        put(box, label("GLASSY", 30f))
        put(box, label(t("أهلاً ", "Hello ") + db.getString("name", "")))
        val search = field(t("ابحث في الأسماء والرسائل", "Search names and messages"))
        put(box, search)
        var filter = "all"
        val list = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        fun fill() {
            list.removeAllViews()
            val query = search.text.toString().trim()
            for (i in 0 until chats.length()) {
                val chat = chats.getJSONObject(i)
                val messages = chat.getJSONArray("messages")
                val name = chat.getString("name")
                val found = name.contains(query, true) || (0 until messages.length()).any {
                    messages.getJSONObject(it).getString("text").contains(query, true)
                }
                val shown = when (filter) {
                    "fav" -> chat.optBoolean("fav")
                    "group" -> chat.optBoolean("group")
                    else -> true
                }
                if (!found || !shown || chat.optBoolean("archived") != (filter == "archived")) continue
                val last = if (messages.length() > 0)
                    messages.getJSONObject(messages.length() - 1).getString("text") else ""
                val star = if (chat.optBoolean("fav")) " ★" else ""
                val icon = if (chat.optBoolean("group")) "👥 " else ""
                val item = card("$icon$name$star\n$last") { chat(i) }
                item.maxLines = 2
                item.setOnLongClickListener {
                    val options = arrayOf(t("مفضلة / إلغاء", "Toggle favorite"), t("حذف", "Delete"), t("أرشفة / إلغاء", "Toggle archive"))
                    AlertDialog.Builder(this).setItems(options) { _, which ->
                        if (which == 0) {
                            chat.put("fav", !chat.optBoolean("fav"))
                            save()
                            fill()
                        } else if (which == 2) {
                            chat.put("archived", !chat.optBoolean("archived"))
                            save()
                            fill()
                        } else confirm(t("حذف المحادثة؟", "Delete chat?")) {
                            chats.remove(i)
                            save()
                            fill()
                        }
                    }.show()
                    true
                }
                put(list, item)
            }
            if (list.childCount == 0) put(list, label(t("لا توجد محادثات", "No chats")))
        }
        val tabs = LinearLayout(this)
        put(tabs, card(t("الكل", "All")) { filter = "all"; fill() }, 0, 1f)
        put(tabs, card(t("المفضلة", "Favorites")) { filter = "fav"; fill() }, 0, 1f)
        put(tabs, card(t("المجموعات", "Groups")) { filter = "group"; fill() }, 0, 1f)
        put(tabs, card(t("الأرشيف", "Archive")) { filter = "archived"; fill() }, 0, 1f)
        put(box, tabs)
        put(box, list)
        search.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) { fill() }
            override fun afterTextChanged(s: Editable?) {}
        })
        fill()
        put(footer, card("＋") {
            val input = EditText(this)
            AlertDialog.Builder(this).setTitle(t("اسم جهة الاتصال", "Contact name")).setView(input)
                .setPositiveButton(t("إضافة", "Add")) { _, _ ->
                    val name = input.text.toString().trim()
                    if (name.isNotEmpty()) {
                        chats.put(JSONObject().put("name", name).put("messages", JSONArray()))
                        save()
                        chat(chats.length() - 1)
                    }
                }.show()
        }, 0, 1f)
        put(footer, card("👥＋") { newGroup() }, 0, 1f)
        put(footer, card("◎") { statuses() }, 0, 1f)
        put(footer, card("👤") { profile() }, 0, 1f)
        put(footer, card("⚙") { settings() }, 0, 1f)
    }

    private fun chat(index: Int) {
        val box = page { home() }
        val chat = chats.getJSONObject(index)
        val messages = chat.getJSONArray("messages")
        put(box, card("‹  " + chat.getString("name")) { home() })
        put(box, label(t("وضع محلي: الرسائل تُحفظ ولا تُرسل", "Local mode: saved, not sent"), 12f))
        for (i in 0 until messages.length()) {
            val message = messages.getJSONObject(i)
            val bubble = label(message.getString("text") + "\n" + message.getString("time"))
            bubble.background = glass(60, 18)
            bubble.setPadding(dp(14), dp(10), dp(14), dp(10))
            bubble.maxWidth = dp(280)
            bubble.setOnLongClickListener {
                val options = arrayOf(t("نسخ", "Copy"), t("تعديل", "Edit"), t("حذف", "Delete"))
                AlertDialog.Builder(this).setItems(options) { _, which ->
                    when (which) {
                        0 -> {
                            val clip = getSystemService(CLIPBOARD_SERVICE) as ClipboardManager
                            clip.setPrimaryClip(ClipData.newPlainText("message", message.getString("text")))
                        }
                        1 -> {
                            val input = EditText(this)
                            input.setText(message.getString("text"))
                            AlertDialog.Builder(this).setView(input)
                                .setPositiveButton(t("حفظ", "Save")) { _, _ ->
                                    val changed = input.text.toString().trim()
                                    if (changed.isNotEmpty()) {
                                        message.put("text", changed)
                                        save()
                                        chat(index)
                                    }
                                }.show()
                        }
                        else -> confirm(t("حذف الرسالة؟", "Delete message?")) {
                            messages.remove(i)
                            save()
                            chat(index)
                        }
                    }
                }.show()
                true
            }
            val params = LinearLayout.LayoutParams(-2, -2)
            params.gravity = Gravity.END
            params.setMargins(0, dp(4), 0, dp(4))
            box.addView(bubble, params)
        }
        val input = field(t("اكتب رسالة", "Message"))
        put(footer, input, 0, 1f)
        put(footer, card("➤") {
            val s = input.text.toString().trim()
            if (s.isNotEmpty()) {
                val time = SimpleDateFormat("HH:mm", Locale.US).format(Date())
                messages.put(JSONObject().put("text", s).put("time", time))
                save()
                chat(index)
            }
        }, -2)
        val view = scroll
        view.post { view.fullScroll(View.FOCUS_DOWN) }
    }

    private fun newGroup() {
        val layout = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val name = EditText(this).apply { hint = t("اسم المجموعة", "Group name") }
        val members = EditText(this).apply { hint = t("الأعضاء، بينهم فواصل", "Members, comma separated") }
        layout.addView(name)
        layout.addView(members)
        AlertDialog.Builder(this).setView(layout).setPositiveButton(t("إنشاء", "Create")) { _, _ ->
            val title = name.text.toString().trim()
            if (title.isNotEmpty()) {
                chats.put(JSONObject().put("name", title).put("group", true)
                    .put("members", members.text.toString()).put("messages", JSONArray()))
                save()
                chat(chats.length() - 1)
            }
        }.show()
    }

    private fun statuses() {
        val box = page { home() }
        val list = JSONArray(db.getString("statuses", "[]"))
        put(box, label(t("حالاتي", "My statuses"), 26f))
        val input = field(t("اكتب حالة", "Write a status"))
        put(box, input)
        put(box, card(t("نشر (على هذا الجهاز)", "Post (on this device)")) {
            val s = input.text.toString().trim()
            if (s.isNotEmpty()) {
                list.put(s)
                db.edit().putString("statuses", list.toString()).apply()
                statuses()
            }
        })
        for (i in list.length() - 1 downTo 0) put(box, card(list.getString(i)) {
            confirm(t("حذف الحالة؟", "Delete status?")) {
                list.remove(i)
                db.edit().putString("statuses", list.toString()).apply()
                statuses()
            }
        })
        put(box, card(t("رجوع", "Back")) { home() })
    }

    private fun profile() {
        val box = page { home() }
        put(box, label("👤", 70f))
        val name = field(t("الاسم الكامل", "Full name"))
        name.setText(db.getString("name", ""))
        val bio = field(t("النبذة", "Bio"))
        bio.setText(db.getString("bio", ""))
        put(box, name)
        put(box, bio)
        put(box, card(t("حفظ", "Save")) {
            db.edit().putString("name", name.text.toString().trim())
                .putString("bio", bio.text.toString().trim()).apply()
            toast(t("تم الحفظ", "Saved"))
        })
        put(box, card(t("رجوع", "Back")) { home() })
    }

    // ---------- الإعدادات ----------
    private fun settings() {
        val box = page { home() }
        put(box, label(t("الإعدادات", "Settings"), 26f))
        put(box, card(t("الوضع الداكن / الفاتح", "Dark / light")) {
            db.edit().putBoolean("dark", !dark).apply()
            settings()
        })
        put(box, card("العربية / English") {
            db.edit().putBoolean("ar", !ar).apply()
            settings()
        })
        put(box, card(t("تسجيل الخروج", "Log out")) {
            confirm(t("تسجيل الخروج؟", "Log out?")) {
                db.edit().putBoolean("logged", false).apply()
                auth(false)
            }
        })
        put(box, card(t("حذف الحساب", "Delete account")) {
            confirm(t("سيُحذف الحساب وكل الرسائل. متأكد؟", "Delete everything?")) {
                db.edit().clear().apply()
                chats = JSONArray()
                auth(true)
            }
        })
        put(box, card(t("رجوع", "Back")) { home() })
    }
}
