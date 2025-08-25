package com.example.techtrek

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class ComputersActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_computers)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // 🔙 Back button → CareerGuideActivity
        findViewById<ImageView>(R.id.back_icon).setOnClickListener {
            startActivity(Intent(this, CareerguideActivity::class.java))
            finish()
        }

        // 👉 CSE → CseActivity
        findViewById<ImageView>(R.id.chevron_cse).setOnClickListener {
            startActivity(Intent(this, CseActivity::class.java))
        }

        // 👉 IT → ItActivity
        findViewById<ImageView>(R.id.chevron_it).setOnClickListener {
            startActivity(Intent(this, ItActivity::class.java))
        }

        // 👉 ECE → EceActivity
        findViewById<ImageView>(R.id.chevron_ece).setOnClickListener {
            startActivity(Intent(this, EceActivity::class.java))
        }

        // 👉 EEE → EeeActivity
        findViewById<ImageView>(R.id.chevron_eee).setOnClickListener {
            startActivity(Intent(this, EeeActivity::class.java))
        }
    }
}
