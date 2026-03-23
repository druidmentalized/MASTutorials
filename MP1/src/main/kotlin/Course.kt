package org.project

import java.math.BigDecimal
import java.time.LocalDateTime

class Course(
    val title: String,
    val categories: List<String>,
    val pricing: Pricing,
    val materialsUrl: String?,
    val precedingCourse: Course?,
    val createdAt: LocalDateTime = LocalDateTime.now(),
    val followingCourses: List<Course> = emptyList()
) {

    val isFree: Boolean get() = pricing.isFree

    init {
        require(categories.isNotEmpty()) { "A course must have at least one category." }
    }

    companion object {
        const val MAX_TITLE_LENGTH = 60

        fun createNext(title: String, pricing: Pricing, materialsUrl: String?, previous: Course) = Course(title, previous.categories, pricing, materialsUrl, previous)
    }

    data class Pricing(val amount: BigDecimal, val currency: String) {
        val isFree: Boolean get() = amount.signum() == 0
    }
}
