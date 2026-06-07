package mas.finalproject.plugins

import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.plugins.*
import io.ktor.server.plugins.statuspages.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import mas.finalproject.routes.course.courseRoutes
import mas.finalproject.routes.runRoutes

fun Application.configureRouting() {
    install(StatusPages) {
        exception<BadRequestException> { call, cause ->
            call.respondText(cause.message ?: "Bad request", status = HttpStatusCode.BadRequest)
        }
    }
    routing {
        get { call.respondRedirect("/courses") }
        courseRoutes()
        runRoutes()
    }
}
