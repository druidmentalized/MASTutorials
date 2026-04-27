package org.project

class Course internal constructor(
    val title: String,
    var platformUrl: String? = null,
    var address: String? = null
) {
    private val _students = mutableSetOf<Student>()
    val students: Set<Student> get() = _students

    private val _instructors = mutableSetOf<Instructor>()
    val instructors: Set<Instructor> get() = _instructors

    companion object {
        // TODO: make factory classes for different course types
    }
}
