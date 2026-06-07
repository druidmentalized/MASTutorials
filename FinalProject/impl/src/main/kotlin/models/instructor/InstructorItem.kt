package mas.finalproject.models.instructor

import mas.finalproject.persistence.entities.user.Instructor

data class InstructorItem(val id: Int, val name: String)

fun Instructor.toItem() = InstructorItem(id.value, user.name)

fun Iterable<Instructor>.toItems() = this.map { it.toItem() }
