package com.example.techtrek

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.LinearLayout
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class After10thActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_after10th)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // 🔹 Back button
        findViewById<ImageView>(R.id.back_icon).setOnClickListener {
            startActivity(Intent(this, FuturepathActivity::class.java))
            finish() // close After10thActivity so user goes back cleanly
        }

        // === Card Listeners ===
        findViewById<LinearLayout>(R.id.cardMpc).setOnClickListener {
            startActivity(Intent(this, MpcActivity::class.java))
        }

        findViewById<LinearLayout>(R.id.cardBipc).setOnClickListener {
            startActivity(Intent(this, BipcActivity::class.java))
        }

        findViewById<LinearLayout>(R.id.cardCec).setOnClickListener {
            startActivity(Intent(this, CecActivity::class.java))
        }

        findViewById<LinearLayout>(R.id.cardMec).setOnClickListener {
            startActivity(Intent(this, MecActivity::class.java))
        }

        findViewById<LinearLayout>(R.id.cardHec).setOnClickListener {
            startActivity(Intent(this, HecActivity::class.java))
        }
    }
}
