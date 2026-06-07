package mas.finalproject.models.course

import mas.finalproject.models.run.RunItem
import mas.finalproject.models.run.toItems
import mas.finalproject.persistence.entities.course.Course
import mas.finalproject.persistence.entities.course.LiveCourse
import mas.finalproject.persistence.tables.courses.CourseAvailability

data class CourseItem(
    val id: Int,
    val title: String,
    val isLive: Boolean = false,
    val availability: CourseAvailability = CourseAvailability.FREE,
    val runs: List<RunItem>
)

fun Course.toItem() = CourseItem(
    id = id.value,
    title = title,
    isLive = this is LiveCourse,
    availability = availability,
    runs = courseRuns.toItems()
)

fun Iterable<Course>.toItems() = map { it.toItem() }
