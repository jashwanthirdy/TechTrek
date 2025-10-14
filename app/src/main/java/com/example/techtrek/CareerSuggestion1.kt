package com.example.techtrek

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.appbar.MaterialToolbar

class CareerSuggestion1 : AppCompatActivity() {

    private val TOTAL_QUESTIONS = 13
    private val answeredSet = mutableSetOf<Int>()
    private val QUESTIONS_IN_SCREEN1 = 5

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_career_suggestion1)

        val progressTop = findViewById<ProgressBar>(R.id.progressTop)
        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        val btnNext = findViewById<Button>(R.id.btnNext)

        // 🔙 Back
        toolbar.setNavigationOnClickListener {
            startActivity(Intent(this, CareerguideActivity::class.java))
            finish()
        }

        val rgAcademic = findViewById<RadioGroup>(R.id.rgAcademic)

        val langGroup = listOf(R.id.rbEnglish, R.id.rbTelugu, R.id.rbHindi, R.id.rbOther)
        val etDifficult = findViewById<EditText>(R.id.etDifficultSubjects)

        val workPrefs = listOf(
            R.id.cbProblemSolving, R.id.cbWorkingWithPeople,
            R.id.cbHandsOn, R.id.cbCreative
        )
        val enjoySubjects = listOf(
            R.id.cbMath, R.id.cbPhysics, R.id.cbBiology,
            R.id.cbComputers, R.id.cbSocial, R.id.cbLanguages
        )

        // ✅ Progress tracking
        rgAcademic.setOnCheckedChangeListener { _, checkedId ->
            if (checkedId != -1) markAnswered(1, progressTop) else markUnanswered(1, progressTop)
        }
        langGroup.forEach { id ->
            findViewById<RadioButton>(id).setOnCheckedChangeListener { _, _ ->
                if (langGroup.any { findViewById<RadioButton>(it).isChecked })
                    markAnswered(2, progressTop)
                else markUnanswered(2, progressTop)
            }
        }
        etDifficult.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                if (!s.isNullOrEmpty()) markAnswered(3, progressTop) else markUnanswered(3, progressTop)
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })
        workPrefs.forEach { id ->
            findViewById<CheckBox>(id).setOnCheckedChangeListener { _, _ ->
                if (workPrefs.any { findViewById<CheckBox>(it).isChecked })
                    markAnswered(4, progressTop)
                else markUnanswered(4, progressTop)
            }
        }
        enjoySubjects.forEach { id ->
            findViewById<CheckBox>(id).setOnCheckedChangeListener { _, _ ->
                if (enjoySubjects.any { findViewById<CheckBox>(it).isChecked })
                    markAnswered(5, progressTop)
                else markUnanswered(5, progressTop)
            }
        }

        // ✅ Next button
        btnNext.setOnClickListener {
            if (answeredSet.size < QUESTIONS_IN_SCREEN1) {
                Toast.makeText(this, "Please answer all the questions", Toast.LENGTH_SHORT).show()
            } else {
                // Collect answers
                val academic = rgAcademic.findViewById<RadioButton>(
                    rgAcademic.checkedRadioButtonId
                )?.text.toString()

                // 👉 multi-select for language
                val prelangSelected = langGroup.filter { findViewById<RadioButton>(it).isChecked }
                    .joinToString(",") { findViewById<RadioButton>(it).text.toString() }

                val difficult = etDifficult.text.toString()

                val workPrefSelected = workPrefs.filter { findViewById<CheckBox>(it).isChecked }
                    .joinToString(",") { findViewById<CheckBox>(it).text.toString() }

                val subPrefSelected = enjoySubjects.filter { findViewById<CheckBox>(it).isChecked }
                    .joinToString(",") { findViewById<CheckBox>(it).text.toString() }

                // Pass answers to next screen
                val intent = Intent(this, CareerSuggestion2::class.java)
                intent.putExtra("ANSWERED_IDS", answeredSet.toIntArray())
                intent.putExtra("cal", academic)
                intent.putExtra("prelang", prelangSelected)
                intent.putExtra("difficultSubjects", difficult)
                intent.putExtra("workpre", workPrefSelected)
                intent.putExtra("subpre", subPrefSelected)
                startActivity(intent)
            }
        }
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
