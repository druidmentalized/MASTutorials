package org.project

import java.math.BigDecimal

fun main() {
    println("--- Phase 1: Creating Data ---")

    val basicPricing = Course.Pricing(BigDecimal("9.99"), "USD")
    val intro = Course(
        title = "Kotlin for Java Devs",
        categories = listOf("Programming", "JVM"),
        pricing = basicPricing
    )

    val advanced = Course.createNext(
        previous = intro,
        title = "Advanced Kotlin Patterns",
        pricing = basicPricing.copy(amount = BigDecimal("49.99"))
    )

    println("\n--- Phase 2: Showing Data ---")

    println(intro)
    println(advanced)

    println("Current Extent Size: ${Course.getExtent().size}")

    println("\n--- Phase 3: Persisting to Disk ---")
    val fileName = "courses.json"
    Course.save(fileName)
    println("Data saved to $fileName")

    println("\n--- Phase 4: Clearing Memory ---")
    Course.clearExtent()
    println("Extent cleared. Current Size: ${Course.getExtent().size}")

    println("\n--- Phase 5: Loading from Disk ---")
    Course.load(fileName)
    val loadedExtent = Course.getExtent()
    println("Data restored. Current Size: ${loadedExtent.size}")

    loadedExtent.forEach { println(" - Found: ${it.title} (Free: ${it.isFree})") }
}
