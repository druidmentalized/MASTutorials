package mas.finalproject.views

import kotlinx.html.*
import mas.finalproject.domain.instructor.InstructorItem
import mas.finalproject.domain.run.RunFormState

private val ALL_DAYS = listOf(
    "MONDAY" to "Mon", "TUESDAY" to "Tue", "WEDNESDAY" to "Wed",
    "THURSDAY" to "Thu", "FRIDAY" to "Fri", "SATURDAY" to "Sat", "SUNDAY" to "Sun"
)

fun HTML.createRunPage(
    courseId: Int,
    courseTitle: String,
    instructors: List<InstructorItem>,
    isLive: Boolean
) {
    layout("Create Run — $courseTitle") {
        main("max-w-xl mx-auto px-6 py-10") {
            a(href = "/courses", classes = "text-xs text-slate-500 hover:text-slate-700") { +"← Back" }
            h1("text-xl font-semibold text-slate-900 mt-3") { +"Create Run — $courseTitle" }

            form(action = "/courses/$courseId/runs", method = FormMethod.post, classes = "mt-6 space-y-4") {
                instructorSelect(instructors, selectedId = null, highlight = false)
                dateRow()
                timeRow()
                daysCheckboxes(checked = emptyList())
                maxPeopleField()
                formButtons(courseId, submitLabel = if (isLive) "Continue" else "Create")
            }
        }
    }
}

fun HTML.pickRoomPage(
    courseId: Int,
    formState: RunFormState,
    rooms: List<String>,
    conflictMsg: String?
) {
    layout("Pick a room") {
        main("max-w-xl mx-auto px-6 py-10") {
            a(href = "/courses", classes = "text-xs text-slate-500 hover:text-slate-700") { +"← Back" }
            h1("text-xl font-semibold text-slate-900 mt-3") { +"Pick a room" }
            if (conflictMsg != null) errorBanner(conflictMsg)

            form(action = "/courses/$courseId/runs/room", method = FormMethod.post, classes = "mt-6 space-y-4") {
                hiddenState(formState)
                roomSelect(rooms, selected = formState.room.takeIf { it.isNotBlank() }, highlight = conflictMsg != null)
                formButtons(courseId, submitLabel = if (conflictMsg != null) "Retry" else "Create")
            }
        }
    }
}

fun HTML.instructorConflictPage(
    courseId: Int,
    conflictingName: String,
    alternatives: List<InstructorItem>,
    formState: RunFormState
) {
    layout("Instructor not available") {
        main("max-w-xl mx-auto px-6 py-10") {
            a(href = "/courses", classes = "text-xs text-slate-500 hover:text-slate-700") { +"← Back" }
            h1("text-xl font-semibold text-slate-900 mt-3") { +"Instructor not available" }
            errorBanner("$conflictingName already teaches another run at the selected times.")

            form(action = "/courses/$courseId/runs/instructor", method = FormMethod.post, classes = "mt-6 space-y-4") {
                hiddenState(formState)
                instructorSelect(alternatives, selectedId = null, highlight = true)
                formButtons(courseId, submitLabel = "Retry")
            }
        }
    }
}

fun HTML.noInstructorsPage(
    courseId: Int,
    daysLabel: String,
    timesLabel: String,
    formState: RunFormState
) {
    layout("No instructors available") {
        main("max-w-xl mx-auto px-6 py-10") {
            a(href = "/courses", classes = "text-xs text-slate-500 hover:text-slate-700") { +"← Back" }
            h1("text-xl font-semibold text-slate-900 mt-3") { +"No instructors available" }
            errorBanner("No qualified instructor is free on $daysLabel · $timesLabel. Adjust the schedule and try again.")

            form(action = "/courses/$courseId/runs", method = FormMethod.post, classes = "mt-6 space-y-4") {
                // carry forward everything except days/times
                input(type = InputType.hidden) { name = "instructorId"; value = formState.instructorId }
                input(type = InputType.hidden) { name = "startedAt";    value = formState.startedAt }
                input(type = InputType.hidden) { name = "endedAt";      value = formState.endedAt }
                input(type = InputType.hidden) { name = "maxPeople";    value = formState.maxPeople }
                daysCheckboxes(checked = formState.days)
                timeRow(formState.startTime, formState.endTime)
                formButtons(courseId, submitLabel = "Retry")
            }
        }
    }
}

fun HTML.successPage() {
    layout("Run created") {
        main("max-w-md mx-auto px-6 py-16 text-center") {
            div("w-10 h-10 mx-auto rounded-full bg-emerald-200 flex items-center justify-center") {
                span("text-emerald-700 text-xl leading-none") { +"✓" }
            }
            h1("text-xl font-semibold text-slate-900 mt-4") { +"Run created" }
            p("text-sm text-slate-500 mt-1") { +"Status: SCHEDULED" }
            div("flex justify-center gap-2 mt-8") {
                a(href = "/courses",
                  classes = "bg-violet-500 hover:bg-violet-600 text-white text-sm px-4 py-2 rounded") {
                    +"Back to dashboard"
                }
            }
        }
    }
}

