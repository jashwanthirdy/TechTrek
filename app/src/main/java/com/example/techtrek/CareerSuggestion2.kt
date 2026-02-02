package com.example.techtrek

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.android.volley.DefaultRetryPolicy
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.google.android.material.appbar.MaterialToolbar

class CareerSuggestion2 : AppCompatActivity() {

    private val TOTAL_QUESTIONS = 13
    private val answeredSet = mutableSetOf<Int>()

    // Change to your PC's IP if different (same Wi‑Fi as phone)
    // Example: "http://192.168.1.50/app_db/career_suggestion.php"
    private val serverUrl = "http://10.125.11/5.71/app_db/career_suggestion.php"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_career_suggestion2)

        val progressTop = findViewById<ProgressBar>(R.id.progressTop)
        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        val btnGetRec = findViewById<Button>(R.id.btnGetRecommendations)

        toolbar.setNavigationOnClickListener { finish() }

        intent.getIntArrayExtra("ANSWERED_IDS")?.forEach { answeredSet.add(it) }
        updateProgress(progressTop)

        val etDreamCareers = findViewById<EditText>(R.id.etDreamCareers)
        etDreamCareers.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                if (!s.isNullOrEmpty()) markAnswered(6, progressTop) else markUnanswered(6, progressTop)
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        val domains = listOf(R.id.cbTechnology, R.id.cbHealth, R.id.cbEngineering, R.id.cbGovernment, R.id.cbBusiness, R.id.cbUndecided)
        domains.forEach { id ->
            findViewById<CheckBox>(id).setOnCheckedChangeListener { _, _ ->
                if (domains.any { findViewById<CheckBox>(it).isChecked }) markAnswered(7, progressTop) else markUnanswered(7, progressTop)
            }
        }

        findViewById<RadioGroup>(R.id.rgStudyDuration).setOnCheckedChangeListener { _, checkedId ->
            if (checkedId != -1) markAnswered(8, progressTop) else markUnanswered(8, progressTop)
        }
        findViewById<RadioGroup>(R.id.rgCareerApproach).setOnCheckedChangeListener { _, checkedId ->
            if (checkedId != -1) markAnswered(9, progressTop) else markUnanswered(9, progressTop)
        }
        findViewById<RadioGroup>(R.id.rgEntrance).setOnCheckedChangeListener { _, checkedId ->
            if (checkedId != -1) markAnswered(10, progressTop) else markUnanswered(10, progressTop)
        }
        findViewById<RadioGroup>(R.id.rgTechComfort).setOnCheckedChangeListener { _, checkedId ->
            if (checkedId != -1) markAnswered(11, progressTop) else markUnanswered(11, progressTop)
        }

        val learningMethods = listOf(R.id.cbWatchingVideos, R.id.cbReadingNotes, R.id.cbProjects, R.id.cbGuidance)
        learningMethods.forEach { id ->
            findViewById<CheckBox>(id).setOnCheckedChangeListener { _, _ ->
                if (learningMethods.any { findViewById<CheckBox>(it).isChecked }) markAnswered(12, progressTop) else markUnanswered(12, progressTop)
            }
        }

        val insights = listOf(R.id.cbHighestPaying, R.id.cbInDemandSkills, R.id.cbInternships, R.id.cbGovtVsPrivate)
        insights.forEach { id ->
            findViewById<CheckBox>(id).setOnCheckedChangeListener { _, _ ->
                if (insights.any { findViewById<CheckBox>(it).isChecked }) markAnswered(13, progressTop) else markUnanswered(13, progressTop)
            }
        }

        btnGetRec.setOnClickListener { sendCareerData() }
    }

    private fun markAnswered(qNum: Int, progressTop: ProgressBar) {
        answeredSet.add(qNum)
        updateProgress(progressTop)
    }

    private fun markUnanswered(qNum: Int, progressTop: ProgressBar) {
        answeredSet.remove(qNum)
        updateProgress(progressTop)
    }

    private fun updateProgress(progressBar: ProgressBar) {
        val progress = (answeredSet.size.toFloat() / TOTAL_QUESTIONS) * 100
        progressBar.progress = progress.toInt()
    }

    private fun sendCareerData() {
        val stringRequest = object : StringRequest(
            Request.Method.POST, serverUrl,
            { response ->
                try {
                    val obj = org.json.JSONObject(response)
                    if (obj.optBoolean("ok")) {
                        val report = obj.optString("report", "")
                        val intent = Intent(this, CareerresultActivity::class.java)
                        intent.putExtra("career_report", report)
                        intent.putExtra("career_response", response)
                        startActivity(intent)
                    } else {
                        val err = obj.optString("ai_error", obj.optString("error", "Save failed"))
                        Toast.makeText(this, err, Toast.LENGTH_LONG).show()
                    }
                } catch (e: Exception) {
                    Toast.makeText(this, "Bad response: ${e.message}", Toast.LENGTH_LONG).show()
                }
            },
            { error ->
                val net = error.networkResponse
                val msg = buildString {
                    append("Network error")
                    if (net != null) {
                        append(" (${net.statusCode}) ")
                        try {
                            val body = String(net.data ?: ByteArray(0))
                            append(body.take(300))
                        } catch (_: Exception) {}
                    } else {
                        append(": ").append(error.toString())
                    }
                }
                Toast.makeText(this, msg, Toast.LENGTH_LONG).show()
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                val params = HashMap<String, String>()

                // Screen 1 answers from Intent
                val cal = intent.getStringExtra("cal") ?: ""
                val prelang = intent.getStringExtra("prelang") ?: ""
                val subpre = intent.getStringExtra("subpre") ?: ""
                val difficultSubjects = intent.getStringExtra("difficultSubjects") ?: ""
                val workpre = intent.getStringExtra("workpre") ?: ""

                // Q6 Dream
                val dreamCareers = findViewById<EditText>(R.id.etDreamCareers).text.toString().trim()

                // Q7 Domains
                val domainsCsv = listOf(
                    "Technology" to R.id.cbTechnology,
                    "Health" to R.id.cbHealth,
                    "Engineering" to R.id.cbEngineering,
                    "Government" to R.id.cbGovernment,
                    "Business" to R.id.cbBusiness,
                    "Undecided" to R.id.cbUndecided
                ).filter { findViewById<CheckBox>(it.second).isChecked }
                    .joinToString(",") { it.first }

                // Q8 Study Duration (normalize to DB enum)
                val rgStudyDuration = findViewById<RadioGroup>(R.id.rgStudyDuration)
                val studyRaw = rgStudyDuration.findViewById<RadioButton>(
                    rgStudyDuration.checkedRadioButtonId
                )?.text?.toString() ?: ""
                val studydur = when (studyRaw) {
                    "2 years (Intermediate / Short Courses)" -> studyRaw
                    "3 years (Polytechnic, ITI)" -> "3 years (Polytechnic,ITI)"
                    "4+ years (Professional Degrees)" -> studyRaw
                    else -> ""
                }

                // Q9 Career Approach
                val rgCareerApproach = findViewById<RadioGroup>(R.id.rgCareerApproach)
                val pcr = rgCareerApproach.findViewById<RadioButton>(
                    rgCareerApproach.checkedRadioButtonId
                )?.text?.toString() ?: ""

                // Q10 Entrance (lowercase yes/no/maybe)
                val rgEntrance = findViewById<RadioGroup>(R.id.rgEntrance)
                val oteeRaw = rgEntrance.findViewById<RadioButton>(
                    rgEntrance.checkedRadioButtonId
                )?.text?.toString()?.lowercase() ?: ""
                val otee = when (oteeRaw) {
                    "yes", "no", "maybe" -> oteeRaw
                    else -> ""
                }

                // Q11 Tech Comfort (column is 'techcomfrot')
                val rgTechComfort = findViewById<RadioGroup>(R.id.rgTechComfort)
                val techcomfrot = rgTechComfort.findViewById<RadioButton>(
                    rgTechComfort.checkedRadioButtonId
                )?.text?.toString() ?: ""

                // Q12 Preferred Learning (normalize to DB set)
                val prelearnCsv = listOf(
                    "Watching Videos" to R.id.cbWatchingVideos,
                    "Reading Notes" to R.id.cbReadingNotes,
                    "Hands-on projects" to R.id.cbProjects,
                    "One-on-one Guidance" to R.id.cbGuidance
                ).filter { findViewById<CheckBox>(it.second).isChecked }
                    .joinToString(",") { it.first }

                // Q13 Future Insights
                val insightsCsv = listOf(
                    "Highest paying jobs after B.Tech" to R.id.cbHighestPaying,
                    "In-demand skills in each stream" to R.id.cbInDemandSkills,
                    "Internships during college" to R.id.cbInternships,
                    "Govt vs Private sector comparisons" to R.id.cbGovtVsPrivate
                ).filter { findViewById<CheckBox>(it.second).isChecked }
                    .joinToString(",") { it.first }

                // Optional: email to resolve user_id server-side
                val email = getSharedPreferences("UserSession", MODE_PRIVATE)
                    .getString("email", "") ?: ""
                params["email"] = email

                // Exact keys PHP expects
                params["cal"] = cal
                params["prelang"] = prelang
                params["subpre"] = subpre
                params["difficultSubjects"] = difficultSubjects
                params["workpre"] = workpre
                params["Dream"] = dreamCareers
                params["doi"] = domainsCsv
                params["studydur"] = studydur
                params["pcr"] = pcr
                params["otee"] = otee
                params["techcomfrot"] = techcomfrot
                params["prelearn"] = prelearnCsv
                params["futureinsights"] = insightsCsv

                return params
            }
        }.apply {
            retryPolicy = DefaultRetryPolicy(
                20000, // 20s
                0,
                1f
            )
        }

        Volley.newRequestQueue(this).add(stringRequest)
    }
}