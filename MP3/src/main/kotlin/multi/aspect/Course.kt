package org.project.multi.aspect

import org.project.course.availability.Availability
import org.project.multi.aspect.place.Place

class Course(
    val title: String,
    val availability: Availability,
    val place: Place
)
