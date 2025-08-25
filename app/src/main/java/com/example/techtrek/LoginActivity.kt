package com.example.techtrek

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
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

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        // ✅ Match IDs with your XML
        editEmail = findViewById(R.id.emailInput)
        editPassword = findViewById(R.id.passwordInput)
        btnLogin = findViewById(R.id.loginButton)

        btnLogin.setOnClickListener {
            val email = editEmail.text.toString().trim()
            val password = editPassword.text.toString().trim()

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
            } else {
                loginUser(email, password)
            }
        }
    }

    private fun loginUser(email: String, password: String) {
        val request = LoginRequest(email, password)

        RetrofitClient.instance.loginUser(request)
            .enqueue(object : Callback<LoginResponse> {
                override fun onResponse(
                    call: Call<LoginResponse>,
                    response: Response<LoginResponse>
                ) {
                    if (response.isSuccessful && response.body() != null) {
                        val res = response.body()
                        if (res!!.success) {
                            Toast.makeText(
                                this@LoginActivity,
                                "✅ Welcome ${res.name}",
                                Toast.LENGTH_LONG
                            ).show()

                            // 👉 Redirect to CareerguideActivity
                            val intent = Intent(this@LoginActivity, CareerguideActivity::class.java)

                            // Optional: pass user details to the next screen
                            intent.putExtra("USER_NAME", res.name)
                            intent.putExtra("USER_EMAIL", res.email)

                            startActivity(intent)
                            finish() // close login so user can't go back
                        } else {
                            Toast.makeText(
                                this@LoginActivity,
                                "⚠️ ${res.message}",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    } else {
                        Toast.makeText(
                            this@LoginActivity,
                            "⚠️ Server Error",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }

                override fun onFailure(call: Call<LoginResponse>, t: Throwable) {
                    Toast.makeText(
                        this@LoginActivity,
                        "❌ Failed: ${t.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            })
    }
}