// ---- shared sub-components ----

private fun FlowContent.instructorSelect(
    instructors: List<InstructorItem>,
    selectedId: Int?,
    highlight: Boolean
) {
    div {
        label("block text-sm text-slate-700 mb-1") { +"Instructor" }
        val border = if (highlight) "border-2 border-rose-400 bg-rose-50" else "border border-slate-300"
        select(classes = "w-full $border rounded px-3 py-2 text-sm bg-white") {
            name = "instructorId"
            instructors.forEach { i ->
                option {
                    value = i.id.toString()
                    if (i.id == selectedId) selected = true
                    +i.name
                }
            }
        }
    }
}

private fun FlowContent.roomSelect(
    rooms: List<String>,
    selected: String?,
    highlight: Boolean
) {
    div {
        label("block text-sm text-slate-700 mb-1") { +"Room" }
        val border = if (highlight) "border-2 border-rose-400 bg-rose-50" else "border border-slate-300"
        select(classes = "w-full $border rounded px-3 py-2 text-sm bg-white") {
            name = "room"
            rooms.forEach { r ->
                option {
                    value = r
                    if (r == selected) this.selected = true
                    +r
                }
            }
        }
    }
}

private fun FlowContent.dateRow(startVal: String = "2026-09-01", endVal: String = "") {
    div("grid grid-cols-2 gap-3") {
        div {
            label("block text-sm text-slate-700 mb-1") { +"Start date" }
            input(type = InputType.date) {
                name = "startedAt"; value = startVal
                classes = setOf("w-full", "border", "border-slate-300", "rounded", "px-3", "py-2", "text-sm")
            }
        }
        div {
            label("block text-sm text-slate-700 mb-1") { +"End date" }
            input(type = InputType.date) {
                name = "endedAt"; value = endVal
                classes = setOf("w-full", "border", "border-slate-300", "rounded", "px-3", "py-2", "text-sm")
            }
        }
    }
}

private fun FlowContent.timeRow(startVal: String = "10:00", endVal: String = "12:00") {
    div("grid grid-cols-2 gap-3") {
        div {
            label("block text-sm text-slate-700 mb-1") { +"Start time" }
            input(type = InputType.time) {
                name = "startTime"; value = startVal
                classes = setOf("w-full", "border", "border-slate-300", "rounded", "px-3", "py-2", "text-sm")
            }
        }
        div {
            label("block text-sm text-slate-700 mb-1") { +"End time" }
            input(type = InputType.time) {
                name = "endTime"; value = endVal
                classes = setOf("w-full", "border", "border-slate-300", "rounded", "px-3", "py-2", "text-sm")
            }
        }
    }
}

private fun FlowContent.daysCheckboxes(checked: List<String>) {
    div {
        label("block text-sm text-slate-700 mb-1") { +"Days" }
        div("flex gap-2 flex-wrap") {
            ALL_DAYS.forEach { (value, label) ->
                label("flex items-center gap-1.5 text-sm") {
                    input(type = InputType.checkBox) {
                        name = "days"; this.value = value
                        if (checked.contains(value)) this.checked = true
                    }
                    +" $label"
                }
            }
        }
    }
}

private fun FlowContent.maxPeopleField(default: String = "20") {
    div {
        label("block text-sm text-slate-700 mb-1") { +"Max people" }
        input(type = InputType.number) {
            name = "maxPeople"; value = default; min = "1"
            classes = setOf("w-24", "border", "border-slate-300", "rounded", "px-3", "py-2", "text-sm")
        }
    }
}

private fun FlowContent.formButtons(courseId: Int, submitLabel: String) {
    div("flex gap-2 pt-2") {
        button(type = ButtonType.submit,
               classes = "bg-violet-500 hover:bg-violet-600 text-white text-sm px-4 py-2 rounded") {
            +submitLabel
        }
        a(href = "/courses",
          classes = "border border-slate-300 hover:bg-slate-50 text-slate-700 text-sm px-4 py-2 rounded") {
            +"Cancel"
        }
    }
}

private fun FlowContent.errorBanner(msg: String) {
    div("mt-4 bg-rose-50 border border-rose-200 rounded px-4 py-3 text-sm text-rose-800") { +msg }
}

private fun FlowContent.hiddenState(state: RunFormState) {
    input(type = InputType.hidden) { name = "instructorId"; value = state.instructorId }
    input(type = InputType.hidden) { name = "startedAt";    value = state.startedAt }
    input(type = InputType.hidden) { name = "endedAt";      value = state.endedAt }
    input(type = InputType.hidden) { name = "startTime";    value = state.startTime }
    input(type = InputType.hidden) { name = "endTime";      value = state.endTime }
    input(type = InputType.hidden) { name = "maxPeople";    value = state.maxPeople }
    state.days.forEach { day ->
        input(type = InputType.hidden) { name = "days"; value = day }
    }
}

val AVAILABLE_ROOMS = listOf("A-204", "B-101", "C-310")
