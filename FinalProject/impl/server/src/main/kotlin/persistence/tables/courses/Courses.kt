package mas.finalproject.persistence.tables.courses

import kotlinx.datetime.TimeZone.Companion.currentSystemDefault
import kotlinx.datetime.todayIn
import mas.finalproject.persistence.entities.course.Course.Companion.MAX_TITLE_LENGTH
import org.jetbrains.exposed.v1.core.ReferenceOption
import org.jetbrains.exposed.v1.core.dao.id.IntIdTable
import org.jetbrains.exposed.v1.datetime.*
import kotlin.time.Clock

object Courses : IntIdTable("course") {
    val title = varchar("title", MAX_TITLE_LENGTH)
    val createdAt = date("created_at").default(Clock.System.todayIn(currentSystemDefault()))
    val precedingId = reference("preceding_id", Courses, onDelete = ReferenceOption.SET_NULL).nullable()

    val availability = enumerationByName("availability", 255, CourseAvailability::class)
    val sponsoredBy = varchar("sponsored_by", 255).nullable()
    val pricing = decimal("pricing", 10, 2).nullable()

    val place = enumerationByName("place", 255, CoursePlace::class)
    val platformUrl = varchar("platform_url", 255).nullable()
    val address = varchar("address", 255).nullable()
}