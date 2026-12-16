package com.banku.ai

import android.Manifest
import android.app.Activity
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private lateinit var status: TextView
    private val requestCode = 77

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 48, 32, 32)
        }
        status = TextView(this).apply {
            text = "BANKU AI ready. Permissions allow karke Start Listening dabayein."
            textSize = 18f
        }
        layout.addView(status)
        layout.addView(Button(this).apply {
            text = "Grant Permissions"
            setOnClickListener { requestNeededPermissions() }
        })
        layout.addView(Button(this).apply {
            text = "Start Hey BANKU Listening"
            setOnClickListener { startListening() }
        })
        layout.addView(Button(this).apply {
            text = "Stop Listening"
            setOnClickListener {
                stopService(Intent(this@MainActivity, VoiceAssistantService::class.java))
                status.text = "Listening stopped."
            }
        })
        layout.addView(Button(this).apply {
            text = "Activate Phone Lock Permission"
            setOnClickListener { requestDeviceAdmin() }
        })
        layout.addView(Button(this).apply {
            text = "Enable Accessibility (call-screen controls - setup only)"
            setOnClickListener { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
        })
        setContentView(layout)
        requestNeededPermissions()
    }

    private fun requestNeededPermissions() {
        val needed = mutableListOf(Manifest.permission.RECORD_AUDIO, Manifest.permission.READ_CONTACTS)
        if (Build.VERSION.SDK_INT >= 33) needed.add(Manifest.permission.POST_NOTIFICATIONS)
        val missing = needed.filter { checkSelfPermission(it) != PackageManager.PERMISSION_GRANTED }
        if (missing.isNotEmpty()) requestPermissions(missing.toTypedArray(), requestCode)
        else status.text = "Permissions granted. Start Listening dabayein."
    }

    private fun startListening() {
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestNeededPermissions()
            return
        }
        val i = Intent(this, VoiceAssistantService::class.java)
        if (Build.VERSION.SDK_INT >= 26) startForegroundService(i) else startService(i)
        status.text = "BANKU AI listening service started. Say: Hey BANKU."
    }

    private fun requestDeviceAdmin() {
        val component = ComponentName(this, BankuDeviceAdminReceiver::class.java)
        val intent = Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN).apply {
            putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, component)
            putExtra(DevicePolicyManager.EXTRA_ADD_EXPLANATION, "BANKU AI ko voice command se phone lock karne ki permission.")
        }
        startActivity(intent)
    }
}
