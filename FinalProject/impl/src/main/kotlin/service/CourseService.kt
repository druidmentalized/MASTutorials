package mas.finalproject.service

import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalTime
import mas.finalproject.models.course.CourseItem
import mas.finalproject.models.course.toItem
import mas.finalproject.models.course.toItems
import mas.finalproject.models.instructor.InstructorItem
import mas.finalproject.models.instructor.toItems
import mas.finalproject.models.run.RunFormContext
import mas.finalproject.models.run.toRunFormContext
import mas.finalproject.persistence.entities.CourseRun
import mas.finalproject.persistence.entities.course.Course
import org.jetbrains.exposed.v1.dao.with
import org.jetbrains.exposed.v1.jdbc.transactions.transaction

fun listCourses(): List<CourseItem> = transaction {
    Course.all().with(Course::courseRuns).toItems()
}

fun getCourse(id: Int): CourseItem = transaction {
    Course.findById(id)?.toItem() ?: error("Course $id not found")
}

fun getRunFormContext(courseId: Int): RunFormContext = transaction {
    Course.findById(courseId)?.toRunFormContext() ?: error("Course $courseId not found")
}

fun getQualifiedInstructors(courseId: Int): List<InstructorItem> = transaction {
    Course.findById(courseId)?.qualifiedInstructors?.toItems() ?: emptyList()
}

fun freeInstructorsFor(courseId: Int, days: List<DayOfWeek>, startTime: LocalTime, endTime: LocalTime): List<InstructorItem> = transaction {
    Course.findById(courseId)
        ?.qualifiedInstructors
        ?.filter { it.freeFor(days, startTime, endTime) }
        ?.toItems()
        ?: emptyList()
}

fun isRoomTaken(room: String, days: List<DayOfWeek>, startTime: LocalTime, endTime: LocalTime): Boolean = transaction {
    CourseRun.roomTaken(room, days, startTime, endTime)
}

