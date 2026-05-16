package tables

import org.jetbrains.exposed.v1.core.dao.id.java.UUIDTable

object Users : UUIDTable("users") {
    val name = varchar("name", 255)
}
