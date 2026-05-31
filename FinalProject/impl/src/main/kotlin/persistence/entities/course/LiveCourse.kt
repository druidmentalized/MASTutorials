package mas.finalproject.persistence.entities.course

import mas.finalproject.persistence.tables.courses.CoursePlace.LIVE
import mas.finalproject.persistence.tables.courses.Courses
import org.jetbrains.exposed.v1.core.Op
import org.jetbrains.exposed.v1.core.and
import org.jetbrains.exposed.v1.core.dao.id.EntityID
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.dao.IntEntityClass

class LiveCourse(id: EntityID<Int>) : Course(id) {
    companion object : IntEntityClass<LiveCourse>(Courses) {
        override fun searchQuery(op: Op<Boolean>) =
            super.searchQuery(op and (Courses.place eq LIVE))

        override fun new(init: LiveCourse.() -> Unit) =
            super.new {
                place = LIVE
                init()
            }
    }

    var address by Courses.address
}