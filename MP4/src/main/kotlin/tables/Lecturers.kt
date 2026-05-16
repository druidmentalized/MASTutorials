package tables

import org.jetbrains.exposed.v1.core.Table

object Lecturers : Table("lecturers") {
    val id = reference("id", Users)
    val specialization = varchar("specialization", 255)

    override val primaryKey = PrimaryKey(id)
}
