package com.skvision.launcher

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import android.os.Handler
import android.os.Looper
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : Activity() {
    private val cyan = Color.rgb(52, 220, 255)
    private val background = Color.rgb(4, 10, 22)
    private lateinit var appList: LinearLayout
    private lateinit var search: EditText
    private lateinit var clock: TextView
    private var allApps: List<Pair<String, Intent>> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = background
        window.navigationBarColor = background
        buildScreen()
        loadApps()
        updateClock()
    }

    private fun buildScreen() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(22, 28, 22, 18)
            setBackgroundColor(background)
        }

        val header = TextView(this).apply {
            text = "S K   V I S I O N"
            setTextColor(cyan)
            textSize = 24f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
        }
        root.addView(header, matchWrap())

        clock = TextView(this).apply {
            setTextColor(Color.WHITE)
            textSize = 16f
            gravity = Gravity.CENTER
            setPadding(0, 12, 0, 18)
        }
        root.addView(clock, matchWrap())

        val status = TextView(this).apply {
            text = "SYSTEM ONLINE  •  ANDROID LAUNCHER"
            setTextColor(cyan)
            textSize = 11f
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 18)
        }
        root.addView(status, matchWrap())

        search = EditText(this).apply {
            hint = "Search installed apps"
            setHintTextColor(Color.LTGRAY)
            setTextColor(Color.WHITE)
            textSize = 15f
            singleLine = true
            setBackgroundColor(Color.rgb(16, 31, 48))
            setPadding(16, 10, 16, 10)
            addTextChangedListener(SimpleTextWatcher { renderApps(it) })
        }
        root.addView(search, matchWrap())

        val actions = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }
        val refresh = makeButton("REFRESH") { loadApps() }
        val vr = makeButton("VR VIEW") { showVrPreview() }
        actions.addView(refresh, LinearLayout.LayoutParams(0, dp(48), 1f).apply { setMargins(0, 12, 6, 12) })
        actions.addView(vr, LinearLayout.LayoutParams(0, dp(48), 1f).apply { setMargins(6, 12, 0, 12) })
        root.addView(actions, matchWrap())

        val label = TextView(this).apply {
            text = "APPLICATIONS"
            setTextColor(cyan)
            textSize = 13f
            typeface = Typeface.DEFAULT_BOLD
            setPadding(2, 8, 0, 10)
        }
        root.addView(label, matchWrap())

        val scroll = ScrollView(this)
        appList = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        scroll.addView(appList)
        root.addView(scroll, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
        ))

        setContentView(root)
    }

    private fun loadApps() {
        val launcher = Intent(Intent.ACTION_MAIN, null).addCategory(Intent.CATEGORY_LAUNCHER)
        allApps = packageManager.queryIntentActivities(launcher, 0)
            .mapNotNull { info ->
                val name = info.loadLabel(packageManager)?.toString() ?: return@mapNotNull null
                val intent = packageManager.getLaunchIntentForPackage(info.activityInfo.packageName)
                    ?: return@mapNotNull null
                name to intent
            }
            .distinctBy { it.first }
            .sortedBy { it.first.lowercase(Locale.getDefault()) }
        renderApps(search.text.toString())
    }

    private fun renderApps(query: String) {
        if (!::appList.isInitialized) return
        appList.removeAllViews()
        val matches = allApps.filter { it.first.contains(query, ignoreCase = true) }
        matches.forEach { (name, intent) ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(12, 5, 8, 5)
                setBackgroundColor(Color.rgb(11, 24, 39))
            }
            val title = TextView(this).apply {
                text = name
                setTextColor(Color.WHITE)
                textSize = 15f
            }
            row.addView(title, LinearLayout.LayoutParams(0, dp(52), 1f))
            val open = makeButton("OPEN") {
                try { startActivity(intent) }
                catch (_: Exception) { Toast.makeText(this, "Unable to open this app", Toast.LENGTH_SHORT).show() }
            }
            row.addView(open, LinearLayout.LayoutParams(dp(82), dp(42)))
            val params = matchWrap().apply { setMargins(0, 0, 0, dp(8)) }
            appList.addView(row, params)
        }
        if (matches.isEmpty()) {
            val empty = TextView(this).apply {
                text = "No matching apps found"
                setTextColor(Color.LTGRAY)
                setPadding(8, 24, 8, 24)
            }
            appList.addView(empty)
        }
    }

    private fun showVrPreview() {
        val intent = Intent(this, VrPreviewActivity::class.java)
        startActivity(intent)
    }

    private fun updateClock() {
        val formatter = SimpleDateFormat("EEE, dd MMM  •  hh:mm:ss a", Locale.getDefault())
        val handler = Handler(Looper.getMainLooper())
        val tick = object : Runnable {
            override fun run() {
                clock.text = formatter.format(Date())
                handler.postDelayed(this, 1000)
            }
        }
        handler.post(tick)
    }

    private fun makeButton(label: String, action: () -> Unit) = Button(this).apply {
        text = label
        textSize = 11f
        setTextColor(cyan)
        setBackgroundColor(Color.rgb(18, 48, 67))
        setOnClickListener { action() }
    }

    private fun matchWrap() = LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
    )
    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
}

class VrPreviewActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.BLACK
        window.navigationBarColor = Color.BLACK
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setBackgroundColor(Color.BLACK)
            setPadding(6, 18, 6, 18)
        }
        repeat(2) { index ->
            val panel = TextView(this).apply {
                text = if (index == 0) "SK VISION\n\nLEFT VIEW" else "SK VISION\n\nRIGHT VIEW"
                gravity = Gravity.CENTER
                textAlignment = TextView.TEXT_ALIGNMENT_CENTER
                setTextColor(Color.rgb(52, 220, 255))
                textSize = 17f
                setBackgroundColor(Color.rgb(5, 20, 34))
            }
            root.addView(panel, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f).apply {
                setMargins(3, 0, 3, 0)
            })
        }
        setContentView(root)
    }
}

private class SimpleTextWatcher(val onChange: (String) -> Unit) : android.text.TextWatcher {
    override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
    override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) { onChange(s?.toString() ?: "") }
    override fun afterTextChanged(s: android.text.Editable?) {}
}
