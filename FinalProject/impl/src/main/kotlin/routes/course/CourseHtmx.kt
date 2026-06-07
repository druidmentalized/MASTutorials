package mas.finalproject.routes.course

import io.ktor.server.html.*
import io.ktor.server.request.*
import io.ktor.server.routing.*
import kotlinx.html.aside
import kotlinx.html.id
import kotlinx.html.section
import mas.finalproject.models.run.RunConstraintCheck
import mas.finalproject.service.*
import mas.finalproject.util.abbr
import mas.finalproject.util.parseRunInput
import mas.finalproject.util.requireInt
import mas.finalproject.views.*

fun Route.courseHtmx() {
    route("/hx") {
        get("/{courseId}/runs") {
            val courseId = call.parameters.requireInt("courseId")
            val courses = listCourses()
            val selected = courses.first { it.id == courseId }

            call.respondHtmlFragment {
                section(RUNS_PANEL_CSS) {
                    id = HtmxIds.RUNS_PANEL
                    runsList(selected.title, courseId, selected.runs)
                }
                section(COURSES_PANEL_CSS) {
                    id = HtmxIds.COURSES_PANEL
                    attributes["hx-swap-oob"] = "outerHTML"
                    coursesList(courses, courseId)
                }
                aside(ENROLLMENTS_PANEL_CSS) {
                    id = HtmxIds.ENROLLMENTS_PANEL
                    attributes["hx-swap-oob"] = "outerHTML"
                    enrollmentsList(emptyList())
                }
            }
        }

        get("/{courseId}/runs/new") {
            val courseId = call.parameters.requireInt("courseId")
            val runFormContext = getRunFormContext(courseId)
            call.respondHtmlFragment {
                createRunForm(runFormContext)
            }
        }

        route("/{courseId}/runs") {
            post {
                val courseId = call.parameters.requireInt("courseId")
                val input = call.receiveParameters().parseRunInput()
                val runFormContext = getRunFormContext(courseId)

                when (val check = checkRunConstraints(courseId, input, runFormContext.isLive)) {
                    is RunConstraintCheck.DatesConflict ->
                        call.respondHtmlFragment {
                            createRunForm(runFormContext, "End date precedes start date.", input.formState)
                        }

                    is RunConstraintCheck.NoDaysSelected ->
                        call.respondHtmlFragment {
                            createRunForm(runFormContext, "Select at least one day.", input.formState)
                        }

                    is RunConstraintCheck.NoFreeInstructors -> {
                        val daysLabel = check.days.joinToString(", ") { it.abbr() }
                        val timesLabel = "${input.formState.startTime}–${input.formState.endTime}"

                        call.respondHtmlFragment {
                            noInstructorsContent(courseId, daysLabel, timesLabel, input.formState)
                        }
                    }

                    is RunConstraintCheck.InstructorConflict -> call.respondHtmlFragment {
                        instructorConflictContent(
                            courseId,
                            check.freeAlternatives,
                            input.formState
                        )
                    }

                    is RunConstraintCheck.NeedsRoomSelection -> call.respondHtmlFragment {
                        pickRoomContent(courseId, input.formState, null)
                    }

                    is RunConstraintCheck.Ready -> {
                        createRun(courseId, input)
                        call.respondHtmlFragment { runSuccessContent(courseId) }
                    }
                }
            }

            post("/room") {
                val courseId = call.parameters.requireInt("courseId")
                val input = call.receiveParameters().parseRunInput()
                val room = requireNotNull(input.room) { "Room name must not be null" }

                if (isRoomTaken(room, input.days, input.startTime, input.endTime, input.startedAt, input.endedAt)) {
                    call.respondHtmlFragment {
                        pickRoomContent(
                            courseId,
                            input.formState,
                            "Room $room is occupied at the selected times."
                        )
                    }
                } else {
                    createRun(courseId, input)
                    call.respondHtmlFragment { runSuccessContent(courseId) }
                }
            }
        }
    }
}
