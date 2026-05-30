package mas.finalproject.persistence.tables.users

import org.jetbrains.exposed.v1.core.ReferenceOption
import org.jetbrains.exposed.v1.core.dao.id.IntIdTable

object Students : IntIdTable(name = "students") {
    val userId = reference("user_id", Users, onDelete = ReferenceOption.CASCADE).uniqueIndex()
    val isVip = bool("is_vip")
    val learningGoal = varchar("learning_goal", 255).nullable()
}
