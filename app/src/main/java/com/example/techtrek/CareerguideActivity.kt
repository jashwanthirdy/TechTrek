package com.example.techtrek

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class CareerguideActivity : AppCompatActivity() {

    private var userName: String? = null
    private var userEmail: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_careerguide)

        val tvGreeting = findViewById<TextView>(R.id.tvGreeting)

        // ✅ Get data from LoginActivity
        userName = intent.getStringExtra("USER_NAME")
        userEmail = intent.getStringExtra("USER_EMAIL")

        // ✅ Set greeting
        tvGreeting.text = "Hello, ${userName ?: "User"}"

        // 🔗 Bind icons
        val menuIcon = findViewById<ImageView>(R.id.menuIcon)
        val iconFuturePath = findViewById<ImageView>(R.id.iconFuturePath)
        val iconComputers = findViewById<ImageView>(R.id.iconComputers)
        val iconCareerSuggestion = findViewById<ImageView>(R.id.iconCareerSuggestion)
        val iconChat = findViewById<ImageView>(R.id.iconChat)
        val iconProfile = findViewById<ImageView>(R.id.iconProfile)

        // 🟢 Set Click Actions (Forward user data)
        menuIcon.setOnClickListener {
            val intent = Intent(this, HamburgermenuActivity::class.java)
            intent.putExtra("USER_NAME", userName)
            intent.putExtra("USER_EMAIL", userEmail)
            startActivity(intent)
        }

        iconFuturePath.setOnClickListener {
            startActivity(Intent(this, FuturepathActivity::class.java))
        }

        iconComputers.setOnClickListener {
            startActivity(Intent(this, ComputersActivity::class.java))
        }

        iconCareerSuggestion.setOnClickListener {
            startActivity(Intent(this, CareerSuggestionActivity::class.java))
        }

        iconChat.setOnClickListener {
            startActivity(Intent(this, AiActivity2::class.java))
        }

        iconProfile.setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }
    }
}
