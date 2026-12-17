package com.littlecodesauce.rosawidget4

import android.content.Context
import android.content.Intent
import android.widget.Toast

object RosaBridge {
    const val ROSA_PKG = "cn.ikaile.ruoshui.client"

    const val MODE_NORMAL = "normal"
    const val MODE_TRANSPARENCY = "transparency"
    const val MODE_WIND = "wind"
    const val MODE_ANC = "anc"

    val modes = listOf(MODE_NORMAL, MODE_TRANSPARENCY, MODE_WIND, MODE_ANC)

    fun label(mode: String): String = when (mode) {
        MODE_NORMAL -> "普通模式"
        MODE_TRANSPARENCY -> "通透模式"
        MODE_WIND -> "风噪模式"
        MODE_ANC -> "降噪模式"
        else -> "未知模式"
    }

    fun request(context: Context, mode: String) {
        val service = RosaAccessibilityService.instance

        if (service == null) {
            Toast.makeText(context, "先启用「弱水四键降噪卡片」的无障碍权限", Toast.LENGTH_LONG).show()

            val intent = Intent(context, SettingsActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            return
        }

        service.requestMode(mode)
    }
}
