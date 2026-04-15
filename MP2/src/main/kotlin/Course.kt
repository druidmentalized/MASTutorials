package org.project

import java.math.BigDecimal
import java.time.LocalDateTime
import kotlin.time.Duration

class Course(
    var title: String,
    var pricing: BigDecimal,
    val createdAt: LocalDateTime = LocalDateTime.now(),
) {
    private val _tags: MutableSet<Tag> = mutableSetOf()
    val tags: Set<Tag> get() = _tags

    private val _enrollments: MutableSet<Enrollment> = mutableSetOf()
    val enrollments: Set<Enrollment> get() = _enrollments

    private val _modules = mutableSetOf<Module>()
    val modules: Set<Module> get() = _modules

    fun addTag(tag: Tag) {
        if (_tags.add(tag)) tag.addCourse(this)
    }

    fun removeTag(tag: Tag) {
        if (_tags.remove(tag)) tag.removeCourse(this)
    }

    internal fun addEnrollment(enrollment: Enrollment) {
        require(enrollment.course == this) { "This enrollment belongs to ${enrollment.course}, you can not assign it there" }
        _enrollments.add(enrollment)
    }
    internal fun removeEnrollment(enrollment: Enrollment) {
        if (_enrollments.remove(enrollment)) _enrollments.remove(enrollment)
    }

    fun enrollLearner(learner: Learner) = Enrollment(this, learner)

    fun createModule(title: String): Module {
        val module = Module(title)
        _modules += module
        return module
    }

    fun removeModule(module: Module) = _modules.remove(module)

    inner class Module internal constructor(val title: String) {
        val course = this@Course

        private val _materials = mutableMapOf<String, Material>()
        val materials: Map<String, Material> get() = _materials

        fun addMaterial(
            url: String,
            containsVideo: Boolean,
            estimatedStudyTime: Duration,
            createdAt: LocalDateTime = LocalDateTime.now()
        ): Material {
            val newMaterial = Material(url, containsVideo, estimatedStudyTime, this, createdAt)
            _materials[url] = newMaterial
            return newMaterial
        }

        fun removeMaterial(url: String) = _materials.remove(url)
    }
}
