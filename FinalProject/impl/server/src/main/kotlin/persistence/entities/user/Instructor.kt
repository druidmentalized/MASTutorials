package mas.finalproject.persistence.entities.user

import mas.finalproject.persistence.entities.CourseRun
import mas.finalproject.persistence.entities.course.Course
import mas.finalproject.persistence.tables.Qualifications
import mas.finalproject.persistence.tables.courses.runs.CoursesRuns
import mas.finalproject.persistence.tables.users.Instructors
import org.jetbrains.exposed.v1.core.dao.id.EntityID
import org.jetbrains.exposed.v1.dao.IntEntity
import org.jetbrains.exposed.v1.dao.IntEntityClass

class Instructor(id: EntityID<Int>) : IntEntity(id) {
    companion object : IntEntityClass<Instructor>(Instructors)

    var user by User referencedOn Instructors.userId
    var rating by Instructors.rating

    val qualifications by Course via Qualifications
    val coursesRuns by CourseRun referrersOn CoursesRuns.instructorId
}
