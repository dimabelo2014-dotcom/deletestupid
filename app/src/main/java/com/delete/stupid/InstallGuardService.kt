package com.delete.stupid

import android.accessibilityservice.AccessibilityService
import android.os.SystemClock
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

class InstallGuardService : AccessibilityService() {
    private val installerPackages = setOf(
        "com.google.android.packageinstaller",
        "com.android.packageinstaller",
        "com.samsung.android.packageinstaller",
        "com.google.android.permissioncontroller"
    )
    private var lastBackActionAt = 0L

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return
        val sourcePackage = event.packageName?.toString() ?: return
        if (sourcePackage !in installerPackages) return

        val blockedPackage = getSharedPreferences(MainActivity.PREFS, MODE_PRIVATE)
            .getString(MainActivity.KEY_BLOCKED_PACKAGE, "com.example")
            ?.trim()
            .orEmpty()
        if (blockedPackage.isBlank()) return

        val root = rootInActiveWindow ?: return
        try {
            val visibleText = StringBuilder()
            collectVisibleText(root, visibleText)
            if (containsPackageName(visibleText.toString(), blockedPackage)) {
                val now = SystemClock.elapsedRealtime()
                if (now - lastBackActionAt >= BACK_ACTION_COOLDOWN_MS) {
                    lastBackActionAt = now
                    performGlobalAction(GLOBAL_ACTION_BACK)
                }
            }
        } catch (_: RuntimeException) {
            // Accessibility nodes can disappear while the installer redraws its window.
        } finally {
            root.recycle()
        }
    }

    private fun collectVisibleText(node: AccessibilityNodeInfo?, output: StringBuilder) {
        if (node == null) return
        node.text?.let { output.append(it).append(' ') }
        node.contentDescription?.let { output.append(it).append(' ') }
        for (index in 0 until node.childCount) {
            val child = node.getChild(index)
            try {
                collectVisibleText(child, output)
            } finally {
                child?.recycle()
            }
        }
    }

    private fun containsPackageName(text: String, packageName: String): Boolean {
        return text.contains(packageName, ignoreCase = false)
    }

    override fun onInterrupt() = Unit

    companion object {
        private const val BACK_ACTION_COOLDOWN_MS = 1_200L
    }
}
