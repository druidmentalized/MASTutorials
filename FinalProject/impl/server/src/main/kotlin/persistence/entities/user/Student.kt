package mas.finalproject.persistence.entities.user

import mas.finalproject.persistence.entities.Enrollment
import mas.finalproject.persistence.tables.Enrollments
import mas.finalproject.persistence.tables.courses.runs.RunStatus.COMPLETED
import mas.finalproject.persistence.tables.users.Students
import org.jetbrains.exposed.v1.core.dao.id.EntityID
import org.jetbrains.exposed.v1.dao.IntEntity
import org.jetbrains.exposed.v1.dao.IntEntityClass

class Student(id: EntityID<Int>) : IntEntity(id) {
    companion object : IntEntityClass<Student>(Students)

    var user by User referencedOn Students.userId // TODO: think whether I need to check for nullability of that one
    var isVip by Students.isVip
    var learningGoal by Students.learningGoal
    val enrollments by Enrollment referrersOn Enrollments

    fun suggestFollowUp() = enrollments
        .asSequence()
        .filter { it.courseRun.status == COMPLETED && it.passed }
        .map { it.courseRun.course }
        .distinct()
        .flatMap { it.followUps }
        .distinct()
        .toList()

    fun calculateGPA() = enrollments
        .filter { it.courseRun.status == COMPLETED }
        .map { it.finalGrade }
        .takeIf { it.isNotEmpty() }
        ?.average() ?: 0.0

    fun enroll() {
        // TODO: implement
        error("Not implemented yet")
    }

}
