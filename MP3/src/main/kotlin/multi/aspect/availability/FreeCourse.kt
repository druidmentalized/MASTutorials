package org.project.multi.aspect.availability

import org.project.multi.aspect.Course
import org.project.multi.aspect.place.Place

class FreeCourse(val sponsoredBy: String, title: String, place: Place) : Course(title, place)
