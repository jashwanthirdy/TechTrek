package com.example.techtrek

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doOnTextChanged
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class SavedCoursesActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: SavedCoursesAdapter
    private val courseList = mutableListOf<Course>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_savedcourses)

        // Back button to Hamburger menu
        val btnBack = findViewById<ImageView>(R.id.btnBack)
        btnBack.setOnClickListener {
            val intent = Intent(this, HamburgermenuActivity::class.java)
            val prefs = getSharedPreferences("MyAppPrefs", MODE_PRIVATE)
            intent.putExtra("USER_NAME", prefs.getString("user_name", "Guest"))
            intent.putExtra("USER_EMAIL", prefs.getString("user_email", "guest@example.com"))
            startActivity(intent)
            finish()
        }

        recyclerView = findViewById(R.id.savedRecyclerView)
        recyclerView.layoutManager = LinearLayoutManager(this)

        // Adapter with Delete, Favorite, and Open actions
        adapter = SavedCoursesAdapter(
            courseList = courseList,
            onDeleteClick = { course ->
                CourseStore.remove(course.id)
                courseList.remove(course)
                adapter.notifyDataSetChanged()
                Toast.makeText(this, "${course.title} deleted", Toast.LENGTH_SHORT).show()
            },
            onFavoriteClick = { course ->
                course.isFavorite = !course.isFavorite
                adapter.notifyDataSetChanged()
                Toast.makeText(this, "${course.title} favorite: ${course.isFavorite}", Toast.LENGTH_SHORT).show()
            },
            onOpenClick = { course ->
                val intent = when(course.id) {
                    "mpc" -> Intent(this, MpcActivity::class.java)
                    "bipc" -> Intent(this, BipcActivity::class.java)
                    "hec" -> Intent(this, HecActivity::class.java)
                    "cec" -> Intent(this, CecActivity::class.java)
                    "mec" -> Intent(this, MecActivity::class.java)
                    "cse" -> Intent(this, CseActivity::class.java)
                    "eee" -> Intent(this, EeeActivity::class.java)
                    "ece" -> Intent(this, EceActivity::class.java)
                    "it"  -> Intent(this, ItActivity::class.java)
                    "paramedical" -> Intent(this, ParamedicalActivity::class.java)
                    "polytechnic" -> Intent(this, PolytechnicActivity::class.java)
                    "iti" -> Intent(this, ItiActivity::class.java)
                    else -> null
                }
                intent?.let { startActivity(it) }
            }
        )

        recyclerView.adapter = adapter

        // Search functionality
        val etSearch = findViewById<EditText>(R.id.etSearch)
        etSearch.doOnTextChanged { text, _, _, _ ->
            val filtered = CourseStore.getAll().filter {
                it.title.contains(text.toString(), ignoreCase = true) ||
                        it.subtitle.contains(text.toString(), ignoreCase = true)
            }.toMutableList()
            adapter.updateList(filtered)
        }

        // Clear All button
        val btnClearAll = findViewById<View>(R.id.btnClearAllCard)
        btnClearAll.setOnClickListener {
            CourseStore.clear()
            courseList.clear()
            adapter.notifyDataSetChanged()
            Toast.makeText(this, "All saved courses cleared", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onResume() {
        super.onResume()
        courseList.clear()
        courseList.addAll(CourseStore.getAll())
        adapter.notifyDataSetChanged()
    }
}
