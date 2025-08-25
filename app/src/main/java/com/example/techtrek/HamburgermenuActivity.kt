package com.example.techtrek

import android.content.Intent
import android.os.Bundle
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class HamburgermenuActivity : AppCompatActivity() {

    private lateinit var tvUserName: TextView
    private lateinit var tvUserEmail: TextView

    private lateinit var menuProfile: LinearLayout
    private lateinit var menuSavedCourses: LinearLayout
    private lateinit var menuAssessment: LinearLayout
    private lateinit var menuAI: LinearLayout
    private lateinit var menuSettings: LinearLayout
    private lateinit var logoutButton: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_hamburgermenu)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Bind TextViews
        tvUserName = findViewById(R.id.tvUserName)
        tvUserEmail = findViewById(R.id.tvUserEmail)

        // Bind menu items
        menuProfile = findViewById(R.id.menuProfile)
        menuSavedCourses = findViewById(R.id.menuSavedCourses)
        menuAssessment = findViewById(R.id.menuAssessment)
        menuAI = findViewById(R.id.menuAI)
        menuSettings = findViewById(R.id.menuSettings)
        logoutButton = findViewById(R.id.logout_button)

        // Set user info
        val name = intent.getStringExtra("USER_NAME")
        val email = intent.getStringExtra("USER_EMAIL")
        tvUserName.text = name ?: "Guest"
        tvUserEmail.text = email ?: "guest@example.com"

        // Set click listeners
        menuProfile.setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }

        menuSavedCourses.setOnClickListener {
            startActivity(Intent(this, SavedCoursesActivity::class.java))
        }

        menuAssessment.setOnClickListener {
            startActivity(Intent(this, activity_assessmentresult::class.java))
        }

        menuAI.setOnClickListener {
            startActivity(Intent(this, AiActivity2::class.java))
        }

        menuSettings.setOnClickListener {
            startActivity(Intent(this, activity_settings::class.java))
        }

        logoutButton.setOnClickListener {
            // TODO: Clear session or navigate to login
            finish()
        }
    }
}
