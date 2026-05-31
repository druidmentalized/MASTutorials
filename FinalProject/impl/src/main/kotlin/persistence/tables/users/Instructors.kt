package mas.finalproject.persistence.tables.users

import org.jetbrains.exposed.v1.core.ReferenceOption
import org.jetbrains.exposed.v1.core.dao.id.IntIdTable

object Instructors : IntIdTable("instructors") {
    val userId = reference("user_id", Users, onDelete = ReferenceOption.CASCADE).uniqueIndex()
    val rating = decimal("rating", 4, 2)
}