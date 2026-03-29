package org.project

import java.math.BigDecimal

private const val EXTENT_FILENAME = "data.json"

fun main() {
    loadData()

    if (Course.getExtent().isEmpty()) firstRun()
    else secondRun()
}

private fun loadData() {
    println("\n--- Loading Data ---")
    runCatching { Course.load(EXTENT_FILENAME) }
        .onSuccess { println("Data loaded from $EXTENT_FILENAME") }
        .onFailure { println("No extent was found") }
}

private fun persistData() {
    println("\n--- Persisting Data ---")
    Course.save(EXTENT_FILENAME)
    println("Data saved to $EXTENT_FILENAME")
}

private fun firstRun() {
    println("\n--- Creating Data ---")
    val intro = Course(
        title = "How to contribute to open-source",
        pricing = BigDecimal("9.99"),
        categories = listOf("Programming", "Architecture")
    )

    Course.createNext(
        previous = intro,
        title = "How to contribute to Linux Kernel",
        pricing = BigDecimal("49.99"),
        materialsUrl = "https://www.kernel.org/doc/html/v5.0/process/howto.html"
    )

    println("Data created")

    showData()
    persistData()
}

private fun secondRun() = showData()

private fun showData() {
    println("\n--- Showing Data ---")
    Course.getExtent().forEach(::println)
}
