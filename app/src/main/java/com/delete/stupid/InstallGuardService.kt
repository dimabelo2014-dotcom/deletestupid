package com.delete.stupid

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent

class InstallGuardService : AccessibilityService() {
    private val blockedPackages = setOf("com.example")
    private val installers = setOf("com.google.android.packageinstaller", "com.android.packageinstaller", "com.samsung.android.packageinstaller")

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null || event.packageName?.toString() !in installers) return
        val root = rootInActiveWindow ?: return
        try {
            val text = StringBuilder()
            fun walk(node: android.view.accessibility.AccessibilityNodeInfo?) {
                if (node == null) return
                node.text?.let { text.append(it).append(' ') }
                node.contentDescription?.let { text.append(it).append(' ') }
                for (i in 0 until node.childCount) walk(node.getChild(i))
            }
            walk(root)
            if (blockedPackages.any { text.contains(it) }) {
                // Best-effort only. No reliable package-install cancellation API exists for ordinary apps.
                performGlobalAction(GLOBAL_ACTION_BACK)
            }
        } catch (_: Exception) { }
    }
    override fun onInterrupt() = Unit
}
