package mas.finalproject.routes

import io.ktor.server.html.respondHtml
import io.ktor.server.routing.Routing
import io.ktor.server.routing.get
import io.ktor.server.routing.route
import kotlinx.html.main
import mas.finalproject.views.layout

fun Routing.courseRoutes() {
    route("/courses") {
        get("/") {
            call.respondHtml {
                layout {
                    main("max-w-[1200px] mx-auto px-6 py-8 grid-cols-12 gap-6") {

                    }
                }
            }
        }

        route("/hx") {
            get("/courses/{id}/detail") {

            }
        }
    }
}