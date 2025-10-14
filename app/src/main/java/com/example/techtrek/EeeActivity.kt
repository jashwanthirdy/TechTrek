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

class EeeActivity : AppCompatActivity() {

    // Define the EEE course
    private val course = Course(
        id = "eee",
        title = "EEE",
        subtitle = "Electrical & Electronics Engineering Path"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_eee)

        // Handle system bars padding
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // 🔙 Back button click listener
        findViewById<ImageView>(R.id.back_icon).setOnClickListener {
            startActivity(Intent(this, ComputersActivity::class.java))
            finish()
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

    // 🔹 Handle physical back button
    override fun onBackPressed() {
        startActivity(Intent(this, ComputersActivity::class.java))
        finish()
        super.onBackPressed()
    }
}
