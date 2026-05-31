package mas.finalproject.routes.course

import io.ktor.server.routing.*

const val RUNS_PANEL_CSS = "col-span-5"
const val RUNS_PANEL_ID = "runs-panel"

fun Routing.courseRoutes() {
    route("/courses") {
        static()
        htmx()
    }
}
