package com.example.techtrek

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.techtrek.retrofit.RetrofitClient
import com.example.techtrek.response.FeedbackRequest
import com.example.techtrek.response.FeedbackResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class FeedbackActivity : AppCompatActivity() {

    private lateinit var feedbackEditText: EditText
    private lateinit var btnSave: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_feedback)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Back button click listener
        val ivBack = findViewById<ImageView>(R.id.ivBack)
        ivBack.setOnClickListener {
            val intent = Intent(this, SettingsActivity::class.java)
            startActivity(intent)
            finish()
        }

        // Initialize views
        feedbackEditText = findViewById(R.id.etFeedback)
        btnSave = findViewById(R.id.btnSave)

        btnSave.setOnClickListener {
            val feedbackText = feedbackEditText.text.toString().trim()
            if (feedbackText.isEmpty()) {
                Toast.makeText(this, "Please enter your feedback", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Get user info from SharedPreferences
            val prefs = getSharedPreferences("MyAppPrefs", MODE_PRIVATE)
            val userName = prefs.getString("user_name", "Guest") ?: "Guest"
            val userEmail = prefs.getString("user_email", "guest@example.com") ?: "guest@example.com"

            sendFeedback(userName, userEmail, feedbackText)
        }
    }

    private fun sendFeedback(userName: String, userEmail: String, feedbackText: String) {
        val request = FeedbackRequest(userName, userEmail, feedbackText)

        RetrofitClient.instance.sendFeedback(request)
            .enqueue(object : Callback<FeedbackResponse> {
                override fun onResponse(call: Call<FeedbackResponse>, response: Response<FeedbackResponse>) {
                    if (response.isSuccessful && response.body() != null) {
                        val res = response.body()!!
                        if (res.success) {
                            Toast.makeText(this@FeedbackActivity, "✅ ${res.message}", Toast.LENGTH_SHORT).show()
                            feedbackEditText.text.clear()
                        } else {
                            Toast.makeText(this@FeedbackActivity, "⚠️ ${res.message}", Toast.LENGTH_SHORT).show()
                        }
                    } else {
                        Toast.makeText(this@FeedbackActivity, "⚠️ Server error", Toast.LENGTH_SHORT).show()
                    }
                }

                override fun onFailure(call: Call<FeedbackResponse>, t: Throwable) {
                    Toast.makeText(this@FeedbackActivity, "❌ Network error: ${t.message}", Toast.LENGTH_LONG).show()
                }
            })
    }

    override fun onBackPressed() {
        val intent = Intent(this, SettingsActivity::class.java)
        startActivity(intent)
        finish()
    }
}
