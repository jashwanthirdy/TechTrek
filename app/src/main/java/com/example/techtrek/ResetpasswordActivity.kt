package com.example.techtrek

import android.content.Intent
import android.os.Bundle
import android.text.InputType
import android.text.TextWatcher
import android.text.Editable
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.example.techtrek.retrofit.RetrofitClient
import com.example.techtrek.response.ResetPasswordRequest
import com.example.techtrek.response.ResetPasswordResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ResetpasswordActivity : AppCompatActivity() {

    private lateinit var etNewPassword: EditText
    private lateinit var etConfirmPassword: EditText
    private lateinit var btnTogglePassword: ImageButton
    private lateinit var ivPasswordMatch: ImageView
    private lateinit var btnSavePassword: Button
    private lateinit var btnBack: ImageButton

    private var isPasswordVisible = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_resetpassword)

        // Initialize views
        etNewPassword = findViewById(R.id.etNewPassword)
        etConfirmPassword = findViewById(R.id.etConfirmPassword)
        btnTogglePassword = findViewById(R.id.btnTogglePassword)
        ivPasswordMatch = findViewById(R.id.ivPasswordMatch)
        btnSavePassword = findViewById(R.id.btnSavePassword)
        btnBack = findViewById(R.id.btnBack)

        ivPasswordMatch.visibility = View.GONE

        btnTogglePassword.setOnClickListener {
            isPasswordVisible = !isPasswordVisible
            etNewPassword.inputType = if (isPasswordVisible) {
                InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
            } else {
                InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
            }
            btnTogglePassword.setImageResource(if (isPasswordVisible) R.drawable.ic_eye_open else R.drawable.ic_eye)
            etNewPassword.setSelection(etNewPassword.text.length)
        }

        val watcher = object : TextWatcher {
            override fun afterTextChanged(s: Editable?) = validatePasswords()
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        }
        etNewPassword.addTextChangedListener(watcher)
        etConfirmPassword.addTextChangedListener(watcher)

        btnBack.setOnClickListener { finish() }

        btnSavePassword.setOnClickListener {
            val newPassword = etNewPassword.text.toString().trim()
            val confirmPassword = etConfirmPassword.text.toString().trim()

            if (!isPasswordValid(newPassword)) {
                Toast.makeText(this, "⚠ Password doesn't meet requirements", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (newPassword != confirmPassword) {
                Toast.makeText(this, "❌ Passwords do not match", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            saveNewPasswordToServer(newPassword)
        }
    }

    private fun isPasswordValid(password: String): Boolean {
        val hasLength = password.length >= 8
        val hasLetter = password.any { it.isLetter() }
        val hasDigit = password.any { it.isDigit() }
        val hasSpecial = password.any { "!@#\$%^&*".contains(it) }
        return hasLength && hasLetter && hasDigit && hasSpecial
    }

    private fun validatePasswords() {
        val newPassword = etNewPassword.text.toString()
        val confirmPassword = etConfirmPassword.text.toString()
        ivPasswordMatch.visibility = if (isPasswordValid(newPassword) && newPassword == confirmPassword) View.VISIBLE else View.GONE
    }

    private fun saveNewPasswordToServer(newPassword: String) {
        val email = intent.getStringExtra("email") ?: ""
        val request = ResetPasswordRequest(email, newPassword)

        RetrofitClient.instance.resetPassword(request)
            .enqueue(object : Callback<ResetPasswordResponse> {
                override fun onResponse(
                    call: Call<ResetPasswordResponse>,
                    response: Response<ResetPasswordResponse>
                ) {
                    if (response.isSuccessful && response.body() != null) {
                        val res = response.body()!!
                        if (res.status == "success" && res.user != null) {
                            val userName = res.user.name
                            val userEmail = res.user.email

                            Toast.makeText(this@ResetpasswordActivity, "✅ ${res.message}", Toast.LENGTH_SHORT).show()

                            val prefs = getSharedPreferences("MyAppPrefs", MODE_PRIVATE)
                            prefs.edit().apply {
                                putString("user_name", userName)
                                putString("user_email", userEmail)
                                apply()
                            }

                            val intent = Intent(this@ResetpasswordActivity, CareerguideActivity::class.java)
                            intent.putExtra("USER_NAME", userName)
                            intent.putExtra("USER_EMAIL", userEmail)
                            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                            startActivity(intent)
                            finish()
                        } else {
                            Toast.makeText(this@ResetpasswordActivity, "❌ ${res.message}", Toast.LENGTH_SHORT).show()
                        }
                    } else {
                        Toast.makeText(this@ResetpasswordActivity, "⚠ Server error", Toast.LENGTH_SHORT).show()
                    }
                }

                override fun onFailure(call: Call<ResetPasswordResponse>, t: Throwable) {
                    Toast.makeText(this@ResetpasswordActivity, "❌ Failed: ${t.message}", Toast.LENGTH_SHORT).show()
                }
            })
    }
}
