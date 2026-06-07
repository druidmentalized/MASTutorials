package mas.finalproject.routes

import io.ktor.server.html.*
import io.ktor.server.routing.*
import kotlinx.html.aside
import kotlinx.html.id
import mas.finalproject.routes.course.ENROLLMENTS_PANEL_CSS
import mas.finalproject.service.getEnrollmentsForRun
import mas.finalproject.util.requireInt
import mas.finalproject.views.HtmxIds
import mas.finalproject.views.enrollmentsList

fun Routing.runRoutes() {
    get("/runs/hx/{runId}/enrollments") {
        val runId = call.parameters.requireInt("runId")
        call.respondHtmlFragment {
            aside(ENROLLMENTS_PANEL_CSS) {
                this.id = HtmxIds.ENROLLMENTS_PANEL
                enrollmentsList(getEnrollmentsForRun(runId))
            }
        }
    }
}
