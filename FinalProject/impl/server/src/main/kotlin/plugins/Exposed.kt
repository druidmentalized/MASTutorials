package mas.finalproject.plugins

import io.ktor.server.application.*
import io.ktor.server.config.*
import kotlinx.serialization.Serializable
import mas.finalproject.persistence.tables.CoursesTags
import mas.finalproject.persistence.tables.Materials
import mas.finalproject.persistence.tables.Modules
import mas.finalproject.persistence.tables.ModulesMaterials
import mas.finalproject.persistence.tables.Tags
import mas.finalproject.persistence.tables.courses.Courses
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.SchemaUtils
import org.jetbrains.exposed.v1.jdbc.transactions.transaction

@Serializable
data class DatabaseConfig (
    val url: String,
    val driver: String,
    val user: String,
    val password: String
)

fun Application.configureExposed() {
    val config = property<DatabaseConfig>("database")

    Database.connect(
        url = config.url,
        driver = config.driver,
        user = config.user,
        password = config.password
    )

    transaction {
        SchemaUtils.create(Courses, Tags, CoursesTags, Modules, Materials, ModulesMaterials, inBatch = true)
    }
}