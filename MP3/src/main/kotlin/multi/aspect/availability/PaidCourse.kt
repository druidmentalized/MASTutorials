package org.project.multi.aspect.availability

import org.project.multi.aspect.Course
import org.project.multi.aspect.place.Place
import java.math.BigDecimal

class PaidCourse(val pricing: BigDecimal, title: String, place: Place) : Course(title, place)
