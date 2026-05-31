package mas.finalproject.persistence.tables

import org.jetbrains.exposed.v1.core.dao.id.IntIdTable

object Tags : IntIdTable("tags") {
    val name = varchar("name", 255)
    val description = varchar("description", 1000)
}