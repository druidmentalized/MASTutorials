package mas.finalproject.persistence.entities.course

import mas.finalproject.persistence.entities.CourseRun
import mas.finalproject.persistence.entities.Module
import mas.finalproject.persistence.entities.Tag
import mas.finalproject.persistence.entities.user.Instructor
import mas.finalproject.persistence.tables.CoursesTags
import mas.finalproject.persistence.tables.Modules
import mas.finalproject.persistence.tables.Qualifications
import mas.finalproject.persistence.tables.courses.CourseAvailability
import mas.finalproject.persistence.tables.courses.CoursePlace.*
import mas.finalproject.persistence.tables.courses.Courses
import mas.finalproject.persistence.tables.courses.runs.CoursesRuns
import org.jetbrains.exposed.v1.core.ResultRow
import org.jetbrains.exposed.v1.core.dao.id.EntityID
import org.jetbrains.exposed.v1.dao.IntEntity
import org.jetbrains.exposed.v1.dao.IntEntityClass
import java.math.BigDecimal.ZERO

abstract class Course(id: EntityID<Int>) : IntEntity(id) {
    companion object : IntEntityClass<Course>(Courses) {
        const val MAX_TITLE_LENGTH = 100

        override fun new(init: Course.() -> Unit) = super.new(init).also { it.validate() }
        override fun new(id: Int?, init: Course.() -> Unit) = super.new(id, init).also { it.validate() }

        override fun createInstance(entityId: EntityID<Int>, row: ResultRow?): Course =
            when (row?.get(Courses.place)) {
                LIVE -> LiveCourse(entityId)
                ONLINE -> OnlineCourse(entityId)
                else -> error("Can't instantiate course with id $row")
            }
    }

    var title by Courses.title
    var createdAt by Courses.createdAt

    var preceding by Course optionalReferencedOn Courses.precedingId
    val followUps by Course optionalReferrersOn Courses.precedingId
    var tags by Tag.Companion via CoursesTags
    val modules by Module.Companion referrersOn Modules.courseId
    var qualifiedInstructors by Instructor via Qualifications
    val courseRuns by CourseRun referrersOn CoursesRuns.courseId

    var availability by Courses.availability
    var sponsoredBy by Courses.sponsoredBy
    var pricing by Courses.pricing

    internal var place by Courses.place

    private fun validate() {
        require(title.length <= MAX_TITLE_LENGTH) { "Title cannot be longer than $MAX_TITLE_LENGTH" }

        when (availability) {
            CourseAvailability.FREE -> {
                checkNotNull(sponsoredBy?.takeIf { it.isNotBlank() }) { "Free course must have a sponsor" }
                check(pricing == null) { "Free course must not have a price" }
            }

            CourseAvailability.PAID -> {
                checkNotNull(pricing?.takeIf { it > ZERO }) { "Paid course must have a price" }
                check(sponsoredBy == null) { "Paid course must not have a sponsor" }
            }
        }

        require(generateSequence(preceding) { it.preceding }.none { it == this }) {
            "Course cannot reference itself directly or transitively"
        }
    }
}