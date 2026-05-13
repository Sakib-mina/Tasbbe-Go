package com.novamindlabs.tasbeego

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.novamindlabs.tasbeego.databinding.ActivityDashboardBinding

@Suppress("DEPRECATION")
class DashboardActivity : AppCompatActivity() {
    private lateinit var binding: ActivityDashboardBinding
    private var count = 0
    private val PREFS_NAME = "TasbeegoPrefs"
    private val KEY_COUNT = "last_count"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityDashboardBinding.inflate(layoutInflater)
        enableEdgeToEdge()
        setContentView(binding.root)

        loadCount()

        setupCounter()
        setupButtons()
    }

    private fun setupCounter() {
        binding.btnMainClick.setOnClickListener {
            count++
            updateDisplay()
            triggerVibration()
            saveCount()
        }
    }

    private fun setupButtons() {
        binding.btnReset.setOnClickListener {
            count = 0
            updateDisplay()
            triggerVibration()
            saveCount()
        }

        binding.btnSave.setOnClickListener {
            saveCount()
            triggerVibration()
            Toast.makeText(this, "Progress Saved!", Toast.LENGTH_SHORT).show()
        }

        binding.btnSettings.setOnClickListener {
            startActivity(Intent(this@DashboardActivity, SettingsActivity::class.java))
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        }
    }

    @SuppressLint("DefaultLocale")
    private fun updateDisplay() {
        binding.tvCount.text = String.format("%05d", count)
    }

    @SuppressLint("UseKtx")
    private fun saveCount() {
        val sharedPreferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
        val editor = sharedPreferences.edit()
        editor.putInt(KEY_COUNT, count)
        editor.apply()
    }

    private fun loadCount() {
        val sharedPreferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
        count = sharedPreferences.getInt(KEY_COUNT, 0)
        updateDisplay()
    }

    private fun triggerVibration() {
        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vibratorManager = getSystemService(VIBRATOR_MANAGER_SERVICE) as VibratorManager
            vibratorManager.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            getSystemService(VIBRATOR_SERVICE) as Vibrator
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createOneShot(50, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(50)
        }
    }
}