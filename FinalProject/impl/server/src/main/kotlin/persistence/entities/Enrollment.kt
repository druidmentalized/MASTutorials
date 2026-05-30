package mas.finalproject.persistence.entities

import kotlinx.datetime.TimeZone.Companion.currentSystemDefault
import kotlinx.datetime.todayIn
import mas.finalproject.persistence.entities.user.Student
import mas.finalproject.persistence.tables.Enrollments
import org.jetbrains.exposed.v1.core.dao.id.EntityID
import org.jetbrains.exposed.v1.dao.IntEntity
import org.jetbrains.exposed.v1.dao.IntEntityClass
import kotlin.math.roundToInt
import kotlin.time.Clock

class Enrollment(id: EntityID<Int>) : IntEntity(id) {
    companion object : IntEntityClass<Enrollment>(Enrollments) {
        const val PASSING_GRADE = 3

        override fun new(init: Enrollment.() -> Unit) = super.new(init).also { it.validate() }
        override fun new(id: Int?, init: Enrollment.() -> Unit) = super.new(id, init).also { it.validate() }
    }

    private var gradesRaw by Enrollments.gradesRaw
    var grades: List<Int>
        get() = if (gradesRaw.isEmpty()) emptyList() else gradesRaw.split(",").map { it.toInt() }
        set(value) {
            value.forEach { validateGrade(it) }
            gradesRaw = value.joinToString(",")
        }

    private var examGradesRaw by Enrollments.examGradesRaw
    var examGrades: List<Int>
        get() = if (examGradesRaw.isEmpty()) emptyList() else examGradesRaw.split(",").map { it.toInt() }
        set(value) {
            value.forEach { validateGrade(it) }
            examGradesRaw = value.joinToString(",")
        }

    val finalGrade: Double
        get() {
            val regularsAvg = grades.average().roundToInt()
            return (examGrades + regularsAvg).average()
        }

    val passed: Boolean get() = finalGrade >= PASSING_GRADE

    var courseRun by CourseRun referencedOn Enrollments.courseRunId
    var student by Student referencedOn Enrollments.studentId

    fun addGrade(grade: Int) {
        grades = grades + grade
    }

    fun addExamGrade(grade: Int) {
        examGrades = examGrades + grade
    }

    private fun validateGrade(grade: Int) =
        require(grade in 1..5) { "The grade must be between 1 and 5 (received: $grade)" }

    private fun validate() {
        val today = Clock.System.todayIn(currentSystemDefault())
        require(courseRun.enrollments.count() < courseRun.maxPeople) { "Current course run is overcrowded, no more people can enroll" }
        require(today <= courseRun.startedAt) { "Enrollment can be created only before the course run started" }
        require(student.enrollments.none { it.courseRun == courseRun }) { "Student is already enrolled in this course run" }
    }
}