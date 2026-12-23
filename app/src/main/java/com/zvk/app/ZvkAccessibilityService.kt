package com.zvk.app
import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

class ZvkAccessibilityService : AccessibilityService() {

    companion object {
        @Volatile var instance: ZvkAccessibilityService? = null
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}
    override fun onInterrupt() {}

    override fun onDestroy() {
        instance = null
        super.onDestroy()
    }

    fun runAction(action: String): Boolean {
        val root = rootInActiveWindow ?: return false
        return when (action) {
            "like" -> clickByHints(root, listOf("like", "heart", "double tap", "पसंद"))
            "play_video" -> clickByHints(root, listOf("play video", "play", "resume", "चलाएं"))
            "pause_video" -> clickByHints(root, listOf("pause video", "pause", "रोकें"))
            "next_video" -> clickByHints(root, listOf("next video", "next", "अगला")) || swipe(up = true)
            "scroll_down" -> swipe(up = true)
            "scroll_up" -> swipe(up = false)
            else -> false
        }
    }

    private fun clickByHints(node: AccessibilityNodeInfo?, hints: List<String>): Boolean {
        if (node == null) return false
        val desc = (node.contentDescription?.toString() ?: "").lowercase()
        val text = (node.text?.toString() ?: "").lowercase()
        if (hints.any { desc.contains(it) || text.contains(it) }) {
            var target: AccessibilityNodeInfo? = node
            while (target != null) {
                if (target.isClickable) return target.performAction(AccessibilityNodeInfo.ACTION_CLICK)
                target = target.parent
            }
        }
        for (i in 0 until node.childCount) {
            if (clickByHints(node.getChild(i), hints)) return true
        }
        return false
    }

    private fun swipe(up: Boolean): Boolean {
        val dm = resources.displayMetrics
        val x = dm.widthPixels / 2f
        val startY = if (up) dm.heightPixels * 0.78f else dm.heightPixels * 0.25f
        val endY = if (up) dm.heightPixels * 0.22f else dm.heightPixels * 0.78f
        val path = Path().apply { moveTo(x, startY); lineTo(x, endY) }
        val gesture = GestureDescription.Builder()
            .addStroke(GestureDescription.StrokeDescription(path, 0, 220))
            .build()
        return dispatchGesture(gesture, null, null)
    }
}
