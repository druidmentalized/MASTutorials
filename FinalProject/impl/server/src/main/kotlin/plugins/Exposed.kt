package mas.finalproject.plugins

import io.ktor.server.application.*
import org.jetbrains.exposed.v1.r2dbc.R2dbcDatabase

fun Application.configureExposed() {
    val database = R2dbcDatabase.connect(
        url = "r2dbc:h2:file:///./FinalProject/h2/db",
        user = "root",
        password = "",
    )
}
