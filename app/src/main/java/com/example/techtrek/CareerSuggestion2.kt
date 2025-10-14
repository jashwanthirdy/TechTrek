package com.example.techtrek

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.android.volley.Response
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.google.android.material.appbar.MaterialToolbar

class CareerSuggestion2 : AppCompatActivity() {

    private val TOTAL_QUESTIONS = 13
    private val answeredSet = mutableSetOf<Int>()

    private val serverUrl = "http://10.149.171.71/app_db/career_suggestion.php"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_career_suggestion2)

        val progressTop = findViewById<ProgressBar>(R.id.progressTop)
        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        val btnGetRec = findViewById<Button>(R.id.btnGetRecommendations)

        // Restore answers from screen 1
        intent.getIntArrayExtra("ANSWERED_IDS")?.forEach { answeredSet.add(it) }
        updateProgress(progressTop)

        toolbar.setNavigationOnClickListener { finish() }

        // Q6 Dream Careers
        val etDreamCareers = findViewById<EditText>(R.id.etDreamCareers)
        etDreamCareers.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                if (!s.isNullOrEmpty()) markAnswered(6, progressTop)
                else markUnanswered(6, progressTop)
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        // Q7 Domains of Interest
        val domains = listOf(
            R.id.cbTechnology,
            R.id.cbHealth,
            R.id.cbEngineering,
            R.id.cbGovernment,
            R.id.cbBusiness,
            R.id.cbUndecided
        )
        domains.forEach { id ->
            findViewById<CheckBox>(id).setOnCheckedChangeListener { _, _ ->
                if (domains.any { findViewById<CheckBox>(it).isChecked })
                    markAnswered(7, progressTop)
                else markUnanswered(7, progressTop)
            }
        }

        // Q8 Study Duration
        val rgStudyDuration = findViewById<RadioGroup>(R.id.rgStudyDuration)
        rgStudyDuration.setOnCheckedChangeListener { _, checkedId ->
            if (checkedId != -1) markAnswered(8, progressTop)
            else markUnanswered(8, progressTop)
        }

        // Q9 Career Approach
        val rgCareerApproach = findViewById<RadioGroup>(R.id.rgCareerApproach)
        rgCareerApproach.setOnCheckedChangeListener { _, checkedId ->
            if (checkedId != -1) markAnswered(9, progressTop)
            else markUnanswered(9, progressTop)
        }

        // Q10 Entrance Exams
        val rgEntrance = findViewById<RadioGroup>(R.id.rgEntrance)
        rgEntrance.setOnCheckedChangeListener { _, checkedId ->
            if (checkedId != -1) markAnswered(10, progressTop)
            else markUnanswered(10, progressTop)
        }

        // Q11 Tech Comfort
        val rgTechComfort = findViewById<RadioGroup>(R.id.rgTechComfort)
        rgTechComfort.setOnCheckedChangeListener { _, checkedId ->
            if (checkedId != -1) markAnswered(11, progressTop)
            else markUnanswered(11, progressTop)
        }

        // Q12 Preferred Learning Methods
        val learningMethods = listOf(
            R.id.cbWatchingVideos,
            R.id.cbReadingNotes,
            R.id.cbProjects,
            R.id.cbGuidance
        )
        learningMethods.forEach { id ->
            findViewById<CheckBox>(id).setOnCheckedChangeListener { _, _ ->
                if (learningMethods.any { findViewById<CheckBox>(it).isChecked })
                    markAnswered(12, progressTop)
                else markUnanswered(12, progressTop)
            }
        }

        // Q13 Future Insights
        val insights = listOf(
            R.id.cbHighestPaying,
            R.id.cbInDemandSkills,
            R.id.cbInternships,
            R.id.cbGovtVsPrivate
        )
        insights.forEach { id ->
            findViewById<CheckBox>(id).setOnCheckedChangeListener { _, _ ->
                if (insights.any { findViewById<CheckBox>(it).isChecked })
                    markAnswered(13, progressTop)
                else markUnanswered(13, progressTop)
            }
        }

        // ✅ Submit button
        btnGetRec.setOnClickListener {
            if (answeredSet.size < TOTAL_QUESTIONS) {
                Toast.makeText(this, "Please answer all the questions", Toast.LENGTH_SHORT).show()
            } else {
                sendDataToServer(
                    etDreamCareers,
                    rgStudyDuration,
                    rgCareerApproach,
                    rgEntrance,
                    rgTechComfort,
                    domains,
                    learningMethods,
                    insights
                )
            }
        }
    }

    // ✅ Helper for Domains of Interest
    private fun getSelectedDomains(): String {
        val mapping = mapOf(
            R.id.cbTechnology to "Technology",
            R.id.cbHealth to "Health",
            R.id.cbEngineering to "Engineering",
            R.id.cbGovernment to "Government",
            R.id.cbBusiness to "Business",
            R.id.cbUndecided to "Undecided"
        )

        return mapping.filter { (id, _) -> findViewById<CheckBox>(id).isChecked }
            .values.joinToString(",")
    }

    // ✅ Helper for Preferred Learning
    private fun getSelectedPrelearn(): String {
        val mapping = mapOf(
            R.id.cbWatchingVideos to "Watching Videos",
            R.id.cbReadingNotes to "Reading Notes",
            R.id.cbProjects to "Hands-on Projects",
            R.id.cbGuidance to "One-on-one Guidance"
        )

        return mapping.filter { (id, _) -> findViewById<CheckBox>(id).isChecked }
            .values.joinToString(",")
    }

    private fun sendDataToServer(
        etDreamCareers: EditText,
        rgStudyDuration: RadioGroup,
        rgCareerApproach: RadioGroup,
        rgEntrance: RadioGroup,
        rgTechComfort: RadioGroup,
        domains: List<Int>,
        learningMethods: List<Int>,
        insights: List<Int>
    ) {
        val queue = Volley.newRequestQueue(this)

        val stringRequest = object : StringRequest(
            Method.POST, serverUrl,
            Response.Listener { response ->
                Toast.makeText(this, "✅ Saved: $response", Toast.LENGTH_LONG).show()
                startActivity(Intent(this, CareerresultActivity::class.java))
            },
            Response.ErrorListener { error ->
                Toast.makeText(this, "❌ Error: ${error.message}", Toast.LENGTH_LONG).show()
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                val params = HashMap<String, String>()

                // Screen 1 values
                params["cal"] = intent.getStringExtra("cal") ?: ""
                params["prelang"] = intent.getStringExtra("prelang") ?: ""
                params["subpre"] = intent.getStringExtra("subpre") ?: ""
                params["difficultSubjects"] = intent.getStringExtra("difficultSubjects") ?: ""
                params["workpre"] = intent.getStringExtra("workpre") ?: ""

                // Screen 2 values
                params["Dream"] = etDreamCareers.text.toString()

                // ✅ Updated lines
                params["doi"] = getSelectedDomains()
                params["prelearn"] = getSelectedPrelearn()

                // ✅ Study Duration (matches DB enum)
                val selectedStudy = rgStudyDuration.checkedRadioButtonId
                params["studydur"] = if (selectedStudy != -1)
                    findViewById<RadioButton>(selectedStudy).text.toString().trim()
                else ""

                val selectedCareer = rgCareerApproach.checkedRadioButtonId
                params["pcr"] = if (selectedCareer != -1)
                    findViewById<RadioButton>(selectedCareer).text.toString().trim()
                else ""

                val selectedEntrance = rgEntrance.checkedRadioButtonId
                params["otee"] = if (selectedEntrance != -1)
                    findViewById<RadioButton>(selectedEntrance).text.toString().lowercase()
                else ""

                val selectedTech = rgTechComfort.checkedRadioButtonId
                params["techcomfrot"] = if (selectedTech != -1)
                    findViewById<RadioButton>(selectedTech).text.toString().trim()
                else ""

                // ✅ Future Insights
                params["futureinsights"] = insights.filter { findViewById<CheckBox>(it).isChecked }
                    .joinToString(",") { findViewById<CheckBox>(it).text.toString().trim() }

                return params
            }
        }

        queue.add(stringRequest)
    }

    private fun markAnswered(id: Int, bar: ProgressBar) {
        answeredSet.add(id)
        updateProgress(bar)
    }

    private fun markUnanswered(id: Int, bar: ProgressBar) {
        answeredSet.remove(id)
        updateProgress(bar)
    }

    private fun updateProgress(bar: ProgressBar) {
        val percent = ((answeredSet.size.toFloat() / TOTAL_QUESTIONS) * 100).toInt()
        bar.progress = percent
    }
}