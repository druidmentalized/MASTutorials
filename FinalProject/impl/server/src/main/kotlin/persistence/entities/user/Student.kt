package mas.finalproject.persistence.entities.user

import mas.finalproject.persistence.tables.users.Students
import org.jetbrains.exposed.v1.core.dao.id.EntityID
import org.jetbrains.exposed.v1.dao.IntEntity
import org.jetbrains.exposed.v1.dao.IntEntityClass

class Student(id: EntityID<Int>) : IntEntity(id) {
    companion object : IntEntityClass<Student>(Students)

    var user by User referencedOn Students.userId // TODO: think whether I need to check for nullability of that one
    var isVip by Students.isVip
    var learningGoal by Students.learningGoal

    fun suggestFollowUp() {
        // TODO: implement
        error("Not implemented yet")
    }

    fun calculateGPA() {
        // TODO: implement
        error("Not implemented yet")
    }
}
