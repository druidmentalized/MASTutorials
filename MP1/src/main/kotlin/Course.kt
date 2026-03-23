@file:UseSerializers(BigDecimalSerializer::class, LocalDateTimeSerializer::class)

package org.project

import kotlinx.serialization.Serializable
import kotlinx.serialization.UseSerializers
import org.project.util.BigDecimalSerializer
import org.project.util.LocalDateTimeSerializer
import java.math.BigDecimal
import java.time.LocalDateTime


@Serializable
class Course(
    var title: String,
    val categories: List<String>,
    var pricing: Pricing,
    var materialsUrl: String? = null,
    val precedingCourse: Course? = null,
    val createdAt: LocalDateTime = LocalDateTime.now(),
    val followingCourses: List<Course> = emptyList()
) {

    val isFree: Boolean get() = pricing.isFree

    init {
        require(categories.isNotEmpty()) { "A course must have at least one category." }
        allCourses.add(this)
    }

    companion object {
        const val MAX_TITLE_LENGTH = 60
        private val allCourses = mutableSetOf<Course>()

        fun getExtent(): Set<Course> = allCourses.toSet()
        fun createNext(previous: Course, title: String, pricing: Pricing, materialsUrl: String? = null) =
            Course(title, previous.categories, pricing, materialsUrl, previous)
    }

    fun update(title: String = this.title, pricing: Pricing = this.pricing, materialsUrl: String? = this.materialsUrl) {
        this.title = title
        this.pricing = pricing
        this.materialsUrl = materialsUrl
    }

    override fun toString(): String {
        return """Course(
            | title='$title',
            | categories=$categories,
            | pricing=$pricing,
            | materialsUrl=$materialsUrl,
            | precedingCourse=${precedingCourse?.title ?: "None"}
            |)""".trimMargin()
    }

    data class Pricing(val amount: BigDecimal, val currency: String) {
        val isFree: Boolean get() = amount.signum() == 0
    }
}
