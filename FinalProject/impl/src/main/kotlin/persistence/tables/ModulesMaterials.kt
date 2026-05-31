package mas.finalproject.persistence.tables

import org.jetbrains.exposed.v1.core.ReferenceOption
import org.jetbrains.exposed.v1.core.Table

object ModulesMaterials : Table() {
    val moduleId = reference("module_id", Modules, ReferenceOption.CASCADE)
    val materialId = reference("material_id", Materials, ReferenceOption.RESTRICT)
    override val primaryKey = PrimaryKey(materialId, moduleId, name = "PK_modules_materials")
}