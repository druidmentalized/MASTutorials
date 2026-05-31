package mas.finalproject.persistence.entities.user

import mas.finalproject.persistence.tables.users.Instructors
import mas.finalproject.persistence.tables.users.Students
import mas.finalproject.persistence.tables.users.Users
import org.jetbrains.exposed.v1.core.dao.id.EntityID
import org.jetbrains.exposed.v1.dao.IntEntity
import org.jetbrains.exposed.v1.dao.IntEntityClass

class User(id: EntityID<Int>) : IntEntity(id) {
    companion object : IntEntityClass<User>(Users)

    var name by Users.name
    var registeredAt by Users.registeredAt
    var email by Users.email
    var isAdmin by Users.isAdmin

    val student by Student optionalBackReferencedOn Students.userId
    val instructor by Instructor optionalBackReferencedOn Instructors.userId
}
