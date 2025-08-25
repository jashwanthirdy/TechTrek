package com.example.techtrek

object CourseStore {
    private val courses = mutableListOf<Course>()

    fun add(course: Course) {
        courses.add(course)
    }

    fun remove(courseId: String) {
        courses.removeAll { it.id == courseId }
    }

    fun getAll(): List<Course> {
        return courses
    }

    fun clear() {
        courses.clear()
    }
}
