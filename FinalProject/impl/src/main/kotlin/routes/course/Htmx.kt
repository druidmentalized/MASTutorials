package mas.finalproject.routes.course

import io.ktor.server.html.respondHtmlFragment
import io.ktor.server.request.receiveParameters
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.route
import kotlinx.html.id
import kotlinx.html.section
import mas.finalproject.domain.run.RunConstraintCheck
import mas.finalproject.service.checkRunConstraints
import mas.finalproject.service.createRun
import mas.finalproject.service.getCourse
import mas.finalproject.service.getQualifiedInstructors
import mas.finalproject.service.getRunsForCourse
import mas.finalproject.service.isRoomTaken
import mas.finalproject.service.listCourses
import mas.finalproject.util.abbr
import mas.finalproject.util.parseRunInput
import mas.finalproject.util.requireInt
import mas.finalproject.views.coursesList
import mas.finalproject.views.createRunForm
import mas.finalproject.views.instructorConflictContent
import mas.finalproject.views.noInstructorsContent
import mas.finalproject.views.pickRoomContent
import mas.finalproject.views.runsList
import mas.finalproject.views.runSuccessContent

fun Route.htmx() {
    route("/hx") {
        get("/{courseId}/runs") {
            val courseId = call.parameters.requireInt("courseId")
            val courses = listCourses()
            val info = getCourse(courseId)
            val runs = getRunsForCourse(courseId)

            call.respondHtmlFragment {
                section(RUNS_PANEL_CSS) {
                    this.id = RUNS_PANEL_ID
                    runsList(info.title, courseId, runs)
                }
                coursesList(courses, courseId, oob = true)
            }
        }

        get("/{courseId}/runs/new") {
            val courseId = call.parameters.requireInt("courseId")
            val info = getCourse(courseId)
            val instructors = getQualifiedInstructors(courseId)
            call.respondHtmlFragment {
                createRunForm(courseId, info.title, instructors, info.isLive)
            }
        }

        route("/{courseId}/runs") {
            post {
                val courseId = call.parameters.requireInt("courseId")
                val input = call.receiveParameters().parseRunInput()
                val info = getCourse(courseId)

                when (val check = checkRunConstraints(courseId, input.instructorId, input.days, input.startTime, input.endTime, info.isLive)) {
                    is RunConstraintCheck.NoDaysSelected ->
                        call.respondHtmlFragment {
                            createRunForm(courseId, info.title, getQualifiedInstructors(courseId), info.isLive, "Select at least one day.")
                        }
                    is RunConstraintCheck.NoFreeInstructors -> {
                        val daysLabel = check.days.joinToString(", ") { it.abbr() }
                        call.respondHtmlFragment {
                            noInstructorsContent(courseId, daysLabel, "${input.formState.startTime}–${input.formState.endTime}", input.formState)
                        }
                    }
                    is RunConstraintCheck.InstructorConflict ->
                        call.respondHtmlFragment {
                            instructorConflictContent(courseId, check.conflictingName, check.freeAlternatives, input.formState)
                        }
                    is RunConstraintCheck.NeedsRoomSelection ->
                        call.respondHtmlFragment {
                            pickRoomContent(courseId, input.formState, null)
                        }
                    is RunConstraintCheck.Ready -> {
                        createRun(courseId, input.instructorId, input.startedAt, input.endedAt, input.startTime, input.endTime, input.days, input.maxPeople, room = null)
                        call.respondHtmlFragment { runSuccessContent(courseId) }
                    }
                }
            }

            post("/room") {
                val courseId = call.parameters.requireInt("courseId")
                val input = call.receiveParameters().parseRunInput()

                if (isRoomTaken(input.room, input.days, input.startTime, input.endTime)) {
                    call.respondHtmlFragment {
                        pickRoomContent(courseId, input.formState, "Room ${input.room} is occupied at the selected times.")
                    }
                } else {
                    createRun(courseId, input.instructorId, input.startedAt, input.endedAt, input.startTime, input.endTime, input.days, input.maxPeople, input.room)
                    call.respondHtmlFragment { runSuccessContent(courseId) }
                }
            }
        }
    }
}
