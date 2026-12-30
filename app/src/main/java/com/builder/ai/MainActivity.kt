package com.builder.ai

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.View
import android.widget.*
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

class MainActivity : Activity() {
    private val db by lazy { getSharedPreferences("chats", MODE_PRIVATE) }
    private var chats = JSONArray()
    private var current = -1
    private var pending: JSONObject? = null
    private lateinit var list: LinearLayout
    private lateinit var scroll: ScrollView
    private lateinit var drawer: ScrollView
    private lateinit var history: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        chats = JSONArray(db.getString("all", "[]"))
        val root = column().apply { setBackgroundColor(Color.parseColor("#14142B")) }
        val top = LinearLayout(this)
        top.addView(button("☰") { showHistory() })
        top.addView(text("صانع التطبيقات").apply { textSize = 20f })
        list = column()
        scroll = ScrollView(this).apply { addView(list) }
        val bar = LinearLayout(this)
        val input = EditText(this).apply {
            hint = "صف التطبيق الذي تريده"
            setTextColor(Color.WHITE)
            setHintTextColor(Color.GRAY)
            maxLines = 5
        }
        bar.addView(input, LinearLayout.LayoutParams(0, -2, 1f))
        bar.addView(button("➤") {
            val s = input.text.toString().trim()
            if (s.isNotEmpty()) { input.setText(""); send(s) }
        })
        root.addView(top)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        root.addView(bar)
        history = column()
        drawer = ScrollView(this).apply {
            setBackgroundColor(Color.parseColor("#22224A"))
            visibility = View.GONE
            isClickable = true
            addView(history)
        }
        val frame = FrameLayout(this).apply { layoutDirection = View.LAYOUT_DIRECTION_RTL; fitsSystemWindows = true }
        frame.addView(root)
        frame.addView(drawer, FrameLayout.LayoutParams((resources.displayMetrics.widthPixels * 0.8).toInt(), -1))
        setContentView(frame)
        current = chats.length() - 1
        render()
    }

    private fun column() = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(16, 16, 16, 16) }
    private fun text(s: String) = TextView(this).apply { text = s; textSize = 16f; setTextColor(Color.WHITE); setPadding(28, 22, 28, 22) }
    private fun button(s: String, action: () -> Unit) = Button(this).apply { text = s; isAllCaps = false; setOnClickListener { action() } }

    private fun showHistory() {
        history.removeAllViews()
        history.addView(button("✕ إغلاق") { drawer.visibility = View.GONE })
        history.addView(button("＋ محادثة جديدة") { current = -1; drawer.visibility = View.GONE; render() })
        history.addView(button("استيراد حزمة قوالب ZIP") {
            startActivityForResult(Intent(Intent.ACTION_GET_CONTENT).setType("*/*"), 1)
        })
        for (i in chats.length() - 1 downTo 0) {
            val title = chats.getJSONArray(i).getJSONObject(0).getString("text").take(35)
            history.addView(button(title) { current = i; drawer.visibility = View.GONE; render() })
        }
        drawer.visibility = View.VISIBLE
    }

    private fun render() {
        list.removeAllViews()
        if (current < 0) {
            list.addView(text("ماذا تريد أن تبني؟\nأعمل بدون إنترنت من قوالب جاهزة: حاسبة، مهام، عداد، مراسلة، تسجيل دخول، مطعم، متجر، مصاريف، ساعة إيقاف، اختبار، وأكثر من 1000 تركيبة مثل: مهام المدرسة، مصاريف السيارات، مواعيد العيادة."))
            return
        }
        val messages = chats.getJSONArray(current)
        for (i in 0 until messages.length()) {
            val m = messages.getJSONObject(i)
            list.addView(text(m.getString("text")).apply {
                background = GradientDrawable().apply {
                    cornerRadius = 36f
                    setColor(Color.parseColor(if (m.optBoolean("mine")) "#5B3FD0" else "#2A2A55"))
                }
            }, LinearLayout.LayoutParams(-1, -2).apply { setMargins(8, 8, 8, 8) })
            if (m.has("template")) list.addView(button("⬇ تنزيل المشروع ZIP") {
                pending = m
                val save = Intent(Intent.ACTION_CREATE_DOCUMENT).setType("application/zip")
                    .putExtra(Intent.EXTRA_TITLE, "project.zip")
                startActivityForResult(save, 2)
            })
        }
        scroll.post { scroll.fullScroll(View.FOCUS_DOWN) }
    }

    private fun normal(s: String) = s.lowercase().replace(Regex("[أإآ]"), "ا").replace("ة", "ه")

    // القوالب المستوردة أولاً، ثم المدمجة
    private fun templates(): Map<String, Pair<String, String>> {
        val all = LinkedHashMap<String, Pair<String, String>>()
        File(filesDir, "packs").listFiles()?.forEach {
            val keys = File(it, "keywords.txt")
            val code = File(it, "MainActivity.kt")
            if (keys.exists() && code.exists()) all["+" + it.name] = keys.readText() to code.readText()
        }
        for (name in assets.list("templates")!!)
            all[name] = asset("templates/$name/keywords.txt") to asset("templates/$name/MainActivity.kt")
        return all
    }

    private fun asset(path: String) = assets.open(path).bufferedReader().use { it.readText() }

    // المدمج مع المستورد
    private fun words(name: String): List<String> {
        val extra = File(filesDir, name)
        val more = if (extra.exists()) extra.readLines() else emptyList()
        return (asset(name).lines() + more).map { it.trim() }.filter { it.length >= 3 }.distinct()
    }

    private fun generated(line: String, title: String): String {
        val p = line.filter { it !in "\"\\$" }.split(";")
        return asset("record.kt").replace("__TITLE__", title).replace("__FIRST__", p[1])
            .replace("__SECOND__", p[2]).replace("__SUM__", p[3]).replace("__CHECK__", p[4])
    }

    private fun send(description: String) {
        if (current < 0) { chats.put(JSONArray()); current = chats.length() - 1 }
        val messages = chats.getJSONArray(current)
        messages.put(JSONObject().put("text", description).put("mine", true))
        val wanted = normal(description)
        val best = templates().map { (name, value) ->
            name to value.first.split(",", "،", "\n").count { it.isNotBlank() && wanted.contains(normal(it.trim())) }
        }.maxByOrNull { it.second }
        val reply = JSONObject()
        val topic = words("topics.txt").filter { wanted.contains(normal(it).removePrefix("ال")) }
            .maxByOrNull { it.length }
        val kinds = words("kinds.txt").filter { it.split(";").size == 5 }
        val kind = kinds.indexOfFirst { line ->
            line.substringBefore(";").split("|").any { wanted.contains(normal(it)) }
        }
        val noTemplate = best == null || best.second == 0
        if (topic != null && (noTemplate || (kind >= 0 && description.length < 200))) {
            val line = kinds[if (kind >= 0) kind else 0]
            val title = line.substringBefore(";").substringBefore("|") + " " + topic
            reply.put("template", "gen").put("kind", line).put("name", title)
                .put("text", "جهزت مشروع «$title».")
        } else if (best == null || best.second == 0) {
            reply.put("text", "لا يوجد لدي قالب يناسب هذا الوصف. استورد حزمة تحتوي عليه.")
        } else {
            val name = Regex("(?:باسم|اسمه)\\s+([^\\s،,.]+)").find(description)?.groupValues?.get(1) ?: "تطبيقي"
            reply.put("template", best.first).put("name", name)
                .put("text", "جهزت مشروع «$name» من قالب ${best.first}. قد لا يشمل كل ما في وصفك.")
        }
        messages.put(reply)
        db.edit().putString("all", chats.toString()).apply()
        render()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        val uri = data?.data ?: return
        if (resultCode != RESULT_OK) return
        try {
            if (requestCode == 1) {
                var count = 0
                ZipInputStream(contentResolver.openInputStream(uri)).use { zip ->
                    while (true) {
                        val entry = zip.nextEntry ?: break
                        val parts = entry.name.split("/")
                        val file = parts.last()
                        if (file == "topics.txt" || file == "kinds.txt") {
                            File(filesDir, file).writeBytes(zip.readBytes())
                            count++
                            continue
                        }
                        if (entry.isDirectory || parts.size < 2 || file !in listOf("keywords.txt", "MainActivity.kt")) continue
                        val folder = parts[parts.size - 2].replace(Regex("[^\\p{L}\\p{N}_-]"), "")
                        if (folder.isEmpty()) continue
                        val target = File(filesDir, "packs/$folder").apply { mkdirs() }
                        File(target, file).writeBytes(zip.readBytes())
                        if (file == "MainActivity.kt") count++
                    }
                }
                Toast.makeText(this, "تم استيراد $count ملف", Toast.LENGTH_LONG).show()
            } else {
                val m = pending ?: return
                val code = if (m.getString("template") == "gen") generated(m.getString("kind"), m.getString("name"))
                    else templates()[m.getString("template")]?.second ?: return
                val name = m.getString("name").replace(Regex("[<>&\"'@?\\\\]"), "")
                val files = mapOf(
                    "settings.gradle.kts" to asset("base/settings.gradle.kts"),
                    "build.gradle.kts" to asset("base/root.gradle.kts"),
                    "app/build.gradle.kts" to asset("base/app.gradle.kts").replace("__ID__", "com.generated.app"),
                    "app/src/main/AndroidManifest.xml" to asset("base/AndroidManifest.xml").replace("__NAME__", name),
                    "app/src/main/java/com/generated/app/MainActivity.kt" to code,
                    ".github/workflows/build.yml" to asset("base/build.yml")
                )
                ZipOutputStream(contentResolver.openOutputStream(uri)).use { zip ->
                    for ((path, content) in files) {
                        zip.putNextEntry(ZipEntry(path))
                        zip.write(content.toByteArray())
                        zip.closeEntry()
                    }
                }
                Toast.makeText(this, "تم حفظ المشروع", Toast.LENGTH_LONG).show()
            }
        } catch (e: Exception) {
            Toast.makeText(this, "حدث خطأ: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }
}