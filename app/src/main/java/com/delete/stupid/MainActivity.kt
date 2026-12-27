package com.delete.stupid

import android.accessibilityservice.AccessibilityServiceInfo
import android.app.Activity
import android.content.ComponentName
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.accessibility.AccessibilityManager
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private lateinit var packageInput: EditText
    private lateinit var statusText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val prefs = getSharedPreferences(PREFS, MODE_PRIVATE)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 48, 32, 32)
        }

        root.addView(TextView(this).apply {
            text = "deletestupid"
            textSize = 26f
        })
        root.addView(TextView(this).apply {
            text = "Укажи точное имя пакета, которое нужно отслеживать. Приложение сможет лишь попытаться закрыть окно установки, если установщик покажет это имя. Android не предоставляет обычным приложениям надёжный API для отмены установки."
            textSize = 15f
            setPadding(0, 16, 0, 20)
        })

        packageInput = EditText(this).apply {
            hint = "Например: com.example.app"
            setSingleLine(true)
            setText(prefs.getString(KEY_BLOCKED_PACKAGE, "com.example") ?: "com.example")
        }
        root.addView(packageInput)

        root.addView(Button(this).apply {
            text = "Сохранить пакет"
            setOnClickListener {
                val value = packageInput.text.toString().trim()
                if (!PACKAGE_PATTERN.matches(value)) {
                    Toast.makeText(this@MainActivity, "Проверь формат имени пакета", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                prefs.edit().putString(KEY_BLOCKED_PACKAGE, value).apply()
                Toast.makeText(this@MainActivity, "Сохранено: $value", Toast.LENGTH_SHORT).show()
            }
        })

        root.addView(Button(this).apply {
            text = "Открыть специальные возможности"
            setOnClickListener {
                startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            }
        })

        statusText = TextView(this).apply {
            textSize = 14f
            setPadding(0, 18, 0, 0)
        }
        root.addView(statusText)
        setContentView(root)
    }

    override fun onResume() {
        super.onResume()
        if (::statusText.isInitialized) {
            statusText.text = if (isGuardEnabled()) {
                "Статус: служба наблюдения включена."
            } else {
                "Статус: служба наблюдения выключена. Включи deletestupid в специальных возможностях."
            }
        }
    }

    private fun isGuardEnabled(): Boolean {
        val manager = getSystemService(ACCESSIBILITY_SERVICE) as AccessibilityManager
        return manager.getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_ALL_MASK)
            .any { it.resolveInfo.serviceInfo.packageName == packageName &&
                it.resolveInfo.serviceInfo.name == InstallGuardService::class.java.name }
    }

    companion object {
        const val PREFS = "deletestupid_settings"
        const val KEY_BLOCKED_PACKAGE = "blocked_package"
        private val PACKAGE_PATTERN = Regex("[A-Za-z][A-Za-z0-9_]*(\\.[A-Za-z][A-Za-z0-9_]*)+")
    }
}
