package mas.finalproject.persistence.entities

import mas.finalproject.persistence.tables.Materials
import mas.finalproject.persistence.tables.ModulesMaterials
import org.jetbrains.exposed.v1.core.dao.id.EntityID
import org.jetbrains.exposed.v1.dao.IntEntity
import org.jetbrains.exposed.v1.dao.IntEntityClass
import org.jetbrains.exposed.v1.jdbc.SizedCollection

class Material(id: EntityID<Int>) : IntEntity(id) {
    companion object : IntEntityClass<Material>(Materials)

    var url by Materials.materialUrl
    var containsVideo by Materials.containsVideo
    var estimatedStudyTime by Materials.estimatedStudyTime

    var modules by Module via ModulesMaterials

    fun addModule(module: Module) {
        if (module in modules) return
        modules = SizedCollection(modules.toList() + module)
        module.addMaterial(this)
    }

    fun removeModule(module: Module) {
        if (module !in modules) return
        modules = SizedCollection(modules.toList() - module)
        module.removeMaterial(this)
    }
}