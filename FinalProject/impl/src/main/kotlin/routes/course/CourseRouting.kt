package mas.finalproject.routes.course

import io.ktor.server.routing.*

const val RUNS_PANEL_CSS = "col-span-5"

fun Routing.courseRoutes() {
    route("/courses") {
        courseStatic()
        courseHtmx()
    }
}
