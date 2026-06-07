package mas.finalproject.service

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import mas.finalproject.persistence.entities.course.Course
import mas.finalproject.persistence.entities.course.LiveCourse
import mas.finalproject.persistence.entities.course.OnlineCourse
import mas.finalproject.persistence.entities.user.Instructor
import mas.finalproject.persistence.entities.user.Student
import mas.finalproject.persistence.entities.user.User
import mas.finalproject.persistence.tables.Enrollments
import mas.finalproject.persistence.tables.Qualifications
import mas.finalproject.persistence.tables.courses.CourseAvailability
import mas.finalproject.persistence.tables.courses.runs.CoursesRuns
import mas.finalproject.persistence.tables.courses.runs.RunStatus
import org.jetbrains.exposed.v1.core.dao.id.EntityID
import org.jetbrains.exposed.v1.jdbc.insert
import org.jetbrains.exposed.v1.jdbc.insertAndGetId
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import java.math.BigDecimal

private const val MON_WED = "MONDAY,WEDNESDAY"
private const val MON_WED_FRI = "MONDAY,WEDNESDAY,FRIDAY"
private const val TUE_THU = "TUESDAY,THURSDAY"

fun seedIfEmpty() = transaction {
    if (Course.count() > 0L) return@transaction

    fun user(name: String, email: String) = User.new {
        this.name = name; this.email = email
        this.registeredAt = LocalDate(2024, 1, 1); this.isAdmin = false
    }

    val uJane = user("Jane Doe", "jane@edunexus.io")
    val uMarc = user("Marc Petersen", "marc@edunexus.io")
    val uLina = user("Lina Kowalski", "lina@edunexus.io")
    val uRafael = user("Rafael Alvarez", "rafael@edunexus.io")

    fun instructor(u: User) = Instructor.new { this.user = u; this.rating = BigDecimal("4.50") }
    val iJane = instructor(uJane)
    val iMarc = instructor(uMarc)
    val iLina = instructor(uLina)
    val iRafael = instructor(uRafael)

    fun student(name: String, email: String) = Student.new {
        this.user = user(name, email); this.isVip = false
    }

    val sAnna = student("Anna Schmidt", "anna@mail.io")
    val sTom = student("Tom Becker", "tom@mail.io")
    val sMia = student("Mia Larsen", "mia@mail.io")
    val sPaul = student("Paul Novak", "paul@mail.io")
    val sSara = student("Sara Tomic", "sara@mail.io")

    // ---- courses ----

    val webDev = LiveCourse.new {
        title = "Web Development Basics"; availability = CourseAvailability.PAID
        pricing = BigDecimal("499.00"); address = "Main Campus B2"
        createdAt = LocalDate(2024, 3, 1)
    }

    LiveCourse.new {
        title = "Web Development Basics"; availability = CourseAvailability.PAID
        pricing = BigDecimal("499.00"); address = "Main Campus B2"
        createdAt = LocalDate(2024, 3, 1)
    }

    LiveCourse.new {
        title = "Web Development Basics"; availability = CourseAvailability.PAID
        pricing = BigDecimal("499.00"); address = "Main Campus B2"
        createdAt = LocalDate(2024, 3, 1)
    }

    LiveCourse.new {
        title = "Web Development Basics"; availability = CourseAvailability.PAID
        pricing = BigDecimal("499.00"); address = "Main Campus B2"
        createdAt = LocalDate(2024, 3, 1)
    }

   LiveCourse.new {
        title = "Web Development Basics"; availability = CourseAvailability.PAID
        pricing = BigDecimal("499.00"); address = "Main Campus B2"
        createdAt = LocalDate(2024, 3, 1)
    }


    LiveCourse.new {
        title = "Web Development Basics"; availability = CourseAvailability.PAID
        pricing = BigDecimal("499.00"); address = "Main Campus B2"
        createdAt = LocalDate(2024, 3, 1)
    }

    LiveCourse.new {
        title = "Web Development Basics"; availability = CourseAvailability.PAID
        pricing = BigDecimal("499.00"); address = "Main Campus B2"
        createdAt = LocalDate(2024, 3, 1)
    }

    LiveCourse.new {
        title = "Web Development Basics"; availability = CourseAvailability.PAID
        pricing = BigDecimal("499.00"); address = "Main Campus B2"
        createdAt = LocalDate(2024, 3, 1)
    }

    LiveCourse.new {
        title = "Web Development Basics"; availability = CourseAvailability.PAID
        pricing = BigDecimal("499.00"); address = "Main Campus B2"
        createdAt = LocalDate(2024, 3, 1)
    }

    LiveCourse.new {
        title = "Web Development Basics"; availability = CourseAvailability.PAID
        pricing = BigDecimal("499.00"); address = "Main Campus B2"
        createdAt = LocalDate(2024, 3, 1)
    }

    LiveCourse.new {
        title = "Web Development Basics"; availability = CourseAvailability.PAID
        pricing = BigDecimal("499.00"); address = "Main Campus B2"
        createdAt = LocalDate(2024, 3, 1)
    }

    LiveCourse.new {
        title = "Web Development Basics"; availability = CourseAvailability.PAID
        pricing = BigDecimal("499.00"); address = "Main Campus B2"
        createdAt = LocalDate(2024, 3, 1)
    }


    LiveCourse.new {
        title = "Web Development Basics"; availability = CourseAvailability.PAID
        pricing = BigDecimal("499.00"); address = "Main Campus B2"
        createdAt = LocalDate(2024, 3, 1)
    }

    LiveCourse.new {
        title = "Web Development Basics"; availability = CourseAvailability.PAID
        pricing = BigDecimal("499.00"); address = "Main Campus B2"
        createdAt = LocalDate(2024, 3, 1)
    }

    LiveCourse.new {
        title = "Web Development Basics"; availability = CourseAvailability.PAID
        pricing = BigDecimal("499.00"); address = "Main Campus B2"
        createdAt = LocalDate(2024, 3, 1)
    }

    LiveCourse.new {
        title = "Web Development Basics"; availability = CourseAvailability.PAID
        pricing = BigDecimal("499.00"); address = "Main Campus B2"
        createdAt = LocalDate(2024, 3, 1)
    }

    LiveCourse.new {
        title = "Web Development Basics"; availability = CourseAvailability.PAID
        pricing = BigDecimal("499.00"); address = "Main Campus B2"
        createdAt = LocalDate(2024, 3, 1)
    }

    LiveCourse.new {
        title = "Web Development Basics"; availability = CourseAvailability.PAID
        pricing = BigDecimal("499.00"); address = "Main Campus B2"
        createdAt = LocalDate(2024, 3, 1)
    }

    LiveCourse.new {
        title = "Web Development Basics"; availability = CourseAvailability.PAID
        pricing = BigDecimal("499.00"); address = "Main Campus B2"
        createdAt = LocalDate(2024, 3, 1)
    }


    LiveCourse.new {
        title = "Web Development Basics"; availability = CourseAvailability.PAID
        pricing = BigDecimal("499.00"); address = "Main Campus B2"
        createdAt = LocalDate(2024, 3, 1)
    }

    LiveCourse.new {
        title = "Web Development Basics"; availability = CourseAvailability.PAID
        pricing = BigDecimal("499.00"); address = "Main Campus B2"
        createdAt = LocalDate(2024, 3, 1)
    }

    LiveCourse.new {
        title = "Web Development Basics"; availability = CourseAvailability.PAID
        pricing = BigDecimal("499.00"); address = "Main Campus B2"
        createdAt = LocalDate(2024, 3, 1)
    }


    LiveCourse.new {
        title = "Web Development Basics"; availability = CourseAvailability.PAID
        pricing = BigDecimal("499.00"); address = "Main Campus B2"
        createdAt = LocalDate(2024, 3, 1)
    }

    LiveCourse.new {
        title = "Web Development Basics"; availability = CourseAvailability.PAID
        pricing = BigDecimal("499.00"); address = "Main Campus B2"
        createdAt = LocalDate(2024, 3, 1)
    }

    LiveCourse.new {
        title = "Web Development Basics"; availability = CourseAvailability.PAID
        pricing = BigDecimal("499.00"); address = "Main Campus B2"
        createdAt = LocalDate(2024, 3, 1)
    }

    LiveCourse.new {
        title = "Web Development Basics"; availability = CourseAvailability.PAID
        pricing = BigDecimal("499.00"); address = "Main Campus B2"
        createdAt = LocalDate(2024, 3, 1)
    }


    LiveCourse.new {
        title = "Web Development Basics"; availability = CourseAvailability.PAID
        pricing = BigDecimal("499.00"); address = "Main Campus B2"
        createdAt = LocalDate(2024, 3, 1)
    }

    LiveCourse.new {
        title = "Web Development Basics"; availability = CourseAvailability.PAID
        pricing = BigDecimal("499.00"); address = "Main Campus B2"
        createdAt = LocalDate(2024, 3, 1)
    }

    LiveCourse.new {
        title = "Web Development Basics"; availability = CourseAvailability.PAID
        pricing = BigDecimal("499.00"); address = "Main Campus B2"
        createdAt = LocalDate(2024, 3, 1)
    }
    val introDB = OnlineCourse.new {
        title = "Intro to Databases"; availability = CourseAvailability.PAID
        pricing = BigDecimal("399.00"); platformUrl = "https://edunexus.io/intro-db"
        createdAt = LocalDate(2024, 3, 1)
    }
    val algos = OnlineCourse.new {
        title = "Algorithms & Data Structures"; availability = CourseAvailability.FREE
        sponsoredBy = "TechCorp"; platformUrl = "https://edunexus.io/algos"
        createdAt = LocalDate(2024, 3, 1)
    }
    val uxResearch = LiveCourse.new {
        title = "UX Research Methods"; availability = CourseAvailability.PAID
        pricing = BigDecimal("349.00"); address = "Design Studio C"
        createdAt = LocalDate(2024, 3, 1)
    }

    // ---- qualifications ----

    fun qualify(courseId: EntityID<Int>, instructorId: EntityID<Int>) = Qualifications.insert {
        it[Qualifications.courseId] = courseId
        it[Qualifications.instructorId] = instructorId
    }

    for (i in listOf(iJane, iMarc, iLina, iRafael)) qualify(webDev.id, i.id)
    for (i in listOf(iLina, iRafael, iMarc)) qualify(introDB.id, i.id)
    for (i in listOf(iJane, iMarc)) qualify(algos.id, i.id)
    for (i in listOf(iJane, iLina)) qualify(uxResearch.id, i.id)

    // ---- runs (direct insert bypasses entity validation on historical/test data) ----

    fun run(
        courseId: EntityID<Int>, instructorId: EntityID<Int>,
        start: LocalDate, end: LocalDate?,
        startT: LocalTime, endT: LocalTime,
        days: String, status: RunStatus, room: String?
    ) = CoursesRuns.insertAndGetId {
        it[CoursesRuns.courseId] = courseId
        it[CoursesRuns.instructorId] = instructorId
        it[CoursesRuns.startedAt] = start
        it[CoursesRuns.endedAt] = end
        it[CoursesRuns.startTime] = startT
        it[CoursesRuns.endTime] = endT
        it[CoursesRuns.daysRaw] = days
        it[CoursesRuns.status] = status
        it[CoursesRuns.room] = room
        it[CoursesRuns.maxPeople] = 20
    }

    val webDevJane = run(
        webDev.id, iJane.id,
        LocalDate(2026, 7, 15), LocalDate(2026, 9, 9),
        LocalTime(10, 0), LocalTime(12, 0),
        MON_WED_FRI, RunStatus.ONGOING, "A-204"
    )
    run(
        webDev.id, iMarc.id,
        LocalDate(2026, 9, 1), LocalDate(2026, 10, 27),
        LocalTime(14, 0), LocalTime(16, 0),
        TUE_THU, RunStatus.SCHEDULED, "B-101"
    )
    val webDevLina = run(
        webDev.id, iLina.id,
        LocalDate(2026, 3, 6), LocalDate(2026, 4, 28),
        LocalTime(18, 0), LocalTime(20, 0),
        MON_WED, RunStatus.COMPLETED, "A-204"
    )
    run(
        webDev.id, iRafael.id,
        LocalDate(2026, 1, 10), LocalDate(2026, 3, 6),
        LocalTime(9, 0), LocalTime(11, 0),
        TUE_THU, RunStatus.CANCELLED, "C-310"
    )

    val introDBLina = run(
        introDB.id, iLina.id,
        LocalDate(2026, 7, 7), LocalDate(2026, 9, 28),
        LocalTime(9, 0), LocalTime(11, 0),
        MON_WED, RunStatus.ONGOING, null
    )
    // Marc on MON/WED/FRI 10-12 → both algos instructors busy at that slot (enables NoFreeInstructors)
    run(
        introDB.id, iMarc.id,
        LocalDate(2026, 9, 1), LocalDate(2026, 11, 30),
        LocalTime(10, 0), LocalTime(12, 0),
        MON_WED_FRI, RunStatus.SCHEDULED, null
    )

    val algosJane = run(
        algos.id, iJane.id,
        LocalDate(2026, 8, 4), LocalDate(2026, 10, 27),
        LocalTime(16, 0), LocalTime(18, 0),
        TUE_THU, RunStatus.ONGOING, null
    )

    val uxResearchJane = run(
        uxResearch.id, iJane.id,
        LocalDate(2026, 3, 2), LocalDate(2026, 4, 29),
        LocalTime(13, 0), LocalTime(15, 0),
        MON_WED, RunStatus.COMPLETED, "Design Studio C"
    )
    run(
        uxResearch.id, iLina.id,
        LocalDate(2026, 9, 1), LocalDate(2026, 11, 18),
        LocalTime(10, 0), LocalTime(12, 0),
        TUE_THU, RunStatus.SCHEDULED, "Main Campus B2"
    )

    // ---- enrollments ----

    fun enroll(studentId: EntityID<Int>, runId: EntityID<Int>, grades: String, examGrades: String) =
        Enrollments.insert {
            it[Enrollments.studentId] = studentId
            it[Enrollments.courseRunId] = runId
            it[Enrollments.gradesRaw] = grades
            it[Enrollments.examGradesRaw] = examGrades
        }

    // webDev ONGOING
    enroll(sAnna.id, webDevJane, "4,5,4", "4")
    enroll(sTom.id, webDevJane, "2,3,2", "2")
    enroll(sMia.id, webDevJane, "3,4,3", "3")

    // webDev COMPLETED
    enroll(sAnna.id, webDevLina, "4,5,4", "4")
    enroll(sTom.id, webDevLina, "3,4", "3")
    enroll(sMia.id, webDevLina, "5,5", "5")
    enroll(sPaul.id, webDevLina, "2,2", "2")
    enroll(sSara.id, webDevLina, "4,4", "4")

    // introDB ONGOING
    enroll(sPaul.id, introDBLina, "3,3", "3")
    enroll(sSara.id, introDBLina, "4,5", "4")
    enroll(sTom.id, introDBLina, "2,2", "2")

    // algos ONGOING
    enroll(sAnna.id, algosJane, "5,5", "5")
    enroll(sPaul.id, algosJane, "2,3", "2")

    // uxResearch COMPLETED
    enroll(sSara.id, uxResearchJane, "4,4", "4")
    enroll(sTom.id, uxResearchJane, "3,3", "3")
    enroll(sMia.id, uxResearchJane, "2,2", "2")
}
