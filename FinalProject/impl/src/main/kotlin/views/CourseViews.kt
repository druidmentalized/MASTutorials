@file:OptIn(ExperimentalKtorApi::class)

package mas.finalproject.views

import io.ktor.htmx.*
import io.ktor.htmx.html.*
import io.ktor.utils.io.*
import kotlinx.html.*
import mas.finalproject.domain.course.CourseItem
import mas.finalproject.domain.enrollment.EnrollmentItem
import mas.finalproject.domain.run.RunItem
import mas.finalproject.persistence.tables.courses.CourseAvailability

fun FlowContent.coursesList(courses: List<CourseItem>, selectedId: Int?, oob: Boolean = false) {
    if (!oob) h2("font-semibold text-slate-900 mb-3") { +"Courses" }

    ul("space-y-1") {
        id = "courses-list"
        if (oob) attributes["hx-swap-oob"] = "outerHTML"

        courses.forEach { course -> courseItem(course, course.id == selectedId) }
    }
}

fun FlowContent.runsList(courseTitle: String, courseId: Int, runs: List<RunItem>) {
    div("flex items-center justify-between mb-3") {
        h2("font-semibold text-slate-900") { +courseTitle }
        button(classes = "bg-violet-500 hover:bg-violet-600 text-white text-sm px-3 py-1.5 rounded") {
            attributes.hx {
                get = "/courses/hx/$courseId/runs/new"
                target = "#runs-panel"
                swap = HxSwap.outerHtml
            }
            +"+ Create Run"
        }
    }

    if (runs.isEmpty()) {
        p("text-sm text-slate-400 mt-4") { +"No runs yet." }
        return
    }

    ul("space-y-2") {
        runs.forEach { run ->
            li("block border border-slate-200 hover:border-violet-300 rounded p-3 cursor-pointer") {
                attributes.hx {
                    get = "/runs/hx/${run.id}/enrollments"
                    target = "#enrollments-panel"
                    swap = HxSwap.outerHtml
                }
                div("flex items-center justify-between text-sm") {
                    span { +run.dateRange }
                    span("text-xs px-2 py-0.5 rounded ${run.badgeCss}") { +run.status.name }
                }
                div("text-xs text-slate-500 mt-1") { +run.scheduleLabel }
            }
        }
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
            target = "#runs-panel"
            swap = HxSwap.outerHtml
        }
        div {
            div { +course.title }
            div("text-xs text-slate-400 mt-0.5") { +"$typeLabel · $priceLabel" }
        }
    }
}

fun FlowContent.enrollmentsList(enrollments: List<EnrollmentItem>) {
    h2("font-semibold text-slate-900 mb-3") { +"Enrollments" }

    if (enrollments.isEmpty()) {
        p("text-sm text-slate-400") { +"No enrollments yet." }
        return
    }

    ul("space-y-1") {
        enrollments.forEach { enrollment ->
            li("flex items-center justify-between px-3 py-2 rounded text-sm") {
                span { +enrollment.studentName }
                span(if (enrollment.passed) "text-emerald-700" else "text-rose-600") {
                    +(if (enrollment.passed) "Passed" else "Failed")
                }
            }
        }
    }
}
