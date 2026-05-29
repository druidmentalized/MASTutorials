package mas.finalproject.persistence.tables

import mas.finalproject.persistence.tables.courses.Courses
import org.jetbrains.exposed.v1.core.ReferenceOption
import org.jetbrains.exposed.v1.core.Table

object CoursesTags : Table() {
    val courseId = reference("course_id", Courses, onDelete = ReferenceOption.CASCADE)
    val tagId = reference("tag_id", Tags, onDelete = ReferenceOption.RESTRICT)
    override val primaryKey = PrimaryKey(courseId, tagId, name = "PK_course_tags")
}