package mas.finalproject.routes.course

import io.ktor.server.routing.*

const val COURSES_PANEL_CSS = "col-span-12 lg:col-span-3 flex flex-col min-h-0 lg:overflow-hidden"
const val RUNS_PANEL_CSS = "col-span-12 lg:col-span-5 flex flex-col min-h-0 lg:overflow-hidden"
const val ENROLLMENTS_PANEL_CSS = "col-span-12 lg:col-span-4 flex flex-col min-h-0 lg:overflow-hidden"

fun Routing.courseRoutes() {
    route("/courses") {
        courseStatic()
        courseHtmx()
    }
}
