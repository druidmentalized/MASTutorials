package mas.finalproject.plugins

import io.ktor.server.application.*
import io.ktor.server.routing.*
import mas.finalproject.routes.courseRoutes
import mas.finalproject.routes.runRoutes

fun Application.configureRouting() {
    routing {
        courseRoutes()
        runRoutes()
    }
}