package com.example.techtrek

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MpcActivity : AppCompatActivity() {

    // Define this course object
    private val course = Course(
        id = "mpc",
        title = "MPC Stream",
        subtitle = "Physics, Chemistry & Mathematics"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_mpc)

        // Handle system bars padding
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // 🔹 Back button functionality
        findViewById<ImageView>(R.id.back_icon).setOnClickListener {
            startActivity(Intent(this, After10thActivity::class.java))
            finish() // Close MpcActivity
        }

        // 🔹 Save button functionality
        findViewById<Button>(R.id.btnSave).setOnClickListener {
            if (!CourseStore.getAll().any { it.id == course.id }) {
                CourseStore.add(course)
                Toast.makeText(this, "${course.title} saved!", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "${course.title} is already saved", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // 🔹 Also handle physical back button
    override fun onBackPressed() {
        super.onBackPressed()
        startActivity(Intent(this, After10thActivity::class.java))
        finish()
    }
}
