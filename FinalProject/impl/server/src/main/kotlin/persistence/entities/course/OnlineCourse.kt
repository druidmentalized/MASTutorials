package mas.finalproject.persistence.entities.course

import mas.finalproject.persistence.tables.courses.CoursePlace.ONLINE
import mas.finalproject.persistence.tables.courses.Courses
import org.jetbrains.exposed.v1.core.Op
import org.jetbrains.exposed.v1.core.and
import org.jetbrains.exposed.v1.core.dao.id.EntityID
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.dao.IntEntityClass

class OnlineCourse(id: EntityID<Int>) : Course(id) {
    companion object : IntEntityClass<OnlineCourse>(Courses) {
        override fun searchQuery(op: Op<Boolean>) =
            super.searchQuery(op and (Courses.place eq ONLINE))

        override fun new(init: OnlineCourse.() -> Unit) =
            super.new {
                place = ONLINE
                init()
            }
    }

    var platformUrl by Courses.platformUrl
}