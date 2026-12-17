package com.littlecodesauce.rosawidget4

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

class RosaAccessibilityService : AccessibilityService() {

    companion object {
        @Volatile
        var instance: RosaAccessibilityService? = null
    }

    private val handler = Handler(Looper.getMainLooper())

    private var pendingMode: String? = null
    private var running = false
    private var attempts = 0
    private var entryTried = false

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
        AncWidgetProvider.updateAll(this, status = "服务已就绪")
    }

    override fun onDestroy() {
        instance = null
        super.onDestroy()
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        val mode = pendingMode ?: return
        if (mode.isBlank()) return

        val root = rootInActiveWindow ?: return
        if (root.packageName == RosaBridge.ROSA_PKG) {
            step()
        }
    }

    override fun onInterrupt() {
        running = false
    }

    fun requestMode(mode: String) {
        pendingMode = mode
        running = true
        attempts = 0
        entryTried = false

        AncWidgetProvider.updateAll(this, mode, "正在切换：${RosaBridge.label(mode)}")

        openRosaLink()

        handler.removeCallbacksAndMessages(null)
        handler.postDelayed({ step() }, 350)
    }

    private fun openRosaLink() {
        val launchIntent = packageManager.getLaunchIntentForPackage(RosaBridge.ROSA_PKG)

        if (launchIntent == null) {
            finish("找不到 ROSELINK")
            return
        }

        launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)

        try {
            startActivity(launchIntent)
        } catch (_: Throwable) {
            finish("打不开 ROSELINK")
        }
    }

    private fun step() {
        val mode = pendingMode ?: return
        if (!running) return

        val root = rootInActiveWindow

        if (root == null || root.packageName != RosaBridge.ROSA_PKG) {
            retry()
            return
        }

        val direct = findBest(root, keywordsFor(mode))

        if (direct != null) {
            val ok = direct.performAction(AccessibilityNodeInfo.ACTION_CLICK)
            if (ok) {
                finish("已点击：${RosaBridge.label(mode)}", mode)
            } else {
                finish("找到按钮但点不动")
            }
            return
        }

        if (!entryTried && mode != RosaBridge.MODE_NORMAL) {
            val entry = findBest(
                root,
                listOf(
                    "降噪",
                    "ANC",
                    "噪声控制",
                    "声音模式",
                    "Sound Mode",
                    "Noise Cancellation",
                    "Noise Control"
                )
            )

            if (entry != null && entry.performAction(AccessibilityNodeInfo.ACTION_CLICK)) {
                entryTried = true
                handler.postDelayed({ step() }, 700)
                return
            }
        }

        retry()
    }

    private fun retry() {
        if (attempts < 24) {
            attempts++
            handler.postDelayed({ step() }, 500)
        } else {
            finish("没找到按钮，先在 ROSELINK 里打开降噪页")
        }
    }

    private fun finish(status: String, activeMode: String? = null) {
        handler.removeCallbacksAndMessages(null)
        pendingMode = null
        running = false
        AncWidgetProvider.updateAll(this, activeMode, status)
    }

    private fun findBest(
        root: AccessibilityNodeInfo,
        keywords: List<String>
    ): AccessibilityNodeInfo? {
        var bestScore = Int.MIN_VALUE
        var bestNode: AccessibilityNodeInfo? = null

        walk(root, 0) { node ->
            val text = node.text?.toString()?.trim().orEmpty()
            val desc = node.contentDescription?.toString()?.trim().orEmpty()
            val id = node.viewIdResourceName?.substringAfterLast('/').orEmpty()

            val haystack = listOf(text, desc, id)
                .filter { it.isNotBlank() }
                .joinToString(" ")

            if (haystack.isBlank()) return@walk

            var score = 0
            for (keyword in keywords) {
                if (haystack.equals(keyword, ignoreCase = true)) {
                    score += 1000
                } else if (haystack.contains(keyword, ignoreCase = true)) {
                    score += 500 - minOf(200, haystack.length)
                }
            }

            if (score == 0) return@walk

            if (haystack.contains("关闭蓝牙", ignoreCase = true) ||
                haystack.contains("bluetooth", ignoreCase = true)
            ) {
                score -= 1000
            }

            val target = clickTarget(node) ?: return@walk

            if (score > bestScore) {
                bestScore = score
                bestNode = target
            }
        }

        return bestNode
    }

    private fun clickTarget(node: AccessibilityNodeInfo): AccessibilityNodeInfo? {
        var current: AccessibilityNodeInfo? = node

        repeat(6) {
            if (current == null) return null
            if (current.isClickable && current.isEnabled) return current
            current = current.parent
        }

        return null
    }

    private fun walk(
        node: AccessibilityNodeInfo?,
        depth: Int,
        visit: (AccessibilityNodeInfo) -> Unit
    ) {
        if (node == null || depth > 25) return

        visit(node)

        for (i in 0 until node.childCount) {
            walk(node.getChild(i), depth + 1, visit)
        }
    }

    private fun keywordsFor(mode: String): List<String> = when (mode) {
        RosaBridge.MODE_NORMAL -> listOf(
            "普通模式",
            "普通",
            "正常模式",
            "正常",
            "关闭降噪",
            "关闭 ANC",
            "ANC OFF",
            "Normal",
            "Off"
        )

        RosaBridge.MODE_TRANSPARENCY -> listOf(
            "通透模式",
            "通透",
            "环境音",
            "环境声",
            "Ambient Sound",
            "Transparency",
            "Hear Through"
        )

        RosaBridge.MODE_WIND -> listOf(
            "风噪模式",
            "风噪",
            "防风噪",
            "抗风噪",
            "Wind Noise",
            "Wind noise reduction",
            "Wind"
        )

        RosaBridge.MODE_ANC -> listOf(
            "深度降噪",
            "强降噪",
            "降噪模式",
            "降噪",
            "ANC ON",
            "Noise Cancellation",
            "Noise Canceling",
            "Active Noise Cancellation",
            "ANC"
        )

        else -> emptyList()
    }
}
