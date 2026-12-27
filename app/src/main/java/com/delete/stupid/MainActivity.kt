package com.delete.stupid

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val layout = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(32, 48, 32, 32) }
        layout.addView(TextView(this).apply { text = "deletestupid\n\nПроверка точного Package Name из списка разработчика. Android не предоставляет обычному приложению гарантированную блокировку установки." ; textSize = 18f })
        layout.addView(Button(this).apply { text = "Открыть специальные возможности"; setOnClickListener { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) } })
        setContentView(layout)
    }
}
