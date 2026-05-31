package mas.finalproject.routes.course

import io.ktor.server.html.respondHtml
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import kotlinx.html.aside
import kotlinx.html.id
import kotlinx.html.main
import kotlinx.html.section
import mas.finalproject.service.getRunsForCourse
import mas.finalproject.service.listCourses
import mas.finalproject.views.coursesList
import mas.finalproject.views.enrollmentsList
import mas.finalproject.views.layout
import mas.finalproject.views.runsList

fun Route.static() {
    get {
        val courses = listCourses()
        val first = courses.firstOrNull()
        val runs = first?.let { getRunsForCourse(it.id) } ?: emptyList()

        call.respondHtml {
            layout {
                main("max-w-[1200px] mx-auto px-6 py-8 grid grid-cols-12 gap-6") {
                    section("col-span-3") { coursesList(courses, first?.id) }
                    section(RUNS_PANEL_CSS) {
                        id = RUNS_PANEL_ID
                        if (first != null) runsList(first.title, first.id, runs)
                    }
                    aside("col-span-4") {
                        id = "enrollments-panel"
                        enrollmentsList(emptyList())
                    }
                }
            }
        }

    }
}