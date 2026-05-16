package tables

import org.jetbrains.exposed.v1.core.ReferenceOption
import org.jetbrains.exposed.v1.core.dao.id.java.UUIDTable

object Modules : UUIDTable("modules") {
    val name = varchar("name", 255)
    val courseId = reference("course_id", Courses, onDelete = ReferenceOption.CASCADE)
}
