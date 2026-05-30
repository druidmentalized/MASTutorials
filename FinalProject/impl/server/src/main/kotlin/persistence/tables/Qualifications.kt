package mas.finalproject.persistence.tables

import mas.finalproject.persistence.tables.courses.Courses
import mas.finalproject.persistence.tables.users.Instructors
import org.jetbrains.exposed.v1.core.Table

object Qualifications : Table("qualifications") {
    val courseId = reference("course_id", Courses)
    val instructorId = reference("instructor_id", Instructors)
    override val primaryKey = PrimaryKey(courseId, instructorId)
}