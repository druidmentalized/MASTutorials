package mas.finalproject.persistence.tables

import mas.finalproject.persistence.tables.courses.Courses
import org.jetbrains.exposed.v1.core.ReferenceOption
import org.jetbrains.exposed.v1.core.dao.id.IntIdTable

object Modules : IntIdTable("modules") {
    val title = varchar("title", 255)
    val position = integer("position")
    val courseId = reference("course_id", Courses, onDelete = ReferenceOption.CASCADE)
}