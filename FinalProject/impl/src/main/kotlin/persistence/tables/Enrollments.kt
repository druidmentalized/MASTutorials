package mas.finalproject.persistence.tables

import mas.finalproject.persistence.tables.courses.runs.CoursesRuns
import mas.finalproject.persistence.tables.users.Students
import org.jetbrains.exposed.v1.core.dao.id.IntIdTable

object Enrollments : IntIdTable("enrollments") {
    val gradesRaw = varchar("grades_raw", 255).default("")
    val examGradesRaw = varchar("exam_grades_raw", 255).default("")
    val courseRunId = reference("course_run_id", CoursesRuns)
    val studentId = reference("student_id", Students)

    init {
        uniqueIndex(courseRunId, studentId)
    }
}