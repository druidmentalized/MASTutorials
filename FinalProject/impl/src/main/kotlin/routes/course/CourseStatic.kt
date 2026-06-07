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
                main("max-w-[1200px] mx-auto px-6 py-8 grid grid-cols-12 gap-6") {
                    section("col-span-3") { coursesList(courses, first?.id) }
                    section(RUNS_PANEL_CSS) {
                        id = HtmxIds.RUNS_PANEL
                        if (first != null) runsList(first.title, first.id, first.runs)
                    }
                    aside("col-span-4") {
                        id = HtmxIds.ENROLLMENTS_PANEL
                        enrollmentsList(emptyList())
                    }
                }
            }
        }
    }
}