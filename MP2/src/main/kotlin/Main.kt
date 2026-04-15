package org.project

import java.math.BigDecimal
import java.time.LocalDateTime
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes

const val KOTLIN_FUNDAMENTALS = "Kotlin Fundamentals"
const val JAVA_BASICS = "Java Basics"

fun main() {
    testComposition()
    testQualifiedAssociation()
    testManyToManyCourseTags()
    testAssociationClassEnrollment()
}

fun testComposition() {
    testCompositionCreation()
    testCompositionRemoval()
}

fun testQualifiedAssociation() {
    testQualifiedAssociationCreation()
    testQualifiedAssociationRemoval()
}

fun testManyToManyCourseTags() {
    testManyToCourseTagsCreation()
    testManyToCourseTagsRemoval()
}

fun testAssociationClassEnrollment() {
    testAssociationClassEnrollmentCreation()
    testAssociationClassEnrollmentRemoval()
}

fun testCompositionCreation() {
    println("=== ASSOCIATION 1: Composition (Course ◆-> Module) ===")

    val course = Course(KOTLIN_FUNDAMENTALS, BigDecimal("49.99"))
    val basics = course.createModule("Basics")
    val advanced = course.createModule("Advanced Topics")

    println("Course '${course.title}' owns ${course.modules.size} modules: ${course.modules.map { it.title }}")
    println("basics.course === course: ${basics.course === course}")
    println("advanced.course === course: ${advanced.course === course}")
    println()
}

fun testCompositionRemoval() {
    println("=== ASSOCIATION 1 REMOVAL: Composition (Course ◆-> Module) ===")

    val course = Course(KOTLIN_FUNDAMENTALS, BigDecimal("49.99"))
    val basics = course.createModule("Basics")
    course.createModule("Advanced Topics")

    println("Before removal: ${course.modules.size} modules")
    course.removeModule(basics)
    println("After removeModule('Basics'): ${course.modules.size} modules — ${course.modules.map { it.title }}")
    println()
}

fun testQualifiedAssociationCreation() {
    println("=== ASSOCIATION 2: Qualified Association (Module —[url]— Material) ===")

    val course = Course(KOTLIN_FUNDAMENTALS, BigDecimal("49.99"))
    val module = course.createModule("Basics")

    val urlIntro = "https://kotlin.org/intro"
    val urlVideo = "https://kotlin.org/video"

    module.addMaterial(urlIntro, false, 90.minutes)
    module.addMaterial(urlVideo, true, 2.hours)

    println("Lookup by url '$urlIntro': containsVideo=${module.materials[urlIntro]?.containsVideo}")
    println("Lookup by url '$urlVideo': containsVideo=${module.materials[urlVideo]?.containsVideo}")

    val mat = module.materials[urlIntro]!!
    println("mat.module.title = '${mat.module.title}'  (back-reference to module)")

    module.addMaterial(urlIntro, true, 30.minutes)
    println("After overwrite: '$urlIntro' containsVideo=${module.materials[urlIntro]?.containsVideo}, total materials=${module.materials.size}")
    println()
}

fun testQualifiedAssociationRemoval() {
    println("=== ASSOCIATION 2 REMOVAL: Qualified Association (Module —[url]— Material) ===")

    val course = Course(KOTLIN_FUNDAMENTALS, BigDecimal("49.99"))
    val module = course.createModule("Basics")
    val urlIntro = "https://kotlin.org/intro"
    val urlVideo = "https://kotlin.org/video"

    module.addMaterial(urlIntro, false, 90.minutes)
    module.addMaterial(urlVideo, true, 2.hours)

    println("Before removal: ${module.materials.size} materials — ${module.materials.keys}")
    module.removeMaterial(urlIntro)
    println("After removeMaterial('$urlIntro'): ${module.materials.size} materials — ${module.materials.keys}")
    println()
}

