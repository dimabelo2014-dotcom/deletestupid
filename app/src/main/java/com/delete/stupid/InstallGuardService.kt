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
    private var lastActionAt = 0L

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        val installer = event?.packageName?.toString() ?: return
        if (installer !in installerPackages) return

        val blockedPackage = getSharedPreferences(MainActivity.PREFS, MODE_PRIVATE)
            .getString(MainActivity.KEY_BLOCKED_PACKAGE, "com.example")
            ?.trim()
            .orEmpty()
        if (blockedPackage.isBlank()) return

        val root = try { rootInActiveWindow } catch (_: Exception) { null } ?: return
        try {
            if (!treeContainsPackage(root, blockedPackage, 0)) return

            val now = SystemClock.elapsedRealtime()
            if (now - lastActionAt < ACTION_COOLDOWN_MS) return
            lastActionAt = now

            val cancelButton = findCancelButton(root, 0)
            val actionAccepted = if (cancelButton != null) {
                try {
                    cancelButton.performAction(AccessibilityNodeInfo.ACTION_CLICK)
                } finally {
                    cancelButton.recycle()
                }
            } else {
                performGlobalAction(GLOBAL_ACTION_BACK)
            }
            android.util.Log.i("deletestupid", "Blocked package detected; cancel action accepted=$actionAccepted")
        } catch (_: Exception) {
            // Installer windows can be replaced while their accessibility tree is read.
        } finally {
            try { root.recycle() } catch (_: Exception) { }
        }
    }

    private fun treeContainsPackage(node: AccessibilityNodeInfo?, packageName: String, depth: Int): Boolean {
        if (node == null || depth > MAX_TREE_DEPTH) return false
        val visibleText = listOfNotNull(node.text?.toString(), node.contentDescription?.toString())
        val pattern = Regex("(?<![A-Za-z0-9_.])${Regex.escape(packageName)}(?![A-Za-z0-9_.])")
        if (visibleText.any { pattern.containsMatchIn(it) }) return true

        for (index in 0 until node.childCount.coerceAtMost(MAX_CHILDREN)) {
            val child = try { node.getChild(index) } catch (_: Exception) { null } ?: continue
            try {
                if (treeContainsPackage(child, packageName, depth + 1)) return true
            } finally {
                try { child.recycle() } catch (_: Exception) { }
            }
        }
        return false
    }

    private fun findCancelButton(node: AccessibilityNodeInfo?, depth: Int): AccessibilityNodeInfo? {
        if (node == null || depth > MAX_TREE_DEPTH) return null
        val labels = listOfNotNull(node.text?.toString(), node.contentDescription?.toString())
            .map { it.trim().lowercase() }
        val cancelLabels = setOf("cancel", "отмена", "отменить", "abbrechen", "annuler")
        if (node.isEnabled && node.isClickable && labels.any { it in cancelLabels }) {
            return AccessibilityNodeInfo.obtain(node)
        }

        for (index in 0 until node.childCount.coerceAtMost(MAX_CHILDREN)) {
            val child = try { node.getChild(index) } catch (_: Exception) { null } ?: continue
            val result = try {
                findCancelButton(child, depth + 1)
            } finally {
                try { child.recycle() } catch (_: Exception) { }
            }
            if (result != null) return result
        }
        return null
    }

    override fun onInterrupt() = Unit

    companion object {
        private const val ACTION_COOLDOWN_MS = 1_500L
        private const val MAX_TREE_DEPTH = 20
        private const val MAX_CHILDREN = 60
    }
}
