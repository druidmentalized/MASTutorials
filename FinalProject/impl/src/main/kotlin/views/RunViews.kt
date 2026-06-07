@file:OptIn(ExperimentalKtorApi::class)

package mas.finalproject.views

import io.ktor.htmx.*
import io.ktor.htmx.html.*
import io.ktor.utils.io.*
import kotlinx.datetime.DayOfWeek
import kotlinx.html.*
import mas.finalproject.models.instructor.InstructorItem
import mas.finalproject.models.run.RunFormContext
import mas.finalproject.models.run.RunFormState
import mas.finalproject.routes.course.COURSES_PANEL_CSS
import mas.finalproject.routes.course.ENROLLMENTS_PANEL_CSS
import mas.finalproject.util.abbr

private const val LABEL_CSS = "block text-sm text-slate-700 mb-1"
private const val INPUT_CSS = "w-full border border-slate-300 rounded px-3 py-2 text-sm"

private const val HX_SWAP_OOB = "hx-swap-oob"


fun FlowContent.runSuccessContent(courseId: Int) {
    hideSidePanels()
    section("col-span-12 px-4 sm:px-6 py-12 sm:py-16 text-center lg:overflow-y-auto") {
        this.id = HtmxIds.RUNS_PANEL
        div("w-10 h-10 mx-auto rounded-full bg-emerald-200 flex items-center justify-center") {
            span("text-emerald-700 text-xl leading-none") { +"✓" }
        }
        h1("text-xl font-semibold text-slate-900 mt-4") { +"Run created" }
        p("text-sm text-slate-500 mt-1") { +"Status: SCHEDULED" }
        div("flex justify-center mt-8") {
            button(classes = "bg-violet-500 hover:bg-violet-600 text-white text-sm px-4 py-2 rounded") {
                attributes.hx {
                    get = "/courses/hx/$courseId/runs"
                    target = HtmxIds.RUNS_PANEL.asHxTarget()
                    swap = HxSwap.outerHtml
                }
                +"Back to runs"
            }
        }
    }
}

fun FlowContent.createRunForm(
    runFormContext: RunFormContext,
    errorMsg: String? = null,
    formState: RunFormState? = null
) {
    runFormSection(
        runFormContext.courseId,
        "Create Run — ${runFormContext.courseTitle}",
        "/courses/hx/${runFormContext.courseId}/runs",
        errorMsg
    ) {
        instructorSelect(
            runFormContext.qualifiedInstructors,
            selectedId = formState?.instructorId?.toIntOrNull(),
            highlight = false
        )

        if (formState != null) {
            dateRow(formState.startedAt, formState.endedAt)
            timeRow(formState.startTime, formState.endTime)
            daysCheckboxes(formState.days)
            maxPeopleField(formState.maxPeople)
        } else {
            dateRow()
            timeRow()
            daysCheckboxes(emptyList())
            maxPeopleField()
        }

        formButtons(runFormContext.courseId, if (runFormContext.isLive) "Continue" else "Create")
    }
}

fun FlowContent.pickRoomContent(courseId: Int, formState: RunFormState, conflictMsg: String?) {
    runFormSection(courseId, "Pick a room", "/courses/hx/$courseId/runs/room", conflictMsg) {
        input(type = InputType.hidden) { name = "instructorId"; value = formState.instructorId }
        hiddenState(formState)
        roomInput(selected = formState.room.takeIf { it.isNotBlank() }, highlight = conflictMsg != null)
        formButtons(courseId, if (conflictMsg != null) "Retry" else "Create")
    }
}

fun FlowContent.instructorConflictContent(
    courseId: Int,
    alternatives: List<InstructorItem>,
    formState: RunFormState
) {
    runFormSection(
        courseId,
        "Instructor not available",
        "/courses/hx/$courseId/runs",
        "Chosen instructor already teaches another run at the selected times."
    ) {
        hiddenState(formState)
        instructorSelect(alternatives, selectedId = null, highlight = true)
        formButtons(courseId, "Retry")
    }
}

fun FlowContent.noInstructorsContent(courseId: Int, daysLabel: String, timesLabel: String, formState: RunFormState) {
    runFormSection(
        courseId,
        "No instructors available",
        "/courses/hx/$courseId/runs",
        "No qualified instructor is free on $daysLabel · $timesLabel. Adjust the schedule and try again."
    ) {
        input(type = InputType.hidden) { name = "instructorId"; value = formState.instructorId }
        input(type = InputType.hidden) { name = "startedAt"; value = formState.startedAt }
        input(type = InputType.hidden) { name = "endedAt"; value = formState.endedAt }
        input(type = InputType.hidden) { name = "maxPeople"; value = formState.maxPeople }
        daysCheckboxes(formState.days)
        timeRow(formState.startTime, formState.endTime)
        formButtons(courseId, "Retry")
    }
}

