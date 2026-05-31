package mas.finalproject.routes

import io.ktor.server.routing.Routing
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.route

fun Routing.runRoutes() {
    route("runs") {
        route("/hx") {
            get("/new") {

            }

            get("/room") {

            }

        }
    }
}