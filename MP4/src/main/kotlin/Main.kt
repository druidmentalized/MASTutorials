import models.Course
import models.CourseModule
import models.Lecturer
import models.Material
import models.User
import org.jetbrains.exposed.v1.core.JoinType
import org.jetbrains.exposed.v1.jdbc.SchemaUtils
import org.jetbrains.exposed.v1.jdbc.insert
import org.jetbrains.exposed.v1.jdbc.insertAndGetId
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import tables.*

fun main() {
    DatabaseConfig.connect()

    transaction {
        SchemaUtils.create(Materials, Courses, Modules, Users, Lecturers, inBatch = true)
    }

    transaction {
        separator("Whatever Class")
        testWhateverClass()
        separator("Basic Relationship")
        testBasicRelationship()
        separator("Inheritance")
        testInheritance()
    }
}

fun testWhateverClass() {
    Materials.insert { it[url] = "https://www.jetbrains.com/help/exposed" }
    Materials
        .selectAll()
        .map { Material(it[Materials.id].value, it[Materials.url]) }
        .forEach {
            println(it)
            it.study()
        }
}

fun testBasicRelationship() {
    val courseId = Courses.insertAndGetId { it[title] = "Kotlin for Beginners" }
    Modules.insert { it[name] = "Introduction"; it[Modules.courseId] = courseId }
    Modules.insert { it[name] = "Kotlin DSL"; it[Modules.courseId] = courseId }

    Courses
        .join(Modules, JoinType.INNER, onColumn = Courses.id, otherColumn = Modules.courseId)
        .selectAll()
        .groupBy { it[Courses.id] }
        .map { (courseEntityId, rows) ->
            Course(
                id = courseEntityId.value,
                title = rows.first()[Courses.title],
                courseModules = rows.map { row ->
                    CourseModule(
                        id = row[Modules.id].value,
                        name = row[Modules.name],
                        courseId = courseEntityId.value
                    )
                }
            )
        }.forEach {
            it.summarize()
            it.courseModules.forEach { it.describe() }
        }
}

fun testInheritance() {
    Users.insert { it[name] = "Dmitriy Barmuta" }

    val userId = Users.insertAndGetId { it[name] = "Filip Kwiatkowski" }
    Lecturers.insert { it[Lecturers.id] = userId; it[specialization] = "Computer Science" }

    Users
        .join(Lecturers, JoinType.LEFT, onColumn = Users.id, otherColumn = Lecturers.id)
        .selectAll()
        .map {
            if (it.getOrNull(Lecturers.id) != null) Lecturer(it[Users.id].value, it[Users.name], it[Lecturers.specialization])
            else User(it[Users.id].value, it[Users.name])
        }
        .forEach {
            when (it) {
                is Lecturer -> it.teach()
                else -> it.greet()
            }
        }
}

fun separator(title: String) {
    println()
    println("============== $title ==============")
    println()
}
