// app/src/main/java/com/example/techtrek/CareerresultActivity.kt
package com.example.techtrek

import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONObject

class CareerresultActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_careerresult)

        val back = findViewById<ImageView>(R.id.back_button)
        val tvReport = findViewById<TextView>(R.id.tvReport)
        back.setOnClickListener { finish() }

        val directReport = intent.getStringExtra("career_report")
        val raw = intent.getStringExtra("career_response")

        val report = when {
            !directReport.isNullOrBlank() -> directReport
            !raw.isNullOrBlank() -> {
                try {
                    val obj = JSONObject(raw)
                    obj.optString("report", raw)
                } catch (_: Exception) {
                    raw
                }
            }
            else -> ""
        }

        if (report.isBlank()) {
            tvReport.text = "Report will appear here."
            Toast.makeText(this, "No report received.", Toast.LENGTH_SHORT).show()
        } else {
            tvReport.text = report
        }
    }
}