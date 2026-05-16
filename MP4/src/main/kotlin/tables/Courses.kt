package tables

import org.jetbrains.exposed.v1.core.dao.id.java.UUIDTable

object Courses : UUIDTable("courses") {
    val title = varchar("title", 255)
}
