package com.example.techtrek

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class StartActivity : AppCompatActivity() {

    private val splashDuration: Long = 2000 // 2 seconds
    private lateinit var dot1: TextView
    private lateinit var dot2: TextView
    private lateinit var dot3: TextView
    private val handler = Handler(Looper.getMainLooper())
    private var dotIndex = 0

    private val dotRunnable = object : Runnable {
        override fun run() {
            dotIndex = (dotIndex % 3) + 1
            dot1.visibility = if (dotIndex == 1) TextView.VISIBLE else TextView.INVISIBLE
            dot2.visibility = if (dotIndex == 2) TextView.VISIBLE else TextView.INVISIBLE
            dot3.visibility = if (dotIndex == 3) TextView.VISIBLE else TextView.INVISIBLE

            handler.postDelayed(this, 400) // change dot every 400ms
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_start) // splash layout

        dot1 = findViewById(R.id.dot1)
        dot2 = findViewById(R.id.dot2)
        dot3 = findViewById(R.id.dot3)

        // Start dots animation
        handler.post(dotRunnable)

        // After splash duration, navigate based on login status
        handler.postDelayed({
            handler.removeCallbacks(dotRunnable) // stop animation
            val prefs = getSharedPreferences("MyAppPrefs", MODE_PRIVATE)
            val userId = prefs.getInt("user_id", -1)

            if (userId != -1) {
                startActivity(Intent(this, CareerguideActivity::class.java))
            } else {
                startActivity(Intent(this, SubscriptionActivity::class.java))
            }
            finish()
        }, splashDuration)
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacks(dotRunnable)
    }
}
