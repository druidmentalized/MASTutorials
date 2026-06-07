package mas.finalproject.persistence.entities

import mas.finalproject.persistence.entities.course.Course
import mas.finalproject.persistence.tables.CoursesTags
import mas.finalproject.persistence.tables.Tags
import org.jetbrains.exposed.v1.core.dao.id.EntityID
import org.jetbrains.exposed.v1.dao.IntEntity
import org.jetbrains.exposed.v1.dao.IntEntityClass
import org.jetbrains.exposed.v1.jdbc.SizedCollection

class Tag(id: EntityID<Int>) : IntEntity(id) {
    companion object : IntEntityClass<Tag>(Tags)

    var name by Tags.name
    var description by Tags.description

    var courses by Course via CoursesTags

    fun addCourse(course: Course) {
        if (course in courses) return
        courses = SizedCollection(courses.toList() + course)
        course.addTag(this)
    }

    fun removeCourse(course: Course) {
        if (course !in courses) return
        courses = SizedCollection(courses.toList() - course)
        course.removeTag(this)
    }
}