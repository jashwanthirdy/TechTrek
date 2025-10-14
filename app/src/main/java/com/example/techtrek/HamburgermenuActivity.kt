package com.example.techtrek

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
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
    private lateinit var menuSettings: LinearLayout
    private lateinit var logoutButton: TextView
    private lateinit var ivMenu: ImageView // Added menu icon reference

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
        menuSettings = findViewById(R.id.menuSettings)
        logoutButton = findViewById(R.id.logout_button)

        // Bind menu icon
        ivMenu = findViewById(R.id.ivMenu) // Make sure ImageView has this id in XML
        ivMenu.setOnClickListener {
            startActivity(Intent(this, CareerguideActivity::class.java))
        }

        // Get user info from SharedPreferences
        val prefs = getSharedPreferences("MyAppPrefs", MODE_PRIVATE)
        val name = prefs.getString("user_name", "Guest")
        val email = prefs.getString("user_email", "guest@example.com")
        tvUserName.text = name
        tvUserEmail.text = email

        // Set click listeners
        menuProfile.setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }

        menuSavedCourses.setOnClickListener {
            startActivity(Intent(this, SavedCoursesActivity::class.java))
        }

        menuSettings.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }

        logoutButton.setOnClickListener {
            val intent = Intent(this, WelcomeActivity2::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }
    }
}
