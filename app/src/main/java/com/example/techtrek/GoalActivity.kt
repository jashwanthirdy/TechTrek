package com.example.techtrek

import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import com.google.android.material.button.MaterialButton
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import org.json.JSONObject
import java.io.IOException

class GoalActivity : AppCompatActivity() {

    private lateinit var inputCareerGoal: AutoCompleteTextView
    private lateinit var btnGetCareerPath: MaterialButton
    private lateinit var tvRecommendations: TextView
    private lateinit var resultBox: LinearLayout
    private lateinit var backIcon: ImageView

    private var jsonObject: JSONObject? = null
    private lateinit var careerList: List<String>
    private lateinit var adapter: ArrayAdapter<String>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_goal)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Views
        inputCareerGoal = findViewById(R.id.inputCareerGoal)
        btnGetCareerPath = findViewById(R.id.btnGetCareerPath)
        tvRecommendations = findViewById(R.id.tvRecommendations)
        resultBox = findViewById(R.id.resultBox)
        backIcon = findViewById(R.id.back_icon)

        backIcon.setOnClickListener { finish() }

        // Load JSON
        val jsonString = loadJSONFromRaw()
        if (jsonString != null) {
            jsonObject = JSONObject(jsonString)
            careerList = jsonObject!!.keys().asSequence().toList()

            // Autocomplete adapter
            adapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, careerList)
            inputCareerGoal.setAdapter(adapter)
            inputCareerGoal.threshold = 1
        } else {
            careerList = emptyList()
        }

        // Button Click
        btnGetCareerPath.setOnClickListener {
            val enteredGoal = inputCareerGoal.text.toString().trim()

            if (enteredGoal.isEmpty()) {
                showResult("Please enter a career goal.")
                return@setOnClickListener
            }

            val matchedKeys = findPartialMatches(enteredGoal)

            if (matchedKeys.isNotEmpty()) {
                val builder = StringBuilder()
                for (key in matchedKeys) {
                    val careerObj = jsonObject!!.getJSONObject(key)
                    builder.append("🎯 $key\n")
                    builder.append("10th: ${careerObj.getString("10th")}\n")
                    builder.append("12th: ${careerObj.getString("12th")}\n")
                    builder.append("UG: ${careerObj.getString("UG")}\n")
                    builder.append("PG: ${careerObj.getString("PG")}\n")
                    builder.append("Skills: ${careerObj.getString("Skills")}\n\n")
                }
                showResult(builder.toString().trim())
            } else {
                showResult("No data found for \"$enteredGoal\"")
            }
        }
    }

    // Load JSON from res/raw
    private fun loadJSONFromRaw(): String? {
        return try {
            val inputStream = resources.openRawResource(R.raw.careers)
            val size = inputStream.available()
            val buffer = ByteArray(size)
            inputStream.read(buffer)
            inputStream.close()
            String(buffer, Charsets.UTF_8)
        } catch (ex: IOException) {
            ex.printStackTrace()
            null
        }
    }

    // Partial match search
    private fun findPartialMatches(userInput: String): List<String> {
        return careerList.filter { it.contains(userInput, ignoreCase = true) }
    }

    // Show results
    private fun showResult(text: String) {
        tvRecommendations.text = text
        resultBox.visibility = View.VISIBLE
    }
}