private fun FlowContent.runFormSection(
    courseId: Int,
    title: String,
    formAction: String,
    errorMsg: String? = null,
    content: FORM.() -> Unit
) {
    hideSidePanels()
    section("col-span-12 px-4 sm:px-6 py-4 lg:overflow-y-auto") {
        id = HtmxIds.RUNS_PANEL
        div("max-w-xl mx-auto") {
            button(classes = "text-xs text-slate-500 hover:text-slate-700") {
                attributes.hx {
                    get = "/courses/hx/$courseId/runs"
                    target = HtmxIds.RUNS_PANEL.asHxTarget()
                    swap = HxSwap.outerHtml
                }
                +"← Back"
            }
            h1("text-xl font-semibold text-slate-900 mt-3") { +title }
            if (errorMsg != null) errorBanner(errorMsg)
            form(classes = "mt-6 space-y-4") {
                attributes.hx {
                    post = formAction
                    target = HtmxIds.RUNS_PANEL.asHxTarget()
                    swap = HxSwap.outerHtml
                }
                content()
            }
        }
    }
}

private fun FlowContent.instructorSelect(instructors: List<InstructorItem>, selectedId: Int?, highlight: Boolean) {
    div {
        label(LABEL_CSS) { +"Instructor" }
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

private fun FlowContent.roomInput(selected: String?, highlight: Boolean) {
    div {
        label(LABEL_CSS) { +"Room" }
        val border = if (highlight) "border-2 border-rose-400 bg-rose-50" else "border border-slate-300"
        input(type = InputType.text, classes = "$border rounded px-3 py-2 text-sm w-full") {
            name = "room"
            placeholder = "e.g. A-204"
            if (selected != null) value = selected
            required = true
        }
    }
}

private fun FlowContent.dateRow(startVal: String = "2026-09-01", endVal: String = "") {
    div("grid grid-cols-1 sm:grid-cols-2 gap-3") {
        div {
            label(LABEL_CSS) { +"Start date" }
            input(type = InputType.date, classes = INPUT_CSS) { name = "startedAt"; value = startVal }
        }
        div {
            label(LABEL_CSS) { +"End date" }
            input(type = InputType.date, classes = INPUT_CSS) { name = "endedAt"; value = endVal }
        }
    }
}

private fun FlowContent.timeRow(startVal: String = "10:00", endVal: String = "12:00") {
    div("grid grid-cols-1 sm:grid-cols-2 gap-3") {
        div {
            label(LABEL_CSS) { +"Start time" }
            input(type = InputType.time, classes = INPUT_CSS) { name = "startTime"; value = startVal }
        }
        div {
            label(LABEL_CSS) { +"End time" }
            input(type = InputType.time, classes = INPUT_CSS) { name = "endTime"; value = endVal }
        }
    }
}

private fun FlowContent.daysCheckboxes(checked: List<String>) {
    div {
        label(LABEL_CSS) { +"Days" }
        div("flex gap-2 flex-wrap") {
            DayOfWeek.entries.forEach { day ->
                label("flex items-center gap-1.5 text-sm px-2 py-1 rounded border border-slate-200") {
                    input(type = InputType.checkBox) {
                        name = "days"; this.value = day.name
                        if (checked.contains(day.name)) this.checked = true
                    }
                    +" ${day.abbr()}"
                }
            }
        }
    }
}

private fun FlowContent.maxPeopleField(default: String = "20") {
    div {
        label(LABEL_CSS) { +"Max people" }
        input(type = InputType.number, classes = "w-full sm:w-32 border border-slate-300 rounded px-3 py-2 text-sm") {
            name = "maxPeople"; value = default; min = "1"
        }
    }
}

private fun FlowContent.formButtons(courseId: Int, submitLabel: String) {
    div("flex flex-col-reverse sm:flex-row gap-2 pt-2") {
        button(
            type = ButtonType.submit,
            classes = "w-full sm:w-auto bg-violet-500 hover:bg-violet-600 text-white text-sm px-4 py-2 rounded"
        ) {
            +submitLabel
        }
        button(
            type = ButtonType.button,
            classes = "w-full sm:w-auto border border-slate-300 hover:bg-slate-50 text-slate-700 text-sm px-4 py-2 rounded"
        ) {
            attributes.hx {
                get = "/courses/hx/$courseId/runs"
                target = HtmxIds.RUNS_PANEL.asHxTarget()
                swap = HxSwap.outerHtml
            }
            +"Cancel"
        }
    }
}

private fun FlowContent.errorBanner(msg: String) {
    div("mt-4 bg-rose-50 border border-rose-200 rounded px-4 py-3 text-sm text-rose-800") { +msg }
}

private fun FlowContent.hiddenState(state: RunFormState) {
    input(type = InputType.hidden) { name = "startedAt"; value = state.startedAt }
    input(type = InputType.hidden) { name = "endedAt"; value = state.endedAt }
    input(type = InputType.hidden) { name = "startTime"; value = state.startTime }
    input(type = InputType.hidden) { name = "endTime"; value = state.endTime }
    input(type = InputType.hidden) { name = "maxPeople"; value = state.maxPeople }
    state.days.forEach { day -> input(type = InputType.hidden) { name = "days"; value = day } }
}

private fun FlowContent.hideSidePanels() {
    section("$COURSES_PANEL_CSS hidden") {
        this.id = HtmxIds.COURSES_PANEL
        attributes[HX_SWAP_OOB] = "outerHTML"
    }
    aside("$ENROLLMENTS_PANEL_CSS hidden") {
        this.id = HtmxIds.ENROLLMENTS_PANEL
        attributes[HX_SWAP_OOB] = "outerHTML"
    }
}