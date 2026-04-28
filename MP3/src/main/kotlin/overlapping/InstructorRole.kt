package org.project.overlapping

data class InstructorRole(val specialization: String) {
    override fun toString(): String = "I'm instructor and I'm especially good at $specialization!"
}
