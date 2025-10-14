package com.example.techtrek

import android.content.Intent
import android.os.Bundle
import android.text.InputType
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.example.techtrek.retrofit.LoginRequest
import com.example.techtrek.retrofit.RetrofitClient
import com.example.techtrek.response.LoginResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class LoginActivity : AppCompatActivity() {

    private lateinit var editEmail: EditText
    private lateinit var editPassword: EditText
    private lateinit var btnLogin: Button
    private lateinit var tvForgotPassword: TextView
    private lateinit var tvSignup: TextView
    private var isPasswordVisible = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // ✅ Check if already logged in
        val prefs = getSharedPreferences("MyAppPrefs", MODE_PRIVATE)
        val userId = prefs.getInt("user_id", -1)
        if (userId != -1) {
            // User already logged in — go directly to CareerGuide page
            val intent = Intent(this, CareerguideActivity::class.java)
            startActivity(intent)
            finish()
            return
        }

        setContentView(R.layout.activity_login)

        editEmail = findViewById(R.id.emailInput)
        editPassword = findViewById(R.id.passwordInput)
        btnLogin = findViewById(R.id.loginButton)
        tvForgotPassword = findViewById(R.id.forgotPassword)
        tvSignup = findViewById(R.id.signupPrompt)

        // Toggle password visibility
        editPassword.setOnTouchListener { _, event ->
            if (event.action == android.view.MotionEvent.ACTION_UP) {
                val drawableEnd = 2
                if (event.rawX >= (editPassword.right - editPassword.compoundDrawables[drawableEnd].bounds.width())) {
                    if (isPasswordVisible) {
                        editPassword.inputType =
                            InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
                        editPassword.setCompoundDrawablesWithIntrinsicBounds(0, 0, R.drawable.ic_eye, 0)
                    } else {
                        editPassword.inputType =
                            InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                        editPassword.setCompoundDrawablesWithIntrinsicBounds(0, 0, R.drawable.ic_eye_open, 0)
                    }
                    editPassword.setSelection(editPassword.text.length)
                    isPasswordVisible = !isPasswordVisible
                    return@setOnTouchListener true
                }
            }
            false
        }

        tvForgotPassword.setOnClickListener {
            startActivity(Intent(this, ForgotpasswordActivity::class.java))
        }

        tvSignup.setOnClickListener {
            startActivity(Intent(this, RegistrationActivity::class.java))
            finish()
        }

        btnLogin.setOnClickListener {
            val email = editEmail.text.toString().trim()
            val password = editPassword.text.toString().trim()

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "⚠ Please fill all fields", Toast.LENGTH_SHORT).show()
            } else {
                loginUser(email, password)
            }
        }
    }

    private fun loginUser(email: String, password: String) {
        val request = LoginRequest(email, password)

        RetrofitClient.instance.loginUser(request)
            .enqueue(object : Callback<LoginResponse> {
                override fun onResponse(call: Call<LoginResponse>, response: Response<LoginResponse>) {
                    if (response.isSuccessful && response.body() != null) {
                        val res = response.body()
                        if (res!!.success) {
                            Toast.makeText(this@LoginActivity, "✅ Welcome ${res.name}", Toast.LENGTH_LONG).show()

                            // ✅ Save user data locally
                            val prefs = getSharedPreferences("MyAppPrefs", MODE_PRIVATE)
                            prefs.edit().apply {
                                putInt("user_id", res.user_id ?: -1)
                                putString("user_name", res.name)
                                putString("user_email", res.email)
                                apply()
                            }

                            // ✅ Navigate to CareerGuideActivity
                            val intent = Intent(this@LoginActivity, CareerguideActivity::class.java).apply {
                                putExtra("USER_ID", res.user_id ?: -1)
                                putExtra("USER_NAME", res.name)
                                putExtra("USER_EMAIL", res.email)
                            }
                            startActivity(intent)
                            finish()

                        } else {
                            Toast.makeText(this@LoginActivity, "⚠️ ${res.message}", Toast.LENGTH_LONG).show()
                        }
                    } else {
                        Toast.makeText(this@LoginActivity, "⚠️ Server Error", Toast.LENGTH_LONG).show()
                    }
                }

                override fun onFailure(call: Call<LoginResponse>, t: Throwable) {
                    Toast.makeText(this@LoginActivity, "❌ Failed: ${t.message}", Toast.LENGTH_LONG).show()
                }
            })
    }
}
