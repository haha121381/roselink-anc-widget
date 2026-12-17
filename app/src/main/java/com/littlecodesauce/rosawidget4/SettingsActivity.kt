package com.littlecodesauce.rosawidget4

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.TextView

class SettingsActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        findViewById<Button>(R.id.btn_enable).setOnClickListener {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }

        findViewById<Button>(R.id.btn_test_normal).setOnClickListener {
            RosaBridge.request(this, RosaBridge.MODE_NORMAL)
        }

        findViewById<Button>(R.id.btn_test_anc).setOnClickListener {
            RosaBridge.request(this, RosaBridge.MODE_ANC)
        }
    }

    override fun onResume() {
        super.onResume()

        val ready = RosaAccessibilityService.instance != null

        findViewById<TextView>(R.id.status).text = if (ready) {
            "无障碍服务：已启用"
        } else {
            "无障碍服务：未启用"
        }
    }
}
