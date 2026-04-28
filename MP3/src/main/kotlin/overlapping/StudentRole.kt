package org.project.overlapping

data class StudentRole(val learningGoal: String) {
    override fun toString(): String = " I'm student and I'd like to learn $learningGoal!"
}
