package com.dotai

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import java.util.regex.Pattern

class ScreenContextAccessibilityService : AccessibilityService() {
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // Deliberately do not collect or transmit screen content in the background.
    }
    override fun onInterrupt() = Unit
    override fun onServiceConnected() { instance = this }

    fun findVisibleUrl(): String? {
        val root = rootInActiveWindow ?: return null
        val visibleText = mutableListOf<String>()
        collectText(root, visibleText, 0)
        val pattern = Pattern.compile("(https?://[^\\s<>\"']+|(?:www\\.)?[a-zA-Z0-9-]+\\.[a-zA-Z]{2,}(?:/[^\\s<>\"']*)?)")
        for (text in visibleText) {
            val matcher = pattern.matcher(text)
            if (matcher.find()) {
                var candidate = matcher.group() ?: continue
                if (!candidate.startsWith("http")) candidate = "https://$candidate"
                return candidate.trimEnd('.', ',', ')', ']')
            }
        }
        return null
    }

    private fun collectText(node: AccessibilityNodeInfo, out: MutableList<String>, depth: Int) {
        if (depth > 18) return
        node.text?.toString()?.let(out::add)
        node.contentDescription?.toString()?.let(out::add)
        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            collectText(child, out, depth + 1)
            child.recycle()
        }
    }

    companion object {
        @Volatile var instance: ScreenContextAccessibilityService? = null
            private set
    }
}
