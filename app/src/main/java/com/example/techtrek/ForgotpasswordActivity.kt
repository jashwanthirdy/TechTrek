package com.example.techtrek

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Patterns
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.example.techtrek.retrofit.RetrofitClient
import com.example.techtrek.response.ForgotPasswordRequest
import com.example.techtrek.response.ForgotPasswordResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ForgotpasswordActivity : AppCompatActivity() {

    private lateinit var emailEditText: EditText
    private lateinit var tickIcon: ImageView
    private lateinit var btnSendResetLink: Button
    private lateinit var infoBox: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_forgotpassword)

        // Initialize views
        emailEditText = findViewById(R.id.emailEditText)
        tickIcon = findViewById(R.id.tickIcon)
        btnSendResetLink = findViewById(R.id.btnSendResetLink)
        infoBox = findViewById(R.id.infoBox)

        infoBox.visibility = View.GONE
        tickIcon.visibility = View.GONE

        // ✅ Email validation visual (tick icon)
        emailEditText.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                val email = s.toString().trim()
                tickIcon.visibility =
                    if (Patterns.EMAIL_ADDRESS.matcher(email).matches()) View.VISIBLE else View.GONE
            }

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        // ✅ Send OTP Button Click
        btnSendResetLink.setOnClickListener {
            val email = emailEditText.text.toString().trim()

            when {
                email.isEmpty() -> Toast.makeText(this, "⚠ Please enter your email", Toast.LENGTH_SHORT).show()
                !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> Toast.makeText(this, "❌ Please enter a valid email", Toast.LENGTH_SHORT).show()
                else -> sendOtpRequest(email)
            }
        }
    }

    // 🔹 Send OTP request using Retrofit (no hardcoded URL)
    private fun sendOtpRequest(email: String) {
        val request = ForgotPasswordRequest(email)

        RetrofitClient.instance.sendOtp(request)
            .enqueue(object : Callback<ForgotPasswordResponse> {
                override fun onResponse(
                    call: Call<ForgotPasswordResponse>,
                    response: Response<ForgotPasswordResponse>
                ) {
                    if (response.isSuccessful && response.body() != null) {
                        val res = response.body()!!
                        if (res.status == "success") {
                            infoBox.visibility = View.VISIBLE
                            Toast.makeText(this@ForgotpasswordActivity, "✅ ${res.message}", Toast.LENGTH_SHORT).show()

                            // ✅ Save user details locally
                            val prefs = getSharedPreferences("MyAppPrefs", MODE_PRIVATE)
                            prefs.edit().apply {
                                putString("user_email", email)
                                apply()
                            }

                            // ✅ Move to VerificationActivity & pass email
                            val intent = Intent(this@ForgotpasswordActivity, VerificationActivity::class.java)
                            intent.putExtra("email", email)
                            startActivity(intent)
                            finish()
                        } else {
                            Toast.makeText(this@ForgotpasswordActivity, "❌ ${res.message}", Toast.LENGTH_SHORT).show()
                        }
                    } else {
                        Toast.makeText(this@ForgotpasswordActivity, "⚠ Server error", Toast.LENGTH_SHORT).show()
                    }
                }

                override fun onFailure(call: Call<ForgotPasswordResponse>, t: Throwable) {
                    Toast.makeText(this@ForgotpasswordActivity, "❌ Network error: ${t.message}", Toast.LENGTH_LONG).show()
                }
            })
    }
}
