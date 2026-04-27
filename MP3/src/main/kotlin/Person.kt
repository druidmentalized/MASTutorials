package org.project

class Person(
    val name: String,
    var learningGoal: String? = null,
    var specialization: String? = null
    ) {

    private val _learnedCourses = mutableSetOf<Course>()
    val learnedCourses: Set<Course> get() = _learnedCourses

    private val _taughtCourses = mutableSetOf<Course>()
    val taughtCourses: Set<Course> get() = _taughtCourses


}
