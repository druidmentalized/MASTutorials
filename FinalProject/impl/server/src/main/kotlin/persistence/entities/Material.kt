package mas.finalproject.persistence.entities

import mas.finalproject.persistence.tables.Materials
import mas.finalproject.persistence.tables.ModulesMaterials
import org.jetbrains.exposed.v1.core.dao.id.EntityID
import org.jetbrains.exposed.v1.dao.IntEntity
import org.jetbrains.exposed.v1.dao.IntEntityClass

class Material(id: EntityID<Int>) : IntEntity(id) {
    companion object : IntEntityClass<Material>(Materials)

    var url by Materials.materialUrl
    var containsVideo by Materials.containsVideo
    var estimatedStudyTime by Materials.estimatedStudyTime
    var createdAt by Materials.createdAt
    val modules by Module via ModulesMaterials
}