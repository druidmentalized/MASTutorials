package models

import java.util.UUID

data class CourseModule(val id: UUID, val name: String, val courseId: UUID) {
    fun describe() = println("This module will tell you about $name.")
}
