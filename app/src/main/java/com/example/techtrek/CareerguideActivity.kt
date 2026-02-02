package com.example.techtrek

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView

class CareerguideActivity : AppCompatActivity() {

    private var userName: String? = null
    private var userEmail: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_careerguide)

        val tvGreeting = findViewById<TextView>(R.id.tvGreeting)
        val prefs = getSharedPreferences("MyAppPrefs", MODE_PRIVATE)

        // ✅ 1️⃣ Try to get from SharedPreferences first
        userName = prefs.getString("user_name", null)
        userEmail = prefs.getString("user_email", null)

        // ✅ 2️⃣ If not found, check if passed via Intent (like after Reset Password)
        if (userName == null || userEmail == null) {
            userName = intent.getStringExtra("USER_NAME") ?: "User"
            userEmail = intent.getStringExtra("USER_EMAIL") ?: "user@example.com"

            // ✅ Save them for later use
            prefs.edit().apply {
                putString("user_name", userName)
                putString("user_email", userEmail)
                apply()
            }
        }

        // ✅ 3️⃣ Show the correct name in greeting
        tvGreeting.text = "Hello, ${userName ?: "User"}"

        // ✅ 4️⃣ Setup navigation
        val menuIcon = findViewById<ImageView>(R.id.menuIcon)
        val iconFuturePath = findViewById<ImageView>(R.id.iconFuturePath)
        val iconComputers = findViewById<ImageView>(R.id.iconComputers)
        val goalCard = findViewById<CardView>(R.id.goalCard)
        val goalIcon = findViewById<ImageView>(R.id.goal)

        goalCard.setOnClickListener { startActivity(Intent(this, GoalActivity::class.java)) }
        goalIcon.setOnClickListener { startActivity(Intent(this, GoalActivity::class.java)) }

        menuIcon.setOnClickListener {
            val intent = Intent(this, HamburgermenuActivity::class.java)
            intent.putExtra("USER_NAME", userName)
            intent.putExtra("USER_EMAIL", userEmail)
            startActivity(intent)
        }

        iconFuturePath.setOnClickListener { startActivity(Intent(this, FuturepathActivity::class.java)) }
        iconComputers.setOnClickListener { startActivity(Intent(this, ComputersActivity::class.java)) }

        // Inside onCreate(), after your existing bottom bar setup

        val iconChat = findViewById<ImageView>(R.id.iconChat)
        val iconProfile = findViewById<ImageView>(R.id.iconProfile)

// Navigate to AI Chat Activity
        iconChat.setOnClickListener {
            val intent = Intent(this, AiActivity2::class.java)
            startActivity(intent)
        }

// Navigate to Profile Activity
        iconProfile.setOnClickListener {
            val intent = Intent(this, ProfileActivity::class.java)
            startActivity(intent)
        }

        val iconCareerSuggestion = findViewById<ImageView>(R.id.iconCareerSuggestion)
        iconCareerSuggestion.setOnClickListener {
            val intent = Intent(this, CareerSuggestion1::class.java)
            startActivity(intent)
        }



    }
}
