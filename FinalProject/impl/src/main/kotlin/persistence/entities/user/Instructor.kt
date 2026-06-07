package mas.finalproject.persistence.entities.user

import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import mas.finalproject.persistence.entities.CourseRun
import mas.finalproject.persistence.entities.CourseRun.Companion.ACTIVE_STATUSES
import mas.finalproject.persistence.entities.course.Course
import mas.finalproject.persistence.tables.Qualifications
import mas.finalproject.persistence.tables.courses.runs.CoursesRuns
import mas.finalproject.persistence.tables.users.Instructors
import mas.finalproject.util.datesOverlap
import mas.finalproject.util.timesOverlap
import org.jetbrains.exposed.v1.core.dao.id.EntityID
import org.jetbrains.exposed.v1.dao.IntEntity
import org.jetbrains.exposed.v1.dao.IntEntityClass

class Instructor(id: EntityID<Int>) : IntEntity(id) {
    companion object : IntEntityClass<Instructor>(Instructors)

    var user by User referencedOn Instructors.userId
    var rating by Instructors.rating

    val qualifications by Course via Qualifications
    val coursesRuns by CourseRun referrersOn CoursesRuns.instructorId

    fun freeFor(
        days: List<DayOfWeek>,
        startTime: LocalTime,
        endTime: LocalTime,
        startedAt: LocalDate,
        endedAt: LocalDate?,
        excludeRunId: EntityID<Int>? = null
    ): Boolean {
        val otherRuns = coursesRuns.filter { it.id != excludeRunId && it.status in ACTIVE_STATUSES }
        return otherRuns.none { other ->
            days.intersect(other.days.toSet()).isNotEmpty()
                    &&
            timesOverlap(startTime, endTime, other.startTime, other.endTime)
                    &&
            datesOverlap(startedAt, endedAt, other.startedAt, other.endedAt)
        }
    }
}
