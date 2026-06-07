package mas.finalproject.persistence.entities.course

import mas.finalproject.models.course.CourseEstimate
import mas.finalproject.persistence.entities.CourseRun
import mas.finalproject.persistence.entities.Module
import mas.finalproject.persistence.entities.Tag
import mas.finalproject.persistence.entities.user.Instructor
import mas.finalproject.persistence.tables.CoursesTags
import mas.finalproject.persistence.tables.Modules
import mas.finalproject.persistence.tables.Qualifications
import mas.finalproject.persistence.tables.courses.CourseAvailability
import mas.finalproject.persistence.tables.courses.CoursePlace
import mas.finalproject.persistence.tables.courses.CoursePlace.*
import mas.finalproject.persistence.tables.courses.Courses
import mas.finalproject.persistence.tables.courses.runs.CoursesRuns
import org.jetbrains.exposed.v1.core.ResultRow
import org.jetbrains.exposed.v1.core.dao.id.EntityID
import org.jetbrains.exposed.v1.dao.IntEntity
import org.jetbrains.exposed.v1.dao.IntEntityClass
import org.jetbrains.exposed.v1.jdbc.SizedCollection
import java.math.BigDecimal.ZERO
import kotlin.time.Clock
import kotlinx.datetime.TimeZone.Companion.currentSystemDefault
import kotlinx.datetime.todayIn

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

    var availability by Courses.availability
    var sponsoredBy by Courses.sponsoredBy
    var pricing by Courses.pricing

    internal var place by Courses.place

    var preceding by Course optionalReferencedOn Courses.precedingId
    val followUps by Course optionalReferrersOn Courses.precedingId
    var tags by Tag.Companion via CoursesTags
    val modules by Module.Companion referrersOn Modules.courseId
    var qualifiedInstructors by Instructor via Qualifications
    val courseRuns by CourseRun referrersOn CoursesRuns.courseId

    fun prepareCourseEstimate(): CourseEstimate = modules
        .fold(CourseEstimate(costliness = pricing?.toDouble() ?: 0.0)) { estimateAcc, module ->
            val materials = module.materials.toList()
            val moduleTime = materials.sumOf { it.estimatedStudyTime }
            val newLinks = materials.map { it.url }

            CourseEstimate(
                costliness = estimateAcc.costliness,
                modulesCount = estimateAcc.modulesCount + 1,
                studyTime = estimateAcc.studyTime + moduleTime,
                materialsLinks = estimateAcc.materialsLinks + newLinks
            )
        }

    fun createNext(
        title: String,
        place: CoursePlace? = null,
        availability: CourseAvailability? = null,
    ): Course {
        val effectivePlace = place ?: this.place
        val effectiveAvailability = availability ?: this.availability
        return when (effectivePlace) {
            LIVE -> LiveCourse.new {
                this.title = title
                this.preceding = this@Course
                this.createdAt = Clock.System.todayIn(currentSystemDefault())
                this.availability = effectiveAvailability
                this.sponsoredBy = this@Course.sponsoredBy
                this.pricing = this@Course.pricing
                this.address = (this@Course as? LiveCourse)?.address
            }
            ONLINE -> OnlineCourse.new {
                this.title = title
                this.preceding = this@Course
                this.createdAt = Clock.System.todayIn(currentSystemDefault())
                this.availability = effectiveAvailability
                this.sponsoredBy = this@Course.sponsoredBy
                this.pricing = this@Course.pricing
                this.platformUrl = (this@Course as? OnlineCourse)?.platformUrl
            }
        }
    }

    fun addFollowUp(course: Course) {
        if (course.preceding == this) return
        course.preceding = this
    }

    fun removeFollowUp(course: Course) {
        if (course.preceding != this) return
        course.preceding = null
    }

    fun addTag(tag: Tag) {
        if (tag in tags) return
        tags = SizedCollection(tags.toList() + tag)
        tag.addCourse(this)
    }

    fun removeTag(tag: Tag) {
        if (tag !in tags) return
        tags = SizedCollection(tags.toList() - tag)
        tag.removeCourse(this)
    }

    fun addModule(module: Module) {
        if (module.course == this) return
        module.course = this
    }

    fun addQualifiedInstructor(instructor: Instructor) {
        if (instructor in qualifiedInstructors) return
        qualifiedInstructors = SizedCollection(qualifiedInstructors.toList() + instructor)
        instructor.addQualification(this)
    }

    fun removeQualifiedInstructor(instructor: Instructor) {
        if (instructor !in qualifiedInstructors) return
        qualifiedInstructors = SizedCollection(qualifiedInstructors.toList() - instructor)
        instructor.removeQualification(this)
    }

    fun addCourseRun(run: CourseRun) {
        if (run.course == this) return
        run.course = this
    }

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