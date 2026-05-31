package mas.finalproject.routes

import io.ktor.http.HttpStatusCode
import io.ktor.server.html.*
import io.ktor.server.request.receiveParameters
import io.ktor.server.response.respondText
import io.ktor.server.routing.*
import kotlinx.html.*
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import mas.finalproject.domain.run.RunFormState
import mas.finalproject.persistence.entities.CourseRun
import mas.finalproject.persistence.entities.course.Course
import mas.finalproject.persistence.entities.user.Instructor
import mas.finalproject.persistence.tables.courses.runs.RunStatus
import mas.finalproject.service.*
import mas.finalproject.views.*
import org.jetbrains.exposed.v1.jdbc.transactions.transaction

fun Routing.runRoutes() {
    // HTMX partial: enrollments panel
    get("/runs/hx/{runId}/enrollments") {
        val runId = call.parameters["runId"]?.toIntOrNull()
            ?: return@get call.respondText("Bad request", status = HttpStatusCode.BadRequest)
        val enrollments = getEnrollmentsForRun(runId)
        call.respondHtmlFragment {
            aside("col-span-4") {
                this.id = "enrollments-panel"
                enrollmentsList(enrollments)
            }
        }
    }

    // Full page: create run form
    get("/courses/{courseId}/runs/new") {
        val courseId = call.parameters["courseId"]?.toIntOrNull()
            ?: return@get call.respondText("Bad request", status = HttpStatusCode.BadRequest)
        val info        = getCourse(courseId)
        val instructors = getQualifiedInstructors(courseId)
        call.respondHtml { createRunPage(courseId, info.title, instructors, info.isLive) }
    }

    // POST: submit main create-run form (also handles instructor override from A8A)
    fun Routing.handleRunSubmit(path: String) = post(path) {
        val courseId = call.parameters["courseId"]?.toIntOrNull()
            ?: return@post call.respondText("Bad request", status = HttpStatusCode.BadRequest)
        val params = call.receiveParameters()

        val instructorId = params["instructorId"]?.toIntOrNull()
            ?: return@post call.respondText("Missing instructorId", status = HttpStatusCode.BadRequest)
        val startedAt = params["startedAt"]?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
            ?: return@post call.respondText("Invalid startedAt", status = HttpStatusCode.BadRequest)
        val endedAt   = params["endedAt"]?.takeIf { it.isNotBlank() }?.let { LocalDate.parse(it) }
        val startTime = parseTime(params["startTime"] ?: "10:00")
        val endTime   = parseTime(params["endTime"]   ?: "12:00")
        val days      = params.getAll("days")?.map { DayOfWeek.valueOf(it) } ?: emptyList()
        val maxPeople = params["maxPeople"]?.toIntOrNull() ?: 20

        val formState = RunFormState(
            instructorId = instructorId.toString(),
            startedAt    = params["startedAt"] ?: "",
            endedAt      = params["endedAt"]   ?: "",
            startTime    = params["startTime"] ?: "10:00",
            endTime      = params["endTime"]   ?: "12:00",
            days         = params.getAll("days") ?: emptyList(),
            maxPeople    = maxPeople.toString()
        )

        val info        = getCourse(courseId)
        val allInstructors = getQualifiedInstructors(courseId)
        val freeInstructors = freeInstructorsFor(courseId, days, startTime, endTime)
        val chosenFree = freeInstructors.any { it.id == instructorId }

        when {
            days.isEmpty() -> {
                call.respondHtml {
                    noInstructorsPage(courseId, "—", "${params["startTime"]}–${params["endTime"]}", formState)
                }
            }
            !chosenFree && freeInstructors.isEmpty() -> {
                val daysLabel = days.joinToString(", ") { it.name.take(3).lowercase().replaceFirstChar { c -> c.uppercase() } }
                val timesLabel = "${params["startTime"]}–${params["endTime"]}"
                call.respondHtml { noInstructorsPage(courseId, daysLabel, timesLabel, formState) }
            }
            !chosenFree -> {
                val conflicting = allInstructors.find { it.id == instructorId }?.name ?: "Instructor"
                call.respondHtml { instructorConflictPage(courseId, conflicting, freeInstructors, formState) }
            }
            info.isLive -> {
                call.respondHtml { pickRoomPage(courseId, formState, AVAILABLE_ROOMS, null) }
            }
            else -> {
                createRun(courseId, instructorId, startedAt, endedAt, startTime, endTime, days, maxPeople, room = null)
                call.respondHtml { successPage() }
            }
        }
    }

    handleRunSubmit("/courses/{courseId}/runs")
    handleRunSubmit("/courses/{courseId}/runs/instructor")

    // POST: room selection (live course)
    post("/courses/{courseId}/runs/room") {
        val courseId = call.parameters["courseId"]?.toIntOrNull()
            ?: return@post call.respondText("Bad request", status = HttpStatusCode.BadRequest)
        val params = call.receiveParameters()

        val instructorId = params["instructorId"]?.toIntOrNull()
            ?: return@post call.respondText("Missing instructorId", status = HttpStatusCode.BadRequest)
        val startedAt  = LocalDate.parse(params["startedAt"] ?: "")
        val endedAt    = params["endedAt"]?.takeIf { it.isNotBlank() }?.let { LocalDate.parse(it) }
        val startTime  = parseTime(params["startTime"] ?: "10:00")
        val endTime    = parseTime(params["endTime"]   ?: "12:00")
        val days       = params.getAll("days")?.map { DayOfWeek.valueOf(it) } ?: emptyList()
        val maxPeople  = params["maxPeople"]?.toIntOrNull() ?: 20
        val room       = params["room"] ?: ""

        val formState = RunFormState(
            instructorId = instructorId.toString(),
            startedAt    = params["startedAt"] ?: "",
            endedAt      = params["endedAt"]   ?: "",
            startTime    = params["startTime"] ?: "10:00",
            endTime      = params["endTime"]   ?: "12:00",
            days         = params.getAll("days") ?: emptyList(),
            maxPeople    = maxPeople.toString(),
            room         = room
        )

        if (isRoomTaken(room, days, startTime, endTime)) {
            call.respondHtml {
                pickRoomPage(courseId, formState, AVAILABLE_ROOMS, "Room $room is occupied at the selected times.")
            }
        } else {
            createRun(courseId, instructorId, startedAt, endedAt, startTime, endTime, days, maxPeople, room)
            call.respondHtml { successPage() }
        }
    }
}

private fun createRun(
    courseId: Int, instructorId: Int,
    startedAt: LocalDate, endedAt: LocalDate?,
    startTime: LocalTime, endTime: LocalTime,
    days: List<DayOfWeek>, maxPeople: Int,
    room: String?
) = transaction {
    val course     = Course.findById(courseId)!!
    val instructor = Instructor.findById(instructorId)!!
    CourseRun.new {
        this.course     = course
        this.instructor = instructor
        this.startedAt  = startedAt
        this.endedAt    = endedAt
        this.startTime  = startTime
        this.endTime    = endTime
        this.days       = days
        this.maxPeople  = maxPeople
        this.status     = RunStatus.SCHEDULED
        this.room       = room
    }
}

private fun parseTime(s: String): LocalTime {
    val parts = s.split(":")
    return LocalTime(parts[0].toInt(), parts[1].toInt())
}
