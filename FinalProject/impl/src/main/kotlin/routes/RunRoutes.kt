package mas.finalproject.routes

import io.ktor.server.html.*
import io.ktor.server.routing.*
import kotlinx.html.aside
import kotlinx.html.id
import mas.finalproject.service.getEnrollmentsForRun
import mas.finalproject.util.requireInt
import mas.finalproject.views.enrollmentsList

fun Routing.runRoutes() {
    route("/runs/hx") {
        get("/{runId}/enrollments") {
            val runId = call.parameters.requireInt("runId")
            call.respondHtmlFragment {
                aside("col-span-4") {
                    this.id = "enrollments-panel"
                    enrollmentsList(getEnrollmentsForRun(runId))
                }
            }
        }
    }
}
