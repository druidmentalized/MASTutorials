@file:OptIn(ExperimentalKtorApi::class)

package mas.finalproject.views

import io.ktor.htmx.*
import io.ktor.htmx.html.*
import io.ktor.utils.io.*
import kotlinx.html.*
import mas.finalproject.domain.course.CourseItem
import mas.finalproject.domain.enrollment.EnrollmentItem
import mas.finalproject.domain.run.RunItem
import mas.finalproject.persistence.tables.courses.runs.RunStatus

fun FlowContent.coursesList(courses: List<CourseItem>, selectedId: Int?, oob: Boolean = false) {
    h2("font-semibold text-slate-900 mb-3") { +"Courses" }.takeIf { !oob }

    ul("space-y-1") {
        id = "courses-list"
        if (oob) attributes["hx-swap-oob"] = "outerHTML"

        courses.forEach { course ->
            val isSelected = course.id == selectedId
            val base = "block px-3 py-2 rounded text-sm cursor-pointer"
            val styles = if (isSelected) "$base bg-violet-100 text-violet-900 font-medium"
            else "$base hover:bg-violet-50"

            li(styles) {
                attributes.hx {
                    get = "/courses/hx/${course.id}/runs"
                    target = "#runs-panel"
                    swap = HxSwap.outerHtml
                }
                +course.title
            }
        }
    }
}

fun FlowContent.runsList(courseTitle: String, courseId: Int, runs: List<RunItem>) {
    div("flex items-center justify-between mb-3") {
        h2("font-semibold text-slate-900") { +courseTitle }
        a(
            href = "/courses/$courseId/runs/new",
            classes = "bg-violet-500 hover:bg-violet-600 text-white text-sm px-3 py-1.5 rounded"
        ) {
            +"+ Create Run"
        }
    }
    if (runs.isEmpty()) {
        p("text-sm text-slate-400 mt-4") { +"No runs yet." }
        return
    }
    ul("space-y-2") {
        runs.forEach { run ->
            li {
                a(classes = "block border border-slate-200 hover:border-violet-300 rounded p-3 cursor-pointer") {
                    attributes.hx {
                        get = "/runs/hx/${run.id}/enrollments"
                        target = "#enrollments-panel"
                        swap = HxSwap.outerHtml
                    }
                    div("flex items-center justify-between text-sm") {
                        span { +run.dateRange }
                        span("text-xs px-2 py-0.5 rounded ${run.status.badgeCss()}") {
                            +run.status.name
                        }
                    }
                    div("text-xs text-slate-500 mt-1") { +run.scheduleLabel }
                }
            }
        }
    }
}

fun FlowContent.enrollmentsList(enrollments: List<EnrollmentItem>) {
    h2("font-semibold text-slate-900 mb-3") { +"Enrollments" }
    if (enrollments.isEmpty()) {
        p("text-sm text-slate-400") { +"Select a run to see enrollments." }
        return
    }
    table("w-full text-sm") {
        thead {
            tr("text-left text-xs text-slate-500 border-b border-slate-200") {
                th(classes = "py-2 font-medium") { +"Student" }
                th(classes = "py-2 font-medium text-right") { +"Status" }
            }
        }
        tbody("divide-y divide-slate-100") {
            enrollments.forEach { e ->
                tr {
                    td("py-2") { +e.studentName }
                    td("py-2 text-right ${if (e.passed) "text-emerald-700" else "text-rose-600"}") {
                        +(if (e.passed) "Passed" else "Failed")
                    }
                }
            }
        }
    }
}

private fun RunStatus.badgeCss() = when (this) {
    RunStatus.ONGOING -> "bg-emerald-100 text-emerald-700"
    RunStatus.SCHEDULED -> "bg-sky-100 text-sky-700"
    RunStatus.COMPLETED -> "bg-slate-200 text-slate-600"
    RunStatus.CANCELLED -> "bg-rose-100 text-rose-700"
    RunStatus.ARCHIVED -> "bg-slate-100 text-slate-500"
}
