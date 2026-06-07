package mas.finalproject.routes.course

import io.ktor.server.html.*
import io.ktor.server.routing.*
import kotlinx.html.aside
import kotlinx.html.id
import kotlinx.html.main
import kotlinx.html.section
import mas.finalproject.service.listCourses
import mas.finalproject.views.*

fun Route.courseStatic() {
    get {
        val courses = listCourses()
        val first = courses.firstOrNull()

        call.respondHtml {
            layout {
                main("w-full max-w-[1200px] mx-auto px-4 sm:px-6 py-6 sm:py-8 grid grid-cols-12 gap-4 lg:gap-6 flex-1 lg:overflow-hidden lg:auto-rows-fr") {
                    section(COURSES_PANEL_CSS) {
                        id = HtmxIds.COURSES_PANEL
                        coursesList(courses, first?.id)
                    }
                    section(RUNS_PANEL_CSS) {
                        id = HtmxIds.RUNS_PANEL
                        if (first != null) runsList(first.title, first.id, first.runs)
                    }
                    aside(ENROLLMENTS_PANEL_CSS) {
                        id = HtmxIds.ENROLLMENTS_PANEL
                        enrollmentsList(emptyList())
                    }
                }
            }
        }
    }
}