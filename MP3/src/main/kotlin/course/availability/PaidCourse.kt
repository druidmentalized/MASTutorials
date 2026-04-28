package org.project.course.availability

import java.math.BigDecimal

class PaidCourse (val pricing: BigDecimal) : Availability {
    override fun generateCertificate(title: String) = "Elite certificate for course $title completion."
}
