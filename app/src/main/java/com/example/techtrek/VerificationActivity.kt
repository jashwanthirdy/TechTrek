package com.example.techtrek

import android.content.Intent
import android.os.Bundle
import android.os.CountDownTimer
import android.text.Editable
import android.text.TextWatcher
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.example.techtrek.response.*
import com.example.techtrek.retrofit.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class VerificationActivity : AppCompatActivity() {

    private lateinit var code1: EditText
    private lateinit var code2: EditText
    private lateinit var code3: EditText
    private lateinit var code4: EditText
    private lateinit var resendTimer: TextView
    private lateinit var verifyButton: Button
    private lateinit var errorMessage: TextView

    private var email: String? = null // email passed from previous activity

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_verification)

        // Get email from intent
        email = intent.getStringExtra("email")

        // Initialize views
        code1 = findViewById(R.id.code1)
        code2 = findViewById(R.id.code2)
        code3 = findViewById(R.id.code3)
        code4 = findViewById(R.id.code4)
        resendTimer = findViewById(R.id.resendTimer)
        verifyButton = findViewById(R.id.verifyButton)
        errorMessage = findViewById(R.id.errorMessage)

        // Start countdown
        startTimer()

        // Auto move focus
        setOtpMove(code1, code2)
        setOtpMove(code2, code3)
        setOtpMove(code3, code4)

        // Verify button click
        verifyButton.setOnClickListener {
            val enteredOtp = code1.text.toString() +
                    code2.text.toString() +
                    code3.text.toString() +
                    code4.text.toString()

            if (enteredOtp.length < 4) {
                errorMessage.text = "⚠ Enter all 4 digits"
                errorMessage.visibility = TextView.VISIBLE
            } else {
                verifyOtpOnServer(email!!, enteredOtp)
            }
        }

        // Back button
        findViewById<ImageView>(R.id.backButton).setOnClickListener {
            finish() // goes back to ForgotPasswordActivity
        }
    }

    private fun verifyOtpOnServer(email: String, otp: String) {
        val request = VerifyOtpRequest(email, otp)

        RetrofitClient.instance.verifyOtp(request).enqueue(object : Callback<VerifyOtpResponse> {
            override fun onResponse(
                call: Call<VerifyOtpResponse>,
                response: Response<VerifyOtpResponse>
            ) {
                if (response.isSuccessful && response.body()?.status == "success") {
                    Toast.makeText(this@VerificationActivity, "✅ OTP Verified", Toast.LENGTH_SHORT).show()
                    val intent = Intent(this@VerificationActivity, ResetpasswordActivity::class.java)
                    intent.putExtra("email", email)
                    startActivity(intent)
                    finish()
                } else {
                    errorMessage.text = response.body()?.message ?: "❌ Verification failed"
                    errorMessage.visibility = TextView.VISIBLE
                }
            }

            override fun onFailure(call: Call<VerifyOtpResponse>, t: Throwable) {
                errorMessage.text = "Network error: ${t.message}"
                errorMessage.visibility = TextView.VISIBLE
            }
        })
    }

    private fun startTimer() {
        object : CountDownTimer(60000, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                val seconds = millisUntilFinished / 1000
                resendTimer.text = "Resend code in 00:${String.format("%02d", seconds)}"
            }

            override fun onFinish() {
                resendTimer.text = "Resend code"
            }
        }.start()
    }

    private fun setOtpMove(current: EditText, next: EditText) {
        current.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                if (!s.isNullOrEmpty()) next.requestFocus()
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })
    }
}
