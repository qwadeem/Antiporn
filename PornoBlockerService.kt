package com.example.antiporn

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

class PornBlockerService : AccessibilityService() {
    private val pornKeywords = listOf(
        "porn", "pornhub", "xvideos", "xnxx", "redtube", "youporn", "xhamster",
        "порно", "порн", "секс", "xxx", "hentai", "хентай", "порнуха", "порнушка",
        "дрочка", "ебля", "порнографія", "erotica", "onlyfans"
    )

    private val excludedKeywords = listOf(
        "github", "github.com", "github.io", "raw.githubusercontent.com", "gist.github.com"
    )

    private var lastBlockTime = 0L

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        event ?: return
        val packageName = event.packageName?.toString()?.lowercase() ?: ""

        if (excludedKeywords.any { packageName.contains(it) }) return

        val isBrowser = packageName.contains("chrome") ||
                packageName.contains("firefox") ||
                packageName.contains("browser") ||
                packageName.contains("opera") ||
                packageName.contains("brave") ||
                packageName.contains("yandex") ||
                packageName.contains("edge") ||
                packageName.contains("sec.android.app.sbrowser") ||
                packageName.contains("duckduckgo") ||
                packageName.contains("kiwi") ||
                packageName.contains("vivaldi") ||
                packageName.contains("web")

        if (!isBrowser) return

        val eventText = event.text.joinToString(" ").lowercase()
        if (excludedKeywords.any { eventText.contains(it) }) return

        val currentTime = System.currentTimeMillis()
        if (currentTime - lastBlockTime < 3000L) return

        val rootNode = rootInActiveWindow ?: event.source
        if (containsExcludedKeyword(rootNode)) return

        var foundPorn = false

        if (pornKeywords.any { eventText.contains(it) }) {
            foundPorn = true
        }

        if (!foundPorn && rootNode != null) {
            foundPorn = containsPornKeyword(rootNode)
        }

        if (foundPorn) {
            lastBlockTime = currentTime
            val intent = Intent(this, BlockActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            startActivity(intent)
        }
    }

    private fun containsExcludedKeyword(node: AccessibilityNodeInfo?): Boolean {
        if (node == null) return false

        val text = node.text?.toString()?.lowercase()
        if (text != null && text.isNotBlank() && excludedKeywords.any { text.contains(it) }) {
            return true
        }

        val contentDesc = node.contentDescription?.toString()?.lowercase()
        if (contentDesc != null && contentDesc.isNotBlank() && excludedKeywords.any { contentDesc.contains(it) }) {
            return true
        }

        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            if (containsExcludedKeyword(child)) {
                return true
            }
        }
        return false
    }

    private fun containsPornKeyword(node: AccessibilityNodeInfo?): Boolean {
        if (node == null) return false

        val text = node.text?.toString()?.lowercase()
        if (text != null && text.isNotBlank()) {
            if (pornKeywords.any { text.contains(it) }) return true
        }

        val contentDesc = node.contentDescription?.toString()?.lowercase()
        if (contentDesc != null && contentDesc.isNotBlank()) {
            if (pornKeywords.any { contentDesc.contains(it) }) return true
        }

        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            if (containsPornKeyword(child)) {
                return true
            }
        }
        return false
    }

    override fun onInterrupt() {}
}
