package com.example.techtrek

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.InputType
import android.text.TextWatcher
import android.util.Patterns
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.example.techtrek.retrofit.RegisterRequest
import com.example.techtrek.retrofit.RetrofitClient
import com.example.techtrek.response.SignupResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class RegistrationActivity : AppCompatActivity() {

    private lateinit var editFullName: EditText
    private lateinit var editEmail: EditText
    private lateinit var editPassword: EditText
    private lateinit var editGoals: EditText
    private lateinit var btnCreateAccount: Button
    private lateinit var tvSignIn: TextView
    private lateinit var ivTogglePassword: ImageView
    private lateinit var ivEmailTick: ImageView

    private lateinit var strengthBar1: View
    private lateinit var strengthBar2: View
    private lateinit var strengthBar3: View
    private lateinit var strengthBar4: View

    private var isPasswordVisible = false
    private var passwordStrength = 0
    private val missingRules = mutableListOf<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_registration)

        // Initialize Views
        editFullName = findViewById(R.id.editFullName)
        editEmail = findViewById(R.id.editEmail)
        editPassword = findViewById(R.id.editPassword)
        editGoals = findViewById(R.id.editGoals)
        btnCreateAccount = findViewById(R.id.btnCreateAccount)
        tvSignIn = findViewById(R.id.tvSignIn)
        ivTogglePassword = findViewById(R.id.ivTogglePassword)
        ivEmailTick = findViewById(R.id.ivEmailTick)

        strengthBar1 = findViewById(R.id.strengthBar1)
        strengthBar2 = findViewById(R.id.strengthBar2)
        strengthBar3 = findViewById(R.id.strengthBar3)
        strengthBar4 = findViewById(R.id.strengthBar4)

        ivEmailTick.visibility = View.INVISIBLE

        // Toggle password visibility
        ivTogglePassword.setOnClickListener {
            if (isPasswordVisible) {
                editPassword.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
                ivTogglePassword.setImageResource(R.drawable.ic_eye)
            } else {
                editPassword.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                ivTogglePassword.setImageResource(R.drawable.ic_eye_open)
            }
            editPassword.setSelection(editPassword.text.length)
            isPasswordVisible = !isPasswordVisible
        }

        // Email validation
        editEmail.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun afterTextChanged(s: Editable?) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                ivEmailTick.visibility = if (Patterns.EMAIL_ADDRESS.matcher(s.toString()).matches()) View.VISIBLE else View.INVISIBLE
            }
        })

        // Password strength checker
        editPassword.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun afterTextChanged(s: Editable?) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                checkPasswordStrength(s.toString())
            }
        })

        // Register button click
        btnCreateAccount.setOnClickListener {
            val name = editFullName.text.toString().trim()
            val email = editEmail.text.toString().trim()
            val password = editPassword.text.toString().trim()
            val ambition = editGoals.text.toString().trim()

            if (name.isEmpty() || email.isEmpty() || password.isEmpty() || ambition.isEmpty()) {
                Toast.makeText(this, "⚠ Please fill all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                Toast.makeText(this, "❌ Enter a valid email before continuing", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (passwordStrength < 4) {
                val message = if (missingRules.size == 1) {
                    "⚠ Password missing: ${missingRules[0]}"
                } else {
                    "⚠ Password missing:\n- ${missingRules.joinToString("\n- ")}"
                }
                Toast.makeText(this, message, Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            registerUser(name, email, password, ambition)
        }

        tvSignIn.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }

    private fun checkPasswordStrength(password: String) {
        var strength = 0
        missingRules.clear()

        if (password.length >= 8) strength++ else missingRules.add("At least 8 characters")
        if (password.matches(".*[A-Za-z].*".toRegex())) strength++ else missingRules.add("At least 1 letter")
        if (password.matches(".*[0-9].*".toRegex())) strength++ else missingRules.add("At least 1 number")
        if (password.matches(".*[!@#\$%^&*(),.?\":{}|<>].*".toRegex())) strength++ else missingRules.add("At least 1 special character")

        passwordStrength = strength

        val gray = resources.getColor(android.R.color.darker_gray, theme)
        val green = resources.getColor(android.R.color.holo_green_light, theme)

        strengthBar1.setBackgroundColor(if (strength >= 1) green else gray)
        strengthBar2.setBackgroundColor(if (strength >= 2) green else gray)
        strengthBar3.setBackgroundColor(if (strength >= 3) green else gray)
        strengthBar4.setBackgroundColor(if (strength >= 4) green else gray)
    }

    private fun registerUser(name: String, email: String, password: String, ambition: String) {
        val request = RegisterRequest(name, email, password, ambition)

        RetrofitClient.instance.registerUser(request)
            .enqueue(object : Callback<SignupResponse> {
                override fun onResponse(call: Call<SignupResponse>, response: Response<SignupResponse>) {
                    if (response.isSuccessful) {
                        val res = response.body()
                        if (res != null && res.success) {
                            Toast.makeText(this@RegistrationActivity, "✅ Registered Successfully!", Toast.LENGTH_LONG).show()

                            // Save locally
                            val prefs = getSharedPreferences("MyAppPrefs", MODE_PRIVATE)
                            prefs.edit().apply {
                                putInt("user_id", res.user_id ?: -1)
                                putString("user_name", name)
                                putString("user_email", email)
                                putString("user_ambition", ambition)
                                apply()
                            }

                            // ✅ Pass user data to next screen (CareerGuideActivity)
                            val intent = Intent(this@RegistrationActivity, CareerguideActivity::class.java).apply {
                                putExtra("USER_ID", res.user_id ?: -1)
                                putExtra("USER_NAME", name)
                                putExtra("USER_EMAIL", email)
                                putExtra("USER_AMBITION", ambition)
                            }
                            startActivity(intent)
                            finish()
                        } else {
                            Toast.makeText(this@RegistrationActivity, "⚠ ${res?.message}", Toast.LENGTH_LONG).show()
                        }
                    } else {
                        Toast.makeText(this@RegistrationActivity, "⚠ Server error", Toast.LENGTH_LONG).show()
                    }
                }

                override fun onFailure(call: Call<SignupResponse>, t: Throwable) {
                    Toast.makeText(this@RegistrationActivity, "❌ Failed: ${t.message}", Toast.LENGTH_LONG).show()
                }
            })
    }
}
