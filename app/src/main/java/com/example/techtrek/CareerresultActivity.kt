package com.example.techtrek

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import org.json.JSONObject

class CareerresultActivity : AppCompatActivity() {

    private lateinit var tvCareerMatch: TextView
    private lateinit var branchesLayout: LinearLayout
    private lateinit var examsLayout: LinearLayout
    private lateinit var skillsLayout: LinearLayout
    private lateinit var stepsLayout: LinearLayout
    private lateinit var btnDownloadPdf: MaterialButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_careerresult)

        tvCareerMatch = findViewById(R.id.tvCareerMatch)
        branchesLayout = findViewById(R.id.branchesLayout)
        examsLayout = findViewById(R.id.examsLayout)
        skillsLayout = findViewById(R.id.skillsLayout)
        stepsLayout = findViewById(R.id.stepsLayout)
        btnDownloadPdf = findViewById(R.id.btnDownloadPdf)

        val jsonString = intent.getStringExtra("AI_REPORT") ?: ""
        if (jsonString.isNotEmpty()) {
            try {
                val jsonObj = JSONObject(jsonString)
                renderReport(jsonObj)
            } catch (_: Exception) {
                // If model returned plain text instead of JSON, still show something
                tvCareerMatch.text = jsonString
            }
        }

        btnDownloadPdf.setOnClickListener {
            Toast.makeText(this, "📄 PDF Download coming soon!", Toast.LENGTH_SHORT).show()
        }
    }

    private fun renderReport(jsonObj: JSONObject) {
        // Career Match
        tvCareerMatch.text = jsonObj.optString("career_match", "")

        // Recommended Branches
        branchesLayout.removeAllViews()
        if (jsonObj.has("recommended_branches")) {
            val branches = jsonObj.getJSONArray("recommended_branches")
            for (i in 0 until branches.length()) {
                val b = branches.getJSONObject(i)
                val branchView = TextView(this)
                branchView.text =
                    "${b.optString("name")} - ${b.optString("match")} | ${b.optString("salary")}\nRecruiters: ${b.optString("recruiters")}"
                branchesLayout.addView(branchView)
            }
        }

        // Key Entrance Exams
        examsLayout.removeAllViews()
        if (jsonObj.has("key_exams")) {
            val exams = jsonObj.getJSONArray("key_exams")
            for (i in 0 until exams.length()) {
                val e = exams.getJSONObject(i)
                val examView = TextView(this)
                examView.text =
                    "${e.optString("name")} | ${e.optString("timeline")} (${e.optString("preparation")})"
                examsLayout.addView(examView)
            }
        }

        // Skills to Develop
        skillsLayout.removeAllViews()
        if (jsonObj.has("skills_to_develop")) {
            val skills = jsonObj.getJSONArray("skills_to_develop")
            for (i in 0 until skills.length()) {
                val s = skills.getJSONObject(i)
                val skillView = TextView(this)
                skillView.text = "${s.optString("name")} - Progress: ${s.optInt("progress", 0)}%"
                skillsLayout.addView(skillView)
            }
        }

        // Next Steps
        stepsLayout.removeAllViews()
        if (jsonObj.has("next_steps")) {
            val steps = jsonObj.getJSONArray("next_steps")
            for (i in 0 until steps.length()) {
                val stepView = TextView(this)
                stepView.text = "${i + 1}. ${steps.optString(i)}"
                stepsLayout.addView(stepView)
            }
        }
    }
}