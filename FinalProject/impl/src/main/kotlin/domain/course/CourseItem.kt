package mas.finalproject.domain.course

import mas.finalproject.persistence.tables.courses.CourseAvailability

data class CourseItem(val id: Int, val title: String, val isLive: Boolean = false, val availability: CourseAvailability = CourseAvailability.FREE)
