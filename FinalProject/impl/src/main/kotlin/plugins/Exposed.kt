package mas.finalproject.plugins

import io.ktor.server.application.*
import io.ktor.server.config.*
import kotlinx.serialization.Serializable
import mas.finalproject.persistence.tables.*
import mas.finalproject.persistence.tables.courses.Courses
import mas.finalproject.persistence.tables.courses.runs.CoursesRuns
import mas.finalproject.persistence.tables.users.Instructors
import mas.finalproject.persistence.tables.users.Students
import mas.finalproject.persistence.tables.users.Users
import mas.finalproject.service.seedIfEmpty
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.SchemaUtils
import org.jetbrains.exposed.v1.jdbc.transactions.transaction

@Serializable
data class DatabaseConfig(
    val url: String, val driver: String, val user: String, val password: String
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
        SchemaUtils.create(
            Courses,
            Tags,
            CoursesTags,
            Modules,
            Materials,
            ModulesMaterials,
            Users,
            Students,
            Instructors,
            Qualifications,
            CoursesRuns,
            Enrollments,
            inBatch = true
        )
        seedIfEmpty()
    }
}