package com.example.techtrek

import android.content.Intent
import android.os.Bundle
import android.text.InputType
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
    private lateinit var ivTogglePassword: ImageView   // 👈 Eye icon for password toggle

    private var isPasswordVisible = false  // track password state

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_registration)

        // Bind Views
        editFullName = findViewById(R.id.editFullName)
        editEmail = findViewById(R.id.editEmail)
        editPassword = findViewById(R.id.editPassword)
        editGoals = findViewById(R.id.editGoals)
        btnCreateAccount = findViewById(R.id.btnCreateAccount)
        tvSignIn = findViewById(R.id.tvSignIn)
        ivTogglePassword = findViewById(R.id.ivTogglePassword)

        // 🔑 Toggle password visibility
        ivTogglePassword.setOnClickListener {
            if (isPasswordVisible) {
                // Hide password
                editPassword.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
                ivTogglePassword.setImageResource(R.drawable.ic_eye) // closed eye
            } else {
                // Show password
                editPassword.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                ivTogglePassword.setImageResource(R.drawable.ic_eye_open) // open eye
            }
            editPassword.setSelection(editPassword.text.length) // keep cursor at end
            isPasswordVisible = !isPasswordVisible
        }

        // Register button click
        btnCreateAccount.setOnClickListener {
            val name = editFullName.text.toString().trim()
            val email = editEmail.text.toString().trim()
            val password = editPassword.text.toString().trim()
            val ambition = editGoals.text.toString().trim()

            if (name.isEmpty() || email.isEmpty() || password.isEmpty() || ambition.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
            } else {
                registerUser(name, email, password, ambition)
            }
        }

        // Handle "Sign In" click
        tvSignIn.setOnClickListener {
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
            finish()
        }
    }

    private fun registerUser(name: String, email: String, password: String, ambition: String) {
        val request = RegisterRequest(name, email, password, ambition)

        RetrofitClient.instance.registerUser(request)
            .enqueue(object : Callback<SignupResponse> {
                override fun onResponse(
                    call: Call<SignupResponse>,
                    response: Response<SignupResponse>
                ) {
                    if (response.isSuccessful) {
                        val res = response.body()
                        if (res != null && res.success) {
                            Toast.makeText(this@RegistrationActivity, "✅ Registered Successfully!", Toast.LENGTH_LONG).show()

                            // 👇 Redirect to CareerGuideActivity
                            val intent = Intent(this@RegistrationActivity, CareerguideActivity::class.java)

                            // Pass user details to next activity
                            intent.putExtra("USER_NAME", name)
                            intent.putExtra("USER_EMAIL", email)

                            startActivity(intent)
                            finish()
                        } else {
                            Toast.makeText(this@RegistrationActivity, "⚠️ ${res?.message}", Toast.LENGTH_LONG).show()
                        }
                    } else {
                        Toast.makeText(this@RegistrationActivity, "⚠️ Server error", Toast.LENGTH_LONG).show()
                    }
                }

                override fun onFailure(call: Call<SignupResponse>, t: Throwable) {
                    Toast.makeText(this@RegistrationActivity, "❌ Failed: ${t.message}", Toast.LENGTH_LONG).show()
                }
            })
    }
}
