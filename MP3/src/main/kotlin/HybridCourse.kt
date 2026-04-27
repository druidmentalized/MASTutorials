package org.project

class HybridCourse(
    override val platformUrl: String,
    override val address: String,
    title: String,
    availability: Availability,
) : Course(title, availability), OnlineCourse, LiveCourse {

    @JvmInline
    value class OnsiteRatio(val value: Double) {
        init { require(value in 0.0..1.0) { "OnsiteRatio must be in 0.0..1.0"} }
    }

    override fun generateCertificate(title: String) = availability.generateCertificate(title)
}
