package org.project.multi.inheritance

interface Evaluable : Material {
    val passThreshold: Double
    fun evaluate(): Double
}
