package com.example.andloker

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.os.Build
import android.os.Bundle
import android.telephony.TelephonyManager
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import java.net.NetworkInterface
import java.util.Collections

class MainActivity : Activity() {

    private val correctPassword = "2222"

    private lateinit var root: FrameLayout
    private lateinit var errorText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestNeededPermissions()
        buildUi()
        tryStartScreenPinning()
        startWatcherService()
    }

    private fun requestNeededPermissions() {
        val needed = mutableListOf<String>()
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_PHONE_STATE)
            != PackageManager.PERMISSION_GRANTED
        ) {
            needed.add(Manifest.permission.READ_PHONE_STATE)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            needed.add(Manifest.permission.POST_NOTIFICATIONS)
        }
        if (needed.isNotEmpty()) {
            ActivityCompat.requestPermissions(this, needed.toTypedArray(), 101)
        }
    }

    private fun startWatcherService() {
        try {
            ContextCompat.startForegroundService(this, Intent(this, WatcherService::class.java))
        } catch (_: Exception) {
        }
    }

    @Suppress("DEPRECATION")
    private fun getPhoneNumber(): String {
        return try {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_PHONE_STATE)
                == PackageManager.PERMISSION_GRANTED
            ) {
                val tm = getSystemService(TELEPHONY_SERVICE) as TelephonyManager
                tm.line1Number?.takeIf { it.isNotBlank() } ?: "недоступний на цьому пристрої"
            } else {
                "немає дозволу"
            }
        } catch (_: Exception) {
            "недоступний"
        }
    }

    private fun getDeviceIp(): String {
        return try {
            val interfaces = Collections.list(NetworkInterface.getNetworkInterfaces())
            for (intf in interfaces) {
                val addrs = Collections.list(intf.inetAddresses)
                for (addr in addrs) {
                    if (!addr.isLoopbackAddress && addr.hostAddress?.contains(":") == false) {
                        return addr.hostAddress ?: "невідомо"
                    }
                }
            }
            "невідомо"
        } catch (_: Exception) {
            "невідомо"
        }
    }

    private fun buildUi() {
        root = FrameLayout(this)

        val matrixView = MatrixView(this)
        root.addView(matrixView, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)

        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setBackgroundColor(Color.parseColor("#CC001A00"))
            setPadding(60, 60, 60, 60)
        }

        val title = TextView(this).apply {
            text = "⚠ ДОСТУП ЗАБЛОКОВАНО"
            setTextColor(Color.parseColor("#00FF41"))
            textSize = 20f
            typeface = Typeface.MONOSPACE
            gravity = Gravity.CENTER
        }

        val subtitle = TextView(this).apply {
            text = "Введіть пароль, щоб продовжити"
            setTextColor(Color.parseColor("#B0FFB0"))
            textSize = 13f
            gravity = Gravity.CENTER
            setPadding(0, 16, 0, 16)
        }

        val infoText = TextView(this).apply {
            text = "IP: ${getDeviceIp()}\nНомер: ${getPhoneNumber()}"
            setTextColor(Color.parseColor("#00FF41"))
            textSize = 13f
            typeface = Typeface.MONOSPACE
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 32)
        }

        val input = EditText(this).apply {
            inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_VARIATION_PASSWORD
            setTextColor(Color.parseColor("#00FF41"))
            setHintTextColor(Color.parseColor("#4DFF88"))
            hint = "----"
            textSize = 24f
            gravity = Gravity.CENTER
            setBackgroundColor(Color.parseColor("#001A00"))
            setPadding(24, 24, 24, 24)
        }

        val unlockBtn = Button(this).apply {
            text = "РОЗБЛОКУВАТИ"
            setBackgroundColor(Color.parseColor("#00FF41"))
            setTextColor(Color.parseColor("#001A00"))
            setPadding(0, 24, 0, 24)
        }

        errorText = TextView(this).apply {
            setTextColor(Color.parseColor("#FF3B3B"))
            textSize = 13f
            gravity = Gravity.CENTER
            setPadding(0, 16, 0, 0)
        }

        unlockBtn.setOnClickListener {
            if (input.text.toString() == correctPassword) {
                unlock()
            } else {
                errorText.text = "Невірний пароль. Спробуйте ще раз."
                input.text.clear()
            }
        }

        panel.addView(title)
        panel.addView(subtitle)
        panel.addView(infoText)
        panel.addView(input)
        panel.addView(unlockBtn)
        panel.addView(errorText)

        val panelParams = FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply {
            gravity = Gravity.CENTER
        }

        root.addView(panel, panelParams)
        setContentView(root)
    }

    private fun tryStartScreenPinning() {
        try {
            startLockTask()
        } catch (_: Exception) {
        }
    }

    private fun unlock() {
        try {
            stopLockTask()
        } catch (_: Exception) {
        }
        finish()
    }

    override fun onBackPressed() {
    }
}