fun testManyToCourseTagsCreation() {
    println("=== ASSOCIATION 3: Many-to-Many (Course <-> Tag) ===")

    val courseKotlin = Course(KOTLIN_FUNDAMENTALS, BigDecimal("49.99"))
    val courseJava = Course(JAVA_BASICS, BigDecimal("39.99"))
    val tagJvm = Tag("JVM", "Runs on Java Virtual Machine")
    val tagBeginner = Tag("Beginner", "Suitable for beginners")

    courseKotlin.addTag(tagJvm)
    courseKotlin.addTag(tagBeginner)
    courseJava.addTag(tagJvm)

    println("courseKotlin.tags:   ${courseKotlin.tags.map { it.name }}")
    println("courseJava.tags:     ${courseJava.tags.map { it.name }}")
    println("tagJvm.courses:      ${tagJvm.courses.map { it.title }}")
    println("tagBeginner.courses: ${tagBeginner.courses.map { it.title }}")

    val tagFunctional = Tag("Functional", "Functional paradigm")
    tagFunctional.addCourse(courseKotlin)
    println("After tag.addCourse(): courseKotlin.tags=${courseKotlin.tags.map { it.name }}")
    println("tagFunctional.courses: ${tagFunctional.courses.map { it.title }}")

    courseKotlin.addTag(tagJvm)
    println("After duplicate addTag: courseKotlin still has ${courseKotlin.tags.size} unique tags")
    println()
}

fun testManyToCourseTagsRemoval() {
    println("=== ASSOCIATION 3 REMOVAL: Many-to-Many (Course <-> Tag) ===")

    val courseKotlin = Course(KOTLIN_FUNDAMENTALS, BigDecimal("49.99"))
    val courseJava = Course(JAVA_BASICS, BigDecimal("39.99"))
    val tagJvm = Tag("JVM", "Runs on Java Virtual Machine")

    courseKotlin.addTag(tagJvm)
    courseJava.addTag(tagJvm)

    println("Before removal: tagJvm.courses=${tagJvm.courses.map { it.title }}, courseKotlin.tags=${courseKotlin.tags.map { it.name }}")

    courseKotlin.removeTag(tagJvm)
    println("After courseKotlin.removeTag(tagJvm):")
    println("  courseKotlin.tags=${courseKotlin.tags.map { it.name }}  (empty)")
    println("  tagJvm.courses=${tagJvm.courses.map { it.title }}  (only Java remains)")
    println()
}

fun testAssociationClassEnrollmentCreation() {
    println("=== ASSOCIATION 4: Association Class (Course <-> Learner via Enrollment) ===")

    val course = Course(KOTLIN_FUNDAMENTALS, BigDecimal("49.99"))
    val alice = Learner("Alice", true, "alice@example.com")
    val bob = Learner("Bob")

    val e1 = course.enrollLearner(alice)
    println("Enrolled Alice via course.enrollLearner()")
    println("  e1.course.title  = '${e1.course.title}'")
    println("  e1.learner.name  = '${e1.learner.name}'")
    println("  course.enrollments contains Alice: ${course.enrollments.any { it.learner == alice }}")
    println("  alice.enrollments contains course: ${alice.enrollments.any { it.course == course }}")

    val e2 = bob.enrollToCourse(course)
    println("Enrolled Bob via learner.enrollToCourse()")
    println("  course now has ${course.enrollments.size} enrollments: ${course.enrollments.map { it.learner.name }}")

    val courseJava = Course(JAVA_BASICS, BigDecimal("39.99"))
    val completedEnrollment = Enrollment(courseJava, alice, LocalDateTime.now().minusDays(30), LocalDateTime.now())
    println("Alice's Java enrollment daysSpent = ${completedEnrollment.daysSpent}  (derived, ~30)")
    println("Bob's kotlin enrollment daysSpent = ${e2.daysSpent}  (null — not completed yet)")

    println("Attempting duplicate enrollment (Alice in Kotlin again)...")
    runCatching { alice.enrollToCourse(course) }
        .onSuccess { println("ERROR: should have thrown") }
        .onFailure { e -> println("Caught expected: ${e.message}") }

    println()
}

fun testAssociationClassEnrollmentRemoval() {
    println("=== ASSOCIATION 4 REMOVAL: Association Class (Course <-> Learner via Enrollment) ===")

    val course = Course(KOTLIN_FUNDAMENTALS, BigDecimal("49.99"))
    val alice = Learner("Alice", true)

    val enrollment = course.enrollLearner(alice)
    println("Before removal: course.enrollments=${course.enrollments.size}, alice.enrollments=${alice.enrollments.size}")

    enrollment.remove()
    println("After enrollment.remove():")
    println("  course.enrollments=${course.enrollments.size}  (empty)")
    println("  alice.enrollments=${alice.enrollments.size}  (empty)")

    println("Alice can re-enroll after removal: ${runCatching { alice.enrollToCourse(course) }.isSuccess}")
    println()
}
