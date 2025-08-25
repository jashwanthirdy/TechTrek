package com.example.techtrek

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class WelcomeActivity2 : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_welcome)

        // Set up window insets for edge-to-edge display
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Get reference to the Get Started button
        val btnGetStarted = findViewById<Button>(R.id.btnGetStarted)

        // Set click listener for the button
        btnGetStarted.setOnClickListener {
            // Create an intent to start RegistrationActivity
            val intent = Intent(this, RegistrationActivity::class.java)
            startActivity(intent)

            // Optional: Add a transition animation
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        }

        // Optional: Add click listener for the sign-in text
        val tvSignInAction = findViewById<android.widget.TextView>(R.id.tvSignInAction)
        tvSignInAction.setOnClickListener {
            // Uncomment and modify this when you have a LoginActivity
             val intent = Intent(this, LoginActivity::class.java)
             startActivity(intent)
        }
    }
}