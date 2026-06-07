package mas.finalproject.models.run

import mas.finalproject.models.instructor.InstructorItem
import mas.finalproject.models.instructor.toItems
import mas.finalproject.persistence.entities.course.Course
import mas.finalproject.persistence.entities.course.LiveCourse

data class RunFormContext(
    val courseId: Int,
    val courseTitle: String,
    val isLive: Boolean,
    val qualifiedInstructors: List<InstructorItem>
)

fun Course.toRunFormContext(): RunFormContext = RunFormContext(
    courseId = id.value,
    courseTitle = title,
    isLive = this is LiveCourse,
    qualifiedInstructors = qualifiedInstructors.toItems()
)