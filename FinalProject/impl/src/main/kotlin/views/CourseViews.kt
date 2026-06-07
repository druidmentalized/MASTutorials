@file:OptIn(ExperimentalKtorApi::class)

package mas.finalproject.views

import io.ktor.htmx.*
import io.ktor.htmx.html.*
import io.ktor.utils.io.*
import kotlinx.html.*
import mas.finalproject.models.course.CourseItem
import mas.finalproject.models.enrollment.EnrollmentItem
import mas.finalproject.models.run.RunItem
import mas.finalproject.persistence.tables.courses.CourseAvailability

fun FlowContent.coursesList(courses: List<CourseItem>, selectedId: Int?) {
    h2("shrink-0 font-semibold text-slate-900 mb-3") { +"Courses" }

    ul("space-y-1 flex-1 lg:overflow-y-auto min-h-0") {
        id = HtmxIds.COURSES_LIST
        courses.forEach { courseItem(it, it.id == selectedId) }
    }
}

private fun UL.courseItem(course: CourseItem, isSelected: Boolean) {
    val base = "block px-3 py-2 rounded text-sm cursor-pointer"
    val itemCss = if (isSelected) "$base bg-violet-100 text-violet-900 font-medium" else "$base hover:bg-violet-50"

    val typeLabel = if (course.isLive) "Live" else "Online"
    val priceLabel = if (course.availability == CourseAvailability.FREE) "Free" else "Paid"

    li(itemCss) {
        attributes.hx {
            get = "/courses/hx/${course.id}/runs"
            target = HtmxIds.RUNS_PANEL.asHxTarget()
            swap = HxSwap.outerHtml
        }
        div {
            div { +course.title }
            div("text-xs text-slate-400 mt-0.5") { +"$typeLabel · $priceLabel" }
        }
    }
}

fun FlowContent.runsList(courseTitle: String, courseId: Int, runs: List<RunItem>) {
    div("shrink-0 flex items-center justify-between gap-3 mb-3") {
        h2("font-semibold text-slate-900 truncate") { +courseTitle }
        button(classes = "shrink-0 whitespace-nowrap bg-violet-500 hover:bg-violet-600 text-white text-sm px-3 py-1.5 rounded") {
            attributes.hx {
                get = "/courses/hx/$courseId/runs/new"
                target = HtmxIds.RUNS_PANEL.asHxTarget()
                swap = HxSwap.outerHtml
            }
            +"+ Create Run"
        }
    }

    if (runs.isEmpty()) {
        p("text-sm text-slate-400 mt-4") { +"No runs yet." }
        return
    }

    ul("space-y-2 flex-1 lg:overflow-y-auto min-h-0") { runs.forEach { runItem(it) } }
}

private fun UL.runItem(run: RunItem) {
    li("block border border-slate-200 hover:border-violet-300 rounded p-3 cursor-pointer") {
        attributes.hx {
            get = "/runs/hx/${run.id}/enrollments"
            target = HtmxIds.ENROLLMENTS_PANEL.asHxTarget()
            swap = HxSwap.outerHtml
        }
        div("flex items-center justify-between gap-3 text-sm") {
            span("truncate") { +run.dateRange }
            span("shrink-0 text-xs px-2 py-0.5 rounded ${run.badgeCss}") { +run.status.name }
        }
        div("text-xs text-slate-500 mt-1") { +run.scheduleLabel }
    }
}

fun FlowContent.enrollmentsList(enrollments: List<EnrollmentItem>) {
    h2("shrink-0 font-semibold text-slate-900 mb-3") { +"Enrollments" }

    if (enrollments.isEmpty()) {
        p("text-sm text-slate-400") { +"No enrollments yet." }
        return
    }

    ul("space-y-2 flex-1 lg:overflow-y-auto min-h-0") { enrollments.forEach { enrollmentItem(it) } }
}

private fun UL.enrollmentItem(enrollment: EnrollmentItem) {
    li("flex items-center justify-between gap-3 px-3 py-2 rounded text-sm") {
        span("truncate") { +enrollment.studentName }
        span(if (enrollment.passed) "shrink-0 text-emerald-700" else "shrink-0 text-rose-600") {
            +(if (enrollment.passed) "Passed" else "Failed")
        }
    }
}
