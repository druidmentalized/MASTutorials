package tables

import org.jetbrains.exposed.v1.core.dao.id.java.UUIDTable

object Materials : UUIDTable("materials") {
    val url = varchar("url", 255)
}
