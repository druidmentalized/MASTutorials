package org.project

data class Tag(
    val name: String,
    val description: String,
) {
    private val _courses: MutableSet<Course> = mutableSetOf()
    val courses: Set<Course> get() = _courses

    fun addCourse(course: Course) {
        if (_courses.add(course)) course.addTag(this)
    }

    fun removeCourse(course: Course) {
        if (_courses.remove(course)) course.removeTag(this)
    }
}
