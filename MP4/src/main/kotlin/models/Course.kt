package models

import java.util.UUID


data class Course(val id: UUID, val title: String, val courseModules: List<CourseModule>) {
    fun summarize() = println("This course is titled '$title' and includes these modules: {${courseModules.map { it.name }}}.")
}
