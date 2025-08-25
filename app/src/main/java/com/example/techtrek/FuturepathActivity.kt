package com.example.techtrek

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity

class FuturepathActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_futurepath)

        // 🔹 Back button
        findViewById<ImageView>(R.id.back_icon).setOnClickListener {
            startActivity(Intent(this, CareerguideActivity::class.java))
            finish() // closes FuturepathActivity so user doesn't come back here accidentally
        }

        // Intermediate card
        findViewById<LinearLayout>(R.id.learnMoreIntermediate).setOnClickListener {
            startActivity(Intent(this, After10thActivity::class.java))
        }

        // Polytechnic card
        findViewById<LinearLayout>(R.id.learnMorePolytechnic).setOnClickListener {
            startActivity(Intent(this, PolytechnicActivity::class.java))
        }

        // ITI card
        findViewById<LinearLayout>(R.id.learnMoreIti).setOnClickListener {
            startActivity(Intent(this, ItiActivity::class.java))
        }

        // Paramedical card
        findViewById<LinearLayout>(R.id.learnMoreParamedical).setOnClickListener {
            startActivity(Intent(this, ParamedicalActivity::class.java))
        }
    }
}
