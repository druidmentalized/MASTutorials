package org.project.multi.inheritance

interface Evaluable : Material {
    override fun info() {
        println("This should be checked for correctness.")
    }

    val passThreshold: Double
    fun evaluate(): Double
}
