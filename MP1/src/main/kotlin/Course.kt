@file:UseSerializers(BigDecimalSerializer::class, LocalDateTimeSerializer::class)

package org.project

import kotlinx.serialization.Serializable
import kotlinx.serialization.UseSerializers
import kotlinx.serialization.json.Json
import org.project.util.BigDecimalSerializer
import org.project.util.LocalDateTimeSerializer
import java.io.File
import java.math.BigDecimal
import java.time.LocalDateTime


@Serializable
class Course(
    var title: String,
    var pricing: BigDecimal,
    val categories: List<String>,
    val createdAt: LocalDateTime = LocalDateTime.now(),
    val followingCourses: List<Course> = emptyList(),
    var materialsUrl: String? = null,
    val precedingCourse: Course? = null
) {
    val isFree: Boolean get() = pricing.compareTo(BigDecimal.ZERO) == 0

    init {
        require(categories.isNotEmpty()) { "A course must have at least one category." }
        require(title.length <= MAX_TITLE_LENGTH) { "Title too long. Maximum length is $MAX_TITLE_LENGTH." }
        allCourses.add(this)
    }

    companion object {
        const val MAX_TITLE_LENGTH = 60
        private val allCourses = mutableSetOf<Course>()

        fun getExtent(): Set<Course> = allCourses.toSet()

        @JvmOverloads
        fun createNext(previous: Course, title: String, pricing: BigDecimal, materialsUrl: String? = null) =
            Course(title, pricing, previous.categories, materialsUrl = materialsUrl, precedingCourse = previous)

        // Extent
        private val json = Json { prettyPrint = true }
        fun save(fileName: String) = File(fileName).writeText(json.encodeToString(getExtent()))
        fun load(fileName: String) = File(fileName).takeIf { it.exists() }?.readText()?.let {
            allCourses.clear()
            allCourses.addAll(json.decodeFromString<List<Course>>(it))
        }
        fun clearExtent() { allCourses.clear() }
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
}
