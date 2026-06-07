package mas.finalproject.persistence.entities

import mas.finalproject.persistence.entities.course.Course
import mas.finalproject.persistence.tables.Modules
import mas.finalproject.persistence.tables.ModulesMaterials
import org.jetbrains.exposed.v1.core.dao.id.EntityID
import org.jetbrains.exposed.v1.dao.IntEntity
import org.jetbrains.exposed.v1.dao.IntEntityClass
import org.jetbrains.exposed.v1.jdbc.SizedCollection

class Module(id: EntityID<Int>) : IntEntity(id) {
    companion object : IntEntityClass<Module>(Modules)

    var title by Modules.title
    var position by Modules.position

    var course by Course referencedOn Modules.courseId
    var materials by Material via ModulesMaterials

    val materialsMap: Map<String, Material> get() = materials.associateBy { it.url }
    fun byMaterialUrl(url: String): Material? = materialsMap[url]

    fun addMaterial(material: Material) {
        if (material in materials) return
        materials = SizedCollection(materials.toList() + material)
        material.addModule(this)
    }

    fun removeMaterial(material: Material) {
        if (material !in materials) return
        materials = SizedCollection(materials.toList() - material)
        material.removeModule(this)
    }
}