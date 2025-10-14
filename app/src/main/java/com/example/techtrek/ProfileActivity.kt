package com.example.techtrek

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.example.techtrek.retrofit.RetrofitClient
import com.example.techtrek.response.UpdateProfileRequest
import com.example.techtrek.response.UpdateProfileResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ProfileActivity : AppCompatActivity() {

    private lateinit var tvName: TextView
    private lateinit var tvEmail: TextView
    private lateinit var editName: EditText
    private lateinit var editEmail: EditText
    private lateinit var editCareerGoal: EditText
    private lateinit var btnSave: Button
    private lateinit var btnBack: ImageButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        // Bind views
        tvName = findViewById(R.id.tv_name)
        tvEmail = findViewById(R.id.tv_email)
        editName = findViewById(R.id.editName)
        editEmail = findViewById(R.id.editEmail)
        editCareerGoal = findViewById(R.id.editCareerGoal)
        btnSave = findViewById(R.id.btnSaveChanges)
        btnBack = findViewById(R.id.btn_back)

        // Get user details from SharedPreferences
        val prefs = getSharedPreferences("MyAppPrefs", MODE_PRIVATE)
        val name = prefs.getString("user_name", "N/A")
        val email = prefs.getString("user_email", "N/A")
        val userId = prefs.getInt("user_id", 0)
        val ambition = prefs.getString("user_ambition", "")

        // Display user info
        tvName.text = name
        tvEmail.text = email
        editName.setText(name)
        editEmail.setText(email)
        editCareerGoal.setText(ambition)

        // Back button → go to hamburger menu
        btnBack.setOnClickListener {
            goToHamburgerMenu(name ?: "Guest", email ?: "guest@example.com")
        }

        // Save changes button
        btnSave.setOnClickListener {
            val newName = editName.text.toString().trim()
            val newEmail = editEmail.text.toString().trim()
            val newGoal = editCareerGoal.text.toString().trim()

            if (newName.isEmpty() || newEmail.isEmpty() || newGoal.isEmpty()) {
                Toast.makeText(this, "All fields are required", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Update locally
            prefs.edit().apply {
                putString("user_name", newName)
                putString("user_email", newEmail)
                putString("user_ambition", newGoal)
                apply()
            }

            // Update remotely using Retrofit
            updateProfileOnServer(userId, newName, newEmail, newGoal)
        }
    }

    // ✅ Retrofit API call instead of hardcoded URL
    private fun updateProfileOnServer(userId: Int, name: String, email: String, goal: String) {
        if (userId == 0) {
            Toast.makeText(this, "User not logged in properly", Toast.LENGTH_SHORT).show()
            return
        }

        val request = UpdateProfileRequest(userId, name, email, goal)

        RetrofitClient.instance.updateProfile(request)
            .enqueue(object : Callback<UpdateProfileResponse> {
                override fun onResponse(
                    call: Call<UpdateProfileResponse>,
                    response: Response<UpdateProfileResponse>
                ) {
                    if (response.isSuccessful && response.body() != null) {
                        val res = response.body()!!
                        if (res.success) {
                            Toast.makeText(
                                this@ProfileActivity,
                                "Profile updated successfully",
                                Toast.LENGTH_SHORT
                            ).show()

                            tvName.text = name
                            tvEmail.text = email
                            goToHamburgerMenu(name, email)
                        } else {
                            Toast.makeText(
                                this@ProfileActivity,
                                "Update failed: ${res.message}",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    } else {
                        Toast.makeText(
                            this@ProfileActivity,
                            "⚠ Server error",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }

                override fun onFailure(call: Call<UpdateProfileResponse>, t: Throwable) {
                    Toast.makeText(
                        this@ProfileActivity,
                        "Network error: ${t.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            })
    }

    private fun goToHamburgerMenu(name: String, email: String) {
        val intent = Intent(this, HamburgermenuActivity::class.java)
        intent.putExtra("USER_NAME", name)
        intent.putExtra("USER_EMAIL", email)
        startActivity(intent)
        finish()
    }
}
