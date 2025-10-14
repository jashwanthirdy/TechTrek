package com.example.techtrek

data class CareerReport(
    val careerMatch: String,
    val recommendedBranches: List<Branch>,
    val keyExams: List<Exam>,
    val skillsToDevelop: List<Skill>,
    val nextSteps: List<String>
)

data class Branch(
    val name: String,
    val match: String,
    val salary: String,
    val recruiters: String
)

data class Exam(
    val name: String,
    val timeline: String,
    val preparation: String
)

data class Skill(
    val name: String,
    val progress: Int
)
