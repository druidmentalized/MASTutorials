package mas.finalproject.persistence.entities

import mas.finalproject.persistence.tables.CoursesTags
import mas.finalproject.persistence.tables.course.CourseAvailability.FREE
import mas.finalproject.persistence.tables.course.CourseAvailability.PAID
import mas.finalproject.persistence.tables.course.CoursePlace.LIVE
import mas.finalproject.persistence.tables.course.CoursePlace.ONLINE
import mas.finalproject.persistence.tables.course.Courses
import org.jetbrains.exposed.v1.core.dao.id.EntityID
import org.jetbrains.exposed.v1.dao.IntEntity
import org.jetbrains.exposed.v1.dao.IntEntityClass
import java.math.BigDecimal.ZERO

class Course(id: EntityID<Int>) : IntEntity(id) {
    companion object : IntEntityClass<Course>(Courses) {
        override fun new(init: Course.() -> Unit) =
            super.new(init).also { it.validate() }

        override fun new(id: Int?, init: Course.() -> Unit) =
            super.new(id, init).also { it.validate() }
    }

    var title by Courses.title
    var createdAt by Courses.createdAt
    var preceding by Course optionalReferencedOn Courses.preceding
    val followUps by Course optionalReferrersOn Courses.preceding
    var tags by Tag via CoursesTags

    var availability by Courses.availability
    var sponsoredBy by Courses.sponsoredBy
    var pricing by Courses.pricing

    var place by Courses.place
    var platformUrl by Courses.platformUrl
    var address by Courses.address

    private fun validate() {
        require(title.length <= Courses.MAX_TITLE_LENGTH) { "Title cannot be longer than ${Courses.MAX_TITLE_LENGTH}" }

        when (availability) {
            FREE -> requireNotNull(sponsoredBy?.takeIf { it.isNotBlank() }) { "Free course must have a sponsor" }
            PAID -> requireNotNull(pricing?.takeIf { it > ZERO }) { "Paid course must have a price" }
        }

        when (place) {
            ONLINE -> requireNotNull(platformUrl?.takeIf { it.isNotBlank() }) { "Online course must have a URL" }
            LIVE -> requireNotNull(address?.takeIf { it.isNotBlank() }) { "Live course must have an address" }
        }

        require(generateSequence(preceding) { it.preceding }.none { it == this }) {
            "Course cannot reference itself directly or transitively"
        }
    }
}