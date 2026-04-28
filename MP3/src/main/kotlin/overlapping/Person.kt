package org.project.overlapping

class Person(
    val name: String,
    val studentRole: StudentRole? = null,
    val instructorRole: InstructorRole? = null
) {
    override fun toString(): String = buildString {
        append("Hello! my name is $name!")
        studentRole?.let { append(" $it") }
        instructorRole?.let { append(" $it") }
    }
}
