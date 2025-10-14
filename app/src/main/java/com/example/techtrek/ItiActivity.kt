package com.example.techtrek

import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class ItiActivity : AppCompatActivity() {

    // Define the ITI course
    private val course = Course(
        id = "iti",
        title = "ITI Stream",
        subtitle = "Industrial Training Institutes courses"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_iti)

        // Handle system bars padding
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // 🔙 Back button functionality (if exists in layout)
        findViewById<ImageView?>(R.id.back_icon)?.setOnClickListener {
            finish() // go back to previous screen
        }

        // 🔹 Save button functionality (if exists in layout)
        findViewById<Button?>(R.id.btnSave)?.setOnClickListener {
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
        finish()
        super.onBackPressed()
    }
}
