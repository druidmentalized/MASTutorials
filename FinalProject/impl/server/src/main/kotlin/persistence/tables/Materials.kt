package mas.finalproject.persistence.tables

import org.jetbrains.exposed.v1.core.dao.id.IntIdTable
import org.jetbrains.exposed.v1.datetime.date

object Materials : IntIdTable("materials") {
    val materialUrl = varchar("material_url", 255)
    val containsVideo = bool("contains_video")
    val estimatedStudyTime = integer("estimated_study_time")
    val createdAt = date("created_at")
}