package mas.finalproject.persistence.tables.users

import org.jetbrains.exposed.v1.core.dao.id.IntIdTable
import org.jetbrains.exposed.v1.datetime.date

object Users : IntIdTable("users") {
    val name = varchar("name", 255)
    val registeredAt = date("registered_at")
    val email = varchar("email", 255).uniqueIndex()
    val isAdmin = bool("is_admin").default(false)
}